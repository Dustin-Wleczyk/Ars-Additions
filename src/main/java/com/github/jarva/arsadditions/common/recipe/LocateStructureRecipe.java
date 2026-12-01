package com.github.jarva.arsadditions.common.recipe;

import com.github.jarva.arsadditions.common.item.data.ExplorationScrollData;
import com.github.jarva.arsadditions.common.util.LangUtil;
import com.github.jarva.arsadditions.common.util.codec.ResourceOrTag;
import com.github.jarva.arsadditions.server.util.LocateUtil;
import com.github.jarva.arsadditions.setup.registry.AddonRecipeRegistry;
import com.hollingsworth.arsnouveau.api.recipe.ArsMachineRecipe;
import com.hollingsworth.arsnouveau.common.crafting.recipes.CheatSerializer;
import com.hollingsworth.arsnouveau.common.crafting.recipes.EnchantingApparatusRecipe;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.List;

public class LocateStructureRecipe implements ArsMachineRecipe<RecipeInput> {
    private final Identifier id;
    private final List<ResourceOrTag<Item>> augments;
    private final ResourceOrTag<Structure> structure;
    private final boolean skipKnownStructures;
    private final int radius;

    public LocateStructureRecipe(Identifier id, List<ResourceOrTag<Item>> augments, ResourceOrTag<Structure> structure, int radius, boolean skipKnownStructures) {
        this.id = id;
        this.augments = augments;
        this.structure = structure;
        this.radius = radius;
        this.skipKnownStructures = skipKnownStructures;

    }

    public boolean matches(List<ItemStack> input) {
        List<Ingredient> ingredients = getIngredients();
        return ingredients.size() == augments.size() && EnchantingApparatusRecipe.doItemsMatch(input, ingredients);
    }

    @Override
    public boolean matches(RecipeInput recipeInput, Level level) {
        return false;
    }

    @Override
    public ItemStack assemble(RecipeInput recipeInput) {
        return ItemStack.EMPTY;
    }

    public List<Ingredient> getIngredients() {
        return augments.stream().flatMap(augment ->
                augment.tag().flatMap(BuiltInRegistries.ITEM::get).map(Ingredient::of)
                        .or(() -> augment.key().flatMap(BuiltInRegistries.ITEM::get)
                                .map(Holder::value).map(Ingredient::of)).stream()
        ).toList();
    }

    private List<ResourceOrTag<Item>> getAugments() {
        return augments;
    }

    public ResourceOrTag<Structure> getStructure() {
        return structure;
    }

    public Component getName() {
        return structure.map(tag -> tag.location().getPath(), key -> key.identifier().getPath())
            .map(LangUtil::toTitleCase)
            .orElse(Component.empty());
    }

    public HolderSet<Structure> getStructureHolder(ServerLevel level) {
        return structure.tag()
            .map(tag -> LocateUtil.holderFromTag(level, tag))
            .or(() -> structure.key().map(value -> LocateUtil.holderFromResource(level, value)))
            .orElse(null);
    }

    public Identifier getId() {
        return id;
    }

    public int getRadius() {
        return radius;
    }

    public boolean getSkipExisting() {
        return skipKnownStructures;
    }

    @Override
    public RecipeSerializer<LocateStructureRecipe> getSerializer() {
        return AddonRecipeRegistry.LOCATE_STRUCTURE_SERIALIZER.get();
    }

    @Override
    public RecipeType<LocateStructureRecipe> getType() {
        return AddonRecipeRegistry.LOCATE_STRUCTURE_TYPE.get();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    public static class Serializer {
        public static final MapCodec<LocateStructureRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Identifier.CODEC.fieldOf("id").forGetter(LocateStructureRecipe::getId),
                ResourceOrTag.ITEM_CODEC.codec().listOf().fieldOf("augments").forGetter(LocateStructureRecipe::getAugments),
                ResourceOrTag.STRUCTURE_CODEC.fieldOf("structure").forGetter(LocateStructureRecipe::getStructure),
                Codec.INT.optionalFieldOf("radius", ExplorationScrollData.DEFAULT_SEARCH_RADIUS).forGetter(LocateStructureRecipe::getRadius),
                Codec.BOOL.optionalFieldOf("skip_known_structures", ExplorationScrollData.DEFAULT_SKIP_EXISTING).forGetter(LocateStructureRecipe::getSkipExisting)
        ).apply(instance, LocateStructureRecipe::new));

        public static RecipeSerializer<LocateStructureRecipe> create() {
            return new RecipeSerializer<>(CODEC, CheatSerializer.create(CODEC));
        }
    }
}
