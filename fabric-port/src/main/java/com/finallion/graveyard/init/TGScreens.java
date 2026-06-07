package com.finallion.graveyard.init;

import com.finallion.graveyard.TheGraveyard;
import com.finallion.graveyard.client.gui.OssuaryScreenHandler;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;

public final class TGScreens {
    private static MenuType<OssuaryScreenHandler> ossuaryScreenHandler;
    private static boolean registered;

    public static final RegistryRef<MenuType<OssuaryScreenHandler>> OSSUARY_SCREEN_HANDLER = new RegistryRef<>(() -> {
        register();
        return ossuaryScreenHandler;
    });

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void register() {
        if (registered) {
            return;
        }

        StreamCodec<RegistryFriendlyByteBuf, BlockPos> blockPosCodec = (StreamCodec) BlockPos.STREAM_CODEC;
        ossuaryScreenHandler = Registry.register(
                BuiltInRegistries.MENU,
                ResourceLocation.fromNamespaceAndPath(TheGraveyard.MOD_ID, "ossuary_screen_handler"),
                new ExtendedScreenHandlerType<>(
                        (containerId, inventory, pos) -> new OssuaryScreenHandler(containerId, inventory, ContainerLevelAccess.create(inventory.player.level(), pos)),
                        blockPosCodec
                )
        );
        registered = true;
    }

    private TGScreens() {
    }
}
