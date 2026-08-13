package io.github.bonsaistudi0s.crittersandcompanions.client.renderer.geo.entity;

import io.github.bonsaistudi0s.crittersandcompanions.CrittersAndCompanions;
import io.github.bonsaistudi0s.crittersandcompanions.client.model.geo.AgingVariantGeoModel;
import io.github.bonsaistudi0s.crittersandcompanions.common.entity.FerretEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NullMarked;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.base.BoneSnapshots;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.renderer.base.RenderPassInfo;

@NullMarked
public class FerretRenderer<R extends LivingEntityRenderState & GeoRenderState> extends GeoEntityRenderer<FerretEntity, R> {

    public FerretRenderer(EntityRendererProvider.Context manager) {
        super(manager, new AgingVariantGeoModel<>(CrittersAndCompanions.createId("ferret")));
        withRenderLayer(new FerretOverlayerLayer<>(this));
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<R> renderPassInfo, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(renderPassInfo, snapshots);
        
        snapshots.get("head").ifPresent(head -> {
            snapshots.get("head_rotation").ifPresent(neck -> {
                boolean moving = renderPassInfo.getOrDefaultGeckolibData(DataTickets.IS_MOVING, false);
                float pitch = -renderPassInfo.renderState().xRot;
                float yaw = -renderPassInfo.renderState().yRot;

                neck.setRotX(Math.min(20, pitch) * Mth.DEG_TO_RAD);
                if (pitch > 20 && !moving) head.setRotX((pitch - 30) * Mth.DEG_TO_RAD);
                neck.setRotZ(yaw * Mth.DEG_TO_RAD * -0.5F);
            });
        });
    }
}
