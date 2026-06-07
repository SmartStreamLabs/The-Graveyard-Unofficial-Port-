package com.finallion.graveyard.init;

import com.finallion.graveyard.fabric.registry.TGFabricItems;
import net.minecraft.world.item.Item;

public final class TGItems {
    public static final RegistryRef<Item> VIAL_OF_BLOOD = item("vial_of_blood");
    public static final RegistryRef<Item> CORRUPTION = item("corruption");
    public static final RegistryRef<Item> UPPER_BONE_STAFF = item("upper_bone_staff");
    public static final RegistryRef<Item> LOWER_BONE_STAFF = item("lower_bone_staff");
    public static final RegistryRef<Item> MIDDLE_BONE_STAFF = item("middle_bone_staff");
    public static final RegistryRef<Item> DARK_IRON_INGOT = item("dark_iron_ingot");
    public static final RegistryRef<Item> SOUL_FIRE_BRAZIER = item("soul_fire_brazier");
    public static final RegistryRef<Item> FIRE_BRAZIER = item("fire_brazier");
    public static final RegistryRef<Item> PEDESTAL = item("pedestal");
    public static final RegistryRef<Item> CANDLE_HOLDER = item("candle_holder");
    public static final RegistryRef<Item> OSSUARY = item("ossuary");

    public static Item.Properties properties() {
        return new Item.Properties();
    }

    public static Item.Properties properties(String id) {
        return new Item.Properties();
    }

    private static RegistryRef<Item> item(String id) {
        return new RegistryRef<>(() -> {
            TGFabricItems.register();
            return TGFabricItems.get(id);
        });
    }

    private TGItems() {
    }
}
