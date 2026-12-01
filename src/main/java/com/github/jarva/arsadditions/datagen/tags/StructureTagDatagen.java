package com.github.jarva.arsadditions.datagen.tags;

import com.github.jarva.arsadditions.ArsAdditions;
import com.hollingsworth.arsnouveau.common.datagen.StructureTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagBuilder;
import net.minecraft.tags.TagFile;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class StructureTagDatagen extends TagsProvider<Structure> {
    public static TagKey<Structure> ON_EXPLORER_WARP_SCROLL = create("on_explorer_warp_scroll");
    public static TagKey<Structure> RUINED_PORTALS = create("ruined_portals");

    public static TagKey<Structure> MONUMENT = create("monument");
    public static TagKey<Structure> DESERT_TEMPLE = create("desert_temple");
    public static TagKey<Structure> JUNGLE_TEMPLE = create("jungle_temple");
    public static TagKey<Structure> STRONGHOLD = create("stronghold");
    public static TagKey<Structure> NETHER_FORTRESS = create("nether_fortress");
    public static TagKey<Structure> ANCIENT_CITY = create("ancient_city");
    public static TagKey<Structure> PILLAGER_OUTPOST = create("pillager_outpost");
    public static TagKey<Structure> IGLOO = create("igloo");
    public static TagKey<Structure> TRAIL_RUINS = create("trail_ruins");
    public static TagKey<Structure> WITCH_HUT = create("witch_hut");
    public static TagKey<Structure> BASTION = create("bastion");
    public static TagKey<Structure> END_CITY = create("end_city");
    public static TagKey<Structure> TRIAL_CHAMBERS = create("trial_chambers");
    public static TagKey<Structure> WOODLAND_MANSION = create("woodland_mansion");

    public StructureTagDatagen(PackOutput arg, CompletableFuture<HolderLookup.Provider> future) {
        super(arg, Registries.STRUCTURE, future, ArsAdditions.MODID);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider provider) {
        this.tag(MONUMENT)
                .addOptional(BuiltinStructures.OCEAN_MONUMENT)
                .addOptionalTag(TagKey.create(Registries.STRUCTURE, parse("betteroceanmonuments:better_ocean_monuments")));
        this.tag(DESERT_TEMPLE)
                .addOptional(BuiltinStructures.DESERT_PYRAMID)
                .addOptionalTag(TagKey.create(Registries.STRUCTURE, parse("betterdeserttemples:better_desert_temples")));
        this.tag(JUNGLE_TEMPLE)
                .addOptional(BuiltinStructures.JUNGLE_TEMPLE)
                .addOptionalTag(TagKey.create(Registries.STRUCTURE, parse("betterjungletemples:better_jungle_temples")));
        this.tag(STRONGHOLD)
                .addOptional(BuiltinStructures.STRONGHOLD)
                .addOptionalTag(TagKey.create(Registries.STRUCTURE, parse("betterstrongholds:better_strongholds")));
        this.tag(NETHER_FORTRESS)
                .addOptional(BuiltinStructures.FORTRESS)
                .addOptionalTag(TagKey.create(Registries.STRUCTURE, parse("betterfortresses:better_fortresses")));
        this.tag(ANCIENT_CITY)
                .addOptional(BuiltinStructures.ANCIENT_CITY);
        this.tag(PILLAGER_OUTPOST)
                .addOptional(BuiltinStructures.PILLAGER_OUTPOST)
                .addOptionalTag(TagKey.create(Registries.STRUCTURE, parse("minecraft:pillager_outpost")));
        this.tag(IGLOO)
                .addOptional(BuiltinStructures.IGLOO);
        this.tag(TRAIL_RUINS)
                .addOptional(BuiltinStructures.TRAIL_RUINS);
        this.tag(WITCH_HUT)
                .addOptional(BuiltinStructures.SWAMP_HUT)
                .addOptional(ResourceKey.create(Registries.STRUCTURE, parse("betterwitchhuts:witch_hut")));
        this.tag(BASTION)
                .addOptional(BuiltinStructures.BASTION_REMNANT);
        this.tag(END_CITY)
                .addOptional(BuiltinStructures.END_CITY);
        this.tag(TRIAL_CHAMBERS)
                .addOptional(BuiltinStructures.TRIAL_CHAMBERS);
        this.tag(WOODLAND_MANSION)
                .addOptional(BuiltinStructures.WOODLAND_MANSION);

    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        // These four structures are owned datapack JSONs, outside the builtin datagen lookup.
        TagBuilder scroll = TagBuilder.create()
                .addTag(MONUMENT.location())
                .addTag(DESERT_TEMPLE.location())
                .addTag(JUNGLE_TEMPLE.location())
                .addTag(STRONGHOLD.location())
                .addTag(NETHER_FORTRESS.location())
                .addTag(ANCIENT_CITY.location())
                .addTag(PILLAGER_OUTPOST.location())
                .addTag(IGLOO.location())
                .addTag(WITCH_HUT.location())
                .addTag(StructureTagProvider.WILDEN_DEN.location())
                .addElement(shippedStructure("nexus_tower"))
                .addElement(shippedStructure("arcane_library"));
        TagBuilder portals = TagBuilder.create()
                .addElement(shippedStructure("ruined_portal"))
                .addElement(shippedStructure("ruined_portal_large"));
        return CompletableFuture.allOf(
                super.run(output),
                saveTag(output, ON_EXPLORER_WARP_SCROLL, scroll),
                saveTag(output, RUINED_PORTALS, portals)
        );
    }

    private CompletableFuture<?> saveTag(CachedOutput output, TagKey<Structure> key, TagBuilder builder) {
        return DataProvider.saveStable(output, TagFile.CODEC, new TagFile(builder.build(), false, List.of()),
                getPath(key.location()));
    }

    private Identifier shippedStructure(String name) {
        String resource = "data/" + ArsAdditions.MODID + "/worldgen/structure/" + name + ".json";
        var contents = ModList.get().getModFileById(ArsAdditions.MODID).getFile().getContents();
        if (!contents.containsFile(resource)) throw new IllegalStateException("Missing Additions structure " + resource);
        return structure(name).identifier();
    }

    public static TagKey<Structure> create(String name) {
        return TagKey.create(Registries.STRUCTURE, ArsAdditions.prefix(name));
    }

    public static ResourceKey<Structure> structure(String name) {
        return ResourceKey.create(Registries.STRUCTURE, ArsAdditions.prefix(name));
    }

    public static Identifier parse(String name) {
        return Identifier.parse(name);
    }
}
