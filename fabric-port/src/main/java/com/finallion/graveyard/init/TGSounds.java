package com.finallion.graveyard.init;

import com.finallion.graveyard.fabric.registry.TGFabricSounds;
import net.minecraft.sounds.SoundEvent;

public final class TGSounds {
    public static final RegistryRef<SoundEvent> LICH_SPAWN = sound("entity.lich.spawn");
    public static final RegistryRef<SoundEvent> LICH_MELEE = sound("entity.lich.melee");
    public static final RegistryRef<SoundEvent> LICH_PHASE_02 = sound("entity.lich.phase_two");
    public static final RegistryRef<SoundEvent> LICH_PHASE_03 = sound("entity.lich.phase_three");
    public static final RegistryRef<SoundEvent> LICH_CORPSE_SPELL = sound("entity.lich.corpse_spell");
    public static final RegistryRef<SoundEvent> LICH_CAST_SKULL = sound("entity.lich.shoot_skull");
    public static final RegistryRef<SoundEvent> LICH_CAST_LEVITATION = sound("entity.lich.levitation");
    public static final RegistryRef<SoundEvent> LICH_CAST_TELEPORT = sound("entity.lich.heal");
    public static final RegistryRef<SoundEvent> LICH_DEATH = sound("entity.lich.death");
    public static final RegistryRef<SoundEvent> LICH_HUNT = sound("entity.lich.hunt");
    public static final RegistryRef<SoundEvent> LICH_SCARE = sound("entity.lich.scare");
    public static final RegistryRef<SoundEvent> LICH_PHASE_03_ATTACK = sound("entity.lich.phase_three_attack");
    public static final RegistryRef<SoundEvent> LICH_IDLE = sound("entity.lich.idle");
    public static final RegistryRef<SoundEvent> LICH_HURT = sound("entity.lich.hurt");
    public static final RegistryRef<SoundEvent> NAMELESS_HANGED_BREATH = sound("entity.nameless_hanged.breath");
    public static final RegistryRef<SoundEvent> NAMELESS_HANGED_AMBIENT = sound("entity.nameless_hanged.ambient");
    public static final RegistryRef<SoundEvent> NAMELESS_HANGED_INTERACT = sound("entity.nameless_hanged.interact");
    public static final RegistryRef<SoundEvent> CORRUPTED_ILLAGER_AMBIENT = sound("entity.corrupted_illager.ambient");
    public static final RegistryRef<SoundEvent> CORRUPTED_ILLAGER_HURT = sound("entity.corrupted_illager.hurt");
    public static final RegistryRef<SoundEvent> CORRUPTED_ILLAGER_DEATH = sound("entity.corrupted_illager.death");
    public static final RegistryRef<SoundEvent> CORRUPTED_ILLAGER_STEP = sound("entity.corrupted_illager.step");
    public static final RegistryRef<SoundEvent> ACOLYTE_AMBIENT = sound("entity.acolyte.ambient");
    public static final RegistryRef<SoundEvent> ACOLYTE_HURT = sound("entity.acolyte.hurt");
    public static final RegistryRef<SoundEvent> ACOLYTE_DEATH = sound("entity.acolyte.death");
    public static final RegistryRef<SoundEvent> REAPER_AMBIENT = sound("entity.reaper.ambient");
    public static final RegistryRef<SoundEvent> REAPER_HURT = sound("entity.reaper.hurt");
    public static final RegistryRef<SoundEvent> REAPER_DEATH = sound("entity.reaper.death");
    public static final RegistryRef<SoundEvent> REAPER_CHARGE = sound("entity.reaper.charge");
    public static final RegistryRef<SoundEvent> GHOUL_ROAR = sound("entity.ghoul.roar");
    public static final RegistryRef<SoundEvent> GHOUL_AMBIENT = sound("entity.ghoul.ambient");
    public static final RegistryRef<SoundEvent> GHOUL_HURT = sound("entity.ghoul.hurt");
    public static final RegistryRef<SoundEvent> GHOUL_DEATH = sound("entity.ghoul.death");
    public static final RegistryRef<SoundEvent> GHOUL_STEP = sound("entity.ghoul.step");
    public static final RegistryRef<SoundEvent> GHOULING_GROAN = sound("entity.ghouling.groan");
    public static final RegistryRef<SoundEvent> GHOULING_AMBIENT = sound("entity.ghouling.ambient");
    public static final RegistryRef<SoundEvent> GHOULING_HURT = sound("entity.ghouling.hurt");
    public static final RegistryRef<SoundEvent> GHOULING_DEATH = sound("entity.ghouling.death");
    public static final RegistryRef<SoundEvent> GHOULING_ATTACK = sound("entity.ghouling.attack");
    public static final RegistryRef<SoundEvent> GHOULING_STEP = sound("entity.ghouling.step");
    public static final RegistryRef<SoundEvent> GHOULING_SPAWN = sound("entity.ghouling.spawn");
    public static final RegistryRef<SoundEvent> REVENANT_AMBIENT = sound("entity.revenant.ambient");
    public static final RegistryRef<SoundEvent> REVENANT_HURT = sound("entity.revenant.hurt");
    public static final RegistryRef<SoundEvent> REVENANT_DEATH = sound("entity.revenant.death");
    public static final RegistryRef<SoundEvent> REVENANT_STEP = sound("entity.revenant.step");
    public static final RegistryRef<SoundEvent> NIGHTMARE_AMBIENT = sound("entity.nightmare.ambient");
    public static final RegistryRef<SoundEvent> NIGHTMARE_HURT = sound("entity.nightmare.hurt");
    public static final RegistryRef<SoundEvent> NIGHTMARE_DEATH = sound("entity.nightmare.death");
    public static final RegistryRef<SoundEvent> WRAITH_AMBIENT = sound("entity.wraith.ambient");
    public static final RegistryRef<SoundEvent> WRAITH_HURT = sound("entity.wraith.hurt");
    public static final RegistryRef<SoundEvent> ALTAR_AMBIENT = sound("block.altar.ambient");
    public static final RegistryRef<SoundEvent> COFFIN_OPEN = sound("block.coffin.open");
    public static final RegistryRef<SoundEvent> COFFIN_CLOSE = sound("block.coffin.close");
    public static final RegistryRef<SoundEvent> URN_OPEN = sound("block.urn.open");
    public static final RegistryRef<SoundEvent> URN_CLOSE = sound("block.urn.close");
    public static final RegistryRef<SoundEvent> OSSUARY_OPEN = sound("block.ossuary.open");
    public static final RegistryRef<SoundEvent> SARCOPHAGUS_USE = sound("block.sarcophagus.use");
    public static final RegistryRef<SoundEvent> BONE_PLACED = sound("block.bone.placed");
    public static final RegistryRef<SoundEvent> BONE_AMBIENT = sound("block.bone.ambient");
    public static final RegistryRef<SoundEvent> VIAL_SPLASH = sound("item.vial.splash");
    public static final RegistryRef<SoundEvent> LICH_THEME_01 = sound("entity.lich.theme_01");

    private static RegistryRef<SoundEvent> sound(String id) {
        return new RegistryRef<>(() -> TGFabricSounds.get(id));
    }

    private TGSounds() {
    }
}
