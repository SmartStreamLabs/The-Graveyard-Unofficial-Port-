package com.finallion.graveyard.entities.renders.features;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.layer.builtin.TextureLayerGeoLayer;

@SuppressWarnings({"rawtypes", "unchecked"})
public class RevenantEyesFeatureRenderer extends TextureLayerGeoLayer {
    public RevenantEyesFeatureRenderer(GeoRenderer entityRendererIn) {
        super(entityRendererIn, Identifier.parse("graveyard:textures/entity/revenant_eyes.png"), texture -> RenderTypes.eyes((Identifier) texture));
    }
}
