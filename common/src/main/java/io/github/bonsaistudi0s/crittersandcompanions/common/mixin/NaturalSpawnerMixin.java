package io.github.bonsaistudi0s.crittersandcompanions.common.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.biome.MobSpawnSettings;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import io.github.bonsaistudi0s.crittersandcompanions.common.handler.LushCaveSpawnHandler;

@Mixin(NaturalSpawner.class)
public abstract class NaturalSpawnerMixin {

    @ModifyExpressionValue(method = "mobsAt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/ChunkGenerator;getMobsAt(Lnet/minecraft/core/Holder;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/entity/MobCategory;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/util/random/WeightedList;"))
    private static WeightedList<MobSpawnSettings.SpawnerData> crittersandcompanions$useLushCaveSpawns(WeightedList<MobSpawnSettings.SpawnerData> original) {
        var override = LushCaveSpawnHandler.getPotentialSpawnsOverride();
        return override != null ? override : original;
    }
}
