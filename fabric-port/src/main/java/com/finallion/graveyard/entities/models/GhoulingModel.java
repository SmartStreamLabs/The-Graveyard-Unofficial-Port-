package com.finallion.graveyard.entities.models;

import com.finallion.graveyard.TheGraveyard;
import com.finallion.graveyard.entities.GhoulingEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class GhoulingModel extends GeoModel<GhoulingEntity> {
    @Override
    public ResourceLocation getModelResource(GhoulingEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(TheGraveyard.MOD_ID, "geo/ghouling.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(GhoulingEntity animatable) {
        String variant = animatable.getVariant() > 0 && animatable.getVariant() <= 5 ? Byte.toString(animatable.getVariant()) : "white";
        return ResourceLocation.fromNamespaceAndPath(TheGraveyard.MOD_ID, "textures/entity/" + variant + "_ghouling.png");
    }

    @Override
    public ResourceLocation getAnimationResource(GhoulingEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(TheGraveyard.MOD_ID, "animations/ghouling/ghouling.animation.json");
    }
}

