package io.github.bonsaistudi0s.crittersandcompanions.common.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.world.entity.PathfinderMob;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import io.github.bonsaistudi0s.crittersandcompanions.common.util.SilkLeashUtil;

@Mixin(PathfinderMob.class)
public abstract class PathfinderMobMixin {

    @WrapOperation(
            method = "whenLeashedTo",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/PathfinderMob;leashElasticDistance()D"
            )
    )
    private double cac$scaleHomeElasticDistance(PathfinderMob instance, Operation<Double> original) {
        return SilkLeashUtil.scaleLeashDistance(instance, original.call(instance));
    }
}
