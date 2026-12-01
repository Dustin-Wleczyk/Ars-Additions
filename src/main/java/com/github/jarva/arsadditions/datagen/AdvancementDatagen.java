package com.github.jarva.arsadditions.datagen;

import com.github.jarva.arsadditions.ArsAdditions;
import com.github.jarva.arsadditions.common.advancement.Triggers;
import com.github.jarva.arsadditions.setup.registry.AddonItemRegistry;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.datagen.advancement.ANAdvancementBuilder;
import com.hollingsworth.arsnouveau.common.lib.LibBlockNames;
import com.hollingsworth.arsnouveau.setup.registry.BlockRegistry;
import net.minecraft.advancements.*;
import net.minecraft.advancements.triggers.PlayerTrigger;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.data.JsonCodecProvider;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class AdvancementDatagen extends JsonCodecProvider<Advancement> {
    public AdvancementDatagen(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, PackOutput.Target.DATA_PACK, "advancement", Advancement.CODEC, registries, ArsAdditions.MODID);
    }

    @Override
    protected void gather() {
        new Advancements().generate(holder -> unconditional(holder.id(), holder.value()));
    }

    public static class Advancements {
        static AdvancementHolder dummy(String name) {
            return new AdvancementHolder(ArsNouveau.prefix(name), null);
        }

        private static DisplayInfo display(String name, ItemLike icon, AdvancementType frame, boolean hidden) {
            return new DisplayInfo(new ItemStackTemplate(icon.asItem()),
                    Component.translatable(ArsAdditions.MODID + ".adv.title." + name),
                    Component.translatable(ArsAdditions.MODID + ".adv.desc." + name),
                    Optional.empty(), frame, true, true, hidden);
        }

        public void generate(Consumer<AdvancementHolder> consumer) {
            AdvancementHolder findRuinedPortal = ANAdvancementBuilder.builder(ArsAdditions.MODID, "find_ruined_portal")
                    .display(display("find_ruined_portal", BlockRegistry.getBlock(LibBlockNames.GILDED_SOURCESTONE_LARGE_BRICKS), AdvancementType.TASK, false))
                    .addCriterion(new Criterion<>(Triggers.FIND_RUINED_PORTAL.get(), new PlayerTrigger.TriggerInstance(Optional.empty())))
                    .parent(dummy("root"))
                    .save(consumer, ArsAdditions.prefix("find_ruined_portal"));

            ANAdvancementBuilder.builder(ArsAdditions.MODID, "create_ruined_portal")
                    .display(display("create_ruined_portal", AddonItemRegistry.EXPLORATION_WARP_SCROLL.get(), AdvancementType.CHALLENGE, true))
                    .addCriterion(new Criterion<>(Triggers.CREATE_RUINED_PORTAL.get(), new PlayerTrigger.TriggerInstance(Optional.empty())))
                    .parent(findRuinedPortal)
                    .save(consumer, ArsAdditions.prefix("create_ruined_portal"));
        }
    }
}
