package io.github.bonsaistudi0s.crittersandcompanions.common.mixin;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import io.github.bonsaistudi0s.crittersandcompanions.common.extension.ISilkLassoWhirlState;
import io.github.bonsaistudi0s.crittersandcompanions.common.item.SilkLassoItem;

@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin extends HumanoidModel<AvatarRenderState> {

    public PlayerModelMixin(ModelPart root) {
        super(root);
    }

    @Inject(
            method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V",
            at = @At("TAIL")
    )
    private void cac$whirlLasso(AvatarRenderState state, CallbackInfo ci) {
        if (!(state instanceof ISilkLassoWhirlState whirlState) || whirlState.cac$getLassoWhirlArm() == null) {
            return;
        }

        var arm = whirlState.cac$getLassoWhirlArm();
        var isRight = (arm == HumanoidArm.RIGHT);
        var armPart = isRight ? this.rightArm : this.leftArm;

        var whirlTicks = whirlState.cac$getLassoWhirlTicks();
        var angle = whirlTicks * 0.70F;
        var chargeFactor = Mth.clamp(whirlTicks / SilkLassoItem.FULL_CHARGE_TICKS, 0.4F, 1.0F);

        armPart.xRot = -2.85F + Mth.sin(angle) * (0.16F * chargeFactor);
        if (isRight) {
            armPart.zRot = -0.35F + Mth.cos(angle) * (0.16F * chargeFactor);
            armPart.yRot = 0.30F + Mth.sin(angle) * (0.20F * chargeFactor);
        } else {
            armPart.zRot = 0.35F - Mth.cos(angle) * (0.16F * chargeFactor);
            armPart.yRot = -0.30F - Mth.sin(angle) * (0.20F * chargeFactor);
        }
    }
}
