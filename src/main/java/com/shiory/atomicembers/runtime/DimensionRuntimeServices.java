package com.shiory.atomicembers.runtime;

import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.config.RadiationConfig;
import com.shiory.atomicembers.logic.radiation.RadiationMath;
import com.shiory.atomicembers.radiation.capability.RadiationCapabilities;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = AtomicEmbers.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class DimensionRuntimeServices {
    private static final Map<ResourceKey<Level>, DimensionRuntimeService> SERVICES = new HashMap<>();

    private DimensionRuntimeServices() {
    }

    public static DimensionRuntimeService get(ServerLevel level) {
        return SERVICES.computeIfAbsent(level.dimension(), DimensionRuntimeService::new);
    }

    @SubscribeEvent
    public static void chunkLoad(ChunkEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level) {
            if (event.getChunk() instanceof LevelChunk chunk) {
                chunk.getCapability(RadiationCapabilities.CHUNK).ifPresent(radiation -> {
                    double background = RadiationMath.backgroundForChunk(level.getSeed(),
                            level.dimension().location().toString(), chunk.getPos().x, chunk.getPos().z,
                            RadiationConfig.VALUES.minimumBackgroundRadiation.get(),
                            RadiationConfig.VALUES.maximumBackgroundRadiation.get());
                    if (radiation.initializeBackground(background)) chunk.setUnsaved(true);
                });
            }
            get(level).enqueueRadiationScan(event.getChunk().getPos().toLong());
        }
    }

    @SubscribeEvent
    public static void chunkUnload(ChunkEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) {
            DimensionRuntimeService service = SERVICES.get(level.dimension());
            if (service != null) {
                service.removeRadiationScan(event.getChunk().getPos().toLong());
            }
        }
    }

    @SubscribeEvent
    public static void levelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) remove(level.dimension());
    }

    @SubscribeEvent
    public static void serverStopped(ServerStoppedEvent event) {
        SERVICES.values().forEach(DimensionRuntimeService::clear);
        SERVICES.clear();
    }

    private static void remove(ResourceKey<Level> dimension) {
        DimensionRuntimeService removed = SERVICES.remove(dimension);
        if (removed != null) removed.clear();
    }
}
