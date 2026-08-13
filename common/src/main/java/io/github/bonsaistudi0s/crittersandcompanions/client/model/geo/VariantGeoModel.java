package io.github.bonsaistudi0s.crittersandcompanions.client.model.geo;

import io.github.bonsaistudi0s.crittersandcompanions.common.entity.brain.behaviour.BehaviourDriven;
import io.github.bonsaistudi0s.crittersandcompanions.common.entity.brain.behaviour.VariantBehaviour;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.constant.dataticket.DataTicket;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.base.GeoRenderState;

import java.util.function.Function;

@NullMarked
public class VariantGeoModel<T extends GeoAnimatable & BehaviourDriven> extends DefaultedEntityGeoModel<T> {

    public static final DataTicket<Integer> VARIANT = DataTicket.create("variant", Integer.class);

    private final Function<Integer, Identifier> texture;

    public VariantGeoModel(Identifier id) {
        super(id);
        this.texture = Util.memoize(variant -> buildFormattedTexturePath(id.withSuffix("_" + variant)));
    }

    @Override
    public void addAdditionalStateData(T animatable, @Nullable Object relatedObject, GeoRenderState renderState) {
        super.addAdditionalStateData(animatable, relatedObject, renderState);
        renderState.addGeckolibData(VARIANT, animatable.behaviour(VariantBehaviour.class).getVariant());
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return texture.apply(renderState.getOrDefaultGeckolibData(VARIANT, 0) + 1);
    }
}
