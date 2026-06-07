package com.finallion.graveyard.fabric.registry;

import com.finallion.graveyard.fabric.TheGraveyardFabric;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

public final class TGFabricCreativeTabs {
    private static final List<String> CREATIVE_ORDER = List.of(
            "incarnated_evil_music_disc", "corruption", "dark_iron_block", "dark_iron_ingot",
            "dark_iron_door", "dark_iron_trapdoor", "dark_iron_bars", "soul_fire_brazier",
            "fire_brazier", "pedestal", "candle_holder", "gravestone", "cobblestone_gravestone",
            "mossy_cobblestone_gravestone", "deepslate_gravestone", "blackstone_gravestone",
            "gilded_blackstone_gravestone", "cracked_blackstone_gravestone", "stone_bricks_gravestone",
            "mossy_stone_bricks_gravestone", "bricks_gravestone", "quartz_bricks_gravestone",
            "red_sandstone_gravestone", "sandstone_gravestone", "skull_with_rib_cage",
            "leaning_skeleton", "skull_pile", "lying_skeleton", "wither_skull_with_rib_cage",
            "leaning_wither_skeleton", "wither_skull_pile", "lying_wither_skeleton",
            "creeper_skeleton", "skeleton_hand", "wither_skeleton_hand", "torso_pile",
            "wither_torso_pile", "skull_on_pike", "wither_skull_on_pike", "bone_remains",
            "wither_bone_remains", "laterally_lying_skeleton", "laterally_lying_wither_skeleton",
            "hanged_skeleton", "hanged_wither_skeleton", "ossuary", "black_urn", "gray_urn",
            "light_gray_urn", "white_urn", "light_blue_urn", "blue_urn", "cyan_urn",
            "green_urn", "lime_urn", "pink_urn", "magenta_urn", "purple_urn", "red_urn",
            "orange_urn", "yellow_urn", "brown_urn", "small_black_urn", "small_gray_urn",
            "small_light_gray_urn", "small_white_urn", "small_light_blue_urn", "small_blue_urn",
            "small_cyan_urn", "small_green_urn", "small_lime_urn", "small_pink_urn",
            "small_magenta_urn", "small_purple_urn", "small_red_urn", "small_orange_urn",
            "small_yellow_urn", "small_brown_urn", "vase_block", "sarcophagus", "oak_coffin",
            "dark_oak_coffin", "spruce_coffin", "birch_coffin", "jungle_coffin", "acacia_coffin",
            "warped_coffin", "crimson_coffin", "mangrove_coffin", "bamboo_coffin",
            "cherry_coffin", "skeleton_creeper_spawn_egg", "acolyte_spawn_egg", "ghoul_spawn_egg",
            "reaper_spawn_egg", "revenant_spawn_egg", "nightmare_spawn_egg",
            "corrupted_vindicator_spawn_egg", "corrupted_pillager_spawn_egg", "wraith_spawn_egg",
            "lich_spawn_egg", "nameless_hanged_spawn_egg", "bone_dagger", "white_bone_staff",
            "black_bone_staff", "red_bone_staff", "cyan_bone_staff", "purple_bone_staff",
            "altar", "altar_side", "altar_corner", "altar_center", "upper_bone_staff",
            "middle_bone_staff", "lower_bone_staff", "vial_of_blood"
    );

    public static CreativeModeTab GROUP;
    public static final ResourceKey<CreativeModeTab> GROUP_KEY = ResourceKey.create(Registries.CREATIVE_MODE_TAB, id("group"));

    public static void register() {
        if (GROUP != null) {
            return;
        }

        TGFabricItems.register();
        GROUP = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, GROUP_KEY.location(),
                FabricItemGroup.builder()
                        .icon(() -> new ItemStack(Items.SKELETON_SKULL))
                        .title(Component.literal("The Graveyard"))
                        .build());
        ItemGroupEvents.modifyEntriesEvent(GROUP_KEY).register(output -> {
            for (String path : CREATIVE_ORDER) {
                Item item = TGFabricItems.get(path);
                if (item == null) {
                    throw new IllegalStateException("Missing Graveyard creative tab item: " + path);
                }
                output.accept(item);
            }
        });

        TheGraveyardFabric.LOGGER.info("Registered Graveyard Fabric creative tab with {} entries.", CREATIVE_ORDER.size());
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(TheGraveyardFabric.MOD_ID, path);
    }

    private TGFabricCreativeTabs() {
    }
}
