package com.finallion.graveyard.init;

import com.finallion.graveyard.TheGraveyard;
import com.finallion.graveyard.advancements.TGAdvancementTrigger;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

public final class TGAdvancements {
    public static final TGAdvancementTrigger KILLED_BY_BONE_DAGGER = new TGAdvancementTrigger();
    public static final TGAdvancementTrigger KILL_WHILE_BLINDED = new TGAdvancementTrigger();
    public static final TGAdvancementTrigger DIM_LIGHT = new TGAdvancementTrigger();
    public static final TGAdvancementTrigger KILL_HORDE = new TGAdvancementTrigger();
    public static final TGAdvancementTrigger SPAWN_WRAITH = new TGAdvancementTrigger();
    public static final TGAdvancementTrigger EQUIP_COFFIN = new TGAdvancementTrigger();

    private static boolean registered;

    public static void register() {
        if (registered) {
            return;
        }

        register("killed_by_bone_dagger", KILLED_BY_BONE_DAGGER);
        register("kill_while_blinded", KILL_WHILE_BLINDED);
        register("dim_light", DIM_LIGHT);
        register("kill_horde", KILL_HORDE);
        register("spawn_wraith", SPAWN_WRAITH);
        register("equip_coffin", EQUIP_COFFIN);
        registered = true;
    }

    private static void register(String path, TGAdvancementTrigger trigger) {
        Registry.register(BuiltInRegistries.TRIGGER_TYPES, ResourceLocation.fromNamespaceAndPath(TheGraveyard.MOD_ID, path), trigger);
    }

    private TGAdvancements() {
    }
}
