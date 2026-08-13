package io.github.bonsaistudi0s.crittersandcompanions.common.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.bonsaistudi0s.crittersandcompanions.client.renderer.SilkLeashRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.base.GeoRenderState;

@Mixin(GeoEntityRenderer.class)
public abstract class GeoEntityRendererMixin<T extends Entity & GeoAnimatable, R extends EntityRenderState & GeoRenderState> {

    @Inject(
            at = @At("TAIL"),
            method = "extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V"
    )
    private void onExtractRenderState(T entity, R entityRenderState, float partialTick, CallbackInfo callback) {
        if (entityRenderState instanceof LivingEntityRenderState livingState) {
            SilkLeashRenderer.extractRenderState(entity, livingState, partialTick);
        }
    }

    @Inject(
            at = @At("TAIL"),
            method = "submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V"
    )
    private void onSubmit(R renderState, PoseStack poseStack, SubmitNodeCollector renderTasks, CameraRenderState cameraState, CallbackInfo callback) {
        if (renderState instanceof LivingEntityRenderState livingState) {
            SilkLeashRenderer.submit(livingState, poseStack, renderTasks);
        }
    }
}
