package com.shiory.atomicembers.registry;

import com.shiory.atomicembers.feature.amulet.DecayHeartHeatRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.registries.RegistryObject;

public final class ModAnvilRecipes {
    public static final RegistryObject<RecipeSerializer<DecayHeartHeatRecipe>> DECAY_HEART_HEAT =
            ModRegistries.RECIPE_SERIALIZERS.register(
                    "decay_heart_heat", DecayHeartHeatRecipe.Serializer::new);

    private ModAnvilRecipes() {
    }

    public static void init() {
    }
}
