package com.shiory.atomicembers.radiation.capability;

import com.shiory.atomicembers.AtomicEmbers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class RadiationCapabilityEvents {
    private static final ResourceLocation PLAYER_KEY = AtomicEmbers.id("player_radiation");
    private static final ResourceLocation CHUNK_KEY = AtomicEmbers.id("chunk_radiation");

    private RadiationCapabilityEvents() {
    }

    @Mod.EventBusSubscriber(modid = AtomicEmbers.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        private Registration() {}

        @SubscribeEvent
        public static void register(RegisterCapabilitiesEvent event) {
            event.register(PlayerRadiation.class);
            event.register(ChunkRadiation.class);
        }
    }

    @Mod.EventBusSubscriber(modid = AtomicEmbers.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class Attachment {
        private Attachment() {}

        @SubscribeEvent
        public static void attachEntity(AttachCapabilitiesEvent<Entity> event) {
            if (event.getObject() instanceof Player) {
                PlayerRadiationProvider provider = new PlayerRadiationProvider();
                event.addCapability(PLAYER_KEY, provider);
                event.addListener(provider::invalidate);
            }
        }

        @SubscribeEvent
        public static void attachChunk(AttachCapabilitiesEvent<LevelChunk> event) {
            ChunkRadiationProvider provider = new ChunkRadiationProvider();
            event.addCapability(CHUNK_KEY, provider);
            event.addListener(provider::invalidate);
        }

        @SubscribeEvent
        public static void clonePlayer(PlayerEvent.Clone event) {
            if (event.isWasDeath()) return;
            event.getOriginal().reviveCaps();
            event.getOriginal().getCapability(RadiationCapabilities.PLAYER).ifPresent(oldData ->
                    event.getEntity().getCapability(RadiationCapabilities.PLAYER).ifPresent(
                            newData -> newData.copyPersistentFrom(oldData)));
            event.getOriginal().invalidateCaps();
        }
    }
}
