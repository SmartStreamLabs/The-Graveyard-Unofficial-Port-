package com.finallion.graveyard.client.gui;

import com.finallion.graveyard.recipe.OssuaryRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

public class OssuaryScreen extends AbstractContainerScreen<OssuaryScreenHandler> {
    private static final ResourceLocation BG_LOCATION = ResourceLocation.parse("textures/gui/container/stonecutter.png");
    private static final int SCROLLER_WIDTH = 12;
    private static final int SCROLLER_HEIGHT = 15;
    private static final int RECIPES_COLUMNS = 4;
    private static final int RECIPES_ROWS = 3;
    private static final int RECIPES_IMAGE_SIZE_WIDTH = 16;
    private static final int RECIPES_IMAGE_SIZE_HEIGHT = 18;
    private static final int SCROLLER_FULL_HEIGHT = 54;
    private static final int RECIPES_X = 52;
    private static final int RECIPES_Y = 14;
    private float scrollOffs;
    private boolean scrolling;
    private int startIndex;
    private boolean displayRecipes;

    public OssuaryScreen(OssuaryScreenHandler menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        menu.registerUpdateListener(this::containerChanged);
        --this.titleLabelY;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int left = this.leftPos;
        int top = this.topPos;
        graphics.blit(BG_LOCATION, left, top, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
        int scrollerOffset = (int) (41.0F * this.scrollOffs);
        graphics.blit(BG_LOCATION, left + 119, top + 15 + scrollerOffset, 176 + (this.isScrollBarActive() ? 0 : SCROLLER_WIDTH), 0, SCROLLER_WIDTH, SCROLLER_HEIGHT, 256, 256);
        int recipesLeft = this.leftPos + RECIPES_X;
        int recipesTop = this.topPos + RECIPES_Y;
        int recipesEnd = this.startIndex + RECIPES_COLUMNS * RECIPES_ROWS;
        this.renderButtons(graphics, mouseX, mouseY, recipesLeft, recipesTop, recipesEnd);
        this.renderRecipes(graphics, recipesLeft, recipesTop, recipesEnd);
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderTooltip(graphics, mouseX, mouseY);
        if (this.displayRecipes) {
            int recipesLeft = this.leftPos + RECIPES_X;
            int recipesTop = this.topPos + RECIPES_Y;
            int recipesEnd = this.startIndex + RECIPES_COLUMNS * RECIPES_ROWS;
            List<OssuaryRecipe> recipes = this.menu.getRecipes();

            for (int index = this.startIndex; index < recipesEnd && index < this.menu.getNumRecipes(); ++index) {
                int visibleIndex = index - this.startIndex;
                int itemLeft = recipesLeft + visibleIndex % RECIPES_COLUMNS * RECIPES_IMAGE_SIZE_WIDTH;
                int itemTop = recipesTop + visibleIndex / RECIPES_COLUMNS * RECIPES_IMAGE_SIZE_HEIGHT + 2;
                if (mouseX >= itemLeft && mouseX < itemLeft + RECIPES_IMAGE_SIZE_WIDTH && mouseY >= itemTop && mouseY < itemTop + RECIPES_IMAGE_SIZE_HEIGHT) {
                    graphics.renderTooltip(this.font, recipes.get(index).getResultItem(this.minecraft.level.registryAccess()), mouseX, mouseY);
                }
            }
        }
    }

    private void renderButtons(GuiGraphics graphics, int mouseX, int mouseY, int recipesLeft, int recipesTop, int recipesEnd) {
        for (int index = this.startIndex; index < recipesEnd && index < this.menu.getNumRecipes(); ++index) {
            int visibleIndex = index - this.startIndex;
            int buttonLeft = recipesLeft + visibleIndex % RECIPES_COLUMNS * RECIPES_IMAGE_SIZE_WIDTH;
            int row = visibleIndex / RECIPES_COLUMNS;
            int buttonTop = recipesTop + row * RECIPES_IMAGE_SIZE_HEIGHT + 2;
            int textureY = this.imageHeight;
            if (index == this.menu.getSelectedRecipeIndex()) {
                textureY += RECIPES_IMAGE_SIZE_HEIGHT;
            } else if (mouseX >= buttonLeft && mouseY >= buttonTop && mouseX < buttonLeft + RECIPES_IMAGE_SIZE_WIDTH && mouseY < buttonTop + RECIPES_IMAGE_SIZE_HEIGHT) {
                textureY += RECIPES_IMAGE_SIZE_HEIGHT * 2;
            }

            graphics.blit(BG_LOCATION, buttonLeft, buttonTop - 1, 0, textureY, RECIPES_IMAGE_SIZE_WIDTH, RECIPES_IMAGE_SIZE_HEIGHT, 256, 256);
        }
    }

    private void renderRecipes(GuiGraphics graphics, int recipesLeft, int recipesTop, int recipesEnd) {
        List<OssuaryRecipe> recipes = this.menu.getRecipes();

        for (int index = this.startIndex; index < recipesEnd && index < this.menu.getNumRecipes(); ++index) {
            int visibleIndex = index - this.startIndex;
            int itemLeft = recipesLeft + visibleIndex % RECIPES_COLUMNS * RECIPES_IMAGE_SIZE_WIDTH;
            int row = visibleIndex / RECIPES_COLUMNS;
            int itemTop = recipesTop + row * RECIPES_IMAGE_SIZE_HEIGHT + 2;
            graphics.renderItem(recipes.get(index).getResultItem(this.minecraft.level.registryAccess()), itemLeft, itemTop);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        this.scrolling = false;
        if (this.displayRecipes) {
            int recipesLeft = this.leftPos + RECIPES_X;
            int recipesTop = this.topPos + RECIPES_Y;
            int recipesEnd = this.startIndex + RECIPES_COLUMNS * RECIPES_ROWS;

            for (int index = this.startIndex; index < recipesEnd; ++index) {
                int visibleIndex = index - this.startIndex;
                double localX = mouseX - (double) (recipesLeft + visibleIndex % RECIPES_COLUMNS * RECIPES_IMAGE_SIZE_WIDTH);
                double localY = mouseY - (double) (recipesTop + visibleIndex / RECIPES_COLUMNS * RECIPES_IMAGE_SIZE_HEIGHT);
                if (localX >= 0.0D && localY >= 0.0D && localX < RECIPES_IMAGE_SIZE_WIDTH && localY < RECIPES_IMAGE_SIZE_HEIGHT && this.menu.clickMenuButton(this.minecraft.player, index)) {
                    Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, -1.0F));
                    this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, index);
                    return true;
                }
            }

            int scrollerLeft = this.leftPos + 119;
            int scrollerTop = this.topPos + 9;
            if (mouseX >= (double) scrollerLeft && mouseX < (double) (scrollerLeft + SCROLLER_WIDTH) && mouseY >= (double) scrollerTop && mouseY < (double) (scrollerTop + SCROLLER_FULL_HEIGHT)) {
                this.scrolling = true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.scrolling && this.isScrollBarActive()) {
            int top = this.topPos + RECIPES_Y;
            int bottom = top + SCROLLER_FULL_HEIGHT;
            this.scrollOffs = ((float) mouseY - (float) top - 7.5F) / ((float) (bottom - top) - SCROLLER_HEIGHT);
            this.scrollOffs = Mth.clamp(this.scrollOffs, 0.0F, 1.0F);
            this.startIndex = (int) ((double) (this.scrollOffs * (float) this.getOffscreenRows()) + 0.5D) * RECIPES_COLUMNS;
            return true;
        }

        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (this.isScrollBarActive()) {
            int rows = this.getOffscreenRows();
            float offset = (float) scrollY / (float) rows;
            this.scrollOffs = Mth.clamp(this.scrollOffs - offset, 0.0F, 1.0F);
            this.startIndex = (int) ((double) (this.scrollOffs * (float) rows) + 0.5D) * RECIPES_COLUMNS;
        }

        return true;
    }

    private boolean isScrollBarActive() {
        return this.displayRecipes && this.menu.getNumRecipes() > RECIPES_COLUMNS * RECIPES_ROWS;
    }

    protected int getOffscreenRows() {
        return (this.menu.getNumRecipes() + RECIPES_COLUMNS - 1) / RECIPES_COLUMNS - RECIPES_ROWS;
    }

    private void containerChanged() {
        this.displayRecipes = this.menu.hasInputItem();
        if (!this.displayRecipes) {
            this.scrollOffs = 0.0F;
            this.startIndex = 0;
        }
    }
}
