package io.github.bonsaistudi0s.crittersandcompanions.client.renderer.geo.entity;

import io.github.bonsaistudi0s.crittersandcompanions.CrittersAndCompanions;
import io.github.bonsaistudi0s.crittersandcompanions.client.model.geo.AgingVariantGeoModel;
import io.github.bonsaistudi0s.crittersandcompanions.common.entity.JumpingSpiderEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NullMarked;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.base.BoneSnapshots;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.renderer.base.RenderPassInfo;

@NullMarked
public class JumpingSpiderRenderer<R extends LivingEntityRenderState & GeoRenderState> extends GeoEntityRenderer<JumpingSpiderEntity, R> {

    public JumpingSpiderRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new AgingVariantGeoModel<>(CrittersAndCompanions.createId("jumping_spider")));
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<R> renderPassInfo, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(renderPassInfo, snapshots);
        snapshots.get("head_rotation").ifPresent(head -> {
            head.setRotX(-renderPassInfo.renderState().xRot * Mth.DEG_TO_RAD);
            head.setRotY(-renderPassInfo.renderState().yRot * Mth.DEG_TO_RAD);
        });
    }
}
