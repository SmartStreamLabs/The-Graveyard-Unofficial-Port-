package com.finallion.graveyard.init;

import net.minecraft.core.registries.Registries;

import com.finallion.graveyard.TheGraveyard;
import com.finallion.graveyard.entities.*;
import com.finallion.graveyard.entities.projectiles.SkullEntity;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class TGEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, TheGraveyard.MOD_ID);

    private static ResourceKey<EntityType<?>> entityKey(String name) {
        return ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, name));
    }

    public static final DeferredHolder<EntityType<?>, EntityType<SkeletonCreeper>> SKELETON_CREEPER = ENTITIES.register("skeleton_creeper", () -> EntityType.Builder.of(SkeletonCreeper::new, MobCategory.MONSTER).sized(0.6F, 1.7F).build(entityKey("skeleton_creeper")));
    public static final DeferredHolder<EntityType<?>, EntityType<AcolyteEntity>> ACOLYTE = ENTITIES.register("acolyte", () -> EntityType.Builder.of(AcolyteEntity::new, MobCategory.MONSTER).sized(0.6F, 1.9F).build(entityKey("acolyte")));

    public static final DeferredHolder<EntityType<?>, EntityType<ReaperEntity>> REAPER = ENTITIES.register("reaper", () -> EntityType.Builder.of(ReaperEntity::new, MobCategory.MONSTER).sized(0.5F, 1.4F).build(entityKey("reaper")));
    public static final DeferredHolder<EntityType<?>, EntityType<GhoulEntity>> GHOUL = ENTITIES.register("ghoul", () -> EntityType.Builder.of(GhoulEntity::new, MobCategory.MONSTER).sized(0.8F, 2.1F).build(entityKey("ghoul"))); // if hitbox is set to 0.9 the ghoul wont move
    public static final DeferredHolder<EntityType<?>, EntityType<NightmareEntity>> NIGHTMARE = ENTITIES.register("nightmare", () -> EntityType.Builder.of(NightmareEntity::new, MobCategory.MONSTER).sized(0.6F, 2.6F).build(entityKey("nightmare")));
    public static final DeferredHolder<EntityType<?>, EntityType<RevenantEntity>> REVENANT = ENTITIES.register("revenant", () -> EntityType.Builder.of(RevenantEntity::new, MobCategory.MONSTER).sized(0.6F, 1.9F).build(entityKey("revenant")));
    public static final DeferredHolder<EntityType<?>, EntityType<FallingCorpse>> FALLING_CORPSE = ENTITIES.register("falling_corpse", () -> EntityType.Builder.of(FallingCorpse::new, MobCategory.MONSTER).sized(0.4F, 0.5F).build(entityKey("falling_corpse")));
    public static final DeferredHolder<EntityType<?>, EntityType<LichEntity>> LICH = ENTITIES.register("lich", () -> EntityType.Builder.of(LichEntity::new, MobCategory.MONSTER).sized(0.9F, 4.0F).build(entityKey("lich")));

    public static final DeferredHolder<EntityType<?>, EntityType<WraithEntity>> WRAITH = ENTITIES.register("wraith", () -> EntityType.Builder.of(WraithEntity::new, MobCategory.MONSTER).sized(0.6F, 1.8F).build(entityKey("wraith")));
    public static final DeferredHolder<EntityType<?>, EntityType<CorruptedPillager>> CORRUPTED_PILLAGER = ENTITIES.register("corrupted_pillager", () -> EntityType.Builder.of(CorruptedPillager::new, MobCategory.MONSTER).sized(0.6F, 1.9F).build(entityKey("corrupted_pillager")));
    public static final DeferredHolder<EntityType<?>, EntityType<CorruptedVindicator>> CORRUPTED_VINDICATOR = ENTITIES.register("corrupted_vindicator", () -> EntityType.Builder.of(CorruptedVindicator::new, MobCategory.MONSTER).sized(0.6F, 1.9F).build(entityKey("corrupted_vindicator")));

    public static final DeferredHolder<EntityType<?>, EntityType<GhoulingEntity>> GHOULING = ENTITIES.register("ghouling", () -> EntityType.Builder.of(GhoulingEntity::new, MobCategory.CREATURE).sized(0.7F, 2.0F).build(entityKey("ghouling")));
    public static final DeferredHolder<EntityType<?>, EntityType<SkullEntity>> SKULL = ENTITIES.register("skull", () -> EntityType.Builder
            .<SkullEntity>of(SkullEntity::new, MobCategory.MISC)
            .clientTrackingRange(4)
            .updateInterval(10)
            .sized(0.25F, 0.25F)
            .build(entityKey("skull")));

    public static final DeferredHolder<EntityType<?>, EntityType<NamelessHangedEntity>> NAMELESS_HANGED = ENTITIES.register("nameless_hanged", () -> EntityType.Builder
            .of(NamelessHangedEntity::new, MobCategory.CREATURE)
            .sized(0.8F, 2.5F)
            .build(entityKey("nameless_hanged")));


    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(TGEntities.SKELETON_CREEPER.get(), SkeletonCreeper.createAttributes().build());
        event.put(TGEntities.ACOLYTE.get(), AcolyteEntity.createAttributes().build());
        event.put(TGEntities.GHOUL.get(), GhoulEntity.createAttributes().build());
        event.put(TGEntities.REAPER.get(), ReaperEntity.createAttributes().build());
        event.put(TGEntities.NIGHTMARE.get(), NightmareEntity.createAttributes().build());
        event.put(TGEntities.REVENANT.get(), RevenantEntity.createAttributes().build());
        event.put(TGEntities.WRAITH.get(), WraithEntity.createAttributes().build());
        event.put(TGEntities.CORRUPTED_PILLAGER.get(), CorruptedPillager.createAttributes().build());
        event.put(TGEntities.CORRUPTED_VINDICATOR.get(), CorruptedVindicator.createAttributes().build());
        event.put(TGEntities.FALLING_CORPSE.get(), FallingCorpse.createAttributes().build());
        event.put(TGEntities.GHOULING.get(), GhoulingEntity.createAttributes().build());
        event.put(TGEntities.LICH.get(), LichEntity.createAttributes().build());
        event.put(TGEntities.NAMELESS_HANGED.get(), NamelessHangedEntity.createAttributes().build());
    }

    public static void registerEntities(RegisterSpawnPlacementsEvent event) {
        TheGraveyard.LOGGER.debug("Registering Graveyard spawn placement '{}:skeleton_creeper'", TheGraveyard.MOD_ID);
        event.register(TGEntities.SKELETON_CREEPER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        TheGraveyard.LOGGER.debug("Registering Graveyard spawn placement '{}:ghoul'", TheGraveyard.MOD_ID);
        event.register(TGEntities.GHOUL.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        TheGraveyard.LOGGER.debug("Registering Graveyard spawn placement '{}:acolyte'", TheGraveyard.MOD_ID);
        event.register(TGEntities.ACOLYTE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkAnyLightMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        TheGraveyard.LOGGER.debug("Registering Graveyard spawn placement '{}:reaper'", TheGraveyard.MOD_ID);
        event.register(TGEntities.REAPER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        TheGraveyard.LOGGER.debug("Registering Graveyard spawn placement '{}:nightmare'", TheGraveyard.MOD_ID);
        event.register(TGEntities.NIGHTMARE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        TheGraveyard.LOGGER.debug("Registering Graveyard spawn placement '{}:revenant'", TheGraveyard.MOD_ID);
        event.register(TGEntities.REVENANT.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        TheGraveyard.LOGGER.debug("Registering Graveyard spawn placement '{}:wraith'", TheGraveyard.MOD_ID);
        event.register(TGEntities.WRAITH.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        TheGraveyard.LOGGER.debug("Registering Graveyard spawn placement '{}:corrupted_pillager'", TheGraveyard.MOD_ID);
        event.register(TGEntities.CORRUPTED_PILLAGER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        TheGraveyard.LOGGER.debug("Registering Graveyard spawn placement '{}:corrupted_vindicator'", TheGraveyard.MOD_ID);
        event.register(TGEntities.CORRUPTED_VINDICATOR.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        TheGraveyard.LOGGER.debug("Registering Graveyard spawn placement '{}:lich'", TheGraveyard.MOD_ID);
        event.register(TGEntities.LICH.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        TheGraveyard.LOGGER.debug("Registering Graveyard spawn placement '{}:falling_corpse'", TheGraveyard.MOD_ID);
        event.register(TGEntities.FALLING_CORPSE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);

    }

}
