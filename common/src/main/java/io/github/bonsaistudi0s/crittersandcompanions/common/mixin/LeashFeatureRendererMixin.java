package io.github.bonsaistudi0s.crittersandcompanions.common.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.LeashFeatureRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import io.github.bonsaistudi0s.crittersandcompanions.client.renderer.SilkLassoRenderer;
import io.github.bonsaistudi0s.crittersandcompanions.common.extension.ISilkLeashRenderState;

@Mixin(LeashFeatureRenderer.class)
public class LeashFeatureRendererMixin {

    @WrapOperation(
            method = "addVertexPair",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;setColor(FFFF)Lcom/mojang/blaze3d/vertex/VertexConsumer;"
            )
    )
    private static VertexConsumer modifyLeashColor(
            VertexConsumer consumer,
            float r,
            float g,
            float b,
            float a,
            Operation<VertexConsumer> original,
            @Local(argsOnly = true) EntityRenderState.LeashState leashState,
            @Local(ordinal = 7) float stripeFactor
    ) {
        if (((ISilkLeashRenderState) leashState).cac$isSilk()) {
            var factor = (stripeFactor < 0.85F) ? SilkLassoRenderer.SILK_STRIPE_DARK : SilkLassoRenderer.SILK_STRIPE_LIGHT;
            return original.call(consumer, SilkLassoRenderer.SILK_R * factor, SilkLassoRenderer.SILK_G * factor, SilkLassoRenderer.SILK_B * factor, a);
        }
        return original.call(consumer, r, g, b, a);
    }
}
