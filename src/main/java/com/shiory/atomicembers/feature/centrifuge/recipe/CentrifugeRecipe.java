package com.shiory.atomicembers.feature.centrifuge.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.rekindled.embers.recipe.FluidIngredient;
import com.rekindled.embers.util.FluidOutput;
import com.shiory.atomicembers.registry.ModCentrifugeRecipes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class CentrifugeRecipe implements Recipe<Container> {
    public static final Comparator<CentrifugeRecipe> ORDER = Comparator
            .comparingInt(CentrifugeRecipe::priority).reversed()
            .thenComparing(recipe -> recipe.getId().toString());

    private final ResourceLocation id;
    private final List<FluidIngredient> inputs;
    private final FluidOutput mainOutput;
    private final List<FluidOutput> secondaryOutputs;
    private final int duration;
    private final int priority;

    public CentrifugeRecipe(ResourceLocation id, List<FluidIngredient> inputs,
                            FluidOutput mainOutput, List<FluidOutput> secondaryOutputs,
                            int duration, int priority) {
        this.id = id;
        this.inputs = List.copyOf(inputs);
        this.mainOutput = mainOutput;
        this.secondaryOutputs = List.copyOf(secondaryOutputs);
        this.duration = Math.max(1, duration);
        this.priority = priority;
    }

    public List<FluidIngredient> inputs() { return inputs; }
    public FluidStack mainOutput() { return mainOutput.getStack().copy(); }
    public List<FluidStack> secondaryOutputs() {
        return secondaryOutputs.stream().map(output -> output.getStack().copy()).toList();
    }
    public int duration() { return duration; }
    public int priority() { return priority; }

    @Override public boolean matches(Container ignored, Level level) { return false; }
    @Override public ItemStack assemble(Container ignored, net.minecraft.core.RegistryAccess access) { return ItemStack.EMPTY; }
    @Override public boolean canCraftInDimensions(int width, int height) { return true; }
    @Override public ItemStack getResultItem(net.minecraft.core.RegistryAccess access) { return ItemStack.EMPTY; }
    @Override public ResourceLocation getId() { return id; }
    @Override public RecipeSerializer<?> getSerializer() { return ModCentrifugeRecipes.SERIALIZER.get(); }
    @Override public RecipeType<?> getType() { return ModCentrifugeRecipes.TYPE.get(); }

    public static final class Serializer implements RecipeSerializer<CentrifugeRecipe> {
        @Override
        public CentrifugeRecipe fromJson(ResourceLocation id, JsonObject json) {
            List<FluidIngredient> inputs = new ArrayList<>();
            for (JsonElement element : GsonHelper.getAsJsonArray(json, "inputs"))
                inputs.add(FluidIngredient.deserialize(element, "inputs"));
            FluidOutput main = FluidOutput.fromJson(GsonHelper.getAsJsonObject(json, "main_output"));
            List<FluidOutput> secondary = new ArrayList<>();
            JsonArray array = GsonHelper.getAsJsonArray(json, "secondary_outputs", new JsonArray());
            for (JsonElement element : array)
                secondary.add(FluidOutput.fromJson(GsonHelper.convertToJsonObject(element, "secondary_outputs")));
            return new CentrifugeRecipe(id, inputs, main, secondary,
                    GsonHelper.getAsInt(json, "duration", 200),
                    GsonHelper.getAsInt(json, "priority", 0));
        }

        @Nullable
        @Override
        public CentrifugeRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            List<FluidIngredient> inputs = buffer.readList(FluidIngredient::read);
            FluidOutput main = FluidOutput.fromNetwork(buffer);
            List<FluidOutput> secondary = buffer.readList(FluidOutput::fromNetwork);
            return new CentrifugeRecipe(id, inputs, main, secondary,
                    buffer.readVarInt(), buffer.readInt());
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, CentrifugeRecipe recipe) {
            buffer.writeCollection(recipe.inputs, (buf, input) -> input.write(buf));
            recipe.mainOutput.toNetwork(buffer);
            buffer.writeCollection(recipe.secondaryOutputs, (buf, output) -> output.toNetwork(buf));
            buffer.writeVarInt(recipe.duration);
            buffer.writeInt(recipe.priority);
        }
    }
}
