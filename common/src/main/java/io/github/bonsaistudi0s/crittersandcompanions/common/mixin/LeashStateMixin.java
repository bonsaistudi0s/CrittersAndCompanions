package io.github.bonsaistudi0s.crittersandcompanions.common.mixin;

import net.minecraft.client.renderer.entity.state.EntityRenderState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import io.github.bonsaistudi0s.crittersandcompanions.common.extension.ISilkLeashRenderState;

@Mixin(EntityRenderState.LeashState.class)
public class LeashStateMixin implements ISilkLeashRenderState {

    @Unique
    private boolean cac$silk;

    @Override
    public boolean cac$isSilk() {
        return this.cac$silk;
    }

    @Override
    public void cac$setSilk(boolean silk) {
        this.cac$silk = silk;
    }
}
