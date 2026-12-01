package com.github.jarva.arsadditions.common.recipe;

import com.github.jarva.arsadditions.common.util.codec.ResourceOrTag;
import com.github.jarva.arsadditions.common.util.codec.TagModifier;
import com.github.jarva.arsadditions.setup.registry.AddonRecipeRegistry;
import com.hollingsworth.arsnouveau.api.recipe.ArsMachineRecipe;
import com.hollingsworth.arsnouveau.common.crafting.recipes.CheatSerializer;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

public record SourceSpawnerRecipe(Identifier id, Optional<ResourceOrTag<EntityType<?>>> entity, Optional<Integer> source, Optional<List<TagModifier>> tag_modifiers) implements ArsMachineRecipe<RecipeInput> {
    public boolean isMatch(EntityType<?> entity) {
        return this.entity.map(entityTypeResourceOrTag -> entityTypeResourceOrTag.map(
                entity.builtInRegistryHolder()::is,
                key -> EntityType.getKey(entity).equals(key.identifier())
        ).orElse(false)).orElse(true);
    }

    @Override
    public boolean matches(RecipeInput recipeInput, Level level) {
        return false;
    }

    @Override
    public ItemStack assemble(RecipeInput recipeInput) {
        return ItemStack.EMPTY;
    }

    @Override
    public RecipeSerializer<SourceSpawnerRecipe> getSerializer() {
        return AddonRecipeRegistry.SOURCE_SPAWNER_SERIALIZER.get();
    }

    @Override
    public RecipeType<SourceSpawnerRecipe> getType() {
        return AddonRecipeRegistry.SOURCE_SPAWNER_TYPE.get();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    public static class Serializer {
        public static final MapCodec<SourceSpawnerRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Identifier.CODEC.fieldOf("id").forGetter(SourceSpawnerRecipe::id),
                ResourceOrTag.ENTITY_TYPE_CODEC.codec().optionalFieldOf("entity").forGetter(SourceSpawnerRecipe::entity),
                Codec.INT.optionalFieldOf("source").forGetter(SourceSpawnerRecipe::source),
                TagModifier.CODEC.listOf().optionalFieldOf("tag_modifiers").forGetter(SourceSpawnerRecipe::tag_modifiers)
        ).apply(instance, SourceSpawnerRecipe::new));

        public static RecipeSerializer<SourceSpawnerRecipe> create() {
            return new RecipeSerializer<>(CODEC, CheatSerializer.create(CODEC));
        }
    }
}
