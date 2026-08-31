package com.shiory.atomicembers.radiation;

import com.shiory.atomicembers.config.RadiationConfig;
import com.shiory.atomicembers.fluid.FluidMaterialRegistry;
import com.shiory.atomicembers.compat.CuriosRadiationCompat;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;

public final class RadiationItemRegistry {
    private static volatile Map<Item, Double> sources = Map.of();

    private RadiationItemRegistry() {
    }

    public static void bootstrap() {
        sources = Map.of();
    }

    public static void install(Map<Item, Double> values) {
        IdentityHashMap<Item, Double> copy = new IdentityHashMap<>();
        copy.putAll(values);
        sources = Collections.unmodifiableMap(copy);
    }

    public static double carriedRadiation(ServerPlayer player) {
        if (!RadiationConfig.VALUES.itemRadiation.get()) return 0.0D;
        double total = 0.0D;
        var inventory = player.getInventory();
        for (ItemStack stack : inventory.items) total += stackRadiation(stack);
        for (ItemStack stack : inventory.armor) total += stackRadiation(stack);
        for (ItemStack stack : inventory.offhand) total += stackRadiation(stack);
        total += CuriosRadiationCompat.carriedRadiation(player);
        return total * RadiationConfig.VALUES.itemMultiplier.get();
    }

    public static double stackRadiation(ItemStack stack) {
        if (stack.isEmpty()) return 0.0D;
        return radiationPerItem(stack) * stack.getCount();
    }

    public static double radiationPerItem(ItemStack stack) {
        if (stack.isEmpty()) return 0.0D;
        double fluidRadiation = stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM)
                .map(handler -> {
                    double result = 0.0D;
                    for (int tank = 0; tank < handler.getTanks(); tank++) {
                        result += FluidMaterialRegistry.radiation(handler.getFluidInTank(tank));
                    }
                    return result * RadiationConfig.VALUES.fluidContainerMultiplier.get();
                }).orElse(0.0D);
        Double perItem = sources.get(stack.getItem());
        return fluidRadiation + (perItem == null ? 0.0D : perItem);
    }

    public static Map<ResourceLocation, Double> exportSnapshot() {
        java.util.HashMap<ResourceLocation, Double> result = new java.util.HashMap<>();
        sources.forEach((item, value) -> result.put(BuiltInRegistries.ITEM.getKey(item), value));
        return Map.copyOf(result);
    }
}
