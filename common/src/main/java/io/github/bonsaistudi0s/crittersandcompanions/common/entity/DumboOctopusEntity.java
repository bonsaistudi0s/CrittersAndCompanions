package io.github.bonsaistudi0s.crittersandcompanions.common.entity;

import io.github.bonsaistudi0s.crittersandcompanions.common.entity.brain.behaviour.Behaviours;
import io.github.bonsaistudi0s.crittersandcompanions.common.entity.brain.behaviour.VariantBehaviour;
import io.github.bonsaistudi0s.crittersandcompanions.common.extension.IBubbleState;
import io.github.bonsaistudi0s.crittersandcompanions.common.network.CACPacketHandler;
import io.github.bonsaistudi0s.crittersandcompanions.common.network.ClientboundBubbleStatePacket;
import io.github.bonsaistudi0s.crittersandcompanions.common.registry.CACItems;
import io.github.bonsaistudi0s.crittersandcompanions.common.registry.CACSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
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
import java.util.OptionalInt;

public class DumboOctopusEntity extends WaterAnimal implements GeoEntity, Bucketable {

    private static final EntityDataAccessor<Boolean> RESTING = SynchedEntityData.defineId(DumboOctopusEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(DumboOctopusEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FROM_BUCKET = SynchedEntityData.defineId(DumboOctopusEntity.class, EntityDataSerializers.BOOLEAN);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public int restTimer;
    protected boolean bubblingPlayer;
    protected ServerPlayer bubbledPlayer;

    public DumboOctopusEntity(EntityType<? extends DumboOctopusEntity> entityType, Level level) {
        super(entityType, level);
        this.moveControl = new DumboOctopusMoveControl(90, 90, 1.0F, 1.0F, false);
        this.lookControl = new SmoothSwimmingLookControl(this, 180);
    }

    @Override
    public void registerBehaviours(Behaviours behaviours) {
        behaviours.add(new VariantBehaviour(this, VARIANT, 4));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 14.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.06D);
    }

    @Override
    public boolean requiresCustomPersistence() {
        return super.requiresCustomPersistence() || this.fromBucket();
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return !this.fromBucket() && !this.hasCustomName();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NonNull Builder builder) {
        super.defineSynchedData(builder);
        builder.define(RESTING, false);
        builder.define(FROM_BUCKET, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new PanicGoal(this, 1.5D));
        this.goalSelector.addGoal(1, new BubblePlayerGoal());
        this.goalSelector.addGoal(2, new RandomSwimmingGoal(this, 1.0D, 40));
    }

    @Override
    protected void addAdditionalSaveData(@NonNull ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("Resting", this.isResting());
        output.putBoolean("FromBucket", this.fromBucket());
    }

    @Override
    protected void readAdditionalSaveData(@NonNull ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setResting(input.getBooleanOr("Resting", false));
        this.setFromBucket(input.getBooleanOr("FromBucket", false));
    }

    @Override
    public boolean fromBucket() {
        return this.entityData.get(FROM_BUCKET);
    }

    @Override
    public void setFromBucket(boolean fromBucket) {
        this.entityData.set(FROM_BUCKET, fromBucket);
    }

    @Override
    public void saveToBucketTag(@NonNull ItemStack bucketStack) {
        Bucketable.saveDefaultDataToBucketTag(this, bucketStack);
    }

    @Override
    public void loadFromBucketTag(@NonNull CompoundTag bucketCompound) {
        Bucketable.loadDefaultDataFromBucketTag(this, bucketCompound);
    }

    @Override
    public @NonNull ItemStack getBucketItemStack() {
        return new ItemStack(CACItems.DUMBO_OCTOPUS_BUCKET.get());
    }

    @Override
    public @NonNull SoundEvent getPickupSound() {
        return SoundEvents.BUCKET_FILL_AXOLOTL;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide() && !this.bubblingPlayer && this.isEffectiveAi()) {
            if (this.isInWater()) {
                if (this.isResting()) {
                    if (--this.restTimer <= 0) {
                        this.setResting(false);
                    }
                    this.setDeltaMovement(this.getDeltaMovement().subtract(0.0D, 0.01D, 0.0D));
                } else if (this.random.nextFloat() <= 0.001F) {
                    this.restTimer = this.random.nextInt(200, 601);
                    this.setResting(true);
                }
            } else {
                this.setResting(false);
            }
        }
    }

    @Override
    protected @NonNull PathNavigation createNavigation(@NonNull Level level) {
        return new WaterBoundPathNavigation(this, level);
    }

    @Override
    public void travel(@NonNull Vec3 speed) {
        if (this.isEffectiveAi() && this.isInWater()) {
            this.moveRelative(this.getSpeed(), speed);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9D));
        } else {
            super.travel(speed);
        }
    }

    @Override
    protected @NonNull InteractionResult mobInteract(@NonNull Player player, @NonNull InteractionHand interactionHand) {
        return Bucketable.bucketMobPickup(player, interactionHand, this).orElse(super.mobInteract(player, interactionHand));
    }

    private PlayState predicate(AnimationTest<?> event) {
        if (this.isResting()) {
            event.controller().setAnimation(RawAnimation.begin().thenLoop("dumbo_octopus_idle"));
        } else if (this.isInWater()) {
            event.controller().setAnimation(RawAnimation.begin().thenLoop("dumbo_octopus_swim"));
        } else {
            event.controller().setAnimation(RawAnimation.begin().thenLoop("dumbo_octopus_on_land"));
        }
        return PlayState.CONTINUE;
    }

    public void sendBubble(ServerPlayer player, boolean state) {
        if (!(player instanceof IBubbleState bubbleState)) return;

        bubbleState.setBubbleActive(state);
        CACPacketHandler.sendToTrackingAndSelf(player, new ClientboundBubbleStatePacket(state, player.getId(), state ? OptionalInt.of(getId()) : OptionalInt.empty()));
    }

    public ServerPlayer getBubbledPlayer() {
        return this.bubbledPlayer;
    }

    public boolean isResting() {
        return this.entityData.get(RESTING);
    }

    public void setResting(boolean resting) {
        this.entityData.set(RESTING, resting);
    }

    @Override
    protected void playStepSound(@NotNull BlockPos pos, @NotNull BlockState state) {
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>("controller", 4, this::predicate));
    }

    @Override
    public @NonNull AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    static class RandomSwimmingGoal extends net.minecraft.world.entity.ai.goal.RandomSwimmingGoal {
        private final DumboOctopusEntity dumboOctopus;

        public RandomSwimmingGoal(DumboOctopusEntity dumboOctopus, double speedModifier, int interval) {
            super(dumboOctopus, speedModifier, interval);
            this.dumboOctopus = dumboOctopus;
        }

        @Override
        public boolean canUse() {
            return !this.dumboOctopus.isResting() && super.canUse();
        }
    }

    class BubblePlayerGoal extends Goal {
        private final Level level;
        private final PathNavigation navigation;
        private int timeToRecalcPath;
        private boolean bubbleSent;

        public BubblePlayerGoal() {
            this.level = DumboOctopusEntity.this.level();
            this.navigation = DumboOctopusEntity.this.getNavigation();
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            ServerPlayer player = (ServerPlayer) level.getNearestPlayer(DumboOctopusEntity.this, 6.0D);
            if (player != null && player.getAirSupply() < 150) {
                DumboOctopusEntity.this.bubbledPlayer = player;
                return true;
            } else {
                return false;
            }
        }

        @Override
        public boolean canContinueToUse() {
            return DumboOctopusEntity.this.bubbledPlayer != null && DumboOctopusEntity.this.bubbledPlayer.isAlive() && DumboOctopusEntity.this.bubbledPlayer.getAirSupply() <= 150;
        }

        @Override
        public void start() {
            DumboOctopusEntity.this.bubblingPlayer = true;
            DumboOctopusEntity.this.setResting(false);
            this.timeToRecalcPath = 0;
        }

        @Override
        public void tick() {
            DumboOctopusEntity.this.getLookControl().setLookAt(DumboOctopusEntity.this.bubbledPlayer, 10.0F, (float) DumboOctopusEntity.this.getMaxHeadXRot());

            if (DumboOctopusEntity.this.distanceToSqr(DumboOctopusEntity.this.bubbledPlayer) > 4.0D) {
                this.timeToRecalcPath--;

                if (this.timeToRecalcPath <= 0) {
                    this.timeToRecalcPath = this.adjustedTickDelay(10);
                    if (!DumboOctopusEntity.this.isLeashed() && !DumboOctopusEntity.this.isPassenger()) {
                        this.navigation.moveTo(DumboOctopusEntity.this.bubbledPlayer, 2.0D);
                    }
                }
            } else {
                if (!this.bubbleSent) {
                    DumboOctopusEntity.this.sendBubble(DumboOctopusEntity.this.bubbledPlayer, true);
                    DumboOctopusEntity.this.level().playSound(null, DumboOctopusEntity.this.bubbledPlayer.getX(), DumboOctopusEntity.this.bubbledPlayer.getY(), DumboOctopusEntity.this.bubbledPlayer.getZ(), SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, SoundSource.PLAYERS, 1.0F, 1.0F);
                    this.bubbleSent = true;
                }
            }

            if (this.bubbleSent) {
                DumboOctopusEntity.this.bubbledPlayer.setAirSupply(150);
            }
        }

        @Override
        public void stop() {
            DumboOctopusEntity.this.bubblingPlayer = false;
            DumboOctopusEntity.this.sendBubble(DumboOctopusEntity.this.bubbledPlayer, false);
            this.bubbleSent = false;
            DumboOctopusEntity.this.level().playSound(null, DumboOctopusEntity.this.bubbledPlayer.getX(), DumboOctopusEntity.this.bubbledPlayer.getY(), DumboOctopusEntity.this.bubbledPlayer.getZ(), CACSounds.BUBBLE_POP.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            DumboOctopusEntity.this.bubbledPlayer = null;
            this.navigation.stop();
        }
    }

    class DumboOctopusMoveControl extends SmoothSwimmingMoveControl {
        public DumboOctopusMoveControl(int maxTurnX, int maxTurnY, float inWaterSpeedModifier, float outsideWaterSpeedModifier, boolean applyGravity) {
            super(DumboOctopusEntity.this, maxTurnX, maxTurnY, inWaterSpeedModifier, outsideWaterSpeedModifier, applyGravity);
        }

        @Override
        public void tick() {
            if (!DumboOctopusEntity.this.isResting()) {
                super.tick();
            }
        }
    }
}
