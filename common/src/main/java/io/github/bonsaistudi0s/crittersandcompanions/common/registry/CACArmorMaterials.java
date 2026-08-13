package io.github.bonsaistudi0s.crittersandcompanions.common.registry;

import io.github.bonsaistudi0s.crittersandcompanions.CrittersAndCompanions;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.Map;

public class CACArmorMaterials {

    public static final ArmorMaterial ACORN = new ArmorMaterial(
            5,
            Map.of(
                    ArmorType.HELMET, 1,
                    ArmorType.CHESTPLATE, 0,
                    ArmorType.LEGGINGS, 0,
                    ArmorType.BOOTS, 0
            ),
            15,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            0.0F,
            0.0F,
            CACTags.REPAIRS_ACORN_ARMOR,
            ResourceKey.create(EquipmentAssets.ROOT_ID, CrittersAndCompanions.createId("acorn"))
    );

    public static void init() {
    }
}
