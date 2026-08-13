package io.github.bonsaistudi0s.crittersandcompanions.common.entity.animation;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.FlyingAnimal;

import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NullMarked;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import io.github.bonsaistudi0s.crittersandcompanions.common.entity.brain.behaviour.BehaviourDriven;
import io.github.bonsaistudi0s.crittersandcompanions.common.entity.brain.behaviour.Behaviours;
import io.github.bonsaistudi0s.crittersandcompanions.common.entity.brain.behaviour.DancingBehaviour;
import io.github.bonsaistudi0s.crittersandcompanions.common.util.EntityUtils;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.object.PlayState;
import software.bernie.geckolib.animation.state.AnimationTest;

@NullMarked
public class BugAnimations<T extends LivingEntity & GeoAnimatable & BehaviourDriven> implements AnimationController.AnimationStateHandler<T> {

    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");
    private static final RawAnimation FLY_ANIM = RawAnimation.begin().thenLoop("fly");
    private static final RawAnimation SIT_ANIM = RawAnimation.begin().thenLoop("sit");

    protected static final int TRANSITION_TICK_TIME = 4;

    @Nullable
    private final DancingBehaviour dancingBehaviour;

    private final double motionThreshold;

    private final Set<String> triggeredAnimNames = new HashSet<>();

    public BugAnimations(Behaviours behaviours, double motionThreshold) {
        this.dancingBehaviour = behaviours.optional(DancingBehaviour.class).orElse(null);
        this.motionThreshold = motionThreshold;
    }

    public BugAnimations(Behaviours behaviours) {
        this(behaviours, 0.005);
    }

    public static <T extends LivingEntity & GeoAnimatable & BehaviourDriven> AnimationController<T> createController(T animatable, String... triggerableAnims) {
        return createController(new BugAnimations<>(animatable.getBehaviours(), 0.005), triggerableAnims);
    }

    public static <T extends LivingEntity & GeoAnimatable & BehaviourDriven> AnimationController<T> createController(T animatable, double motionThreshold, String... triggerableAnims) {
        return createController(new BugAnimations<>(animatable.getBehaviours(), motionThreshold), triggerableAnims);
    }

    public static <T extends LivingEntity & GeoAnimatable & BehaviourDriven> AnimationController<T> createController(BugAnimations<T> handler, String... triggerableAnims) {
        Map<String, RawAnimation> anims = new HashMap<>(triggerableAnims.length);
        for (var anim : triggerableAnims) {
            anims.put(anim, RawAnimation.begin().thenPlay(anim));
        }
        return createController(handler, anims);
    }

    public static <T extends LivingEntity & GeoAnimatable & BehaviourDriven> AnimationController<T> createController(BugAnimations<T> handler, Map<String, RawAnimation> triggerableAnims) {
        var controller = new AnimationController<T>("controller", TRANSITION_TICK_TIME, handler);
        if (!triggerableAnims.isEmpty()) {
            controller.receiveTriggeredAnimations();

            for (var entry : triggerableAnims.entrySet()) {
                handler.triggeredAnimNames.add(entry.getKey());
                controller.triggerableAnim(entry.getKey(), entry.getValue());
            }
        }

        return controller;
    }

    @Override
    public PlayState handle(AnimationTest<T> animatable) {
        var isTriggered = false;
        for (var name : this.triggeredAnimNames) {
            if (animatable.controller().isTriggeredAnimation(name)) {
                isTriggered = true;
                break;
            }
        }

        if (isTriggered && !animatable.controller().hasAnimationFinished()) {
            return PlayState.CONTINUE;
        }

        var custom = getCustomAnimation(animatable);
        if (custom != null) {
            animatable.controller().setAnimation(custom);
            return PlayState.CONTINUE;
        }

        animatable.controller().setAnimation(createAnimation(animatable));
        return PlayState.CONTINUE;
    }

    protected @Nullable RawAnimation getCustomAnimation(AnimationTest<T> animatable) {
        return null;
    }

    protected int getTransitionTicks(AnimationTest<T> animatable, RawAnimation targetAnimation) {
        if (animatable.isCurrentAnimation(SIT_ANIM)) {
            return 0;
        }

        return TRANSITION_TICK_TIME;
    }

    protected RawAnimation createAnimation(AnimationTest<T> animatable) {
        var controller = animatable.controller();

        if (animatable.animatable() instanceof FlyingAnimal animal && animal.isFlying()) {
            controller.setTransitionTicks(getTransitionTicks(animatable, FLY_ANIM));
            return FLY_ANIM;
        }

        if (dancingBehaviour != null && dancingBehaviour.isDancing()) {
            var danceAnim = RawAnimation.begin().thenLoop(dancingBehaviour.getDanceAnimationName());
            controller.setTransitionTicks(getTransitionTicks(animatable, danceAnim));
            return danceAnim;
        }

        if (animatable.animatable() instanceof TamableAnimal animal && animal.isInSittingPose()) {
            controller.setTransitionTicks(0);
            return SIT_ANIM;
        }

        if (EntityUtils.isMoving(animatable.animatable(), motionThreshold)) {
            controller.setTransitionTicks(getTransitionTicks(animatable, WALK_ANIM));
            return WALK_ANIM;
        }

        controller.setTransitionTicks(getTransitionTicks(animatable, IDLE_ANIM));
        return IDLE_ANIM;
    }
}
