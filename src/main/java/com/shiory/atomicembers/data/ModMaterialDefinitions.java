package com.shiory.atomicembers.data;

import com.google.gson.JsonObject;
import com.shiory.atomicembers.AtomicEmbers;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class ModMaterialDefinitions implements DataProvider {
    private static final double URANIUM_BUCKET = 0.000027D;
    private final PackOutput.PathProvider itemPath;
    private final PackOutput.PathProvider fluidPath;

    public ModMaterialDefinitions(PackOutput output) {
        itemPath = output.createPathProvider(PackOutput.Target.DATA_PACK, "atomicembers/item_radiation");
        fluidPath = output.createPathProvider(PackOutput.Target.DATA_PACK, "atomicembers/fluid_materials");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        List<CompletableFuture<?>> writes = new ArrayList<>();
        item(writes, cache, "ingot_uranium", 144D);
        item(writes, cache, "nugget_uranium", 16D);
        item(writes, cache, "plate_uranium", 144D);
        item(writes, cache, "aspectus_uranium", 144D);
        item(writes, cache, "uraninite", 32D);
        rawItem(writes, cache, "shard_transuranium", 0.11D);
        rawItem(writes, cache, "crystal_transuranium", 0.44D);
        rawItem(writes, cache, "gem_transuranium", 11.1D);
        item(writes, cache, "pickaxe_uranium", 432D);
        item(writes, cache, "axe_uranium", 432D);
        item(writes, cache, "sword_uranium", 288D);
        item(writes, cache, "hoe_uranium", 288D);
        item(writes, cache, "shovel_uranium", 144D);
        item(writes, cache, "block_uranium", 1296D);
        item(writes, cache, "sheetmetal_uranium", 144D);
        item(writes, cache, "glass_uranium", 4D);
        item(writes, cache, "ore_uranium", 32D);

        fluidPair(writes, cache, "embers_molten_uranium", "embers:molten_uranium",
                "embers:flowing_molten_uranium", 0.000027D, 0.0D, 0.0D);
        fluidFamily(writes, cache, "uranium_238", 0.0D, 0.0D, 0.0D);
        fluidFamily(writes, cache, "pre_enriched_uranium", 0.000150D, 0.0D, 0.0D);
        fluidFamily(writes, cache, "enriched_uranium", 0.00060D, 0.0D, 0.0D);
        fluidFamily(writes, cache, "red_salt", 0.00036D, 1.0D, 1.0D);
        fluidFamily(writes, cache, "hot_red_salt", 0.111D, 1.0D, 1.0D);
        fluidFamily(writes, cache, "depleted_red_salt", 11.1D, 1.0D, 1.0D);
        fluidFamily(writes, cache, "radiance", 0.0D, 0.0D, 0.0D);
        return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
    }

    private void item(List<CompletableFuture<?>> writes, CachedOutput cache, String id, double units) {
        rawItem(writes, cache, id, URANIUM_BUCKET * units / 1000.0D);
    }

    private void rawItem(List<CompletableFuture<?>> writes, CachedOutput cache, String id, double radiation) {
        JsonObject json = new JsonObject();
        json.addProperty("item", AtomicEmbers.MOD_ID + ":" + id);
        json.addProperty("radiation_per_item", radiation);
        writes.add(DataProvider.saveStable(cache, json, itemPath.json(AtomicEmbers.id(id))));
    }

    private void fluidFamily(List<CompletableFuture<?>> writes, CachedOutput cache, String id,
                             double radiation, double reactivity, double heatCapacity) {
        fluidPair(writes, cache, id, AtomicEmbers.MOD_ID + ":" + id,
                AtomicEmbers.MOD_ID + ":" + id + "_flowing", radiation, reactivity, heatCapacity);
    }

    private void fluidPair(List<CompletableFuture<?>> writes, CachedOutput cache, String file,
                           String source, String flowing, double radiation,
                           double reactivity, double heatCapacity) {
        fluid(writes, cache, file, source, radiation, reactivity, heatCapacity);
        fluid(writes, cache, file + "_flowing", flowing, radiation, reactivity, heatCapacity);
    }

    private void fluid(List<CompletableFuture<?>> writes, CachedOutput cache, String file,
                       String id, double radiation, double reactivity, double heatCapacity) {
        JsonObject json = new JsonObject();
        json.addProperty("fluid", id);
        json.addProperty("radiation_per_bucket", radiation);
        json.addProperty("reactivity", reactivity);
        json.addProperty("specific_heat_capacity", heatCapacity);
        writes.add(DataProvider.saveStable(cache, json, fluidPath.json(AtomicEmbers.id(file))));
    }

    @Override
    public String getName() {
        return "Atomic Embers material definitions";
    }
}
