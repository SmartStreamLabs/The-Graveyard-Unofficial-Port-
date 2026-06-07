package com.finallion.graveyard.fabric.worldgen;

import com.finallion.graveyard.fabric.TheGraveyardFabric;
import com.finallion.graveyard.fabric.registry.TGFabricEntities;
import com.finallion.graveyard.init.TGConfiguredStructureFeatures;
import com.finallion.graveyard.init.TGProcessors;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;

import java.util.List;

public final class TGFabricWorldgen {
    public static final List<String> STRUCTURE_IDS = List.of(
            "altar",
            "crypt",
            "dead_tree",
            "giant_mushroom",
            "haunted_house",
            "large_graveyard",
            "lich_prison",
            "medium_graveyard",
            "memorial_tree",
            "mushroom_grave",
            "ruins",
            "small_desert_grave",
            "small_desert_graveyard",
            "small_grave",
            "small_graveyard",
            "small_mountain_grave",
            "small_savanna_grave"
    );

    public static final List<String> STRUCTURE_SET_IDS = List.of(
            "altar_structure",
            "crypt_structure",
            "dead_tree_structure",
            "giant_mushroom_structure",
            "haunted_house_structure",
            "large_graveyard_structure",
            "lich_prison_structure",
            "medium_graveyard_structure",
            "memorial_tree_structure",
            "mushroom_grave_structure",
            "ruins_structure",
            "small_desert_graveyard_structure",
            "small_desert_grave_structure",
            "small_graveyard_structure",
            "small_grave_structure",
            "small_mountain_grave_structure",
            "small_savanna_grave_structure"
    );

    public static final List<String> TEMPLATE_POOL_IDS = List.of(
            "altar/start_pool",
            "crypt/corridor_pool",
            "crypt/start_pool",
            "dead_tree/start_pool",
            "giant_mushroom/brown_cap",
            "giant_mushroom/red_cap",
            "giant_mushroom/start_pool",
            "haunted_house/downstairs_pool",
            "haunted_house/start_pool",
            "large_walled_graveyard/branch_pool",
            "large_walled_graveyard/crypt_pool",
            "large_walled_graveyard/feature_pool",
            "large_walled_graveyard/small_crypt_pool",
            "large_walled_graveyard/start_pool",
            "large_walled_graveyard/street_pool",
            "lich_prison/start_pool",
            "medium_graveyard/start_pool",
            "memorial_tree/start_pool",
            "mushroom_grave/start_pool",
            "ruins/start_pool",
            "small_desert_grave/start_pool",
            "small_desert_graveyard/start_pool",
            "small_grave/start_pool",
            "small_graveyard/start_pool",
            "small_mountain_grave/start_pool",
            "small_savanna_grave/start_pool"
    );

    public static final List<String> PROCESSOR_LIST_IDS = List.of(
            "switch_spawner_processor_list",
            "waterlogged_crypt_processor_list",
            "waterlogged_processor_list"
    );

    private static final List<SpawnModifier> SPAWN_MODIFIERS = List.of(
            new SpawnModifier("add_ghoul_spawns", "ghoul_spawns", "ghoul", 25, 2, 5),
            new SpawnModifier("add_nightmare_spawns", "nightmare_spawns", "nightmare", 7, 1, 1),
            new SpawnModifier("add_reaper_spawns", "reaper_spawns", "reaper", 10, 2, 3),
            new SpawnModifier("add_revenant_spawns", "revenant_spawns", "revenant", 25, 3, 5),
            new SpawnModifier("add_skeleton_creeper_spawns", "skeleton_creeper_spawns", "skeleton_creeper", 20, 1, 4)
    );

    private static boolean biomeModificationsRegistered;

    public static void register() {
        TGConfiguredStructureFeatures.register();
        TGProcessors.register();
        registerBiomeModifications();
        TheGraveyardFabric.LOGGER.info("Registered Graveyard Fabric worldgen bridge with {} structure types, {} template pools and {} spawn modifiers.",
                STRUCTURE_IDS.size(), TEMPLATE_POOL_IDS.size(), SPAWN_MODIFIERS.size());
    }

    public static void registerBiomeModifications() {
        if (biomeModificationsRegistered) {
            return;
        }

        TGFabricEntities.register();
        for (SpawnModifier modifier : SPAWN_MODIFIERS) {
            EntityType<?> entityType = TGFabricEntities.get(modifier.entityId());
            BiomeModifications.addSpawn(
                    BiomeSelectors.tag(biomeTag(modifier.biomeTag())),
                    MobCategory.MONSTER,
                    entityType,
                    modifier.weight(),
                    modifier.minCount(),
                    modifier.maxCount());
            TheGraveyardFabric.LOGGER.debug("Registered Graveyard Fabric biome spawn modifier '{}' for '{}:{}' in '#graveyard:{}'",
                    modifier.id(), TheGraveyardFabric.MOD_ID, modifier.entityId(), modifier.biomeTag());
        }
        biomeModificationsRegistered = true;
    }

    public static List<String> spawnModifierIds() {
        return SPAWN_MODIFIERS.stream().map(SpawnModifier::id).toList();
    }

    public static List<String> spawnModifierEntityIds() {
        return SPAWN_MODIFIERS.stream().map(SpawnModifier::entityId).toList();
    }

    public static List<Integer> spawnModifierWeights() {
        return SPAWN_MODIFIERS.stream().map(SpawnModifier::weight).toList();
    }

    public static List<Integer> spawnModifierMinCounts() {
        return SPAWN_MODIFIERS.stream().map(SpawnModifier::minCount).toList();
    }

    public static List<Integer> spawnModifierMaxCounts() {
        return SPAWN_MODIFIERS.stream().map(SpawnModifier::maxCount).toList();
    }

    private static TagKey<Biome> biomeTag(String path) {
        return TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(TheGraveyardFabric.MOD_ID, path));
    }

    private record SpawnModifier(String id, String biomeTag, String entityId, int weight, int minCount, int maxCount) {
    }

    private TGFabricWorldgen() {
    }
}
