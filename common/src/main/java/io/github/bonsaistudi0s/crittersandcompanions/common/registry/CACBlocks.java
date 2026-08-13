package io.github.bonsaistudi0s.crittersandcompanions.common.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import io.github.bonsaistudi0s.crittersandcompanions.CrittersAndCompanions;
import io.github.bonsaistudi0s.crittersandcompanions.common.block.SeaBunnySlimeBlock;
import io.github.bonsaistudi0s.crittersandcompanions.common.block.SilkCocoonBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

import java.util.function.Function;

public class CACBlocks {

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(CrittersAndCompanions.MODID, Registries.BLOCK);

    private static BlockBehaviour.Properties baseProperties(String id) {
        return BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, CrittersAndCompanions.createId(id)));
    }

    private static RegistrySupplier<Block> register(String id, Function<BlockBehaviour.Properties, Block> block) {
        return BLOCKS.register(id, () -> block.apply(baseProperties(id)));
    }

    public static final RegistrySupplier<Block> SILK_COCOON = register("silk_cocoon", (properties) -> new SilkCocoonBlock(properties.instabreak().sound(SoundType.WOOL).pushReaction(PushReaction.DESTROY)));
    public static final RegistrySupplier<Block> SEA_BUNNY_SLIME_BLOCK = register("sea_bunny_slime_block", (properties) -> new SeaBunnySlimeBlock(properties.noOcclusion().dynamicShape().sound(SoundType.SLIME_BLOCK)));

    public static void init() {
        BLOCKS.register();
    }
}