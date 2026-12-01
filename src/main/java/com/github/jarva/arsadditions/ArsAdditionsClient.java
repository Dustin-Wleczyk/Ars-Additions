package com.github.jarva.arsadditions;

import com.github.jarva.arsadditions.client.renderers.EnchantingWixieCauldronRenderer;
import com.github.jarva.arsadditions.client.renderers.tile.WarpNexusRenderer;
import com.github.jarva.arsadditions.client.util.CompassUtil;
import com.github.jarva.arsadditions.common.item.data.HaversackData;
import com.github.jarva.arsadditions.common.item.AdvancedDominionWand;
import com.github.jarva.arsadditions.common.item.MemoryCrystal;
import com.github.jarva.arsadditions.common.util.FillUtil;
import com.github.jarva.arsadditions.setup.networking.OpenTerminalPacket;
import com.github.jarva.arsadditions.setup.registry.AddonBlockRegistry;
import com.github.jarva.arsadditions.setup.registry.AddonDataComponentRegistry;
import com.hollingsworth.arsnouveau.common.items.data.BlockFillContents;
import com.hollingsworth.arsnouveau.client.registry.ModKeyBindings;
import com.hollingsworth.arsnouveau.setup.registry.DataComponentRegistry;
import com.mojang.serialization.MapCodec;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent;
import org.jetbrains.annotations.Nullable;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
public class ArsAdditionsClient {
    public static KeyMapping openTerm;

    @EventBusSubscriber(modid = ArsAdditions.MODID, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void initKeybinds(RegisterKeyMappingsEvent evt) {
            openTerm = new KeyMapping("key.ars_additions.open_lectern", KeyConflictContext.IN_GAME, InputConstants.UNKNOWN, ModKeyBindings.CATEGORY);
            evt.register(openTerm);
        }

        @SubscribeEvent
        public static void registerItemProperties(RegisterRangeSelectItemModelPropertyEvent event) {
            event.register(ArsAdditions.prefix("source"), SourceFill.CODEC);
            event.register(ArsAdditions.prefix("loaded"), HaversackLoaded.CODEC);
            event.register(ArsAdditions.prefix("angle"), CompassUtil.CODEC);
        }

        @SubscribeEvent
        public static void registerRenderers(final EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(AddonBlockRegistry.WARP_NEXUS_TILE.get(), WarpNexusRenderer::new);
            event.registerBlockEntityRenderer(AddonBlockRegistry.WIXIE_ENCHANTING_TILE.get(), EnchantingWixieCauldronRenderer::new);
        }
    }

    @EventBusSubscriber(modid = ArsAdditions.MODID, value = Dist.CLIENT)
    public static class ClientForgeEvents {

        @SubscribeEvent
        public static void clientTick(ClientTickEvent.Post evt) {
            var player = Minecraft.getInstance().player;
            if (player == null) return;

            ItemStack selected = player.getMainHandItem();
            if (selected.getItem() instanceof MemoryCrystal crystal) {
                crystal.showActionBarStatus(selected);
            } else if (selected.getItem() instanceof AdvancedDominionWand wand) {
                wand.previewSelectedLinks(selected, player);
            }

            if (openTerm.consumeClick()) {
                OpenTerminalPacket.openTerminal();
            }
        }

    }

    private record SourceFill() implements RangeSelectItemModelProperty {
        static final MapCodec<SourceFill> CODEC = MapCodec.unit(new SourceFill());

        @Override
        public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
            return stack.has(DataComponentRegistry.BLOCK_FILL_CONTENTS) ? FillUtil.getFillLevel(BlockFillContents.get(stack)) : 0.0F;
        }

        @Override
        public MapCodec<SourceFill> type() {
            return CODEC;
        }
    }

    private record HaversackLoaded() implements RangeSelectItemModelProperty {
        static final MapCodec<HaversackLoaded> CODEC = MapCodec.unit(new HaversackLoaded());

        @Override
        public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
            HaversackData data = stack.get(AddonDataComponentRegistry.HAVERSACK_DATA);
            return data != null && data.loaded() ? 0.0F : 1.0F;
        }

        @Override
        public MapCodec<HaversackLoaded> type() {
            return CODEC;
        }
    }

}
