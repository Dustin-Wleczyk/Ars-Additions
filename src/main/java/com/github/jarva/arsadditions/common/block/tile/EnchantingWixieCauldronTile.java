package com.github.jarva.arsadditions.common.block.tile;

import com.github.jarva.arsadditions.common.recipe.wixie.EnchantingApparatusRecipeWrapper;
import com.github.jarva.arsadditions.setup.registry.AddonBlockRegistry;
import com.hollingsworth.arsnouveau.api.recipe.MultiRecipeWrapper;
import com.hollingsworth.arsnouveau.common.block.tile.WixieCauldronTile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import com.geckolib.animatable.GeoBlockEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.util.GeckoLibUtil;

public class EnchantingWixieCauldronTile extends WixieCauldronTile implements GeoBlockEntity {
    private static final RawAnimation FLOAT = RawAnimation.begin().thenLoop("floating");
    private static final RawAnimation CRAFT = RawAnimation.begin().thenPlay("enchanting");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    public AnimationController<EnchantingWixieCauldronTile> controller;

    public EnchantingWixieCauldronTile(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public BlockEntityType<?> getType() {
        return AddonBlockRegistry.WIXIE_ENCHANTING_TILE.get();
    }

    @Override
    public MultiRecipeWrapper getRecipesForStack(ItemStack stack) {
        return EnchantingApparatusRecipeWrapper.fromStack(stack, level);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controller = new AnimationController<>("controller", this::predicate);
        controllerRegistrar.add(controller);
    }

    private PlayState predicate(AnimationTest<EnchantingWixieCauldronTile> event) {
        if (isCraftingDone()) {
            return event.setAndContinue(CRAFT);
        }
        return event.setAndContinue(FLOAT);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
