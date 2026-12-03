package io.github.bonsaistudi0s.crittersandcompanions.common.entity;

import io.github.bonsaistudi0s.crittersandcompanions.CrittersAndCompanions;
import io.github.bonsaistudi0s.crittersandcompanions.common.entity.brain.behaviour.Behaviours;
import io.github.bonsaistudi0s.crittersandcompanions.common.entity.brain.behaviour.TameableBehaviour;
import io.github.bonsaistudi0s.crittersandcompanions.common.entity.brain.control.DragonflyMoveControl;
import io.github.bonsaistudi0s.crittersandcompanions.common.entity.brain.goal.FlyingAvoidEntityGoal;
import io.github.bonsaistudi0s.crittersandcompanions.common.entity.brain.goal.FlyingTamablePanicGoal;
import io.github.bonsaistudi0s.crittersandcompanions.common.item.DragonflyArmorItem;
import io.github.bonsaistudi0s.crittersandcompanions.common.registry.AnimalTags;
import io.github.bonsaistudi0s.crittersandcompanions.common.registry.CACEntities;
import io.github.bonsaistudi0s.crittersandcompanions.common.registry.CACTags;
import io.github.bonsaistudi0s.crittersandcompanions.common.util.EntityUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.AirAndWaterRandomPos;
import net.minecraft.world.entity.ai.util.HoverRandomPos;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.manager.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.object.PlayState;
import software.bernie.geckolib.animation.state.AnimationTest;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.EnumSet;
import java.util.Objects;

public class DragonflyEntity extends TamableAnimal implements GeoEntity {

    public static final AnimalTags TAGS = AnimalTags.create(CACEntities.DRAGONFLY.getKey());

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public DragonflyEntity(EntityType<? extends DragonflyEntity> entityType, Level level) {
        super(entityType, level);
        this.moveControl = new DragonflyMoveControl(this);
        this.setPathfindingMalus(PathType.COCOA, -1.0F);
        this.setPathfindingMalus(PathType.FENCE, -1.0F);
        EntityUtils.applyAwarenessMaluses(this);
    }

    @Override
    public void registerBehaviours(Behaviours behaviours) {
        behaviours.add(new TameableBehaviour(this, TAGS));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 4.0D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.FLYING_SPEED, 0.25D);
    }

    public static boolean checkDragonflySpawnRules(EntityType<DragonflyEntity> entityType, LevelAccessor levelAccessor, EntitySpawnReason spawnType, BlockPos blockPos, RandomSource random) {
        if (!levelAccessor.getBlockState(blockPos).isAir()) {
            return false;
        }

        var ignoreLight = EntitySpawnReason.ignoresLightRequirements(spawnType);
        var isLushCave = levelAccessor.getBiome(blockPos).is(CACTags.IS_LUSH);

        if (!isLushCave) {
            var seaLevel = levelAccessor.getSeaLevel();
            if (blockPos.getY() <= seaLevel - 10 || blockPos.getY() > seaLevel + 16 || !levelAccessor.canSeeSky(blockPos)) {
                return false;
            }
            if (!ignoreLight && levelAccessor.getRawBrightness(blockPos, 0) <= 8) {
                return false;
            }
        }

        var minY = Math.max(levelAccessor.getMinY(), blockPos.getY() - 20);
        var cursor = blockPos.mutable().move(0, -1, 0);
        while (cursor.getY() > minY && levelAccessor.getBlockState(cursor).isAir()) {
            cursor.move(0, -1, 0);
        }

        if (levelAccessor.getBlockState(cursor).is(Blocks.LILY_PAD) && cursor.getY() > levelAccessor.getMinY()) {
            cursor.move(0, -1, 0);
        }

        var isWater = levelAccessor.getFluidState(cursor).is(FluidTags.WATER);
        if (!isLushCave) {
            return isWater;
        }

        var hasLight = ignoreLight
                || (levelAccessor.getBrightness(LightLayer.SKY, blockPos) == 0
                        ? levelAccessor.getBrightness(LightLayer.BLOCK, blockPos) > 0
                        : levelAccessor.getRawBrightness(blockPos, 0) >= 5);
        var belowState = levelAccessor.getBlockState(cursor);
        return hasLight && (isWater || belowState.is(CACTags.BUG_SPAWN_GROUND) || belowState.is(BlockTags.BASE_STONE_OVERWORLD));
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new FlyingTamablePanicGoal(this, 1.25D));
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(3, new FlyingAvoidJumpingSpidersGoal(this, 8.0F, 1.0D, 1.2D));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.0D, 6.0F, 2.0F));
        this.goalSelector.addGoal(6, TAGS.temptGoal(this));
        this.goalSelector.addGoal(7, new RandomFlyGoal());
        this.goalSelector.addGoal(8, TAGS.sittingTemptGoal(this));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 8.0F));

        this.targetSelector.addGoal(0, new OwnerHurtByTargetGoal(this));
    }

    @Override
    protected int getBaseExperienceReward(@NonNull ServerLevel level) {
        return this.random.nextInt(2, 5);
    }

    @Override
    public void tick() {
        super.tick();
        this.setDeltaMovement(this.getDeltaMovement().multiply(1.0D, 0.6D, 1.0D));
    }

    @Override
    public float getWalkTargetValue(@NonNull BlockPos pos, @NonNull LevelReader level) {
        return !this.isTame() && level.getBiome(pos).is(Biomes.RIVER) ? 10.0F : 5.0F;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    protected void customServerAiStep(@NonNull ServerLevel level) {
        super.customServerAiStep(level);
        if (this.isOrderedToSit()) {
            this.setDeltaMovement(this.getDeltaMovement().subtract(0.0D, 0.16D, 0.0D));
        }
    }

    @Override
    public void travel(@NonNull Vec3 speed) {
        if (this.isEffectiveAi()) {
            this.moveRelative(this.getSpeed(), speed);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.8D));
        }
        this.calculateEntityAnimation(false);
    }

    @Override
    protected @NonNull PathNavigation createNavigation(@NonNull Level level) {
        var flyingPathNavigation = new FlyingPathNavigation(this, level);
        flyingPathNavigation.setCanFloat(true);
        return flyingPathNavigation;
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float damageMultiplier, @NonNull DamageSource damageSource) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, @NonNull BlockState state, @NonNull BlockPos pos) {
        super.checkFallDamage(y, onGround, state, pos);
    }

    @Override
    public @NonNull InteractionResult mobInteract(Player player, @NonNull InteractionHand hand) {
        var stack = player.getItemInHand(hand);

        if (isTame() && isOwnedBy(player)) {
            var success = InteractionResult.SUCCESS;

            if (stack.getItem() instanceof DragonflyArmorItem && getArmor().isEmpty()) {
                setArmor(stack.copy());
                stack.consume(1, player);
                playSound(SoundEvents.ARMOR_EQUIP_GENERIC.value(), 0.4F, 1.5F);

                return success;
            }

            if (stack.isEmpty() && player.isCrouching() && !getArmor().isEmpty()) {
                level().addFreshEntity(new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), this.getArmor().copy()));
                setArmor(ItemStack.EMPTY);
                playSound(SoundEvents.ITEM_PICKUP, 0.2F, 1.0F);

                return success;
            }
        }

        return super.mobInteract(player, hand);
    }

    @Override
    public void setTame(boolean tame, boolean sideEffects) {
        super.setTame(tame, sideEffects);
        var tameModifier = CrittersAndCompanions.createId("tamed_health_boost");
        if (tame && sideEffects) {
            getAttribute(Attributes.MAX_HEALTH)
                    .addOrReplacePermanentModifier(new AttributeModifier(tameModifier, 4.0, AttributeModifier.Operation.ADD_VALUE));
        } else {
            getAttribute(Attributes.MAX_HEALTH).removeModifier(tameModifier);
        }
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(TAGS.food());
    }

    @Override
    public AgeableMob getBreedOffspring(@NonNull ServerLevel level, @NonNull AgeableMob mob) {
        return null;
    }

    private PlayState predicate(AnimationTest<?> animatable) {
        if (this.isInSittingPose()) {
            animatable.controller().setAnimation(RawAnimation.begin().thenLoop("dragonfly_sit"));
        } else {
            animatable.controller().setAnimation(RawAnimation.begin().thenLoop("dragonfly_fly"));
        }
        return PlayState.CONTINUE;
    }

    public ItemStack getArmor() {
        return getBodyArmorItem();
    }

    public void setArmor(ItemStack armorItem) {
        setBodyArmorItem(armorItem);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>("controller", 0, this::predicate));
    }

    @Override
    public @NonNull AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public boolean requiresCustomPersistence() {
        return super.requiresCustomPersistence() || this.isTame();
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return !isTame() && !hasCustomName();
    }

    public class RandomFlyGoal extends Goal {
        private static final int horizontalRange = 14;
        private static final int verticalRange = 4;

        public RandomFlyGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return !DragonflyEntity.this.isOrderedToSit() && DragonflyEntity.this.navigation.isDone() && DragonflyEntity.this.random.nextInt(10) == 0;
        }

        @Override
        public void start() {
            var view = DragonflyEntity.this.getViewVector(0.0F);
            var randomPos = HoverRandomPos.getPos(DragonflyEntity.this, horizontalRange, verticalRange, view.x, view.z, 2, 3, 1);
            if (randomPos == null) {
                var y = DragonflyEntity.this.isInWater() ? 2 : -2;
                randomPos = AirAndWaterRandomPos.getPos(DragonflyEntity.this, horizontalRange, verticalRange, y, view.x, view.y, 2);
            }
            if (randomPos != null) {
                DragonflyEntity.this.navigation.moveTo(DragonflyEntity.this.navigation.createPath(BlockPos.containing(randomPos), 1), 1.0);
            }
        }
    }

    private static class FlyingAvoidJumpingSpidersGoal extends FlyingAvoidEntityGoal<JumpingSpiderEntity> {

        public FlyingAvoidJumpingSpidersGoal(PathfinderMob mob, float maxDistance, double walkSpeedModifier, double sprintSpeedModifier) {
            super(mob, JumpingSpiderEntity.class, maxDistance, walkSpeedModifier, sprintSpeedModifier);
        }

        private boolean shouldAvoid() {
            if (this.toAvoid == null) {
                return false;
            }

            var self = (DragonflyEntity) this.mob;
            var bothOwnedBySamePlayer = this.toAvoid.isTame() && self.isTame() && Objects.equals(this.toAvoid.getOwnerReference(), self.getOwnerReference());
            return !bothOwnedBySamePlayer;
        }

        @Override
        public boolean canUse() {
            return super.canUse() && shouldAvoid();
        }

        @Override
        public boolean canContinueToUse() {
            return super.canContinueToUse() && shouldAvoid();
        }
    }
}
