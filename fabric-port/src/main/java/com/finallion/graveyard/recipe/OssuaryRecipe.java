package com.finallion.graveyard.recipe;

import com.finallion.graveyard.fabric.registry.TGFabricBlocks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

public class OssuaryRecipe extends CarvingRecipe {
    public OssuaryRecipe(ResourceLocation id, String group, Ingredient ingredient, ItemStack result) {
        super(TGRecipeTypes.OSSUARY_CARVING, TGRecipeTypes.OSSUARY_CARVING_SERIALIZER, id, group, ingredient, result);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return ingredient.test(input.item());
    }

    public ItemStack getToastSymbol() {
        TGFabricBlocks.register();
        return new ItemStack(TGFabricBlocks.get("leaning_skeleton"));
    }

    @Override
    public boolean isSpecial() {
        return true;
    }
}
