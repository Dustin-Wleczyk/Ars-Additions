package com.github.jarva.arsadditions.client.util;

import com.github.jarva.arsadditions.ArsAdditions;
import com.github.jarva.arsadditions.common.menu.WarpNexusInventory;
import com.github.jarva.arsadditions.setup.networking.OpenNexusPacket;
import com.github.jarva.arsadditions.setup.networking.PacketRequestEntitySearch;
import com.github.jarva.arsadditions.setup.networking.SendLocalWeatherStatus;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;

@EventBusSubscriber(modid = ArsAdditions.MODID, value = Dist.CLIENT)
public class ClientPayloadHandlers {
    @SubscribeEvent
    public static void register(RegisterClientPayloadHandlersEvent event) {
        event.register(OpenNexusPacket.TYPE, (packet, context) -> {
            var player = context.player();
            var ops = player.registryAccess().createSerializationContext(NbtOps.INSTANCE);
            WarpNexusInventory.CODEC.parse(ops, packet.tag())
                    .resultOrPartial(ArsAdditions.LOGGER::error)
                    .ifPresent(inventory ->
                            ClientUtil.openWarpScreen(ContainerLevelAccess.create(player.level(), packet.pos()), inventory));
        });
        event.register(SendLocalWeatherStatus.TYPE, SendLocalWeatherStatus::handleData);
        event.register(PacketRequestEntitySearch.TYPE, PacketRequestEntitySearch::handleData);
    }
}
