package com.finallion.graveyard.blockentities.render;

import com.finallion.graveyard.blockentities.GravestoneBlockEntity;
import com.finallion.graveyard.blocks.GravestoneBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class GravestoneBlockEntityRenderer implements BlockEntityRenderer<GravestoneBlockEntity, GravestoneBlockEntityRenderer.GravestoneRenderState> {
    private static final int RENDER_DISTANCE = Mth.square(16);

    private final Font font;
    private final ItemModelResolver itemModelResolver;

    public GravestoneBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
        this.font = ctx.font();
        this.itemModelResolver = ctx.itemModelResolver();
    }

    @Override
    public GravestoneRenderState createRenderState() {
        return new GravestoneRenderState();
    }

    @Override
    public void extractRenderState(GravestoneBlockEntity blockEntity, GravestoneRenderState renderState, float partialTick, Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderState.extractBase(blockEntity, renderState, crumblingOverlay);
        renderState.text = blockEntity.getText();
        renderState.level = blockEntity.getLevel();
        renderState.blockState = blockEntity.getBlockState();
        renderState.gravestoneStack = new ItemStack(blockEntity.getBlockState().getBlock().asItem());
        renderState.itemState.clear();
        this.itemModelResolver.updateForTopItem(renderState.itemState, renderState.gravestoneStack, ItemDisplayContext.GROUND, renderState.level, null, 2);
    }

    @Override
    public void submit(GravestoneRenderState renderState, PoseStack poseStack, SubmitNodeCollector nodeCollector, CameraRenderState cameraRenderState) {
        if (renderState.blockState == null || renderState.text == null) {
            return;
        }

        submitText(renderState, poseStack, nodeCollector);
        submitGravestoneModel(renderState, poseStack, nodeCollector);
    }

    private void submitText(GravestoneRenderState renderState, PoseStack poseStack, SubmitNodeCollector nodeCollector) {
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.25D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(-renderState.blockState.getValue(GravestoneBlock.FACING).toYRot()));
        poseStack.translate(0.0D, 0.3333333432674408D, 0.23D);
        poseStack.scale(0.010416667F, -0.010416667F, 0.010416667F);

        int darkColor = getDarkColor(renderState.text);
        FormattedCharSequence[] lines = renderState.text.getRenderMessages(Minecraft.getInstance().isTextFilteringEnabled(), component -> {
            List<FormattedCharSequence> split = this.font.split(component, 90);
            return split.isEmpty() ? FormattedCharSequence.EMPTY : split.get(0);
        });

        int color;
        boolean drawOutline;
        int light;
        if (renderState.text.hasGlowingText()) {
            color = renderState.text.getColor().getTextColor();
            drawOutline = isOutlineVisible(renderState, color);
            light = 15728880;
        } else {
            color = darkColor;
            drawOutline = false;
            light = renderState.lightCoords;
        }

        for (int index = 0; index < 4; index++) {
            FormattedCharSequence line = lines[index];
            float x = (float)(-this.font.width(line) / 2);
            nodeCollector.submitText(poseStack, x, (float)(index * 10 - 20), line, false, Font.DisplayMode.POLYGON_OFFSET, color, 0, light, drawOutline ? darkColor : 0);
        }

        poseStack.popPose();
    }

    private void submitGravestoneModel(GravestoneRenderState renderState, PoseStack poseStack, SubmitNodeCollector nodeCollector) {
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.43D, 0.5D);
        poseStack.scale(2.28F, 2.15F, 2.28F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-renderState.blockState.getValue(GravestoneBlock.FACING).toYRot()));
        renderState.itemState.submit(poseStack, nodeCollector, renderState.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }

    private static boolean isOutlineVisible(GravestoneRenderState renderState, int color) {
        if (color == DyeColor.BLACK.getTextColor()) {
            return true;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && minecraft.options.getCameraType().isFirstPerson() && minecraft.player.isScoping()) {
            return true;
        }

        Entity entity = minecraft.getCameraEntity();
        return entity != null && renderState.blockPos != null && entity.distanceToSqr(Vec3.atCenterOf(renderState.blockPos)) < (double)RENDER_DISTANCE;
    }

    static int getDarkColor(SignText text) {
        int color = text.getColor().getTextColor();
        if (color == DyeColor.BLACK.getTextColor() && text.hasGlowingText()) {
            return -988212;
        }

        int red = (int)((double)ARGB.red(color) * 0.4D);
        int green = (int)((double)ARGB.green(color) * 0.4D);
        int blue = (int)((double)ARGB.blue(color) * 0.4D);
        return ARGB.color(0, red, green, blue);
    }

    public static class GravestoneRenderState extends BlockEntityRenderState {
        SignText text;
        Level level;
        BlockState blockState;
        ItemStack gravestoneStack = ItemStack.EMPTY;
        final ItemStackRenderState itemState = new ItemStackRenderState();
    }
}
