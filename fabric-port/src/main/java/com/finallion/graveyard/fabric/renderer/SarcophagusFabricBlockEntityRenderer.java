package com.finallion.graveyard.fabric.renderer;

import com.finallion.graveyard.blockentities.enums.SarcophagusPart;
import com.finallion.graveyard.fabric.blockentity.SarcophagusFabricBlockEntity;
import com.finallion.graveyard.fabric.registry.SarcophagusFabricBlock;
import com.finallion.graveyard.fabric.registry.TGFabricBlockEntities;
import com.finallion.graveyard.fabric.registry.TGFabricItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import it.unimi.dsi.fastutil.floats.Float2FloatFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SarcophagusFabricBlockEntityRenderer implements BlockEntityRenderer<SarcophagusFabricBlockEntity> {
    private final Minecraft client;

    public SarcophagusFabricBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.client = Minecraft.getInstance();
    }

    @Override
    public int getViewDistance() {
        return 45;
    }

    @Override
    public boolean shouldRenderOffScreen(SarcophagusFabricBlockEntity blockEntity) {
        return true;
    }

    @Override
    public boolean shouldRender(SarcophagusFabricBlockEntity blockEntity, Vec3 cameraPos) {
        return Vec3.atCenterOf(blockEntity.getBlockPos()).closerThan(cameraPos, getViewDistance() + 16.0D);
    }

    public AABB getRenderBoundingBox(SarcophagusFabricBlockEntity blockEntity) {
        return blockEntity.getRenderBoundingBox();
    }

    @Override
    public void render(SarcophagusFabricBlockEntity entity, float tickDelta, PoseStack poseStack, MultiBufferSource bufferSource, int light, int overlay) {
        BlockState blockState = entity.getBlockState();
        if (entity.getLevel() == null || !(blockState.getBlock() instanceof SarcophagusFabricBlock block)) {
            return;
        }

        SarcophagusPart part = blockState.getValue(SarcophagusFabricBlock.PART);
        Direction blockFacing = blockState.getValue(SarcophagusFabricBlock.FACING);
        boolean renderFromHead = part == SarcophagusPart.HEAD;
        boolean renderFromFootFallback = part == SarcophagusPart.FOOT && !hasConnectedHead(entity, blockState, blockFacing);
        if (!renderFromHead && !renderFromFootFallback) {
            return;
        }

        int originOffsetX = renderFromFootFallback ? blockFacing.getStepX() : 0;
        int originOffsetZ = renderFromFootFallback ? blockFacing.getStepZ() : 0;
        Direction renderFacing = blockFacing.getOpposite();
        float open = getOpenAmount(entity, tickDelta);

        BakedModel base = getModel(TGFabricItems.get(block.getBase()));
        BakedModel lid = getModel(TGFabricItems.get(block.getLid()));

        renderPart(entity, poseStack, bufferSource, light, overlay, renderFacing, originOffsetX, originOffsetZ, open, lid, true);
        renderPart(entity, poseStack, bufferSource, light, overlay, renderFacing, originOffsetX, originOffsetZ, open, base, false);
    }

    private static boolean hasConnectedHead(SarcophagusFabricBlockEntity entity, BlockState blockState, Direction facing) {
        if (entity.getLevel() == null) {
            return false;
        }

        BlockPos headPos = entity.getBlockPos().relative(facing);
        BlockState headState = entity.getLevel().getBlockState(headPos);
        return headState.is(blockState.getBlock())
                && headState.getValue(SarcophagusFabricBlock.PART) == SarcophagusPart.HEAD
                && entity.getLevel().getBlockEntity(headPos) instanceof SarcophagusFabricBlockEntity;
    }

    private static float getOpenAmount(SarcophagusFabricBlockEntity entity, float tickDelta) {
        DoubleBlockCombiner.NeighborCombineResult<? extends SarcophagusFabricBlockEntity> propertySource = DoubleBlockCombiner.combineWithNeigbour(
                TGFabricBlockEntities.SARCOPHAGUS_BLOCK_ENTITY,
                SarcophagusFabricBlock::getBlockType,
                SarcophagusFabricBlock::getConnectedDirection,
                SarcophagusFabricBlock.FACING,
                entity.getBlockState(),
                entity.getLevel(),
                entity.getBlockPos(),
                (world, pos) -> false
        );
        Float2FloatFunction openness = propertySource.apply(SarcophagusFabricBlock.opennessCombiner(entity));
        float open = 1.0F - openness.get(tickDelta);
        return 1.0F - open * open * open;
    }

    private void renderPart(SarcophagusFabricBlockEntity entity, PoseStack poseStack, MultiBufferSource bufferSource, int light, int overlay, Direction direction, int originOffsetX, int originOffsetZ, float open, BakedModel model, boolean lid) {
        poseStack.pushPose();
        poseStack.translate(originOffsetX, 0.0D, originOffsetZ);
        applyDirectionTransform(direction, poseStack);

        if (lid) {
            poseStack.mulPose(Axis.ZN.rotationDegrees(open * 45.0F));
            poseStack.translate(open * 0.3D, open * 0.3D, 0.0D);
        }

        this.client.getBlockRenderer().getModelRenderer().renderModel(
                poseStack.last(),
                bufferSource.getBuffer(ItemBlockRenderTypes.getRenderType(entity.getBlockState(), false)),
                entity.getBlockState(),
                model,
                1.0F,
                1.0F,
                1.0F,
                light,
                overlay
        );

        poseStack.popPose();
    }

    private BakedModel getModel(Item item) {
        return this.client.getItemRenderer().getModel(new ItemStack(item), null, null, 0);
    }

    private static void applyDirectionTransform(Direction direction, PoseStack poseStack) {
        poseStack.mulPose(Axis.YP.rotationDegrees(-direction.toYRot()));
        switch (direction) {
            case EAST -> poseStack.translate(-1.0F, 0.0F, 1.0F);
            case SOUTH -> poseStack.translate(0.0F, 0.0F, 1.0F);
            case NORTH -> poseStack.translate(-1.0F, 0.0F, 0.0F);
        }
    }
}
