package io.github.bonsaistudi0s.crittersandcompanions.datagen.provider;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SmithingTransformRecipeBuilder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.Tags;

import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

import io.github.bonsaistudi0s.crittersandcompanions.CrittersAndCompanions;
import io.github.bonsaistudi0s.crittersandcompanions.common.registry.CACBlocks;
import io.github.bonsaistudi0s.crittersandcompanions.common.registry.CACItems;

public final class CACRecipes extends RecipeProvider.Runner {

    public CACRecipes(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected @NonNull RecipeProvider createRecipeProvider(HolderLookup.@NonNull Provider registries, @NonNull RecipeOutput output) {
        return new RecipeProvider(registries, output) {
            @Override
            protected void buildRecipes() {
                this.shapeless(RecipeCategory.MISC, Items.ENDER_PEARL)
                        .requires(CACItems.PEARL.get())
                        .requires(Items.POPPED_CHORUS_FRUIT)
                        .unlockedBy("has_pearl", has(CACItems.PEARL.get()))
                        .save(
                                this.output,
                                ResourceKey.create(
                                        Registries.RECIPE,
                                        CrittersAndCompanions.createId("ender_pearl_from_pearl")
                                )
                        );

                this.shaped(RecipeCategory.COMBAT, CACItems.IRON_DRAGONFLY_ARMOR.get())
                        .pattern("  I")
                        .pattern(" I ")
                        .pattern("I  ")
                        .define('I', Tags.Items.INGOTS_IRON)
                        .unlockedBy("has_iron_ingot", has(Tags.Items.INGOTS_IRON))
                        .save(this.output);

                this.shaped(RecipeCategory.TOOLS, CACItems.GRAPPLING_HOOK.get())
                        .pattern("SS ")
                        .pattern("SI ")
                        .pattern("  S")
                        .define('S', CACItems.SILK.get())
                        .define('I', Tags.Items.INGOTS_IRON)
                        .unlockedBy("has_silk", has(CACItems.SILK.get()))
                        .save(this.output);

                this.shaped(RecipeCategory.MISC, CACItems.PEARL_NECKLACE_1.get())
                        .pattern(" P ")
                        .pattern("P P")
                        .pattern(" P ")
                        .define('P', CACItems.PEARL.get())
                        .unlockedBy("has_pearl", has(CACItems.PEARL.get()))
                        .save(this.output);

                this.shapeless(RecipeCategory.MISC, Items.STRING, 2)
                        .requires(CACItems.SILK.get())
                        .unlockedBy("has_silk", has(CACItems.SILK.get()))
                        .save(
                                this.output,
                                ResourceKey.create(
                                        Registries.RECIPE,
                                        CrittersAndCompanions.createId("string_from_silk")
                                )
                        );

                this.shapeless(RecipeCategory.MISC, CACItems.PEARL_NECKLACE_3.get())
                        .requires(CACItems.PEARL_NECKLACE_2.get())
                        .requires(CACItems.PEARL.get())
                        .unlockedBy("has_pearl_necklace_2", has(CACItems.PEARL_NECKLACE_2.get()))
                        .save(this.output);

                this.shaped(RecipeCategory.COMBAT, CACItems.GOLD_DRAGONFLY_ARMOR.get())
                        .pattern("  G")
                        .pattern(" G ")
                        .pattern("G  ")
                        .define('G', Tags.Items.INGOTS_GOLD)
                        .unlockedBy("has_gold_ingot", has(Tags.Items.INGOTS_GOLD))
                        .save(this.output);

                this.shaped(RecipeCategory.MISC, CACItems.ACORN_HAT.get())
                        .pattern("AAA")
                        .pattern("A A")
                        .define('A', CACItems.ACORN.get())
                        .unlockedBy("has_acorn", has(CACItems.ACORN.get()))
                        .save(this.output);

                this.shapeless(RecipeCategory.MISC, CACItems.PEARL_NECKLACE_2.get())
                        .requires(CACItems.PEARL_NECKLACE_1.get())
                        .requires(CACItems.PEARL.get())
                        .unlockedBy("has_pearl_necklace_1", has(CACItems.PEARL_NECKLACE_1.get()))
                        .save(this.output);

                this.shapeless(RecipeCategory.MISC, Items.SLIME_BALL)
                        .requires(CACItems.SEA_BUNNY_SLIME_BOTTLE.get())
                        .unlockedBy("has_sea_bunny_slime_bottle", has(CACItems.SEA_BUNNY_SLIME_BOTTLE.get()))
                        .save(
                                this.output,
                                ResourceKey.create(
                                        Registries.RECIPE,
                                        CrittersAndCompanions.createId("slime_ball_from_sea_bunny_slime_bottle")
                                )
                        );

                this.shaped(RecipeCategory.BUILDING_BLOCKS, CACBlocks.SEA_BUNNY_SLIME_BLOCK.get())
                        .pattern("SS")
                        .pattern("SS")
                        .define('S', CACItems.SEA_BUNNY_SLIME_BOTTLE.get())
                        .unlockedBy("has_sea_bunny_slime_bottle", has(CACItems.SEA_BUNNY_SLIME_BOTTLE.get()))
                        .save(this.output);

                this.shaped(RecipeCategory.COMBAT, CACItems.DIAMOND_DRAGONFLY_ARMOR.get())
                        .pattern("  D")
                        .pattern(" D ")
                        .pattern("D  ")
                        .define('D', Tags.Items.GEMS_DIAMOND)
                        .unlockedBy("has_diamond", has(Tags.Items.GEMS_DIAMOND))
                        .save(this.output);

                this.shaped(RecipeCategory.TOOLS, CACItems.SILK_LASSO.get())
                        .pattern("SS ")
                        .pattern("SB ")
                        .pattern("  S")
                        .define('S', CACItems.SILK.get())
                        .define('B', Tags.Items.SLIME_BALLS)
                        .unlockedBy("has_silk", has(CACItems.SILK.get()))
                        .save(this.output);

                this.shapeless(RecipeCategory.MISC, Items.BONE_MEAL, 3)
                        .requires(CACItems.CLAM.get())
                        .unlockedBy("has_clam", has(CACItems.CLAM.get()))
                        .save(
                                this.output,
                                ResourceKey.create(
                                        Registries.RECIPE,
                                        CrittersAndCompanions.createId("bone_meal_from_clam")
                                )
                        );

                this.shapeless(RecipeCategory.MISC, Items.SLIME_BALL)
                        .requires(CACItems.SNAIL_SLIME_BOTTLE.get())
                        .unlockedBy("has_snail_slime_bottle", has(CACItems.SNAIL_SLIME_BOTTLE.get()))
                        .save(
                                this.output,
                                ResourceKey.create(
                                        Registries.RECIPE,
                                        CrittersAndCompanions.createId("slime_ball_from_snail_slime_bottle")
                                )
                        );

                SmithingTransformRecipeBuilder.smithing(
                                Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
                                Ingredient.of(CACItems.DIAMOND_DRAGONFLY_ARMOR.get()),
                                this.tag(Tags.Items.INGOTS_NETHERITE),
                                RecipeCategory.COMBAT,
                                CACItems.NETHERITE_DRAGONFLY_ARMOR.get()
                        ).unlocks("has_netherite_ingot", has(Tags.Items.INGOTS_NETHERITE))
                        .save(
                                this.output,
                                ResourceKey.create(
                                        Registries.RECIPE,
                                        CrittersAndCompanions.createId("netherite_dragonfly_armor_smithing")
                                )
                        );
            }
        };
    }

    @Override
    public @NonNull String getName() {
        return "Critters and Companions Recipes";
    }
}
