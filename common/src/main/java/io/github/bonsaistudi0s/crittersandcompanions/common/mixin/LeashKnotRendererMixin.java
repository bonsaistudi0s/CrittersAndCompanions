package io.github.bonsaistudi0s.crittersandcompanions.common.mixin;

import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.client.renderer.entity.LeashKnotRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.resources.Identifier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import io.github.bonsaistudi0s.crittersandcompanions.CrittersAndCompanions;
import io.github.bonsaistudi0s.crittersandcompanions.common.extension.ISilkKnotRenderState;

@Mixin(LeashKnotRenderer.class)
public class LeashKnotRendererMixin {

    @Unique
    private static final Identifier CAC$SILK_KNOT_LOCATION = CrittersAndCompanions.createId("textures/entity/silk_lead_knot.png");

    @ModifyArg(
            method = "submit",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/model/object/leash/LeashKnotModel;renderType(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/rendertype/RenderType;"
            )
    )
    private Identifier cac$modifyKnotTexture(Identifier texture, @Local(argsOnly = true) EntityRenderState renderState) {
        if (renderState instanceof ISilkKnotRenderState knotState && knotState.cac$isSilkKnot()) {
            return CAC$SILK_KNOT_LOCATION;
        }
        return texture;
    }
}
