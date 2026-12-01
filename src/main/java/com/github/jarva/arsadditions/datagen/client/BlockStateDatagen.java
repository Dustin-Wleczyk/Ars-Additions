package com.github.jarva.arsadditions.datagen.client;

import com.geckolib.renderer.internal.GeckolibItemSpecialRenderer;
import com.github.jarva.arsadditions.ArsAdditions;
import com.github.jarva.arsadditions.setup.registry.AddonBlockRegistry;
import com.github.jarva.arsadditions.setup.registry.AddonItemRegistry;
import com.github.jarva.arsadditions.setup.registry.names.AddonBlockNames;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.registry.GlyphRegistry;
import com.hollingsworth.arsnouveau.api.registry.PerkRegistry;
import com.hollingsworth.arsnouveau.api.registry.RitualRegistry;
import com.hollingsworth.arsnouveau.common.items.Glyph;
import com.hollingsworth.arsnouveau.common.items.PerkItem;
import com.hollingsworth.arsnouveau.common.items.RitualTablet;
import com.hollingsworth.arsnouveau.common.lib.LibBlockNames;
import com.hollingsworth.arsnouveau.setup.registry.BlockRegistry;
import com.hollingsworth.arsnouveau.setup.registry.ItemRegistryWrapper;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.function.Supplier;
import java.util.stream.Stream;

import static net.minecraft.client.data.models.BlockModelGenerators.plainVariant;

public class BlockStateDatagen extends ModelProvider {
    public BlockStateDatagen(PackOutput output) {
        super(output, ArsAdditions.MODID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blocks, ItemModelGenerators items) {
        for (Supplier<Glyph> glyph : GlyphRegistry.getGlyphItemMap().values()) {
            if (glyph.get().spellPart.getRegistryName().getNamespace().equals(ArsAdditions.MODID)) {
                items.generateFlatItem(glyph.get(), ModelTemplates.FLAT_ITEM);
            }
        }
        for (RitualTablet tablet : RitualRegistry.getRitualItemMap().values()) {
            if (tablet.ritual.getRegistryName().getNamespace().equals(ArsAdditions.MODID)) {
                items.generateFlatItem(tablet, ModelTemplates.FLAT_ITEM);
            }
        }
        for (PerkItem item : PerkRegistry.getPerkItemMap().values()) {
            if (item.perk.getRegistryName().getNamespace().equals(ArsAdditions.MODID)) {
                items.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
            }
        }
        for (ItemRegistryWrapper<Item> item : AddonItemRegistry.DATAGEN_ITEMS) {
            items.generateFlatItem(item.get(), ModelTemplates.FLAT_ITEM);
        }

        for (Block block : AddonBlockRegistry.getBlocks(AddonBlockNames.DECORATIVE_SOURCESTONES)) {
            blocks.createTrivialCube(block);
            items.itemModelOutput.accept(block.asItem(), ItemModelUtils.plainModel(getTextureLoc(block)));
        }
        Block spawner = AddonBlockRegistry.SOURCE_SPAWNER.get();
        blocks.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(spawner, plainVariant(getTextureLoc(spawner))));
        items.itemModelOutput.accept(spawner.asItem(), ItemModelUtils.plainModel(getTextureLoc(spawner)));

        Block nexus = AddonBlockRegistry.WARP_NEXUS.get();
        blocks.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(nexus, plainVariant(getTextureLoc(nexus))));

        wallBlockAndItem(blocks, items, AddonBlockNames.SOURCESTONE_WALL, ArsNouveau.prefix(LibBlockNames.SOURCESTONE_LARGE_BRICKS));
        wallBlockAndItem(blocks, items, AddonBlockNames.POLISHED_SOURCESTONE_WALL, ArsNouveau.prefix(LibBlockNames.SMOOTH_SOURCESTONE_LARGE_BRICKS));
        wallBlockAndItem(blocks, items, AddonBlockNames.CRACKED_SOURCESTONE_WALL, ArsAdditions.prefix(AddonBlockNames.CRACKED_SOURCESTONE));
        wallBlockAndItem(blocks, items, AddonBlockNames.CRACKED_POLISHED_SOURCESTONE_WALL, ArsAdditions.prefix(AddonBlockNames.CRACKED_POLISHED_SOURCESTONE));

        buttonBlockAndItem(blocks, items, AddonBlockNames.SOURCESTONE_BUTTON, ArsNouveau.prefix(LibBlockNames.SOURCESTONE));
        buttonBlockAndItem(blocks, items, AddonBlockNames.POLISHED_SOURCESTONE_BUTTON, ArsNouveau.prefix(LibBlockNames.SMOOTH_SOURCESTONE));

        for (String[] lanterns : new String[][] {AddonBlockNames.LANTERNS, AddonBlockNames.MAGELIGHT_LANTERNS}) {
            for (Block lantern : AddonBlockRegistry.getBlocks(lanterns)) {
                blocks.createLantern(lantern);
            }
        }
        for (Block chain : AddonBlockRegistry.getBlocks(AddonBlockNames.CHAINS)) {
            var mapping = new TextureMapping().put(TextureSlot.TEXTURE, new Material(getTextureLoc(chain)));
            var model = ModelTemplates.CHAIN.create(chain, mapping, blocks.modelOutput);
            blocks.blockStateOutput.accept(BlockModelGenerators.createAxisAlignedPillarBlock(chain, plainVariant(model)));
            items.generateFlatItem(chain.asItem(), ModelTemplates.FLAT_ITEM);
        }

        Block apparatus = BlockRegistry.ENCHANTING_APP_BLOCK.get();
        Block cauldron = AddonBlockRegistry.WIXIE_ENCHANTING.get();
        blocks.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(cauldron, plainVariant(getTextureLoc(apparatus))));
        items.itemModelOutput.accept(cauldron.asItem(),
                ItemModelUtils.specialModel(ModelLocationUtils.getModelLocation(apparatus.asItem()),
                        new GeckolibItemSpecialRenderer.Unbaked<>()));

        for (Block door : AddonBlockRegistry.getBlocks(AddonBlockNames.DOORS)) {
            blocks.createDoor(door);
        }
        for (Block trapdoor : AddonBlockRegistry.getBlocks(AddonBlockNames.TRAPDOORS)) {
            blocks.createOrientableTrapdoor(trapdoor);
        }
        for (Block carpet : AddonBlockRegistry.getBlocks(AddonBlockNames.CARPETS)) {
            var mapping = new TextureMapping().put(TextureSlot.WOOL, new Material(getTextureLoc(carpet)));
            var model = ModelTemplates.CARPET.create(carpet, mapping, blocks.modelOutput);
            blocks.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(carpet, plainVariant(model)));
            items.itemModelOutput.accept(carpet.asItem(), ItemModelUtils.plainModel(model));
        }
    }

    private void wallBlockAndItem(BlockModelGenerators blocks, ItemModelGenerators items, String wallName, Identifier texture) {
        Block wall = AddonBlockRegistry.getBlock(wallName);
        var mapping = new TextureMapping().put(TextureSlot.WALL, new Material(texture.withPrefix("block/")));
        var post = ModelTemplates.WALL_POST.create(wall, mapping, blocks.modelOutput);
        var low = ModelTemplates.WALL_LOW_SIDE.create(wall, mapping, blocks.modelOutput);
        var tall = ModelTemplates.WALL_TALL_SIDE.create(wall, mapping, blocks.modelOutput);
        blocks.blockStateOutput.accept(BlockModelGenerators.createWall(wall, plainVariant(post), plainVariant(low), plainVariant(tall)));
        var inventory = ModelTemplates.WALL_INVENTORY.create(getTextureLoc(wall).withPath(path -> path.replace("_wall", "_inventory")), mapping, blocks.modelOutput);
        items.itemModelOutput.accept(wall.asItem(), ItemModelUtils.plainModel(inventory));
    }

    private void buttonBlockAndItem(BlockModelGenerators blocks, ItemModelGenerators items, String buttonName, Identifier texture) {
        Block button = AddonBlockRegistry.getBlock(buttonName);
        var mapping = new TextureMapping().put(TextureSlot.TEXTURE, new Material(texture.withPrefix("block/")));
        var normal = ModelTemplates.BUTTON.create(button, mapping, blocks.modelOutput);
        var pressed = ModelTemplates.BUTTON_PRESSED.create(button, mapping, blocks.modelOutput);
        blocks.blockStateOutput.accept(BlockModelGenerators.createButton(button, plainVariant(normal), plainVariant(pressed)));
        var inventory = ModelTemplates.BUTTON_INVENTORY.create(button, mapping, blocks.modelOutput);
        items.itemModelOutput.accept(button.asItem(), ItemModelUtils.plainModel(inventory));
    }

    private Identifier getTextureLoc(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).withPrefix("block/");
    }

    @Override
    protected Stream<? extends Holder<Item>> getKnownItems() {
        return Stream.empty();
    }

    @Override
    protected Stream<? extends Holder<Block>> getKnownBlocks() {
        return Stream.empty();
    }
}
