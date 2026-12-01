package com.github.jarva.arsadditions.common.item.curios;

import com.github.jarva.arsadditions.ArsAdditions;
import com.github.jarva.arsadditions.common.item.data.WarpBindData;
import com.github.jarva.arsadditions.setup.registry.names.AddonItemNames;
import com.github.jarva.arsadditions.common.util.LangUtil;
import com.github.jarva.arsadditions.setup.registry.AddonDataComponentRegistry;
import com.hollingsworth.arsnouveau.setup.registry.BlockRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;
import java.util.Optional;

public class WarpIndex extends Item {
    public WarpIndex() {
        this(AddonItemNames.WARP_INDEX);
    }

    protected WarpIndex(String name) {
        super(new Properties().setId(ResourceKey.create(Registries.ITEM, ArsAdditions.prefix(name))).stacksTo(1));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(
            WarpBindData.fromItemStack(stack)
                .map(data -> Component.translatable("tooltip.ars_additions.warp_index.bound", data.x(), data.y(), data.z(), data.getDimensionString()))
                .orElse(Component.translatable("chat.ars_additions.warp_index.unbound", Component.keybind("key.sneak"), Component.keybind("key.use"), LangUtil.storageLectern()))
        );
        tooltip.accept(Component.translatable("tooltip.ars_additions.warp_index.keybind", Component.translatable("tooltip.ars_additions.warp_index.keybind.outline", Component.keybind("key.ars_additions.open_lectern")).withStyle(ChatFormatting.GREEN)));
    }

    @Override
    public InteractionResult use(Level worldIn, Player playerIn, InteractionHand handIn) {
        return activateTerminal(worldIn, playerIn.getItemInHand(handIn), playerIn, handIn);
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext c) {
        if (!c.isSecondaryUseActive()) return InteractionResult.PASS;
        if (c.getLevel().isClientSide()) return InteractionResult.CONSUME;

        BlockPos pos = c.getClickedPos();
        BlockState state = c.getLevel().getBlockState(pos);
        if(state.is(BlockRegistry.CRAFTING_LECTERN.get())) {
            ItemStack stack = c.getItemInHand();
            new WarpBindData(c.getLevel(), pos).write(stack);
            if (c.getPlayer() instanceof ServerPlayer player)
                player.sendOverlayMessage(Component.translatable("chat.ars_additions.warp_index.bound", LangUtil.storageLectern()));
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    public InteractionResult activateTerminal(Level worldIn, ItemStack stack, Player playerIn, InteractionHand handIn) {
        Optional<WarpBindData> dataOptional = WarpBindData.fromItemStack(stack);
        if (dataOptional.isEmpty()) {
            showMessage(playerIn, Component.translatable("chat.ars_additions.warp_index.unbound", Component.keybind("key.sneak"), Component.keybind("key.use"), LangUtil.storageLectern()));
            return InteractionResult.PASS;
        }
        if (!canActivate(worldIn, stack, playerIn, handIn)) {
            showMessage(playerIn, Component.translatable("chat.ars_additions.warp_index.no_activate", LangUtil.storageLectern()));
            return InteractionResult.PASS;
        }
        if (!(worldIn instanceof ServerLevel sourceLevel)) {
            return InteractionResult.CONSUME;
        }

        WarpBindData data = dataOptional.get();
        ResourceKey<Level> dim = data.dimension();
        BlockPos boundPos = data.blockPos();
        ServerLevel lecternWorld = sourceLevel.getServer().getLevel(dim);
        // TODO: handle when stored level is missing from server with custom error
        if (lecternWorld == null || !lecternWorld.isLoaded(boundPos)) {
            showMessage(playerIn, Component.translatable("chat.ars_additions.warp_index.out_of_range", LangUtil.storageLectern()));
            return InteractionResult.FAIL;
        }

        BlockState state = lecternWorld.getBlockState(boundPos);
        if(!state.is(BlockRegistry.CRAFTING_LECTERN.get())) {
            showMessage(playerIn, Component.translatable("chat.ars_additions.warp_index.invalid_block", LangUtil.storageLectern()));
            return InteractionResult.FAIL;
        }

        BlockHitResult lookingAt = new BlockHitResult(Vec3.atLowerCornerOf(boundPos), Direction.UP, boundPos, true);
        return state.useItemOn(stack, lecternWorld, playerIn, handIn, lookingAt);

    }

    private static void showMessage(Player player, Component message) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendOverlayMessage(message);
        }
    }

    public boolean canActivate(Level worldIn, ItemStack stack, Player playerIn, InteractionHand handIn) {
        return WarpBindData.fromItemStack(stack)
                .map(data->data.isIn(worldIn.dimension()))
                .orElse(false);
    }

    public void open(Player sender, ItemStack t) {
        activateTerminal(sender.level(), t, sender, InteractionHand.MAIN_HAND);
    }
}
