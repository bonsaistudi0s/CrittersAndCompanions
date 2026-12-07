package io.github.bonsaistudi0s.crittersandcompanions.common.util;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

import org.jetbrains.annotations.Nullable;

import io.github.bonsaistudi0s.crittersandcompanions.common.item.SilkLassoItem;

public class SilkLassoTargetFinder {

    public static final double MIN_TARGETING_DISTANCE = 4.0D;
    public static final double MAX_TARGETING_DISTANCE = 24.0D;
    public static final int MIN_WINDUP_TICKS = 4;

    // ~12° cone around screen center (cos(12 deg) = ~0.9781)
    public static final double MIN_AIM_COSINE = 0.978D;

    public static double getTargetingDistance(int ticksUsed) {
        if (ticksUsed < MIN_WINDUP_TICKS) {
            return 0.0D;
        }

        var progress = Mth.clamp(
                (float) (ticksUsed - MIN_WINDUP_TICKS) / (float) (SilkLassoItem.FULL_CHARGE_TICKS - MIN_WINDUP_TICKS),
                0.0F,
                1.0F
        );

        return MIN_TARGETING_DISTANCE + progress * (MAX_TARGETING_DISTANCE - MIN_TARGETING_DISTANCE);
    }

    public static boolean isValidTarget(Player player, Entity entity) {
        if (entity == player || !entity.isAlive() || entity.isSpectator() || entity.isInvisible() || entity.isInvisibleTo(player)) {
            return false;
        }
        if (player.isPassengerOfSameVehicle(entity)) {
            return false;
        }
        if (!(entity instanceof Leashable leashable)) {
            return false;
        }
        if (leashable.getLeashHolder() == player) {
            return false;
        }
        return leashable.canBeLeashed();
    }

    public static boolean hasLineOfSight(Player player, Entity entity, Level level) {
        var eyePos = player.getEyePosition();
        var chestPos = entity.position().add(0.0D, entity.getBbHeight() * 0.6D, 0.0D);

        // raycast to chest
        var hit = level.clip(new ClipContext(
                eyePos, chestPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player
        ));
        if (hit.getType() == HitResult.Type.MISS) {
            return true;
        }

        // second check to head/eyes
        var headPos = entity.getEyePosition();
        var hitHead = level.clip(new ClipContext(
                eyePos, headPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player
        ));
        return hitHead.getType() == HitResult.Type.MISS;
    }

    @Nullable
    public static Entity findTarget(Player player, Level level, double maxDistance) {
        var eyePos = player.getEyePosition();
        var lookVec = player.getViewVector(1.0F).normalize();
        var reachEnd = eyePos.add(lookVec.scale(maxDistance));

        var searchBox = player.getBoundingBox().inflate(maxDistance);
        var candidates = level.getEntities(player, searchBox, e -> isValidTarget(player, e));

        Entity bestTarget = null;
        var bestScore = -Double.MAX_VALUE;

        for (var candidate : candidates) {
            var targetCenter = candidate.position().add(0.0D, candidate.getBbHeight() * 0.5D, 0.0D);
            var toTarget = targetCenter.subtract(eyePos);
            var dist = toTarget.length();

            if (dist > maxDistance || dist < 0.5D) {
                continue;
            }

            if (!hasLineOfSight(player, candidate, level)) {
                continue;
            }

            var targetBox = candidate.getBoundingBox();
            var dir = toTarget.scale(1.0D / dist);
            var dot = lookVec.dot(dir);

            var rayHit = targetBox.clip(eyePos, reachEnd);
            if (rayHit.isEmpty() && dot >= 0.85D) {
                var padding = Math.min(0.35D, dist * 0.06D);
                rayHit = targetBox.inflate(padding).clip(eyePos, reachEnd);
            }

            double score;
            if (rayHit.isPresent()) {
                var hitDist = rayHit.get().distanceTo(eyePos);
                // prioritize targets directly under crosshair
                score = 2000.0D - hitDist;
            } else {
                if (dot < MIN_AIM_COSINE) {
                    continue;
                }
                score = (dot * 1000.0D) - (dist * 10.0D);
            }

            if (score > bestScore) {
                bestScore = score;
                bestTarget = candidate;
            }
        }

        return bestTarget;
    }
}
