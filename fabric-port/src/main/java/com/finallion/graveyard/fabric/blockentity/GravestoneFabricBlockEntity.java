package com.finallion.graveyard.fabric.blockentity;

import com.finallion.graveyard.fabric.registry.TGFabricBlockEntities;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.FilteredText;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.UUID;
import java.util.function.UnaryOperator;

public class GravestoneFabricBlockEntity extends BlockEntity {
    private static final Logger LOGGER = LoggerFactory.getLogger(GravestoneFabricBlockEntity.class);

    private UUID playerWhoMayEdit;
    private SignText frontText = new SignText();
    private boolean waxed;

    public GravestoneFabricBlockEntity(BlockPos pos, BlockState state) {
        super(TGFabricBlockEntities.GRAVESTONE_BLOCK_ENTITY, pos, state);
    }

    public SignText getText() {
        return frontText;
    }

    public int getTextLineHeight() {
        return 10;
    }

    public int getMaxTextLineWidth() {
        return 90;
    }

    @Override
    protected void saveAdditional(CompoundTag output, HolderLookup.Provider registries) {
        super.saveAdditional(output, registries);
        SignText.DIRECT_CODEC.encodeStart(NbtOps.INSTANCE, frontText).result().ifPresent(tag -> output.put("front_text", tag));
        output.putBoolean("is_waxed", waxed);
    }

    @Override
    protected void loadAdditional(CompoundTag input, HolderLookup.Provider registries) {
        super.loadAdditional(input, registries);
        if (input.contains("front_text")) {
            SignText.DIRECT_CODEC.parse(NbtOps.INSTANCE, input.get("front_text")).result().ifPresent(text -> frontText = loadLines(text));
        }
        waxed = input.getBoolean("is_waxed");
    }

    private SignText loadLines(SignText text) {
        for (int i = 0; i < 4; i++) {
            Component normal = loadLine(text.getMessage(i, false));
            Component filtered = loadLine(text.getMessage(i, true));
            text = text.setMessage(i, normal, filtered);
        }
        return text;
    }

    private Component loadLine(Component component) {
        Level level = this.level;
        if (level instanceof ServerLevel serverLevel) {
            try {
                return ComponentUtils.updateForEntity(createCommandSourceStack(null, serverLevel, worldPosition), component, null, 0);
            } catch (CommandSyntaxException ignored) {
            }
        }
        return component;
    }

    public void updateSignText(Player player, List<FilteredText> filteredText) {
        if (!isWaxed() && player.getUUID().equals(getPlayerWhoMayEdit()) && level != null) {
            updateText(text -> setMessages(player, filteredText, text));
            setAllowedPlayerEditor(null);
            level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
        } else {
            LOGGER.warn("Player {} just tried to change non-editable gravestone text", player.getName().getString());
        }
    }

    public boolean updateText(UnaryOperator<SignText> updater) {
        return setText(updater.apply(getText()));
    }

    private SignText setMessages(Player player, List<FilteredText> filteredText, SignText text) {
        for (int i = 0; i < filteredText.size(); i++) {
            FilteredText line = filteredText.get(i);
            Style style = text.getMessage(i, player.isTextFilteringEnabled()).getStyle();
            if (player.isTextFilteringEnabled()) {
                text = text.setMessage(i, Component.literal(line.filteredOrEmpty()).setStyle(style));
            } else {
                text = text.setMessage(i, Component.literal(line.raw()).setStyle(style), Component.literal(line.filteredOrEmpty()).setStyle(style));
            }
        }
        return text;
    }

    private boolean setText(SignText text) {
        if (text != frontText) {
            frontText = text;
            markUpdated();
            return true;
        }
        return false;
    }

    public boolean executeClickCommandsIfPresent(Player player, Level level, BlockPos pos) {
        boolean executed = false;
        for (Component component : getText().getMessages(player.isTextFilteringEnabled())) {
            ClickEvent clickEvent = component.getStyle().getClickEvent();
            if (clickEvent != null && clickEvent.getAction() == ClickEvent.Action.RUN_COMMAND && level instanceof ServerLevel serverLevel) {
                serverLevel.getServer().getCommands().performPrefixedCommand(createCommandSourceStack(player, serverLevel, pos), clickEvent.getValue());
                executed = true;
            }
        }
        return executed;
    }

    private static CommandSourceStack createCommandSourceStack(Player player, ServerLevel level, BlockPos pos) {
        String name = player == null ? "Sign" : player.getName().getString();
        Component displayName = player == null ? Component.literal("Sign") : player.getDisplayName();
        return new CommandSourceStack(CommandSource.NULL, Vec3.atCenterOf(pos), Vec2.ZERO, level, 2, name, displayName, level.getServer(), player);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    public boolean onlyOpCanSetNbt() {
        return true;
    }

    public void setAllowedPlayerEditor(UUID player) {
        playerWhoMayEdit = player;
    }

    public UUID getPlayerWhoMayEdit() {
        return playerWhoMayEdit;
    }

    private void markUpdated() {
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
        }
    }

    public boolean isWaxed() {
        return waxed;
    }

    public boolean setWaxed(boolean waxed) {
        if (this.waxed != waxed) {
            this.waxed = waxed;
            markUpdated();
            return true;
        }
        return false;
    }

    public boolean playerIsTooFarAwayToEdit(UUID player) {
        Player found = level == null ? null : level.getPlayerByUUID(player);
        return found == null || found.distanceToSqr(getBlockPos().getX(), getBlockPos().getY(), getBlockPos().getZ()) > 64.0D;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, GravestoneFabricBlockEntity blockEntity) {
        UUID player = blockEntity.getPlayerWhoMayEdit();
        if (player != null && blockEntity.playerIsTooFarAwayToEdit(player)) {
            blockEntity.setAllowedPlayerEditor(null);
        }
    }
}
