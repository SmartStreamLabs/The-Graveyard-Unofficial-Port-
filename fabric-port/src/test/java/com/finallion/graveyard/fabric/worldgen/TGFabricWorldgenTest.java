package com.finallion.graveyard.fabric.worldgen;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TGFabricWorldgenTest {
    @Test
    void preservesDatapackStructureAndPoolIds() throws Exception {
        Class<?> worldgenClass = Class.forName("com.finallion.graveyard.fabric.worldgen.TGFabricWorldgen");
        Field structureIdsField = worldgenClass.getDeclaredField("STRUCTURE_IDS");
        Field structureSetIdsField = worldgenClass.getDeclaredField("STRUCTURE_SET_IDS");
        Field templatePoolIdsField = worldgenClass.getDeclaredField("TEMPLATE_POOL_IDS");
        Field processorListIdsField = worldgenClass.getDeclaredField("PROCESSOR_LIST_IDS");

        @SuppressWarnings("unchecked")
        List<String> structureIds = (List<String>) structureIdsField.get(null);
        assertEquals(List.of(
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
        ), structureIds);

        @SuppressWarnings("unchecked")
        List<String> structureSetIds = (List<String>) structureSetIdsField.get(null);
        assertEquals(List.of(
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
        ), structureSetIds);

        @SuppressWarnings("unchecked")
        List<String> templatePoolIds = (List<String>) templatePoolIdsField.get(null);
        assertEquals(26, templatePoolIds.size());
        assertEquals("altar/start_pool", templatePoolIds.getFirst());
        assertEquals("small_savanna_grave/start_pool", templatePoolIds.getLast());

        @SuppressWarnings("unchecked")
        List<String> processorListIds = (List<String>) processorListIdsField.get(null);
        assertEquals(List.of(
                "switch_spawner_processor_list",
                "waterlogged_crypt_processor_list",
                "waterlogged_processor_list"
        ), processorListIds);
    }

    @Test
    void preservesNeoForgeSpawnBiomeModifierValuesForFabric() throws Exception {
        Class<?> worldgenClass = Class.forName("com.finallion.graveyard.fabric.worldgen.TGFabricWorldgen");
        Method spawnModifierIds = worldgenClass.getDeclaredMethod("spawnModifierIds");
        Method spawnModifierEntityIds = worldgenClass.getDeclaredMethod("spawnModifierEntityIds");
        Method spawnModifierWeights = worldgenClass.getDeclaredMethod("spawnModifierWeights");
        Method spawnModifierMinCounts = worldgenClass.getDeclaredMethod("spawnModifierMinCounts");
        Method spawnModifierMaxCounts = worldgenClass.getDeclaredMethod("spawnModifierMaxCounts");

        @SuppressWarnings("unchecked")
        List<String> ids = (List<String>) spawnModifierIds.invoke(null);
        assertEquals(List.of(
                "add_ghoul_spawns",
                "add_nightmare_spawns",
                "add_reaper_spawns",
                "add_revenant_spawns",
                "add_skeleton_creeper_spawns"
        ), ids);

        @SuppressWarnings("unchecked")
        List<String> entityIds = (List<String>) spawnModifierEntityIds.invoke(null);
        assertEquals(List.of(
                "ghoul",
                "nightmare",
                "reaper",
                "revenant",
                "skeleton_creeper"
        ), entityIds);

        @SuppressWarnings("unchecked")
        List<Integer> weights = (List<Integer>) spawnModifierWeights.invoke(null);
        assertEquals(List.of(25, 7, 10, 25, 20), weights);

        @SuppressWarnings("unchecked")
        List<Integer> minCounts = (List<Integer>) spawnModifierMinCounts.invoke(null);
        assertEquals(List.of(2, 1, 2, 3, 1), minCounts);

        @SuppressWarnings("unchecked")
        List<Integer> maxCounts = (List<Integer>) spawnModifierMaxCounts.invoke(null);
        assertEquals(List.of(5, 1, 3, 5, 4), maxCounts);
    }

    @Test
    void processedFabricResourcesUseModernStructurePathAndNoLoaderSpecificBiomeModifiers() {
        Path graveyardData = Path.of("build", "resources", "main", "data", "graveyard");

        assertTrue(Files.exists(graveyardData.resolve(Path.of("structure", "small_grave", "small_grave_01.nbt"))));
        assertFalse(Files.exists(graveyardData.resolve("structures")));
        assertFalse(Files.exists(graveyardData.resolve(Path.of("forge", "biome_modifier"))));
        assertFalse(Files.exists(graveyardData.resolve(Path.of("neoforge", "biome_modifier"))));
    }
}
