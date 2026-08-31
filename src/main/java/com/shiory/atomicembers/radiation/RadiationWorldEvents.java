package com.shiory.atomicembers.radiation;

import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.config.RadiationConfig;
import com.shiory.atomicembers.logic.radiation.RadiationMath;
import com.shiory.atomicembers.radiation.capability.ChunkRadiation;
import com.shiory.atomicembers.radiation.capability.RadiationCapabilities;
import com.shiory.atomicembers.runtime.DimensionRuntimeService;
import com.shiory.atomicembers.runtime.DimensionRuntimeServices;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Mod.EventBusSubscriber(modid = AtomicEmbers.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RadiationWorldEvents {
    private static final Direction[] HORIZONTAL = {
            Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

    private RadiationWorldEvents() {
    }

    @SubscribeEvent
    public static void levelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.START || !(event.level instanceof ServerLevel level)
                || !RadiationConfig.VALUES.enabled.get()) return;
        DimensionRuntimeService runtime = DimensionRuntimeServices.get(level);
        if (level.getGameTime() % RadiationConfig.VALUES.fallbackScanTicks.get() == 0L)
            runtime.enqueueNextFallbackScan();
        long initial = runtime.pollRadiationScan().orElse(Long.MIN_VALUE);
        runtime.radiationSources().tick(level, initial);
        if (level.getGameTime() % 20L != 0L) return;

        List<Long> loaded = new ArrayList<>(runtime.loadedChunks());
        Set<Long> selected = new LinkedHashSet<>();
        for (Player player : level.players()) selected.add(new ChunkPos(player.blockPosition()).toLong());
        int additional = RadiationMath.selectedChunkCount(loaded.size(),
                RadiationConfig.VALUES.chunkScanRatio.get(),
                RadiationConfig.VALUES.maximumChunksPerSecond.get());
        int start = loaded.isEmpty() ? 0 : level.random.nextInt(loaded.size());
        for (int i = 0; i < loaded.size() && additional > 0; i++)
            if (selected.add(loaded.get((start + i) % loaded.size()))) additional--;
        for (long key : selected) updateChunk(level, runtime, key);
        diffuse(level, runtime, loaded);
    }

    @SubscribeEvent
    public static void blockPlaced(BlockEvent.EntityPlaceEvent event) {
        if (event.getLevel() instanceof ServerLevel level)
            DimensionRuntimeServices.get(level).radiationSources().markDirty(event.getPos());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void blockBroken(BlockEvent.BreakEvent event) {
        if (!event.isCanceled() && event.getLevel() instanceof ServerLevel level)
            DimensionRuntimeServices.get(level).radiationSources().markDirty(event.getPos());
    }

    @SubscribeEvent
    public static void livingTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)
                || event.getEntity() instanceof Player
                || Math.floorMod(level.getGameTime() + event.getEntity().getId(), 20L) != 0L) return;
        level.getChunkAt(event.getEntity().blockPosition())
                .getCapability(RadiationCapabilities.CHUNK).ifPresent(radiation -> {
                    if (radiation.level() > RadiationConfig.VALUES.ignitionRadiation.get()) {
                        event.getEntity().setSecondsOnFire(2);
                        event.getEntity().addEffect(new net.minecraft.world.effect.MobEffectInstance(
                                net.minecraft.world.effect.MobEffects.WITHER, 40, 0, true, true));
                    }
                });
    }

    @SubscribeEvent
    public static void spawnCheck(MobSpawnEvent.PositionCheck event) {
        if (event.getSpawnType() == MobSpawnType.SPAWNER
                || event.getSpawnType() == MobSpawnType.CHUNK_GENERATION
                || !RadiationConfig.VALUES.enabled.get()) return;
        ServerLevel level = event.getLevel().getLevel();
        int chunkX = event.getEntity().blockPosition().getX() >> 4;
        int chunkZ = event.getEntity().blockPosition().getZ() >> 4;
        LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
        if (chunk == null) return;
        chunk.getCapability(RadiationCapabilities.CHUNK).ifPresent(radiation -> {
            if (radiation.level() > RadiationConfig.VALUES.spawnBlockingRadiation.get())
                event.setResult(Event.Result.DENY);
        });
    }

    private static void updateChunk(ServerLevel level, DimensionRuntimeService runtime, long key) {
        LevelChunk chunk = level.getChunkSource().getChunkNow(ChunkPos.getX(key), ChunkPos.getZ(key));
        if (chunk == null) return;
        chunk.getCapability(RadiationCapabilities.CHUNK).ifPresent(radiation -> {
            long now = level.getGameTime();
            if (radiation.lastUpdateTick() == now) return;
            long elapsedTicks = radiation.lastUpdateTick() < 0L ? 20L
                    : Math.max(1L, now - radiation.lastUpdateTick());
            double buffer = radiation.background() + runtime.radiationSources().chunkRadiation(key);
            radiation.setBuffer(buffer);
            radiation.setLevel(RadiationMath.updateLevel(radiation.level(), buffer,
                    elapsedTicks / 20.0D, RadiationConfig.VALUES.riseRate.get(),
                    RadiationConfig.VALUES.decayPerSecond.get()));
            radiation.setLastUpdateTick(now);
            chunk.setUnsaved(true);
        });
    }

    private static void diffuse(ServerLevel level, DimensionRuntimeService runtime, List<Long> loaded) {
        if (!RadiationConfig.VALUES.diffusion.get() || loaded.isEmpty()) return;
        int count = RadiationMath.selectedChunkCount(loaded.size(),
                RadiationConfig.VALUES.diffusionScanRatio.get(),
                RadiationConfig.VALUES.maximumDiffusionChunks.get());
        double rate = RadiationMath.diffusionRate(RadiationConfig.VALUES.diffusionSpeed.get(), count);
        int start = level.random.nextInt(loaded.size());
        for (int i = 0; i < count; i++) {
            long sourceKey = loaded.get((start + i) % loaded.size());
            LevelChunk source = level.getChunkSource().getChunkNow(
                    ChunkPos.getX(sourceKey), ChunkPos.getZ(sourceKey));
            Direction direction = HORIZONTAL[level.random.nextInt(HORIZONTAL.length)];
            LevelChunk neighbor = level.getChunkSource().getChunkNow(
                    ChunkPos.getX(sourceKey) + direction.getStepX(),
                    ChunkPos.getZ(sourceKey) + direction.getStepZ());
            if (source == null || neighbor == null) continue;
            source.getCapability(RadiationCapabilities.CHUNK).ifPresent(a ->
                    neighbor.getCapability(RadiationCapabilities.CHUNK).ifPresent(b -> {
                        double transfer = RadiationMath.diffusionTransfer(a.level(), a.background(),
                                b.level(), b.background(),
                                RadiationConfig.VALUES.minimumDiffusionDifference.get(), rate);
                        if (transfer > 0.0D) {
                            a.setLevel(a.level() - transfer);
                            b.setLevel(b.level() + transfer);
                            source.setUnsaved(true);
                            neighbor.setUnsaved(true);
                        }
                    }));
        }
    }
}
