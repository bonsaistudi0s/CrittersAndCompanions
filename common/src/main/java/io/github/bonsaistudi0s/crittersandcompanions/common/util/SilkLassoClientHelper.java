package io.github.bonsaistudi0s.crittersandcompanions.common.util;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.Util;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import io.github.bonsaistudi0s.crittersandcompanions.common.entity.SilkLassoEntity;

/**
 * client-side helper for hiding the held silk lasso item while the player is charging it
 */
public final class SilkLassoClientHelper {

    private static final long THROW_HIDE_MILLIS = 650L;

    private static final List<SilkLassoEntity> THROWN_LASSOS = new ArrayList<>();

    private static int hiddenPlayerId = 0;
    private static HumanoidArm hiddenArm = HumanoidArm.RIGHT;
    private static long hiddenUntil = 0L;

    private SilkLassoClientHelper() {
    }

    public static HumanoidArm getArm(LivingEntity entity, InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? entity.getMainArm() : entity.getMainArm().getOpposite();
    }

    public static void onLassoCreated(SilkLassoEntity lasso) {
        THROWN_LASSOS.add(lasso);
    }

    public static void onLassoRemoved(SilkLassoEntity lasso) {
        THROWN_LASSOS.remove(lasso);
        var owner = lasso.getPlayerOwner();
        if (owner != null && hiddenPlayerId == owner.getId() && hiddenArm == lasso.getArm()) {
            hiddenUntil = 0L;
        }
    }

    public static void onThrow(Player player, HumanoidArm arm) {
        hideBriefly(player, arm, THROW_HIDE_MILLIS);
    }

    private static void hideBriefly(Player player, HumanoidArm arm, long millis) {
        hiddenPlayerId = player.getId();
        hiddenArm = arm;
        hiddenUntil = Util.getMillis() + millis;
    }

    public static boolean isLassoOut(Player player, HumanoidArm arm) {
        if (hiddenPlayerId == player.getId() && hiddenArm == arm && Util.getMillis() < hiddenUntil) {
            return true;
        }

        THROWN_LASSOS.removeIf(lasso -> lasso.isRemoved() || lasso.level() != player.level());
        for (var lasso : THROWN_LASSOS) {
            if (lasso.getArm() == arm && lasso.getOwner() == player) {
                return true;
            }
        }
        return false;
    }
}
