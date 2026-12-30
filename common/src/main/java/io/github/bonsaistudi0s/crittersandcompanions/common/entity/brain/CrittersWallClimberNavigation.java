package io.github.bonsaistudi0s.crittersandcompanions.common.entity.brain;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.level.Level;

/**
 * Wall-climbing navigation that never runs while the mob is a passenger.
 *
 * See {@link CrittersGroundPathNavigation} for why passenger navigation has to stop before
 * vanilla GroundPathNavigation reaches its block lookups.
 */
public class CrittersWallClimberNavigation extends WallClimberNavigation {
    public CrittersWallClimberNavigation(Mob mob, Level level) {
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
