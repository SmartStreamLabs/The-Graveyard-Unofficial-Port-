package com.finallion.graveyard.init;

import net.minecraft.core.registries.Registries;

import com.finallion.graveyard.TheGraveyard;
import com.finallion.graveyard.item.BoneStaffItem;
import com.finallion.graveyard.item.DaggerItem;
import com.finallion.graveyard.item.VialOfBlood;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.ToolMaterial;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.function.Supplier;


public class TGItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, TheGraveyard.MOD_ID);
    private static final ThreadLocal<ResourceKey<Item>> REGISTERING_ITEM_ID = new ThreadLocal<>();

    public static Item.Properties properties() {
        return withItemId(new Item.Properties());
    }

    public static Item.Properties withItemId(Item.Properties properties) {
        ResourceKey<Item> itemId = REGISTERING_ITEM_ID.get();
        return itemId == null ? properties : properties.setId(itemId);
    }

    private static <T extends Item> DeferredHolder<Item, T> registerItem(String name, Supplier<? extends T> itemSupplier) {
        ResourceKey<Item> itemId = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, name));
        return ITEMS.register(name, () -> {
            REGISTERING_ITEM_ID.set(itemId);
            try {
                return itemSupplier.get();
            } finally {
                REGISTERING_ITEM_ID.remove();
            }
        });
    }

    public static final DeferredHolder<Item, Item> OSSUARY = registerItem("ossuary", () -> new BlockItem(TGBlocks.OSSUARY.get(), properties()));
    public static final DeferredHolder<Item, Item> INCARNATED_EVIL_MUSIC_DISC = registerItem("incarnated_evil_music_disc", () -> new Item(properties().stacksTo(1).jukeboxPlayable(ResourceKey.create(Registries.JUKEBOX_SONG, Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "incarnated_evil_music_disc")))));

    public static final DeferredHolder<Item, Item> SKELETON_CREEPER_SPAWN_EGG = registerItem("skeleton_creeper_spawn_egg", () -> new SpawnEggItem(properties().spawnEgg(TGEntities.SKELETON_CREEPER.get())));
    public static final DeferredHolder<Item, Item> ACOLYTE_SPAWN_EGG = registerItem("acolyte_spawn_egg", () -> new SpawnEggItem(properties().spawnEgg(TGEntities.ACOLYTE.get())));
    public static final DeferredHolder<Item, Item> GHOUL_SPAWN_EGG = registerItem("ghoul_spawn_egg", () -> new SpawnEggItem(properties().spawnEgg(TGEntities.GHOUL.get())));
    public static final DeferredHolder<Item, Item> REAPER_SPAWN_EGG = registerItem("reaper_spawn_egg", () -> new SpawnEggItem(properties().spawnEgg(TGEntities.REAPER.get())));
    public static final DeferredHolder<Item, Item> REVENANT_SPAWN_EGG = registerItem("revenant_spawn_egg", () -> new SpawnEggItem(properties().spawnEgg(TGEntities.REVENANT.get())));
    public static final DeferredHolder<Item, Item> NIGHTMARE_SPAWN_EGG = registerItem("nightmare_spawn_egg", () -> new SpawnEggItem(properties().spawnEgg(TGEntities.NIGHTMARE.get())));
    public static final DeferredHolder<Item, Item> LICH_SPAWN_EGG = registerItem("lich_spawn_egg", () -> new SpawnEggItem(properties().spawnEgg(TGEntities.LICH.get())));
    public static final DeferredHolder<Item, Item> NAMELESS_HANGED_SPAWN_EGG = registerItem("nameless_hanged_spawn_egg", () -> new SpawnEggItem(properties().spawnEgg(TGEntities.NAMELESS_HANGED.get())));
    public static final DeferredHolder<Item, Item> WRAITH_SPAWN_EGG = registerItem("wraith_spawn_egg", () -> new SpawnEggItem(properties().spawnEgg(TGEntities.WRAITH.get())));
    public static final DeferredHolder<Item, Item> CORRUPTED_PILLAGER_SPAWN_EGG = registerItem("corrupted_pillager_spawn_egg", () -> new SpawnEggItem(properties().spawnEgg(TGEntities.CORRUPTED_PILLAGER.get())));
    public static final DeferredHolder<Item, Item> CORRUPTED_VINDICATOR_SPAWN_EGG = registerItem("corrupted_vindicator_spawn_egg", () -> new SpawnEggItem(properties().spawnEgg(TGEntities.CORRUPTED_VINDICATOR.get())));

    public static final DeferredHolder<Item, Item> BONE_DAGGER = registerItem("bone_dagger", () -> new DaggerItem(ToolMaterial.STONE, 4, -2.0F, properties()));
    public static final DeferredHolder<Item, Item> DARK_IRON_INGOT = registerItem("dark_iron_ingot", () -> new Item(properties()));
    public static final DeferredHolder<Item, Item> CORRUPTION = registerItem("corruption", () -> new Item(properties()));

    public static final DeferredHolder<Item, Item> TG_ROOTED_DIRT = registerItem("tg_rooted_dirt", () -> new BlockItem(TGBlocks.TG_ROOTED_DIRT.get(), properties()));
    public static final DeferredHolder<Item, Item> TG_TUFF = registerItem("tg_tuff", () -> new BlockItem(TGBlocks.TG_TUFF.get(), properties()));
    public static final DeferredHolder<Item, Item> TG_MOSS_BLOCK = registerItem("tg_moss_block", () -> new BlockItem(TGBlocks.TG_MOSS_BLOCK.get(), properties()));
    public static final DeferredHolder<Item, Item> TG_DEEPSLATE = registerItem("tg_deepslate", () -> new BlockItem(TGBlocks.TG_DEEPSLATE.get(), properties()));

    // helper blocks that get don't get replaced on world generation, generate ores or generate trees on
    public static final DeferredHolder<Item, Item> TG_GRASS_BLOCK = registerItem("tg_grass_block", () -> new BlockItem(TGBlocks.TG_GRASS_BLOCK.get(), properties()));
    public static final DeferredHolder<Item, Item> TG_DIRT = registerItem("tg_dirt", () -> new BlockItem(TGBlocks.TG_DIRT.get(), properties()));
    public static final DeferredHolder<Item, Item> TG_COARSE_DIRT = registerItem("tg_coarse_dirt", () -> new BlockItem(TGBlocks.TG_COARSE_DIRT.get(), properties()));
    public static final DeferredHolder<Item, Item> TG_ANDESITE = registerItem("tg_andesite", () -> new BlockItem(TGBlocks.TG_ANDESITE.get(), properties()));
    public static final DeferredHolder<Item, Item> TG_GRANITE = registerItem("tg_granite", () -> new BlockItem(TGBlocks.TG_GRANITE.get(), properties()));
    public static final DeferredHolder<Item, Item> TG_DIORITE = registerItem("tg_diorite", () -> new BlockItem(TGBlocks.TG_DIORITE.get(), properties()));
    public static final DeferredHolder<Item, Item> TG_STONE = registerItem("tg_stone", () -> new BlockItem(TGBlocks.TG_STONE.get(), properties()));
    public static final DeferredHolder<Item, Item> TG_PODZOL = registerItem("tg_podzol", () -> new BlockItem(TGBlocks.TG_PODZOL.get(), properties()));


    public static final DeferredHolder<Item, Item> DARK_IRON_BARS = registerItem("dark_iron_bars", () -> new BlockItem(TGBlocks.DARK_IRON_BARS.get(), properties()));
    public static final DeferredHolder<Item, Item> SOUL_FIRE_BRAZIER = registerItem("soul_fire_brazier", () -> new BlockItem(TGBlocks.SOUL_FIRE_BRAZIER.get(), properties()));
    public static final DeferredHolder<Item, Item> FIRE_BRAZIER = registerItem("fire_brazier", () -> new BlockItem(TGBlocks.FIRE_BRAZIER.get(), properties()));
    public static final DeferredHolder<Item, Item> PEDESTAL = registerItem("pedestal", () -> new BlockItem(TGBlocks.PEDESTAL.get(), properties()));
    public static final DeferredHolder<Item, Item> CANDLE_HOLDER = registerItem("candle_holder", () -> new BlockItem(TGBlocks.CANDLE_HOLDER.get(), properties()));
    public static final DeferredHolder<Item, Item> DARK_IRON_TRAPDOOR = registerItem("dark_iron_trapdoor", () -> new BlockItem(TGBlocks.DARK_IRON_TRAPDOOR.get(), properties()));
    public static final DeferredHolder<Item, Item> DARK_IRON_DOOR = registerItem("dark_iron_door", () -> new BlockItem(TGBlocks.DARK_IRON_DOOR.get(), properties()));
    public static final DeferredHolder<Item, Item> DARK_IRON_BLOCK = registerItem("dark_iron_block", () -> new BlockItem(TGBlocks.DARK_IRON_BLOCK.get(), properties()));

    public static final DeferredHolder<Item, Item> SKULL_WITH_RIB_CAGE = registerItem("skull_with_rib_cage", () -> new BlockItem(TGBlocks.SKULL_WITH_RIB_CAGE.get(), properties()));
    public static final DeferredHolder<Item, Item> LEANING_SKELETON = registerItem("leaning_skeleton", () -> new BlockItem(TGBlocks.LEANING_SKELETON.get(), properties()));
    public static final DeferredHolder<Item, Item> SKULL_PILE = registerItem("skull_pile", () -> new BlockItem(TGBlocks.SKULL_PILE.get(), properties()));
    public static final DeferredHolder<Item, Item> LYING_SKELETON = registerItem("lying_skeleton", () -> new BlockItem(TGBlocks.LYING_SKELETON.get(), properties()));
    public static final DeferredHolder<Item, Item> WITHER_SKULL_WITH_RIB_CAGE = registerItem("wither_skull_with_rib_cage", () -> new BlockItem(TGBlocks.WITHER_SKULL_WITH_RIB_CAGE.get(), properties()));
    public static final DeferredHolder<Item, Item> LEANING_WITHER_SKELETON = registerItem("leaning_wither_skeleton", () -> new BlockItem(TGBlocks.LEANING_WITHER_SKELETON.get(), properties()));
    public static final DeferredHolder<Item, Item> WITHER_SKULL_PILE = registerItem("wither_skull_pile", () -> new BlockItem(TGBlocks.WITHER_SKULL_PILE.get(), properties()));
    public static final DeferredHolder<Item, Item> LYING_WITHER_SKELETON = registerItem("lying_wither_skeleton", () -> new BlockItem(TGBlocks.LYING_WITHER_SKELETON.get(), properties()));
    public static final DeferredHolder<Item, Item> CREEPER_SKELETON = registerItem("creeper_skeleton", () -> new BlockItem(TGBlocks.CREEPER_SKELETON.get(), properties()));
    public static final DeferredHolder<Item, Item> SKELETON_HAND = registerItem("skeleton_hand", () -> new BlockItem(TGBlocks.SKELETON_HAND.get(), properties()));
    public static final DeferredHolder<Item, Item> WITHER_SKELETON_HAND = registerItem("wither_skeleton_hand", () -> new BlockItem(TGBlocks.WITHER_SKELETON_HAND.get(), properties()));
    public static final DeferredHolder<Item, Item> HANGED_SKELETON = registerItem("hanged_skeleton", () -> new BlockItem(TGBlocks.HANGED_SKELETON.get(), properties()));
    public static final DeferredHolder<Item, Item> HANGED_WITHER_SKELETON = registerItem("hanged_wither_skeleton", () -> new BlockItem(TGBlocks.HANGED_WITHER_SKELETON.get(), properties()));

    public static final DeferredHolder<Item, Item> VASE_BLOCK = registerItem("vase_block", () -> new BlockItem(TGBlocks.VASE_BLOCK.get(), properties()));

    public static final DeferredHolder<Item, Item> GRAVESTONE = registerItem("gravestone", () -> new BlockItem(TGBlocks.GRAVESTONE.get(), properties()));
    public static final DeferredHolder<Item, Item> COBBLESTONE_GRAVESTONE = registerItem( "cobblestone_gravestone", () -> new BlockItem(TGBlocks.COBBLESTONE_GRAVESTONE.get(), properties()));
    public static final DeferredHolder<Item, Item> MOSSY_COBBLESTONE_GRAVESTONE = registerItem("mossy_cobblestone_gravestone", () -> new BlockItem(TGBlocks.MOSSY_COBBLESTONE_GRAVESTONE.get(), properties()));
    public static final DeferredHolder<Item, Item> DEEPSLATE_GRAVESTONE = registerItem("deepslate_gravestone", () -> new BlockItem(TGBlocks.DEEPSLATE_GRAVESTONE.get(), properties()));
    public static final DeferredHolder<Item, Item> BLACKSTONE_GRAVESTONE = registerItem("blackstone_gravestone", () -> new BlockItem(TGBlocks.BLACKSTONE_GRAVESTONE.get(), properties()));
    public static final DeferredHolder<Item, Item> CRACKED_BLACKSTONE_GRAVESTONE = registerItem("cracked_blackstone_gravestone", () -> new BlockItem(TGBlocks.CRACKED_BLACKSTONE_GRAVESTONE.get(), properties()));
    public static final DeferredHolder<Item, Item> STONE_BRICKS_GRAVESTONE = registerItem("stone_bricks_gravestone", () -> new BlockItem(TGBlocks.STONE_BRICKS_GRAVESTONE.get(), properties()));
    public static final DeferredHolder<Item, Item> MOSSY_STONE_BRICKS_GRAVESTONE = registerItem("mossy_stone_bricks_gravestone", () -> new BlockItem(TGBlocks.MOSSY_STONE_BRICKS_GRAVESTONE.get(), properties()));
    public static final DeferredHolder<Item, Item> BRICKS_GRAVESTONE = registerItem("bricks_gravestone", () -> new BlockItem(TGBlocks.BRICKS_GRAVESTONE.get(), properties()));
    public static final DeferredHolder<Item, Item> GILDED_BLACKSTONE_GRAVESTONE = registerItem("gilded_blackstone_gravestone", () -> new BlockItem(TGBlocks.GILDED_BLACKSTONE_GRAVESTONE.get(), properties()));
    public static final DeferredHolder<Item, Item> SANDSTONE_GRAVESTONE = registerItem("sandstone_gravestone", () -> new BlockItem(TGBlocks.SANDSTONE_GRAVESTONE.get(), properties()));
    public static final DeferredHolder<Item, Item> RED_SANDSTONE_GRAVESTONE = registerItem("red_sandstone_gravestone", () -> new BlockItem(TGBlocks.RED_SANDSTONE_GRAVESTONE.get(), properties()));
    public static final DeferredHolder<Item, Item> QUARTZ_BRICKS_GRAVESTONE = registerItem("quartz_bricks_gravestone", () -> new BlockItem(TGBlocks.QUARTZ_BRICKS_GRAVESTONE.get(), properties()));

    public static final DeferredHolder<Item, Item> BLACK_URN = registerItem("black_urn", () -> new BlockItem(TGBlocks.BLACK_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> BROWN_URN = registerItem("brown_urn", () -> new BlockItem(TGBlocks.BROWN_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> WHITE_URN = registerItem("white_urn", () -> new BlockItem(TGBlocks.WHITE_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> GRAY_URN = registerItem("gray_urn", () -> new BlockItem(TGBlocks.GRAY_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> LIGHT_GRAY_URN = registerItem("light_gray_urn", () -> new BlockItem(TGBlocks.LIGHT_GRAY_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> BLUE_URN = registerItem("blue_urn", () -> new BlockItem(TGBlocks.BLUE_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> CYAN_URN = registerItem("cyan_urn", () -> new BlockItem(TGBlocks.CYAN_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> LIGHT_BLUE_URN = registerItem("light_blue_urn", () -> new BlockItem(TGBlocks.LIGHT_BLUE_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> RED_URN = registerItem("red_urn", () -> new BlockItem(TGBlocks.RED_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> ORANGE_URN = registerItem("orange_urn", () -> new BlockItem(TGBlocks.ORANGE_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> YELLOW_URN = registerItem("yellow_urn", () -> new BlockItem(TGBlocks.YELLOW_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> PINK_URN = registerItem("pink_urn", () -> new BlockItem(TGBlocks.PINK_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> MAGENTA_URN = registerItem("magenta_urn", () -> new BlockItem(TGBlocks.MAGENTA_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> PURPLE_URN = registerItem("purple_urn", () -> new BlockItem(TGBlocks.PURPLE_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> GREEN_URN = registerItem("green_urn", () -> new BlockItem(TGBlocks.GREEN_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> LIME_URN = registerItem("lime_urn", () -> new BlockItem(TGBlocks.LIME_URN.get(), properties()));

    public static final DeferredHolder<Item, Item> SMALL_BLACK_URN = registerItem("small_black_urn", () -> new BlockItem(TGBlocks.SMALL_BLACK_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> SMALL_BROWN_URN = registerItem("small_brown_urn", () -> new BlockItem(TGBlocks.SMALL_BROWN_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> SMALL_WHITE_URN = registerItem("small_white_urn", () -> new BlockItem(TGBlocks.SMALL_WHITE_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> SMALL_GRAY_URN = registerItem("small_gray_urn", () -> new BlockItem(TGBlocks.SMALL_GRAY_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> SMALL_LIGHT_GRAY_URN = registerItem("small_light_gray_urn", () -> new BlockItem(TGBlocks.SMALL_LIGHT_GRAY_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> SMALL_BLUE_URN = registerItem("small_blue_urn", () -> new BlockItem(TGBlocks.SMALL_BLUE_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> SMALL_CYAN_URN = registerItem("small_cyan_urn", () -> new BlockItem(TGBlocks.SMALL_CYAN_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> SMALL_LIGHT_BLUE_URN = registerItem("small_light_blue_urn", () -> new BlockItem(TGBlocks.SMALL_LIGHT_BLUE_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> SMALL_RED_URN = registerItem("small_red_urn", () -> new BlockItem(TGBlocks.SMALL_RED_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> SMALL_ORANGE_URN = registerItem("small_orange_urn", () -> new BlockItem(TGBlocks.SMALL_ORANGE_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> SMALL_YELLOW_URN = registerItem("small_yellow_urn", () -> new BlockItem(TGBlocks.SMALL_YELLOW_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> SMALL_PINK_URN = registerItem("small_pink_urn", () -> new BlockItem(TGBlocks.SMALL_PINK_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> SMALL_MAGENTA_URN = registerItem("small_magenta_urn", () -> new BlockItem(TGBlocks.SMALL_MAGENTA_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> SMALL_PURPLE_URN = registerItem("small_purple_urn", () -> new BlockItem(TGBlocks.SMALL_PURPLE_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> SMALL_GREEN_URN = registerItem("small_green_urn", () -> new BlockItem(TGBlocks.SMALL_GREEN_URN.get(), properties()));
    public static final DeferredHolder<Item, Item> SMALL_LIME_URN = registerItem("small_lime_urn", () -> new BlockItem(TGBlocks.SMALL_LIME_URN.get(), properties()));

    public static final DeferredHolder<Item, Item> SARCOPHAGUS = registerItem("sarcophagus", () -> new BlockItem(TGBlocks.SARCOPHAGUS.get(), properties()));
    public static final DeferredHolder<Item, Item> OAK_COFFIN = registerItem("oak_coffin", () -> new BlockItem(TGBlocks.OAK_COFFIN.get(), properties()));
    public static final DeferredHolder<Item, Item> SPRUCE_COFFIN = registerItem("spruce_coffin", () -> new BlockItem(TGBlocks.SPRUCE_COFFIN.get(), properties()));
    public static final DeferredHolder<Item, Item> BIRCH_COFFIN = registerItem("birch_coffin", () -> new BlockItem(TGBlocks.BIRCH_COFFIN.get(), properties()));
    public static final DeferredHolder<Item, Item> DARK_OAK_COFFIN = registerItem("dark_oak_coffin", () -> new BlockItem(TGBlocks.DARK_OAK_COFFIN.get(), properties()));
    public static final DeferredHolder<Item, Item> JUNGLE_COFFIN = registerItem("jungle_coffin", () -> new BlockItem(TGBlocks.JUNGLE_COFFIN.get(), properties()));
    public static final DeferredHolder<Item, Item> ACACIA_COFFIN = registerItem("acacia_coffin", () -> new BlockItem(TGBlocks.ACACIA_COFFIN.get(), properties()));
    public static final DeferredHolder<Item, Item> WARPED_COFFIN = registerItem("warped_coffin", () -> new BlockItem(TGBlocks.WARPED_COFFIN.get(), properties()));
    public static final DeferredHolder<Item, Item> CRIMSON_COFFIN = registerItem("crimson_coffin", () -> new BlockItem(TGBlocks.CRIMSON_COFFIN.get(), properties()));
    public static final DeferredHolder<Item, Item> MANGROVE_COFFIN = registerItem("mangrove_coffin", () -> new BlockItem(TGBlocks.MANGROVE_COFFIN.get(), properties()));
    public static final DeferredHolder<Item, Item> BAMBOO_COFFIN = registerItem("bamboo_coffin", () -> new BlockItem(TGBlocks.BAMBOO_COFFIN.get(), properties()));
    public static final DeferredHolder<Item, Item> CHERRY_COFFIN = registerItem("cherry_coffin", () -> new BlockItem(TGBlocks.CHERRY_COFFIN.get(), properties()));

    public static final DeferredHolder<Item, Item> SARCOPHAGUS_LID = registerItem("sarcophagus_lid", () -> new Item(properties()));
    public static final DeferredHolder<Item, Item> SARCOPHAGUS_BASE = registerItem("sarcophagus_base", () -> new Item(properties()));
    public static final DeferredHolder<Item, Item> DARK_OAK_COFFIN_LID = registerItem("dark_oak_coffin_lid", () -> new Item(properties()));
    public static final DeferredHolder<Item, Item> DARK_OAK_COFFIN_BASE = registerItem("dark_oak_coffin_base", () -> new Item(properties()));
    public static final DeferredHolder<Item, Item> OAK_COFFIN_LID = registerItem("oak_coffin_lid", () -> new Item(properties()));
    public static final DeferredHolder<Item, Item> OAK_COFFIN_BASE = registerItem("oak_coffin_base", () -> new Item(properties()));
    public static final DeferredHolder<Item, Item> BIRCH_COFFIN_LID = registerItem("birch_coffin_lid", () -> new Item(properties()));
    public static final DeferredHolder<Item, Item> BIRCH_COFFIN_BASE = registerItem("birch_coffin_base", () -> new Item(properties()));
    public static final DeferredHolder<Item, Item> JUNGLE_COFFIN_LID = registerItem("jungle_coffin_lid", () -> new Item(properties()));
    public static final DeferredHolder<Item, Item> JUNGLE_COFFIN_BASE = registerItem("jungle_coffin_base", () -> new Item(properties()));
    public static final DeferredHolder<Item, Item> ACACIA_COFFIN_LID = registerItem("acacia_coffin_lid", () -> new Item(properties()));
    public static final DeferredHolder<Item, Item> ACACIA_COFFIN_BASE = registerItem("acacia_coffin_base", () -> new Item(properties()));
    public static final DeferredHolder<Item, Item> SPRUCE_COFFIN_LID = registerItem("spruce_coffin_lid", () -> new Item(properties()));
    public static final DeferredHolder<Item, Item> SPRUCE_COFFIN_BASE = registerItem("spruce_coffin_base", () -> new Item(properties()));
    public static final DeferredHolder<Item, Item> WARPED_COFFIN_LID = registerItem("warped_coffin_lid", () -> new Item(properties()));
    public static final DeferredHolder<Item, Item> WARPED_COFFIN_BASE = registerItem("warped_coffin_base", () -> new Item(properties()));
    public static final DeferredHolder<Item, Item> CRIMSON_COFFIN_LID = registerItem("crimson_coffin_lid", () -> new Item(properties()));
    public static final DeferredHolder<Item, Item> CRIMSON_COFFIN_BASE = registerItem("crimson_coffin_base", () -> new Item(properties()));
    public static final DeferredHolder<Item, Item> MANGROVE_COFFIN_LID = registerItem("mangrove_coffin_lid", () -> new Item(properties()));
    public static final DeferredHolder<Item, Item> MANGROVE_COFFIN_BASE = registerItem("mangrove_coffin_base", () -> new Item(properties()));
    public static final DeferredHolder<Item, Item> BAMBOO_COFFIN_LID = registerItem("bamboo_coffin_lid", () -> new Item(properties()));
    public static final DeferredHolder<Item, Item> BAMBOO_COFFIN_BASE = registerItem("bamboo_coffin_base", () -> new Item(properties()));
    public static final DeferredHolder<Item, Item> CHERRY_COFFIN_LID = registerItem("cherry_coffin_lid", () -> new Item(properties()));
    public static final DeferredHolder<Item, Item> CHERRY_COFFIN_BASE = registerItem("cherry_coffin_base", () -> new Item(properties()));

    public static final DeferredHolder<Item, Item> VIAL_OF_BLOOD = registerItem("vial_of_blood", VialOfBlood::new);

    public static final DeferredHolder<Item, Item> TORSO_PILE = registerItem("torso_pile", () -> new BlockItem(TGBlocks.TORSO_PILE.get(), properties()));
    public static final DeferredHolder<Item, Item> WITHER_TORSO_PILE = registerItem("wither_torso_pile", () -> new BlockItem(TGBlocks.WITHER_TORSO_PILE.get(), properties()));
    public static final DeferredHolder<Item, Item> SKULL_ON_PIKE = registerItem("skull_on_pike", () -> new BlockItem(TGBlocks.SKULL_ON_PIKE.get(), properties()));
    public static final DeferredHolder<Item, Item> WITHER_SKULL_ON_PIKE = registerItem("wither_skull_on_pike", () -> new BlockItem(TGBlocks.WITHER_SKULL_ON_PIKE.get(), properties()));
    public static final DeferredHolder<Item, Item> BONE_REMAINS = registerItem("bone_remains", () -> new BlockItem(TGBlocks.BONE_REMAINS.get(), properties()));
    public static final DeferredHolder<Item, Item> WITHER_BONE_REMAINS = registerItem("wither_bone_remains", () -> new BlockItem(TGBlocks.WITHER_BONE_REMAINS.get(), properties()));
    public static final DeferredHolder<Item, Item> LATERALLY_LYING_SKELETON = registerItem("laterally_lying_skeleton", () -> new BlockItem(TGBlocks.LATERALLY_LYING_SKELETON.get(), properties()));
    public static final DeferredHolder<Item, Item> LATERALLY_LYING_WITHER_SKELETON = registerItem("laterally_lying_wither_skeleton", () -> new BlockItem(TGBlocks.LATERALLY_LYING_WITHER_SKELETON.get(), properties()));

    public static final DeferredHolder<Item, Item> WHITE_BONE_STAFF = registerItem("white_bone_staff", () -> new BoneStaffItem((byte) 1));
    public static final DeferredHolder<Item, Item> BLACK_BONE_STAFF = registerItem("black_bone_staff", () -> new BoneStaffItem((byte) 2));
    public static final DeferredHolder<Item, Item> RED_BONE_STAFF = registerItem("red_bone_staff", () -> new BoneStaffItem((byte) 3));
    public static final DeferredHolder<Item, Item> CYAN_BONE_STAFF = registerItem("cyan_bone_staff", () -> new BoneStaffItem((byte) 4));
    public static final DeferredHolder<Item, Item> PURPLE_BONE_STAFF = registerItem("purple_bone_staff", () -> new BoneStaffItem((byte) 5));


    public static final DeferredHolder<Item, Item> ALTAR = registerItem("altar", () -> new BlockItem(TGBlocks.ALTAR.get(), properties()));
    public static final DeferredHolder<Item, Item> ALTAR_SIDE = registerItem("altar_side", () -> new BlockItem(TGBlocks.ALTAR_SIDE.get(), properties()));
    public static final DeferredHolder<Item, Item> ALTAR_CORNER = registerItem("altar_corner", () -> new BlockItem(TGBlocks.ALTAR_CORNER.get(), properties()));
    public static final DeferredHolder<Item, Item> ALTAR_CENTER = registerItem("altar_center", () -> new BlockItem(TGBlocks.ALTAR_CENTER.get(), properties()));
    public static final DeferredHolder<Item, Item> UPPER_BONE_STAFF = registerItem("upper_bone_staff", () -> new BlockItem(TGBlocks.UPPER_BONE_STAFF.get(), properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> MIDDLE_BONE_STAFF = registerItem("middle_bone_staff", () -> new BlockItem(TGBlocks.MIDDLE_BONE_STAFF.get(), properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> LOWER_BONE_STAFF = registerItem("lower_bone_staff", () -> new BlockItem(TGBlocks.LOWER_BONE_STAFF.get(), properties().stacksTo(1)));


}

