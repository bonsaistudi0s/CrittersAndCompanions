package io.github.bonsaistudi0s.crittersandcompanions.common.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

import io.github.bonsaistudi0s.crittersandcompanions.common.config.CACCommonConfig;
import io.github.bonsaistudi0s.crittersandcompanions.common.item.PearlNecklaceItem;
import io.github.bonsaistudi0s.crittersandcompanions.common.registry.CACBlocks;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {

    public LivingEntityMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Redirect(
            at = @At(
                    value = "INVOKE",
                    target = "net/minecraft/world/entity/LivingEntity.isInWater()Z"
            ),
            method = {
                    "shouldTravelInFluid",
                    "travelInFluid",
                    "travelFlying(Lnet/minecraft/world/phys/Vec3;FFF)V"
            }
    )
    private boolean redirectIsInWater(LivingEntity entity) {
        return this.isInWater() || this.getBlockStateOn().is(CACBlocks.SEA_BUNNY_SLIME_BLOCK.get());
    }

    @ModifyVariable(
            at = @At(value = "LOAD"),
            method = "aiStep()V",
            ordinal = 0
    )
    private boolean modifyWaterFlag(boolean flag) {
        return flag || this.getBlockStateOn().is(CACBlocks.SEA_BUNNY_SLIME_BLOCK.get());
    }

    @ModifyArg(
            method = "travelInWater",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;moveRelative(FLnet/minecraft/world/phys/Vec3;)V",
                    ordinal = 0
            )
    )
    private float modifySwimSpeed(float original) {
        return PearlNecklaceItem.getWearing(this.asLivingEntity())
                .map(PearlNecklaceItem::getLevel)
                .map(level -> original + (float) (original * (level * CACCommonConfig.HANDLER.instance().necklace.swimSpeed)))
                .orElse(original);
    }
}
