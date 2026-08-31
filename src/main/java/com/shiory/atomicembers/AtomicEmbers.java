package com.shiory.atomicembers;

import com.mojang.logging.LogUtils;
import com.shiory.atomicembers.registry.ModRegistries;
import com.shiory.atomicembers.registry.ModTiers;
import com.shiory.atomicembers.fluid.FluidMaterialRegistry;
import com.shiory.atomicembers.network.ModNetwork;
import com.shiory.atomicembers.radiation.RadiationItemRegistry;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import com.shiory.atomicembers.config.RadiationConfig;
import com.shiory.atomicembers.config.ReactorConfig;
import com.shiory.atomicembers.compat.embers.AtomicEmbersAugments;
import com.shiory.atomicembers.compat.embers.EmbersResearchCompat;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(AtomicEmbers.MOD_ID)
public final class AtomicEmbers {
    public static final String MOD_ID = "atomicembers";
    public static final String NAME = "Atomic Embers Decayed";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static net.minecraft.resources.ResourceLocation id(String path) {
        return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public AtomicEmbers() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModRegistries.register(modBus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON,
                RadiationConfig.SPEC, "atomicembers-radiation.toml");
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON,
                ReactorConfig.SPEC, "atomicembers-reactor.toml");
        ModNetwork.register();
        modBus.addListener(this::commonSetup);
        LOGGER.info("Initializing {}", NAME);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ModTiers.register();
            FluidMaterialRegistry.bootstrap();
            RadiationItemRegistry.bootstrap();
            AtomicEmbersAugments.bootstrap();
            EmbersResearchCompat.bootstrap();
        });
    }
}
