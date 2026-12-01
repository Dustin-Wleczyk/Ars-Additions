package com.github.jarva.arsadditions.common.item;

import com.github.jarva.arsadditions.setup.registry.names.AddonItemNames;
import com.github.jarva.arsadditions.ArsAdditions;
import com.github.jarva.arsadditions.common.item.data.WayfinderData;
import com.github.jarva.arsadditions.setup.registry.AddonDataComponentRegistry;
import com.github.jarva.arsadditions.setup.registry.AddonItemRegistry;
import com.hollingsworth.arsnouveau.ArsNouveau;
import net.minecraft.util.Util;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
import net.minecraft.world.item.component.LodestoneTracker;


public class Wayfinder extends Item {
    public Wayfinder() {
        super(AddonItemRegistry.defaultItemProperties(AddonItemNames.WAYFINDER).stacksTo(1));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        if (stack.has(AddonDataComponentRegistry.WAYFINDER_DATA)) {
            WayfinderData data = stack.get(AddonDataComponentRegistry.WAYFINDER_DATA);
            tooltipComponents.accept(data.text());
        }
        if (stack.has(DataComponents.LODESTONE_TRACKER)) {
            LodestoneTracker lodestoneTracker = stack.get(DataComponents.LODESTONE_TRACKER);
            lodestoneTracker.target().ifPresent(global -> {
                Player player = ArsNouveau.proxy.getPlayer();
                if (player == null || player.level() == null) return;
                if (!global.dimension().equals(player.level().dimension())) return;
                int distance = global.pos().distManhattan(player.blockPosition());
                tooltipComponents.accept(Component.translatable("tooltip.ars_additions.wayfinder.distance", distance));
            });
        }
    }

    @Override
    public Component getName(ItemStack stack) {
        if (stack.has(AddonDataComponentRegistry.WAYFINDER_DATA)) {
            return Component.translatable(Util.makeDescriptionId("item", ArsAdditions.prefix("bound_wayfinder")));
        }
        return super.getName(stack);
    }
}
