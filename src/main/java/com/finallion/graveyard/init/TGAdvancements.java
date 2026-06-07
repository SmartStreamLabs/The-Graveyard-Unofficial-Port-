package com.finallion.graveyard.init;

import com.finallion.graveyard.TheGraveyard;
import com.finallion.graveyard.advancements.TGAdvancementTrigger;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;


public class TGAdvancements {
    public static final DeferredRegister<CriterionTrigger<?>> ADVANCEMENT_TRIGGERS = DeferredRegister.create(Registries.TRIGGER_TYPE, TheGraveyard.MOD_ID);

    public static final TGAdvancementTrigger KILLED_BY_BONE_DAGGER = register("killed_by_bone_dagger");
    public static final TGAdvancementTrigger KILL_WHILE_BLINDED = register("kill_while_blinded");
    public static final TGAdvancementTrigger DIM_LIGHT = register("dim_light");
    public static final TGAdvancementTrigger KILL_HORDE = register("kill_horde");
    public static final TGAdvancementTrigger SPAWN_WRAITH = register("spawn_wraith");
    public static final TGAdvancementTrigger EQUIP_COFFIN = register("equip_coffin");

    private static TGAdvancementTrigger register(String name) {
        TGAdvancementTrigger trigger = new TGAdvancementTrigger();
        ADVANCEMENT_TRIGGERS.register(name, () -> trigger);
        return trigger;
    }

    public static void init() {
    }
}
