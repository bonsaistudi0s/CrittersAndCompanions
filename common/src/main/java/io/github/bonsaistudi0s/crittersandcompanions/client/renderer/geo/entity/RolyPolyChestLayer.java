package io.github.bonsaistudi0s.crittersandcompanions.client.renderer.geo.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.bonsaistudi0s.crittersandcompanions.CrittersAndCompanions;
import io.github.bonsaistudi0s.crittersandcompanions.client.model.geo.RolyPolyChestModel;
import io.github.bonsaistudi0s.crittersandcompanions.common.entity.RolyPolyEntity;
import io.github.bonsaistudi0s.crittersandcompanions.common.entity.brain.behaviour.ChestBehaviour;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import software.bernie.geckolib.animation.state.BoneSnapshot;
import software.bernie.geckolib.cache.model.BakedGeoModel;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.renderer.base.GeoRenderer;
import software.bernie.geckolib.renderer.base.RenderPassInfo;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

@NullMarked
public class RolyPolyChestLayer<R extends LivingEntityRenderState & GeoRenderState> extends GeoRenderLayer<RolyPolyEntity, Void, R> {

    private final GeoModel<RolyPolyEntity> chestModel;

    public RolyPolyChestLayer(GeoRenderer<RolyPolyEntity, Void, R> renderer) {
        super(renderer);
        this.chestModel = new RolyPolyChestModel();
    }

    @Override
    public void addRenderData(RolyPolyEntity animatable, @Nullable Void relatedObject, R renderState, float partialTick) {
        renderState.addGeckolibData(DataTickets.ACTIVE, animatable.behaviour(ChestBehaviour.class).hasChest());
    }

    @SuppressWarnings("UnstableApiUsage")
    @Override
    public void submitRenderTask(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
        if (!renderPassInfo.renderState().getOrDefaultGeckolibData(DataTickets.ACTIVE, false)) {
            return;
        }

        R renderState = renderPassInfo.renderState();
        BakedGeoModel chestBakedModel = chestModel.getBakedModel(chestModel.getModelResource(renderState));

        RenderType renderType = RenderTypes.entityCutoutNoCull(this.chestModel.getTextureResource(renderState));
        int color = renderPassInfo.renderColor();

        renderTasks.submitCustomGeometry(renderPassInfo.poseStack(), renderType, (pose, vertexConsumer) -> {
            PoseStack poseStack = renderPassInfo.poseStack();
            poseStack.pushPose();
            poseStack.last().set(pose);

            renderPassInfo.renderPosed(() -> {
                // sync bones with main model's body
                for (var chestBone : chestBakedModel.boneLookup().get().values()) {
                    renderPassInfo.model().getBone(chestBone.name()).ifPresent(mainBone -> {
                        if (mainBone.frameSnapshot != null) {
                            if (chestBone.frameSnapshot == null) {
                                chestBone.frameSnapshot = BoneSnapshot.create(chestBone);
                            }
                            chestBone.frameSnapshot.setTranslation(mainBone.frameSnapshot.getTranslateX(), mainBone.frameSnapshot.getTranslateY(), mainBone.frameSnapshot.getTranslateZ());
                            chestBone.frameSnapshot.setRotation(mainBone.frameSnapshot.getRotX(), mainBone.frameSnapshot.getRotY(), mainBone.frameSnapshot.getRotZ());
                            chestBone.frameSnapshot.setScale(mainBone.frameSnapshot.getScaleX(), mainBone.frameSnapshot.getScaleY(), mainBone.frameSnapshot.getScaleZ());
                            chestBone.frameSnapshot.skipRender(mainBone.frameSnapshot.isHidden());
                            chestBone.frameSnapshot.skipChildrenRender(mainBone.frameSnapshot.areChildrenHidden());
                        } else if (chestBone.frameSnapshot != null) {
                            chestBone.frameSnapshot.cleanup();
                        }
                    });
                }

                try {
                    chestBakedModel.render(renderPassInfo, vertexConsumer, renderPassInfo.packedLight(), renderPassInfo.packedOverlay(), color);
                } finally {
                    for (var chestBone : chestBakedModel.boneLookup().get().values()) {
                        if (chestBone.frameSnapshot != null) {
                            chestBone.frameSnapshot.cleanup();
                        }
                    }
                }
            });

            poseStack.popPose();
        });
    }
}
