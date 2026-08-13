package io.github.bonsaistudi0s.crittersandcompanions.client.util;

import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.cache.model.GeoBone;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class AnimationUtils {

    public static Vector3f calculateInverseWorldRotation(GeoBone fixBone) {
        List<GeoBone> parents = new ArrayList<>();
        var current = fixBone.parent();
        while (current != null) {
            parents.add(current);
            current = current.parent();
        }

        Collections.reverse(parents);

        var worldRot = new Quaternionf();
        for (var parent : parents) {
            float rotX = parent.baseRotX();
            float rotY = parent.baseRotY();
            float rotZ = parent.baseRotZ();
            
            if (parent.frameSnapshot != null) {
                rotX += parent.frameSnapshot.getRotX();
                rotY += parent.frameSnapshot.getRotY();
                rotZ += parent.frameSnapshot.getRotZ();
            }

            var localRot = new Quaternionf()
                    .rotateX(rotX)
                    .rotateY(rotY)
                    .rotateZ(rotZ);

            worldRot.mul(localRot);
        }

        worldRot.invert();

        var invertedEulers = new Vector3f();
        worldRot.getEulerAnglesXYZ(invertedEulers);
        return invertedEulers;
    }

    public static AnimationController<?> getAnimationController(GeoAnimatable animatable, long instanceId, String controllerName) {
        return animatable.getAnimatableInstanceCache().getManagerForId(instanceId).getAnimationControllers().get(controllerName);
    }

    public static @Nullable String getCurrentAnimationName(GeoAnimatable animatable, long instanceId) {
        return getCurrentAnimationName(animatable, instanceId, "controller");
    }

    public static @Nullable String getCurrentAnimationName(GeoAnimatable animatable, long instanceId, String controllerName) {
        var controller = getAnimationController(animatable, instanceId, controllerName);
        if (controller == null) {
            return null;
        }

        var currentAnimation = controller.getCurrentAnimationPoint();
        if (currentAnimation == null) {
            return null;
        }

        return currentAnimation.animation().name();
    }
}
