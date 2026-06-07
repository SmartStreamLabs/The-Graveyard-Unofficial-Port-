package com.finallion.graveyard.fabric.registry;

import com.finallion.graveyard.fabric.TheGraveyardFabric;
import com.finallion.graveyard.fabric.blockentity.BrazierFabricBlockEntity;
import com.finallion.graveyard.fabric.blockentity.GravestoneFabricBlockEntity;
import com.finallion.graveyard.fabric.blockentity.OssuaryFabricBlockEntity;
import com.finallion.graveyard.fabric.blockentity.SarcophagusFabricBlockEntity;
import com.finallion.graveyard.fabric.blockentity.UrnFabricBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class TGFabricBlockEntities {
    public static final List<String> BLOCK_ENTITY_IDS = List.of(
            "ossuary_block_entity",
            "gravestone_block_entity",
            "urn_block_entity",
            "sarcophagus_block_entity",
            "brazier_block_entity"
    );

    private static final Map<String, List<String>> BLOCKS_BY_ENTITY = Map.of(
            "ossuary_block_entity", List.of("ossuary"),
            "gravestone_block_entity", List.of(
                    "gravestone",
                    "deepslate_gravestone",
                    "mossy_cobblestone_gravestone",
                    "cobblestone_gravestone",
                    "blackstone_gravestone",
                    "cracked_blackstone_gravestone",
                    "stone_bricks_gravestone",
                    "mossy_stone_bricks_gravestone",
                    "bricks_gravestone",
                    "quartz_bricks_gravestone",
                    "red_sandstone_gravestone",
                    "sandstone_gravestone",
                    "gilded_blackstone_gravestone"
            ),
            "urn_block_entity", List.of(
                    "black_urn",
                    "blue_urn",
                    "light_blue_urn",
                    "cyan_urn",
                    "brown_urn",
                    "gray_urn",
                    "light_gray_urn",
                    "purple_urn",
                    "magenta_urn",
                    "pink_urn",
                    "red_urn",
                    "yellow_urn",
                    "orange_urn",
                    "green_urn",
                    "lime_urn",
                    "white_urn",
                    "small_black_urn",
                    "small_blue_urn",
                    "small_light_blue_urn",
                    "small_cyan_urn",
                    "small_brown_urn",
                    "small_gray_urn",
                    "small_light_gray_urn",
                    "small_purple_urn",
                    "small_magenta_urn",
                    "small_pink_urn",
                    "small_red_urn",
                    "small_yellow_urn",
                    "small_orange_urn",
                    "small_green_urn",
                    "small_lime_urn",
                    "small_white_urn"
            ),
            "sarcophagus_block_entity", List.of(
                    "sarcophagus",
                    "oak_coffin",
                    "dark_oak_coffin",
                    "acacia_coffin",
                    "jungle_coffin",
                    "birch_coffin",
                    "crimson_coffin",
                    "warped_coffin",
                    "spruce_coffin",
                    "mangrove_coffin",
                    "bamboo_coffin",
                    "cherry_coffin"
            ),
            "brazier_block_entity", List.of("soul_fire_brazier", "fire_brazier")
    );

    public static BlockEntityType<OssuaryFabricBlockEntity> OSSUARY_BLOCK_ENTITY;
    public static BlockEntityType<GravestoneFabricBlockEntity> GRAVESTONE_BLOCK_ENTITY;
    public static BlockEntityType<UrnFabricBlockEntity> URN_BLOCK_ENTITY;
    public static BlockEntityType<SarcophagusFabricBlockEntity> SARCOPHAGUS_BLOCK_ENTITY;
    public static BlockEntityType<BrazierFabricBlockEntity> BRAZIER_BLOCK_ENTITY;

    public static void register() {
        if (OSSUARY_BLOCK_ENTITY != null) {
            return;
        }

        TGFabricBlocks.register();
        OSSUARY_BLOCK_ENTITY = register("ossuary_block_entity", () -> FabricBlockEntityTypeBuilder.create(OssuaryFabricBlockEntity::new, blocksFor("ossuary_block_entity")).build());
        GRAVESTONE_BLOCK_ENTITY = register("gravestone_block_entity", () -> FabricBlockEntityTypeBuilder.create(GravestoneFabricBlockEntity::new, blocksFor("gravestone_block_entity")).build());
        URN_BLOCK_ENTITY = register("urn_block_entity", () -> FabricBlockEntityTypeBuilder.create(UrnFabricBlockEntity::new, blocksFor("urn_block_entity")).build());
        SARCOPHAGUS_BLOCK_ENTITY = register("sarcophagus_block_entity", () -> FabricBlockEntityTypeBuilder.create(SarcophagusFabricBlockEntity::new, blocksFor("sarcophagus_block_entity")).build());
        String sarcophagusBlocks = String.join(", ", blockIdsFor("sarcophagus_block_entity").stream().map(id -> TheGraveyardFabric.MOD_ID + ":" + id).toList());
        TheGraveyardFabric.LOGGER.info("Coffin BlockEntityType blocks: {}", sarcophagusBlocks);
        TheGraveyardFabric.LOGGER.info("Sarcophagus BlockEntityType blocks: {}", sarcophagusBlocks);
        BRAZIER_BLOCK_ENTITY = register("brazier_block_entity", () -> FabricBlockEntityTypeBuilder.create(BrazierFabricBlockEntity::new, blocksFor("brazier_block_entity")).build());

        TheGraveyardFabric.LOGGER.info("Registered {} Graveyard Fabric block entity types.", BLOCK_ENTITY_IDS.size());
    }

    public static List<String> blockIdsFor(String blockEntityId) {
        return BLOCKS_BY_ENTITY.getOrDefault(blockEntityId, List.of());
    }

    private static Block[] blocksFor(String blockEntityId) {
        return blockIdsFor(blockEntityId).stream().map(TGFabricBlocks::get).toArray(Block[]::new);
    }

    private static <T extends BlockEntity> BlockEntityType<T> register(String path, Supplier<BlockEntityType<T>> factory) {
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(TheGraveyardFabric.MOD_ID, path), factory.get());
    }

    private TGFabricBlockEntities() {
    }
}
