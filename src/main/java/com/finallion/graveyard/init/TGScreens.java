package com.finallion.graveyard.init;

import net.minecraft.core.registries.Registries;

import com.finallion.graveyard.TheGraveyard;
import com.finallion.graveyard.client.gui.OssuaryScreenHandler;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class TGScreens {

    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, TheGraveyard.MOD_ID);

    public final static DeferredHolder<MenuType<?>, MenuType<OssuaryScreenHandler>> OSSUARY_SCREEN_HANDLER = MENUS.register("ossuary_screen_handler", () ->
            IMenuTypeExtension.create((windowId, inventory, buffer) -> new OssuaryScreenHandler(windowId, inventory))
    );
}
