package io.github.bonsaistudi0s.crittersandcompanions.common.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.LeadItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import io.github.bonsaistudi0s.crittersandcompanions.common.entity.SilkLassoEntity;
import io.github.bonsaistudi0s.crittersandcompanions.common.extension.ISilkLeashed;
import io.github.bonsaistudi0s.crittersandcompanions.common.util.SilkLassoClientHelper;
import io.github.bonsaistudi0s.crittersandcompanions.common.util.SilkLassoTargetFinder;

public class SilkLassoItem extends Item {

    public static final int FULL_CHARGE_TICKS = 20;

    public SilkLassoItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NonNull InteractionResult interactLivingEntity(@NonNull ItemStack handStack, @NonNull Player player, @NonNull LivingEntity entity, @NonNull InteractionHand interactionHand) {
        if (!(entity instanceof Leashable leashable)) {
            return InteractionResult.PASS;
        }

        // let vanilla handle sneak-clicking a mob to attach the player's leashed mobs to it
        // (this interaction runs before vanilla's because of MobMixin)
        if (player.isSecondaryUseActive() && !Leashable.leashableLeashedTo(player).isEmpty()) {
            return InteractionResult.PASS;
        }

        if (leashable.getLeashHolder() == player) {
            if (!player.level().isClientSide()) {
                if (player.hasInfiniteMaterials()) {
                    leashable.removeLeash();
                } else {
                    leashable.dropLeash();
                }
                entity.gameEvent(GameEvent.ENTITY_INTERACT, player);
                entity.playSound(SoundEvents.LEAD_UNTIED);
            }
            return InteractionResult.SUCCESS.withoutItem();
        }

        if (leashable.canHaveALeashAttachedTo(player)) {
            if (player.level().isClientSide()) {
                return InteractionResult.CONSUME;
            }
            attachSilkLeash(leashable, player);
            if (!player.hasInfiniteMaterials()) {
                handStack.shrink(1);
            }
            return InteractionResult.SUCCESS_SERVER;
        }
        return InteractionResult.PASS;
    }

    public static void attachSilkLeash(Leashable leashable, Player player) {
        if (leashable.isLeashed()) {
            leashable.dropLeash();
        }
        leashable.setLeashedTo(player, true);
        if (leashable instanceof ISilkLeashed silkLeashed) {
            silkLeashed.cac$setSilkLeashed(true);
        }
        if (leashable instanceof Entity entity) {
            entity.playSound(SoundEvents.LEAD_TIED);
        }
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {
        var level = context.getLevel();
        var blockPos = context.getClickedPos();
        var blockState = level.getBlockState(blockPos);
        if (blockState.is(BlockTags.FENCES)) {
            var player = context.getPlayer();
            if (player == null || Leashable.leashableLeashedTo(player).isEmpty()) {
                return InteractionResult.PASS;
            }
            if (level.isClientSide()) {
                return InteractionResult.CONSUME;
            }
            return LeadItem.bindPlayerMobs(player, level, blockPos);
        }
        return InteractionResult.PASS;
    }

    @Override
    public @NotNull InteractionResult use(@NonNull Level level, Player player, @NonNull InteractionHand interactionHand) {
        player.startUsingItem(interactionHand);
        return InteractionResult.CONSUME;
    }

    @Override
    public int getUseDuration(@NonNull ItemStack itemStack, @NonNull LivingEntity livingEntity) {
        return 72000;
    }

    @Override
    public @NotNull ItemUseAnimation getUseAnimation(@NonNull ItemStack itemStack) {
        return ItemUseAnimation.SPEAR; // arm raised up
    }

    @Override
    public void onUseTick(@NonNull Level level, @NonNull LivingEntity livingEntity, @NonNull ItemStack stack, int remainingUseDuration) {
        var ticksUsed = this.getUseDuration(stack, livingEntity) - remainingUseDuration;
        if (ticksUsed > 0 && ticksUsed % 6 == 0) {
            var pitch = 0.7F + Math.min((float) ticksUsed / FULL_CHARGE_TICKS, 1.0F) * 0.5F;
            level.playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.2F, pitch);
        }
        if (ticksUsed == FULL_CHARGE_TICKS) {
            level.playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.PLAYERS, 0.40F, 1.6F);
        }
    }

    @Override
    public boolean releaseUsing(@NonNull ItemStack stack, @NonNull Level level, @NonNull LivingEntity livingEntity, int timeLeft) {
        if (livingEntity instanceof Player player) {
            var ticksUsed = this.getUseDuration(stack, livingEntity) - timeLeft;
            if (ticksUsed < 3) {
                return false;
            }

            var minChargeTicks = 3.0F;
            var charge = Mth.clamp((ticksUsed - minChargeTicks) / (FULL_CHARGE_TICKS - minChargeTicks), 0.0F, 1.0F);
            var speed = 0.35F + charge * 1.07F;
            var arm = SilkLassoClientHelper.getArm(player, player.getUsedItemHand());

            if (level.isClientSide()) {
                SilkLassoClientHelper.onThrow(player, arm);
            } else {
                var lasso = new SilkLassoEntity(player, stack, level, arm);

                var targetingDistance = SilkLassoTargetFinder.getTargetingDistance(ticksUsed);
                var homingTarget = (targetingDistance > 0.0D)
                        ? SilkLassoTargetFinder.findTarget(player, level, targetingDistance)
                        : null;

                if (homingTarget != null && homingTarget.isAlive()) {
                    shootTowardsHomingTarget(lasso, homingTarget, speed);
                } else {
                    var pitch = player.getXRot();
                    var loft = (4.0F + charge * 7.0F) * Mth.cos(pitch * (float) (Math.PI / 180.0));
                    pitch = Mth.clamp(pitch - loft, -90.0F, 90.0F);
                    lasso.shootFromRotation(player, pitch, player.getYRot(), 0.0F, speed, 1.0F);
                }

                level.addFreshEntity(lasso);
            }

            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.WIND_CHARGE_THROW, SoundSource.PLAYERS, 0.4F + charge * 0.2F, 0.5F);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.COBWEB_HIT, SoundSource.PLAYERS, 0.3F, 1.2F);
            player.awardStat(Stats.ITEM_USED.get(this));
            player.getCooldowns().addCooldown(stack, 10);
            return true;
        }
        return false;
    }

    private static void shootTowardsHomingTarget(SilkLassoEntity lasso, Entity homingTarget, float speed) {
        lasso.setHomingTarget(homingTarget);

        var startPos = lasso.position();
        var targetChest = homingTarget.position().add(0.0D, homingTarget.getBbHeight() * 0.65D, 0.0D);
        var diff = targetChest.subtract(startPos);

        var dx = diff.x;
        var dz = diff.z;
        var horizDist = Math.sqrt(dx * dx + dz * dz);
        var dy = diff.y;

        var minSpeedForDist = (float) Math.min(1.42F, 0.55F + (horizDist / SilkLassoEntity.MAX_HORIZONTAL_DISTANCE) * 0.87F);
        var launchSpeed = Math.max(speed, minSpeedForDist);

        var avgHorizontalSpeed = launchSpeed * 0.88D;
        var ticks = Mth.clamp((int) Math.ceil(horizDist / Math.max(avgHorizontalSpeed, 0.1D)), 4, 30);

        var effectiveGravity = SilkLassoEntity.resolveGravity(horizDist * 0.5D);
        var gravityDrop = 0.5D * effectiveGravity * ticks * ticks;

        var loftBonus = Math.min((horizDist / SilkLassoEntity.MAX_HORIZONTAL_DISTANCE) * 2.2D, 2.2D);
        var aimY = dy + gravityDrop + loftBonus;

        var aimDir = new Vec3(dx, aimY, dz).normalize();
        var initialMotion = aimDir.scale(launchSpeed);

        lasso.setDeltaMovement(initialMotion);
    }
}
