package io.github.bonsaistudi0s.crittersandcompanions.common.mixin;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import io.github.bonsaistudi0s.crittersandcompanions.common.item.SilkLassoItem;
import io.github.bonsaistudi0s.crittersandcompanions.common.registry.CACItems;

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {

    @Inject(method = "getFieldOfViewModifier", at = @At("RETURN"), cancellable = true)
    private void modifySilkLassoFov(boolean isFirstPerson, float fovEffectScale, CallbackInfoReturnable<Float> cir) {
        var player = (AbstractClientPlayer) (Object) this;
        if (player.isUsingItem() && player.getUseItem().is(CACItems.SILK_LASSO.get())) {
            var progress = Math.min((float) player.getTicksUsingItem() / SilkLassoItem.FULL_CHARGE_TICKS, 1.0F);
            var zoom = 1.0F - Mth.square(progress) * 0.08F;
            cir.setReturnValue(cir.getReturnValue() * Mth.lerp(fovEffectScale, 1.0F, zoom));
        }
    }
}
