package com.shiory.atomicembers.compat.jei;

import com.shiory.atomicembers.registry.ModItems;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import java.util.List;

public final class CentrifugeCategory implements IRecipeCategory<CentrifugeDisplayRecipe> {
    private static final int WIDTH = 198;
    private static final int HEIGHT = 110;
    private static final int MIXER_X = (WIDTH - 108) / 2;
    private final IDrawable icon;
    private final IDrawable background;

    public CentrifugeCategory(IGuiHelper gui) {
        icon = gui.createDrawableIngredient(VanillaTypes.ITEM_STACK,
                new ItemStack(ModItems.CENTRIFUGE_CORE.get()));
        IDrawable mixerTop = gui.createDrawable(
                ResourceLocation.fromNamespaceAndPath("embers", "textures/gui/jei_mixer.png"),
                0, 0, 108, 80);
        background = new IDrawable() {
            @Override public int getWidth() { return WIDTH; }
            @Override public int getHeight() { return HEIGHT; }
            @Override public void draw(net.minecraft.client.gui.GuiGraphics graphics, int x, int y) {
                mixerTop.draw(graphics, x + MIXER_X, y);
            }
        };
    }

    @Override public RecipeType<CentrifugeDisplayRecipe> getRecipeType() {
        return AtomicEmbersJeiPlugin.CENTRIFUGE;
    }
    @Override public Component getTitle() {
        return Component.translatable("jei.atomicembers.centrifuge");
    }
    @Override public IDrawable getBackground() { return background; }
    @Override public IDrawable getIcon() { return icon; }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, CentrifugeDisplayRecipe recipe, IFocusGroup focuses) {
        List<com.rekindled.embers.recipe.FluidIngredient> inputs = recipe.inputs();
        int visibleInputs = Math.min(4, inputs.size());
        for (int i = 0; i < visibleInputs; i++) {
            var ingredient = inputs.get(i);
            List<FluidStack> fluids = ingredient.getFluids();
            if (fluids.isEmpty()) continue;
            builder.addSlot(RecipeIngredientRole.INPUT, MIXER_X + mixerInputX(i), 7)
                    .setFluidRenderer(displayCapacity(fluids.get(0).getAmount()), false, 16, 32)
                    .addIngredients(ForgeTypes.FLUID_STACK, fluids);
        }

        List<FluidStack> secondary = recipe.secondaryOutputs();
        int outputCount = 1 + Math.min(8, secondary.size());
        int rowWidth = outputCount * 18 + (outputCount - 1) * 4;
        int startX = (WIDTH - rowWidth) / 2;

        FluidStack main = recipe.mainOutput();
        builder.addSlot(RecipeIngredientRole.OUTPUT, startX, 84)
                .setStandardSlotBackground().setSlotName("main_output")
                .addRichTooltipCallback((slot, tooltip) -> tooltip.add(
                        Component.translatable("jei.atomicembers.centrifuge.main_output")))
                .setFluidRenderer(displayCapacity(main.getAmount()), false, 16, 16)
                .addIngredient(ForgeTypes.FLUID_STACK, main);

        for (int i = 0; i < Math.min(8, secondary.size()); i++) {
            FluidStack output = secondary.get(i);
            int x = startX + (i + 1) * 22;
            builder.addSlot(RecipeIngredientRole.OUTPUT, x, 84)
                    .setStandardSlotBackground().setSlotName("secondary_output_" + i)
                    .addRichTooltipCallback((slot, tooltip) -> tooltip.add(
                            Component.translatable("jei.atomicembers.centrifuge.secondary_output")))
                    .setFluidRenderer(displayCapacity(output.getAmount()), false, 16, 16)
                    .addIngredient(ForgeTypes.FLUID_STACK, output);
        }
    }

    @Override
    public void draw(CentrifugeDisplayRecipe recipe,
                     mezz.jei.api.gui.ingredient.IRecipeSlotsView slots,
                     GuiGraphics graphics, double mouseX, double mouseY) {
        String seconds = String.format(java.util.Locale.ROOT, "%.1f",
                recipe.duration() / 20.0D);
        graphics.drawString(Minecraft.getInstance().font,
                Component.translatable("jei.atomicembers.centrifuge.time", seconds),
                MIXER_X + 70, 53, 0xFFAA55, false);
    }

    @Override
    public ResourceLocation getRegistryName(CentrifugeDisplayRecipe recipe) {
        return recipe.id();
    }

    private static long displayCapacity(int amount) {
        return Math.max(1, (int) (8000 * 0.001D + amount * 0.999D));
    }

    private static int mixerInputX(int index) {
        return switch (index) {
            case 0 -> 34;
            case 1 -> 59;
            case 2 -> 9;
            default -> 83;
        };
    }
}
