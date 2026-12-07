package io.github.bonsaistudi0s.crittersandcompanions.common.mixin;

import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import io.github.bonsaistudi0s.crittersandcompanions.client.renderer.layer.SilkLassoSpinLayer;
import io.github.bonsaistudi0s.crittersandcompanions.common.extension.IBubbleState;
import io.github.bonsaistudi0s.crittersandcompanions.common.extension.ISilkLassoWhirlState;
import io.github.bonsaistudi0s.crittersandcompanions.common.registry.CACItems;
import io.github.bonsaistudi0s.crittersandcompanions.common.util.SilkLassoClientHelper;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin extends LivingEntityRenderer<Avatar, AvatarRenderState, PlayerModel> {

    public AvatarRendererMixin(EntityRendererProvider.Context context, PlayerModel model, float shadowRadius) {
        super(context, model, shadowRadius);
    }

    @Inject(
            method = "<init>",
            at = @At("RETURN")
    )
    private void cac$addSilkLassoSpinLayer(EntityRendererProvider.Context context, boolean useSlimModel, CallbackInfo ci) {
        this.addLayer(new SilkLassoSpinLayer((AvatarRenderer<?>)(Object)this));
    }

    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
            at = @At("RETURN")
    )
    public void cac$extractRenderState(Avatar avatar, AvatarRenderState state, float partialTicks, CallbackInfo ci) {
        if (avatar instanceof IBubbleState avatarBubbleState && state instanceof IBubbleState stateBubbleState) {
            stateBubbleState.setBubbleActive(avatarBubbleState.isBubbleActive());
        }

        if (state instanceof ISilkLassoWhirlState whirlState) {
            var whirlArm = avatar.isUsingItem() && avatar.getUseItem().is(CACItems.SILK_LASSO.get())
                    ? SilkLassoClientHelper.getArm(avatar, avatar.getUsedItemHand())
                    : null;
            whirlState.cac$setLassoWhirlArm(whirlArm);
            whirlState.cac$setLassoWhirlTicks(whirlArm != null ? avatar.getTicksUsingItem() + partialTicks : 0.0F);

            HumanoidArm thrownArm = null;
            if (avatar instanceof Player player) {
                if (SilkLassoClientHelper.isLassoOut(player, HumanoidArm.RIGHT)) {
                    thrownArm = HumanoidArm.RIGHT;
                } else if (SilkLassoClientHelper.isLassoOut(player, HumanoidArm.LEFT)) {
                    thrownArm = HumanoidArm.LEFT;
                }
            }
            whirlState.cac$setThrownLassoArm(thrownArm);
        }
    }
}
