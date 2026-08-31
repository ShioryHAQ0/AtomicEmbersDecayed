package com.shiory.atomicembers.material;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.fluid.FluidMaterialRegistry;
import com.shiory.atomicembers.radiation.RadiationItemRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;

import java.io.Reader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public final class MaterialDataReloadListener extends SimplePreparableReloadListener<MaterialDataReloadListener.Prepared> {
    private static final Gson GSON = new GsonBuilder().create();
    private static final String ITEM_DIRECTORY = "atomicembers/item_radiation";
    private static final String FLUID_DIRECTORY = "atomicembers/fluid_materials";

    @Override
    protected Prepared prepare(ResourceManager resources, ProfilerFiller profiler) {
        return new Prepared(load(resources, ITEM_DIRECTORY, true), load(resources, FLUID_DIRECTORY, false));
    }

    private static List<Definition> load(ResourceManager manager, String directory, boolean item) {
        List<Definition> definitions = new ArrayList<>();
        Map<ResourceLocation, Resource> resources = manager.listResources(directory,
                id -> id.getPath().endsWith(".json"));
        resources.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(entry -> {
            try (Reader reader = entry.getValue().openAsReader()) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                String selector = selector(json, item ? "item" : "fluid");
                int priority = GsonHelper.getAsInt(json, "priority", 0);
                if (item) {
                    definitions.add(Definition.item(entry.getKey(), selector, priority,
                            nonNegative(json, "radiation_per_item")));
                } else {
                    definitions.add(Definition.fluid(entry.getKey(), selector, priority,
                            nonNegative(json, "radiation_per_bucket"),
                            nonNegative(json, "reactivity"),
                            nonNegative(json, "specific_heat_capacity")));
                }
            } catch (Exception exception) {
                AtomicEmbers.LOGGER.error("Failed to read material definition {}", entry.getKey(), exception);
            }
        });
        definitions.sort(Comparator.comparingInt(Definition::priority).thenComparing(d -> d.source.toString()));
        return List.copyOf(definitions);
    }

    private static String selector(JsonObject json, String exactKey) {
        boolean exact = json.has(exactKey);
        boolean tag = json.has("tag");
        if (exact == tag) throw new IllegalArgumentException("Exactly one of '" + exactKey + "' or 'tag' is required");
        return tag ? "#" + GsonHelper.getAsString(json, "tag") : GsonHelper.getAsString(json, exactKey);
    }

    private static double nonNegative(JsonObject json, String key) {
        double value = GsonHelper.getAsDouble(json, key, 0.0D);
        if (!Double.isFinite(value) || value < 0.0D)
            throw new IllegalArgumentException(key + " must be a finite non-negative number");
        return value;
    }

    @Override
    protected void apply(Prepared prepared, ResourceManager resources, ProfilerFiller profiler) {
        MaterialDefinitionCollector collector = new MaterialDefinitionCollector();
        prepared.items.forEach(definition -> collector.item(definition.selector, definition.radiation));
        prepared.fluids.forEach(definition -> collector.fluid(definition.selector,
                definition.radiation, definition.reactivity, definition.heatCapacity));
        MaterialKubeJSBridge.contribute(collector);
        RadiationItemRegistry.install(collector.resolveItems());
        FluidMaterialRegistry.install(collector.resolveFluids());
        AtomicEmbers.LOGGER.info("Loaded {} item radiation and {} fluid material entries",
                RadiationItemRegistry.exportSnapshot().size(), FluidMaterialRegistry.exportSnapshot().size());
    }

    record Prepared(List<Definition> items, List<Definition> fluids) {}
    private record Definition(ResourceLocation source, String selector, int priority,
                              double radiation, double reactivity, double heatCapacity) {
        static Definition item(ResourceLocation source, String selector, int priority, double radiation) {
            return new Definition(source, selector, priority, radiation, 0.0D, 0.0D);
        }
        static Definition fluid(ResourceLocation source, String selector, int priority,
                                double radiation, double reactivity, double heatCapacity) {
            return new Definition(source, selector, priority, radiation, reactivity, heatCapacity);
        }
    }
}
