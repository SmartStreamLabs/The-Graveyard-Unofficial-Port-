package com.finallion.graveyard.entities.models;

import com.finallion.graveyard.TheGraveyard;
import com.finallion.graveyard.entities.NamelessHangedEntity;
import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;

public class NamelessHangedModel extends GeoModel<NamelessHangedEntity> {

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "geo/nameless_hanged");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID,"textures/entity/nameless_hanged.png");
    }

    @Override
    public Identifier getAnimationResource(NamelessHangedEntity animatable) {
        return Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "nameless_hanged/nameless_hanged");
    }
}

