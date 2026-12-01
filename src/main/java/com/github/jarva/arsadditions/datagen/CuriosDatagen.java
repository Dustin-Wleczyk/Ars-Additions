package com.github.jarva.arsadditions.datagen;

import com.github.jarva.arsadditions.ArsAdditions;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import top.theillusivec4.curios.api.CuriosDataProvider;

import java.util.concurrent.CompletableFuture;

public class CuriosDatagen extends CuriosDataProvider {
    public CuriosDatagen(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(ArsAdditions.MODID, output, registries);
    }

    @Override
    public void generate(HolderLookup.Provider registries) {
        this.createSlot("charm").size(3);

        this.createEntities("ars_additions").addPlayer().addSlots("belt", "charm");
    }
}
