package com.github.jarva.arsadditions.common.item;

import com.github.jarva.arsadditions.setup.registry.names.AddonItemNames;
import com.github.jarva.arsadditions.setup.registry.AddonItemRegistry;
import com.github.jarva.arsadditions.ArsAdditions;
import com.github.jarva.arsadditions.common.advancement.Triggers;
import com.github.jarva.arsadditions.server.util.LocateUtil;
import com.github.jarva.arsadditions.server.util.TeleportUtil;
import com.hollingsworth.arsnouveau.common.advancement.ANCriteriaTriggers;
import com.hollingsworth.arsnouveau.common.items.data.WarpScrollData;
import com.hollingsworth.arsnouveau.common.util.PortUtil;
import com.hollingsworth.arsnouveau.setup.registry.BlockRegistry;
import com.hollingsworth.arsnouveau.setup.registry.DataComponentRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;


public class ExplorationWarpScroll extends Item {
    public ExplorationWarpScroll() {
        super(AddonItemRegistry.defaultItemProperties(AddonItemNames.EXPLORATION_WARP_SCROLL).stacksTo(1).rarity(Rarity.EPIC));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return super.useOn(context);
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        if (!(entity.level() instanceof ServerLevel serverLevel))
            return false;

        if (LocateUtil.isPending(stack)) {
            LocateUtil.resolveUUID(serverLevel, entity.position(), stack, null);
        }

        BlockPos pos = entity.blockPosition();
        boolean isRuinedPortal = serverLevel.structureManager().getStructureWithPieceAt(pos, TagKey.create(Registries.STRUCTURE, ArsAdditions.prefix("ruined_portals"))).isValid();
        if (isRuinedPortal) {
            WarpScrollData data = stack.getOrDefault(DataComponentRegistry.WARP_SCROLL, new WarpScrollData(null, null, null, true));
            if (!data.isValid()) return false;

            String displayName = "Explorer's Warp Portal";
            if (BlockRegistry.PORTAL_BLOCK.get().trySpawnPortal(serverLevel, pos, data, displayName)) {
                ANCriteriaTriggers.rewardNearbyPlayers(Triggers.FIND_RUINED_PORTAL.get(), serverLevel, pos, 10);
                ANCriteriaTriggers.rewardNearbyPlayers(Triggers.CREATE_RUINED_PORTAL.get(), serverLevel, pos, 10);
                TeleportUtil.createTeleportDecoration(serverLevel, pos, stack);
                return true;
            }
        }

        return false;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel serverLevel, Entity entity, @Nullable EquipmentSlot slot) {
        if (LocateUtil.isPending(stack)) {
            LocateUtil.resolveUUID(serverLevel, entity.position(), stack, entity);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.translatable("tooltip.ars_additions.exploration_warp_scroll.desc"));

        if (LocateUtil.isPending(stack)) {
            tooltipComponents.accept(Component.translatable("tooltip.ars_additions.exploration_warp_scroll.locating"));
        }

        if (tooltipFlag.hasShiftDown()) {
            tooltipComponents.accept(Component.translatable("tooltip.ars_additions.exploration_warp_scroll.use", Minecraft.getInstance().options.keyUse.getKey().getDisplayName()));
        } else {
            tooltipComponents.accept(Component.translatable("tooltip.ars_nouveau.hold_shift", Minecraft.getInstance().options.keyShift.getKey().getDisplayName()));
        }
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);

        if (usedHand == InteractionHand.OFF_HAND) return InteractionResult.SUCCESS;
        if (!(level instanceof ServerLevel serverLevel)) return InteractionResult.SUCCESS;

        WarpScrollData data = stack.getOrDefault(DataComponentRegistry.WARP_SCROLL, new WarpScrollData(null, null, null, true));

        if (LocateUtil.isPending(stack)) {
            PortUtil.sendMessageNoSpam(player, Component.translatable("tooltip.ars_additions.exploration_warp_scroll.locating"));
            return InteractionResult.SUCCESS;
        }

        if (!data.isValid()) {
            PortUtil.sendMessageNoSpam(player, Component.translatable("tooltip.ars_additions.exploration_warp_scroll.locating"));
            LocateUtil.locateFromStack(serverLevel, player.position(), stack);
            return InteractionResult.SUCCESS;
        } else {
            TeleportUtil.teleport(serverLevel, data, player, stack);
            return InteractionResult.SUCCESS;
        }
    }
}
