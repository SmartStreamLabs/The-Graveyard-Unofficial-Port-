package com.finallion.graveyard.fabric.model;

import com.finallion.graveyard.TheGraveyard;
import com.finallion.graveyard.fabric.blockentity.OssuaryFabricBlockEntity;
import software.bernie.geckolib.model.GeoModel;
import net.minecraft.resources.ResourceLocation;

public class OssuaryFabricModel extends GeoModel<OssuaryFabricBlockEntity> {
    @Override
    public ResourceLocation getAnimationResource(OssuaryFabricBlockEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(TheGraveyard.MOD_ID, "animations/ossuary/ossuary.animation.json");
    }

    @Override
    public ResourceLocation getModelResource(OssuaryFabricBlockEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(TheGraveyard.MOD_ID, "geo/ossuary.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(OssuaryFabricBlockEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(TheGraveyard.MOD_ID, "textures/block/ossuary.png");
    }
}
