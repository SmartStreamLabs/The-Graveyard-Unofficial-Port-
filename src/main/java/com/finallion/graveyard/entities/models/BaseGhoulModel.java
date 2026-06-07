package com.finallion.graveyard.entities.models;

import com.finallion.graveyard.TheGraveyard;
import com.finallion.graveyard.client.render.GraveyardGeoRenderStates;
import com.finallion.graveyard.entities.GhoulEntity;
import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;

public class BaseGhoulModel extends GeoModel<GhoulEntity> {
    private Identifier texture = Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "textures/entity/ghoul_skin1.png");

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "geo/ghoul");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        GhoulEntity entity = GraveyardGeoRenderStates.getAnimatable(renderState, GhoulEntity.class);
        int variant = entity != null ? entity.getVariant() : 1;
        return Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "textures/entity/ghoul_skin" + variant + ".png");
    }
    @Override
    public Identifier getAnimationResource(GhoulEntity animatable) {
        return Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "ghoul/ghoul");
    }
}

