package io.github.bonsaistudi0s.crittersandcompanions.common.util;

import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;

import io.github.bonsaistudi0s.crittersandcompanions.common.extension.ISilkLeashed;

public final class SilkLeashUtil {

    public static final double SILK_LEASH_DISTANCE_MULTIPLIER = 1.5D;

    private SilkLeashUtil() {
    }

    public static boolean isSilkLeashed(Object leashable) {
        return leashable instanceof ISilkLeashed silkLeashed && silkLeashed.cac$isSilkLeashed();
    }

    public static double scaleLeashDistance(Leashable leashable, double baseDistance) {
        return isSilkLeashed(leashable) ? baseDistance * SILK_LEASH_DISTANCE_MULTIPLIER : baseDistance;
    }

    public static boolean isSilkKnot(LeashFenceKnotEntity knot) {
        return Leashable.leashableLeashedTo(knot).stream().anyMatch(SilkLeashUtil::isSilkLeashed);
    }

    public static boolean canShareKnot(Leashable leashable, LeashFenceKnotEntity knot) {
        var knotMobs = Leashable.leashableLeashedTo(knot);
        return knotMobs.isEmpty() || knotMobs.stream().anyMatch(SilkLeashUtil::isSilkLeashed) == isSilkLeashed(leashable);
    }
}
