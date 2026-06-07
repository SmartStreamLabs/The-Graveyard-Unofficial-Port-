package com.finallion.graveyard.entities.models;

import com.finallion.graveyard.TheGraveyard;
import com.finallion.graveyard.entities.LichEntity;
import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;

public class LichModel extends GeoModel<LichEntity> {
    private Identifier texture = Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "textures/entity/lich_texture.png");

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "geo/lich");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return texture;
    }

    @Override
    public Identifier getAnimationResource(LichEntity animatable) {
        return Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "lich/lich");
    }

}

