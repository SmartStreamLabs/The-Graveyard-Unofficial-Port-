package com.finallion.graveyard.init;

import com.finallion.graveyard.entities.AcolyteEntity;
import com.finallion.graveyard.entities.CorruptedPillager;
import com.finallion.graveyard.entities.CorruptedVindicator;
import com.finallion.graveyard.entities.FallingCorpse;
import com.finallion.graveyard.entities.GhoulEntity;
import com.finallion.graveyard.entities.GhoulingEntity;
import com.finallion.graveyard.entities.LichEntity;
import com.finallion.graveyard.entities.NamelessHangedEntity;
import com.finallion.graveyard.entities.NightmareEntity;
import com.finallion.graveyard.entities.ReaperEntity;
import com.finallion.graveyard.entities.RevenantEntity;
import com.finallion.graveyard.entities.SkeletonCreeper;
import com.finallion.graveyard.entities.WraithEntity;
import com.finallion.graveyard.entities.projectiles.SkullEntity;
import com.finallion.graveyard.fabric.registry.TGFabricEntities;
import net.minecraft.world.entity.EntityType;

public final class TGEntities {
    public static final RegistryRef<EntityType<SkeletonCreeper>> SKELETON_CREEPER = entity("skeleton_creeper");
    public static final RegistryRef<EntityType<AcolyteEntity>> ACOLYTE = entity("acolyte");
    public static final RegistryRef<EntityType<ReaperEntity>> REAPER = entity("reaper");
    public static final RegistryRef<EntityType<GhoulEntity>> GHOUL = entity("ghoul");
    public static final RegistryRef<EntityType<NightmareEntity>> NIGHTMARE = entity("nightmare");
    public static final RegistryRef<EntityType<RevenantEntity>> REVENANT = entity("revenant");
    public static final RegistryRef<EntityType<FallingCorpse>> FALLING_CORPSE = entity("falling_corpse");
    public static final RegistryRef<EntityType<LichEntity>> LICH = entity("lich");
    public static final RegistryRef<EntityType<WraithEntity>> WRAITH = entity("wraith");
    public static final RegistryRef<EntityType<CorruptedPillager>> CORRUPTED_PILLAGER = entity("corrupted_pillager");
    public static final RegistryRef<EntityType<CorruptedVindicator>> CORRUPTED_VINDICATOR = entity("corrupted_vindicator");
    public static final RegistryRef<EntityType<GhoulingEntity>> GHOULING = entity("ghouling");
    public static final RegistryRef<EntityType<SkullEntity>> SKULL = entity("skull");
    public static final RegistryRef<EntityType<NamelessHangedEntity>> NAMELESS_HANGED = entity("nameless_hanged");

    private static <T extends net.minecraft.world.entity.Entity> RegistryRef<EntityType<T>> entity(String id) {
        return new RegistryRef<>(() -> TGFabricEntities.get(id));
    }

    private TGEntities() {
    }
}
