package com.github.jarva.arsadditions.setup.networking;

import com.github.jarva.arsadditions.ArsAdditions;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = ArsAdditions.MODID)
public class NetworkHandler {
    private static final String PROTOCOL_VERSION = "1";

    @SubscribeEvent
    public static void registerPayloads(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);

        registrar.playToServer(
                TeleportNexusPacket.TYPE,
                TeleportNexusPacket.STREAM_CODEC,
                TeleportNexusPacket::handleData
        );
        registrar.playToClient(
                OpenNexusPacket.TYPE,
                OpenNexusPacket.STREAM_CODEC
        );
        registrar.playToServer(
                OpenTerminalPacket.TYPE,
                OpenTerminalPacket.STREAM_CODEC,
                OpenTerminalPacket::handleData
        );
        registrar.playToClient(
                SendLocalWeatherStatus.TYPE,
                SendLocalWeatherStatus.STREAM_CODEC
        );
        registrar.playToServer(
                PacketUpdateAdvancedDominionWand.TYPE,
                PacketUpdateAdvancedDominionWand.STREAM_CODEC,
                PacketUpdateAdvancedDominionWand::handleData
        );
        registrar.playToServer(
                PacketMultiTargetConnection.TYPE,
                PacketMultiTargetConnection.STREAM_CODEC,
                PacketMultiTargetConnection::handleData
        );
        registrar.playToClient(
                PacketRequestEntitySearch.TYPE,
                PacketRequestEntitySearch.STREAM_CODEC
        );
        registrar.playToServer(
                PacketMemoryCrystalAction.TYPE,
                PacketMemoryCrystalAction.STREAM_CODEC,
                PacketMemoryCrystalAction::handleData
        );
    }

    public static void sendToPlayerClient(CustomPacketPayload msg, ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, msg);
    }

    public static void sendToServer(CustomPacketPayload msg) {
        ClientPacketDistributor.sendToServer(msg);
    }
}