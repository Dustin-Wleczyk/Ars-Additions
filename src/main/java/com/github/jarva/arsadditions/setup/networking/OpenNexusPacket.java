package com.github.jarva.arsadditions.setup.networking;

import com.github.jarva.arsadditions.ArsAdditions;
import com.github.jarva.arsadditions.common.menu.WarpNexusInventory;
import com.github.jarva.arsadditions.setup.registry.AddonAttachmentRegistry;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public record OpenNexusPacket(BlockPos pos, CompoundTag tag) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<OpenNexusPacket> TYPE = new CustomPacketPayload.Type<>(ArsAdditions.prefix("open_nexus"));

    public static final StreamCodec<ByteBuf, OpenNexusPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, OpenNexusPacket::pos,
            ByteBufCodecs.COMPOUND_TAG, OpenNexusPacket::tag,
            OpenNexusPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void openNexus(Player player, BlockPos pos) {
        if (player instanceof ServerPlayer serverPlayer) {
            WarpNexusInventory nexus = player.getData(AddonAttachmentRegistry.WARP_NEXUS_INVENTORY);
            var ops = player.registryAccess().createSerializationContext(NbtOps.INSTANCE);
            CompoundTag tag = (CompoundTag) WarpNexusInventory.CODEC.encodeStart(ops, nexus).getOrThrow();
            NetworkHandler.sendToPlayerClient(new OpenNexusPacket(pos, tag), serverPlayer);
        }
    }
}
