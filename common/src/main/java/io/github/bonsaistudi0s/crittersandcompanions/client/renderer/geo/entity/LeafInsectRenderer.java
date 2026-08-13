package io.github.bonsaistudi0s.crittersandcompanions.client.renderer.geo.entity;

import io.github.bonsaistudi0s.crittersandcompanions.CrittersAndCompanions;
import io.github.bonsaistudi0s.crittersandcompanions.client.model.geo.AgingVariantGeoModel;
import io.github.bonsaistudi0s.crittersandcompanions.common.entity.LeafInsectEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NullMarked;
import software.bernie.geckolib.constant.dataticket.DataTicket;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.base.BoneSnapshots;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.renderer.base.RenderPassInfo;

@NullMarked
public class LeafInsectRenderer<R extends LivingEntityRenderState & GeoRenderState> extends GeoEntityRenderer<LeafInsectEntity, R> {

    public static final DataTicket<Float> LOOK_BLEND_WEIGHT = DataTicket.create("look_blend_weight", Float.class);

    public LeafInsectRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new AgingVariantGeoModel<>(CrittersAndCompanions.createId("leaf_insect")));
    }

    @SuppressWarnings("OverrideOnly")
    @Override
    public void extractRenderState(LeafInsectEntity entity, R entityRenderState, float partialTick) {
        super.extractRenderState(entity, entityRenderState, partialTick);
        var lerpedWeight = Mth.lerp(partialTick, entity.lookBlendWeightO, entity.lookBlendWeight);
        entityRenderState.addGeckolibData(LOOK_BLEND_WEIGHT, lerpedWeight);
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<R> renderPassInfo, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(renderPassInfo, snapshots);

        snapshots.get("head_rotation").ifPresent(head -> {
            var proceduralPitch = -renderPassInfo.renderState().xRot * Mth.DEG_TO_RAD;
            var proceduralYaw = -renderPassInfo.renderState().yRot * Mth.DEG_TO_RAD;

            float lerpedWeight = renderPassInfo.renderState().getOrDefaultGeckolibData(LOOK_BLEND_WEIGHT, 0f);

            if (lerpedWeight < 0.99f) {
                var animationPitch = head.getRotX();
                var animationYaw = head.getRotY();

                head.setRotX(Mth.lerp(lerpedWeight, animationPitch, proceduralPitch));
                head.setRotY(Mth.lerp(lerpedWeight, animationYaw, proceduralYaw));
            } else {
                head.setRotX(proceduralPitch);
                head.setRotY(proceduralYaw);
            }
        });
    }
}
