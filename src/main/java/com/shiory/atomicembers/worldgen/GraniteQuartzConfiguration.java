package com.shiory.atomicembers.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;

public record GraniteQuartzConfiguration(int attempts, int minY, int maxY,
                                         OreConfiguration ore) implements FeatureConfiguration {
    public static final Codec<GraniteQuartzConfiguration> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.intRange(1, 1024).fieldOf("attempts")
                            .forGetter(GraniteQuartzConfiguration::attempts),
                    Codec.intRange(1, 319).fieldOf("min_y")
                            .forGetter(GraniteQuartzConfiguration::minY),
                    Codec.intRange(1, 319).fieldOf("max_y")
                            .forGetter(GraniteQuartzConfiguration::maxY),
                    OreConfiguration.CODEC.fieldOf("ore")
                            .forGetter(GraniteQuartzConfiguration::ore)
            ).apply(instance, GraniteQuartzConfiguration::new));
}
