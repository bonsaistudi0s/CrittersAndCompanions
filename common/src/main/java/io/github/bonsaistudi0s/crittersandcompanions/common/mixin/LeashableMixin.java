package io.github.bonsaistudi0s.crittersandcompanions.common.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.level.ItemLike;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import io.github.bonsaistudi0s.crittersandcompanions.common.extension.ISilkLeashed;
import io.github.bonsaistudi0s.crittersandcompanions.common.registry.CACItems;
import io.github.bonsaistudi0s.crittersandcompanions.common.util.SilkLeashUtil;

@Mixin(Leashable.class)
public interface LeashableMixin {

    @WrapOperation(
            method = "canHaveALeashAttachedTo",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Leashable;leashSnapDistance()D"
            )
    )
    default double cac$scaleAttachSnapDistance(Leashable instance, Operation<Double> original) {
        return SilkLeashUtil.scaleLeashDistance(instance, original.call(instance));
    }

    @WrapOperation(
            method = "tickLeash",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Leashable;leashSnapDistance()D"
            )
    )
    private static double cac$scaleTickSnapDistance(Leashable instance, Operation<Double> original) {
        return SilkLeashUtil.scaleLeashDistance(instance, original.call(instance));
    }

    @WrapOperation(
            method = { "tickLeash", "computeElasticInteraction" },
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Leashable;leashElasticDistance()D"
            )
    )
    private static double cac$scaleElasticDistance(Leashable instance, Operation<Double> original) {
        return SilkLeashUtil.scaleLeashDistance(instance, original.call(instance));
    }

    @Inject(
            method = "canHaveALeashAttachedTo",
            at = @At("HEAD"),
            cancellable = true
    )
    default void cac$preventMixedKnotAttachment(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof LeashFenceKnotEntity knot && !SilkLeashUtil.canShareKnot((Leashable) this, knot)) {
            cir.setReturnValue(false);
        }
    }

    @ModifyArg(
            method = "dropLeash(Lnet/minecraft/world/entity/Entity;ZZ)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;spawnAtLocation(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/ItemLike;)Lnet/minecraft/world/entity/item/ItemEntity;"
            )
    )
    private static ItemLike dropCustomSilkLead(ItemLike original, @Local(argsOnly = true) Entity entity) {
        if (entity instanceof ISilkLeashed silkLeashed && silkLeashed.cac$isSilkLeashed()) {
            return CACItems.SILK_LASSO.get();
        }
        return original;
    }

    @Inject(
            method = "dropLeash(Lnet/minecraft/world/entity/Entity;ZZ)V",
            at = @At("TAIL")
    )
    private static void clearSilkLeashOnDrop(Entity entity, boolean broadcastPacket, boolean dropItem, CallbackInfo ci) {
        if (!entity.level().isClientSide() && entity instanceof ISilkLeashed silkLeashed) {
            silkLeashed.cac$setSilkLeashed(false);
        }
    }

    @ModifyArg(
            method = "restoreLeashFromSave(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Leashable$LeashData;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;spawnAtLocation(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/ItemLike;)Lnet/minecraft/world/entity/item/ItemEntity;"
            )
    )
    private static ItemLike dropCustomSilkLeadOnRestoreFail(ItemLike original, @Local(argsOnly = true) Entity entity) {
        if (entity instanceof ISilkLeashed silkLeashed && silkLeashed.cac$isSilkLeashed()) {
            return CACItems.SILK_LASSO.get();
        }
        return original;
    }

    @Inject(
            method = "restoreLeashFromSave(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Leashable$LeashData;)V",
            at = @At("TAIL")
    )
    private static void clearSilkLeashOnRestoreFail(Entity entity, Leashable.LeashData leashData, CallbackInfo ci) {
        if (!entity.level().isClientSide() && entity instanceof Leashable leashable && leashable.getLeashData() == null) {
            if (entity instanceof ISilkLeashed silkLeashed) {
                silkLeashed.cac$setSilkLeashed(false);
            }
        }
    }
}
