package com.shiory.atomicembers.runtime;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.LinkedHashSet;
import java.util.OptionalLong;
import java.util.Set;
import com.shiory.atomicembers.radiation.RadiationSourceService;

/** Ephemeral per-dimension state. Nothing in this class is persisted. */
public final class DimensionRuntimeService {
    private final ResourceKey<Level> dimension;
    private final Set<Long> radiationScanQueue = new LinkedHashSet<>();
    private final Set<Long> loadedChunks = new LinkedHashSet<>();
    private final RadiationSourceService radiationSources = new RadiationSourceService();
    private long fallbackCursor = Long.MIN_VALUE;

    DimensionRuntimeService(ResourceKey<Level> dimension) {
        this.dimension = dimension;
    }

    public ResourceKey<Level> dimension() { return dimension; }
    public void enqueueRadiationScan(long chunkPosition) {
        loadedChunks.add(chunkPosition);
        radiationScanQueue.add(chunkPosition);
    }
    public void removeRadiationScan(long chunkPosition) {
        radiationScanQueue.remove(chunkPosition);
        loadedChunks.remove(chunkPosition);
        radiationSources.removeChunk(chunkPosition);
    }
    public int queuedRadiationScans() { return radiationScanQueue.size(); }
    public Set<Long> loadedChunks() { return Set.copyOf(loadedChunks); }
    public RadiationSourceService radiationSources() { return radiationSources; }

    public void enqueueNextFallbackScan() {
        if (loadedChunks.isEmpty()) return;
        long selected = loadedChunks.iterator().next();
        boolean takeNext = fallbackCursor == Long.MIN_VALUE;
        for (long candidate : loadedChunks) {
            if (takeNext) { selected = candidate; break; }
            if (candidate == fallbackCursor) takeNext = true;
        }
        fallbackCursor = selected;
        radiationScanQueue.add(selected);
    }

    public OptionalLong pollRadiationScan() {
        var iterator = radiationScanQueue.iterator();
        if (!iterator.hasNext()) return OptionalLong.empty();
        long value = iterator.next();
        iterator.remove();
        return OptionalLong.of(value);
    }

    void clear() {
        radiationScanQueue.clear();
        loadedChunks.clear();
        radiationSources.clear();
        fallbackCursor = Long.MIN_VALUE;
    }
}
