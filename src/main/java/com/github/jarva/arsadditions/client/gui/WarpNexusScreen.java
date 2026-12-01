package com.github.jarva.arsadditions.client.gui;

import com.github.jarva.arsadditions.ArsAdditions;
import com.github.jarva.arsadditions.setup.networking.TeleportNexusPacket;
import com.github.jarva.arsadditions.setup.registry.AddonBlockRegistry;
import com.hollingsworth.arsnouveau.client.gui.Color;
import com.hollingsworth.arsnouveau.common.items.data.WarpScrollData;
import com.hollingsworth.arsnouveau.common.util.PortUtil;
import com.hollingsworth.arsnouveau.setup.registry.DataComponentRegistry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import com.github.jarva.arsadditions.common.menu.WarpNexusInventory;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class WarpNexusScreen extends Screen {

    private final ContainerLevelAccess access;
    private final WarpNexusInventory handler;
    public int leftStart;
    public int topStart = 0;

    public WarpNexusScreen(ContainerLevelAccess access, WarpNexusInventory itemStackHandler) {
        super(Component.literal("Warp Nexus"));
        this.access = access;
        this.handler = itemStackHandler;
    }

    @Override
    protected void init() {
        super.init();

        if (this.minecraft == null) return;

        ClientLevel level = this.minecraft.level;
        if (level == null) return;

        leftStart = (width / 2) - 150;

        int slots = handler.getContainerSize();

        HashMap<Integer, ItemStack> filled = new HashMap<>();
        for (int i = 0; i < slots; i++) {
            ItemStack scroll = handler.getItem(i);
            if (scroll.is(Items.AIR)) continue;
            filled.put(i, scroll);
        }

        if (filled.isEmpty()) {
            this.minecraft.gui.setScreen(null);
            PortUtil.sendMessage(this.minecraft.player, Component.translatable("chat.ars_additions.warp_nexus.no_scrolls"));
            PortUtil.sendMessage(this.minecraft.player, Component.translatable("chat.ars_additions.warp_nexus.no_scrolls.instruction", this.minecraft.options.keyShift.getTranslatedKeyMessage(), this.minecraft.options.keyUse.getTranslatedKeyMessage()));
            return;
        }

        topStart = (height / 2) - ((8 * 2) + font.lineHeight + (filled.size() * 25) + 20) / 2;
        int index = 0;
        for (Map.Entry<Integer, ItemStack> entry : filled.entrySet()) {
            int i = entry.getKey();
            ItemStack scroll = entry.getValue();
            addRenderableWidget(
                    new Button(leftStart + 50, topStart + (8 * 2) + font.lineHeight + (index * 25), 200, 20, getDisplayName(scroll), (button) -> {
                        access.execute((_level, pos) -> {
                            TeleportNexusPacket.teleport(i, pos);
                        });
                        this.minecraft.gui.setScreen(null);
                    }, Supplier::get) {
                        public static final WidgetSprites SPRITES = new WidgetSprites(ArsAdditions.prefix("widget/button"), Identifier.withDefaultNamespace("widget/button_disabled"), ArsAdditions.prefix("widget/button_highlighted"));
                        @Override
                        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
                            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SPRITES.get(this.active, this.isHoveredOrFocused()),
                                    this.getX(), this.getY(), this.getWidth(), this.getHeight(), this.alpha);
                            extractDefaultLabel(graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
                        }
                    }
            );

            index++;
        }
    }

    private Component getDisplayName(ItemStack stack) {
        if (stack.has(DataComponents.CUSTOM_NAME)) return stack.getHoverName();
        WarpScrollData data = stack.getOrDefault(DataComponentRegistry.WARP_SCROLL, new WarpScrollData(null, null, null, true));
        if (!data.isValid()) return stack.getDisplayName();
        BlockPos pos = data.pos().get();
        return Component.translatable("tooltip.ars_additions.reliquary.marked.location", pos.getX(), pos.getY(), pos.getZ());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (access.evaluate((level, pos) -> !level.getBlockState(pos).is(AddonBlockRegistry.WARP_NEXUS.get())
                || this.minecraft.player.blockPosition().distToCenterSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5)
                > Math.pow(this.minecraft.player.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE), 2), true)) {
            this.minecraft.gui.setScreen(null);
            return;
        }
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        renderAfterScale(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        renderAfterScale(graphics, mouseX, mouseY, partialTick);
    }

    public void renderAfterScale(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (topStart >= 0) {
            graphics.centeredText(this.font, Component.literal("Warp Nexus"), width / 2, topStart + 8, new Color(255, 255, 255).getRGB());
        }
    }
}
