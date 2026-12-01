package com.github.jarva.arsadditions.common.item;

import com.github.jarva.arsadditions.server.storage.EnderSourceData;
import com.hollingsworth.arsnouveau.common.items.data.BlockFillContents;
import com.hollingsworth.arsnouveau.setup.registry.DataComponentRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

public class EnderSourceJarItem extends BlockItem {
    public EnderSourceJarItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        if (level.getGameTime() % 10 != 0) return;

        int itemSource = BlockFillContents.get(stack);
        int source = EnderSourceData.getSource(level.getServer(), entity.getUUID());

        if (itemSource != source) {
            stack.set(DataComponentRegistry.BLOCK_FILL_CONTENTS, new BlockFillContents(source));
        }
    }
}
