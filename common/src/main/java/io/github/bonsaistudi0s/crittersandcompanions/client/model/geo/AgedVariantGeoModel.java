package io.github.bonsaistudi0s.crittersandcompanions.client.model.geo;

import io.github.bonsaistudi0s.crittersandcompanions.common.entity.brain.behaviour.BehaviourDriven;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.AgeableMob;
import org.jspecify.annotations.NullMarked;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.base.GeoRenderState;

@NullMarked
public class AgedVariantGeoModel<T extends AgeableMob & GeoAnimatable & BehaviourDriven> extends AgingVariantGeoModel<T> {

    private final Identifier babyTexture;

    public AgedVariantGeoModel(Identifier id) {
        super(id);
        this.babyTexture = buildFormattedTexturePath(id.withPrefix("baby_"));
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        if (renderState.getOrDefaultGeckolibData(AgingGeoModel.IS_BABY, false)) return babyTexture;
        return super.getTextureResource(renderState);
    }
}
