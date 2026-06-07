package com.finallion.graveyard.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;

import java.util.List;

public class VialOfBlood extends Item {
    private static final String BLOOD_KEY = "Blood";

    public VialOfBlood(Properties properties) {
        super(properties);
    }

    public static float getBlood(ItemStack stack) {
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        return customData.isEmpty() || !customData.copyTag().contains(BLOOD_KEY) ? 0.1F : customData.copyTag().getFloat(BLOOD_KEY);
    }

    public static void setBlood(ItemStack stack, float blood) {
        if (blood < 0.9F) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putFloat(BLOOD_KEY, blood));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        float blood = customData.isEmpty() || !customData.copyTag().contains(BLOOD_KEY) ? 0.0F : customData.copyTag().getFloat(BLOOD_KEY);
        if (blood > 0.8F && blood < 0.9F) {
            tooltip.add(Component.translatable("Blood level: full").withStyle(ChatFormatting.GRAY));
        } else {
            int level = (int) (blood * 10);
            tooltip.add(Component.translatable("Blood level: " + (level == 0 ? "1" : level) + "/8").withStyle(ChatFormatting.GRAY));
        }
    }
}
