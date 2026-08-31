package com.shiory.atomicembers.registry;

import com.shiory.atomicembers.worldgen.CompoundOreConfiguration;
import com.shiory.atomicembers.worldgen.CompoundOreFeature;
import com.shiory.atomicembers.worldgen.GraniteQuartzConfiguration;
import com.shiory.atomicembers.worldgen.GraniteQuartzFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.registries.RegistryObject;

public final class ModFeatures {
    public static final RegistryObject<Feature<?>> COMPOUND_ORE = ModRegistries.FEATURES.register(
            "compound_ore", () -> new CompoundOreFeature(CompoundOreConfiguration.CODEC));
    public static final RegistryObject<Feature<?>> GRANITE_QUARTZ = ModRegistries.FEATURES.register(
            "granite_quartz", () -> new GraniteQuartzFeature(GraniteQuartzConfiguration.CODEC));

    private ModFeatures() {}

    public static void init() {}
}
