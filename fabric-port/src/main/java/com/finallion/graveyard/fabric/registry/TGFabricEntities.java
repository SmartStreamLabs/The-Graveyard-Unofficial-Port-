package com.finallion.graveyard.fabric.registry;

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
import com.finallion.graveyard.fabric.TheGraveyardFabric;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class TGFabricEntities {
    public static final List<String> ENTITY_IDS = List.of(
            "skeleton_creeper",
            "acolyte",
            "reaper",
            "ghoul",
            "nightmare",
            "revenant",
            "falling_corpse",
            "lich",
            "wraith",
            "corrupted_pillager",
            "corrupted_vindicator",
            "ghouling",
            "skull",
            "nameless_hanged"
    );

    public static final List<String> SPAWN_EGG_IDS = List.of(
            "skeleton_creeper_spawn_egg",
            "acolyte_spawn_egg",
            "ghoul_spawn_egg",
            "reaper_spawn_egg",
            "revenant_spawn_egg",
            "nightmare_spawn_egg",
            "lich_spawn_egg",
            "nameless_hanged_spawn_egg",
            "wraith_spawn_egg",
            "corrupted_pillager_spawn_egg",
            "corrupted_vindicator_spawn_egg"
    );

    private static final List<String> ATTRIBUTE_ENTITY_IDS = List.of(
            "skeleton_creeper",
            "acolyte",
            "ghoul",
            "reaper",
            "nightmare",
            "revenant",
            "wraith",
            "corrupted_pillager",
            "corrupted_vindicator",
            "falling_corpse",
            "ghouling",
            "lich",
            "nameless_hanged"
    );

    private static final List<String> SPAWN_PLACEMENT_ENTITY_IDS = List.of(
            "skeleton_creeper",
            "ghoul",
            "acolyte",
            "reaper",
            "nightmare",
            "revenant",
            "wraith",
            "corrupted_pillager",
            "corrupted_vindicator",
            "lich",
            "falling_corpse"
    );

    private static final Map<String, String> SPAWN_EGG_ENTITY_IDS = Map.ofEntries(
            Map.entry("skeleton_creeper_spawn_egg", "skeleton_creeper"),
            Map.entry("acolyte_spawn_egg", "acolyte"),
            Map.entry("ghoul_spawn_egg", "ghoul"),
            Map.entry("reaper_spawn_egg", "reaper"),
            Map.entry("revenant_spawn_egg", "revenant"),
            Map.entry("nightmare_spawn_egg", "nightmare"),
            Map.entry("lich_spawn_egg", "lich"),
            Map.entry("nameless_hanged_spawn_egg", "nameless_hanged"),
            Map.entry("wraith_spawn_egg", "wraith"),
            Map.entry("corrupted_pillager_spawn_egg", "corrupted_pillager"),
            Map.entry("corrupted_vindicator_spawn_egg", "corrupted_vindicator")
    );

    private static final Map<String, EntityType<?>> ENTITIES = new LinkedHashMap<>();
    private static boolean attributesRegistered;
    private static boolean spawnPlacementsRegistered;

    public static EntityType<SkeletonCreeper> SKELETON_CREEPER;
    public static EntityType<AcolyteEntity> ACOLYTE;
    public static EntityType<ReaperEntity> REAPER;
    public static EntityType<GhoulEntity> GHOUL;
    public static EntityType<NightmareEntity> NIGHTMARE;
    public static EntityType<RevenantEntity> REVENANT;
    public static EntityType<FallingCorpse> FALLING_CORPSE;
    public static EntityType<LichEntity> LICH;
    public static EntityType<WraithEntity> WRAITH;
    public static EntityType<CorruptedPillager> CORRUPTED_PILLAGER;
    public static EntityType<CorruptedVindicator> CORRUPTED_VINDICATOR;
    public static EntityType<GhoulingEntity> GHOULING;
    public static EntityType<SkullEntity> SKULL;
    public static EntityType<NamelessHangedEntity> NAMELESS_HANGED;

    public static void register() {
        if (!ENTITIES.isEmpty()) {
            return;
        }

        TGFabricBlocks.register();
        SKELETON_CREEPER = register("skeleton_creeper", EntityType.Builder.of(SkeletonCreeper::new, MobCategory.MONSTER).sized(0.6F, 1.7F));
        ACOLYTE = register("acolyte", EntityType.Builder.of(AcolyteEntity::new, MobCategory.MONSTER).sized(0.6F, 1.9F));
        REAPER = register("reaper", EntityType.Builder.of(ReaperEntity::new, MobCategory.MONSTER).sized(0.5F, 1.4F));
        GHOUL = register("ghoul", EntityType.Builder.of(GhoulEntity::new, MobCategory.MONSTER).sized(0.8F, 2.1F));
        NIGHTMARE = register("nightmare", EntityType.Builder.of(NightmareEntity::new, MobCategory.MONSTER).sized(0.6F, 2.6F));
        REVENANT = register("revenant", EntityType.Builder.of(RevenantEntity::new, MobCategory.MONSTER).sized(0.6F, 1.9F));
        FALLING_CORPSE = register("falling_corpse", EntityType.Builder.of(FallingCorpse::new, MobCategory.MONSTER).sized(0.4F, 0.5F));
        LICH = register("lich", EntityType.Builder.of(LichEntity::new, MobCategory.MONSTER).sized(0.9F, 4.0F));
        WRAITH = register("wraith", EntityType.Builder.of(WraithEntity::new, MobCategory.MONSTER).sized(0.6F, 1.8F));
        CORRUPTED_PILLAGER = register("corrupted_pillager", EntityType.Builder.of(CorruptedPillager::new, MobCategory.MONSTER).sized(0.6F, 1.9F));
        CORRUPTED_VINDICATOR = register("corrupted_vindicator", EntityType.Builder.of(CorruptedVindicator::new, MobCategory.MONSTER).sized(0.6F, 1.9F));
        GHOULING = register("ghouling", EntityType.Builder.of(GhoulingEntity::new, MobCategory.CREATURE).sized(0.7F, 2.0F));
        SKULL = register("skull", EntityType.Builder.<SkullEntity>of(SkullEntity::new, MobCategory.MISC).clientTrackingRange(4).updateInterval(10).sized(0.25F, 0.25F));
        NAMELESS_HANGED = register("nameless_hanged", EntityType.Builder.of(NamelessHangedEntity::new, MobCategory.CREATURE).sized(0.8F, 2.5F));

        TheGraveyardFabric.LOGGER.info("Registered {} Graveyard Fabric entity types.", ENTITIES.size());
    }

    public static void registerAttributes() {
        if (attributesRegistered) {
            return;
        }

        register();
        FabricDefaultAttributeRegistry.register(SKELETON_CREEPER, SkeletonCreeper.createAttributes());
        FabricDefaultAttributeRegistry.register(ACOLYTE, AcolyteEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(GHOUL, GhoulEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(REAPER, ReaperEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(NIGHTMARE, NightmareEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(REVENANT, RevenantEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(WRAITH, WraithEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(CORRUPTED_PILLAGER, CorruptedPillager.createAttributes());
        FabricDefaultAttributeRegistry.register(CORRUPTED_VINDICATOR, CorruptedVindicator.createAttributes());
        FabricDefaultAttributeRegistry.register(FALLING_CORPSE, FallingCorpse.createAttributes());
        FabricDefaultAttributeRegistry.register(GHOULING, GhoulingEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(LICH, LichEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(NAMELESS_HANGED, NamelessHangedEntity.createAttributes());
        attributesRegistered = true;
    }

    public static void registerSpawnPlacements() {
        if (spawnPlacementsRegistered) {
            return;
        }

        register();
        registerSpawnPlacement(SKELETON_CREEPER, "skeleton_creeper", Monster::checkMonsterSpawnRules);
        registerSpawnPlacement(GHOUL, "ghoul", Monster::checkMonsterSpawnRules);
        registerSpawnPlacement(ACOLYTE, "acolyte", Monster::checkAnyLightMonsterSpawnRules);
        registerSpawnPlacement(REAPER, "reaper", Monster::checkMonsterSpawnRules);
        registerSpawnPlacement(NIGHTMARE, "nightmare", Monster::checkMonsterSpawnRules);
        registerSpawnPlacement(REVENANT, "revenant", Monster::checkMonsterSpawnRules);
        registerSpawnPlacement(WRAITH, "wraith", Monster::checkMonsterSpawnRules);
        registerSpawnPlacement(CORRUPTED_PILLAGER, "corrupted_pillager", Monster::checkMonsterSpawnRules);
        registerSpawnPlacement(CORRUPTED_VINDICATOR, "corrupted_vindicator", Monster::checkMonsterSpawnRules);
        registerSpawnPlacement(LICH, "lich", Monster::checkMonsterSpawnRules);
        registerSpawnPlacement(FALLING_CORPSE, "falling_corpse", Monster::checkMonsterSpawnRules);
        spawnPlacementsRegistered = true;
    }

    @SuppressWarnings("unchecked")
    public static <T extends Entity> EntityType<T> get(String path) {
        register();
        return (EntityType<T>) ENTITIES.get(path);
    }

    public static String spawnEggEntityId(String itemId) {
        return SPAWN_EGG_ENTITY_IDS.get(itemId);
    }

    public static List<String> attributeEntityIds() {
        return ATTRIBUTE_ENTITY_IDS;
    }

    public static List<String> spawnPlacementEntityIds() {
        return SPAWN_PLACEMENT_ENTITY_IDS;
    }

    private static <T extends Entity> EntityType<T> register(String path, EntityType.Builder<T> builder) {
        EntityType<T> entityType = ((FabricEntityType.Builder<T>) builder).build();
        EntityType<T> registered = Registry.register(BuiltInRegistries.ENTITY_TYPE, id(path), entityType);
        ENTITIES.put(path, registered);
        return registered;
    }

    private static <T extends Mob> void registerSpawnPlacement(EntityType<T> type, String id, SpawnPlacements.SpawnPredicate<T> predicate) {
        try {
            Method register = findSpawnPlacementRegister();
            register.setAccessible(true);
            TheGraveyardFabric.LOGGER.debug("Registering Graveyard Fabric spawn placement '{}:{}'", TheGraveyardFabric.MOD_ID, id);
            register.invoke(null, type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, predicate);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to register spawn placement for graveyard:" + id, exception);
        }
    }

    private static Method findSpawnPlacementRegister() throws NoSuchMethodException {
        for (Method method : SpawnPlacements.class.getDeclaredMethods()) {
            Class<?>[] parameters = method.getParameterTypes();
            if (parameters.length == 4
                    && EntityType.class.isAssignableFrom(parameters[0])
                    && SpawnPlacementType.class.isAssignableFrom(parameters[1])
                    && Heightmap.Types.class.isAssignableFrom(parameters[2])
                    && SpawnPlacements.SpawnPredicate.class.isAssignableFrom(parameters[3])) {
                return method;
            }
        }

        throw new NoSuchMethodException("SpawnPlacements register method");
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(TheGraveyardFabric.MOD_ID, path);
    }

    private TGFabricEntities() {
    }
}
