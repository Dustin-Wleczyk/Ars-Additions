package com.github.jarva.arsadditions.datagen;

import com.github.jarva.arsadditions.ArsAdditions;
import com.github.jarva.arsadditions.common.ritual.RitualChunkLoading;
import com.github.jarva.arsadditions.common.ritual.RitualLocateStructure;
import com.github.jarva.arsadditions.datagen.conditions.ConfigCondition;
import com.github.jarva.arsadditions.setup.registry.AddonBlockRegistry;
import com.github.jarva.arsadditions.setup.registry.AddonItemRegistry;
import com.github.jarva.arsadditions.setup.registry.names.AddonBlockNames;
import com.hollingsworth.arsnouveau.api.registry.RitualRegistry;
import com.hollingsworth.arsnouveau.common.datagen.ItemTagProvider;
import com.hollingsworth.arsnouveau.common.lib.LibBlockNames;
import com.hollingsworth.arsnouveau.setup.registry.BlockRegistry;
import com.hollingsworth.arsnouveau.setup.registry.ItemsRegistry;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.conditions.ICondition;

import java.util.HashMap;
import java.util.function.Function;

import static com.github.jarva.arsadditions.setup.registry.AddonBlockRegistry.getBlock;

public class RecipeDatagen extends com.hollingsworth.arsnouveau.common.datagen.RecipeDatagen {
    public RecipeDatagen(BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
        super(recipes, advancements);
    }

    @Override
    protected void buildRecipes() {
        this.consumer = output;

        addChainRecipe(getBlock(AddonBlockNames.ARCHWOOD_CHAIN), BlockRegistry.ARCHWOOD_PLANK);
        addChainRecipe(getBlock(AddonBlockNames.GOLDEN_CHAIN), Items.GOLD_INGOT);
        addChainRecipe(getBlock(AddonBlockNames.SOURCESTONE_CHAIN), BlockRegistry.getBlock(LibBlockNames.SOURCESTONE), true);
        addBiDirectionalRecipe(getBlock(AddonBlockNames.SOURCESTONE_CHAIN), getBlock(AddonBlockNames.POLISHED_SOURCESTONE_CHAIN), item -> item.withPrefix("crafting/chains/"));
        addStonecutter(getBlock(AddonBlockNames.SOURCESTONE_CHAIN), BlockRegistry.getBlock(LibBlockNames.SMOOTH_SOURCESTONE));

        addMagelightLanternRecipe(getBlock(AddonBlockNames.ARCHWOOD_MAGELIGHT_LANTERN), BlockRegistry.ARCHWOOD_PLANK);
        addMagelightLanternRecipe(getBlock(AddonBlockNames.GOLDEN_MAGELIGHT_LANTERN), Items.GOLD_NUGGET);
        addMagelightLanternRecipe(getBlock(AddonBlockNames.SOURCESTONE_MAGELIGHT_LANTERN), BlockRegistry.getBlock(LibBlockNames.SOURCESTONE));
        addBiDirectionalRecipe(getBlock(AddonBlockNames.SOURCESTONE_MAGELIGHT_LANTERN), getBlock(AddonBlockNames.POLISHED_SOURCESTONE_MAGELIGHT_LANTERN), item -> item.withPrefix("crafting/lanterns/"));
        addMagelightLanternRecipe(getBlock(AddonBlockNames.MAGELIGHT_LANTERN), Items.IRON_INGOT);
        addMagelightLanternRecipe(getBlock(AddonBlockNames.SOUL_MAGELIGHT_LANTERN), Items.SOUL_SAND);

        addLanternRecipe(getBlock(AddonBlockNames.ARCHWOOD_LANTERN), BlockRegistry.ARCHWOOD_PLANK);
        addLanternRecipe(getBlock(AddonBlockNames.GOLDEN_LANTERN), Items.GOLD_NUGGET);
        addLanternRecipe(getBlock(AddonBlockNames.SOURCESTONE_LANTERN), BlockRegistry.getBlock(LibBlockNames.SOURCESTONE));
        addBiDirectionalRecipe(getBlock(AddonBlockNames.SOURCESTONE_LANTERN), getBlock(AddonBlockNames.POLISHED_SOURCESTONE_LANTERN), item -> item.withPrefix("crafting/lanterns/"));

        addRitualRecipe(RitualChunkLoading.RESOURCE_LOCATION, builder ->
                builder.requires(BlockRegistry.CASCADING_LOG)
                    .requires(Items.NETHER_STAR)
                    .requires(ItemsRegistry.SOURCE_GEM)
                    .requires(ItemsRegistry.EARTH_ESSENCE),
                new ConfigCondition("ritual_enabled")
        );

        addButtonRecipe(getBlock(AddonBlockNames.SOURCESTONE_BUTTON), BlockRegistry.getBlock(LibBlockNames.SOURCESTONE), true);
        addButtonRecipe(getBlock(AddonBlockNames.POLISHED_SOURCESTONE_BUTTON), BlockRegistry.getBlock(LibBlockNames.SMOOTH_SOURCESTONE), true);

        addWallRecipe(AddonBlockRegistry.getBlock(AddonBlockNames.SOURCESTONE_WALL), BlockRegistry.getBlock(LibBlockNames.SOURCESTONE), true);
        addWallRecipe(AddonBlockRegistry.getBlock(AddonBlockNames.CRACKED_SOURCESTONE_WALL), AddonBlockRegistry.getBlock(AddonBlockNames.CRACKED_SOURCESTONE), true);
        addWallRecipe(AddonBlockRegistry.getBlock(AddonBlockNames.POLISHED_SOURCESTONE_WALL), BlockRegistry.getBlock(LibBlockNames.SMOOTH_SOURCESTONE), true);
        addWallRecipe(AddonBlockRegistry.getBlock(AddonBlockNames.CRACKED_POLISHED_SOURCESTONE_WALL), AddonBlockRegistry.getBlock(AddonBlockNames.CRACKED_POLISHED_SOURCESTONE), true);

        Block sourcestone = BlockRegistry.getBlock(LibBlockNames.SOURCESTONE);
        for (String name : AddonBlockNames.DECORATIVE_SOURCESTONES) {
            Block block = AddonBlockRegistry.getBlock(name);
            addStonecutter(sourcestone, block);
            shapelessBuilder(sourcestone).requires(block).save(consumer, ResourceKey.create(Registries.RECIPE, getRecipeId(block, "crafting/revert/", true).withSuffix("_to_sourcestone")));
        }

        addDoorRecipe(AddonBlockRegistry.getBlock(AddonBlockNames.SOURCESTONE_DOOR), BlockRegistry.getBlock(LibBlockNames.SOURCESTONE), true);
        addDoorRecipe(AddonBlockRegistry.getBlock(AddonBlockNames.POLISHED_SOURCESTONE_DOOR), BlockRegistry.getBlock(LibBlockNames.SMOOTH_SOURCESTONE), true);

        addTrapdoorRecipe(AddonBlockRegistry.getBlock(AddonBlockNames.SOURCESTONE_TRAPDOOR), BlockRegistry.getBlock(LibBlockNames.SOURCESTONE), true);
        addTrapdoorRecipe(AddonBlockRegistry.getBlock(AddonBlockNames.POLISHED_SOURCESTONE_TRAPDOOR), BlockRegistry.getBlock(LibBlockNames.SMOOTH_SOURCESTONE), true);

        addTrapdoorRecipe(AddonBlockRegistry.getBlock(AddonBlockNames.MAGEBLOOM_CARPET), BlockRegistry.getBlock(LibBlockNames.MAGEBLOOM_BLOCK));

        shapedBuilder(AddonItemRegistry.HANDY_HAVERSACK.get())
                .pattern("sgs")
                .pattern("mem")
                .pattern("mmm")
                .define('s', Items.STRING)
                .define('g', Items.GOLD_INGOT)
                .define('m', Blocks.WOOL.purple())
                .define('e', Items.ENDER_PEARL)
                .save(consumer);

        shapedBuilder(AddonItemRegistry.WAYFINDER.get())
                .pattern(" g ")
                .pattern("gag")
                .pattern(" g ")
                .define('g', Items.GOLD_INGOT)
                .define('a', Items.AMETHYST_SHARD)
                .save(consumer);

        addRitualRecipe(RitualLocateStructure.RESOURCE_LOCATION, builder ->
                builder.requires(BlockRegistry.VEXING_LOG)
                    .requires(Items.COMPASS)
                    .requires(ItemTagProvider.SOURCE_GEM_TAG)
                    .requires(AddonItemRegistry.WAYFINDER.get())
        );

        addClearRecipe(AddonItemRegistry.ADVANCED_DOMINION_WAND.get());
        addClearRecipe(AddonItemRegistry.HANDY_HAVERSACK.get());
        addClearRecipe(AddonItemRegistry.XP_JAR.get());
    }

    public void addClearRecipe(ItemLike item) {
        shapelessBuilder(item).requires(item).save(consumer, ResourceKey.create(Registries.RECIPE, getRecipeId(item, "clear_")));
    }

    public void addRitualRecipe(Identifier id, Function<ShapelessRecipeBuilder, ShapelessRecipeBuilder> modifier) {
        addRitualRecipe(id, modifier, null);
    }

    public void addRitualRecipe(Identifier id, Function<ShapelessRecipeBuilder, ShapelessRecipeBuilder> modifier, ICondition condition) {
        ShapelessRecipeBuilder ritualBuilder = modifier.apply(shapelessBuilder(RitualRegistry.getRitualItemMap().get(id)));

        if (condition != null) {
            RecipeOutput conditional = consumer.withConditions(condition);
            ritualBuilder.save(conditional, ResourceKey.create(Registries.RECIPE, id.withPrefix("ritual/")));
        } else {
            ritualBuilder.save(consumer, ResourceKey.create(Registries.RECIPE, id.withPrefix("ritual/")));
        }

    }

    public void addButtonRecipe(ItemLike result, ItemLike material) {
        addButtonRecipe(result, material, false);
    }

    public void addButtonRecipe(ItemLike result, ItemLike material, boolean stonecutter) {
        shapelessBuilder(result).requires(material).save(consumer, ResourceKey.create(Registries.RECIPE, getRecipeId(result, "crafting/buttons/")));

        if (stonecutter) {
            addStonecutter(result, material);
        }
    }

    public void addTrapdoorRecipe(ItemLike result, ItemLike material) {
        addTrapdoorRecipe(result, material, false);
    }

    public void addTrapdoorRecipe(ItemLike result, ItemLike material, boolean stonecutter) {
        shapedBuilder(result)
                .pattern("mm")
                .define('m', material)
                .save(consumer, ResourceKey.create(Registries.RECIPE, getRecipeId(result, "crafting/trapdoors/")));
        if (stonecutter) {
            addStonecutter(result, material);
        }
    }

    public void addDoorRecipe(ItemLike result, ItemLike material) {
        addDoorRecipe(result, material, false);
    }

    public void addDoorRecipe(ItemLike result, ItemLike material, boolean stonecutter) {
        shapedBuilder(result)
                .pattern("mm")
                .pattern("mm")
                .pattern("mm")
                .define('m', material)
                .save(consumer, ResourceKey.create(Registries.RECIPE, getRecipeId(result, "crafting/doors/")));
        if (stonecutter) {
            addStonecutter(result, material);
        }
    }

    public void addWallRecipe(ItemLike result, ItemLike material) {
        addWallRecipe(result, material, false);
    }

    public void addWallRecipe(ItemLike result, ItemLike material, boolean stonecutter) {
        shapedBuilder(result, 6)
                .pattern("   ")
                .pattern("mmm")
                .pattern("mmm")
                .define('m', material)
                .save(consumer, ResourceKey.create(Registries.RECIPE, getRecipeId(result, "crafting/walls/")));
        if (stonecutter) {
            addStonecutter(result, material);
        }
    }

    public void addChainRecipe(ItemLike result, ItemLike material) {
        addChainRecipe(result, material, false);
    }

    public void addChainRecipe(ItemLike result, ItemLike material, boolean stonecutter) {
        shapedBuilder(result)
                .pattern("i")
                .pattern("m")
                .pattern("i")
                .define('i', Items.IRON_NUGGET)
                .define('m', material)
                .save(consumer, ResourceKey.create(Registries.RECIPE, getRecipeId(result, "crafting/chains/")));
        if (stonecutter) {
            addStonecutter(result, material);
        }
    }

    public void addMagelightLanternRecipe(ItemLike result, ItemLike material) {
        addLanternRecipe(result, material, ItemsRegistry.SOURCE_GEM);
    }

    public void addLanternRecipe(ItemLike result, ItemLike material) {
        addLanternRecipe(result, material, Items.TORCH);
    }

    public void addLanternRecipe(ItemLike result, ItemLike material, ItemLike center) {
        shapedBuilder(result)
                .pattern("imi")
                .pattern("msm")
                .pattern("imi")
                .define('i', Items.IRON_NUGGET)
                .define('m', material)
                .define('s', center)
                .save(consumer, ResourceKey.create(Registries.RECIPE, getRecipeId(result, "crafting/lanterns/")));
    }

    public void addBiDirectionalRecipe(ItemLike a, ItemLike b) {
        addBiDirectionalRecipe(a, b, (item) -> item);
    }

    public void addBiDirectionalRecipe(ItemLike a, ItemLike b, Function<Identifier, Identifier> applicator) {
        shapelessBuilder(a).requires(b).save(consumer, ResourceKey.create(Registries.RECIPE, applicator.apply(getRecipeId(a, "reversed_"))));
        shapelessBuilder(b).requires(a).save(consumer, ResourceKey.create(Registries.RECIPE, applicator.apply(getRecipeId(b, "reversed_"))));
    }

    private final HashMap<Identifier, Integer> STONECUTTER_COUNTER = new HashMap<>();

    public void addStonecutter(ItemLike input, ItemLike output) {
        Identifier location = getRecipeId(input, "crafting/stonecutter/", true);
        int counter = STONECUTTER_COUNTER.getOrDefault(location, 0);
        SingleItemRecipeBuilder.stonecutting(Ingredient.of(input), RecipeCategory.DECORATIONS, output, 1).unlockedBy("has_journal", InventoryChangeTrigger.TriggerInstance.hasItems(ItemsRegistry.WORN_NOTEBOOK)).save(consumer, ResourceKey.create(Registries.RECIPE, location.withSuffix("_" + counter)));
        STONECUTTER_COUNTER.put(location, counter + 1);
    }

    public Identifier getRecipeId(ItemLike input) {
        return getRecipeId(input, "", false);
    }

    public Identifier getRecipeId(ItemLike input, String prefix) {
        return getRecipeId(input, prefix, false);
    }

    public Identifier getRecipeId(ItemLike input, String prefix, boolean convert) {
        Identifier loc = BuiltInRegistries.ITEM.getKey(input.asItem()).withPrefix(prefix);
        return convert ? ArsAdditions.prefix(loc.getPath()) : loc;
    }
}
