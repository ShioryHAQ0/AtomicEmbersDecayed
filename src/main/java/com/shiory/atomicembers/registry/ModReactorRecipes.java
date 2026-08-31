package com.shiory.atomicembers.registry;

import com.shiory.atomicembers.feature.reactor.recipe.ReactorHeatingRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.RegistryObject;

public final class ModReactorRecipes {
    public static final RegistryObject<RecipeType<ReactorHeatingRecipe>> TYPE =
            ModRegistries.RECIPE_TYPES.register("reactor_heating", () -> new RecipeType<>() {
                @Override public String toString() { return "atomicembers:reactor_heating"; }
            });
    public static final RegistryObject<RecipeSerializer<ReactorHeatingRecipe>> SERIALIZER =
            ModRegistries.RECIPE_SERIALIZERS.register("reactor_heating",
                    ReactorHeatingRecipe.Serializer::new);

    private ModReactorRecipes() {}
    public static void init() {}
}
