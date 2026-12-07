package io.github.bonsaistudi0s.crittersandcompanions.datagen.provider;

import net.minecraft.client.color.item.Constant;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.model.*;
import net.minecraft.client.renderer.item.RangeSelectItemModel;
import net.minecraft.client.renderer.item.properties.numeric.CustomModelDataProperty;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import dev.architectury.registry.registries.RegistrySupplier;
import io.github.bonsaistudi0s.crittersandcompanions.CrittersAndCompanions;
import io.github.bonsaistudi0s.crittersandcompanions.common.registry.CACBlocks;
import io.github.bonsaistudi0s.crittersandcompanions.common.registry.CACItems;

public final class CACModels extends ModelProvider {

    public static final ModelTemplate TEMPLATE_SPAWN_EGG = new ModelTemplate(Optional.of(Identifier.withDefaultNamespace("item/generated")), Optional.empty(), TextureSlot.LAYER0, TextureSlot.LAYER1);

    public CACModels(PackOutput output) {
        super(output, CrittersAndCompanions.MODID);
    }

    @Override
    protected @NonNull Stream<? extends Holder<Block>> getKnownBlocks() {
        return Stream.empty();
    }

    @Override
    protected void registerModels(@NonNull BlockModelGenerators blockModels, @NonNull ItemModelGenerators itemModels) {
        generateCustomBlockModel(blockModels, CACBlocks.SEA_BUNNY_SLIME_BLOCK.get());
        generateBlockItemModel(itemModels, CACBlocks.SEA_BUNNY_SLIME_BLOCK);
        
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(CACBlocks.SILK_COCOON.get())
                .with(BlockModelGenerators.createBooleanModelDispatch(
                        BlockStateProperties.HANGING,
                        BlockModelGenerators.plainVariant(CrittersAndCompanions.createId("block/hanging_silk_cocoon")),
                        BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(CACBlocks.SILK_COCOON.get()))
                )));
        generateBlockItemModel(itemModels, CACBlocks.SILK_COCOON);

        generateGenericSpawnEgg(itemModels, CACItems.DRAGONFLY_SPAWN_EGG.get(), 0x08EECF, 0xD3FF96);
        generateGenericSpawnEgg(itemModels, CACItems.FERRET_SPAWN_EGG.get(), 0xC5AC88, 0x37212D);
        generateGenericSpawnEgg(itemModels, CACItems.DUMBO_OCTOPUS_SPAWN_EGG.get(), 0xFCDC4C, 0x162630);
        generateGenericSpawnEgg(itemModels, CACItems.JUMPING_SPIDER_SPAWN_EGG.get(), 0x34191E, 0x865F33);
        generateGenericSpawnEgg(itemModels, CACItems.KOI_FISH_SPAWN_EGG.get(), 0xF3ECED, 0xFB5321);
        generateGenericSpawnEgg(itemModels, CACItems.LEAF_INSECT_SPAWN_EGG.get(), 0xDAD475, 0x3C6C34);
        generateGenericSpawnEgg(itemModels, CACItems.OTTER_SPAWN_EGG.get(), 0x352C34, 0xB49494);
        generateGenericSpawnEgg(itemModels, CACItems.RED_PANDA_SPAWN_EGG.get(), 0xF4943C, 0x13131B);
        generateGenericSpawnEgg(itemModels, CACItems.SEA_BUNNY_SPAWN_EGG.get(), 0xF4ECE4, 0x453337);
        generateGenericSpawnEgg(itemModels, CACItems.SHIMA_ENAGA_SPAWN_EGG.get(), 0xFCFCEC, 0x5C3C34);
        generateGenericSpawnEgg(itemModels, CACItems.LADYBUG_SPAWN_EGG.get(), 0xDE3023, 0x170302);
        generateGenericSpawnEgg(itemModels, CACItems.STAG_BEETLE_SPAWN_EGG.get(), 0x11111a, 0x2b4854);
        generateGenericSpawnEgg(itemModels, CACItems.ROLY_POLY_SPAWN_EGG.get(), 0x918780, 0x4e494d);
        generateGenericSpawnEgg(itemModels, CACItems.SNAIL_SPAWN_EGG.get(), 0x834434, 0xeb9b5c);
        generateGenericSpawnEgg(itemModels, CACItems.STICK_BUG_SPAWN_EGG.get(), 0xa97338, 0x70851e);
        generateGenericSpawnEgg(itemModels, CACItems.WEEVIL_SPAWN_EGG.get(), 0xb06b3a, 0x975632);

        itemModels.generateFlatItem(CACItems.SILK.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(CACItems.SILK_LASSO.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(CACItems.KOI_FISH.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(CACItems.KOI_FISH_BUCKET.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(CACItems.PEARL.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(CACItems.DRAGONFLY_WING.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(CACItems.IRON_DRAGONFLY_ARMOR.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(CACItems.GOLD_DRAGONFLY_ARMOR.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(CACItems.DIAMOND_DRAGONFLY_ARMOR.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(CACItems.NETHERITE_DRAGONFLY_ARMOR.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(CACItems.GRAPPLING_HOOK.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(CACItems.CLAM.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(CACItems.SEA_BUNNY_SLIME_BOTTLE.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(CACItems.ACORN.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(CACItems.ACORN_HAT.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(CACItems.SNAIL_SLIME_BOTTLE.get(), ModelTemplates.FLAT_ITEM);

        generatePearlNecklace(itemModels, CACItems.PEARL_NECKLACE_1.get());
        generatePearlNecklace(itemModels, CACItems.PEARL_NECKLACE_2.get());
        generatePearlNecklace(itemModels, CACItems.PEARL_NECKLACE_3.get());

        generateBucketVariants(itemModels, CACItems.DUMBO_OCTOPUS_BUCKET.get(), 4);
        generateBucketVariants(itemModels, CACItems.SEA_BUNNY_BUCKET.get(), 3);
    }

    private void generateBlockItemModel(ItemModelGenerators itemModels, RegistrySupplier<Block> block) {
        itemModels.itemModelOutput.accept(block.get().asItem(), ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(block.get())));
    }

    private void generatePearlNecklace(ItemModelGenerators itemModels, Item item) {
        var mapping = new TextureMapping().put(TextureSlot.LAYER0, CrittersAndCompanions.createId("item/pearl_necklace"));
        ModelTemplates.FLAT_ITEM.create(item, mapping, itemModels.modelOutput);
        itemModels.itemModelOutput.accept(item, ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(item)));
    }

    private void generateBucketVariants(ItemModelGenerators itemModels, Item item, int variants) {
        ModelTemplates.FLAT_ITEM.create(item, TextureMapping.layer0(item), itemModels.modelOutput);
        List<RangeSelectItemModel.Entry> entries = new ArrayList<>();
        for (var i = 1; i <= variants - 1; i++) {
            ModelTemplates.FLAT_ITEM.create(ModelLocationUtils.getModelLocation(item, "_" + i), TextureMapping.layer0(TextureMapping.getItemTexture(item, "_" + i)), itemModels.modelOutput);
            entries.add(new RangeSelectItemModel.Entry((float) i, ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(item, "_" + i))));
        }
        itemModels.itemModelOutput.accept(item, ItemModelUtils.rangeSelect(new CustomModelDataProperty(0), ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(item)), entries));
    }

    private void generateCustomBlockModel(BlockModelGenerators blockModels, Block block) {
        blockModels.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block, BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(block))));
    }

    private void generateGenericSpawnEgg(ItemModelGenerators itemModels, Item item, int backgroundColor, int highlightColor) {
        var mapping = new TextureMapping()
                .put(TextureSlot.LAYER0, CrittersAndCompanions.createId("item/spawn_egg"))
                .put(TextureSlot.LAYER1, CrittersAndCompanions.createId("item/spawn_egg_overlay"));
        var modelId = TEMPLATE_SPAWN_EGG.create(item, mapping, itemModels.modelOutput);
        itemModels.itemModelOutput.accept(item, ItemModelUtils.tintedModel(modelId, new Constant(backgroundColor), new Constant(highlightColor)));
    }
}