package com.shiory.atomicembers.radiation;

import com.shiory.atomicembers.AtomicEmbers;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;

public final class RadiationDamageTypes {
    public static final ResourceKey<DamageType> RADIATION = ResourceKey.create(
            Registries.DAMAGE_TYPE, AtomicEmbers.id("radiation"));

    private RadiationDamageTypes() {
    }
}
