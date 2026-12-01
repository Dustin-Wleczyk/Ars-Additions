package com.github.jarva.arsadditions.common.item.curios;

import com.github.jarva.arsadditions.setup.registry.names.AddonItemNames;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class StabilizedWarpIndex extends WarpIndex {
    public StabilizedWarpIndex() {
        super(AddonItemNames.STABILIZED_WARP_INDEX);
    }

    @Override
    public boolean canActivate(Level worldIn, ItemStack stack, Player playerIn, InteractionHand handIn) {
        return true;
    }
}
