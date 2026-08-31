package com.shiory.atomicembers.feature.reactor.recipe;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.rekindled.embers.recipe.FluidIngredient;
import com.rekindled.embers.util.FluidOutput;
import com.shiory.atomicembers.registry.ModReactorRecipes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;

/** Continuous 1:1 reactor conversion. Amounts are a JEI display basis, not a processing batch. */
public final class ReactorHeatingRecipe implements Recipe<Container> {
    public static final Comparator<ReactorHeatingRecipe> ORDER = Comparator
            .comparingInt(ReactorHeatingRecipe::priority).reversed()
            .thenComparing(recipe -> recipe.getId().toString());

    private final ResourceLocation id;
    private final FluidIngredient input;
    private final FluidOutput output;
    private final int priority;

    public ReactorHeatingRecipe(ResourceLocation id, FluidIngredient input,
                                FluidOutput output, int priority) {
        this.id = id;
        this.input = input;
        this.output = output;
        this.priority = priority;
        validate();
    }

    private void validate() {
        List<FluidStack> displayed = input.getFluids();
        FluidStack result = output.getStack();
        if (displayed.isEmpty()) throw new JsonSyntaxException("Reactor input cannot be empty");
        if (result.isEmpty() || result.getAmount() <= 0)
            throw new JsonSyntaxException("Reactor output cannot be empty");
        for (FluidStack stack : displayed) {
            if (stack.getAmount() <= 0 || stack.getAmount() != result.getAmount())
                throw new JsonSyntaxException("Reactor heating recipes must use equal positive input and output amounts");
        }
    }

    public FluidIngredient input() { return input; }
    public FluidStack output() { return output.getStack().copy(); }
    public Fluid outputFluid() { return output.getStack().getFluid(); }
    public int priority() { return priority; }
    public boolean accepts(Fluid fluid) { return input.test(fluid); }

    @Override public boolean matches(Container ignored, Level level) { return false; }
    @Override public ItemStack assemble(Container ignored, net.minecraft.core.RegistryAccess access) { return ItemStack.EMPTY; }
    @Override public boolean canCraftInDimensions(int width, int height) { return true; }
    @Override public ItemStack getResultItem(net.minecraft.core.RegistryAccess access) { return ItemStack.EMPTY; }
    @Override public ResourceLocation getId() { return id; }
    @Override public RecipeSerializer<?> getSerializer() { return ModReactorRecipes.SERIALIZER.get(); }
    @Override public RecipeType<?> getType() { return ModReactorRecipes.TYPE.get(); }

    public static final class Serializer implements RecipeSerializer<ReactorHeatingRecipe> {
        @Override
        public ReactorHeatingRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new ReactorHeatingRecipe(id,
                    FluidIngredient.deserialize(json, "input"),
                    FluidOutput.fromJson(GsonHelper.getAsJsonObject(json, "output")),
                    GsonHelper.getAsInt(json, "priority", 0));
        }

        @Nullable
        @Override
        public ReactorHeatingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            return new ReactorHeatingRecipe(id, FluidIngredient.read(buffer),
                    FluidOutput.fromNetwork(buffer), buffer.readInt());
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, ReactorHeatingRecipe recipe) {
            recipe.input.write(buffer);
            recipe.output.toNetwork(buffer);
            buffer.writeInt(recipe.priority);
        }
    }
}
