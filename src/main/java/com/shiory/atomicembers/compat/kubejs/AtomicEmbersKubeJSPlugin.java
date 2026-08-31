package com.shiory.atomicembers.compat.kubejs;

import com.shiory.atomicembers.AtomicEmbers;
import dev.latvian.mods.kubejs.KubeJSPlugin;
import dev.latvian.mods.kubejs.fluid.OutputFluid;
import dev.latvian.mods.kubejs.fluid.InputFluid;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.FluidComponents;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.RegisterRecipeSchemasEvent;

/** Optional KubeJS recipe syntax for Atomic Embers datapack recipes. */
public final class AtomicEmbersKubeJSPlugin extends KubeJSPlugin {
    private static final RecipeKey<OutputFluid> MAIN_OUTPUT = FluidComponents.OUTPUT
            .key("main_output").preferred("mainOutput");
    private static final RecipeKey<?> INPUTS = FluidComponents.INPUT_ARRAY.key("inputs");
    private static final RecipeKey<OutputFluid[]> SECONDARY_OUTPUTS = FluidComponents.OUTPUT_ARRAY
            .key("secondary_outputs").preferred("secondaryOutputs")
            .optional(new OutputFluid[0]);
    private static final RecipeKey<Integer> DURATION = NumberComponent.intRange(1, Integer.MAX_VALUE)
            .key("duration").optional(200);
    private static final RecipeKey<Integer> PRIORITY = NumberComponent.ANY_INT
            .key("priority").optional(0);

    private static final RecipeSchema CENTRIFUGE = new RecipeSchema(
            MAIN_OUTPUT, INPUTS, SECONDARY_OUTPUTS, DURATION, PRIORITY);
    private static final RecipeKey<OutputFluid> REACTOR_OUTPUT = FluidComponents.OUTPUT.key("output");
    private static final RecipeKey<InputFluid> REACTOR_INPUT = FluidComponents.INPUT.key("input");
    private static final RecipeSchema REACTOR_HEATING = new RecipeSchema(
            REACTOR_OUTPUT, REACTOR_INPUT, PRIORITY);

    @Override
    public void registerEvents() {
        AtomicEmbersKubeJSEvents.GROUP.register();
    }

    @Override
    public void registerRecipeSchemas(RegisterRecipeSchemasEvent event) {
        event.register(AtomicEmbers.id("centrifuge"), CENTRIFUGE);
        event.register(AtomicEmbers.id("reactor_heating"), REACTOR_HEATING);
    }
}
