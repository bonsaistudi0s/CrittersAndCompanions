package io.github.bonsaistudi0s.crittersandcompanions.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.bonsaistudi0s.crittersandcompanions.CrittersAndCompanions;
import io.github.bonsaistudi0s.crittersandcompanions.client.model.GrapplingHookModel;
import io.github.bonsaistudi0s.crittersandcompanions.common.entity.GrapplingHookEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

public class GrapplingHookRenderer extends EntityRenderer<GrapplingHookEntity, GrapplingHookRenderer.GrapplingHookRenderState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(CrittersAndCompanions.createId("grappling_hook"), "main");
    private static final Identifier TEXTURE = CrittersAndCompanions.createId("textures/entity/grappling_hook.png");
    private final GrapplingHookModel hookModel;

    public GrapplingHookRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.hookModel = new GrapplingHookModel(context.bakeLayer(LAYER_LOCATION));
    }

    public static class GrapplingHookRenderState extends EntityRenderState {
        public Vec3 lineOriginOffset = Vec3.ZERO;
        public boolean isFocused;
    }

    @Override
    public @NonNull GrapplingHookRenderState createRenderState() {
        return new GrapplingHookRenderState();
    }

    private Vec3 getPlayerHandPos(Player player, float handAngle, float partialTick, GrapplingHookEntity entity) {
        int i = player.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
        if (!player.getMainHandItem().is(entity.getItem().getItem())) {
            i = -i;
        }

        if (this.entityRenderDispatcher.options.getCameraType().isFirstPerson() && player == Minecraft.getInstance().player) {
            double l = 960.0 / this.entityRenderDispatcher.options.fov().get();
            Vec3 vec3 = this.entityRenderDispatcher.camera.getNearPlane().getPointOnPlane(i * 0.825F, -0.08F).scale(l).yRot(handAngle * 0.5F).xRot(-handAngle * 0.7F);
            return player.getEyePosition(partialTick).add(vec3);
        } else {
            float f = Mth.lerp(partialTick, player.yBodyRotO, player.yBodyRot) * (float) (Math.PI / 180.0);
            double d = Mth.sin(f);
            double e = Mth.cos(f);
            float g = player.getScale();
            double h = i * 0.35 * g;
            double j = 0.8 * g;
            float k = player.isCrouching() ? -0.1875F : 0.0F;
            return player.getEyePosition(partialTick).add(-e * h - d * j, k - 0.45 * g, -d * h + e * j);
        }
    }

    @Override
    public void extractRenderState(@NonNull GrapplingHookEntity entity, @NonNull GrapplingHookRenderState renderState, float partialTicks) {
        super.extractRenderState(entity, renderState, partialTicks);
        Player player = (Player) entity.getOwner();
        renderState.isFocused = entity.isFocused();
        
        if (player == null || !renderState.isFocused) {
            renderState.lineOriginOffset = Vec3.ZERO;
        } else {
            float g = player.getAttackAnim(partialTicks);
            float h = Mth.sin(Mth.sqrt(g) * (float) Math.PI);
            Vec3 vec3 = this.getPlayerHandPos(player, h, partialTicks, entity);
            Vec3 vec32 = entity.getPosition(partialTicks).add(0.0, 0.4, 0.0);
            renderState.lineOriginOffset = vec3.subtract(vec32);
        }
    }

    private static void stringVertex(float p_174119_, float p_174120_, float p_174121_, VertexConsumer vertexConsumer, PoseStack.Pose pose, float p_174124_, float p_174125_, float lineWidth) {
        float f = p_174119_ * p_174124_;
        float f1 = p_174120_ * (p_174124_ * p_174124_ + p_174124_) * 0.5F + 0.25F;
        float f2 = p_174121_ * p_174124_;
        float f3 = p_174119_ * p_174125_ - f;
        float f4 = p_174120_ * (p_174125_ * p_174125_ + p_174125_) * 0.5F + 0.25F - f1;
        float f5 = p_174121_ * p_174125_ - f2;
        float f6 = Mth.sqrt(f3 * f3 + f4 * f4 + f5 * f5);
        f3 /= f6;
        f4 /= f6;
        f5 /= f6;
        vertexConsumer.addVertex(pose, f, f1, f2).setColor(193, 184, 205, 255).setNormal(pose, f3, f4, f5).setLineWidth(lineWidth);
    }

    @Override
    public void submit(GrapplingHookRenderState renderState, @NonNull PoseStack poseStack, @NonNull SubmitNodeCollector submitNodeCollector, @NonNull CameraRenderState cameraRenderState) {
        if (renderState.isFocused) {
            poseStack.pushPose();

            poseStack.pushPose();
            poseStack.translate(0.0D, -1.25D, 0.0D);
            submitNodeCollector.submitModel(
                this.hookModel,
                renderState,
                poseStack,
                RenderTypes.entityCutout(TEXTURE),
                renderState.lightCoords,
                OverlayTexture.NO_OVERLAY,
                renderState.outlineColor,
                null
            );
            poseStack.popPose();

            float f = (float)renderState.lineOriginOffset.x;
            float g = (float)renderState.lineOriginOffset.y;
            float h = (float)renderState.lineOriginOffset.z;

            float i = Minecraft.getInstance().getWindow().getAppropriateLineWidth();
            submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.lines(), (pose, vertexConsumer) -> {
                stringVertex(f, g, h, vertexConsumer, pose, 0.0F, 1.0F, i);
                stringVertex(f, g, h, vertexConsumer, pose, 1.0F, 2.0F, i);
            });

            poseStack.popPose();
        }
        super.submit(renderState, poseStack, submitNodeCollector, cameraRenderState);
    }
}
