package io.github.bonsaistudi0s.crittersandcompanions.common.mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import io.github.bonsaistudi0s.crittersandcompanions.common.util.SilkLeashUtil;

@Mixin(LeashFenceKnotEntity.class)
public class LeashFenceKnotEntityMixin {

    // when trying to tie a silk lead to a vanilla leash knot (or vice-versa),
    // vanilla would hand all the knot's leashes to the player -> do nothing in this case
    @Inject(
            method = "interact",
            at = @At("HEAD"),
            cancellable = true
    )
    private void cac$ignoreMismatchedKnot(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        var knot = (LeashFenceKnotEntity) (Object) this;
        var playerMobs = Leashable.leashableLeashedTo(player);
        if (!playerMobs.isEmpty() && playerMobs.stream().noneMatch(mob -> SilkLeashUtil.canShareKnot(mob, knot))) {
            cir.setReturnValue(InteractionResult.CONSUME);
        }
    }
}
