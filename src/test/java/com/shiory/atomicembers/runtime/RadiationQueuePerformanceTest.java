package com.shiory.atomicembers.runtime;

import com.shiory.atomicembers.logic.radiation.RadiationMath;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RadiationQueuePerformanceTest {
    @Test
    void dirtyChunkQueueDeduplicatesRepeatedSignals() {
        DimensionRuntimeService service = new DimensionRuntimeService(null);
        for (int i = 0; i < 100_000; i++) service.enqueueRadiationScan(42L);
        assertEquals(1, service.queuedRadiationScans());
        assertEquals(42L, service.pollRadiationScan().orElseThrow());
    }

    @Test
    void proportionalScansRemainBoundedForVeryLargeLoadedSets() {
        assertEquals(100, RadiationMath.selectedChunkCount(1_000_000, 0.01D, 100));
        assertEquals(100, RadiationMath.selectedChunkCount(1_000_000, 0.04D, 100));
    }
}
