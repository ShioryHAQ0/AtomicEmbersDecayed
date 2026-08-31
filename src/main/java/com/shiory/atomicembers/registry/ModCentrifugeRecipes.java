package com.shiory.atomicembers.registry;

import com.shiory.atomicembers.feature.centrifuge.recipe.CentrifugeRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.RegistryObject;

public final class ModCentrifugeRecipes {
    public static final RegistryObject<RecipeType<CentrifugeRecipe>> TYPE =
            ModRegistries.RECIPE_TYPES.register("centrifuge", () -> new RecipeType<>() {
                @Override public String toString() { return "atomicembers:centrifuge"; }
            });
    public static final RegistryObject<RecipeSerializer<CentrifugeRecipe>> SERIALIZER =
            ModRegistries.RECIPE_SERIALIZERS.register("centrifuge", CentrifugeRecipe.Serializer::new);

    private ModCentrifugeRecipes() {}
    public static void init() {}
}
