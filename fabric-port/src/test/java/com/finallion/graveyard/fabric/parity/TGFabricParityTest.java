package com.finallion.graveyard.fabric.parity;

import com.finallion.graveyard.fabric.registry.TGFabricRegistryIds;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TGFabricParityTest {
    private static final Path NEOFORGE_SOURCE = Path.of("..", "src", "main");
    private static final Path FABRIC_RESOURCES = Path.of("build", "resources", "main");
    private static final Pattern PROPERTY_REF = Pattern.compile("\"([^\"]+)\"\\s*:\\s*\"graveyard:([^\"]+)\"");

    @Test
    void fabricRegistryIdsMatchNeoForgeRegistryIds() throws Exception {
        assertEquals(idsFromFile(
                        NEOFORGE_SOURCE.resolve(Path.of("java", "com", "finallion", "graveyard", "init", "TGBlocks.java")),
                        "registerBlock\\(\"([^\"]+)\""),
                sorted(TGFabricRegistryIds.BLOCK_IDS));

        List<String> expectedItemIds = new ArrayList<>(idsFromFile(
                NEOFORGE_SOURCE.resolve(Path.of("java", "com", "finallion", "graveyard", "init", "TGItems.java")),
                "(?:registerItem|registerBlockItem|registerMusicDiscItem)\\(\"([^\"]+)\""));
        expectedItemIds.add("cobblestone_gravestone");
        assertEquals(sorted(expectedItemIds),
                sorted(TGFabricRegistryIds.ITEM_IDS));

        assertEquals(idsFromFile(
                        NEOFORGE_SOURCE.resolve(Path.of("java", "com", "finallion", "graveyard", "init", "TGEntities.java")),
                        "ENTITIES\\.register\\(\"([^\"]+)\""),
                sorted(staticStringList("com.finallion.graveyard.fabric.registry.TGFabricEntities", "ENTITY_IDS")));

        assertEquals(idsFromFile(
                        NEOFORGE_SOURCE.resolve(Path.of("java", "com", "finallion", "graveyard", "init", "TGTileEntities.java")),
                        "register\\(\"([^\"]+)\""),
                sorted(staticStringList("com.finallion.graveyard.fabric.registry.TGFabricBlockEntities", "BLOCK_ENTITY_IDS")));

        assertEquals(idsFromFile(
                        NEOFORGE_SOURCE.resolve(Path.of("java", "com", "finallion", "graveyard", "init", "TGSounds.java")),
                        "build\\(\"([^\"]+)\"\\)"),
                sorted(staticStringList("com.finallion.graveyard.fabric.registry.TGFabricSounds", "SOUND_IDS")));
    }

    @Test
    void processedFabricResourcesContainNeoForgeDataFiles() throws IOException {
        assertFolderFilesCopied(
                NEOFORGE_SOURCE.resolve(Path.of("resources", "data", "graveyard", "recipes")),
                List.of(
                        FABRIC_RESOURCES.resolve(Path.of("data", "graveyard", "recipes")),
                        FABRIC_RESOURCES.resolve(Path.of("data", "graveyard", "recipe"))
                ));
        assertFolderFilesCopied(
                NEOFORGE_SOURCE.resolve(Path.of("resources", "data", "graveyard", "loot_tables")),
                List.of(
                        FABRIC_RESOURCES.resolve(Path.of("data", "graveyard", "loot_tables")),
                        FABRIC_RESOURCES.resolve(Path.of("data", "graveyard", "loot_table"))
                ));
        assertFolderFilesCopied(
                NEOFORGE_SOURCE.resolve(Path.of("resources", "data", "graveyard", "tags")),
                List.of(FABRIC_RESOURCES.resolve(Path.of("data", "graveyard", "tags"))));
        assertFolderFilesCopied(
                NEOFORGE_SOURCE.resolve(Path.of("resources", "data", "graveyard", "advancements")),
                List.of(
                        FABRIC_RESOURCES.resolve(Path.of("data", "graveyard", "advancements")),
                        FABRIC_RESOURCES.resolve(Path.of("data", "graveyard", "advancement"))
                ));
        assertFolderFilesCopied(
                NEOFORGE_SOURCE.resolve(Path.of("resources", "data", "graveyard", "structures")),
                List.of(FABRIC_RESOURCES.resolve(Path.of("data", "graveyard", "structure"))));
    }

    @Test
    void processedFabricResourcesContainTranslationsAndSounds() throws Exception {
        String lang = Files.readString(FABRIC_RESOURCES.resolve(Path.of("assets", "graveyard", "lang", "en_us.json")));
        for (String blockId : TGFabricRegistryIds.BLOCK_IDS) {
            assertTrue(lang.contains("\"block.graveyard." + blockId + "\""), "Missing block translation for " + blockId);
        }

        for (String itemId : TGFabricRegistryIds.ITEM_IDS) {
            boolean hasItemTranslation = lang.contains("\"item.graveyard." + itemId + "\"");
            boolean hasBlockTranslation = TGFabricRegistryIds.BLOCK_IDS.contains(itemId)
                    && lang.contains("\"block.graveyard." + itemId + "\"");
            assertTrue(hasItemTranslation || hasBlockTranslation, "Missing item translation for " + itemId);
        }

        for (String entityId : staticStringList("com.finallion.graveyard.fabric.registry.TGFabricEntities", "ENTITY_IDS")) {
            assertTrue(lang.contains("\"entity.graveyard." + entityId + "\""), "Missing entity translation for " + entityId);
        }

        String soundsJson = Files.readString(FABRIC_RESOURCES.resolve(Path.of("assets", "graveyard", "sounds.json")));
        for (String soundId : staticStringList("com.finallion.graveyard.fabric.registry.TGFabricSounds", "SOUND_IDS")) {
            assertTrue(soundsJson.contains("\"" + soundId + "\""), "Missing sounds.json entry for " + soundId);
        }

        List<String> missingSounds = new ArrayList<>();
        Matcher soundMatcher = Pattern.compile("\"graveyard:([^\"]+)\"").matcher(soundsJson);
        while (soundMatcher.find()) {
            Path soundPath = FABRIC_RESOURCES.resolve(Path.of("assets", "graveyard", "sounds"))
                    .resolve(soundMatcher.group(1) + ".ogg");
            if (!Files.exists(soundPath)) {
                missingSounds.add("graveyard:" + soundMatcher.group(1));
            }
        }

        assertTrue(missingSounds.isEmpty(), () -> "Missing custom sound assets:\n" + String.join("\n", missingSounds));
    }

    @Test
    void processedFabricModelAndTextureReferencesResolve() throws IOException {
        List<String> missing = new ArrayList<>();

        assertModelReferencesResolve(FABRIC_RESOURCES.resolve(Path.of("assets", "graveyard", "blockstates")), missing);
        assertModelReferencesResolve(FABRIC_RESOURCES.resolve(Path.of("assets", "graveyard", "items")), missing);
        assertModelAndTextureReferencesResolve(FABRIC_RESOURCES.resolve(Path.of("assets", "graveyard", "models")), missing);

        assertTrue(missing.isEmpty(), () -> "Missing model/texture references:\n" + String.join("\n", missing));
    }

    @Test
    void brazierUsesGeoBlockRendererInsteadOfFallbackModel() throws IOException {
        String renderer = Files.readString(Path.of("src", "main", "java", "com", "finallion", "graveyard", "fabric", "renderer", "BrazierFabricBlockEntityRenderer.java"));
        assertTrue(renderer.contains("GeoBlockRenderer"), "Brazier block entity renderer must submit the real GeckoLib model.");

        String blocks = Files.readString(Path.of("src", "main", "java", "com", "finallion", "graveyard", "fabric", "registry", "TGFabricSpecialBlocks.java"));
        assertTrue(blocks.contains("RenderShape.INVISIBLE"), "Brazier block model fallback must be hidden so the Geo renderer is authoritative.");

        for (String brazier : List.of("fire_brazier", "soul_fire_brazier")) {
            assertTrue(!Files.exists(Path.of("src", "main", "resources", "assets", "graveyard", "models", "block", brazier + ".json")),
                    "Fabric must not override the original empty Geo-backed brazier fallback model: " + brazier);
        }
    }

    @Test
    void pedestalUsesNonOccludingWaterloggedShapeBlock() throws IOException {
        String blocks = Files.readString(Path.of("src", "main", "java", "com", "finallion", "graveyard", "fabric", "registry", "TGFabricBlocks.java"));
        assertTrue(blocks.contains("new PedestalFabricBlock"), "Pedestal must use the original non-full shape block behavior.");
        assertTrue(blocks.contains("case \"pedestal\" -> new PedestalFabricBlock(properties(path).strength(1.0F).noOcclusion().sound(SoundType.DEEPSLATE))"),
                "Pedestal must be non-occluding so surrounding terrain faces are not culled.");
    }

    @Test
    void pedestalModelDisablesFaceShadingWithoutChangingTexture() throws IOException {
        Path modelPath = Path.of("src", "main", "resources", "assets", "graveyard", "models", "block", "pedestal.json");
        String model = Files.readString(modelPath);
        assertTrue(model.contains("\"0\": \"graveyard:block/pedestal\""), "Pedestal must keep the original texture id.");
        assertTrue(model.contains("\"shade\": false"), "Pedestal model faces must disable diffuse face shading so the dark texture does not render black.");
    }

    @Test
    void ossuaryUsesGeoBlockRendererInsteadOfFallbackModel() throws IOException {
        String renderer = Files.readString(Path.of("src", "main", "java", "com", "finallion", "graveyard", "fabric", "renderer", "OssuaryFabricBlockEntityRenderer.java"));
        assertTrue(renderer.contains("GeoBlockRenderer"), "Ossuary block entity renderer must submit the real GeckoLib model.");

        String client = Files.readString(Path.of("src", "main", "java", "com", "finallion", "graveyard", "fabric", "client", "TheGraveyardFabricClient.java"));
        assertTrue(client.contains("OSSUARY_BLOCK_ENTITY, OssuaryFabricBlockEntityRenderer::new"),
                "Ossuary block entity renderer must be registered on the client.");

        String blocks = Files.readString(Path.of("src", "main", "java", "com", "finallion", "graveyard", "fabric", "registry", "TGFabricSpecialBlocks.java"));
        assertTrue(blocks.contains("OssuaryFabricBlock") && blocks.contains("RenderShape.INVISIBLE"),
                "Ossuary block model fallback must be hidden so the Geo renderer is authoritative.");
    }

    @Test
    void ossuaryAnimationUsesSyncedOpenBlockState() throws IOException {
        String block = Files.readString(Path.of("src", "main", "java", "com", "finallion", "graveyard", "fabric", "registry", "TGFabricSpecialBlocks.java"));
        assertTrue(block.contains("static final BooleanProperty OPEN = BlockStateProperties.OPEN"), "Ossuary must define the synced open blockstate property.");
        assertTrue(block.contains("setValue(OPEN, false)") && block.contains("builder.add(FACING, OPEN)"), "Ossuary open state must be part of the blockstate definition.");

        String blockEntity = Files.readString(Path.of("src", "main", "java", "com", "finallion", "graveyard", "fabric", "blockentity", "OssuaryFabricBlockEntity.java"));
        assertTrue(blockEntity.contains("getBlockState().getValue(BlockStateProperties.OPEN)"), "Ossuary animation must read the synced open blockstate.");
        assertTrue(blockEntity.contains("state.setValue(BlockStateProperties.OPEN, true)") && blockEntity.contains("state.setValue(BlockStateProperties.OPEN, false)"),
                "Ossuary tick must update the synced open blockstate.");
    }

    @Test
    void ossuaryClosedStateDoesNotRestartOpenIdleAnimation() throws IOException {
        String blockEntity = Files.readString(Path.of("src", "main", "java", "com", "finallion", "graveyard", "fabric", "blockentity", "OssuaryFabricBlockEntity.java"));
        assertTrue(blockEntity.contains("event.isCurrentAnimation(CLOSE)"),
                "Ossuary close animation must remain current after it starts instead of falling through to the open idle pose.");
        assertTrue(blockEntity.contains("return PlayState.STOP"),
                "A closed ossuary that has not opened yet must render the default closed pose instead of the open idle animation.");
    }

    @Test
    void ossuaryUsesItsOwnFabricMenuAndScreen() throws IOException {
        String blocks = Files.readString(Path.of("src", "main", "java", "com", "finallion", "graveyard", "fabric", "registry", "TGFabricSpecialBlocks.java"));
        assertTrue(!blocks.contains("StonecutterMenu"), "Ossuary must not open the vanilla stonecutter menu.");
        assertTrue(blocks.contains("OssuaryScreenHandler"), "Ossuary must create its own carving screen handler.");
        assertTrue(blocks.contains("ExtendedScreenHandlerFactory"), "Ossuary must send Fabric menu opening data to the client.");

        String screens = Files.readString(Path.of("src", "main", "java", "com", "finallion", "graveyard", "init", "TGScreens.java"));
        assertTrue(screens.contains("ossuary_screen_handler"), "Fabric must register the original ossuary screen handler id.");
        assertTrue(screens.contains("ExtendedScreenHandlerType"), "Fabric must register the ossuary menu as an extended menu type.");

        String client = Files.readString(Path.of("src", "main", "java", "com", "finallion", "graveyard", "fabric", "client", "TheGraveyardFabricClient.java"));
        assertTrue(client.contains("registerScreens()"), "Client bootstrap must register the ossuary screen.");
        assertTrue(Files.exists(Path.of("src", "main", "java", "com", "finallion", "graveyard", "client", "gui", "OssuaryScreenHandler.java")),
                "Fabric port must include the original ossuary screen handler.");
        assertTrue(Files.exists(Path.of("src", "main", "java", "com", "finallion", "graveyard", "client", "gui", "OssuaryScreen.java")),
                "Fabric port must include the original ossuary screen.");
    }

    @Test
    void coffinsUseDoubleBlockStateAndLocalHitboxes() throws IOException {
        String blocks = Files.readString(Path.of("src", "main", "java", "com", "finallion", "graveyard", "fabric", "registry", "SarcophagusFabricBlock.java"));
        String shapes = Files.readString(Path.of("src", "main", "java", "com", "finallion", "graveyard", "fabric", "registry", "TGFabricSpecialBlocks.java"));
        assertTrue(blocks.contains("EnumProperty<SarcophagusPart> PART"), "Coffins must use the original foot/head part state.");
        assertTrue(blocks.contains("setValue(PART, SarcophagusPart.FOOT)") && blocks.contains("setValue(PART, SarcophagusPart.HEAD)"),
                "Coffin placement must create foot and head parts instead of one oversized block.");
        assertTrue(blocks.contains("return RenderShape.INVISIBLE;"), "The oversized blockstate fallback model must be hidden; coffins render through the block entity renderer.");
        assertTrue(shapes.contains("COFFIN_SHAPE = Block.box(1.0D, 1.0D, 1.0D, 15.0D, 14.0D, 15.0D)"),
                "Each coffin part must keep its hitbox inside the local block to avoid UseItemOnPacket rejection.");
        assertTrue(!blocks.contains("31.0D") && !blocks.contains("-15.0D") && !shapes.contains("31.0D") && !shapes.contains("-15.0D"),
                "Coffin hitboxes must not extend outside the selected block.");
    }

    @Test
    void sarcophagusRendererSubmitsBaseAndAnimatedLidGeometry() throws IOException {
        String renderer = Files.readString(Path.of("src", "main", "java", "com", "finallion", "graveyard", "fabric", "renderer", "SarcophagusFabricBlockEntityRenderer.java"));
        assertTrue(renderer.contains("BakedModel"), "Sarcophagus renderer must resolve the original baked base/lid item models on Fabric 1.21.1.");
        assertTrue(renderer.contains("renderPart") && renderer.contains("lid, true") && renderer.contains("base, false"),
                "The block entity renderer must render both base and animated lid geometry.");
        assertTrue(renderer.contains("block.getBase()") && renderer.contains("block.getLid()"), "The renderer must resolve the original base and lid item model ids like the NeoForge renderer.");
        assertTrue(renderer.contains("getOpenAmount"), "Coffin lid animation must use the block entity open amount.");
        assertTrue(renderer.contains("getBlockRenderer().getModelRenderer().renderModel"),
                "Renderer must draw the baked item-model quads as world geometry instead of doing nothing.");
    }

    @Test
    void coffinRendererPathHasClientRegistrationAndDiagnostics() throws IOException {
        String client = Files.readString(Path.of("src", "main", "java", "com", "finallion", "graveyard", "fabric", "client", "TheGraveyardFabricClient.java"));
        assertTrue(client.contains("implements ClientModInitializer"), "Renderer registration must live in the Fabric client initializer.");
        assertTrue(client.contains("registerBlockEntityRenderers()"), "Client initializer must call the block entity renderer registration path.");
        assertTrue(client.contains("BlockEntityRendererRegistry.register(TGFabricBlockEntities.SARCOPHAGUS_BLOCK_ENTITY, SarcophagusFabricBlockEntityRenderer::new)"),
                "The sarcophagus/coffin block entity renderer must be registered for the shared block entity type.");
        assertTrue(client.contains("\"The Graveyard Fabric client initializer running\""), "Temporary client initializer diagnostic must be present.");
        assertTrue(client.contains("\"Registering coffin renderer\""), "Temporary registration diagnostic must be present.");

        String blockEntities = Files.readString(Path.of("src", "main", "java", "com", "finallion", "graveyard", "fabric", "registry", "TGFabricBlockEntities.java"));
        assertTrue(blockEntities.contains("Coffin BlockEntityType blocks"), "Temporary coffin block entity type diagnostic must be present.");
        assertTrue(blockEntities.contains("Sarcophagus BlockEntityType blocks"), "Temporary sarcophagus block entity type diagnostic must be present.");
        for (String coffin : List.of("sarcophagus", "oak_coffin", "spruce_coffin", "birch_coffin", "jungle_coffin", "acacia_coffin", "dark_oak_coffin", "mangrove_coffin", "bamboo_coffin", "cherry_coffin", "crimson_coffin", "warped_coffin")) {
            assertTrue(blockEntities.contains("\"" + coffin + "\""), "Shared coffin/sarcophagus block entity type must include " + coffin);
        }

        String block = Files.readString(Path.of("src", "main", "java", "com", "finallion", "graveyard", "fabric", "registry", "SarcophagusFabricBlock.java"));
        assertTrue(block.contains("Constructed Graveyard coffin/sarcophagus block"), "Temporary block constructor diagnostic must be present.");
        assertTrue(block.contains("Placed Graveyard coffin/sarcophagus block"), "Temporary block placement diagnostic must be present.");
        assertTrue(block.contains("Creating Graveyard coffin/sarcophagus block entity"), "Temporary block entity creation diagnostic must be present.");
        assertTrue(block.contains("ResourceLocation getModelResource()"), "Coffin/sarcophagus model provider must return a model resource id.");
        assertTrue(block.contains("ResourceLocation getTextureResource()"), "Coffin/sarcophagus model provider must return a texture resource id.");
        assertTrue(block.contains("ResourceLocation getAnimationResource()"), "Coffin/sarcophagus model provider must explicitly return an animation resource or null.");
        assertTrue(block.contains("ResourceLocation.fromNamespaceAndPath(TheGraveyardFabric.MOD_ID, baseModel)"), "Base model resource must use the Graveyard mod id and vanilla item model id.");
        assertTrue(block.contains("ResourceLocation.fromNamespaceAndPath(TheGraveyardFabric.MOD_ID, \"textures/block/\" + path + \".png\")"), "Texture resource must use the Graveyard mod id and actual block texture path.");
        assertTrue(block.contains("new SarcophagusFabricBlockEntity(pos, state)"), "Coffin/sarcophagus blocks must create their block entity.");

        String renderer = Files.readString(Path.of("src", "main", "java", "com", "finallion", "graveyard", "fabric", "renderer", "SarcophagusFabricBlockEntityRenderer.java"));
        assertTrue(renderer.contains("getModel(TGFabricItems.get(block.getBase()))") && renderer.contains("getModel(TGFabricItems.get(block.getLid()))"),
                "Renderer must use the same base/lid hidden item path as the original Fabric renderer.");
        assertTrue(renderer.contains("TGFabricItems.get(block.getBase())") && renderer.contains("TGFabricItems.get(block.getLid())"),
                "Renderer must render the existing hidden base/lid items like the original Fabric renderer.");
        assertTrue(!renderer.contains("DataComponents.ITEM_MODEL"),
                "Renderer must not fake coffin/sarcophagus model paths through item model components.");
        assertTrue(renderer.contains("BakedModel"), "Coffin/sarcophagus item-model geometry must stay on the Fabric 1.21.1 baked model path.");
    }

    @Test
    void sarcophagusRendererHasFootFallbackWhenHeadBlockEntityIsMissing() throws IOException {
        String renderer = Files.readString(Path.of("src", "main", "java", "com", "finallion", "graveyard", "fabric", "renderer", "SarcophagusFabricBlockEntityRenderer.java"));
        assertTrue(renderer.contains("SarcophagusPart.FOOT") && renderer.contains("hasConnectedHead"),
                "Coffins must render from the foot as a fallback when the head block entity is missing or not loaded.");
        assertTrue(renderer.contains("originOffsetX") && renderer.contains("originOffsetZ"),
                "Foot fallback rendering must translate to the original head-origin position before drawing the model.");
        assertTrue(renderer.contains("shouldRender(SarcophagusFabricBlockEntity"),
                "Renderer should explicitly allow the two-block coffin model to render instead of relying on the one-block default visibility test.");
    }

    @Test
    void sarcophagusRendererUsesFabric1211BakedModelGeometry() throws IOException {
        String renderer = Files.readString(Path.of("src", "main", "java", "com", "finallion", "graveyard", "fabric", "renderer", "SarcophagusFabricBlockEntityRenderer.java"));
        assertTrue(renderer.contains("private BakedModel getModel(Item item)"), "Renderer must resolve baked item models directly on Fabric 1.21.1.");
        assertTrue(renderer.contains("new ItemStack(item)"), "Renderer must create item stacks for the hidden base/lid model items.");
        assertTrue(renderer.contains("ItemBlockRenderTypes.getRenderType(entity.getBlockState(), false)"),
                "Renderer must draw with the block state's render layer on Fabric 1.21.1.");
        assertTrue(!renderer.contains("ItemStackRenderState"), "Fabric 1.21.1 must not depend on the newer item render-state API.");
    }

    @Test
    void fabricCoffinBlockstatesResolveButRendererStaysAuthoritative() throws IOException {
        String block = Files.readString(Path.of("src", "main", "java", "com", "finallion", "graveyard", "fabric", "registry", "SarcophagusFabricBlock.java"));
        assertTrue(block.contains("return RenderShape.INVISIBLE;"), "Coffin blockstates may exist as copied resources, but they must not be the live render path.");

        Path blockstates = Path.of("src", "main", "resources", "assets", "graveyard", "blockstates");
        for (String coffin : List.of("oak_coffin", "spruce_coffin", "birch_coffin", "jungle_coffin", "acacia_coffin", "dark_oak_coffin", "mangrove_coffin", "bamboo_coffin", "cherry_coffin", "crimson_coffin", "warped_coffin", "sarcophagus")) {
            String json = Files.readString(blockstates.resolve(coffin + ".json"));
            assertTrue(json.contains("\"part\": \"head\""), coffin + " blockstate override must remain scoped to the head part if it is baked.");
            assertTrue(json.contains("graveyard:item/" + coffin), coffin + " blockstate override must keep the original coffin model path.");
        }
    }

    @Test
    void graveyardAdvancementRootUsesModernBackgroundSpriteIds() throws IOException {
        for (String folder : List.of("advancement", "advancements")) {
            String root = Files.readString(Path.of("src", "main", "resources", "data", "graveyard", folder, "graveyard", "root.json"));
            assertTrue(root.contains("\"background\": \"minecraft:gui/advancements/backgrounds/nether\""),
                    folder + " root must use a 26.1.x advancement background sprite id.");
            assertTrue(!root.contains("textures/block") && !root.contains(".png"),
                    folder + " root must not use old texture-path advancement backgrounds.");
        }
    }

    @Test
    void ominousBoneStaffFragmentsUseSoundAwareBlock() throws IOException {
        String blocks = Files.readString(Path.of("src", "main", "java", "com", "finallion", "graveyard", "fabric", "registry", "TGFabricBlocks.java"));
        assertTrue(blocks.contains("OminousBoneStaffFabricBlock"), "Ominous bone staff fragments must use the sound-aware block implementation.");
    }

    private static void assertModelReferencesResolve(Path folder, List<String> missing) throws IOException {
        try (Stream<Path> files = Files.walk(folder)) {
            for (Path file : files.filter(path -> path.toString().endsWith(".json")).toList()) {
                String json = Files.readString(file);
                Matcher matcher = PROPERTY_REF.matcher(json);
                while (matcher.find()) {
                    if ("model".equals(matcher.group(1))) {
                        assertModelExists(file, matcher.group(2), missing);
                    }
                }
            }
        }
    }

    private static void assertModelAndTextureReferencesResolve(Path folder, List<String> missing) throws IOException {
        try (Stream<Path> files = Files.walk(folder)) {
            for (Path file : files.filter(path -> path.toString().endsWith(".json")).toList()) {
                String json = Files.readString(file);
                Matcher matcher = PROPERTY_REF.matcher(json);
                while (matcher.find()) {
                    String property = matcher.group(1);
                    String reference = matcher.group(2);
                    if ("parent".equals(property)) {
                        assertModelExists(file, reference, missing);
                    } else {
                        assertTextureExists(file, reference, missing);
                    }
                }
            }
        }
    }

    private static void assertModelExists(Path source, String model, List<String> missing) {
        Path modelPath = FABRIC_RESOURCES.resolve(Path.of("assets", "graveyard", "models"))
                .resolve(model + ".json");
        if (!Files.exists(modelPath)) {
            missing.add(source + " -> graveyard:" + model);
        }
    }

    private static void assertTextureExists(Path source, String texture, List<String> missing) {
        Path texturePath = FABRIC_RESOURCES.resolve(Path.of("assets", "graveyard", "textures"))
                .resolve(texture + ".png");
        if (!Files.exists(texturePath)) {
            missing.add(source + " -> graveyard:" + texture);
        }
    }

    private static void assertFolderFilesCopied(Path sourceFolder, List<Path> targetFolders) throws IOException {
        Set<String> sourceFiles = relativeFiles(sourceFolder);
        Set<String> targetFiles = new HashSet<>();
        for (Path targetFolder : targetFolders) {
            if (Files.exists(targetFolder)) {
                targetFiles.addAll(relativeFiles(targetFolder));
            }
        }

        for (String file : sourceFiles) {
            assertTrue(targetFiles.contains(file), "Missing processed resource " + file + " from " + sourceFolder);
        }
    }

    private static Set<String> relativeFiles(Path folder) throws IOException {
        Set<String> files = new HashSet<>();
        try (Stream<Path> stream = Files.walk(folder)) {
            for (Path file : stream.filter(Files::isRegularFile).toList()) {
                files.add(folder.relativize(file).toString().replace('\\', '/'));
            }
        }
        return files;
    }

    private static List<String> idsFromFile(Path file, String regex) throws IOException {
        Matcher matcher = Pattern.compile(regex).matcher(Files.readString(file));
        List<String> ids = new ArrayList<>();
        while (matcher.find()) {
            ids.add(matcher.group(1));
        }
        return sorted(ids);
    }

    @SuppressWarnings("unchecked")
    private static List<String> staticStringList(String className, String fieldName) throws Exception {
        Field field = Class.forName(className).getDeclaredField(fieldName);
        field.setAccessible(true);
        return (List<String>) field.get(null);
    }

    private static List<String> sorted(List<String> ids) {
        return ids.stream().sorted().toList();
    }
}
