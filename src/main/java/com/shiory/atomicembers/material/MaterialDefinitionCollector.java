package com.shiory.atomicembers.material;

import com.shiory.atomicembers.fluid.FluidMaterialProperties;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** Collects ordered datapack and script material definitions into resolved registry snapshots. */
public final class MaterialDefinitionCollector {
    private final List<ItemEntry> itemEntries = new ArrayList<>();
    private final List<FluidEntry> fluidEntries = new ArrayList<>();

    public void item(String selector, double radiation) {
        if (!Double.isFinite(radiation) || radiation < 0.0D)
            throw new IllegalArgumentException("Item radiation must be a finite non-negative number");
        itemEntries.add(new ItemEntry(selector(selector), radiation));
    }

    public void fluid(String selector, double radiation, double reactivity, double heatCapacity) {
        if (!valid(radiation) || !valid(reactivity) || !valid(heatCapacity))
            throw new IllegalArgumentException("Fluid material values must be finite non-negative numbers");
        fluidEntries.add(new FluidEntry(selector(selector),
                new FluidMaterialProperties(radiation, reactivity, heatCapacity)));
    }

    public Map<Item, Double> resolveItems() {
        IdentityHashMap<Item, Double> result = new IdentityHashMap<>();
        for (ItemEntry entry : itemEntries) {
            if (entry.selector.tag) {
                TagKey<Item> tag = TagKey.create(Registries.ITEM, entry.selector.id);
                ForgeRegistries.ITEMS.getValues().stream()
                        .filter(item -> item.builtInRegistryHolder().is(tag))
                        .forEach(item -> result.put(item, entry.radiation));
            } else {
                Item item = ForgeRegistries.ITEMS.getValue(entry.selector.id);
                if (item != null) result.put(item, entry.radiation);
            }
        }
        return result;
    }

    public Map<Fluid, FluidMaterialProperties> resolveFluids() {
        IdentityHashMap<Fluid, FluidMaterialProperties> result = new IdentityHashMap<>();
        for (FluidEntry entry : fluidEntries) {
            if (entry.selector.tag) {
                TagKey<Fluid> tag = TagKey.create(Registries.FLUID, entry.selector.id);
                ForgeRegistries.FLUIDS.getValues().stream()
                        .filter(fluid -> fluid.builtInRegistryHolder().is(tag))
                        .forEach(fluid -> result.put(fluid, entry.properties));
            } else {
                Fluid fluid = ForgeRegistries.FLUIDS.getValue(entry.selector.id);
                if (fluid != null) result.put(fluid, entry.properties);
            }
        }
        return result;
    }

    private static boolean valid(double value) {
        return Double.isFinite(value) && value >= 0.0D;
    }

    private static Selector selector(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Material selector cannot be empty");
        boolean tag = value.charAt(0) == '#';
        String id = tag ? value.substring(1) : value;
        return new Selector(ResourceLocation.parse(id), tag);
    }

    private record Selector(ResourceLocation id, boolean tag) {}
    private record ItemEntry(Selector selector, double radiation) {}
    private record FluidEntry(Selector selector, FluidMaterialProperties properties) {}
}
