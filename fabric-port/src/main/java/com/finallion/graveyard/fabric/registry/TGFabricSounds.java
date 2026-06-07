package com.finallion.graveyard.fabric.registry;

import com.finallion.graveyard.fabric.TheGraveyardFabric;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class TGFabricSounds {
    private static final List<String> SOUND_IDS = List.of(
            "entity.lich.spawn",
            "entity.lich.melee",
            "entity.lich.phase_two",
            "entity.lich.phase_three",
            "entity.lich.corpse_spell",
            "entity.lich.shoot_skull",
            "entity.lich.levitation",
            "entity.lich.heal",
            "entity.lich.death",
            "entity.lich.hunt",
            "entity.lich.scare",
            "entity.lich.phase_three_attack",
            "entity.lich.idle",
            "entity.lich.hurt",
            "entity.nameless_hanged.breath",
            "entity.nameless_hanged.ambient",
            "entity.nameless_hanged.interact",
            "entity.corrupted_illager.ambient",
            "entity.corrupted_illager.hurt",
            "entity.corrupted_illager.death",
            "entity.corrupted_illager.step",
            "entity.acolyte.ambient",
            "entity.acolyte.hurt",
            "entity.acolyte.death",
            "entity.reaper.ambient",
            "entity.reaper.hurt",
            "entity.reaper.death",
            "entity.reaper.charge",
            "entity.ghoul.roar",
            "entity.ghoul.ambient",
            "entity.ghoul.hurt",
            "entity.ghoul.death",
            "entity.ghoul.step",
            "entity.ghouling.groan",
            "entity.ghouling.ambient",
            "entity.ghouling.hurt",
            "entity.ghouling.death",
            "entity.ghouling.attack",
            "entity.ghouling.step",
            "entity.ghouling.spawn",
            "entity.revenant.ambient",
            "entity.revenant.hurt",
            "entity.revenant.death",
            "entity.revenant.step",
            "entity.nightmare.ambient",
            "entity.nightmare.hurt",
            "entity.nightmare.death",
            "entity.wraith.ambient",
            "entity.wraith.hurt",
            "block.altar.ambient",
            "block.coffin.open",
            "block.coffin.close",
            "block.urn.open",
            "block.urn.close",
            "block.ossuary.open",
            "block.sarcophagus.use",
            "block.bone.placed",
            "block.bone.ambient",
            "item.vial.splash",
            "entity.lich.theme_01"
    );

    public static final Map<String, SoundEvent> SOUNDS = new LinkedHashMap<>();

    public static SoundEvent COFFIN_OPEN;
    public static SoundEvent COFFIN_CLOSE;
    public static SoundEvent URN_OPEN;
    public static SoundEvent URN_CLOSE;
    public static SoundEvent OSSUARY_OPEN;
    public static SoundEvent SARCOPHAGUS_USE;

    public static void register() {
        if (!SOUNDS.isEmpty()) {
            return;
        }

        for (String path : SOUND_IDS) {
            register(path);
        }

        COFFIN_OPEN = get("block.coffin.open");
        COFFIN_CLOSE = get("block.coffin.close");
        URN_OPEN = get("block.urn.open");
        URN_CLOSE = get("block.urn.close");
        OSSUARY_OPEN = get("block.ossuary.open");
        SARCOPHAGUS_USE = get("block.sarcophagus.use");

        TheGraveyardFabric.LOGGER.info("Registered {} Graveyard Fabric sounds.", SOUNDS.size());
    }

    public static SoundEvent get(String path) {
        register();
        return SOUNDS.get(path);
    }

    private static SoundEvent register(String path) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(TheGraveyardFabric.MOD_ID, path);
        SoundEvent sound = Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
        SOUNDS.put(path, sound);
        return sound;
    }

    private TGFabricSounds() {
    }
}
