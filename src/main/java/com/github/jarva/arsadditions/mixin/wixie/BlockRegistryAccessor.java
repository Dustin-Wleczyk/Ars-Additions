package com.github.jarva.arsadditions.mixin.wixie;

import com.hollingsworth.arsnouveau.setup.registry.BlockRegistry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = BlockRegistry.class, remap = false)
public interface BlockRegistryAccessor {
    @Accessor("REGISTERING_BLOCK")
    static ThreadLocal<ResourceKey<Block>> ars_additions$registrationId() {
        throw new AssertionError();
    }
}
