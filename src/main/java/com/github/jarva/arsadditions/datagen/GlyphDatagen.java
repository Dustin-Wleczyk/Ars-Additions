package com.github.jarva.arsadditions.datagen;

import com.github.jarva.arsadditions.common.glyph.EffectMark;
import com.github.jarva.arsadditions.common.glyph.MethodRecall;
import com.github.jarva.arsadditions.common.glyph.MethodRetaliate;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.registry.RitualRegistry;
import com.hollingsworth.arsnouveau.api.spell.AbstractSpellPart;
import com.hollingsworth.arsnouveau.common.datagen.GlyphRecipeProvider;
import com.hollingsworth.arsnouveau.common.lib.RitualLib;
import com.hollingsworth.arsnouveau.setup.registry.BlockRegistry;
import com.hollingsworth.arsnouveau.setup.registry.ItemsRegistry;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataGenerator;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static com.hollingsworth.arsnouveau.setup.registry.RegistryHelper.getRegistryName;

public class GlyphDatagen extends GlyphRecipeProvider {
    private final CompletableFuture<HolderLookup.Provider> lookupProvider;

    public GlyphDatagen(DataGenerator generatorIn, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(generatorIn);
        this.lookupProvider = lookupProvider;
    }

    @Override
    public void collectJsons(CachedOutput cache) {
        addRecipe(cache, MethodRetaliate.INSTANCE, i(Items.NETHERITE_SWORD), i(Items.ENCHANTED_BOOK));
        addRecipe(cache, MethodRecall.INSTANCE, i(ItemsRegistry.CONJURATION_ESSENCE), i(Items.ENDER_PEARL), i(ItemsRegistry.SCRYER_SCROLL), i(ItemsRegistry.SCRY_CASTER));
        addRecipe(cache, EffectMark.INSTANCE, i(ItemsRegistry.MANIPULATION_ESSENCE), i(Items.ENDER_PEARL), i(BlockRegistry.MOB_JAR), i(RitualRegistry.getRitualItemMap().get(ArsNouveau.prefix(RitualLib.CONTAINMENT))));
    }

    private Ingredient i(ItemLike item) {
        return Ingredient.of(item);
    }

    private void addRecipe(CachedOutput cache, AbstractSpellPart part, Ingredient... ingredients) {
        var ops = lookupProvider.join().createSerializationContext(JsonOps.INSTANCE);
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "ars_nouveau:glyph");
        recipe.addProperty("exp", getExpFromTier(part));
        recipe.add("inputs", Ingredient.CODEC.listOf().encodeStart(ops, List.of(ingredients)).getOrThrow());
        recipe.add("output", ItemStackTemplate.CODEC.encodeStart(ops, new ItemStackTemplate(part.glyphItem)).getOrThrow());
        saveStable(cache, recipe, getScribeGlyphPath(output, part.glyphItem));
    }

    protected static Path getScribeGlyphPath(Path pathIn, Item glyph) {
        return pathIn.resolve("data/" + Setup.root + "/recipe/" + getRegistryName(glyph).getPath() + ".json");
    }
}
