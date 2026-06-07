package com.finallion.graveyard.fabric.registry;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TGFabricEntitiesTest {
    @Test
    void preservesOriginalEntityIdsSpawnEggsAttributesAndSpawnPlacements() throws Exception {
        Class<?> registryClass = Class.forName("com.finallion.graveyard.fabric.registry.TGFabricEntities");
        Field entityIdsField = registryClass.getDeclaredField("ENTITY_IDS");
        Field spawnEggIdsField = registryClass.getDeclaredField("SPAWN_EGG_IDS");
        Method attributeIds = registryClass.getDeclaredMethod("attributeEntityIds");
        Method spawnPlacementIds = registryClass.getDeclaredMethod("spawnPlacementEntityIds");

        @SuppressWarnings("unchecked")
        List<String> entityIds = (List<String>) entityIdsField.get(null);
        assertEquals(List.of(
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
        ), entityIds);

        @SuppressWarnings("unchecked")
        List<String> spawnEggIds = (List<String>) spawnEggIdsField.get(null);
        assertEquals(List.of(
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
        ), spawnEggIds);

        @SuppressWarnings("unchecked")
        List<String> attributes = (List<String>) attributeIds.invoke(null);
        assertEquals(13, attributes.size());
        assertTrue(attributes.contains("skeleton_creeper"));
        assertTrue(attributes.contains("ghouling"));
        assertTrue(attributes.contains("nameless_hanged"));

        @SuppressWarnings("unchecked")
        List<String> spawnPlacements = (List<String>) spawnPlacementIds.invoke(null);
        assertEquals(List.of(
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
        ), spawnPlacements);
    }
}
