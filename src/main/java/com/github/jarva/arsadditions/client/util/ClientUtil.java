package com.github.jarva.arsadditions.client.util;

import com.github.jarva.arsadditions.client.gui.WarpNexusScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.ContainerLevelAccess;
import com.github.jarva.arsadditions.common.menu.WarpNexusInventory;

public class ClientUtil {
    public static void openWarpScreen(ContainerLevelAccess access, WarpNexusInventory itemStackHandler) {
        Minecraft.getInstance().gui.setScreen(new WarpNexusScreen(access, itemStackHandler));
    }
}
