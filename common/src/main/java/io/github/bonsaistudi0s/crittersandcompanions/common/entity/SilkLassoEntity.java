package io.github.bonsaistudi0s.crittersandcompanions.common.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import io.github.bonsaistudi0s.crittersandcompanions.common.item.SilkLassoItem;
import io.github.bonsaistudi0s.crittersandcompanions.common.registry.CACEntities;
import io.github.bonsaistudi0s.crittersandcompanions.common.registry.CACItems;
import io.github.bonsaistudi0s.crittersandcompanions.common.util.SilkLassoClientHelper;
import io.github.bonsaistudi0s.crittersandcompanions.common.util.SilkLeashUtil;

public class SilkLassoEntity extends ThrowableItemProjectile {

    private static final EntityDataAccessor<Integer> DATA_HOMING_TARGET_ID = SynchedEntityData.defineId(
            SilkLassoEntity.class, EntityDataSerializers.INT
    );
    private static final EntityDataAccessor<Boolean> DATA_RIGHT_ARM = SynchedEntityData.defineId(
            SilkLassoEntity.class, EntityDataSerializers.BOOLEAN
    );

    public static final double MAX_HORIZONTAL_DISTANCE = 24.0D;
    private static final double MAX_HORIZONTAL_DISTANCE_SQR = MAX_HORIZONTAL_DISTANCE * MAX_HORIZONTAL_DISTANCE;
    private static final double BASE_GRAVITY = 1.368D / MAX_HORIZONTAL_DISTANCE; // 0.057

    public SilkLassoEntity(EntityType<? extends SilkLassoEntity> entityType, Level level) {
        super(entityType, level);
        if (level.isClientSide()) {
            SilkLassoClientHelper.onLassoCreated(this);
        }
    }

    public SilkLassoEntity(Player owner, ItemStack stack, Level level, HumanoidArm arm) {
        super(CACEntities.SILK_LASSO.get(), owner, level, stack);
        this.entityData.set(DATA_RIGHT_ARM, arm == HumanoidArm.RIGHT);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NonNull Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_HOMING_TARGET_ID, 0);
        builder.define(DATA_RIGHT_ARM, true);
    }

    @Override
    protected boolean isLocalClientAuthoritative() {
        return true;
    }

    @Override
    public void onRemoval(@NonNull RemovalReason reason) {
        super.onRemoval(reason);
        if (this.level().isClientSide()) {
            SilkLassoClientHelper.onLassoRemoved(this);
        }
    }

    public HumanoidArm getArm() {
        return this.entityData.get(DATA_RIGHT_ARM) ? HumanoidArm.RIGHT : HumanoidArm.LEFT;
    }

    public @Nullable Player getPlayerOwner() {
        return this.getOwner() instanceof Player player ? player : null;
    }

    public void setHomingTarget(@Nullable Entity entity) {
        this.entityData.set(DATA_HOMING_TARGET_ID, entity != null ? entity.getId() : 0);
    }

    private void clearHomingTarget() {
        this.entityData.set(DATA_HOMING_TARGET_ID, 0);
    }

    @Override
    protected @NonNull Item getDefaultItem() {
        return CACItems.SILK_LASSO.get();
    }

    // sag increases with traveled distance
    public static double resolveGravity(double horizontalDistance) {
        var distRatio = Math.min(horizontalDistance / MAX_HORIZONTAL_DISTANCE, 1.25D);
        return BASE_GRAVITY * (1.0D + distRatio * distRatio * 0.85D);
    }

    @Override
    protected double getDefaultGravity() {
        var owner = this.getOwner();
        if (owner == null) {
            return BASE_GRAVITY;
        }
        var dx = this.getX() - owner.getX();
        var dz = this.getZ() - owner.getZ();
        return resolveGravity(Math.sqrt(dx * dx + dz * dz));
    }

    @Override
    protected boolean canHitEntity(@NonNull Entity target) {
        var owner = this.getOwner();
        if (target == owner) {
            return false;
        }
        if (owner != null && target.hasPassenger(owner)) {
            return false;
        }
        if (target instanceof Leashable leashable && leashable.getLeashHolder() == owner) {
            return false;
        }
        return super.canHitEntity(target);
    }

    @Override
    public void tick() {
        int homingId = this.entityData.get(DATA_HOMING_TARGET_ID);
        if (homingId != 0) {
            this.steerToTarget(this.level().getEntity(homingId));
        }

        if (!this.level().isClientSide() && this.tickCount > 1) {
            var catchTarget = this.findCatchTarget();
            if (catchTarget != null) {
                this.onHitEntity(new EntityHitResult(catchTarget));
                return;
            }
        }

        super.tick();

        if (this.level().isClientSide()) {
            return;
        }

        var owner = this.getOwner();
        if (owner == null || !owner.isAlive()) {
            this.discard();
            return;
        }

        var dx = this.getX() - owner.getX();
        var dz = this.getZ() - owner.getZ();
        if (dx * dx + dz * dz > MAX_HORIZONTAL_DISTANCE_SQR || this.tickCount > 100) {
            this.retract();
        }
    }

    private void retract() {
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.PLAYERS, 0.6F, 1.6F);
        this.discard();
    }

    private @Nullable Entity findCatchTarget() {
        var vel = this.getDeltaMovement();
        var speed = vel.length();
        if (speed < 1.0E-4D) {
            return null;
        }

        var dir = vel.scale(1.0D / speed);
        var center = this.getBoundingBox().getCenter();
        var rayEnd = center.add(dir.scale(speed + 0.90D));
        var lateralMargin = Math.min(0.18D, 0.06D + (this.tickCount - 1) * 0.03D);

        var candidates = this.level().getEntities(
                this,
                new AABB(center, rayEnd).inflate(lateralMargin),
                e -> this.canHitEntity(e) && e instanceof Leashable leashable && leashable.canBeLeashed()
        );

        Entity bestCandidate = null;
        var bestHitDistSqr = Double.MAX_VALUE;

        for (var candidate : candidates) {
            var targetBox = candidate.getBoundingBox();
            var hitDistSqr = Double.MAX_VALUE;

            if (targetBox.contains(center)) {
                hitDistSqr = 0.0D;
            } else {
                var directHit = targetBox.clip(center, rayEnd);
                if (directHit.isPresent()) {
                    hitDistSqr = center.distanceToSqr(directHit.get());
                } else {
                    var paddedHit = targetBox.inflate(lateralMargin).clip(center, rayEnd);
                    if (paddedHit.isPresent() && isApproachingBox(center, dir, targetBox)) {
                        hitDistSqr = center.distanceToSqr(paddedHit.get());
                    }
                }
            }

            if (hitDistSqr < bestHitDistSqr) {
                bestHitDistSqr = hitDistSqr;
                bestCandidate = candidate;
            }
        }
        return bestCandidate;
    }

    private static boolean isApproachingBox(Vec3 origin, Vec3 moveDir, AABB box) {
        var cx = Mth.clamp(origin.x, box.minX, box.maxX);
        var cy = Mth.clamp(origin.y, box.minY, box.maxY);
        var cz = Mth.clamp(origin.z, box.minZ, box.maxZ);
        var toClosest = new Vec3(cx - origin.x, cy - origin.y, cz - origin.z);
        var dist = toClosest.length();
        return dist < 1.0E-4D || moveDir.dot(toClosest.scale(1.0D / dist)) >= 0.75D;
    }

    private void steerToTarget(@Nullable Entity homingTarget) {
        var owner = this.getOwner();
        if (homingTarget == null || !homingTarget.isAlive() || homingTarget.isInvisible()
                || (homingTarget instanceof Leashable leashable && leashable.getLeashHolder() == owner)
                || (owner instanceof Player ownerPlayer && homingTarget.isInvisibleTo(ownerPlayer))) {
            this.clearHomingTarget();
            return;
        }

        var targetChest = homingTarget.position().add(0.0D, homingTarget.getBbHeight() * 0.65D, 0.0D);
        var toTarget = targetChest.subtract(this.position());
        var currentVel = this.getDeltaMovement();

        if (toTarget.dot(currentVel) < -0.1D) {
            // overshot the target
            this.clearHomingTarget();
            return;
        }

        var totalDist = toTarget.length();
        var currentSpeed = currentVel.length();
        if (totalDist <= 0.25D || currentSpeed <= 0.05D) {
            return;
        }

        var horizDist = Math.sqrt(toTarget.x * toTarget.x + toTarget.z * toTarget.z);
        var horizSpeed = Math.sqrt(currentVel.x * currentVel.x + currentVel.z * currentVel.z);
        var estimatedRemainingAirTicks = (horizSpeed > 0.08D) ? (horizDist / horizSpeed) : 4.0D;

        var gravityComp = 0.5D * this.getDefaultGravity() * estimatedRemainingAirTicks * estimatedRemainingAirTicks;
        var desiredDir = targetChest.add(0.0D, gravityComp, 0.0D).subtract(this.position()).normalize();

        var steerFactor = Mth.clamp(0.09D + (1.0D - Math.min(totalDist / 16.0D, 1.0D)) * 0.25D, 0.09D, 0.35D);
        this.setDeltaMovement(currentVel.scale(1.0D - steerFactor).add(desiredDir.scale(currentSpeed * steerFactor)));
    }

    private static void consumeOneLasso(Player player) {
        var lasso = CACItems.SILK_LASSO.get();
        if (player.getMainHandItem().is(lasso)) {
            player.getMainHandItem().shrink(1);
        } else if (player.getOffhandItem().is(lasso)) {
            player.getOffhandItem().shrink(1);
        } else {
            var inventory = player.getInventory();
            for (var slot = 0; slot < inventory.getContainerSize(); slot++) {
                var stack = inventory.getItem(slot);
                if (stack.is(lasso)) {
                    stack.shrink(1);
                    return;
                }
            }
        }
    }

    @Override
    protected void onHitEntity(@NotNull EntityHitResult result) {
        super.onHitEntity(result);
        if (this.level().isClientSide() || this.isRemoved()) {
            return;
        }
        this.clearHomingTarget();

        var target = result.getEntity();
        var owner = this.getOwner();
        if (target == owner || !(owner instanceof Player player) || !(target instanceof Leashable leashable) || !leashable.canBeLeashed() || leashable.getLeashHolder() == owner) {
            return;
        }

        this.pullTargetTowardsPlayer(player, target, leashable);
        SilkLassoItem.attachSilkLeash(leashable, player);
        if (!player.hasInfiniteMaterials()) {
            consumeOneLasso(player);
        }
        this.discard();
    }

    private void pullTargetTowardsPlayer(Player player, Entity target, Leashable leashable) {
        var toPlayer = player.position().subtract(target.position());
        var dist = toPlayer.length();
        if (dist <= 1.5D) {
            return;
        }

        this.level().playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.PLAYERS, 0.8F, 1.6F);

        var safeSnapDist = leashable.leashSnapDistance() * SilkLeashUtil.SILK_LEASH_DISTANCE_MULTIPLIER - 1.5D;
        if (dist > safeSnapDist) {
            var pullDist = dist - (safeSnapDist - 0.5D);
            var horizLen = Math.sqrt(toPlayer.x * toPlayer.x + toPlayer.z * toPlayer.z);
            Vec3 moveVec;
            if (horizLen > 0.001D) {
                var horizDir = new Vec3(toPlayer.x / horizLen, 0.0D, toPlayer.z / horizLen);
                var yLift = (target.onGround() && toPlayer.y >= -0.5D) ? 0.05D : Mth.clamp(toPlayer.y * (pullDist / dist), -2.0D, 2.0D);
                moveVec = horizDir.scale(pullDist).add(0.0D, yLift, 0.0D);
            } else {
                moveVec = toPlayer.normalize().scale(pullDist);
            }
            target.move(MoverType.SELF, moveVec);
            target.setDeltaMovement(toPlayer.normalize().scale(0.15D).add(0.0D, 0.05D, 0.0D));
            target.hurtMarked = true;
        } else {
            var strength = Mth.clamp(dist * 0.025D, 0.10D, 0.22D);
            target.setDeltaMovement(target.getDeltaMovement().add(toPlayer.normalize().scale(strength).add(0.0D, 0.05D, 0.0D)));
            target.hurtMarked = true;
        }
    }

    @Override
    protected void onHitBlock(@NotNull BlockHitResult result) {
        this.clearHomingTarget();

        super.onHitBlock(result);
        if (this.level().isClientSide() || !this.isAlive()) {
            return;
        }

        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.PLAYERS, 0.6F, 1.8F);
        this.discard();
    }
}
