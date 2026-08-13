package io.github.bonsaistudi0s.crittersandcompanions.common.mixin.behaviour;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

import io.github.bonsaistudi0s.crittersandcompanions.common.entity.brain.behaviour.VariantBehaviour;

@Mixin(Bucketable.class)
public interface BucketableMixin {

    @Inject(
            method = "saveDefaultDataToBucketTag(Lnet/minecraft/world/entity/Mob;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At("HEAD")
    )
    private static void saveBehaviourData(Mob mob, ItemStack bucket, CallbackInfo ci) {
        CustomData.update(
                DataComponents.BUCKET_ENTITY_DATA, bucket, nbt -> {
                    var output = TagValueOutput.createWithContext(
                            new ProblemReporter.Collector(),
                            mob.registryAccess()
                    );
                    mob.getBehaviours().forEach(it -> {
                        it.save(output);
                        if (it instanceof VariantBehaviour variantBehaviour) {
                            bucket.set(
                                    DataComponents.CUSTOM_MODEL_DATA,
                                    new CustomModelData(
                                            List.of((float) variantBehaviour.getVariant()),
                                            List.of(),
                                            List.of(),
                                            List.of()
                                    )
                            );
                        }
                    });
                    nbt.merge(output.buildResult());
                }
        );
    }

    @Inject(
            method = "loadDefaultDataFromBucketTag(Lnet/minecraft/world/entity/Mob;Lnet/minecraft/nbt/CompoundTag;)V",
            at = @At("HEAD")
    )
    private static void saveBehaviourData(Mob mob, CompoundTag nbt, CallbackInfo ci) {
        var input = TagValueInput.create(new ProblemReporter.Collector(), mob.registryAccess(), nbt);
        mob.getBehaviours().forEach(it -> it.read(input));
    }
}
