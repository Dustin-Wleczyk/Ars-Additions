package com.github.jarva.arsadditions.client.renderers;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.RenderPassInfo;
import com.github.jarva.arsadditions.common.block.tile.EnchantingWixieCauldronTile;
import com.github.jarva.arsadditions.mixin.wixie.WixieCauldronAccessor;
import com.hollingsworth.arsnouveau.client.renderer.tile.ArsGeoBlockRenderer;
import com.hollingsworth.arsnouveau.client.renderer.tile.GenericModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

public class EnchantingWixieCauldronRenderer extends ArsGeoBlockRenderer<EnchantingWixieCauldronTile> {
    public static final GeoModel<EnchantingWixieCauldronTile> model = new GenericModel<>("enchanting_apparatus");
    private static final DataTicket<ItemStackRenderState> CRAFTING_ITEM =
            DataTicket.create("ars_additions:enchanting_wixie_item", ItemStackRenderState.class);
    private final ItemModelResolver items;

    public EnchantingWixieCauldronRenderer(BlockEntityRendererProvider.Context rendererProvider) {
        super(rendererProvider, model);
        items = rendererProvider.itemModelResolver();
    }

    @Override
    public void extractRenderState(EnchantingWixieCauldronTile tile, BlockEntityRenderState state, float partialTick,
                                   Vec3 camera, ModelFeatureRenderer.CrumblingOverlay overlay) {
        super.extractRenderState(tile, state, partialTick, camera, overlay);
        var stack = ((WixieCauldronAccessor) tile).getStackBeingCrafted();
        if (stack == null || stack.isEmpty()) return;

        var item = new ItemStackRenderState();
        items.updateForTopItem(item, stack, ItemDisplayContext.GROUND, tile.getLevel(), null, (int) tile.getBlockPos().asLong());
        state.addGeckolibData(CRAFTING_ITEM, item);
    }

    @Override
    public void preRenderPass(RenderPassInfo<BlockEntityRenderState> pass, SubmitNodeCollector collector) {
        super.preRenderPass(pass, collector);
        if (!pass.renderState().hasGeckolibData(CRAFTING_ITEM)) return;
        var item = pass.getGeckolibData(CRAFTING_ITEM);
        pass.model().getBone("frame_all").ifPresent(bone -> pass.addPerBoneRender(bone, (render, ignored, nodes) -> {
            var poses = render.poseStack();
            poses.translate(0.5, 0.5, 0.5);
            poses.scale(0.75F, 0.75F, 0.75F);
            item.submit(poses, nodes, render.packedLight(), OverlayTexture.NO_OVERLAY, 0);
        }));
    }
}
