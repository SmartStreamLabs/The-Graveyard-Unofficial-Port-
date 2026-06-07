package com.finallion.graveyard.client;

import com.finallion.graveyard.TheGraveyard;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;

public final class TheGraveyardClient {
    public static final ModelLayerLocation CORRUPTED_ILLAGER_MODEL_LAYER = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(TheGraveyard.MOD_ID, "corrupted_illager"), "main");

    private TheGraveyardClient() {
    }
}
