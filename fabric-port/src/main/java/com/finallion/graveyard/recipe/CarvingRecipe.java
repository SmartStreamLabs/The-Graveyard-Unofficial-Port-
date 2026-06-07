package com.finallion.graveyard.recipe;

import com.finallion.graveyard.TheGraveyard;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;

public abstract class CarvingRecipe implements Recipe<SingleRecipeInput> {
    protected final Ingredient ingredient;
    protected final ItemStack result;
    private final RecipeType<? extends Recipe<SingleRecipeInput>> type;
    private final RecipeSerializer<? extends Recipe<SingleRecipeInput>> serializer;
    protected final ResourceLocation id;
    protected final String group;

    public CarvingRecipe(RecipeType<? extends Recipe<SingleRecipeInput>> type, RecipeSerializer<? extends Recipe<SingleRecipeInput>> serializer, ResourceLocation id, String group, Ingredient ingredient, ItemStack result) {
        this.type = type;
        this.serializer = serializer;
        this.id = id;
        this.group = group;
        this.ingredient = ingredient;
        this.result = result;
    }

    public RecipeType<? extends Recipe<SingleRecipeInput>> getType() {
        return type;
    }

    public RecipeSerializer<? extends Recipe<SingleRecipeInput>> getSerializer() {
        return serializer;
    }

    public ResourceLocation getId() {
        return id;
    }

    @Override
    public String getGroup() {
        return group;
    }

    public ItemStack getResultItem(HolderLookup.Provider provider) {
        return result.copy();
    }

    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> ingredients = NonNullList.create();
        ingredients.add(ingredient);
        return ingredients;
    }

    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider provider) {
        return result.copy();
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    public static final class Serializer {
        public static <T extends CarvingRecipe> RecipeSerializer<T> create(SingleItemMaker<T> factory) {
            MapCodec<T> codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Codec.STRING.optionalFieldOf("group", "").forGetter(recipe -> recipe.group),
                    Ingredient.CODEC.fieldOf("ingredient").forGetter(recipe -> recipe.ingredient),
                    ResourceLocation.CODEC.fieldOf("result").forGetter(recipe -> BuiltInRegistries.ITEM.getKey(recipe.result.getItem())),
                    Codec.INT.optionalFieldOf("count", 1).forGetter(recipe -> recipe.result.getCount())
            ).apply(instance, (group, ingredient, result, count) -> factory.create(
                    ResourceLocation.fromNamespaceAndPath(TheGraveyard.MOD_ID, "ossuary_carving"),
                    group,
                    ingredient,
                    new ItemStack(BuiltInRegistries.ITEM.get(result), count)
            )));
            StreamCodec<RegistryFriendlyByteBuf, T> streamCodec = StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    recipe -> recipe.group,
                    Ingredient.CONTENTS_STREAM_CODEC,
                    recipe -> recipe.ingredient,
                    ItemStack.STREAM_CODEC,
                    recipe -> recipe.result,
                    (group, ingredient, result) -> factory.create(
                            ResourceLocation.fromNamespaceAndPath(TheGraveyard.MOD_ID, "ossuary_carving"),
                            group,
                            ingredient,
                            result
                    )
            );

            return new RecipeSerializer<>() {
                @Override
                public MapCodec<T> codec() {
                    return codec;
                }

                @Override
                public StreamCodec<RegistryFriendlyByteBuf, T> streamCodec() {
                    return streamCodec;
                }
            };
        }

        interface SingleItemMaker<T extends CarvingRecipe> {
            T create(ResourceLocation id, String group, Ingredient ingredient, ItemStack result);
        }

        private Serializer() {
        }
    }
}
