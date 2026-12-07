package io.github.bonsaistudi0s.crittersandcompanions.client.renderer.layer;

import static com.mojang.math.Constants.DEG_TO_RAD;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.NullMarked;

import io.github.bonsaistudi0s.crittersandcompanions.client.renderer.SilkLassoRenderer;
import io.github.bonsaistudi0s.crittersandcompanions.common.extension.ISilkLassoWhirlState;
import io.github.bonsaistudi0s.crittersandcompanions.common.item.SilkLassoItem;

/**
 * renders the silk lasso loop whirling above the player's head while charging the item
 */
@NullMarked
public class SilkLassoSpinLayer extends RenderLayer<AvatarRenderState, PlayerModel> {

    public SilkLassoSpinLayer(RenderLayerParent<AvatarRenderState, PlayerModel> renderer) {
        super(renderer);
    }

    @Override
    public void submit(
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int packedLight,
            AvatarRenderState state,
            float yRot,
            float xRot
    ) {
        if (!(state instanceof ISilkLassoWhirlState whirlState)) {
            return;
        }
        var arm = whirlState.cac$getLassoWhirlArm();
        if (arm == null) {
            return;
        }

        var model = this.getParentModel();
        var isRight = (arm == HumanoidArm.RIGHT);
        var side = isRight ? 1.0F : -1.0F;
        var whirlTicks = whirlState.cac$getLassoWhirlTicks();

        poseStack.pushPose();
        model.root().translateAndRotate(poseStack);

        var armPart = model.getArm(arm);
        var handPos = new Quaternionf()
                .rotationZYX(armPart.zRot, armPart.yRot, armPart.xRot)
                .transform(new Vector3f(0.0F, 10.0F / 16.0F, 0.0F))
                .add(armPart.x / 16.0F, armPart.y / 16.0F, armPart.z / 16.0F);

        // subtle orbit of the loop's center above the head
        var orbitAngle = side * whirlTicks * 0.70F;
        var orbitRadius = 0.045F;
        var center = new Vector3f(
                -side * 0.16F + Mth.cos(orbitAngle) * orbitRadius,
                -0.82F + model.head.y / 16.0F + Mth.sin(orbitAngle * 2.0F) * 0.015F,
                0.02F + model.head.z / 16.0F + Mth.sin(orbitAngle) * orbitRadius
        );

        // expand the loop slightly as the charge builds
        var charge = Mth.clamp(whirlTicks / SilkLassoItem.FULL_CHARGE_TICKS, 0.0F, 1.0F);
        var radius = 0.35F + 0.445F * charge;

        var loopRot = new Quaternionf()
                .rotationX(7.0F * DEG_TO_RAD)
                .rotateZ(-side * 4.0F * DEG_TO_RAD)
                .rotateY(side * ((whirlTicks * 40.0F) % 360.0F) * DEG_TO_RAD);

        poseStack.pushPose();
        poseStack.translate(center.x, center.y, center.z);
        poseStack.mulPose(loopRot);
        SilkLassoRenderer.submitLoop(poseStack, submitNodeCollector, radius, packedLight);
        poseStack.popPose();

        var knotPos = loopRot.transform(new Vector3f(radius, 0.0F, 0.0F)).add(center);
        SilkLassoRenderer.submitRope(poseStack, submitNodeCollector, handPos, knotPos, 0.0F, 0.04F, 6, packedLight, packedLight);

        poseStack.popPose();
    }
}
