package com.shiory.atomicembers.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.shiory.atomicembers.AtomicEmbers;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

public final class ModWorldGen implements DataProvider {
    private final PackOutput.PathProvider configured;
    private final PackOutput.PathProvider placed;
    private final PackOutput.PathProvider biomeModifiers;

    public ModWorldGen(PackOutput output) {
        configured = output.createPathProvider(PackOutput.Target.DATA_PACK, "worldgen/configured_feature");
        placed = output.createPathProvider(PackOutput.Target.DATA_PACK, "worldgen/placed_feature");
        biomeModifiers = output.createPathProvider(PackOutput.Target.DATA_PACK, "forge/biome_modifier");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        return CompletableFuture.allOf(
                save(cache, configured.json(AtomicEmbers.id("uranium_vein")), uraniumVein()),
                save(cache, configured.json(AtomicEmbers.id("granite_quartz_ore")), graniteQuartz()),
                save(cache, placed.json(AtomicEmbers.id("uranium_vein")), placed("uranium_vein", 4)),
                save(cache, placed.json(AtomicEmbers.id("granite_quartz_ore")),
                        probedPlaced("granite_quartz_ore")),
                save(cache, biomeModifiers.json(AtomicEmbers.id("add_overworld_ores")), biomeModifier())
        );
    }

    private static JsonObject uraniumVein() {
        JsonObject root = new JsonObject();
        root.addProperty("type", "atomicembers:compound_ore");
        JsonObject config = new JsonObject();
        config.add("host", oreConfig(tagTarget("minecraft:base_stone_overworld"),
                "minecraft:granite", 32));
        config.add("core", oreConfig(blockTarget("minecraft:granite"),
                "atomicembers:ore_uranium", 16));
        root.add("config", config);
        return root;
    }

    private static JsonObject graniteQuartz() {
        JsonObject root = new JsonObject();
        root.addProperty("type", "atomicembers:granite_quartz");
        JsonObject config = new JsonObject();
        config.addProperty("attempts", 96);
        config.addProperty("min_y", 1);
        config.addProperty("max_y", 79);
        config.add("ore", oreConfig(blockTarget("minecraft:granite"),
                "atomicembers:ore_quartz_granite", 18));
        root.add("config", config);
        return root;
    }

    private static JsonObject oreConfig(JsonObject target, String block, int size) {
        JsonObject result = new JsonObject();
        JsonArray targets = new JsonArray();
        JsonObject entry = new JsonObject();
        entry.add("target", target);
        JsonObject state = new JsonObject();
        state.addProperty("Name", block);
        entry.add("state", state);
        targets.add(entry);
        result.add("targets", targets);
        result.addProperty("size", size);
        result.addProperty("discard_chance_on_air_exposure", 0.0F);
        return result;
    }

    private static JsonObject tagTarget(String tag) {
        JsonObject target = new JsonObject();
        target.addProperty("predicate_type", "minecraft:tag_match");
        target.addProperty("tag", tag);
        return target;
    }

    private static JsonObject blockTarget(String block) {
        JsonObject target = new JsonObject();
        target.addProperty("predicate_type", "minecraft:block_match");
        target.addProperty("block", block);
        return target;
    }

    private static JsonObject placed(String feature, int count) {
        JsonObject root = new JsonObject();
        root.addProperty("feature", "atomicembers:" + feature);
        JsonArray placement = new JsonArray();
        JsonObject countModifier = new JsonObject();
        countModifier.addProperty("type", "minecraft:count");
        countModifier.addProperty("count", count);
        placement.add(countModifier);
        JsonObject square = new JsonObject();
        square.addProperty("type", "minecraft:in_square");
        placement.add(square);
        JsonObject height = new JsonObject();
        height.addProperty("type", "minecraft:height_range");
        JsonObject range = new JsonObject();
        range.addProperty("type", "minecraft:uniform");
        range.add("min_inclusive", absoluteAnchor(0));
        range.add("max_inclusive", absoluteAnchor(79));
        height.add("height", range);
        placement.add(height);
        JsonObject biome = new JsonObject();
        biome.addProperty("type", "minecraft:biome");
        placement.add(biome);
        root.add("placement", placement);
        return root;
    }

    private static JsonObject probedPlaced(String feature) {
        JsonObject root = new JsonObject();
        root.addProperty("feature", "atomicembers:" + feature);
        JsonArray placement = new JsonArray();
        JsonObject biome = new JsonObject();
        biome.addProperty("type", "minecraft:biome");
        placement.add(biome);
        root.add("placement", placement);
        return root;
    }

    private static JsonObject absoluteAnchor(int y) {
        JsonObject anchor = new JsonObject();
        anchor.addProperty("absolute", y);
        return anchor;
    }

    private static JsonObject biomeModifier() {
        JsonObject root = new JsonObject();
        root.addProperty("type", "forge:add_features");
        root.addProperty("biomes", "#minecraft:is_overworld");
        JsonArray features = new JsonArray();
        features.add("atomicembers:uranium_vein");
        features.add("atomicembers:granite_quartz_ore");
        root.add("features", features);
        root.addProperty("step", "underground_ores");
        return root;
    }

    private static CompletableFuture<?> save(CachedOutput cache, Path path, JsonObject json) {
        return DataProvider.saveStable(cache, json, path);
    }

    @Override
    public String getName() {
        return "Atomic Embers world generation";
    }
}
