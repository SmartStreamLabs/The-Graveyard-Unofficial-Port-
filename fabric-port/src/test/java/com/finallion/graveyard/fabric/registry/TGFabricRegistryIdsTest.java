package com.finallion.graveyard.fabric.registry;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TGFabricRegistryIdsTest {
    @Test
    void blockAndItemIdCountsMatchOriginalRegistries() {
        assertEquals(107, TGFabricRegistryIds.BLOCK_IDS.size());
        assertEquals(152, TGFabricRegistryIds.ITEM_IDS.size());
    }

    @Test
    void coreStepTwoIdsArePreserved() {
        assertTrue(TGFabricRegistryIds.BLOCK_IDS.contains("oak_coffin"));
        assertTrue(TGFabricRegistryIds.BLOCK_IDS.contains("gravestone"));
        assertTrue(TGFabricRegistryIds.BLOCK_IDS.contains("dark_iron_door"));
        assertTrue(TGFabricRegistryIds.ITEM_IDS.contains("incarnated_evil_music_disc"));
        assertTrue(TGFabricRegistryIds.ITEM_IDS.contains("skeleton_creeper_spawn_egg"));
        assertTrue(TGFabricRegistryIds.ITEM_IDS.contains("vial_of_blood"));
    }
}
