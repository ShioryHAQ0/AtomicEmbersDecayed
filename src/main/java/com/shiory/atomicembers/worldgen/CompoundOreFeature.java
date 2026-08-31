package com.shiory.atomicembers.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/** Generates a host-rock body first, then an ore core at the exact same origin. */
public final class CompoundOreFeature extends Feature<CompoundOreConfiguration> {
    public CompoundOreFeature(Codec<CompoundOreConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<CompoundOreConfiguration> context) {
        CompoundOreConfiguration config = context.config();
        boolean hostPlaced = Feature.ORE.place(config.host(), context.level(), context.chunkGenerator(),
                context.random(), context.origin());
        if (!hostPlaced) return false;
        return Feature.ORE.place(config.core(), context.level(), context.chunkGenerator(),
                context.random(), context.origin());
    }
}
