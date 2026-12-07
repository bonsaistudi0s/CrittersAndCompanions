package io.github.bonsaistudi0s.crittersandcompanions.common.mixin;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import io.github.bonsaistudi0s.crittersandcompanions.common.extension.ISilkKnotRenderState;
import io.github.bonsaistudi0s.crittersandcompanions.common.extension.ISilkLeashRenderState;
import io.github.bonsaistudi0s.crittersandcompanions.common.util.SilkLeashUtil;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin<T extends Entity, S extends EntityRenderState> {

    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V",
            at = @At("TAIL")
    )
    private void extractSilkLeashRenderState(T entity, S state, float partialTick, CallbackInfo ci) {
        if (entity instanceof LeashFenceKnotEntity knot && state instanceof ISilkKnotRenderState knotState) {
            knotState.cac$setSilkKnot(SilkLeashUtil.isSilkKnot(knot));
        }

        if (state.leashStates == null) {
            return;
        }

        var isSilk = SilkLeashUtil.isSilkLeashed(entity);
        for (var leashState : state.leashStates) {
            ((ISilkLeashRenderState) leashState).cac$setSilk(isSilk);
        }
    }
}
