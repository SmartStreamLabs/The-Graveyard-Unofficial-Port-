package com.finallion.graveyard.fabric.registry;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TGFabricBlockEntitiesTest {
    @Test
    void preservesOriginalBlockEntityIdsAndBlockFamilies() throws Exception {
        Class<?> registryClass = Class.forName("com.finallion.graveyard.fabric.registry.TGFabricBlockEntities");
        Field idsField = registryClass.getDeclaredField("BLOCK_ENTITY_IDS");
        Method blocksFor = registryClass.getDeclaredMethod("blockIdsFor", String.class);

        @SuppressWarnings("unchecked")
        List<String> ids = (List<String>) idsField.get(null);

        assertEquals(List.of(
                "ossuary_block_entity",
                "gravestone_block_entity",
                "urn_block_entity",
                "sarcophagus_block_entity",
                "brazier_block_entity"
        ), ids);

        @SuppressWarnings("unchecked")
        List<String> coffinBlocks = (List<String>) blocksFor.invoke(null, "sarcophagus_block_entity");
        assertEquals(12, coffinBlocks.size());
        assertTrue(coffinBlocks.contains("sarcophagus"));
        assertTrue(coffinBlocks.contains("oak_coffin"));
        assertTrue(coffinBlocks.contains("cherry_coffin"));

        @SuppressWarnings("unchecked")
        List<String> urnBlocks = (List<String>) blocksFor.invoke(null, "urn_block_entity");
        assertEquals(32, urnBlocks.size());
        assertTrue(urnBlocks.contains("black_urn"));
        assertTrue(urnBlocks.contains("small_white_urn"));

        @SuppressWarnings("unchecked")
        List<String> gravestoneBlocks = (List<String>) blocksFor.invoke(null, "gravestone_block_entity");
        assertEquals(13, gravestoneBlocks.size());
        assertTrue(gravestoneBlocks.contains("gravestone"));
        assertTrue(gravestoneBlocks.contains("gilded_blackstone_gravestone"));

        @SuppressWarnings("unchecked")
        List<String> brazierBlocks = (List<String>) blocksFor.invoke(null, "brazier_block_entity");
        assertEquals(List.of("soul_fire_brazier", "fire_brazier"), brazierBlocks);

        @SuppressWarnings("unchecked")
        List<String> ossuaryBlocks = (List<String>) blocksFor.invoke(null, "ossuary_block_entity");
        assertEquals(List.of("ossuary"), ossuaryBlocks);
    }
}
