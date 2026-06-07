package com.finallion.graveyard.entities.models;

import com.finallion.graveyard.TheGraveyard;
import com.finallion.graveyard.entities.WraithEntity;
import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;


public class WraithModel extends GeoModel<WraithEntity> {

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "geo/wraith");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "textures/entity/wraith_opaque.png");
    }

    @Override
    public Identifier getAnimationResource(WraithEntity animatable) {
        return Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "wraith/wraith");
    }
}

