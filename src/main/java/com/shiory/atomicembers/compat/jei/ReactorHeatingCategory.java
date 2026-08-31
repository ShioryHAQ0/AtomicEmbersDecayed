package com.shiory.atomicembers.compat.jei;

import com.shiory.atomicembers.registry.ModItems;
import com.shiory.atomicembers.feature.reactor.recipe.ReactorHeatingRecipe;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class ReactorHeatingCategory implements IRecipeCategory<ReactorHeatingRecipe> {
    private static final int WIDTH = 126;
    private final IDrawable icon;
    private final IDrawable arrow;

    public ReactorHeatingCategory(IGuiHelper gui) {
        icon = gui.createDrawableIngredient(VanillaTypes.ITEM_STACK,
                new ItemStack(ModItems.REACTOR_INPUT.get()));
        arrow = gui.getRecipeArrow();
    }

    @Override public RecipeType<ReactorHeatingRecipe> getRecipeType() {
        return AtomicEmbersJeiPlugin.REACTOR_HEATING;
    }
    @Override public Component getTitle() {
        return Component.translatable("jei.atomicembers.reactor_heating");
    }
    @Override public int getWidth() { return WIDTH; }
    @Override public int getHeight() { return 44; }
    @Override public IDrawable getIcon() { return icon; }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ReactorHeatingRecipe recipe,
                          IFocusGroup focuses) {
        int inputCapacity = recipe.input().getFluids().stream()
                .mapToInt(net.minecraftforge.fluids.FluidStack::getAmount).max().orElse(1000);
        builder.addSlot(RecipeIngredientRole.INPUT, 25, 13).setStandardSlotBackground()
                .setFluidRenderer(inputCapacity, false, 16, 16)
                .addIngredients(ForgeTypes.FLUID_STACK, recipe.input().getFluids());
        builder.addSlot(RecipeIngredientRole.OUTPUT, 84, 13).setOutputSlotBackground()
                .addRichTooltipCallback((slot, tooltip) -> tooltip.add(
                        Component.translatable("jei.atomicembers.reactor_heating.note")))
                .setFluidRenderer(recipe.output().getAmount(), false, 16, 16)
                .addIngredient(ForgeTypes.FLUID_STACK, recipe.output());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, ReactorHeatingRecipe recipe,
                                   IFocusGroup focuses) {
        builder.addDrawable(arrow, 49, 12);
    }
}
