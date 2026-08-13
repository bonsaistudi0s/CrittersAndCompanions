package io.github.bonsaistudi0s.crittersandcompanions.client.model.geo;

import io.github.bonsaistudi0s.crittersandcompanions.common.entity.brain.behaviour.BehaviourDriven;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.AgeableMob;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.constant.dataticket.DataTicket;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.base.GeoRenderState;

import java.util.function.Function;

@NullMarked
public class AgingGeoModel<T extends AgeableMob & GeoAnimatable & BehaviourDriven> extends DefaultedEntityGeoModel<T> {

    public static final DataTicket<Boolean> IS_BABY = DataTicket.create("is_baby", Boolean.class);

    public static Identifier[] createResources(Identifier id, Function<Identifier, Identifier> factory) {
        return new Identifier[]{
                factory.apply(id),
                factory.apply(id.withPrefix("baby_"))
        };
    }

    private final Identifier[] textures;
    private final Identifier[] animations;
    private final Identifier[] models;

    public AgingGeoModel(Identifier id) {
        super(id);
        this.textures = createResources(id, this::buildFormattedTexturePath);
        this.animations = createResources(id, this::buildFormattedAnimationPath);
        this.models = createResources(id, this::buildFormattedModelPath);
    }

    @Override
    public void addAdditionalStateData(T animatable, @Nullable Object relatedObject, GeoRenderState renderState) {
        super.addAdditionalStateData(animatable, relatedObject, renderState);
        renderState.addGeckolibData(IS_BABY, animatable.isBaby());
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return renderState.getOrDefaultGeckolibData(IS_BABY, false) ? textures[1] : textures[0];
    }

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return renderState.getOrDefaultGeckolibData(IS_BABY, false) ? models[1] : models[0];
    }

    @Override
    public Identifier getAnimationResource(T entity) {
        return entity.isBaby() ? animations[1] : animations[0];
    }
}
