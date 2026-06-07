package com.finallion.graveyard.entities.renders.features;

import com.finallion.graveyard.TheGraveyard;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.layer.builtin.TextureLayerGeoLayer;

@SuppressWarnings({"rawtypes", "unchecked"})
public class LichEyesFeatureRenderer extends TextureLayerGeoLayer {
    public LichEyesFeatureRenderer(GeoRenderer entityRendererIn) {
        super(entityRendererIn, Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "textures/entity/lich_eye_texture.png"), texture -> RenderTypes.eyes((Identifier) texture));
    }
}
