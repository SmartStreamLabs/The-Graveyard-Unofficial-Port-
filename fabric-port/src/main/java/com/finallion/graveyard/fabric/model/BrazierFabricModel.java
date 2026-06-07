package com.finallion.graveyard.fabric.model;

import com.finallion.graveyard.TheGraveyard;
import com.finallion.graveyard.fabric.blockentity.BrazierFabricBlockEntity;
import software.bernie.geckolib.model.GeoModel;
import net.minecraft.resources.ResourceLocation;

public class BrazierFabricModel extends GeoModel<BrazierFabricBlockEntity> {
    @Override
    public ResourceLocation getAnimationResource(BrazierFabricBlockEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(TheGraveyard.MOD_ID, "animations/brazier.animation.json");
    }

    @Override
    public ResourceLocation getModelResource(BrazierFabricBlockEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(TheGraveyard.MOD_ID, "geo/brazier.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(BrazierFabricBlockEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(TheGraveyard.MOD_ID, "textures/block/brazier.png");
    }
}
