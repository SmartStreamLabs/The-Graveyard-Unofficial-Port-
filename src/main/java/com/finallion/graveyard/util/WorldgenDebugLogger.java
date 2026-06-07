package com.finallion.graveyard.util;

import com.finallion.graveyard.TheGraveyard;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.JarURLConnection;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public final class WorldgenDebugLogger {
    private static final String DATA_ROOT = "data/" + TheGraveyard.MOD_ID;
    private static final String STRUCTURE_DIR = DATA_ROOT + "/worldgen/structure";
    private static final String TEMPLATE_POOL_DIR = DATA_ROOT + "/worldgen/template_pool";
    private static final String STRUCTURE_TEMPLATE_DIR = DATA_ROOT + "/structure";
    private static final String LEGACY_STRUCTURES_DIR = DATA_ROOT + "/structures";

    private WorldgenDebugLogger() {
    }

    public static void logBundledWorldgenResources() {
        Map<String, JsonObject> templatePools = readJsonResources(TEMPLATE_POOL_DIR);
        Map<String, JsonObject> structures = readJsonResources(STRUCTURE_DIR);
        Set<String> structureFiles = readResourcePaths(STRUCTURE_TEMPLATE_DIR, ".nbt");
        for (String legacyPath : readResourcePaths(LEGACY_STRUCTURES_DIR, ".nbt")) {
            structureFiles.add(STRUCTURE_TEMPLATE_DIR + legacyPath.substring(LEGACY_STRUCTURES_DIR.length()));
        }

        for (Map.Entry<String, JsonObject> entry : structures.entrySet()) {
            String structureId = toResourceId(STRUCTURE_DIR, entry.getKey());
            String startPool = getString(entry.getValue(), "start_pool");
            TheGraveyard.LOGGER.debug("Loaded Graveyard structure definition '{}' with start pool '{}'", structureId, startPool);

            if (startPool != null && startPool.startsWith(TheGraveyard.MOD_ID + ":") && !templatePools.containsKey(toTemplatePoolPath(startPool))) {
                TheGraveyard.LOGGER.warn("Missing Graveyard template pool '{}' referenced by structure '{}'", startPool, structureId);
            }
        }

        for (Map.Entry<String, JsonObject> entry : templatePools.entrySet()) {
            String poolId = toResourceId(TEMPLATE_POOL_DIR, entry.getKey());
            JsonArray elements = getArray(entry.getValue(), "elements");
            int elementCount = elements == null ? 0 : elements.size();
            TheGraveyard.LOGGER.debug("Loaded Graveyard template pool '{}' with {} elements", poolId, elementCount);

            if (elements != null) {
                for (JsonElement element : elements) {
                    if (element.isJsonObject()) {
                        checkPoolElement(poolId, element.getAsJsonObject().get("element"), templatePools, structureFiles);
                    }
                }
            }
        }
    }

    private static void checkPoolElement(String poolId, JsonElement element, Map<String, JsonObject> templatePools, Set<String> structureFiles) {
        if (element == null || !element.isJsonObject()) {
            return;
        }

        JsonObject object = element.getAsJsonObject();
        String templateLocation = getString(object, "location");
        if (templateLocation != null && templateLocation.startsWith(TheGraveyard.MOD_ID + ":")) {
            String structurePath = toStructurePath(templateLocation);
            if (!structureFiles.isEmpty() && !structureFiles.contains(structurePath)) {
                TheGraveyard.LOGGER.warn("Missing Graveyard structure file '{}' referenced by template pool '{}'", toStructureId(structurePath), poolId);
            }
        }

        String childPool = getString(object, "pool");
        if (childPool != null && childPool.startsWith(TheGraveyard.MOD_ID + ":") && !templatePools.containsKey(toTemplatePoolPath(childPool))) {
            TheGraveyard.LOGGER.warn("Missing Graveyard template pool '{}' referenced by template pool '{}'", childPool, poolId);
        }

        JsonArray childElements = getArray(object, "elements");
        if (childElements != null) {
            for (JsonElement childElement : childElements) {
                checkPoolElement(poolId, childElement, templatePools, structureFiles);
            }
        }
    }

    private static Map<String, JsonObject> readJsonResources(String directory) {
        Map<String, JsonObject> resources = new HashMap<>();
        ClassLoader classLoader = TheGraveyard.class.getClassLoader();

        try {
            Enumeration<URL> urls = classLoader.getResources(directory);
            while (urls.hasMoreElements()) {
                URL url = urls.nextElement();
                if ("file".equals(url.getProtocol())) {
                    readJsonDirectory(resources, directory, Paths.get(url.toURI()));
                } else if ("jar".equals(url.getProtocol()) && url.openConnection() instanceof JarURLConnection connection) {
                    readJsonJar(resources, directory, connection.getJarFile());
                }
            }
        } catch (IOException | URISyntaxException exception) {
            TheGraveyard.LOGGER.warn("Unable to scan Graveyard worldgen resources in '{}'", directory, exception);
        }

        return resources;
    }

    private static void readJsonDirectory(Map<String, JsonObject> resources, String directory, Path root) throws IOException {
        if (!Files.isDirectory(root)) {
            return;
        }

        try (var files = Files.walk(root)) {
            files.filter(path -> Files.isRegularFile(path) && path.toString().endsWith(".json")).forEach(path -> {
                String resourcePath = directory + "/" + root.relativize(path).toString().replace('\\', '/');
                try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                    resources.put(resourcePath, JsonParser.parseReader(reader).getAsJsonObject());
                } catch (IOException | IllegalStateException exception) {
                    TheGraveyard.LOGGER.warn("Unable to read Graveyard worldgen resource '{}'", resourcePath, exception);
                }
            });
        }
    }

    private static void readJsonJar(Map<String, JsonObject> resources, String directory, JarFile jarFile) {
        jarFile.stream()
                .filter(entry -> !entry.isDirectory() && entry.getName().startsWith(directory + "/") && entry.getName().endsWith(".json"))
                .forEach(entry -> readJsonJarEntry(resources, jarFile, entry));
    }

    private static void readJsonJarEntry(Map<String, JsonObject> resources, JarFile jarFile, JarEntry entry) {
        try (Reader reader = new InputStreamReader(jarFile.getInputStream(entry), StandardCharsets.UTF_8)) {
            resources.put(entry.getName(), JsonParser.parseReader(reader).getAsJsonObject());
        } catch (IOException | IllegalStateException exception) {
            TheGraveyard.LOGGER.warn("Unable to read Graveyard worldgen resource '{}'", entry.getName(), exception);
        }
    }

    private static Set<String> readResourcePaths(String directory, String suffix) {
        Set<String> resources = new HashSet<>();
        ClassLoader classLoader = TheGraveyard.class.getClassLoader();

        try {
            Enumeration<URL> urls = classLoader.getResources(directory);
            while (urls.hasMoreElements()) {
                URL url = urls.nextElement();
                if ("file".equals(url.getProtocol())) {
                    readResourceDirectory(resources, directory, Paths.get(url.toURI()), suffix);
                } else if ("jar".equals(url.getProtocol()) && url.openConnection() instanceof JarURLConnection connection) {
                    readResourceJar(resources, directory, connection.getJarFile(), suffix);
                }
            }
        } catch (IOException | URISyntaxException exception) {
            TheGraveyard.LOGGER.warn("Unable to scan Graveyard resources in '{}'", directory, exception);
        }

        return resources;
    }

    private static void readResourceDirectory(Set<String> resources, String directory, Path root, String suffix) throws IOException {
        if (!Files.isDirectory(root)) {
            return;
        }

        try (var files = Files.walk(root)) {
            files.filter(path -> Files.isRegularFile(path) && path.toString().endsWith(suffix)).forEach(path -> {
                String resourcePath = directory + "/" + root.relativize(path).toString().replace('\\', '/');
                resources.add(resourcePath);
            });
        }
    }

    private static void readResourceJar(Set<String> resources, String directory, JarFile jarFile, String suffix) {
        jarFile.stream()
                .filter(entry -> !entry.isDirectory() && entry.getName().startsWith(directory + "/") && entry.getName().endsWith(suffix))
                .map(JarEntry::getName)
                .forEach(resources::add);
    }

    private static String toResourceId(String directory, String resourcePath) {
        String path = resourcePath.substring(directory.length() + 1, resourcePath.length() - ".json".length());
        return TheGraveyard.MOD_ID + ":" + path;
    }

    private static String toTemplatePoolPath(String id) {
        return DATA_ROOT + "/worldgen/template_pool/" + id.substring((TheGraveyard.MOD_ID + ":").length()) + ".json";
    }

    private static String toStructurePath(String id) {
        String path = id.substring((TheGraveyard.MOD_ID + ":").length());
        if (!path.endsWith(".nbt")) {
            path += ".nbt";
        }
        return STRUCTURE_TEMPLATE_DIR + "/" + path;
    }

    private static String toStructureId(String structurePath) {
        String path = structurePath.substring(structurePath.indexOf('/', DATA_ROOT.length() + 1) + 1);
        return TheGraveyard.MOD_ID + ":" + path;
    }

    private static String getString(JsonObject object, String key) {
        JsonElement element = object.get(key);
        return element != null && element.isJsonPrimitive() ? element.getAsString() : null;
    }

    private static JsonArray getArray(JsonObject object, String key) {
        JsonElement element = object.get(key);
        return element != null && element.isJsonArray() ? element.getAsJsonArray() : null;
    }
}
