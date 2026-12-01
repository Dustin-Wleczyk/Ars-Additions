package com.github.jarva.arsadditions.datagen;

import com.github.jarva.arsadditions.datagen.client.BlockStateDatagen;
import com.github.jarva.arsadditions.datagen.recipes.*;
import com.github.jarva.arsadditions.datagen.tags.BlockTagDatagen;
import com.github.jarva.arsadditions.datagen.tags.EntityTypeTagDatagen;
import com.github.jarva.arsadditions.datagen.tags.ItemTagDatagen;
import com.github.jarva.arsadditions.datagen.tags.StructureTagDatagen;
import com.github.jarva.arsadditions.datagen.worldgen.ProcessorDatagen;
import com.hollingsworth.arsnouveau.common.datagen.ModDatagen;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeProvider;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;

import java.util.Set;
import net.minecraft.data.DataGenerator;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import static com.github.jarva.arsadditions.ArsAdditions.MODID;

@EventBusSubscriber(modid = MODID)
public class Setup {

    public static String root = MODID;

    // runData emits both assets and datapack resources through GatherDataEvent.Client.
    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        DataGenerator gen = event.getGenerator();
        var world = event.getWorldLookupProvider();
        ModDatagen.registries = world;
        var reloadable = new RegistrySetBuilder()
                .add(RecipeProvider.asBootstrap(RecipeDatagen::new))
                .add(Registries.LOOT_TABLE, new DefaultLootDatagen());
        event.addProvider(DatapackBuiltinEntriesProvider.forReloadableLayer(gen.getPackOutput(),
                "Ars Additions recipes and loot", world, event.getReloadableLookupProvider(), reloadable, Set.of(MODID)));

        event.addProvider(new LangDatagen(gen.getPackOutput(), root, "en_us"));
        event.addProvider(new EnchantingAppDatagen(gen));
        event.addProvider(new ImbuementDatagen(gen));
        event.addProvider(new GlyphDatagen(gen, world));
        event.addProvider(new ProcessorDatagen(gen, world));
        event.addProvider(new ItemTagDatagen(gen.getPackOutput(), world));
        event.addProvider(new StructureTagDatagen(gen.getPackOutput(), world));
        event.addProvider(new BlockTagDatagen(gen.getPackOutput(), world));
        event.addProvider(new EntityTypeTagDatagen(gen.getPackOutput(), world));
        event.addProvider(new AdvancementDatagen(gen.getPackOutput(), world));
        event.addProvider(new BlockStateDatagen(gen.getPackOutput()));
        event.addProvider(new LocateStructureProvider(gen));
        event.addProvider(new SourceSpawnerProvider(gen));
        event.addProvider(new CharmChargingProvider(gen));
        event.addProvider(new BulkScribingProvider(gen));
        event.addProvider(new ImbueSpellScrollProvider(gen));
        event.addProvider(new CuriosDatagen(gen.getPackOutput(), world));
        event.addProvider(new EnchantmentDatagen(gen.getPackOutput(), world));
    }
}
