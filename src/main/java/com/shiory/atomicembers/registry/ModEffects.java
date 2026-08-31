package com.shiory.atomicembers.registry;

import com.shiory.atomicembers.radiation.effect.RadiationWardEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.RegistryObject;

public final class ModEffects {
    public static final RegistryObject<MobEffect> RADIATION_WARD =
            ModRegistries.MOB_EFFECTS.register("radiation_ward", RadiationWardEffect::new);

    private ModEffects() {
    }

    public static void init() {
    }
}
