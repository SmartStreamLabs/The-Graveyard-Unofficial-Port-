package com.finallion.graveyard.fabric.registry;

import com.finallion.graveyard.fabric.TheGraveyardFabric;
import com.finallion.graveyard.item.BoneStaffItem;
import com.finallion.graveyard.item.DaggerItem;
import com.finallion.graveyard.item.VialOfBlood;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.component.CustomData;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

public final class TGFabricItems {
    public static final Map<String, Item> ITEMS = new LinkedHashMap<>();

    public static void register() {
        if (!ITEMS.isEmpty()) {
            return;
        }

        TGFabricBlocks.register();
        TGFabricEntities.register();
        for (String path : TGFabricRegistryIds.ITEM_IDS) {
            ITEMS.put(path, Registry.register(BuiltInRegistries.ITEM, id(path), create(path)));
        }

        TheGraveyardFabric.LOGGER.info("Registered {} Graveyard Fabric items.", ITEMS.size());
    }

    public static Item get(String path) {
        return ITEMS.get(path);
    }

    private static Item create(String path) {
        String entityId = TGFabricEntities.spawnEggEntityId(path);
        if (entityId != null) {
            EntityType<? extends Mob> entityType = (EntityType<? extends Mob>) (EntityType<?>) TGFabricEntities.get(entityId);
            return new SpawnEggItem(entityType, 0x2b2b2b, 0x8a8a8a, properties(path));
        }

        if (TGFabricBlocks.BLOCKS.containsKey(path)) {
            return new BlockItem(TGFabricBlocks.get(path), properties(path));
        }

        return switch (path) {
            case "incarnated_evil_music_disc" -> new Item(properties(path).stacksTo(1).jukeboxPlayable(ResourceKey.create(Registries.JUKEBOX_SONG, id("incarnated_evil_music_disc"))));
            case "bone_dagger" -> new DaggerItem(Tiers.STONE, 4.0F, -2.0F, properties(path));
            case "white_bone_staff" -> new BoneStaffItem((byte) 0, properties(path).stacksTo(1));
            case "black_bone_staff" -> new BoneStaffItem((byte) 1, properties(path).stacksTo(1));
            case "red_bone_staff" -> new BoneStaffItem((byte) 2, properties(path).stacksTo(1));
            case "cyan_bone_staff" -> new BoneStaffItem((byte) 3, properties(path).stacksTo(1));
            case "purple_bone_staff" -> new BoneStaffItem((byte) 4, properties(path).stacksTo(1));
            case "vial_of_blood" -> new VialOfBlood(properties(path).stacksTo(1));
            default -> new Item(properties(path));
        };
    }

    private static Item.Properties properties(String path) {
        return new Item.Properties();
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(TheGraveyardFabric.MOD_ID, path);
    }

    private TGFabricItems() {
    }
}

class FabricVialOfBlood extends Item {
    private static final String BLOOD_KEY = "Blood";

    FabricVialOfBlood(Properties properties) {
        super(properties);
    }

    static float getBlood(ItemStack stack) {
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        return customData.isEmpty() || !customData.copyTag().contains(BLOOD_KEY) ? 0.1F : customData.copyTag().getFloat(BLOOD_KEY);
    }

    static void setBlood(ItemStack stack, float blood) {
        if (blood < 0.9F) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putFloat(BLOOD_KEY, blood));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        float blood = tag.contains(BLOOD_KEY) ? tag.getFloat(BLOOD_KEY) : 0.0F;
        if (blood > 0.8F && blood < 0.9F) {
            tooltip.add(Component.translatable("Blood level: full").withStyle(ChatFormatting.GRAY));
            return;
        }

        int level = (int) (blood * 10);
        tooltip.add(Component.translatable("Blood level: " + (level == 0 ? "1" : level) + "/8").withStyle(ChatFormatting.GRAY));
    }
}
