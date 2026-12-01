package com.github.jarva.arsadditions.datagen.tags;

import com.github.jarva.arsadditions.ArsAdditions;
import com.github.jarva.arsadditions.setup.registry.AddonBlockRegistry;
import com.github.jarva.arsadditions.setup.registry.names.AddonBlockNames;
import com.hollingsworth.arsnouveau.common.datagen.BlockTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static com.github.jarva.arsadditions.setup.registry.AddonBlockRegistry.getBlocks;

public class BlockTagDatagen extends TagsProvider<Block> {
    public BlockTagDatagen(PackOutput arg, CompletableFuture<HolderLookup.Provider> future) {
        super(arg, Registries.BLOCK, future, ArsAdditions.MODID);
    }

    public static TagKey<Block> RELOCATION_NOT_SUPPORTED = BlockTags.create(Identifier.fromNamespaceAndPath("c", "relocation_not_supported"));
    public static TagKey<Block> CARRYON_BLACKLIST = BlockTags.create(Identifier.fromNamespaceAndPath("carryon", "block_blacklist"));

    private static List<ResourceKey<Block>> blockKeys(Block[] blocks) {
        return Arrays.stream(blocks).map(block -> block.builtInRegistryHolder().key()).toList();
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider provider) {
        List<ResourceKey<Block>> decorative = blockKeys(getBlocks(AddonBlockNames.DECORATIVE_SOURCESTONES));
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).addAll(decorative);
        this.tag(BlockTagProvider.DECORATIVE_AN).addAll(decorative);

        List<ResourceKey<Block>> walls = blockKeys(getBlocks(AddonBlockNames.WALLS));
        this.tag(BlockTags.WALLS).addAll(walls);
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).addAll(walls);

        List<ResourceKey<Block>> buttons = blockKeys(getBlocks(AddonBlockNames.BUTTONS));
        this.tag(BlockTags.BUTTONS).addAll(buttons);
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).addAll(buttons);

        List<ResourceKey<Block>> lanterns = blockKeys(getBlocks(AddonBlockNames.LANTERNS));
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).addAll(lanterns);

        List<ResourceKey<Block>> magelightLanterns = blockKeys(getBlocks(AddonBlockNames.MAGELIGHT_LANTERNS));
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).addAll(magelightLanterns);

        List<ResourceKey<Block>> chains = blockKeys(getBlocks(AddonBlockNames.CHAINS));
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).addAll(chains);

        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(AddonBlockRegistry.WIXIE_ENCHANTING.get().builtInRegistryHolder().key());

        List<ResourceKey<Block>> doors = blockKeys(getBlocks(AddonBlockNames.DOORS));
        this.tag(BlockTags.DOORS).addAll(doors);
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).addAll(doors);

        List<ResourceKey<Block>> trapdoors = blockKeys(getBlocks(AddonBlockNames.TRAPDOORS));
        this.tag(BlockTags.TRAPDOORS).addAll(trapdoors);
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).addAll(trapdoors);

        List<ResourceKey<Block>> carpets = blockKeys(getBlocks(AddonBlockNames.CARPETS));
        this.tag(BlockTags.WOOL_CARPETS).addAll(carpets);

        this.tag(CARRYON_BLACKLIST).add(AddonBlockRegistry.WARP_NEXUS.get().builtInRegistryHolder().key());
        this.tag(RELOCATION_NOT_SUPPORTED).add(AddonBlockRegistry.WARP_NEXUS.get().builtInRegistryHolder().key());

        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(AddonBlockRegistry.SOURCE_SPAWNER.get().builtInRegistryHolder().key());
    }
}
