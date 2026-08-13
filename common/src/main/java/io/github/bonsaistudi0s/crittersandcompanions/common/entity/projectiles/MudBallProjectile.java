package io.github.bonsaistudi0s.crittersandcompanions.common.entity.projectiles;

import io.github.bonsaistudi0s.crittersandcompanions.common.entity.WeevilEntity;
import io.github.bonsaistudi0s.crittersandcompanions.common.registry.CACEntities;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.manager.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public class MudBallProjectile extends ThrowableItemProjectile implements GeoEntity {

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public MudBallProjectile(EntityType<? extends MudBallProjectile> type, Level level) {
        super(type, level);
    }

    public MudBallProjectile(Level level, LivingEntity owner) {
        super(CACEntities.MUD_BALL.get(), level);
        setOwner(owner);
    }

    @Override
    public void registerControllers(AnimatableManager.@NonNull ControllerRegistrar controllers) {
    }

    @Override
    public @NonNull AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Nullable
    private ParticleOptions getParticle() {
        var stack = getItem();
        return stack.isEmpty() ? null : new ItemParticleOption(ParticleTypes.ITEM, stack);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id != 3) {
            return;
        }

        var particle = getParticle();
        if (particle == null) {
            return;
        }

        for (int i = 0; i < 8; ++i) {
            level().addParticle(particle, getX(), getY(), getZ(), 0, 0, 0);
        }
    }

    @Override
    protected void onHitEntity(@NotNull EntityHitResult result) {
        super.onHitEntity(result);

        var owner = getOwner();
        var target = result.getEntity();
        if (owner instanceof WeevilEntity weevilThrower && target instanceof LivingEntity livingTarget) {
            if (!weevilThrower.canAttack(livingTarget)) {
                return;
            }
        }

        if (this.level() instanceof ServerLevel serverLevel) {
            target.hurtServer(serverLevel, damageSources().thrown(this, owner), 3);
        }
    }

    @Override
    protected void onHit(@NotNull HitResult result) {
        super.onHit(result);
        if (!level().isClientSide()) {
            level().broadcastEntityEvent(this, (byte) 3);
            playSound(SoundEvents.MUD_BREAK, 1, 1);
            discard();
        }
    }

    @Override
    protected @NotNull Item getDefaultItem() {
        return Items.MUD;
    }
}
