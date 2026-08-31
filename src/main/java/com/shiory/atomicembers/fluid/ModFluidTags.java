package com.shiory.atomicembers.fluid;

import com.shiory.atomicembers.AtomicEmbers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;

public final class ModFluidTags {
    public static final TagKey<Fluid> URANIUM = atomic("uranium_fluids");
    public static final TagKey<Fluid> MOLTEN_SALTS = atomic("molten_salts");
    public static final TagKey<Fluid> RADIOACTIVE = atomic("radioactive");
    public static final TagKey<Fluid> RADIANCE = atomic("radiance");

    private ModFluidTags() {
    }

    public static TagKey<Fluid> forge(String path) {
        return FluidTags.create(ResourceLocation.fromNamespaceAndPath("forge", path));
    }

    private static TagKey<Fluid> atomic(String path) {
        return FluidTags.create(AtomicEmbers.id(path));
    }
}
