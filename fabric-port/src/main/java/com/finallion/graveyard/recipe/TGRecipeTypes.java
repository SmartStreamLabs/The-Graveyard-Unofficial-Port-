package com.finallion.graveyard.recipe;

import com.finallion.graveyard.TheGraveyard;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public final class TGRecipeTypes {
    public static final RecipeType<OssuaryRecipe> OSSUARY_CARVING = Type.INSTANCE;
    public static RecipeSerializer<OssuaryRecipe> OSSUARY_CARVING_SERIALIZER;

    private static boolean registered;

    public static void register() {
        if (registered) {
            return;
        }

        Registry.register(BuiltInRegistries.RECIPE_TYPE, Type.ID, OSSUARY_CARVING);
        OSSUARY_CARVING_SERIALIZER = Registry.register(
                BuiltInRegistries.RECIPE_SERIALIZER,
                Type.ID,
                CarvingRecipe.Serializer.create(OssuaryRecipe::new)
        );
        registered = true;
    }

    public static final class Type implements RecipeType<OssuaryRecipe> {
        private static final Type INSTANCE = new Type();
        public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(TheGraveyard.MOD_ID, "ossuary_carving");

        private Type() {
        }
    }

    private TGRecipeTypes() {
    }
}
