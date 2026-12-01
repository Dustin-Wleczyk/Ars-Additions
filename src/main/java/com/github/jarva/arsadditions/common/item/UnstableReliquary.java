package com.github.jarva.arsadditions.common.item;

import com.github.jarva.arsadditions.common.item.data.mark.BrokenMarkData;
import com.github.jarva.arsadditions.setup.registry.AddonDataComponentRegistry;
import com.github.jarva.arsadditions.setup.registry.AddonItemRegistry;
import com.github.jarva.arsadditions.common.item.data.mark.MarkData;
import com.hollingsworth.arsnouveau.api.item.inv.InteractType;
import com.hollingsworth.arsnouveau.api.item.inv.InventoryManager;
import com.hollingsworth.arsnouveau.api.item.inv.SlotReference;
import com.hollingsworth.arsnouveau.api.spell.SpellContext;
import com.hollingsworth.arsnouveau.api.spell.wrapped_caster.TileCaster;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.component.TooltipDisplay;
import com.github.jarva.arsadditions.setup.registry.names.AddonItemNames;
import com.hollingsworth.arsnouveau.api.util.InvUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.function.Consumer;

public class UnstableReliquary extends Item {
    public UnstableReliquary() {
        super(AddonItemRegistry.defaultItemProperties(AddonItemNames.UNSTABLE_RELIQUARY).stacksTo(1).durability(1000));
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        if (!stack.has(AddonDataComponentRegistry.MARK_DATA))
            return;
        stack.get(AddonDataComponentRegistry.MARK_DATA).inventoryTick(stack, level, entity, slot);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> output, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, output, tooltipFlag);
        if (!stack.has(AddonDataComponentRegistry.MARK_DATA))
            return;
        var tooltipComponents = new ArrayList<Component>();
        stack.get(AddonDataComponentRegistry.MARK_DATA).appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        tooltipComponents.forEach(output);
    }

    public static void breakReliquary(ItemStack stack) {
        if (!stack.has(AddonDataComponentRegistry.MARK_DATA))
            return;
        stack.set(AddonDataComponentRegistry.MARK_DATA, BrokenMarkData.INSTANCE);
    }

    public static ItemStack getReliquaryFromCaster(SpellContext context, LivingEntity caster) {
        if (context.getCaster() instanceof TileCaster tileCaster) {
            InventoryManager manager = tileCaster.getInvManager();
            SlotReference reference = manager.findItem(i -> i.is(AddonItemRegistry.UNSTABLE_RELIQUARY.get()), InteractType.EXTRACT);
            if (reference.isEmpty()) return null;

            return InvUtil.stackAt(reference.getHandler(), reference.getSlot());
        }

        ItemStack main = caster.getMainHandItem();
        if (main.is(AddonItemRegistry.UNSTABLE_RELIQUARY.get())) return main;
        ItemStack offhand = caster.getOffhandItem();
        if (offhand.is(AddonItemRegistry.UNSTABLE_RELIQUARY.get())) return offhand;
        return null;
    }

    public static void damage(MarkData type, ItemStack stack, LivingEntity entity) {
        damage(type, stack, entity, null);
    }

    public static void damage(MarkData type, ItemStack stack, LivingEntity entity, @Nullable Entity target) {
        if (entity.level().isClientSide())
            return;
        stack.hurtAndBreak(type.damageAmount(stack, entity, target), (ServerLevel) entity.level(), entity, (e) -> {});
    }
}
