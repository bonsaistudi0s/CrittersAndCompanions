package io.github.bonsaistudi0s.crittersandcompanions.client.renderer.geo.entity;

import io.github.bonsaistudi0s.crittersandcompanions.CrittersAndCompanions;
import io.github.bonsaistudi0s.crittersandcompanions.client.model.geo.AgingVariantGeoModel;
import io.github.bonsaistudi0s.crittersandcompanions.common.entity.StickBugEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.jspecify.annotations.NullMarked;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.base.GeoRenderState;

@NullMarked
public class StickBugRenderer<R extends LivingEntityRenderState & GeoRenderState> extends GeoEntityRenderer<StickBugEntity, R> {

    public StickBugRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new AgingVariantGeoModel<>(CrittersAndCompanions.createId("stick_bug")));
    }

    @Override
    public float getMotionAnimThreshold(StickBugEntity animatable) {
        return 0.01f;
    }
}
