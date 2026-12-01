package com.github.jarva.arsadditions.setup.registry;

import com.github.jarva.arsadditions.common.loot.functions.ExplorationScrollFunction;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

import static com.github.jarva.arsadditions.ArsAdditions.MODID;

public class AddonLootItemFunctionsRegistry {
    public static final DeferredRegister<MapCodec<? extends LootItemFunction>> FUNCTION_TYPES = DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, MODID);

    public static final DeferredHolder<MapCodec<? extends LootItemFunction>, MapCodec<ExplorationScrollFunction>> EXPLORATION_SCROLL_TYPE;

    static {
        EXPLORATION_SCROLL_TYPE = register("exploration_scroll", () -> ExplorationScrollFunction.CODEC);
    }

    private static <T extends LootItemFunction> DeferredHolder<MapCodec<? extends LootItemFunction>, MapCodec<T>> register(String id, Supplier<MapCodec<T>> supplier) {
        return FUNCTION_TYPES.register(id, supplier);
    }
}
