package io.github.bonsaistudi0s.crittersandcompanions.common.mixin;

import io.github.bonsaistudi0s.crittersandcompanions.common.entity.GrapplingHookEntity;
import io.github.bonsaistudi0s.crittersandcompanions.common.extension.IBubbleState;
import io.github.bonsaistudi0s.crittersandcompanions.common.extension.IGrapplingState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
public class AvatarRenderStateMixin implements IBubbleState, IGrapplingState {

    @Unique
    private boolean cac$bubbleActive;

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
