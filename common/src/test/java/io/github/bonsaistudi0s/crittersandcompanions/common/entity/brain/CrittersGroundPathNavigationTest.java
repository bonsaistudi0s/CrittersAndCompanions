package io.github.bonsaistudi0s.crittersandcompanions.common.entity.brain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class CrittersGroundPathNavigationTest {
    @BeforeAll
    static void bootstrapMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static class TestNavigation extends CrittersGroundPathNavigation {
        TestNavigation(Mob mob, Level level) {
            super(mob, level);
        }

        void setPath(Path path) {
            this.path = path;
        }

        boolean canUpdatePathNow() {
            return this.canUpdatePath();
        }
    }

    @Test
    void passengerSkipsTickAndClearsStalePath() {
        Mob mob = mock(Mob.class);
        Level level = mock(Level.class);
        when(mob.isPassenger()).thenReturn(true);

        TestNavigation navigation = new TestNavigation(mob, level);
        navigation.setPath(mock(Path.class));

        assertFalse(navigation.canUpdatePathNow());
        navigation.tick();

        assertNull(navigation.getPath());
        verifyNoInteractions(level);
    }

    @Test
    void canUpdatePathStillDelegatesForNonPassenger() {
        Mob mob = mock(Mob.class);
        Level level = mock(Level.class);
        when(mob.isPassenger()).thenReturn(false);
        when(mob.onGround()).thenReturn(true);

        TestNavigation navigation = new TestNavigation(mob, level);

        assertTrue(navigation.canUpdatePathNow());
    }

    @Test
    void nonPassengerWithoutSupportingConditionsCannotUpdatePath() {
        Mob mob = mock(Mob.class);
        Level level = mock(Level.class);
        when(mob.isPassenger()).thenReturn(false);
        when(mob.onGround()).thenReturn(false);
        when(mob.isInLiquid()).thenReturn(false);

        TestNavigation navigation = new TestNavigation(mob, level);

        assertFalse(navigation.canUpdatePathNow());
    }
}
