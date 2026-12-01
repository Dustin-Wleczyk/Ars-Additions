package com.github.jarva.arsadditions.mixin;

import com.hollingsworth.arsnouveau.setup.registry.ItemsRegistry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = ItemsRegistry.class, remap = false)
public interface ItemsRegistryAccessor {
    @Accessor("REGISTERING_ITEM")
    static ThreadLocal<ResourceKey<Item>> ars_additions$registrationId() {
        throw new AssertionError();
    }
}
