package io.github.bonsaistudi0s.crittersandcompanions.common.mixin;

import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.HumanoidArm;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import io.github.bonsaistudi0s.crittersandcompanions.common.entity.GrapplingHookEntity;
import io.github.bonsaistudi0s.crittersandcompanions.common.extension.IBubbleState;
import io.github.bonsaistudi0s.crittersandcompanions.common.extension.IGrapplingState;
import io.github.bonsaistudi0s.crittersandcompanions.common.extension.ISilkLassoWhirlState;

@Mixin(AvatarRenderState.class)
public class AvatarRenderStateMixin implements IBubbleState, IGrapplingState, ISilkLassoWhirlState {

    @Unique
    private boolean cac$bubbleActive;

    @Unique
    private @Nullable HumanoidArm cac$lassoWhirlArm;
    @Unique
    private float cac$lassoWhirlTicks;
    @Unique
    private @Nullable HumanoidArm cac$thrownLassoArm;

    @Override
    public @Nullable HumanoidArm cac$getLassoWhirlArm() {
        return this.cac$lassoWhirlArm;
    }

    @Override
    public void cac$setLassoWhirlArm(@Nullable HumanoidArm arm) {
        this.cac$lassoWhirlArm = arm;
    }

    @Override
    public float cac$getLassoWhirlTicks() {
        return this.cac$lassoWhirlTicks;
    }

    @Override
    public void cac$setLassoWhirlTicks(float ticks) {
        this.cac$lassoWhirlTicks = ticks;
    }

    @Override
    public @Nullable HumanoidArm cac$getThrownLassoArm() {
        return this.cac$thrownLassoArm;
    }

    @Override
    public void cac$setThrownLassoArm(@Nullable HumanoidArm arm) {
        this.cac$thrownLassoArm = arm;
    }

    @Override
    public boolean isBubbleActive() {
        return this.cac$bubbleActive;
    }

    @Override
    public void setBubbleActive(boolean active) {
        this.cac$bubbleActive = active;
    }

    // TODO: dont use this, dont pass entities into rendering
    @Override
    public GrapplingHookEntity getHook() {
        return null;
    }

    @Override
    public void setHook(GrapplingHookEntity hook) {
    }
}
