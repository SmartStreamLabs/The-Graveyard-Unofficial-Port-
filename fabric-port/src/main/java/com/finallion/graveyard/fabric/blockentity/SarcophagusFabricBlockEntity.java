package com.finallion.graveyard.fabric.blockentity;

import com.finallion.graveyard.fabric.registry.TGFabricBlockEntities;
import com.finallion.graveyard.fabric.registry.TGFabricSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class SarcophagusFabricBlockEntity extends RandomizableContainerBlockEntity implements LidBlockEntity {
    private static final int EVENT_SET_OPEN_COUNT = 1;

    private NonNullList<ItemStack> items = NonNullList.withSize(54, ItemStack.EMPTY);
    private final SarcophagusLidAnimator lidAnimator = new SarcophagusLidAnimator();

    private final ContainerOpenersCounter openersCounter = new ContainerOpenersCounter() {
        @Override
        protected void onOpen(Level level, BlockPos pos, BlockState state) {
            SarcophagusFabricBlockEntity.playSound(level, pos, isCoffin() ? TGFabricSounds.COFFIN_OPEN : TGFabricSounds.SARCOPHAGUS_USE);
        }

        @Override
        protected void onClose(Level level, BlockPos pos, BlockState state) {
            SarcophagusFabricBlockEntity.playSound(level, pos, isCoffin() ? TGFabricSounds.COFFIN_CLOSE : TGFabricSounds.SARCOPHAGUS_USE);
        }

        @Override
        protected void openerCountChanged(Level level, BlockPos pos, BlockState state, int oldCount, int newCount) {
            SarcophagusFabricBlockEntity.this.signalOpenCount(level, pos, state, newCount);
        }

        @Override
        public boolean isOwnContainer(Player player) {
            if (!(player.containerMenu instanceof ChestMenu chestMenu)) {
                return false;
            }
            Container container = chestMenu.getContainer();
            return container == SarcophagusFabricBlockEntity.this
                    || container instanceof CompoundContainer compoundContainer && compoundContainer.contains(SarcophagusFabricBlockEntity.this);
        }
    };

    public SarcophagusFabricBlockEntity(BlockPos pos, BlockState state) {
        super(TGFabricBlockEntities.SARCOPHAGUS_BLOCK_ENTITY, pos, state);
    }

    @Override
    public int getContainerSize() {
        return 54;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable(isCoffin() ? "container.coffin" : "container.sarcophagus");
    }

    @Override
    protected void loadAdditional(CompoundTag input, HolderLookup.Provider registries) {
        super.loadAdditional(input, registries);
        items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        if (!tryLoadLootTable(input)) {
            ContainerHelper.loadAllItems(input, items, registries);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag output, HolderLookup.Provider registries) {
        super.saveAdditional(output, registries);
        if (!trySaveLootTable(output)) {
            ContainerHelper.saveAllItems(output, items, registries);
        }
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return ChestMenu.sixRows(containerId, inventory, this);
    }

    @Override
    public void startOpen(Player player) {
        if (!remove && !player.isSpectator()) {
            openersCounter.incrementOpeners(player, getLevel(), getBlockPos(), getBlockState());
        }
    }

    @Override
    public void stopOpen(Player player) {
        if (!remove && !player.isSpectator()) {
            openersCounter.decrementOpeners(player, getLevel(), getBlockPos(), getBlockState());
        }
    }

    public void recheckOpen() {
        if (!remove) {
            openersCounter.recheckOpeners(getLevel(), getBlockPos(), getBlockState());
        }
    }

    private void signalOpenCount(Level level, BlockPos pos, BlockState state, int openCount) {
        Block block = state.getBlock();
        level.blockEvent(pos, block, EVENT_SET_OPEN_COUNT, openCount);
    }

    private static void playSound(Level level, BlockPos pos, SoundEvent sound) {
        level.playSound(null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, sound, SoundSource.BLOCKS, 0.75F, 0.9F);
    }

    public AABB getRenderBoundingBox() {
        BlockPos pos = getBlockPos();
        return new AABB(pos.getX() - 1, pos.getY(), pos.getZ() - 1, pos.getX() + 2, pos.getY() + 2, pos.getZ() + 2);
    }

    @Override
    public boolean triggerEvent(int eventId, int data) {
        if (eventId == EVENT_SET_OPEN_COUNT) {
            lidAnimator.shouldBeOpen(data > 0);
            return true;
        }
        return super.triggerEvent(eventId, data);
    }

    @Override
    public float getOpenNess(float tickDelta) {
        return lidAnimator.getOpenness(tickDelta);
    }

    public static void lidAnimateTick(Level level, BlockPos pos, BlockState state, SarcophagusFabricBlockEntity blockEntity) {
        blockEntity.lidAnimator.tickLid();
    }

    public boolean isCoffin() {
        return getBlockState().getBlock().builtInRegistryHolder().key().location().getPath().endsWith("_coffin");
    }
}
