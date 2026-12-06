package io.github.bonsaistudi0s.crittersandcompanions.common.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import io.github.bonsaistudi0s.crittersandcompanions.CrittersAndCompanions;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.Potions;

public class CACPotions {

    public static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(CrittersAndCompanions.MODID, Registries.POTION);

    public static final RegistrySupplier<Potion> RESISTANCE = POTIONS.register(
            "resistance",
            () -> new Potion(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 60 * 3, 0)));

    public static final RegistrySupplier<Potion> LONG_RESISTANCE = POTIONS.register(
            "long_resistance",
            () -> new Potion("resistance", new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 60 * 8, 0)));

    public static final RegistrySupplier<Potion> STRONG_RESISTANCE = POTIONS.register(
            "strong_resistance",
            () -> new Potion("resistance", new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 60 + 20 * 30, 1)));

    public static void init() {
        POTIONS.register();
    }

    public static void registerBrewingRecipes() {
        PotionBrewing.addMix(Potions.AWKWARD, CACItems.SNAIL_SLIME_BOTTLE.get(), RESISTANCE.get());
        PotionBrewing.addMix(RESISTANCE.get(), Items.GLOWSTONE_DUST, STRONG_RESISTANCE.get());
        PotionBrewing.addMix(RESISTANCE.get(), Items.REDSTONE, LONG_RESISTANCE.get());
    }
}
