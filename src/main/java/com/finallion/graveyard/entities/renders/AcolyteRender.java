package com.finallion.graveyard.entities.renders;

import com.finallion.graveyard.TheGraveyard;
import com.finallion.graveyard.client.TheGraveyardClient;
import com.finallion.graveyard.entities.AcolyteEntity;
import com.finallion.graveyard.entities.models.CorruptedIllagerModel;
import com.finallion.graveyard.entities.renders.features.AcolyteEyes;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.Identifier;

public class AcolyteRender extends CorruptedIllagerRenderer<AcolyteEntity> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID,"textures/entity/acolyte.png");

    public AcolyteRender(EntityRendererProvider.Context context) {
        super(context, new CorruptedIllagerModel(context.bakeLayer(TheGraveyardClient.CORRUPTED_ILLAGER_MODEL_LAYER)), 0.5F);
        this.model.getHat().visible = true;
        this.addLayer(new AcolyteEyes(this));
        this.addLayer(new ItemInHandLayer<>(this) {
            public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, CorruptedIllagerRenderState renderState, float yRot, float xRot) {
                if (renderState.aggressive) {
                    super.submit(poseStack, collector, packedLight, renderState, yRot, xRot);
                }
            }
        });
    }

    @Override
    public Identifier getTextureLocation(CorruptedIllagerRenderState renderState) {
        return TEXTURE;
    }

}
