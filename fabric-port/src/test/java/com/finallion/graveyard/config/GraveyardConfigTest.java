package com.finallion.graveyard.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GraveyardConfigTest {
    @TempDir
    Path tempDir;

    @Test
    void missingCommonConfigCreatesFileWithDefaults() throws IOException {
        GraveyardConfig.LoadResult result = GraveyardConfig.load(tempDir);

        Path configFile = tempDir.resolve(GraveyardConfig.COMMON_CONFIG_FILE);
        assertEquals(configFile, result.path());
        assertTrue(Files.exists(configFile));
        assertTrue(result.warnings().isEmpty());
        assertTrue(GraveyardConfig.COMMON.canGenerateHauntedHouse.get());
        assertTrue(GraveyardConfig.COMMON.enableBossMusic.get());

        String file = Files.readString(configFile);
        assertTrue(file.contains("\"hauntedHouse.generate\" = true"));
        assertTrue(file.contains("\"bossMusic.enableBossMusic\" = true"));
        assertTrue(file.contains("\"corruptedChampion.isBloodCollectableEntity\" = [\"entity.minecraft.villager\"]"));
    }

    @Test
    void outdatedCommonConfigKeepsKnownValuesAndWritesMissingDefaults() throws IOException {
        Path configFile = tempDir.resolve(GraveyardConfig.COMMON_CONFIG_FILE);
        Files.writeString(configFile, """
                ["The Graveyard - Structures Config"]
                "hauntedHouse.generate" = false
                """);

        GraveyardConfig.LoadResult result = GraveyardConfig.load(tempDir);

        assertTrue(result.warnings().isEmpty());
        assertFalse(GraveyardConfig.COMMON.canGenerateHauntedHouse.get());
        assertTrue(GraveyardConfig.COMMON.canGenerateCrypt.get());

        String file = Files.readString(configFile);
        assertTrue(file.contains("\"hauntedHouse.generate\" = false"));
        assertTrue(file.contains("\"crypt.generate\" = true"));
        assertTrue(file.contains("\"ghoul.weight\" = 25"));
    }

    @Test
    void invalidCommonConfigValuesFallBackToDefaultsAndReportWarnings() throws IOException {
        Path configFile = tempDir.resolve(GraveyardConfig.COMMON_CONFIG_FILE);
        Files.writeString(configFile, """
                "ghoul.canBurnInSunlight" = "definitely"
                "ghoul.weight" = 9001
                "corruptedChampion.healthInCastingPhase" = -5.0
                "corruptedChampion.isBloodCollectableEntity" = [1, "minecraft:zombie"]
                """);

        GraveyardConfig.LoadResult result = GraveyardConfig.load(tempDir);

        assertTrue(GraveyardConfig.COMMON.ghoulCanBurnInSunlight.get());
        assertEquals(25, GraveyardConfig.COMMON.weightGhoul.get());
        assertEquals(400.0D, GraveyardConfig.COMMON.healthInCastingPhase.get());
        assertEquals(List.of("entity.minecraft.villager"), GraveyardConfig.COMMON.isBloodCollectableEntity.get());

        assertEquals(4, result.warnings().size());
        assertTrue(result.warnings().stream().anyMatch(warning -> warning.contains("ghoul.canBurnInSunlight")));
        assertTrue(result.warnings().stream().anyMatch(warning -> warning.contains("ghoul.weight")));
        assertTrue(result.warnings().stream().anyMatch(warning -> warning.contains("corruptedChampion.healthInCastingPhase")));
        assertTrue(result.warnings().stream().anyMatch(warning -> warning.contains("corruptedChampion.isBloodCollectableEntity")));
    }
}
