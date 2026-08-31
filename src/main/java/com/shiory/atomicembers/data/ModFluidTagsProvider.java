package com.shiory.atomicembers.data;

import com.rekindled.embers.RegistryManager;
import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.fluid.ModFluidTags;
import com.shiory.atomicembers.registry.ModFluids;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.FluidTagsProvider;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public final class ModFluidTagsProvider extends FluidTagsProvider {
    public ModFluidTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
                                ExistingFileHelper files) {
        super(output, lookup, AtomicEmbers.MOD_ID, files);
    }

    @Override
    protected void addTags(HolderLookup.Provider lookup) {
        family(ModFluidTags.URANIUM, ModFluids.URANIUM_238,
                ModFluids.PRE_ENRICHED_URANIUM, ModFluids.ENRICHED_URANIUM);
        external(ModFluidTags.URANIUM, RegistryManager.MOLTEN_URANIUM.FLUID.get(),
                RegistryManager.MOLTEN_URANIUM.FLUID_FLOW.get());
        family(ModFluidTags.MOLTEN_SALTS, ModFluids.RED_SALT, ModFluids.HOT_RED_SALT,
                ModFluids.DEPLETED_RED_SALT);
        family(ModFluidTags.RADIOACTIVE, ModFluids.PRE_ENRICHED_URANIUM,
                ModFluids.ENRICHED_URANIUM, ModFluids.RED_SALT, ModFluids.HOT_RED_SALT,
                ModFluids.DEPLETED_RED_SALT);
        external(ModFluidTags.RADIOACTIVE, RegistryManager.MOLTEN_URANIUM.FLUID.get(),
                RegistryManager.MOLTEN_URANIUM.FLUID_FLOW.get());
        family(ModFluidTags.RADIANCE, ModFluids.RADIANCE);
        family(ModFluidTags.forge("alchemical_redstone"), ModFluids.ALCHEMICAL_REDSTONE);
        for (ModFluids.FluidFamily fluid : ModFluids.MOLTEN) {
            family(ModFluidTags.forge("molten_" + fluid.id()), fluid);
        }
    }

    private void external(net.minecraft.tags.TagKey<Fluid> tag, Fluid... fluids) {
        tag(tag).add(fluids);
    }

    private void family(net.minecraft.tags.TagKey<Fluid> tag,
                        ModFluids.FluidFamily... families) {
        var appender = tag(tag);
        for (ModFluids.FluidFamily family : families) {
            appender.add(family.source().get(), family.flowing().get());
        }
    }
}
