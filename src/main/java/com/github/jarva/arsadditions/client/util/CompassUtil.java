package com.github.jarva.arsadditions.client.util;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.client.renderer.item.properties.numeric.CompassAngle;
import net.minecraft.client.renderer.item.properties.numeric.CompassAngleState;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class CompassUtil implements RangeSelectItemModelProperty {
    public static final MapCodec<CompassUtil> CODEC = MapCodec.unit(CompassUtil::new);
    private final CompassAngle angle = new CompassAngle(true, CompassAngleState.CompassTarget.LODESTONE);

    @Override
    public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        return angle.get(stack, level, owner, seed);
    }

    @Override
    public MapCodec<CompassUtil> type() {
        return CODEC;
    }
}
