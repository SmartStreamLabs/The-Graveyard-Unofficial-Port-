package com.finallion.graveyard.client.gui;

import com.finallion.graveyard.blockentities.GravestoneBlockEntity;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.font.TextFieldHelper;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSignUpdatePacket;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.item.ItemStack;

import java.util.stream.IntStream;

public class GravestoneScreen extends Screen {
    private static final int PREVIEW_Y = 92;
    private static final float PREVIEW_SCALE = 5.0F;
    private static final float TEXT_SCALE = 0.9765628F;

    private final GravestoneBlockEntity sign;
    private int frame;
    private int line;
    private TextFieldHelper signField;
    private final String[] messages;
    private SignText text;

    public GravestoneScreen(GravestoneBlockEntity p_277842_, boolean p_277969_) {
        this(p_277842_, p_277969_, Component.translatable("gravestone.edit"));
    }

    public GravestoneScreen(GravestoneBlockEntity p_277792_, boolean p_278039_, Component p_277393_) {
        super(p_277393_);
        this.sign = p_277792_;
        this.text = p_277792_.getText();
        this.messages = IntStream.range(0, 4).mapToObj((p_277214_) -> this.text.getMessage(p_277214_, p_278039_)).map(Component::getString).toArray(String[]::new);
    }


    protected void init() {
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, (p_251194_) -> {
            this.onDone();
        }).bounds(this.width / 2 - 100, this.height / 4 + 144, 200, 20).build());
        this.signField = new TextFieldHelper(() -> this.messages[this.line], this::setMessage, TextFieldHelper.createClipboardGetter(this.minecraft), TextFieldHelper.createClipboardSetter(this.minecraft), (p_280850_) -> this.minecraft.font.width(p_280850_) <= this.sign.getMaxTextLineWidth());
    }

    private void setMessage(String p_277913_) {
        this.messages[this.line] = p_277913_;
        this.text = this.text.setMessage(this.line, Component.literal(p_277913_));
        this.sign.setText(this.text);
    }

    public void removed() {
        ClientPacketListener clientpacketlistener = this.minecraft.getConnection();
        if (clientpacketlistener != null) {
            clientpacketlistener.send(new ServerboundSignUpdatePacket(this.sign.getBlockPos(), true, this.messages[0], this.messages[1], this.messages[2], this.messages[3]));
        }
    }

    public void tick() {
        ++this.frame;
        if (!this.sign.getType().isValid(this.sign.getBlockState())) {
            this.onDone();
        }

    }

    private void onDone() {
        this.sign.setChanged();
        this.minecraft.setScreen((Screen)null);
    }

    public boolean charTyped(CharacterEvent event) {
        this.signField.charTyped(event);
        return true;
    }

    public void onClose() {
        this.onDone();
    }

    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (key == 265) {
            this.line = this.line - 1 & 3;
            this.signField.setCursorToEnd();
            return true;
        } else if (key != 264 && key != 257 && key != 335) {
            return this.signField.keyPressed(event) ? true : super.keyPressed(event);
        } else {
            this.line = this.line + 1 & 3;
            this.signField.setCursorToEnd();
            return true;
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        this.extractTransparentBackground(graphics);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor p_230430_1_, int p_230430_2_, int p_230430_3_, float p_230430_4_) {
        p_230430_1_.centeredText(this.font, this.title, this.width / 2, 40, 16777215);
        this.renderGravestonePreview(p_230430_1_);
        super.extractRenderState(p_230430_1_, p_230430_2_, p_230430_3_, p_230430_4_);
    }

    private void renderGravestonePreview(GuiGraphicsExtractor graphics) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(this.width / 2.0F, PREVIEW_Y);
        graphics.pose().pushMatrix();
        graphics.pose().scale(PREVIEW_SCALE, PREVIEW_SCALE);
        graphics.item(new ItemStack(this.sign.getBlockState().getBlock().asItem()), -8, -8);
        graphics.pose().popMatrix();
        graphics.pose().pushMatrix();
        graphics.pose().scale(TEXT_SCALE, TEXT_SCALE);
        this.renderGravestoneText(graphics);
        graphics.pose().popMatrix();
        graphics.pose().popMatrix();
    }

    private void renderGravestoneText(GuiGraphicsExtractor graphics) {
        int i = this.text.getColor().getTextColor();
        boolean flag = this.frame / 6 % 2 == 0;
        int j = this.signField.getCursorPos();
        int k = this.signField.getSelectionPos();
        int l = 4 * this.sign.getTextLineHeight() / 2;
        int textLeft = 0;
        int textTop = 0;
        int i1 = textTop + this.line * this.sign.getTextLineHeight() - l;

        for(int j1 = 0; j1 < this.messages.length; ++j1) {
            String s = this.messages[j1];
            if (s != null) {
                if (this.font.isBidirectional()) {
                    s = this.font.bidirectionalShaping(s);
                }

                int k1 = textLeft - this.font.width(s) / 2;
                graphics.text(this.font, s, k1, textTop + j1 * this.sign.getTextLineHeight() - l, i, false);
                if (j1 == this.line && j >= 0 && flag) {
                    int l1 = this.font.width(s.substring(0, Math.max(Math.min(j, s.length()), 0)));
                    int i2 = textLeft + l1 - this.font.width(s) / 2;
                    if (j >= s.length()) {
                        graphics.text(this.font, "_", i2, i1, i, false);
                    }
                }
            }
        }

        for(int k3 = 0; k3 < this.messages.length; ++k3) {
            String s1 = this.messages[k3];
            if (s1 != null && k3 == this.line && j >= 0) {
                int l3 = this.font.width(s1.substring(0, Math.max(Math.min(j, s1.length()), 0)));
                int i4 = textLeft + l3 - this.font.width(s1) / 2;
                if (flag && j < s1.length()) {
                    graphics.fill(i4, i1 - 1, i4 + 1, i1 + this.sign.getTextLineHeight(), -16777216 | i);
                }

                if (k != j) {
                    int j4 = Math.min(j, k);
                    int j2 = Math.max(j, k);
                    int k2 = textLeft + this.font.width(s1.substring(0, j4)) - this.font.width(s1) / 2;
                    int l2 = textLeft + this.font.width(s1.substring(0, j2)) - this.font.width(s1) / 2;
                    int i3 = Math.min(k2, l2);
                    int j3 = Math.max(k2, l2);
                    graphics.textHighlight(i3, i1, j3, i1 + this.sign.getTextLineHeight(), true);
                }
            }
        }
    }

}
