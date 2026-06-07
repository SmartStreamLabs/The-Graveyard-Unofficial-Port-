package com.finallion.graveyard.recipe;

import com.finallion.graveyard.TheGraveyard;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;

public abstract class CarvingRecipe implements Recipe<SingleRecipeInput> {
    protected final Ingredient ingredient;
    protected final ItemStackTemplate result;
    private final RecipeType<? extends Recipe<SingleRecipeInput>> type;
    private final RecipeSerializer<? extends Recipe<SingleRecipeInput>> serializer;
    protected final Identifier id;
    protected final String group;

    public CarvingRecipe(RecipeType<? extends Recipe<SingleRecipeInput>> p_44416_, RecipeSerializer<? extends Recipe<SingleRecipeInput>> p_44417_, Identifier p_44418_, String p_44419_, Ingredient p_44420_, ItemStackTemplate p_44421_) {
        this.type = p_44416_;
        this.serializer = p_44417_;
        this.id = p_44418_;
        this.group = p_44419_;
        this.ingredient = p_44420_;
        this.result = p_44421_;
    }

    public RecipeType<? extends Recipe<SingleRecipeInput>> getType() {
        return this.type;
    }

    public RecipeSerializer<? extends Recipe<SingleRecipeInput>> getSerializer() {
        return this.serializer;
    }

    public Identifier getId() {
        return this.id;
    }

    public String getGroup() {
        return this.group;
    }

    @Override
    public String group() {
        return this.group;
    }

    public ItemStack getResultItem(HolderLookup.Provider p_267052_) {
        return this.result.create();
    }

    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> nonnulllist = NonNullList.create();
        nonnulllist.add(this.ingredient);
        return nonnulllist;
    }

    public boolean canCraftInDimensions(int p_44424_, int p_44425_) {
        return true;
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.create(this.ingredient);
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.STONECUTTER;
    }

    @Override
    public ItemStack assemble(SingleRecipeInput p_44001_) {
        return this.result.create();
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    public static class Serializer {
        public static <T extends CarvingRecipe> RecipeSerializer<T> create(CarvingRecipe.Serializer.SingleItemMaker<T> factory) {
            MapCodec<T> codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Codec.STRING.optionalFieldOf("group", "").forGetter(recipe -> recipe.group),
                    Ingredient.CODEC.fieldOf("ingredient").forGetter(recipe -> recipe.ingredient),
                    Identifier.CODEC.fieldOf("result").forGetter(recipe -> BuiltInRegistries.ITEM.getKey(recipe.result.item().value())),
                    Codec.INT.optionalFieldOf("count", 1).forGetter(recipe -> recipe.result.count())
            ).apply(instance, (group, ingredient, result, count) -> factory.create(
                    Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "ossuary_carving"),
                    group,
                    ingredient,
                    new ItemStackTemplate(BuiltInRegistries.ITEM.getValue(result), count)
            )));
            StreamCodec<RegistryFriendlyByteBuf, T> streamCodec = StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    recipe -> recipe.group,
                    Ingredient.CONTENTS_STREAM_CODEC,
                    recipe -> recipe.ingredient,
                    ItemStackTemplate.STREAM_CODEC,
                    recipe -> recipe.result,
                    (group, ingredient, result) -> factory.create(
                            Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "ossuary_carving"),
                            group,
                            ingredient,
                            result
                    )
            );

            return new RecipeSerializer<>(codec, streamCodec);
        }

        interface SingleItemMaker<T extends CarvingRecipe> {
            T create(Identifier p_44455_, String p_44456_, Ingredient p_44457_, ItemStackTemplate p_44458_);
        }
    }
}
