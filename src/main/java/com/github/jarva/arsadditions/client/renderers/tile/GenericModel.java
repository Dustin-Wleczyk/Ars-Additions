package com.github.jarva.arsadditions.client.renderers.tile;

import com.github.jarva.arsadditions.ArsAdditions;
import net.minecraft.resources.Identifier;
import com.geckolib.animatable.GeoAnimatable;

public class GenericModel<T extends GeoAnimatable> extends com.hollingsworth.arsnouveau.client.renderer.tile.GenericModel<T> {
    public GenericModel(String name) {
        super(name);
        this.modelLocation = Identifier.fromNamespaceAndPath(ArsAdditions.MODID, "geo/" + name + ".geo.json");
        this.textLoc = Identifier.fromNamespaceAndPath(ArsAdditions.MODID, "textures/" + textPathRoot + "/" + name + ".png");
        this.animationLoc = Identifier.fromNamespaceAndPath(ArsAdditions.MODID, name + "_animations");
        this.name = name;
    }

    public GenericModel(String name, String textPath) {
        this(name);
        this.textPathRoot = textPath;
        this.textLoc = Identifier.fromNamespaceAndPath(ArsAdditions.MODID, "textures/" + textPathRoot + "/" + name + ".png");
    }
}
