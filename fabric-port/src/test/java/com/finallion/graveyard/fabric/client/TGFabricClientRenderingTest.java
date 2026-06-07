package com.finallion.graveyard.fabric.client;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TGFabricClientRenderingTest {
    @Test
    void preservesOriginalClientRendererRegistrationTargets() throws Exception {
        Class<?> clientClass = Class.forName("com.finallion.graveyard.fabric.client.TheGraveyardFabricClient");
        Field entityRendererIdsField = clientClass.getDeclaredField("ENTITY_RENDERER_IDS");
        Field blockEntityRendererIdsField = clientClass.getDeclaredField("BLOCK_ENTITY_RENDERER_IDS");
        Field particleIdsField = clientClass.getDeclaredField("PARTICLE_IDS");

        @SuppressWarnings("unchecked")
        List<String> entityRendererIds = (List<String>) entityRendererIdsField.get(null);
        assertEquals(List.of(
                "skeleton_creeper",
                "acolyte",
                "ghoul",
                "reaper",
                "revenant",
                "nightmare",
                "corrupted_pillager",
                "corrupted_vindicator",
                "wraith",
                "lich",
                "falling_corpse",
                "skull",
                "ghouling",
                "nameless_hanged"
        ), entityRendererIds);

        @SuppressWarnings("unchecked")
        List<String> blockEntityRendererIds = (List<String>) blockEntityRendererIdsField.get(null);
        assertEquals(List.of(
                "sarcophagus_block_entity",
                "brazier_block_entity"
        ), blockEntityRendererIds);

        @SuppressWarnings("unchecked")
        List<String> particleIds = (List<String>) particleIdsField.get(null);
        assertEquals(List.of(
                "graveyard_fog_particle",
                "graveyard_soul_particle",
                "graveyard_hand_particle",
                "graveyard_left_hand_particle",
                "graveyard_soul_beam_particle"
        ), particleIds);
    }
}
