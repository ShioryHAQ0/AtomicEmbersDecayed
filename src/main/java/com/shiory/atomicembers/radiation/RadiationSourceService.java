package com.shiory.atomicembers.radiation;

import com.shiory.atomicembers.config.RadiationConfig;
import com.shiory.atomicembers.AtomicEmbers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/** Ephemeral index of radioactive fluid handlers in loaded chunks. */
public final class RadiationSourceService {
    private static final int POSITION_UPDATES_PER_TICK = 16;
    private final Map<Long, ChunkSources> chunks = new HashMap<>();
    private final ArrayDeque<BlockPos> dirtyQueue = new ArrayDeque<>();
    private final Set<BlockPos> dirtySet = new LinkedHashSet<>();
    private final ArrayDeque<BlockPos> pollingQueue = new ArrayDeque<>();

    public void tick(ServerLevel level, long initialScanChunk) {
        if (initialScanChunk != Long.MIN_VALUE) rebuild(level, initialScanChunk);
        for (int i = 0; i < POSITION_UPDATES_PER_TICK && !dirtyQueue.isEmpty(); i++) {
            BlockPos pos = dirtyQueue.removeFirst();
            dirtySet.remove(pos);
            refresh(level, pos, true);
        }
        if (level.getGameTime() % RadiationConfig.VALUES.containerPollTicks.get() == 0L) {
            int count = Math.min(POSITION_UPDATES_PER_TICK, pollingQueue.size());
            for (int i = 0; i < count; i++) {
                BlockPos pos = pollingQueue.removeFirst();
                refresh(level, pos, false);
                if (level.hasChunkAt(pos) && level.getBlockEntity(pos) != null) pollingQueue.addLast(pos);
            }
        }
    }

    public void markDirty(BlockPos pos) {
        BlockPos immutable = pos.immutable();
        if (dirtySet.add(immutable)) dirtyQueue.addLast(immutable);
    }

    public double chunkRadiation(long chunkKey) {
        ChunkSources sources = chunks.get(chunkKey);
        return sources == null ? 0.0D : Math.max(0.0D, sources.total);
    }

    public void removeChunk(long key) {
        ChunkSources removed = chunks.remove(key);
        if (removed != null) {
            Set<BlockPos> positions = removed.values.keySet();
            dirtyQueue.removeIf(positions::contains);
            dirtySet.removeAll(positions);
            pollingQueue.removeIf(positions::contains);
        }
    }

    public void clear() {
        chunks.clear(); dirtyQueue.clear(); dirtySet.clear(); pollingQueue.clear();
    }

    private void rebuild(ServerLevel level, long key) {
        int x = net.minecraft.world.level.ChunkPos.getX(key);
        int z = net.minecraft.world.level.ChunkPos.getZ(key);
        LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
        if (chunk == null) return;
        long started = System.nanoTime();
        AtomicEmbers.LOGGER.info(
                "Radiation chunk scan begin: dimension={}, chunk=[{},{}], blockEntities={}",
                level.dimension().location(), x, z, chunk.getBlockEntities().size());
        removeChunk(key);
        ChunkSources sources = new ChunkSources();
        chunks.put(key, sources);
        for (BlockEntity entity : chunk.getBlockEntities().values()) {
            double radiation = scanTimed(entity, "chunk-rebuild");
            if (radiation >= 0.0D) {
                sources.values.put(entity.getBlockPos().immutable(), radiation);
                sources.total += radiation;
                pollingQueue.addLast(entity.getBlockPos().immutable());
            }
        }
        double millis = (System.nanoTime() - started) / 1_000_000.0D;
        AtomicEmbers.LOGGER.info(
                "Radiation chunk scan end: dimension={}, chunk=[{},{}], elapsedMs={}",
                level.dimension().location(), x, z,
                String.format(java.util.Locale.ROOT, "%.3f", millis));
    }

    private void refresh(ServerLevel level, BlockPos pos, boolean discover) {
        long key = new net.minecraft.world.level.ChunkPos(pos).toLong();
        ChunkSources sources = chunks.computeIfAbsent(key, ignored -> new ChunkSources());
        Double previous = sources.values.get(pos);
        BlockEntity entity = level.getBlockEntity(pos);
        double radiation = entity == null ? -1.0D : scanTimed(entity,
                discover ? "dirty-refresh" : "poll-refresh");
        if (radiation < 0.0D) {
            if (previous != null) { sources.total -= previous; sources.values.remove(pos); }
            return;
        }
        if (previous == null && !discover) return;
        sources.total += radiation - (previous == null ? 0.0D : previous);
        sources.values.put(pos.immutable(), radiation);
        if (previous == null) pollingQueue.addLast(pos.immutable());
    }

    /** Returns -1 when no fluid capability exists, otherwise total contained radiation. */
    private static double scan(BlockEntity entity) {
        return FluidRadiationScanner.scan(entity);
    }

    private static double scanTimed(BlockEntity entity, String operation) {
        long started = System.nanoTime();
        AtomicEmbers.LOGGER.info(
                "Radiation block entity scan begin: operation={}, pos={}, type={}",
                operation, entity.getBlockPos(), entity.getClass().getName());
        double result = scan(entity);
        double millis = (System.nanoTime() - started) / 1_000_000.0D;
        AtomicEmbers.LOGGER.info(
                "Radiation block entity scan end: operation={}, pos={}, type={}, radiation={}, elapsedMs={}",
                operation, entity.getBlockPos(), entity.getClass().getName(), result,
                String.format(java.util.Locale.ROOT, "%.3f", millis));
        return result;
    }

    private static final class ChunkSources {
        private final Map<BlockPos, Double> values = new HashMap<>();
        private double total;
    }
}
