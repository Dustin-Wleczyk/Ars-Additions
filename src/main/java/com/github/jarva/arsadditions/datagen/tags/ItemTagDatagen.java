package com.github.jarva.arsadditions.datagen.tags;

import com.github.jarva.arsadditions.ArsAdditions;
import com.github.jarva.arsadditions.common.ritual.RitualChunkLoading;
import com.github.jarva.arsadditions.setup.registry.AddonItemRegistry;
import com.github.jarva.arsadditions.setup.registry.CharmRegistry;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.registry.RitualRegistry;
import com.hollingsworth.arsnouveau.common.datagen.ItemTagProvider;
import com.hollingsworth.arsnouveau.common.items.RitualTablet;
import com.hollingsworth.arsnouveau.setup.registry.ItemRegistryWrapper;
import com.hollingsworth.arsnouveau.setup.registry.ItemsRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import java.util.Comparator;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class ItemTagDatagen extends TagsProvider<Item> {
    public static TagKey<Item> FORGOTTEN_KNOWLEDGE_GLYPHS = ItemTags.create(Identifier.fromNamespaceAndPath(ArsAdditions.MODID, "forgotten_knowledge"));
    public static TagKey<Item> BELTS = ItemTags.create(Identifier.fromNamespaceAndPath("curios", "belt"));
    public static TagKey<Item> CHARMS = ItemTags.create(Identifier.fromNamespaceAndPath("curios", "charm"));
    public static TagKey<Item> SPELLWEAVE_INCOMPATIBLE = ItemTags.create(ArsAdditions.prefix("spellweave_compatible"));

    public static final TagKey<Item> MAGIC_HOOD = ItemTags.create(Identifier.fromNamespaceAndPath(ArsNouveau.MODID, "hood"));
    public static final TagKey<Item> MAGIC_ROBE = ItemTags.create(Identifier.fromNamespaceAndPath(ArsNouveau.MODID, "robe"));
    public static final TagKey<Item> MAGIC_LEG = ItemTags.create(Identifier.fromNamespaceAndPath(ArsNouveau.MODID, "legs"));
    public static final TagKey<Item> MAGIC_BOOT = ItemTags.create(Identifier.fromNamespaceAndPath(ArsNouveau.MODID, "boot"));

    public ItemTagDatagen(PackOutput arg, CompletableFuture<HolderLookup.Provider> future) {
        super(arg, Registries.ITEM, future, ArsAdditions.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        this.tag(ItemTags.BOOKSHELF_BOOKS).add(AddonItemRegistry.CODEX_ENTRY.get().builtInRegistryHolder().key(), AddonItemRegistry.CODEX_ENTRY_LOST.get().builtInRegistryHolder().key(), AddonItemRegistry.CODEX_ENTRY_ANCIENT.get().builtInRegistryHolder().key(), ItemsRegistry.CASTER_TOME.get().builtInRegistryHolder().key());
        this.tag(FORGOTTEN_KNOWLEDGE_GLYPHS);

        RitualTablet chunkLoading = RitualRegistry.getRitualItemMap().get(RitualChunkLoading.RESOURCE_LOCATION);
        this.tag(ItemTagProvider.RITUAL_TRADE_BLACKLIST).add(chunkLoading.builtInRegistryHolder().key());
        this.tag(ItemTagProvider.RITUAL_LOOT_BLACKLIST).add(chunkLoading.builtInRegistryHolder().key());

        this.tag(BELTS).add(AddonItemRegistry.LECTERN_REMOTE.get().builtInRegistryHolder().key(), AddonItemRegistry.ADVANCED_LECTERN_REMOTE.get().builtInRegistryHolder().key());

        for (Map.Entry<CharmRegistry.CharmType, ItemRegistryWrapper<Item>> entry : AddonItemRegistry.CHARMS.entrySet().stream().sorted(Comparator.comparing(entry -> entry.getKey().getName())).toList()) {
            this.tag(CHARMS).add(entry.getValue().get().builtInRegistryHolder().key());
        }

        this.tag(MAGIC_HOOD)
                .add(ItemsRegistry.SORCERER_HOOD.asItem().builtInRegistryHolder().key())
                .add(ItemsRegistry.ARCANIST_HOOD.asItem().builtInRegistryHolder().key())
                .add(ItemsRegistry.BATTLEMAGE_HOOD.asItem().builtInRegistryHolder().key());

        this.tag(MAGIC_ROBE)
                .add(ItemsRegistry.SORCERER_ROBES.asItem().builtInRegistryHolder().key())
                .add(ItemsRegistry.ARCANIST_ROBES.asItem().builtInRegistryHolder().key())
                .add(ItemsRegistry.BATTLEMAGE_ROBES.asItem().builtInRegistryHolder().key());

        this.tag(MAGIC_LEG)
                .add(ItemsRegistry.SORCERER_LEGGINGS.asItem().builtInRegistryHolder().key())
                .add(ItemsRegistry.ARCANIST_LEGGINGS.asItem().builtInRegistryHolder().key())
                .add(ItemsRegistry.BATTLEMAGE_LEGGINGS.asItem().builtInRegistryHolder().key());

        this.tag(MAGIC_BOOT)
                .add(ItemsRegistry.SORCERER_BOOTS.asItem().builtInRegistryHolder().key())
                .add(ItemsRegistry.ARCANIST_BOOTS.asItem().builtInRegistryHolder().key())
                .add(ItemsRegistry.BATTLEMAGE_BOOTS.asItem().builtInRegistryHolder().key());

        this.tag(SPELLWEAVE_INCOMPATIBLE)
                .addOptionalTag(MAGIC_HOOD)
                .addOptionalTag(MAGIC_ROBE)
                .addOptionalTag(MAGIC_LEG)
                .addOptionalTag(MAGIC_BOOT);
    }
}
