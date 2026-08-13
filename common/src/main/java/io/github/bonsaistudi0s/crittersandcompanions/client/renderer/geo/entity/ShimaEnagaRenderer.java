package io.github.bonsaistudi0s.crittersandcompanions.client.renderer.geo.entity;

import io.github.bonsaistudi0s.crittersandcompanions.CrittersAndCompanions;
import io.github.bonsaistudi0s.crittersandcompanions.client.model.geo.AgingGeoModel;
import io.github.bonsaistudi0s.crittersandcompanions.common.entity.ShimaEnagaEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NullMarked;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.base.BoneSnapshots;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.renderer.base.RenderPassInfo;

@NullMarked
public class ShimaEnagaRenderer<R extends LivingEntityRenderState & GeoRenderState> extends GeoEntityRenderer<ShimaEnagaEntity, R> {

    public ShimaEnagaRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new AgingGeoModel<>(CrittersAndCompanions.createId("shima_enaga")));
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<R> renderPassInfo, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(renderPassInfo, snapshots);

        snapshots.get("head_rotation").ifPresent(head -> {
            head.setRotX(-(renderPassInfo.renderState().xRot + 10F) * Mth.DEG_TO_RAD * 0.6F);
            head.setRotY(-renderPassInfo.renderState().yRot * Mth.DEG_TO_RAD * 0.6F);
        });
    }
}
