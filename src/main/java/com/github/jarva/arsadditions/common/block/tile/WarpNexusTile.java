package com.github.jarva.arsadditions.common.block.tile;

import com.github.jarva.arsadditions.common.block.WarpNexus;
import com.github.jarva.arsadditions.setup.registry.AddonBlockRegistry;
import com.hollingsworth.arsnouveau.api.registry.ParticleColorRegistry;
import com.hollingsworth.arsnouveau.api.util.IWololoable;
import com.hollingsworth.arsnouveau.client.particle.ParticleColor;
import com.hollingsworth.arsnouveau.common.block.ITickable;
import com.hollingsworth.arsnouveau.common.block.tile.SingleItemTile;
import com.hollingsworth.arsnouveau.common.items.data.WarpScrollData;
import com.hollingsworth.arsnouveau.setup.registry.DataComponentRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.geckolib.animatable.GeoBlockEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.LoopType;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.util.GeckoLibUtil;

import java.util.Optional;

public class WarpNexusTile extends SingleItemTile implements GeoBlockEntity, ITickable, IWololoable {
    private static final RawAnimation CLOSE = RawAnimation.begin().then("spin", LoopType.PLAY_ONCE).thenPlayAndHold("close");
    private static final RawAnimation OPEN = RawAnimation.begin().thenPlay("open").thenLoop("spin");
    private static final RawAnimation CLOSED = RawAnimation.begin().thenPlayAndHold("closed");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private boolean hasNearbyPlayer = false;
    private boolean hasOpened = false;
    public AnimationController<WarpNexusTile> controller;
    private ParticleColor color = ParticleColor.defaultParticleColor();

    public WarpNexusTile(BlockPos pos, BlockState blockState) {
        super(AddonBlockRegistry.WARP_NEXUS_TILE.get(), pos, blockState);
    }

    @Override
    public ItemStack removeItemNoUpdate(int pSlot) {
        ItemStack scroll = super.removeItemNoUpdate(pSlot);
        scroll.update(DataComponentRegistry.WARP_SCROLL, new WarpScrollData(null, null, null, true), (data) ->
            new WarpScrollData(Optional.of(this.getBlockPos().north(2)), this.getLevel().dimension().identifier().toString(), Vec2.ZERO, true)
        );
        return scroll;
    }

    @Override
    public void tick(Level level, BlockState state, BlockPos pos) {
        if (getBlockState().getValue(WarpNexus.HALF) != DoubleBlockHalf.LOWER) return;
        if (level.getGameTime() % 10 == 0) {
            Player player = level.getNearestPlayer(pos.getX(), pos.getY(), pos.getZ(), 5, false);
            hasNearbyPlayer = player != null;
        }
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.color = ParticleColorRegistry.from(input.read("color", CompoundTag.CODEC).orElse(null));
    }

    @Override
    public void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("color", CompoundTag.CODEC, this.color.serialize());
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider pRegistries) {
        return saveWithoutMetadata(pRegistries);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controller = new AnimationController<>("controller", this::predicate);
        controllerRegistrar.add(controller);
    }

    private PlayState predicate(AnimationTest<WarpNexusTile> event) {
        if (event.controller().getCurrentRawAnimation() == null || (!hasNearbyPlayer && !hasOpened)) {
            return event.setAndContinue(CLOSED);
        }
        if (hasNearbyPlayer) {
            this.hasOpened = true;
            return event.setAndContinue(OPEN);
        }
        return event.setAndContinue(CLOSE);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public void setColor(ParticleColor color) {
        this.color = color;
        this.setChanged();
    }

    @Override
    public ParticleColor getColor() {
        return this.color;
    }

    public static Optional<WarpNexusTile> getWarpNexus(Level level, BlockPos pos) {
        Optional<WarpNexusTile> be = level.getBlockEntity(pos, AddonBlockRegistry.WARP_NEXUS_TILE.get());
        return be.flatMap(tile -> tile.getBlockState().getValue(WarpNexus.HALF) == DoubleBlockHalf.UPPER
                ? level.getBlockEntity(pos.below(), AddonBlockRegistry.WARP_NEXUS_TILE.get())
                : Optional.of(tile));
    }
}
