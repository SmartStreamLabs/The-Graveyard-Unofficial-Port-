package com.finallion.graveyard.entities.models;

import com.finallion.graveyard.TheGraveyard;
import com.finallion.graveyard.client.render.GraveyardGeoRenderStates;
import com.finallion.graveyard.entities.GhoulingEntity;
import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;

public class GhoulingModel extends GeoModel<GhoulingEntity> {
    private Identifier texture = Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "textures/entity/white_ghouling.png");

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "geo/ghouling");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        GhoulingEntity entity = GraveyardGeoRenderStates.getAnimatable(renderState, GhoulingEntity.class);
        String variant = entity != null && entity.getVariant() > 0 && entity.getVariant() <= 5 ? Byte.toString(entity.getVariant()) : "white";
        return Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "textures/entity/" + variant + "_ghouling.png");
    }

    @Override
    public Identifier getAnimationResource(GhoulingEntity animatable) {
        return Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "ghouling/ghouling");
    }

}

