package com.github.jarva.arsadditions.common.item;

import com.github.jarva.arsadditions.setup.registry.names.AddonItemNames;
import com.github.jarva.arsadditions.setup.registry.AddonItemRegistry;
import com.github.jarva.arsadditions.server.util.LocateUtil;
import com.github.jarva.arsadditions.setup.registry.AddonBlockRegistry;
import com.hollingsworth.arsnouveau.common.items.StableWarpScroll;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;


public class NexusWarpScroll extends StableWarpScroll {
    public NexusWarpScroll() {
        super(AddonItemRegistry.defaultItemProperties(AddonItemNames.NEXUS_WARP_SCROLL).stacksTo(1).rarity(Rarity.UNCOMMON));
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        return false;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!(level instanceof ServerLevel serverLevel)) return InteractionResult.PASS;

        if (level.getBlockState(context.getClickedPos()).is(AddonBlockRegistry.WARP_NEXUS.get())) {
            LocateUtil.setScrollData(serverLevel, context.getItemInHand(), context.getClickedPos());
        }

        return InteractionResult.PASS;
    }

}
