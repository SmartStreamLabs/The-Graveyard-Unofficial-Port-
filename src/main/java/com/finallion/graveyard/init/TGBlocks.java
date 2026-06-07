package com.finallion.graveyard.init;

import net.minecraft.core.registries.Registries;


import com.finallion.graveyard.TheGraveyard;
import com.finallion.graveyard.blocks.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;


public class TGBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, TheGraveyard.MOD_ID);
    public static List<Block> coffins = new ArrayList<Block>();
    private static final ThreadLocal<ResourceKey<Block>> REGISTERING_BLOCK_ID = new ThreadLocal<>();

    private static BlockBehaviour.Properties copyWithLoot(Block block) {
        return withBlockId(BlockBehaviour.Properties.ofFullCopy(block).overrideLootTable(block.getLootTable()));
    }

    public static BlockBehaviour.Properties properties() {
        return withBlockId(BlockBehaviour.Properties.of());
    }

    public static BlockBehaviour.Properties withBlockId(BlockBehaviour.Properties properties) {
        ResourceKey<Block> blockId = REGISTERING_BLOCK_ID.get();
        return blockId == null ? properties : properties.setId(blockId);
    }

    private static <T extends Block> DeferredHolder<Block, T> registerBlock(String name, Supplier<? extends T> blockSupplier) {
        ResourceKey<Block> blockId = ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, name));
        return BLOCKS.register(name, () -> {
            REGISTERING_BLOCK_ID.set(blockId);
            try {
                return blockSupplier.get();
            } finally {
                REGISTERING_BLOCK_ID.remove();
            }
        });
    }

    public static final Identifier POLISHED_BASALT_GRAVESTONE_TEXTURE = Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "textures/entity/gravestone/polished_basalt.png");
    public static final Identifier COBBLESTONE_GRAVESTONE_TEXTURE = Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "textures/entity/gravestone/cobblestone.png");
    public static final Identifier MOSSY_COBBLESTONE_GRAVESTONE_TEXTURE = Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "textures/entity/gravestone/mossy_cobblestone.png");
    public static final Identifier DEEPSLATE_GRAVESTONE_TEXTURE = Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "textures/entity/gravestone/deepslate.png");
    public static final Identifier BLACKSTONE_GRAVESTONE_TEXTURE = Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "textures/entity/gravestone/blackstone.png");
    public static final Identifier BRICKS_GRAVESTONE_TEXTURE = Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "textures/entity/gravestone/bricks.png");
    public static final Identifier CRACKED_BLACKSTONE_GRAVESTONE_TEXTURE = Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "textures/entity/gravestone/cracked_blackstoe.png");
    public static final Identifier GILDED_BLACKSTONE_GRAVESTONE_TEXTURE = Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "textures/entity/gravestone/gilded_blackstone.png");
    public static final Identifier MOSSY_STONE_BRICKS_GRAVESTONE_TEXTURE = Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "textures/entity/gravestone/mossy_stone_bricks.png");
    public static final Identifier QUARTZ_BRICKS_GRAVESTONE_TEXTURE = Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "textures/entity/gravestone/quartz_bricks.png");
    public static final Identifier RED_SANDSTONE_GRAVESTONE_TEXTURE = Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "textures/entity/gravestone/red_sandstone.png");
    public static final Identifier SANDSTONE_GRAVESTONE_TEXTURE = Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "textures/entity/gravestone/sandstone.png");
    public static final Identifier STONE_BRICKS_GRAVESTONE_TEXTURE = Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "textures/entity/gravestone/stone_bricks.png");

    public static final DeferredHolder<Block, Block> TG_ROOTED_DIRT = registerBlock("tg_rooted_dirt", () -> new Block(copyWithLoot(Blocks.ROOTED_DIRT)));
    public static final DeferredHolder<Block, Block> TG_TUFF = registerBlock("tg_tuff", () -> new Block(copyWithLoot(Blocks.TUFF)));
    public static final DeferredHolder<Block, Block> TG_MOSS_BLOCK = registerBlock("tg_moss_block", () -> new TGMossBlock(copyWithLoot(Blocks.MOSS_BLOCK)));
    public static final DeferredHolder<Block, Block> TG_DEEPSLATE = registerBlock("tg_deepslate", () -> new TGDeepslateBlock(copyWithLoot(Blocks.DEEPSLATE)));

    // helper blocks that get don't get replaced on world generation, generate ores or generate trees on
    public static final DeferredHolder<Block, Block> TG_GRASS_BLOCK = registerBlock("tg_grass_block", () -> new TGGrassBlock(copyWithLoot(Blocks.GRASS_BLOCK)));
    public static final DeferredHolder<Block, Block> TG_DIRT = registerBlock("tg_dirt", () -> new TGStoneBlock(() -> Blocks.DIRT, copyWithLoot(Blocks.DIRT)));
    public static final DeferredHolder<Block, Block> TG_COARSE_DIRT = registerBlock("tg_coarse_dirt", () -> new TGStoneBlock(() -> Blocks.COARSE_DIRT, copyWithLoot(Blocks.COARSE_DIRT)));
    public static final DeferredHolder<Block, Block> TG_ANDESITE = registerBlock("tg_andesite", () -> new TGStoneBlock(() -> Blocks.ANDESITE, copyWithLoot(Blocks.ANDESITE)));
    public static final DeferredHolder<Block, Block> TG_GRANITE = registerBlock("tg_granite", () -> new TGStoneBlock(() -> Blocks.GRANITE, copyWithLoot(Blocks.GRANITE)));
    public static final DeferredHolder<Block, Block> TG_DIORITE = registerBlock("tg_diorite", () -> new TGStoneBlock(() -> Blocks.DIORITE, copyWithLoot(Blocks.DIORITE)));
    public static final DeferredHolder<Block, Block> TG_STONE = registerBlock("tg_stone", () -> new TGStoneBlock(() -> Blocks.STONE, copyWithLoot(Blocks.STONE)));
    public static final DeferredHolder<Block, Block> TG_PODZOL = registerBlock("tg_podzol", () -> new TGStoneBlock(() -> Blocks.PODZOL, copyWithLoot(Blocks.PODZOL)));


    public static final DeferredHolder<Block, Block> DARK_IRON_BARS = registerBlock("dark_iron_bars", () -> new DarkIronBars(properties().strength(1.0F).noOcclusion()));
    public static final DeferredHolder<Block, Block> SOUL_FIRE_BRAZIER = registerBlock("soul_fire_brazier", () -> new BrazierBlock(properties().strength(1.0F).noOcclusion().lightLevel(BrazierBlock.STATE_TO_LUMINANCE).sound(SoundType.METAL), ParticleTypes.SOUL_FIRE_FLAME));
    public static final DeferredHolder<Block, Block> FIRE_BRAZIER = registerBlock("fire_brazier", () -> new BrazierBlock(properties().strength(1.0F).noOcclusion().lightLevel(BrazierBlock.STATE_TO_LUMINANCE).sound(SoundType.METAL), ParticleTypes.FLAME));
    public static final DeferredHolder<Block, Block> PEDESTAL = registerBlock("pedestal", () -> new PedestalBlock(properties().strength(1.0F).sound(SoundType.DEEPSLATE)));
    public static final DeferredHolder<Block, Block> CANDLE_HOLDER = registerBlock("candle_holder", () -> new CandleHolderBlock(properties().strength(1.0F).noOcclusion().sound(SoundType.METAL)));
    public static final DeferredHolder<Block, Block> DARK_IRON_TRAPDOOR = registerBlock("dark_iron_trapdoor", () -> new TGTrapDoorBlock(properties().requiresCorrectToolForDrops().strength(5.0F).sound(SoundType.METAL).noOcclusion()));
    public static final DeferredHolder<Block, Block> DARK_IRON_DOOR = registerBlock("dark_iron_door", () -> new TGDoorBlock(properties().requiresCorrectToolForDrops().strength(5.0F).sound(SoundType.METAL).noOcclusion()));
    public static final DeferredHolder<Block, Block> DARK_IRON_BLOCK = registerBlock("dark_iron_block", () -> new Block(properties().requiresCorrectToolForDrops().strength(5.0F, 6.0F).sound(SoundType.METAL)));
    public static final DeferredHolder<Block, Block> SKULL_WITH_RIB_CAGE = registerBlock("skull_with_rib_cage", BoneDisplayBlock::new);
    public static final DeferredHolder<Block, Block> LEANING_SKELETON = registerBlock("leaning_skeleton", BoneDisplayBlock::new);
    public static final DeferredHolder<Block, Block> SKULL_PILE = registerBlock("skull_pile", BoneDisplayBlock::new);
    public static final DeferredHolder<Block, Block> LYING_SKELETON = registerBlock("lying_skeleton", BoneDisplayBlock::new);
    public static final DeferredHolder<Block, Block> WITHER_SKULL_WITH_RIB_CAGE = registerBlock("wither_skull_with_rib_cage", BoneDisplayBlock::new);
    public static final DeferredHolder<Block, Block> LEANING_WITHER_SKELETON = registerBlock("leaning_wither_skeleton", BoneDisplayBlock::new);
    public static final DeferredHolder<Block, Block> WITHER_SKULL_PILE = registerBlock("wither_skull_pile", BoneDisplayBlock::new);
    public static final DeferredHolder<Block, Block> LYING_WITHER_SKELETON = registerBlock("lying_wither_skeleton", BoneDisplayBlock::new);
    public static final DeferredHolder<Block, Block> CREEPER_SKELETON = registerBlock("creeper_skeleton", BoneDisplayBlock::new);
    public static final DeferredHolder<Block, Block> SKELETON_HAND = registerBlock("skeleton_hand", BoneDisplayBlock::new);
    public static final DeferredHolder<Block, Block> WITHER_SKELETON_HAND = registerBlock("wither_skeleton_hand", BoneDisplayBlock::new);
    public static final DeferredHolder<Block, Block> BONE_REMAINS = registerBlock("bone_remains", BoneDisplayBlock::new);
    public static final DeferredHolder<Block, Block> WITHER_BONE_REMAINS = registerBlock("wither_bone_remains", BoneDisplayBlock::new);
    public static final DeferredHolder<Block, Block> LATERALLY_LYING_SKELETON = registerBlock("laterally_lying_skeleton", BoneDisplayBlock::new);
    public static final DeferredHolder<Block, Block> LATERALLY_LYING_WITHER_SKELETON = registerBlock("laterally_lying_wither_skeleton", BoneDisplayBlock::new);
    public static final DeferredHolder<Block, Block> SKULL_ON_PIKE = registerBlock("skull_on_pike", BoneDisplayBlock::new);
    public static final DeferredHolder<Block, Block> WITHER_SKULL_ON_PIKE = registerBlock("wither_skull_on_pike", BoneDisplayBlock::new);
    public static final DeferredHolder<Block, Block> TORSO_PILE = registerBlock("torso_pile", BoneDisplayBlock::new);
    public static final DeferredHolder<Block, Block> WITHER_TORSO_PILE = registerBlock("wither_torso_pile", BoneDisplayBlock::new);
    public static final DeferredHolder<Block, Block> HANGED_SKELETON = registerBlock("hanged_skeleton", BoneDisplayBlock::new);
    public static final DeferredHolder<Block, Block> HANGED_WITHER_SKELETON = registerBlock("hanged_wither_skeleton", BoneDisplayBlock::new);


    public static final DeferredHolder<Block, Block> VASE_BLOCK = registerBlock("vase_block", () -> new VaseBlock());

    public static final DeferredHolder<Block, Block> GRAVESTONE = registerBlock("gravestone", () -> new GravestoneBlock(POLISHED_BASALT_GRAVESTONE_TEXTURE));
    public static final DeferredHolder<Block, Block> COBBLESTONE_GRAVESTONE = registerBlock("cobblestone_gravestone", () -> new GravestoneBlock(COBBLESTONE_GRAVESTONE_TEXTURE));
    public static final DeferredHolder<Block, Block> MOSSY_COBBLESTONE_GRAVESTONE = registerBlock("mossy_cobblestone_gravestone", () -> new GravestoneBlock(MOSSY_COBBLESTONE_GRAVESTONE_TEXTURE));
    public static final DeferredHolder<Block, Block> DEEPSLATE_GRAVESTONE = registerBlock("deepslate_gravestone", () -> new GravestoneBlock(DEEPSLATE_GRAVESTONE_TEXTURE));
    public static final DeferredHolder<Block, Block> BLACKSTONE_GRAVESTONE = registerBlock("blackstone_gravestone", () -> new GravestoneBlock(BLACKSTONE_GRAVESTONE_TEXTURE));
    public static final DeferredHolder<Block, Block> CRACKED_BLACKSTONE_GRAVESTONE = registerBlock("cracked_blackstone_gravestone", () -> new GravestoneBlock(CRACKED_BLACKSTONE_GRAVESTONE_TEXTURE));
    public static final DeferredHolder<Block, Block> STONE_BRICKS_GRAVESTONE = registerBlock("stone_bricks_gravestone", () -> new GravestoneBlock(STONE_BRICKS_GRAVESTONE_TEXTURE));
    public static final DeferredHolder<Block, Block> MOSSY_STONE_BRICKS_GRAVESTONE = registerBlock("mossy_stone_bricks_gravestone", () -> new GravestoneBlock(MOSSY_STONE_BRICKS_GRAVESTONE_TEXTURE));
    public static final DeferredHolder<Block, Block> BRICKS_GRAVESTONE = registerBlock("bricks_gravestone", () -> new GravestoneBlock(BRICKS_GRAVESTONE_TEXTURE));
    public static final DeferredHolder<Block, Block> SANDSTONE_GRAVESTONE = registerBlock("sandstone_gravestone", () -> new GravestoneBlock(SANDSTONE_GRAVESTONE_TEXTURE));
    public static final DeferredHolder<Block, Block> RED_SANDSTONE_GRAVESTONE = registerBlock("red_sandstone_gravestone", () -> new GravestoneBlock(RED_SANDSTONE_GRAVESTONE_TEXTURE));
    public static final DeferredHolder<Block, Block> GILDED_BLACKSTONE_GRAVESTONE = registerBlock("gilded_blackstone_gravestone", () -> new GravestoneBlock(GILDED_BLACKSTONE_GRAVESTONE_TEXTURE));
    public static final DeferredHolder<Block, Block> QUARTZ_BRICKS_GRAVESTONE = registerBlock("quartz_bricks_gravestone", () -> new GravestoneBlock(QUARTZ_BRICKS_GRAVESTONE_TEXTURE));

    public static final DeferredHolder<Block, Block> BLACK_URN = registerBlock("black_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> BROWN_URN = registerBlock("brown_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> WHITE_URN = registerBlock("white_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> GRAY_URN = registerBlock("gray_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> LIGHT_GRAY_URN = registerBlock("light_gray_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> BLUE_URN = registerBlock("blue_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> CYAN_URN = registerBlock("cyan_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> LIGHT_BLUE_URN = registerBlock("light_blue_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> RED_URN = registerBlock("red_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> ORANGE_URN = registerBlock("orange_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> YELLOW_URN = registerBlock("yellow_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> PINK_URN = registerBlock("pink_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> MAGENTA_URN = registerBlock("magenta_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> PURPLE_URN = registerBlock("purple_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> GREEN_URN = registerBlock("green_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> LIME_URN = registerBlock("lime_urn", () -> new UrnBlock());

    public static final DeferredHolder<Block, Block> SMALL_BLACK_URN = registerBlock("small_black_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> SMALL_BROWN_URN = registerBlock("small_brown_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> SMALL_WHITE_URN = registerBlock("small_white_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> SMALL_GRAY_URN = registerBlock("small_gray_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> SMALL_LIGHT_GRAY_URN = registerBlock("small_light_gray_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> SMALL_BLUE_URN = registerBlock("small_blue_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> SMALL_CYAN_URN = registerBlock("small_cyan_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> SMALL_LIGHT_BLUE_URN = registerBlock("small_light_blue_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> SMALL_RED_URN = registerBlock("small_red_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> SMALL_ORANGE_URN = registerBlock("small_orange_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> SMALL_YELLOW_URN = registerBlock("small_yellow_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> SMALL_PINK_URN = registerBlock("small_pink_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> SMALL_MAGENTA_URN = registerBlock("small_magenta_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> SMALL_PURPLE_URN = registerBlock("small_purple_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> SMALL_GREEN_URN = registerBlock("small_green_urn", () -> new UrnBlock());
    public static final DeferredHolder<Block, Block> SMALL_LIME_URN = registerBlock("small_lime_urn", () -> new UrnBlock());

    public static final DeferredHolder<Block, Block> SARCOPHAGUS = registerBlock("sarcophagus", () -> new SarcophagusBlock(properties().noOcclusion().strength(1.5F), false, "sarcophagus_lid", "sarcophagus_base"));
    public static final DeferredHolder<Block, Block> OAK_COFFIN = registerBlock("oak_coffin", () -> new SarcophagusBlock(properties().ignitedByLava().noOcclusion().strength(1.0F), true, "oak_coffin_lid", "oak_coffin_base"));
    public static final DeferredHolder<Block, Block> SPRUCE_COFFIN = registerBlock("spruce_coffin", () -> new SarcophagusBlock(properties().ignitedByLava().noOcclusion().strength(1.0F), true, "spruce_coffin_lid", "spruce_coffin_base"));
    public static final DeferredHolder<Block, Block> BIRCH_COFFIN = registerBlock("birch_coffin", () -> new SarcophagusBlock(properties().ignitedByLava().noOcclusion().strength(1.0F), true, "birch_coffin_lid", "birch_coffin_base"));
    public static final DeferredHolder<Block, Block> DARK_OAK_COFFIN = registerBlock("dark_oak_coffin", () -> new SarcophagusBlock(properties().ignitedByLava().noOcclusion().strength(1.0F), true, "dark_oak_coffin_lid", "dark_oak_coffin_base"));
    public static final DeferredHolder<Block, Block> JUNGLE_COFFIN = registerBlock("jungle_coffin", () -> new SarcophagusBlock(properties().ignitedByLava().noOcclusion().strength(1.0F), true, "jungle_coffin_lid", "jungle_coffin_base"));
    public static final DeferredHolder<Block, Block> ACACIA_COFFIN = registerBlock("acacia_coffin", () -> new SarcophagusBlock(properties().ignitedByLava().noOcclusion().strength(1.0F), true, "acacia_coffin_lid", "acacia_coffin_base"));
    public static final DeferredHolder<Block, Block> WARPED_COFFIN = registerBlock("warped_coffin", () -> new SarcophagusBlock(properties().ignitedByLava().noOcclusion().strength(1.0F), true, "warped_coffin_lid", "warped_coffin_base"));
    public static final DeferredHolder<Block, Block> CRIMSON_COFFIN = registerBlock("crimson_coffin", () -> new SarcophagusBlock(properties().ignitedByLava().noOcclusion().strength(1.0F), true, "crimson_coffin_lid", "crimson_coffin_base"));
    public static final DeferredHolder<Block, Block> MANGROVE_COFFIN = registerBlock("mangrove_coffin", () -> new SarcophagusBlock(properties().ignitedByLava().noOcclusion().strength(1.0F), true, "mangrove_coffin_lid", "mangrove_coffin_base"));
    public static final DeferredHolder<Block, Block> BAMBOO_COFFIN = registerBlock("bamboo_coffin", () -> new SarcophagusBlock(properties().ignitedByLava().noOcclusion().strength(1.0F), true, "bamboo_coffin_lid", "bamboo_coffin_base"));
    public static final DeferredHolder<Block, Block> CHERRY_COFFIN = registerBlock("cherry_coffin", () -> new SarcophagusBlock(properties().ignitedByLava().noOcclusion().strength(1.0F), true, "cherry_coffin_lid", "cherry_coffin_base"));


    public static final DeferredHolder<Block, Block> ALTAR = registerBlock("altar", () -> new AltarBlock(properties().strength(-1.0F, 3600000.0F).noLootTable()));
    public static final DeferredHolder<Block, Block> ALTAR_SIDE = registerBlock("altar_side", () -> new AltarSideBlock(properties().strength(50.0F, 1200.0F).noLootTable()));
    public static final DeferredHolder<Block, Block> ALTAR_CORNER = registerBlock("altar_corner", () -> new AltarCornerBlock(properties().strength(50.0F, 1200.0F).noLootTable()));
    public static final DeferredHolder<Block, Block> ALTAR_CENTER = registerBlock("altar_center", () -> new AltarCenterBlock(properties().strength(50.0F, 1200.0F).noLootTable()));

    public static final DeferredHolder<Block, Block> LOWER_BONE_STAFF = registerBlock("lower_bone_staff", OminousBoneStaffFragment::new);
    public static final DeferredHolder<Block, Block> MIDDLE_BONE_STAFF = registerBlock("middle_bone_staff", OminousBoneStaffFragment::new);
    public static final DeferredHolder<Block, Block> UPPER_BONE_STAFF = registerBlock("upper_bone_staff", OminousBoneStaffFragment::new);

    public static final DeferredHolder<Block, Block> OSSUARY = registerBlock("ossuary", () -> new OssuaryBlock(properties().requiresCorrectToolForDrops().noOcclusion().strength(3.5F)));


    public static List<Block> getCoffins() {
        coffins.add(OAK_COFFIN.get());
        coffins.add(SPRUCE_COFFIN.get());
        coffins.add(DARK_OAK_COFFIN.get());
        coffins.add(BIRCH_COFFIN.get());
        coffins.add(JUNGLE_COFFIN.get());
        coffins.add(ACACIA_COFFIN.get());
        coffins.add(CRIMSON_COFFIN.get());
        coffins.add(WARPED_COFFIN.get());
        coffins.add(MANGROVE_COFFIN.get());
        coffins.add(BAMBOO_COFFIN.get());
        coffins.add(CHERRY_COFFIN.get());

        return coffins;
    }


}

