package com.finallion.graveyard.recipe;

import net.minecraft.core.registries.Registries;

import com.finallion.graveyard.TheGraveyard;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class TGRecipeTypes {

    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, TheGraveyard.MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, TheGraveyard.MOD_ID);

    public final static DeferredHolder<RecipeType<?>, RecipeType<OssuaryRecipe>> OSSUARY_CARVING = RECIPE_TYPES.register("ossuary_carving", () ->
            Type.INSTANCE
    );

    public final static DeferredHolder<RecipeSerializer<?>, RecipeSerializer<OssuaryRecipe>> OSSUARY_CARVING_SERIALIZER = RECIPE_SERIALIZERS.register("ossuary_carving", () ->
            CarvingRecipe.Serializer.create(OssuaryRecipe::new)
    );

    public static class Type implements RecipeType<OssuaryRecipe> {
        private Type() {
        }

        public static final Type INSTANCE = new Type();
        public static final Identifier IDENTIFIER = Identifier.parse("graveyard:ossuary_carving");
    }
}
