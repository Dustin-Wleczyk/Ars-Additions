package com.github.jarva.arsadditions.client.renderers.tile;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.RenderPassInfo;
import com.github.jarva.arsadditions.common.block.WarpNexus;
import com.github.jarva.arsadditions.common.block.tile.WarpNexusTile;
import com.github.jarva.arsadditions.setup.registry.AddonBlockRegistry;
import com.hollingsworth.arsnouveau.client.particle.GlowParticleData;
import com.hollingsworth.arsnouveau.client.particle.ParticleUtil;
import com.hollingsworth.arsnouveau.client.renderer.item.GenericItemBlockRenderer;
import com.hollingsworth.arsnouveau.client.renderer.tile.ArsGeoBlockRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;

public class WarpNexusRenderer extends ArsGeoBlockRenderer<WarpNexusTile> {
    public static final GeoModel<WarpNexusTile> model = new GenericModel<>("warp_nexus");
    private static final DataTicket<Boolean> LOWER_HALF = DataTicket.create("ars_additions:warp_nexus_lower_half", Boolean.class);
    private static final DataTicket<ItemStackRenderState> HELD_SCROLL = DataTicket.create("ars_additions:warp_nexus_scroll", ItemStackRenderState.class);
    private final ItemModelResolver items;

    public WarpNexusRenderer(BlockEntityRendererProvider.Context rendererProvider) {
        super(rendererProvider, model);
        items = rendererProvider.itemModelResolver();
    }

    @Override
    public void extractRenderState(WarpNexusTile tile, BlockEntityRenderState state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.CrumblingOverlay overlay) {
        super.extractRenderState(tile, state, partialTick, camera, overlay);
        var block = tile.getBlockState();
        boolean lower = block.is(AddonBlockRegistry.WARP_NEXUS.get()) && block.getValue(WarpNexus.HALF) == DoubleBlockHalf.LOWER;
        state.addGeckolibData(LOWER_HALF, lower);
        if (!lower) return;

        var level = tile.getLevel();
        var pos = tile.getBlockPos();
        var stack = tile.getStack();
        if (!stack.isEmpty()) {
            var held = new ItemStackRenderState();
            items.updateForTopItem(held, stack, ItemDisplayContext.FIXED, level, null, (int) pos.asLong());
            state.addGeckolibData(HELD_SCROLL, held);
        } else if (level != null && tile.controller != null) {
            var active = tile.controller.getCurrentAnimationPoint();
            if (active != null && active.animation().name().equals("spin")) {
                var color = tile.getColor().transition((int) (level.getGameTime() * 10));
                level.addParticle(GlowParticleData.createData(color), pos.getX() + 0.5, pos.getY() + 1,
                        pos.getZ() + 0.5, 0, ParticleUtil.inRange(0.0, 0.01f), 0);
            }
        }
    }

    @Override
    public void submit(BlockEntityRenderState state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        if (Boolean.TRUE.equals(state.getGeckolibData(LOWER_HALF))) {
            super.submit(state, poses, collector, camera);
        }
    }

    @Override
    public void preRenderPass(RenderPassInfo<BlockEntityRenderState> pass, SubmitNodeCollector collector) {
        super.preRenderPass(pass, collector);
        if (!pass.renderState().hasGeckolibData(HELD_SCROLL)) return;
        var held = pass.getGeckolibData(HELD_SCROLL);
        var rootPose = pass.poseStack().last().copy();
        pass.model().getBone("magic_cube").ifPresent(bone -> pass.addPerBoneRender(bone, (render, animated, nodes) -> {
            PoseStack poses = new PoseStack();
            poses.last().set(rootPose);
            poses.translate(0.5, 1.0, 0.5);
            poses.scale(0.5F, 0.5F, 0.5F);
            if (animated.frameSnapshot != null) {
                poses.rotate(Axis.YP, animated.frameSnapshot.getRotY());
            }
            held.submit(poses, nodes, render.packedLight(), render.packedOverlay(), 0);
        }));
    }

    public static GenericItemBlockRenderer getISTER() {
        return new GenericItemBlockRenderer(model);
    }
}
