package com.github.jarva.arsadditions.server.storage;

import com.github.jarva.arsadditions.ArsAdditions;
import com.github.jarva.arsadditions.server.sync.SourceJarSync;
import com.mojang.serialization.Codec;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class EnderSourceData extends SavedData {
    private static final String FILE_NAME = "ender_source_data";
    private static final Codec<EnderSourceData> CODEC = Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.INT)
            .xmap(EnderSourceData::new, data -> data.source);
    private static final SavedDataType<EnderSourceData> TYPE =
            new SavedDataType<>(ArsAdditions.prefix(FILE_NAME), EnderSourceData::create, CODEC);

    public final HashMap<UUID, Integer> source = new HashMap<>();

    public EnderSourceData() {}

    private EnderSourceData(Map<UUID, Integer> source) {
        this.source.putAll(source);
    }

    public void update(UUID uuid, int source) {
        this.source.put(uuid, source);
        setDirty();
    }

    public static EnderSourceData create() {
        return new EnderSourceData();
    }

    public static EnderSourceData getData(MinecraftServer server) {
        var folder = server.getWorldPath(LevelResource.DATA);
        return LegacyStorage.getOrImport(server.overworld(), server.getDataStorage(), TYPE, folder,
                folder.resolve(FILE_NAME + ".dat"));
    }

    public static int getSource(MinecraftServer server, UUID uuid) {
        return EnderSourceData.getData(server).source.computeIfAbsent(uuid, k -> 0);
    }

    public static void setSource(MinecraftServer server, UUID uuid, int source) {
        if (source != EnderSourceData.getSource(server, uuid)) {
            EnderSourceData data = EnderSourceData.getData(server);
            data.update(uuid, source);
            SourceJarSync.updateSourceLevel(server, uuid);
        }
    }
}
