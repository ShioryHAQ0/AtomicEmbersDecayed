package com.shiory.atomicembers.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;

public record CompoundOreConfiguration(OreConfiguration host,
                                       OreConfiguration core) implements FeatureConfiguration {
    public static final Codec<CompoundOreConfiguration> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    OreConfiguration.CODEC.fieldOf("host").forGetter(CompoundOreConfiguration::host),
                    OreConfiguration.CODEC.fieldOf("core").forGetter(CompoundOreConfiguration::core)
            ).apply(instance, CompoundOreConfiguration::new));
}
