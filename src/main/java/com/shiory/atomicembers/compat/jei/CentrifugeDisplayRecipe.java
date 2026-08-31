package com.shiory.atomicembers.compat.jei;

import com.rekindled.embers.recipe.FluidIngredient;
import com.shiory.atomicembers.feature.centrifuge.recipe.CentrifugeRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;

import java.util.List;

public record CentrifugeDisplayRecipe(ResourceLocation id, List<FluidIngredient> inputs,
                                      FluidStack mainOutput, List<FluidStack> secondaryOutputs,
                                      int duration) {
    public CentrifugeDisplayRecipe {
        inputs = List.copyOf(inputs);
        mainOutput = mainOutput.copy();
        secondaryOutputs = secondaryOutputs.stream().map(FluidStack::copy).toList();
        duration = Math.max(1, duration);
    }

    public static CentrifugeDisplayRecipe dedicated(CentrifugeRecipe recipe) {
        return new CentrifugeDisplayRecipe(recipe.getId(), recipe.inputs(), recipe.mainOutput(),
                recipe.secondaryOutputs(), recipe.duration());
    }
}
