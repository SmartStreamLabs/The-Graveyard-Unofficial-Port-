package com.finallion.graveyard.config;

import com.finallion.graveyard.TheGraveyard;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class GraveyardConfig {
    public static final String COMMON_CONFIG_FILE = "graveyard-common.toml";
    private static final List<ConfigOption<?>> OPTIONS = new ArrayList<>();

    public static final Common COMMON = new Common();

    public static LoadResult init() {
        return load(FabricLoader.getInstance().getConfigDir());
    }

    public static LoadResult load(Path configDir) {
        Path configFile = configDir.resolve(COMMON_CONFIG_FILE);
        List<String> warnings = new ArrayList<>();

        try {
            Files.createDirectories(configDir);
            Map<String, String> values = Files.exists(configFile) ? readValues(configFile, warnings) : Map.of();
            for (ConfigOption<?> option : OPTIONS) {
                option.load(values, warnings);
            }
            Files.writeString(configFile, writeValues());
        } catch (IOException exception) {
            String warning = "Failed to load Graveyard Fabric config '" + configFile + "'. Using safe defaults.";
            warnings.add(warning);
            TheGraveyard.LOGGER.warn(warning, exception);
            resetToDefaults();
        }

        for (String warning : warnings) {
            TheGraveyard.LOGGER.warn(warning);
        }

        return new LoadResult(configFile, List.copyOf(warnings));
    }

    public static <T> T getOrDefault(ConfigOption<T> option) {
        return option.get();
    }

    private static void resetToDefaults() {
        for (ConfigOption<?> option : OPTIONS) {
            option.reset();
        }
    }

    private static Map<String, String> readValues(Path configFile, List<String> warnings) throws IOException {
        Map<String, String> values = new LinkedHashMap<>();
        List<String> lines = Files.readAllLines(configFile);

        for (int i = 0; i < lines.size(); i++) {
            String line = stripComment(lines.get(i)).trim();
            if (line.isEmpty() || line.startsWith("[") && line.endsWith("]")) {
                continue;
            }

            int split = line.indexOf('=');
            if (split < 0) {
                warnings.add("Invalid Graveyard config line " + (i + 1) + " in '" + COMMON_CONFIG_FILE + "'. Keeping defaults for that line.");
                continue;
            }

            String key = stripQuotes(line.substring(0, split).trim());
            String value = line.substring(split + 1).trim();
            values.put(key, value);
        }

        return values;
    }

    private static String writeValues() {
        StringBuilder builder = new StringBuilder();
        builder.append("# The Graveyard Fabric common config\n");
        builder.append("# Old NeoForge option names are preserved where possible.\n");
        builder.append("# Invalid values are replaced with safe defaults on load.\n\n");

        for (ConfigOption<?> option : OPTIONS) {
            builder.append('"').append(option.key()).append("\" = ").append(option.write()).append('\n');
        }

        return builder.toString();
    }

    private static String stripComment(String line) {
        boolean quoted = false;
        boolean escaped = false;
        for (int i = 0; i < line.length(); i++) {
            char character = line.charAt(i);
            if (escaped) {
                escaped = false;
                continue;
            }
            if (character == '\\') {
                escaped = true;
                continue;
            }
            if (character == '"') {
                quoted = !quoted;
                continue;
            }
            if (character == '#' && !quoted) {
                return line.substring(0, i);
            }
        }
        return line;
    }

    private static String stripQuotes(String value) {
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
            return unescape(value.substring(1, value.length() - 1));
        }
        return value;
    }

    private static String unescape(String value) {
        return value.replace("\\\"", "\"").replace("\\\\", "\\");
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static ConfigOption<Boolean> bool(String key, boolean defaultValue) {
        return register(new ConfigOption<>(key, defaultValue, ValueKind.BOOLEAN, null, null));
    }

    private static ConfigOption<Integer> integer(String key, int defaultValue, int min, int max) {
        return register(new ConfigOption<>(key, defaultValue, ValueKind.INTEGER, min, max));
    }

    private static ConfigOption<Double> number(String key, double defaultValue, double min, double max) {
        return register(new ConfigOption<>(key, defaultValue, ValueKind.DOUBLE, min, max));
    }

    private static ConfigOption<List<String>> stringList(String key, List<String> defaultValue) {
        return register(new ConfigOption<>(key, List.copyOf(defaultValue), ValueKind.STRING_LIST, null, null));
    }

    private static <T> ConfigOption<T> register(ConfigOption<T> option) {
        OPTIONS.add(option);
        return option;
    }

    public record LoadResult(Path path, List<String> warnings) {
    }

    public static final class Common {
        public final ConfigOption<Boolean> canGenerateHauntedHouse = bool("hauntedHouse.generate", true);
        public final ConfigOption<Boolean> canGenerateMediumGraveyard = bool("mediumGraveyard.generate", true);
        public final ConfigOption<Boolean> canGenerateLargeGraveyard = bool("largeGraveyard.generate", true);
        public final ConfigOption<Boolean> canGenerateSmallGrave = bool("smallGrave.generate", true);
        public final ConfigOption<Boolean> canGenerateSmallDesertGrave = bool("smallDesertGrave.generate", true);
        public final ConfigOption<Boolean> canGenerateSmallSavannaGrave = bool("smallSavannaGrave.generate", true);
        public final ConfigOption<Boolean> canGenerateSmallMountainGrave = bool("smallMountainGraveyard.generate", true);
        public final ConfigOption<Boolean> canGenerateSmallGraveyard = bool("smallGraveyard.generate", true);
        public final ConfigOption<Boolean> canGenerateSmallDesertGraveyard = bool("smallDesertGraveyard.generate", true);
        public final ConfigOption<Boolean> canGenerateMushroomGrave = bool("mushroomGrave.generate", true);
        public final ConfigOption<Boolean> canGenerateMemorialTree = bool("memorialTree.generate", true);
        public final ConfigOption<Boolean> canGenerateAltar = bool("altar.generate", true);
        public final ConfigOption<Boolean> canGenerateCrypt = bool("crypt.generate", true);
        public final ConfigOption<Boolean> canGenerateGiantMushroom = bool("giantMushroom.generate", true);
        public final ConfigOption<Boolean> canGenerateLichPrison = bool("lichPrison.generate", true);
        public final ConfigOption<Boolean> canGenerateRuins = bool("ruins.generate", true);
        public final ConfigOption<Boolean> canGenerateDeadTree = bool("deadTree.generate", true);

        public final ConfigOption<Boolean> enableGhoul = bool("ghoul.enabled", true);
        public final ConfigOption<Integer> weightGhoul = integer("ghoul.weight", 25, 0, 100);
        public final ConfigOption<Integer> minGroupSizeGhoul = integer("ghoul.minGroupSizeGhoul", 2, 1, 100);
        public final ConfigOption<Integer> maxGroupSizeGhoul = integer("ghoul.maxGroupSizeGhoul", 5, 1, 100);
        public final ConfigOption<Boolean> ghoulCanBurnInSunlight = bool("ghoul.canBurnInSunlight", true);
        public final ConfigOption<Boolean> ghoulCanBeWithered = bool("ghoul.canBeWithered", true);

        public final ConfigOption<Boolean> enableRevenant = bool("revenant.enabled", true);
        public final ConfigOption<Integer> weightRevenant = integer("revenant.weight", 25, 0, 100);
        public final ConfigOption<Integer> minGroupSizeRevenant = integer("revenant.minGroupSizeRevenant", 5, 1, 100);
        public final ConfigOption<Integer> maxGroupSizeRevenant = integer("revenant.maxGroupSizeRevenant", 8, 1, 100);
        public final ConfigOption<Boolean> revenantCanBurnInSunlight = bool("revenant.canBurnInSunlight", true);
        public final ConfigOption<Boolean> revenantCanBeWithered = bool("revenant.canBeWithered", true);

        public final ConfigOption<Boolean> enableReaper = bool("reaper.enabled", true);
        public final ConfigOption<Integer> weightReaper = integer("reaper.weight", 10, 0, 100);
        public final ConfigOption<Integer> minGroupSizeReaper = integer("reaper.minGroupSizeReaper", 2, 1, 100);
        public final ConfigOption<Integer> maxGroupSizeReaper = integer("reaper.maxGroupSizeGhoul", 3, 1, 100);
        public final ConfigOption<Boolean> reaperCanBurnInSunlight = bool("reaper.canBurnInSunlight", true);
        public final ConfigOption<Boolean> reaperCanBeWithered = bool("reaper.canBeWithered", true);

        public final ConfigOption<Boolean> enableNightmare = bool("nightmare.enabled", true);
        public final ConfigOption<Integer> weightNightmare = integer("nightmare.weight", 10, 0, 100);
        public final ConfigOption<Integer> minGroupSizeNightmare = integer("nightmare.minGroupSizeNightmare", 1, 1, 100);
        public final ConfigOption<Integer> maxGroupSizeNightmare = integer("nightmare.maxGroupSizeNightmare", 1, 1, 100);
        public final ConfigOption<Boolean> nightmareCanBurnInSunlight = bool("nightmare.canBurnInSunlight", false);
        public final ConfigOption<Boolean> nightmareCanBeWithered = bool("nightmare.canBeWithered", false);

        public final ConfigOption<Boolean> enableSkeletonCreeper = bool("skeleton_creeper.enabled", true);
        public final ConfigOption<Integer> weightSkeletonCreeper = integer("skeleton_creeper.weight", 25, 0, 100);
        public final ConfigOption<Integer> minGroupSizeSkeletonCreeper = integer("skeleton_creeper.minGroupSizeSkeletonCreeper", 1, 1, 100);
        public final ConfigOption<Integer> maxGroupSizeSkeletonCreeper = integer("skeleton_creeper.maxGroupSizeSkeletonCreeper", 4, 1, 100);
        public final ConfigOption<Boolean> skeletonCreeperCanBurnInSunlight = bool("skeleton_creeper.canBurnInSunlight", true);
        public final ConfigOption<Boolean> skeletonCreeperCanBeWithered = bool("skeleton_creeper.canBeWithered", true);

        public final ConfigOption<Boolean> enableAcolyte = bool("acolyte.enabled", false);
        public final ConfigOption<Boolean> acolyteCanBurnInSunlight = bool("acolyte.canBurnInSunlight", false);
        public final ConfigOption<Boolean> acolyteCanBeWithered = bool("acolyte.canBeWithered", true);

        public final ConfigOption<Boolean> enableWraith = bool("wraith.enabled", false);
        public final ConfigOption<Boolean> wraithCanBurnInSunlight = bool("wraith.canBurnInSunlight", true);
        public final ConfigOption<Boolean> wraithCanBeWithered = bool("wraith.canBeWithered", false);

        public final ConfigOption<Boolean> enableCorruptedPillager = bool("corruptedPillager.enabled", false);
        public final ConfigOption<Boolean> corruptedPillagerCanBurnInSunlight = bool("corruptedPillager.canBurnInSunlight", true);
        public final ConfigOption<Boolean> corruptedPillagerCanBeWithered = bool("corruptedPillager.canBeWithered", true);

        public final ConfigOption<Boolean> enableCorruptedVindicator = bool("corruptedVindicator.enabled", false);
        public final ConfigOption<Boolean> corruptedVindicatorCanBurnInSunlight = bool("corruptedVindicator.canBurnInSunlight", true);
        public final ConfigOption<Boolean> corruptedVindicatorCanBeWithered = bool("corruptedVindicator.canBeWithered", true);

        public final ConfigOption<Double> healthInCastingPhase = number("corruptedChampion.healthInCastingPhase", 400.0D, 1.0D, 1024.0D);
        public final ConfigOption<Double> healthInHuntingPhase = number("corruptedChampion.healthInHuntingPhase", 200.0D, 1.0D, 1024.0D);
        public final ConfigOption<Double> damageCastingPhase = number("corruptedChampion.damageCastingPhase", 30.0D, 1.0D, 2048.0D);
        public final ConfigOption<Double> damageHuntingPhaseAddition = number("corruptedChampion.damageHuntingPhaseAddition", 40.0D, 1.0D, 2048.0D);
        public final ConfigOption<Double> armor = number("corruptedChampion.armor", 18.0D, 0.0D, 30.0D);
        public final ConfigOption<Double> armorToughness = number("corruptedChampion.armorToughness", 14.0D, 0.0D, 20.0D);
        public final ConfigOption<Double> speedInHuntPhase = number("corruptedChampion.speedInHuntPhase", 0.15D, 0.0D, 1024.0D);
        public final ConfigOption<Integer> durationHuntingPhase = integer("corruptedChampion.durationHuntingPhase", 800, 0, 100000);
        public final ConfigOption<Integer> durationFallingCorpseSpell = integer("corruptedChampion.durationFallingCorpseSpell", 400, 0, 100000);
        public final ConfigOption<Integer> durationHealingSpell = integer("corruptedChampion.durationHealingSpell", 700, 0, 100000);
        public final ConfigOption<Integer> durationLevitationSpell = integer("corruptedChampion.durationLevitationSpell", 150, 0, 100000);
        public final ConfigOption<Integer> maxAmountSkullsInShootSkullSpell = integer("corruptedChampion.maxAmountSkullsInShootSkullSpell", 5, 1, 100);
        public final ConfigOption<Integer> maxSummonedMobs = integer("corruptedChampion.maxSummonedMobs", 30, 0, 100);
        public final ConfigOption<Integer> maxGroupSizeSummonedMobs = integer("corruptedChampion.maxGroupSizeSummonedMobs", 5, 1, 100);
        public final ConfigOption<Integer> ghoulSpawnTimerInFight = integer("corruptedChampion.ghoulSpawnTimerInFight", 6000, 0, 100000);
        public final ConfigOption<List<String>> isBloodCollectableEntity = stringList("corruptedChampion.isBloodCollectableEntity", List.of("entity.minecraft.villager"));
        public final ConfigOption<List<String>> isBossSummonableItem = stringList("corruptedChampion.isBossSummonableItem", List.of("item.minecraft.debug_stick"));
        public final ConfigOption<Boolean> summoningNeedsStaffFragments = bool("corruptedChampion.summoningNeedsStaffFragments", true);
        public final ConfigOption<Boolean> isMultiphaseFight = bool("corruptedChampion.isMultiphaseFight", true);
        public final ConfigOption<Boolean> isInvulnerableDuringSpells = bool("corruptedChampion.isInvulnerableDuringSpells", true);
        public final ConfigOption<Integer> cooldownCorpseSpell = integer("corruptedChampion.cooldownCorpseSpell", 400, 1, 100000);
        public final ConfigOption<Integer> cooldownTeleportPlayerAndHeal = integer("corruptedChampion.cooldownTeleportPlayerAndHeal", 600, 1, 100000);
        public final ConfigOption<Integer> cooldownLevitationSpell = integer("corruptedChampion.cooldownLevitationSpell", 400, 1, 100000);
        public final ConfigOption<Integer> playerTeleportYOffset = integer("corruptedChampion.playerTeleportYOffset", -15, -64, 100000);

        public final ConfigOption<Boolean> enableHorde = bool("horde.generate", true);
        public final ConfigOption<Integer> mobSpawnAttempts = integer("horde.mobSpawnAttempts", 40, 0, 1000);
        public final ConfigOption<Integer> ticksUntilSpawnHorde = integer("horde.ticksUntilSpawnHorde", 24000, 1, 1000000);
        public final ConfigOption<Integer> additionalRandomizedTicks = integer("horde.additionalRandomizedTicks", 1200, 1, 1000000);

        public final ConfigOption<Boolean> enableMossParticle = bool("particle.generate", true);
        public final ConfigOption<Integer> particleFrequency = integer("particle.frequency", 50, 1, 500);

        public final ConfigOption<Boolean> urnHasDoubleInventory = bool("urn.urnHasDoubleInventory", true);
        public final ConfigOption<Boolean> enableBossMusic = bool("bossMusic.enableBossMusic", true);
        public final ConfigOption<Boolean> disableWitherSkeletonSpawner = bool("spawner.disableWitherSkeletonSpawner", false);
    }

    public static final class ConfigOption<T> {
        private final String key;
        private final T defaultValue;
        private final ValueKind kind;
        private final Number min;
        private final Number max;
        private T value;

        private ConfigOption(String key, T defaultValue, ValueKind kind, Number min, Number max) {
            this.key = key;
            this.defaultValue = defaultValue;
            this.kind = kind;
            this.min = min;
            this.max = max;
            this.value = defaultValue;
        }

        public T get() {
            return value;
        }

        public T getDefault() {
            return defaultValue;
        }

        private String key() {
            return key;
        }

        private void reset() {
            value = defaultValue;
        }

        private void load(Map<String, String> values, List<String> warnings) {
            String rawValue = values.get(key);
            if (rawValue == null) {
                reset();
                return;
            }

            try {
                value = parse(rawValue);
            } catch (IllegalArgumentException exception) {
                warnings.add("Invalid Graveyard config value for '" + key + "': " + rawValue + ". Using default '" + writeDefault() + "'.");
                reset();
            }
        }

        @SuppressWarnings("unchecked")
        private T parse(String rawValue) {
            return switch (kind) {
                case BOOLEAN -> (T) parseBoolean(rawValue);
                case INTEGER -> (T) parseInteger(rawValue);
                case DOUBLE -> (T) parseDouble(rawValue);
                case STRING_LIST -> (T) parseStringList(rawValue);
            };
        }

        private Boolean parseBoolean(String rawValue) {
            String normalized = rawValue.trim();
            if ("true".equalsIgnoreCase(normalized)) {
                return true;
            }
            if ("false".equalsIgnoreCase(normalized)) {
                return false;
            }
            throw new IllegalArgumentException("Expected boolean");
        }

        private Integer parseInteger(String rawValue) {
            int parsed;
            try {
                parsed = Integer.parseInt(rawValue.trim());
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("Expected integer", exception);
            }

            if (min != null && parsed < min.intValue() || max != null && parsed > max.intValue()) {
                throw new IllegalArgumentException("Integer out of range");
            }
            return parsed;
        }

        private Double parseDouble(String rawValue) {
            double parsed;
            try {
                parsed = Double.parseDouble(rawValue.trim());
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("Expected number", exception);
            }

            if (Double.isNaN(parsed) || Double.isInfinite(parsed) || min != null && parsed < min.doubleValue() || max != null && parsed > max.doubleValue()) {
                throw new IllegalArgumentException("Number out of range");
            }
            return parsed;
        }

        private List<String> parseStringList(String rawValue) {
            String value = rawValue.trim();
            if (!value.startsWith("[") || !value.endsWith("]")) {
                throw new IllegalArgumentException("Expected string list");
            }

            String inner = value.substring(1, value.length() - 1).trim();
            if (inner.isEmpty()) {
                return List.of();
            }

            List<String> strings = new ArrayList<>();
            for (String part : splitList(inner)) {
                String entry = part.trim();
                if (!entry.startsWith("\"") || !entry.endsWith("\"")) {
                    throw new IllegalArgumentException("Expected quoted string list entry");
                }
                strings.add(stripQuotes(entry));
            }
            return List.copyOf(strings);
        }

        private List<String> splitList(String inner) {
            List<String> parts = new ArrayList<>();
            boolean quoted = false;
            boolean escaped = false;
            int start = 0;

            for (int i = 0; i < inner.length(); i++) {
                char character = inner.charAt(i);
                if (escaped) {
                    escaped = false;
                    continue;
                }
                if (character == '\\') {
                    escaped = true;
                    continue;
                }
                if (character == '"') {
                    quoted = !quoted;
                    continue;
                }
                if (character == ',' && !quoted) {
                    parts.add(inner.substring(start, i));
                    start = i + 1;
                }
            }

            parts.add(inner.substring(start));
            return parts;
        }

        private String write() {
            return writeValue(value);
        }

        private String writeDefault() {
            return writeValue(defaultValue);
        }

        private String writeValue(T value) {
            if (value instanceof List<?> list) {
                StringBuilder builder = new StringBuilder("[");
                for (int i = 0; i < list.size(); i++) {
                    if (i > 0) {
                        builder.append(", ");
                    }
                    builder.append('"').append(escape(String.valueOf(list.get(i)))).append('"');
                }
                return builder.append(']').toString();
            }
            return String.valueOf(value);
        }
    }

    private enum ValueKind {
        BOOLEAN,
        INTEGER,
        DOUBLE,
        STRING_LIST
    }

    private GraveyardConfig() {
    }
}
