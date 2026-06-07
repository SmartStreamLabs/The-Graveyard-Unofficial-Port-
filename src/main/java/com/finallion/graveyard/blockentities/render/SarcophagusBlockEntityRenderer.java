package com.finallion.graveyard.blockentities.render;

import com.finallion.graveyard.TheGraveyard;
import com.finallion.graveyard.blockentities.SarcophagusBlockEntity;
import com.finallion.graveyard.blockentities.enums.SarcophagusPart;
import com.finallion.graveyard.blocks.SarcophagusBlock;
import com.finallion.graveyard.init.TGTileEntities;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import it.unimi.dsi.fastutil.floats.Float2FloatFunction;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.lang.ReflectiveOperationException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SarcophagusBlockEntityRenderer implements BlockEntityRenderer<SarcophagusBlockEntity, SarcophagusBlockEntityRenderer.SarcophagusRenderState> {
    private final ItemModelResolver itemModelResolver;

    public SarcophagusBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
        this.itemModelResolver = ctx.itemModelResolver();
    }

    @Override
    public SarcophagusRenderState createRenderState() {
        return new SarcophagusRenderState();
    }

    @Override
    public void extractRenderState(SarcophagusBlockEntity entity, SarcophagusRenderState renderState, float tickDelta, Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderState.extractBase(entity, renderState, crumblingOverlay);
        BlockState blockState = entity.getBlockState();
        renderState.shouldRender = entity.getLevel() != null && blockState.getValue(SarcophagusBlock.PART) == SarcophagusPart.HEAD;
        if (!renderState.shouldRender) {
            return;
        }

        SarcophagusBlock block = (SarcophagusBlock)blockState.getBlock();
        renderState.facing = blockState.getValue(SarcophagusBlock.FACING).getOpposite();
        renderState.open = getOpenAmount(entity, tickDelta);

        renderState.baseState.clear();
        renderState.lidState.clear();
        this.itemModelResolver.updateForTopItem(renderState.baseState, createPartStack(block, block.getBase()), ItemDisplayContext.NONE, entity.getLevel(), null, 0);
        this.itemModelResolver.updateForTopItem(renderState.lidState, createPartStack(block, block.getLid()), ItemDisplayContext.NONE, entity.getLevel(), null, 0);
    }

    @Override
    public void submit(SarcophagusRenderState renderState, PoseStack poseStack, SubmitNodeCollector nodeCollector, CameraRenderState cameraRenderState) {
        if (!renderState.shouldRender || renderState.facing == null) {
            return;
        }

        submitLid(renderState, poseStack, nodeCollector);
        submitBase(renderState, poseStack, nodeCollector);
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 45;
    }

    @Override
    public AABB getRenderBoundingBox(SarcophagusBlockEntity entity) {
        return entity.getRenderBoundingBox();
    }

    private static float getOpenAmount(SarcophagusBlockEntity entity, float tickDelta) {
        DoubleBlockCombiner.NeighborCombineResult<? extends SarcophagusBlockEntity> propertySource = DoubleBlockCombiner.combineWithNeigbour(
                TGTileEntities.SARCOPHAGUS_BLOCK_ENTITY.get(),
                SarcophagusBlock::getBlockType,
                SarcophagusBlock::getConnectedDirection,
                SarcophagusBlock.FACING,
                entity.getBlockState(),
                entity.getLevel(),
                entity.getBlockPos(),
                (world, pos) -> false
        );
        Float2FloatFunction openness = propertySource.apply(SarcophagusBlock.opennessCombiner(entity));
        float open = 1.0F - openness.get(tickDelta);
        return 1.0F - open * open * open;
    }

    private void submitBase(SarcophagusRenderState renderState, PoseStack poseStack, SubmitNodeCollector nodeCollector) {
        poseStack.pushPose();
        applyDirectionTransform(renderState.facing, poseStack);
        submitWorldGeometry(renderState.baseState, poseStack, nodeCollector, renderState.lightCoords, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    private void submitLid(SarcophagusRenderState renderState, PoseStack poseStack, SubmitNodeCollector nodeCollector) {
        poseStack.pushPose();
        applyDirectionTransform(renderState.facing, poseStack);
        poseStack.translate(renderState.open * 0.3D, renderState.open * 0.3D, 0.0D);
        poseStack.mulPose(Axis.ZN.rotationDegrees(renderState.open * 45.0F));
        submitWorldGeometry(renderState.lidState, poseStack, nodeCollector, renderState.lightCoords, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    private static void submitWorldGeometry(ItemStackRenderState state, PoseStack poseStack, SubmitNodeCollector nodeCollector, int light, int overlay) {
        if (!ItemStackGeometry.submit(state, poseStack, nodeCollector, light, overlay)) {
            state.submit(poseStack, nodeCollector, light, overlay, 0);
        }
    }

    private static void renderQuads(PoseStack.Pose pose, VertexConsumer vertexConsumer, List<BakedQuad> quads, int light, int overlay) {
        QuadInstance quadInstance = new QuadInstance();
        quadInstance.setColor(-1);
        quadInstance.setLightCoords(light);
        quadInstance.setOverlayCoords(overlay);
        for (BakedQuad quad : quads) {
            vertexConsumer.putBakedQuad(pose, quad, quadInstance);
        }
    }

    private static ItemStack createPartStack(SarcophagusBlock block, String modelName) {
        ItemStack stack = new ItemStack(block.asItem());
        stack.set(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, modelName));
        return stack;
    }

    private static void applyDirectionTransform(Direction direction, PoseStack poseStack) {
        poseStack.mulPose(Axis.YP.rotationDegrees(-direction.toYRot()));
        switch (direction) {
            case EAST -> poseStack.translate(-1.0F, 0.0F, 1.0F);
            case SOUTH -> poseStack.translate(0.0F, 0.0F, 1.0F);
            case NORTH -> poseStack.translate(-1.0F, 0.0F, 0.0F);
        }
    }

    private static class ItemStackGeometry {
        private static final Field ACTIVE_LAYER_COUNT = findField(ItemStackRenderState.class, "activeLayerCount");
        private static final Field LAYERS = findField(ItemStackRenderState.class, "layers");
        private static final Field QUADS = findField(ItemStackRenderState.LayerRenderState.class, "quads");

        private static Field findField(Class<?> type, String name) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (ReflectiveOperationException exception) {
                TheGraveyard.LOGGER.warn("Unable to access item render state field '{}.{}'; falling back to item submit rendering for coffins.", type.getSimpleName(), name, exception);
                return null;
            }
        }

        private static boolean submit(ItemStackRenderState state, PoseStack poseStack, SubmitNodeCollector nodeCollector, int light, int overlay) {
            if (ACTIVE_LAYER_COUNT == null || LAYERS == null || QUADS == null) {
                return false;
            }

            try {
                int activeLayerCount = ACTIVE_LAYER_COUNT.getInt(state);
                Object[] layers = (Object[])LAYERS.get(state);
                boolean submitted = false;
                for (int i = 0; i < activeLayerCount; i++) {
                    Object layer = layers[i];
                    if (layer == null) {
                        continue;
                    }

                    List<BakedQuad> quads = (List<BakedQuad>)QUADS.get(layer);
                    if (quads.isEmpty()) {
                        continue;
                    }

                    Map<RenderType, List<BakedQuad>> quadsByRenderType = new LinkedHashMap<>();
                    for (BakedQuad quad : quads) {
                        quadsByRenderType.computeIfAbsent(quad.materialInfo().itemRenderType(), ignored -> new ArrayList<>()).add(quad);
                    }

                    for (Map.Entry<RenderType, List<BakedQuad>> entry : quadsByRenderType.entrySet()) {
                        List<BakedQuad> copiedQuads = List.copyOf(entry.getValue());
                        nodeCollector.submitCustomGeometry(poseStack, entry.getKey(), (pose, vertexConsumer) -> renderQuads(pose, vertexConsumer, copiedQuads, light, overlay));
                    }
                    submitted = true;
                }

                return submitted;
            } catch (ReflectiveOperationException | ClassCastException exception) {
                TheGraveyard.LOGGER.warn("Unable to submit coffin item model as world geometry; falling back to item submit rendering.", exception);
                return false;
            }
        }
    }

    public static class SarcophagusRenderState extends BlockEntityRenderState {
        boolean shouldRender;
        Direction facing;
        float open;
        final ItemStackRenderState baseState = new ItemStackRenderState();
        final ItemStackRenderState lidState = new ItemStackRenderState();
    }
}
