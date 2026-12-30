package io.github.bonsaistudi0s.crittersandcompanions.common.entity.brain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.lang.reflect.Method;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class OtterNavigationTest {
    @BeforeAll
    static void bootstrapMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static class TestOtterNavigation extends OtterNavigation {
        TestOtterNavigation(Mob mob, Level level) {
            super(mob, level);
        }

        void setPath(Path path) {
            this.path = path;
        }

        void runFollowThePath() {
            this.followThePath();
        }

        boolean canUpdatePathNow() {
            return this.canUpdatePath();
        }
    }

    @Test
    void constructsWithMockedMobAndLevel() {
        Mob mob = mock(Mob.class);
        Level level = mock(Level.class);
        OtterNavigation navigation = new OtterNavigation(mob, level);
        assertNotNull(navigation);
    }

    @Test
    void passengerStopsTickWithoutTouchingWorld() {
        Mob mob = mock(Mob.class);
        Level level = mock(Level.class);
        when(mob.isPassenger()).thenReturn(true);

        TestOtterNavigation navigation = new TestOtterNavigation(mob, level);
        navigation.setPath(mock(Path.class));

        assertFalse(navigation.canUpdatePathNow());
        navigation.tick();

        assertNull(navigation.getPath());
        verifyNoInteractions(level);
    }

    @Test
    void passengerStopsPathFollowingWithoutTouchingWorld() {
        Mob mob = mock(Mob.class);
        Level level = mock(Level.class);
        when(mob.isPassenger()).thenReturn(true);

        TestOtterNavigation navigation = new TestOtterNavigation(mob, level);
        navigation.setPath(mock(Path.class));

        navigation.runFollowThePath();

        assertNull(navigation.getPath());
        verifyNoInteractions(level);
    }

    @Test
    void isStableDestinationRejectsUnloadedBlockWithoutBlockLookup() {
        Mob mob = mock(Mob.class);
        Level level = mock(Level.class);
        BlockPos pos = new BlockPos(1000, 64, 1000);
        when(level.isLoaded(pos)).thenReturn(false);

        TestOtterNavigation navigation = new TestOtterNavigation(mob, level);

        assertFalse(navigation.isStableDestination(pos));
        verify(level, never()).getBlockState(any());
    }

    @Test
    void catchFReturnsFalseWhenRayEntersUnloadedChunk() throws Exception {
        Mob mob = mock(Mob.class);
        Level level = mock(Level.class);
        when(level.isLoaded(any())).thenReturn(false);

        TestOtterNavigation navigation = new TestOtterNavigation(mob, level);
        Method catchF = OtterNavigation.class.getDeclaredMethod("catchF", Vec3.class, Vec3.class);
        catchF.setAccessible(true);

        boolean clear = (boolean) catchF.invoke(
                navigation,
                new Vec3(0.5D, 64.0D, 0.5D),
                new Vec3(5.5D, 64.0D, 0.5D)
        );

        assertFalse(clear);
        verify(level, never()).getBlockState(any());
    }

    @Test
    void dampRejectsUnloadedCurrentChunkWithoutFluidLookup() throws Exception {
        Mob mob = mock(Mob.class);
        Level level = mock(Level.class);
        BlockPos pos = new BlockPos(1000, 64, 1000);
        when(mob.blockPosition()).thenReturn(pos);
        when(level.isLoaded(pos)).thenReturn(false);

        TestOtterNavigation navigation = new TestOtterNavigation(mob, level);
        Method damp = OtterNavigation.class.getDeclaredMethod("damp");
        damp.setAccessible(true);

        assertFalse((boolean) damp.invoke(navigation));
        verify(level, never()).getFluidState(any());
        verify(level, never()).getBlockState(any());
    }
}
