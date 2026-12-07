package io.github.bonsaistudi0s.crittersandcompanions.common.extension;

import net.minecraft.world.entity.HumanoidArm;

import org.jetbrains.annotations.Nullable;

public interface ISilkLassoWhirlState {
    @Nullable HumanoidArm cac$getLassoWhirlArm();
    void cac$setLassoWhirlArm(@Nullable HumanoidArm arm);

    float cac$getLassoWhirlTicks();
    void cac$setLassoWhirlTicks(float ticks);

    @Nullable HumanoidArm cac$getThrownLassoArm();
    void cac$setThrownLassoArm(@Nullable HumanoidArm arm);
}
