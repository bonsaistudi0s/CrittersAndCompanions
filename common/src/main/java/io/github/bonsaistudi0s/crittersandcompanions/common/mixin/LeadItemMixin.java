package io.github.bonsaistudi0s.crittersandcompanions.common.mixin;

import java.util.List;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.item.LeadItem;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LeadItem.class)
public class LeadItemMixin {

    // vanilla plays a leash sound unconditionally, but we need to check if a leash can be attached to a knot first
    // (can't attach a silk lead to a vanilla leash knot)
    @WrapOperation(
            method = "bindPlayerMobs",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/decoration/LeashFenceKnotEntity;playPlacementSound()V"
            )
    )
    private static void cac$onlyPlaySoundIfAnyMobAttaches(LeashFenceKnotEntity knot, Operation<Void> original, @Local List<Leashable> leashables) {
        if (leashables.stream().anyMatch(leashable -> leashable.canHaveALeashAttachedTo(knot))) {
            original.call(knot);
        }
    }
}
