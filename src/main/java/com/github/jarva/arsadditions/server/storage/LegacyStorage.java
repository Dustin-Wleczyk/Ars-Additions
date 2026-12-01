package com.github.jarva.arsadditions.server.storage;

import net.minecraft.SharedConstants;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.SavedDataStorage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

final class LegacyStorage {
    private LegacyStorage() {}

    static <T extends SavedData> T getOrImport(ServerLevel level, SavedDataStorage storage, SavedDataType<T> type,
                                               Path targetFolder, Path... legacyFiles) {
        T current = storage.get(type);
        if (current != null) {
            return current;
        }

        Path target = type.id().withSuffix(".dat").resolveAgainst(targetFolder);
        if (!Files.notExists(target)) {
            throw new IllegalStateException("Could not read " + target);
        }
        for (Path legacy : legacyFiles) {
            if (Files.notExists(legacy)) continue;
            try {
                var version = SharedConstants.getCurrentVersion().dataVersion().version();
                var root = storage.readTagFromDisk(legacy, null, version).getCompound("data").orElseThrow();
                var ops = level.registryAccess().createSerializationContext(NbtOps.INSTANCE);
                T imported = type.codecFactory().create(level).parse(ops, root).getOrThrow();
                storage.set(type, imported);
                imported.setDirty();
                return imported;
            } catch (IOException | RuntimeException ex) {
                throw new IllegalStateException("Could not import " + legacy, ex);
            }
        }
        return storage.computeIfAbsent(type);
    }
}
