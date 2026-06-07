package com.finallion.graveyard.entities.models;

import com.finallion.graveyard.TheGraveyard;
import com.finallion.graveyard.entities.LichEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class LichModel extends GeoModel<LichEntity> {
    private ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(TheGraveyard.MOD_ID, "textures/entity/lich_texture.png");

    @Override
    public ResourceLocation getModelResource(LichEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(TheGraveyard.MOD_ID, "geo/lich.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(LichEntity animatable) {
        return texture;
    }

    @Override
    public ResourceLocation getAnimationResource(LichEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(TheGraveyard.MOD_ID, "animations/lich/lich.animation.json");
    }
}

