package com.finallion.graveyard.client.gui;

import com.finallion.graveyard.init.TGBlocks;
import com.finallion.graveyard.init.TGScreens;
import com.finallion.graveyard.recipe.OssuaryRecipe;
import com.finallion.graveyard.recipe.TGRecipeTypes;
import com.google.common.collect.Lists;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

import java.util.List;

public class OssuaryScreenHandler extends AbstractContainerMenu {
    public static final int INPUT_SLOT = 0;
    public static final int RESULT_SLOT = 1;
    private static final int INVENTORY_SLOT_START = 2;
    private static final int INVENTORY_SLOT_END = 29;
    private static final int HOTBAR_SLOT_START = 29;
    private static final int HOTBAR_SLOT_END = 38;
    private final ContainerLevelAccess access;
    private final DataSlot selectedRecipeIndex = DataSlot.standalone();
    private final Level level;
    private List<RecipeHolder<OssuaryRecipe>> recipes = Lists.newArrayList();
    private ItemStack input = ItemStack.EMPTY;
    long lastSoundTime;
    final Slot inputSlot;
    final Slot resultSlot;
    Runnable slotUpdateListener = () -> {
    };
    public final Container container = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            OssuaryScreenHandler.this.slotsChanged(this);
            OssuaryScreenHandler.this.slotUpdateListener.run();
        }
    };
    final ResultContainer resultContainer = new ResultContainer();

    public OssuaryScreenHandler(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public OssuaryScreenHandler(int containerId, Inventory inventory, final ContainerLevelAccess access) {
        super(TGScreens.OSSUARY_SCREEN_HANDLER.get(), containerId);
        this.access = access;
        this.level = inventory.player.level();
        this.inputSlot = this.addSlot(new Slot(this.container, 0, 20, 33));
        this.resultSlot = this.addSlot(new Slot(this.resultContainer, 1, 143, 33) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player player, ItemStack stack) {
                stack.onCraftedBy(player.level(), player, stack.getCount());
                OssuaryScreenHandler.this.resultContainer.awardUsedRecipes(player, this.getInputStacks());
                ItemStack itemStack = OssuaryScreenHandler.this.inputSlot.remove(1);
                if (!itemStack.isEmpty()) {
                    OssuaryScreenHandler.this.setupResultSlot();
                }

                access.execute((level, pos) -> {
                    long gameTime = level.getGameTime();
                    if (OssuaryScreenHandler.this.lastSoundTime != gameTime) {
                        level.playSound(null, pos, SoundEvents.CHAIN_BREAK, SoundSource.BLOCKS, 1.0F, -3.0F);
                        OssuaryScreenHandler.this.lastSoundTime = gameTime;
                    }
                });
                super.onTake(player, stack);
            }

            private List<ItemStack> getInputStacks() {
                return List.of(OssuaryScreenHandler.this.inputSlot.getItem());
            }
        });

        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 9; ++column) {
                this.addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
            }
        }

        for (int column = 0; column < 9; ++column) {
            this.addSlot(new Slot(inventory, column, 8 + column * 18, 142));
        }

        this.addDataSlot(this.selectedRecipeIndex);
    }

    public int getSelectedRecipeIndex() {
        return this.selectedRecipeIndex.get();
    }

    public List<OssuaryRecipe> getRecipes() {
        return this.recipes.stream().map(RecipeHolder::value).toList();
    }

    public int getNumRecipes() {
        return this.recipes.size();
    }

    public boolean hasInputItem() {
        return this.inputSlot.hasItem() && !this.recipes.isEmpty();
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, TGBlocks.OSSUARY.get());
    }

    @Override
    public boolean clickMenuButton(Player player, int index) {
        if (this.isValidRecipeIndex(index)) {
            this.selectedRecipeIndex.set(index);
            this.setupResultSlot();
        }

        return true;
    }

    private boolean isValidRecipeIndex(int index) {
        return index >= 0 && index < this.recipes.size();
    }

    @Override
    public void slotsChanged(Container container) {
        ItemStack itemStack = this.inputSlot.getItem();
        if (!itemStack.is(this.input.getItem())) {
            this.input = itemStack.copy();
            this.setupRecipeList(container, itemStack);
        }
    }

    private void setupRecipeList(Container container, ItemStack stack) {
        this.recipes.clear();
        this.selectedRecipeIndex.set(-1);
        this.resultSlot.set(ItemStack.EMPTY);
        if (!stack.isEmpty()) {
            this.recipes = this.getOssuaryRecipes(new SingleRecipeInput(stack));
        }
    }

    @SuppressWarnings("unchecked")
    private List<RecipeHolder<OssuaryRecipe>> getOssuaryRecipes(SingleRecipeInput input) {
        RecipeManager recipeManager = this.level.getServer() != null ? this.level.getServer().getRecipeManager() : null;
        if (recipeManager == null) {
            return Lists.newArrayList();
        }

        return recipeManager.getRecipes().stream()
                .filter(recipe -> recipe.value().getType() == TGRecipeTypes.OSSUARY_CARVING)
                .map(recipe -> (RecipeHolder<OssuaryRecipe>) recipe)
                .filter(recipe -> recipe.value().matches(input, this.level))
                .toList();
    }

    private boolean hasOssuaryRecipe(ItemStack stack) {
        return !this.getOssuaryRecipes(new SingleRecipeInput(stack)).isEmpty();
    }

    void setupResultSlot() {
        if (!this.recipes.isEmpty() && this.isValidRecipeIndex(this.selectedRecipeIndex.get())) {
            RecipeHolder<OssuaryRecipe> recipe = this.recipes.get(this.selectedRecipeIndex.get());
            ItemStack result = recipe.value().assemble(new SingleRecipeInput(this.container.getItem(0)), this.level.registryAccess());
            if (result.isItemEnabled(this.level.enabledFeatures())) {
                this.resultContainer.setRecipeUsed(recipe);
                this.resultSlot.set(result);
            } else {
                this.resultSlot.set(ItemStack.EMPTY);
            }
        } else {
            this.resultSlot.set(ItemStack.EMPTY);
        }

        this.broadcastChanges();
    }

    public void registerUpdateListener(Runnable listener) {
        this.slotUpdateListener = listener;
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return slot.container != this.resultContainer && super.canTakeItemForPickAll(stack, slot);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            ItemStack slotStack = slot.getItem();
            Item item = slotStack.getItem();
            itemStack = slotStack.copy();
            if (slotIndex == RESULT_SLOT) {
                item.onCraftedBy(slotStack, player.level(), player);
                if (!this.moveItemStackTo(slotStack, INVENTORY_SLOT_START, HOTBAR_SLOT_END, true)) {
                    return ItemStack.EMPTY;
                }

                slot.onQuickCraft(slotStack, itemStack);
            } else if (slotIndex == INPUT_SLOT) {
                if (!this.moveItemStackTo(slotStack, INVENTORY_SLOT_START, HOTBAR_SLOT_END, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (this.hasOssuaryRecipe(slotStack)) {
                if (!this.moveItemStackTo(slotStack, INPUT_SLOT, RESULT_SLOT, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (slotIndex >= INVENTORY_SLOT_START && slotIndex < INVENTORY_SLOT_END) {
                if (!this.moveItemStackTo(slotStack, HOTBAR_SLOT_START, HOTBAR_SLOT_END, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (slotIndex >= HOTBAR_SLOT_START && slotIndex < HOTBAR_SLOT_END && !this.moveItemStackTo(slotStack, INVENTORY_SLOT_START, INVENTORY_SLOT_END, false)) {
                return ItemStack.EMPTY;
            }

            if (slotStack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            }

            slot.setChanged();
            if (slotStack.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, slotStack);
            this.broadcastChanges();
        }

        return itemStack;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.resultContainer.removeItemNoUpdate(1);
        this.access.execute((level, pos) -> this.clearContainer(player, this.container));
    }
}
