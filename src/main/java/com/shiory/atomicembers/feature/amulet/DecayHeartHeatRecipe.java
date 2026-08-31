package com.shiory.atomicembers.feature.amulet;

import com.rekindled.embers.RegistryManager;
import com.rekindled.embers.api.augment.AugmentUtil;
import com.rekindled.embers.recipe.IDawnstoneAnvilRecipe;
import com.shiory.atomicembers.registry.ModAnvilRecipes;
import com.shiory.atomicembers.registry.ModItems;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class DecayHeartHeatRecipe implements IDawnstoneAnvilRecipe {
    public static final float HEAT_ADDED = 500.0F;

    private final ResourceLocation id;

    public DecayHeartHeatRecipe(ResourceLocation id) {
        this.id = id;
    }

    @Override
    public boolean matches(Container container, Level level) {
        ItemStack bottom = container.getItem(0);
        ItemStack top = container.getItem(1);
        return !bottom.isEmpty()
                && top.is(ModItems.DECAY_HEART.get())
                && AugmentUtil.hasHeat(bottom)
                && AugmentUtil.getLevel(bottom) == 0
                && AugmentUtil.getHeat(bottom) < AugmentUtil.getMaxHeat(bottom);
    }

    @Override
    public List<ItemStack> getOutput(Container container) {
        ItemStack result = container.getItem(0).copy();
        result.setCount(1);
        AugmentUtil.addHeat(result, HEAT_ADDED);
        return List.of(result);
    }

    private static ItemStack displayTool(boolean heated) {
        ItemStack stack = new ItemStack(RegistryManager.TYRFING.get());
        AugmentUtil.setLevel(stack, 0);
        if (heated) AugmentUtil.addHeat(stack, HEAT_ADDED);
        return stack;
    }

    @Override public List<ItemStack> getDisplayInputBottom() { return List.of(displayTool(false)); }
    @Override public List<ItemStack> getDisplayInputTop() { return List.of(new ItemStack(ModItems.DECAY_HEART.get())); }
    @Override public List<ItemStack> getDisplayOutput() { return List.of(displayTool(true)); }
    @Override public ResourceLocation getId() { return id; }
    @Override public RecipeSerializer<?> getSerializer() { return ModAnvilRecipes.DECAY_HEART_HEAT.get(); }

    public static final class Serializer implements RecipeSerializer<DecayHeartHeatRecipe> {
        @Override
        public DecayHeartHeatRecipe fromJson(ResourceLocation id, com.google.gson.JsonObject json) {
            return new DecayHeartHeatRecipe(id);
        }

        @Override
        public @Nullable DecayHeartHeatRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            return new DecayHeartHeatRecipe(id);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, DecayHeartHeatRecipe recipe) {
        }
    }
}
