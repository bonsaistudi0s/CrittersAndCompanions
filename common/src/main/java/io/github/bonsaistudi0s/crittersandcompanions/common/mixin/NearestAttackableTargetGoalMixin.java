package io.github.bonsaistudi0s.crittersandcompanions.common.mixin;

import io.github.bonsaistudi0s.crittersandcompanions.common.config.CACCommonConfig;
import io.github.bonsaistudi0s.crittersandcompanions.common.item.PearlNecklaceItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NearestAttackableTargetGoal.class)
public abstract class NearestAttackableTargetGoalMixin<T extends LivingEntity> extends TargetGoal {

    @Shadow
    protected TargetingConditions targetConditions;

    protected NearestAttackableTargetGoalMixin(Mob mob, boolean mustSee) {
        super(mob, mustSee);
    }

    @Inject(
            at = @At("RETURN"),
            method = "<init>(Lnet/minecraft/world/entity/Mob;Ljava/lang/Class;IZZLnet/minecraft/world/entity/ai/targeting/TargetingConditions$Selector;)V"
    )
    private void onInit(Mob mob, Class<T> targetType, int interval, boolean mustSee, boolean mustReach, TargetingConditions.Selector selector, CallbackInfo ci) {
        TargetingConditions.Selector necklaceRangeDebuffAppliedSelector = (target, level) -> PearlNecklaceItem.getWearing(target)
                .map(PearlNecklaceItem::getLevel)
                .map(lvl -> CACCommonConfig.HANDLER.instance().necklace.rangeDebuff(mob.getType(), lvl))
                .filter(it -> it > 0)
                .map(debuff -> getFollowDistance() - (getFollowDistance() * debuff))
                .map(range -> target.position().closerThan(mob.position(), range))
                .orElse(true);

        if (selector != null) {
            this.targetConditions.selector((target, level) -> selector.test(target, level) && necklaceRangeDebuffAppliedSelector.test(target, level));
        } else {
            this.targetConditions.selector(necklaceRangeDebuffAppliedSelector);
        }
    }
}
