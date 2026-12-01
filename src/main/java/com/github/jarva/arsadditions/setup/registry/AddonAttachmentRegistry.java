package com.github.jarva.arsadditions.setup.registry;

import com.github.jarva.arsadditions.ArsAdditions;
import com.github.jarva.arsadditions.common.data.WeatherStatus;
import com.github.jarva.arsadditions.common.menu.WarpNexusInventory;
import com.hollingsworth.arsnouveau.client.particle.ParticleColor;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class AddonAttachmentRegistry {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, ArsAdditions.MODID);

    private static final Supplier<AttachmentType<WarpNexusInventory>> SINGLE_ITEM_HANDLER = ATTACHMENT_TYPES.register(
            "single_item_handler", () -> AttachmentType.builder(() -> new WarpNexusInventory(1)).serialize(WarpNexusInventory.codec(1)).build()
    );
    public static final Supplier<AttachmentType<WarpNexusInventory>> WARP_NEXUS_INVENTORY = ATTACHMENT_TYPES.register(
            "warp_nexus_inventory", () -> AttachmentType.builder(() -> new WarpNexusInventory(WarpNexusInventory.SLOTS)).serialize(WarpNexusInventory.ATTACHMENT_CODEC).copyOnDeath().build()
    );
    private static final Supplier<AttachmentType<ParticleColor>> PARTICLE_COLOR = ATTACHMENT_TYPES.register(
            "particle_color", () -> AttachmentType.builder(ParticleColor::defaultParticleColor).serialize(ParticleColor.CODEC).build()
    );
    public static final Supplier<AttachmentType<WeatherStatus>> LOCAL_WEATHER = ATTACHMENT_TYPES.register(
            "local_weather_status", () -> AttachmentType.builder(() -> WeatherStatus.NONE).serialize(WeatherStatus.CODEC.optionalFieldOf("value", WeatherStatus.NONE)).build()
    );
}
