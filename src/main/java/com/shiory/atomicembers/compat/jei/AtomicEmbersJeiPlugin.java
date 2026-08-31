package com.shiory.atomicembers.compat.jei;

import com.rekindled.embers.compat.jei.JEIPlugin;
import com.rekindled.embers.RegistryManager;
import com.rekindled.embers.recipe.IMixingRecipe;
import com.rekindled.embers.recipe.IVisuallySplitRecipe;
import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.feature.centrifuge.recipe.CentrifugeRecipe;
import com.shiory.atomicembers.registry.ModCentrifugeRecipes;
import com.shiory.atomicembers.registry.ModFluids;
import com.shiory.atomicembers.registry.ModItems;
import com.shiory.atomicembers.registry.ModReactorRecipes;
import com.shiory.atomicembers.feature.reactor.recipe.ReactorHeatingRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

@JeiPlugin
public final class AtomicEmbersJeiPlugin implements IModPlugin {
    public static final RecipeType<CentrifugeDisplayRecipe> CENTRIFUGE = RecipeType.create(
            AtomicEmbers.MOD_ID, "centrifuge", CentrifugeDisplayRecipe.class);
    public static final RecipeType<ReactorHeatingRecipe> REACTOR_HEATING = RecipeType.create(
            AtomicEmbers.MOD_ID, "reactor_heating", ReactorHeatingRecipe.class);

    @Override
    public ResourceLocation getPluginUid() {
        return AtomicEmbers.id("jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new CentrifugeCategory(gui));
        registration.addRecipeCategories(new ReactorHeatingCategory(gui));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        if (Minecraft.getInstance().level == null) return;
        List<CentrifugeRecipe> recipes = new ArrayList<>(Minecraft.getInstance().level
                .getRecipeManager().getAllRecipesFor(ModCentrifugeRecipes.TYPE.get()));
        recipes.sort(CentrifugeRecipe.ORDER);
        List<CentrifugeDisplayRecipe> displayRecipes = new ArrayList<>();
        recipes.stream().map(CentrifugeDisplayRecipe::dedicated).forEach(displayRecipes::add);
        for (IMixingRecipe recipe : Minecraft.getInstance().level.getRecipeManager()
                .getAllRecipesFor(RegistryManager.MIXING.get())) {
            if (recipe instanceof IVisuallySplitRecipe<?> split) {
                for (Object visual : split.getVisualRecipes()) {
                    if (visual instanceof IMixingRecipe mixing) addMixerDisplay(displayRecipes, mixing);
                }
            } else {
                addMixerDisplay(displayRecipes, recipe);
            }
        }
        registration.addRecipes(CENTRIFUGE, displayRecipes);
        List<ReactorHeatingRecipe> reactorRecipes = new ArrayList<>(Minecraft.getInstance().level
                .getRecipeManager().getAllRecipesFor(ModReactorRecipes.TYPE.get()));
        reactorRecipes.sort(ReactorHeatingRecipe.ORDER);
        registration.addRecipes(REACTOR_HEATING, reactorRecipes);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        ItemStack core = new ItemStack(ModItems.CENTRIFUGE_CORE.get());
        registration.addRecipeCatalyst(core, CENTRIFUGE);
        registration.addRecipeCatalyst(core, JEIPlugin.MIXING);
        registration.addRecipeCatalyst(new ItemStack(ModItems.REACTOR_INPUT.get()), REACTOR_HEATING);
    }

    private static void addMixerDisplay(List<CentrifugeDisplayRecipe> displays,
                                        IMixingRecipe recipe) {
        displays.add(new CentrifugeDisplayRecipe(recipe.getId(), recipe.getDisplayInputFluids(),
                recipe.getDisplayOutput(), List.of(), 20));
    }
}
