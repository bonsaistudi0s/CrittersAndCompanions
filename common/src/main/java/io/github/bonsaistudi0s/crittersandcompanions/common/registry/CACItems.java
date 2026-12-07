package io.github.bonsaistudi0s.crittersandcompanions.common.registry;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.food.Foods;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.material.Fluids;

import java.util.function.Function;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import io.github.bonsaistudi0s.crittersandcompanions.CrittersAndCompanions;
import io.github.bonsaistudi0s.crittersandcompanions.common.config.CACCommonConfig;
import io.github.bonsaistudi0s.crittersandcompanions.common.item.*;

@SuppressWarnings("unused")
public class CACItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(
            CrittersAndCompanions.MODID,
            Registries.ITEM
    );

    private static Item.Properties baseProperties(String id) {
        return new Item.Properties().setId(ResourceKey.create(
                Registries.ITEM,
                CrittersAndCompanions.createId(id)
        )).arch$tab(CrittersAndCompanions.CREATIVE_TAB);
    }

    private static RegistrySupplier<Item> register(String id, Function<Item.Properties, Item> item) {
        return ITEMS.register(id, () -> item.apply(baseProperties(id)));
    }

    public static final RegistrySupplier<Item> CLAM = register("clam", Item::new);
    public static final RegistrySupplier<Item> DRAGONFLY_WING = register("dragonfly_wing", Item::new);
    public static final RegistrySupplier<Item> KOI_FISH = register(
            "koi_fish",
            properties -> new Item(properties.food(Foods.TROPICAL_FISH))
    );
    public static final RegistrySupplier<Item> PEARL = register("pearl", Item::new);
    public static final RegistrySupplier<Item> SILK = register("silk", Item::new);

    public static final RegistrySupplier<Item> SEA_BUNNY_SLIME_BOTTLE = register(
            "sea_bunny_slime_bottle",
            properties -> new Item(properties.craftRemainder(Items.GLASS_BOTTLE).stacksTo(16))
    );
    public static final RegistrySupplier<Item> SEA_BUNNY_SLIME_BLOCK = register(
            "sea_bunny_slime_block",
            properties -> new BlockItem(CACBlocks.SEA_BUNNY_SLIME_BLOCK.get(), properties)
    );

    public static final RegistrySupplier<Item> SILK_LASSO = register("silk_lasso", SilkLassoItem::new);
    public static final RegistrySupplier<Item> GRAPPLING_HOOK = register(
            "grappling_hook", (properties) -> {
                properties = properties
                        .stacksTo(1)
                        .enchantable(1)
                        .repairable(CACItems.SILK.get());

                if (CACCommonConfig.HANDLER.instance().grapplingHook.enableDurability) {
                    properties = properties.durability(256);
                }

                return new GrapplingHookItem(properties);
            }
    );

    public static final RegistrySupplier<Item> PEARL_NECKLACE_1 = register(
            "pearl_necklace_1",
            (properties) -> new PearlNecklaceItem(properties.stacksTo(1), 1)
    );
    public static final RegistrySupplier<Item> PEARL_NECKLACE_2 = register(
            "pearl_necklace_2",
            (properties) -> new PearlNecklaceItem(properties.stacksTo(1), 2)
    );
    public static final RegistrySupplier<Item> PEARL_NECKLACE_3 = register(
            "pearl_necklace_3",
            (properties) -> new PearlNecklaceItem(properties.stacksTo(1), 3)
    );

    public static final RegistrySupplier<Item> DUMBO_OCTOPUS_BUCKET = register(
            "dumbo_octopus_bucket",
            (properties) -> new MobBucketItem(
                    CACEntities.DUMBO_OCTOPUS.get(),
                    Fluids.WATER,
                    SoundEvents.BUCKET_EMPTY_FISH,
                    properties.stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
            )
    );
    public static final RegistrySupplier<Item> KOI_FISH_BUCKET = register(
            "koi_fish_bucket",
            (properties) -> new MobBucketItem(
                    CACEntities.KOI_FISH.get(),
                    Fluids.WATER,
                    SoundEvents.BUCKET_EMPTY_FISH,
                    properties.stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
            )
    );
    public static final RegistrySupplier<Item> SEA_BUNNY_BUCKET = register(
            "sea_bunny_bucket",
            (properties) -> new MobBucketItem(
                    CACEntities.SEA_BUNNY.get(),
                    Fluids.WATER,
                    SoundEvents.BUCKET_EMPTY_FISH,
                    properties.stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
            )
    );

    public static final RegistrySupplier<Item> IRON_DRAGONFLY_ARMOR = register(
            "iron_dragonfly_armor",
            (properties) -> new DragonflyArmorItem(ArmorMaterials.IRON, "iron", properties.stacksTo(1))
    );
    public static final RegistrySupplier<Item> GOLD_DRAGONFLY_ARMOR = register(
            "gold_dragonfly_armor",
            (properties) -> new DragonflyArmorItem(ArmorMaterials.GOLD, "gold", properties.stacksTo(1))
    );
    public static final RegistrySupplier<Item> DIAMOND_DRAGONFLY_ARMOR = register(
            "diamond_dragonfly_armor",
            (properties) -> new DragonflyArmorItem(ArmorMaterials.DIAMOND, "diamond", properties.stacksTo(1))
    );
    public static final RegistrySupplier<Item> NETHERITE_DRAGONFLY_ARMOR = register(
            "netherite_dragonfly_armor", (properties) -> new DragonflyArmorItem(
                    ArmorMaterials.NETHERITE, "netherite", properties.stacksTo(1))
    );

    public static final RegistrySupplier<Item> DRAGONFLY_SPAWN_EGG = registerSpawnEgg(
            CACEntities.DRAGONFLY,
            0x08EECF,
            0xD3FF96
    );
    public static final RegistrySupplier<Item> FERRET_SPAWN_EGG = registerSpawnEgg(
            CACEntities.FERRET,
            0xC5AC88,
            0x37212D
    );
    public static final RegistrySupplier<Item> DUMBO_OCTOPUS_SPAWN_EGG = registerSpawnEgg(
            CACEntities.DUMBO_OCTOPUS,
            0xFCDC4C,
            0x162630
    );
    public static final RegistrySupplier<Item> JUMPING_SPIDER_SPAWN_EGG = registerSpawnEgg(
            CACEntities.JUMPING_SPIDER,
            0x34191E,
            0x865F33
    );
    public static final RegistrySupplier<Item> KOI_FISH_SPAWN_EGG = registerSpawnEgg(
            CACEntities.KOI_FISH,
            0xF3ECED,
            0xFB5321
    );
    public static final RegistrySupplier<Item> LEAF_INSECT_SPAWN_EGG = registerSpawnEgg(
            CACEntities.LEAF_INSECT,
            0xDAD475,
            0x3C6C34
    );
    public static final RegistrySupplier<Item> OTTER_SPAWN_EGG = registerSpawnEgg(
            CACEntities.OTTER,
            0x352C34,
            0xB49494
    );
    public static final RegistrySupplier<Item> RED_PANDA_SPAWN_EGG = registerSpawnEgg(
            CACEntities.RED_PANDA,
            0xF4943C,
            0x13131B
    );
    public static final RegistrySupplier<Item> SEA_BUNNY_SPAWN_EGG = registerSpawnEgg(
            CACEntities.SEA_BUNNY,
            0xF4ECE4,
            0x453337
    );
    public static final RegistrySupplier<Item> SHIMA_ENAGA_SPAWN_EGG = registerSpawnEgg(
            CACEntities.SHIMA_ENAGA,
            0xFCFCEC,
            0x5C3C34
    );
    public static final RegistrySupplier<Item> LADYBUG_SPAWN_EGG = registerSpawnEgg(
            CACEntities.LADYBUG,
            0xDE3023,
            0x170302
    );
    public static final RegistrySupplier<Item> STAG_BEETLE_SPAWN_EGG = registerSpawnEgg(
            CACEntities.STAG_BEETLE,
            0x11111a,
            0x2b4854
    );
    public static final RegistrySupplier<Item> ROLY_POLY_SPAWN_EGG = registerSpawnEgg(
            CACEntities.ROLY_POLY,
            0x918780,
            0x4e494d
    );
    public static final RegistrySupplier<Item> SNAIL_SPAWN_EGG = registerSpawnEgg(
            CACEntities.SNAIL,
            0x834434,
            0xeb9b5c
    );
    public static final RegistrySupplier<Item> STICK_BUG_SPAWN_EGG = registerSpawnEgg(
            CACEntities.STICK_BUG,
            0xa97338,
            0x70851e
    );
    public static final RegistrySupplier<Item> WEEVIL_SPAWN_EGG = registerSpawnEgg(
            CACEntities.WEEVIL,
            0xb06b3a,
            0x975632
    );

    public static final RegistrySupplier<Item> SILK_COCOON = register(
            "silk_cocoon",
            (properties) -> new BlockItem(CACBlocks.SILK_COCOON.get(), properties)
    );

    public static final RegistrySupplier<Item> ACORN = register("acorn", AcornItem::new);
    public static final RegistrySupplier<Item> ACORN_HAT = register(
            "acorn_hat",
            (properties) -> new AcornHatItem(properties.durability(55).component(
                    DataComponents.EQUIPPABLE,
                    Equippable.builder(EquipmentSlot.HEAD).setAsset(
                            ResourceKey.create(
                                    EquipmentAssets.ROOT_ID,
                                    CrittersAndCompanions.createId("acorn_hat")
                            )).build()
            ).attributes(ItemAttributeModifiers.builder().add(
                    Attributes.MAX_HEALTH,
                    new AttributeModifier(
                            CrittersAndCompanions.createId(
                                    "acorn_hat_health"),
                            4.0,
                            AttributeModifier.Operation.ADD_VALUE
                    ),
                    EquipmentSlotGroup.HEAD
            ).build()))
    );

    public static final RegistrySupplier<Item> SNAIL_SLIME_BOTTLE = register(
            "snail_slime_bottle",
            (properties) -> new SnailSlimeBottleItem(properties.craftRemainder(Items.GLASS_BOTTLE).stacksTo(16))
    );

    private static <T extends Mob> RegistrySupplier<Item> registerSpawnEgg(RegistrySupplier<EntityType<T>> entity, int primary, int secondary) {
        return register(
                entity.getKey().identifier().getPath() + "_spawn_egg", (properties) ->
                        new CACSpawnEggItem(
                                entity,
                                primary,
                                secondary,
                                properties
                        )
        );
    }

    public static void init() {
        ITEMS.register();
    }

    public static void registerCompostables() {
        ComposterBlock.add(0.3F, CACItems.ACORN.get());
    }
}