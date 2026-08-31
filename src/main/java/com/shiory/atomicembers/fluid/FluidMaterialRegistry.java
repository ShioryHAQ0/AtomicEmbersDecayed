package com.shiory.atomicembers.fluid;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;

public final class FluidMaterialRegistry {
    private static volatile Map<Fluid, FluidMaterialProperties> properties = Map.of();

    private FluidMaterialRegistry() {
    }

    public static void bootstrap() {
        // Built-in values are installed by MaterialDataReloadListener. Until the first
        // server reload (or client sync), an empty snapshot is safer than stale data.
        properties = Map.of();
    }

    public static void install(Map<Fluid, FluidMaterialProperties> values) {
        IdentityHashMap<Fluid, FluidMaterialProperties> copy = new IdentityHashMap<>();
        copy.putAll(values);
        properties = Collections.unmodifiableMap(copy);
    }

    public static FluidMaterialProperties get(Fluid fluid) {
        return properties.getOrDefault(fluid, FluidMaterialProperties.INERT);
    }

    public static Optional<FluidMaterialProperties> find(Fluid fluid) {
        return Optional.ofNullable(properties.get(fluid));
    }

    public static boolean isRegistered(Fluid fluid) {
        return properties.containsKey(fluid);
    }

    public static FluidMaterialProperties get(FluidStack stack) {
        return stack.isEmpty() ? FluidMaterialProperties.INERT : get(stack.getFluid());
    }

    public static double radiation(FluidStack stack) {
        return stack.isEmpty() ? 0.0D : get(stack).radiationForAmount(stack.getAmount());
    }

    public static Map<ResourceLocation, FluidMaterialProperties> exportSnapshot() {
        java.util.HashMap<ResourceLocation, FluidMaterialProperties> result = new java.util.HashMap<>();
        properties.forEach((fluid, value) -> result.put(BuiltInRegistries.FLUID.getKey(fluid), value));
        return Map.copyOf(result);
    }
}
