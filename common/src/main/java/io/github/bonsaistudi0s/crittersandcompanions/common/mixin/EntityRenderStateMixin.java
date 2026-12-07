package io.github.bonsaistudi0s.crittersandcompanions.common.mixin;

import net.minecraft.client.renderer.entity.state.EntityRenderState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import io.github.bonsaistudi0s.crittersandcompanions.common.extension.ISilkKnotRenderState;

@Mixin(EntityRenderState.class)
public class EntityRenderStateMixin implements ISilkKnotRenderState {

    @Unique
    private boolean cac$silkKnot;

    @Override
    public boolean cac$isSilkKnot() {
        return this.cac$silkKnot;
    }

    @Override
    public void cac$setSilkKnot(boolean silk) {
        this.cac$silkKnot = silk;
    }
}
