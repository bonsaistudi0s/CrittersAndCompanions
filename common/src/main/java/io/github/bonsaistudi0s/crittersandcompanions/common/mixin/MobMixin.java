package io.github.bonsaistudi0s.crittersandcompanions.common.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import io.github.bonsaistudi0s.crittersandcompanions.common.extension.ISilkLeashed;
import io.github.bonsaistudi0s.crittersandcompanions.common.network.CACPacketHandler;
import io.github.bonsaistudi0s.crittersandcompanions.common.network.ClientboundSilkLeashedPacket;
import io.github.bonsaistudi0s.crittersandcompanions.common.registry.CACItems;

@Mixin(Mob.class)
public abstract class MobMixin implements ISilkLeashed {

    @Unique
    private boolean cac$silkLeashed;

    @Inject(
            method = "addAdditionalSaveData",
            at = @At("TAIL")
    )
    private void saveSilkLeashData(ValueOutput output, CallbackInfo ci) {
        if (this.cac$silkLeashed) {
            output.putBoolean("IsSilkLeashed", true);
        }
    }

    @Inject(
            method = "readAdditionalSaveData",
            at = @At("TAIL")
    )
    private void readSilkLeashData(ValueInput input, CallbackInfo ci) {
        this.cac$silkLeashed = input.getBooleanOr("IsSilkLeashed", false);
    }

    @Override
    public boolean cac$isSilkLeashed() {
        return this.cac$silkLeashed;
    }

    @Override
    public void cac$setSilkLeashed(boolean silkLeashed) {
        if (this.cac$silkLeashed == silkLeashed) {
            return;
        }
        this.cac$silkLeashed = silkLeashed;
        var mob = (Mob) (Object) this;
        if (!mob.level().isClientSide()) {
            CACPacketHandler.sendToTrackingAndSelf(mob, new ClientboundSilkLeashedPacket(mob.getId(), silkLeashed));
        }
    }

    @ModifyExpressionValue(
            method = "checkAndHandleImportantInteractions(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"
            )
    )
    public boolean checkAndHandleImportantInteractions(boolean original, @Local ItemStack stack) {
        return original || stack.is(CACItems.SILK_LASSO.get());
    }

}
