package com.finallion.graveyard.item;

import com.finallion.graveyard.init.TGItems;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;
import java.util.List;

public class VialOfBlood extends Item {
    private static final String BlOOD_KEY = "Blood";

    public VialOfBlood() {
        super(TGItems.properties().stacksTo(1));
    }

    public static float getBlood(ItemStack stack) {
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        if (customData.isEmpty()) {
            return 0.1F;
        } else {
            return customData.copyTag().getFloatOr(BlOOD_KEY, 0.1F);
        }
    }

    public static void setBlood(ItemStack stack, float blood) {
        if (blood < 0.9F) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putFloat(BlOOD_KEY, blood));
        }
    }


    @Override
    public void appendHoverText(ItemStack stack, TooltipContext tooltipContext, TooltipDisplay tooltipDisplay, Consumer<Component> tooltip, TooltipFlag context) {
        float blood = 0;
        if (stack.has(DataComponents.CUSTOM_DATA)) {
            blood = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getFloatOr(BlOOD_KEY, 0.0F);
        }

        if (blood > 0.8F && blood < 0.9F) {
            tooltip.accept(Component.translatable("Blood level: full").withStyle(ChatFormatting.GRAY));
        } else {
            int level = (int)(blood * 10);
            if (level == 0) {
                tooltip.accept(Component.translatable("Blood level: 1/8").withStyle(ChatFormatting.GRAY));
            } else {
                tooltip.accept(Component.translatable("Blood level: " + level + "/8").withStyle(ChatFormatting.GRAY));
            }
        }

    }
}

