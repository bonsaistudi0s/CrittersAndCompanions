package io.github.bonsaistudi0s.crittersandcompanions.common.entity.brain;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.Level;

/**
 * Ground navigation that never runs while the mob is a passenger.
 *
 * Vanilla GroundPathNavigation.canUpdatePath() explicitly returns true for passengers, and
 * PathNavigation.tick() then resolves getGroundY() for the current path node via
 * Level.getBlockState(). If the mob was carried across chunks as a passenger, its stale path
 * can point into an unloaded chunk and force synchronous chunk generation on the server
 * thread. Stopping the path and skipping the tick while riding avoids that.
 */
public class CrittersGroundPathNavigation extends GroundPathNavigation {
    public CrittersGroundPathNavigation(Mob mob, Level level) {
        super(mob, level);
    }

    @Override
    protected boolean canUpdatePath() {
        return !this.mob.isPassenger() && super.canUpdatePath();
    }

    @Override
    public void tick() {
        if (this.mob.isPassenger()) {
            this.stop();
            return;
        }
        super.tick();
    }
}
