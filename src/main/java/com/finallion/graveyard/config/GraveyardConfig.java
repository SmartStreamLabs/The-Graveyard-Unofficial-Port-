package com.finallion.graveyard.config;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class GraveyardConfig {
    public static final String COMMON_CONFIG_FILE = "graveyard-common.toml";
    private static final String LEGACY_COMMON_CONFIG_FILE = "graveyard-1.19.x-common.toml";
    private static final Logger LOGGER = LogManager.getLogger();

    public static final ModConfigSpec COMMON_SPEC;
    public static final CommonConfig COMMON;

    static {
        final Pair<CommonConfig, ModConfigSpec> commonSpecPair = new ModConfigSpec.Builder().configure(CommonConfig::new);
        COMMON_SPEC = commonSpecPair.getRight();
        COMMON = commonSpecPair.getLeft();
    }

    public static void register(ModContainer modContainer) {
        migrateLegacyCommonConfig();
        modContainer.registerConfig(ModConfig.Type.COMMON, COMMON_SPEC, COMMON_CONFIG_FILE);
    }

    public static <T> T getOrDefault(ModConfigSpec.ConfigValue<T> configValue) {
        try {
            return configValue.get();
        } catch (IllegalStateException exception) {
            return configValue.getDefault();
        }
    }

    private static void migrateLegacyCommonConfig() {
        Path configDir = FMLPaths.CONFIGDIR.get();
        Path currentConfig = configDir.resolve(COMMON_CONFIG_FILE);
        Path legacyConfig = configDir.resolve(LEGACY_COMMON_CONFIG_FILE);

        if (Files.exists(currentConfig) || Files.notExists(legacyConfig)) {
            return;
        }

        try {
            Files.createDirectories(configDir);
            Files.copy(legacyConfig, currentConfig);
            LOGGER.info("Copied legacy Graveyard config '{}' to '{}'. Missing or invalid options will be corrected by NeoForge.", LEGACY_COMMON_CONFIG_FILE, COMMON_CONFIG_FILE);
        } catch (IOException exception) {
            LOGGER.warn("Failed to copy legacy Graveyard config '{}'. NeoForge will generate '{}' with default values.", LEGACY_COMMON_CONFIG_FILE, COMMON_CONFIG_FILE, exception);
        }
    }
}
