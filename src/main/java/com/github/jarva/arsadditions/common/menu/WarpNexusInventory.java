package com.github.jarva.arsadditions.common.menu;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class WarpNexusInventory extends SimpleContainer {
    public static final int SLOTS = 9;
    public static final MapCodec<WarpNexusInventory> ATTACHMENT_CODEC = codec(SLOTS);
    public static final Codec<WarpNexusInventory> CODEC = ATTACHMENT_CODEC.codec();

    public WarpNexusInventory(int slots) {
        super(slots);
    }

    public static MapCodec<WarpNexusInventory> codec(int defaultSize) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.INT.fieldOf("Size").orElse(defaultSize).forGetter(WarpNexusInventory::getContainerSize),
                Entry.CODEC.listOf().fieldOf("Items").orElse(List.of()).forGetter(WarpNexusInventory::entries)
        ).apply(instance, (ignoredSize, entries) -> {
            WarpNexusInventory inventory = new WarpNexusInventory(defaultSize);
            for (Entry entry : entries) {
                if (entry.slot >= 0 && entry.slot < inventory.getContainerSize()) {
                    inventory.setItem(entry.slot, entry.stack);
                }
            }
            return inventory;
        }));
    }

    private List<Entry> entries() {
        List<Entry> entries = new ArrayList<>();
        for (int slot = 0; slot < getContainerSize(); slot++) {
            ItemStack stack = getItem(slot);
            if (!stack.isEmpty()) {
                entries.add(new Entry(slot, stack));
            }
        }
        return entries;
    }

    private record Entry(int slot, ItemStack stack) {
        private static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("Slot").forGetter(Entry::slot),
                ItemStack.MAP_CODEC.forGetter(Entry::stack)
        ).apply(instance, Entry::new));
    }
}
