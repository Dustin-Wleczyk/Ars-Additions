package com.github.jarva.arsadditions.datagen;

import com.github.jarva.arsadditions.common.perk.ReachPerk;
import com.github.jarva.arsadditions.setup.registry.AddonBlockRegistry;
import com.github.jarva.arsadditions.setup.registry.AddonItemRegistry;
import com.github.jarva.arsadditions.setup.registry.CharmRegistry;
import com.hollingsworth.arsnouveau.common.crafting.recipes.EnchantingApparatusRecipe;
import com.hollingsworth.arsnouveau.common.datagen.ApparatusRecipeBuilder;
import com.hollingsworth.arsnouveau.common.datagen.ApparatusRecipeProvider;
import com.hollingsworth.arsnouveau.common.datagen.ModDatagen;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import com.hollingsworth.arsnouveau.setup.registry.BlockRegistry;
import com.hollingsworth.arsnouveau.setup.registry.ItemsRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataGenerator;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class EnchantingAppDatagen extends ApparatusRecipeProvider {
    private final List<ApparatusRecipeData> apparatusRecipes = new ArrayList<>();
    public EnchantingAppDatagen(DataGenerator generatorIn) {
        super(generatorIn);
    }

    protected static Path getRecipePath(Path pathIn, String str) {
        return pathIn.resolve("data/" + Setup.root + "/recipe/apparatus/" + str + ".json");
    }

    public void collectJsons(CachedOutput pOutput) {
        this.addEntries();
        var ops = ModDatagen.registries.join().createSerializationContext(JsonOps.INSTANCE);
        for (ApparatusRecipeData recipe : apparatusRecipes) {
            JsonObject json = new JsonObject();
            json.addProperty("type", "ars_nouveau:enchanting_apparatus");
            json.add("reagent", Ingredient.CODEC.encodeStart(ops, recipe.reagent).getOrThrow());
            json.add("result", ItemStackTemplate.CODEC.encodeStart(ops, new ItemStackTemplate(recipe.result.asItem())).getOrThrow());
            json.add("pedestalItems", Ingredient.CODEC.listOf().encodeStart(ops, recipe.pedestalItems).getOrThrow());
            json.addProperty("sourceCost", 0);
            json.addProperty("keepNbtOfReagent", false);
            Path path = getRecipePath(output, BuiltInRegistries.ITEM.getKey(recipe.result.asItem()).getPath());
            saveStable(pOutput, json, path);
        }

        for (ApparatusRecipeBuilder.RecipeWrapper<? extends EnchantingApparatusRecipe> recipe : this.recipes) {
            Path path = getRecipePath(this.output, recipe.id().getPath());
            this.saveStable(pOutput, recipe.serialize(), path);
        }
    }

    @Override
    public void addEntries() {
        this.addRecipe(new ApparatusRecipeData().withResult(AddonItemRegistry.LECTERN_REMOTE)
                .withReagent(ItemsRegistry.MUNDANE_BELT)
                .withPedestalItem(1, ItemsRegistry.SCRY_CASTER)
                .withPedestalItem(1, BlockRegistry.SCRYERS_CRYSTAL)
                .withPedestalItem(1, ItemsRegistry.STARBUNCLE_CHARM)
                .withPedestalItem(1, ItemsRegistry.BOOKWYRM_CHARM)
        );
        this.addRecipe(new ApparatusRecipeData().withResult(AddonItemRegistry.ADVANCED_LECTERN_REMOTE)
                .withReagent(AddonItemRegistry.LECTERN_REMOTE)
                .withPedestalItem(1, Items.NETHERITE_INGOT)
                .withPedestalItem(1, Items.NETHER_STAR)
                .withPedestalItem(1, Blocks.ENDER_CHEST)
        );
        this.addRecipe(new ApparatusRecipeData().withResult(AddonBlockRegistry.ENDER_SOURCE_JAR)
                .withReagent(BlockRegistry.SOURCE_JAR)
                .withPedestalItem(4, Items.ENDER_PEARL)
                .withPedestalItem(4, Items.POPPED_CHORUS_FRUIT)
        );
        this.addRecipe(new ApparatusRecipeData().withResult(AddonItemRegistry.UNSTABLE_RELIQUARY)
                .withReagent(BlockRegistry.MOB_JAR)
                .withPedestalItem(1, ItemsRegistry.CONJURATION_ESSENCE)
                .withPedestalItem(1, ItemsRegistry.MANIPULATION_ESSENCE)
                .withPedestalItem(1, Items.ENDER_PEARL)
        );
        this.addRecipe(new ApparatusRecipeData().withResult(AddonItemRegistry.XP_JAR)
                .withReagent(Items.GLASS_BOTTLE)
                .withPedestalItem(ItemsRegistry.ALLOW_ITEM_SCROLL)
                .withPedestalItem(Blocks.FURNACE)
                .withPedestalItem(Blocks.COBBLESTONE)
                .withPedestalItem(com.hollingsworth.arsnouveau.common.datagen.RecipeDatagen.ingredient(ItemTags.COALS))
                .withPedestalItem(Items.LAPIS_LAZULI)
        );
        this.addRecipe(new ApparatusRecipeData().withResult(AddonItemRegistry.ADVANCED_DOMINION_WAND)
                .withReagent(ItemsRegistry.DOMINION_ROD)
                .withPedestalItem(Items.AMETHYST_BLOCK)
                .withPedestalItem(Items.GOLD_INGOT)
                .withPedestalItem(Items.GOLD_INGOT)
        );
        this.addRecipe(new ApparatusRecipeData().withResult(AddonBlockRegistry.SOURCE_SPAWNER.get())
                .withReagent(ItemsRegistry.DRYGMY_CHARM)
                .withPedestalItem(ItemsRegistry.SUMMONING_FOCUS)
                .withPedestalItem(ItemsRegistry.CONJURATION_ESSENCE)
        );
        this.addRecipe(new ApparatusRecipeData().withResult(getPerkItem(ReachPerk.INSTANCE.getRegistryName()))
                .withReagent(ItemsRegistry.BLANK_THREAD)
                .withPedestalItem(3, ItemsRegistry.ALAKARKINOS_SHARD)
                .withPedestalItem(3, ItemsRegistry.MANIPULATION_ESSENCE)
        );

        this.addRecipe(this.builder()
                .withPedestalItem(ItemsRegistry.BLANK_THREAD)
                .withPedestalItem(4, ItemsRegistry.MAGE_FIBER)
                .withPedestalItem(BlockRegistry.SOURCE_GEM_BLOCK)
                .withPedestalItem(Items.DIAMOND_BLOCK)
                .withPedestalItem(2, Items.LAPIS_BLOCK)
                .buildEnchantmentRecipe(EnchantmentDatagen.SPELLWEAVE_ENCHANTMENT, 1, 10000)
        );
        this.addRecipe(this.builder()
                .withPedestalItem(2, com.hollingsworth.arsnouveau.common.datagen.RecipeDatagen.ingredient(Tags.Items.RODS_BLAZE))
                .withPedestalItem(2, Items.DIAMOND_BLOCK)
                .withPedestalItem(Items.LAPIS_BLOCK)
                .withPedestalItem(BlockRegistry.SOURCE_GEM_BLOCK)
                .buildEnchantmentRecipe(EnchantmentDatagen.SPELLWEAVE_ENCHANTMENT, 2, 20000)
        );
        this.addRecipe(this.builder()
                .withPedestalItem(2, com.hollingsworth.arsnouveau.common.datagen.RecipeDatagen.ingredient(Tags.Items.ENDER_PEARLS))
                .withPedestalItem(Items.CHORUS_FRUIT)
                .withPedestalItem(ItemsRegistry.WILDEN_TRIBUTE)
                .withPedestalItem(3, Items.DIAMOND_BLOCK)
                .withPedestalItem(Items.LAPIS_BLOCK)
                .buildEnchantmentRecipe(EnchantmentDatagen.SPELLWEAVE_ENCHANTMENT, 3, 30000)
        );

        for (CharmRegistry.CharmType charmType : CharmRegistry.CharmType.values()) {
            ApparatusRecipeData builder = new ApparatusRecipeData().withResult(AddonItemRegistry.CHARMS.get(charmType)).withReagent(Items.GLASS_BOTTLE);
            for (ItemLike item : charmType.getPedestalItems()) {
                builder.withPedestalItem(item);
            }
            this.addRecipe(builder);
        }
    }
    private void addRecipe(ApparatusRecipeData recipe) {
        apparatusRecipes.add(recipe);
    }

    private static final class ApparatusRecipeData {
        private final List<Ingredient> pedestalItems = new ArrayList<>();
        private ItemLike result;
        private Ingredient reagent;

        ApparatusRecipeData withResult(ItemLike result) {
            this.result = result;
            return this;
        }

        ApparatusRecipeData withReagent(ItemLike item) {
            reagent = Ingredient.of(item);
            return this;
        }

        ApparatusRecipeData withPedestalItem(ItemLike item) {
            return withPedestalItem(Ingredient.of(item));
        }

        ApparatusRecipeData withPedestalItem(int count, ItemLike item) {
            Ingredient ingredient = Ingredient.of(item);
            for (int i = 0; i < count; i++) {
                withPedestalItem(ingredient);
            }
            return this;
        }

        ApparatusRecipeData withPedestalItem(Ingredient ingredient) {
            pedestalItems.add(ingredient);
            return this;
        }

    }
}
