package com.finallion.graveyard.entities.models;

import com.finallion.graveyard.TheGraveyard;
import com.finallion.graveyard.entities.RevenantEntity;
import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;

public class RevenantModel extends GeoModel<RevenantEntity> {

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "geo/revenant");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "textures/entity/revenant.png");
    }

    @Override
    public Identifier getAnimationResource(RevenantEntity animatable) {
        return Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "revenant/revenant");
    }
}

