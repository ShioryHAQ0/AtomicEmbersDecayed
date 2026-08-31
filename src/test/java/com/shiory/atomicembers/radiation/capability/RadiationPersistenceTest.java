package com.shiory.atomicembers.radiation.capability;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RadiationPersistenceTest {
    @Test
    void freshChunkInitializesBackgroundOnlyOnce() {
        ChunkRadiation radiation = new ChunkRadiation();
        assertFalse(radiation.backgroundInitialized());
        assertTrue(radiation.initializeBackground(0.25D));
        assertFalse(radiation.initializeBackground(0.5D));
        assertEquals(0.25D, radiation.background());
    }

    @Test
    void playerPersistsDoseButNotDerivedRate() {
        PlayerRadiation original = new PlayerRadiation();
        original.setTotalDose(42.5D);
        original.setRadiationRate(7.0D);

        PlayerRadiation restored = new PlayerRadiation();
        restored.deserialize(original.serialize());
        assertEquals(42.5D, restored.totalDose());
        assertEquals(0.0D, restored.radiationRate());
    }

    @Test
    void chunkPersistsBackgroundAndLevelButNotRuntimeFields() {
        ChunkRadiation original = new ChunkRadiation(0.25D);
        original.setLevel(3.0D);
        original.setBuffer(4.0D);
        original.setLastUpdateTick(1234L);

        ChunkRadiation restored = new ChunkRadiation(0.5D);
        restored.deserialize(original.serialize());
        assertEquals(0.25D, restored.background());
        assertEquals(3.0D, restored.level());
        assertEquals(0.25D, restored.buffer());
        assertEquals(-1L, restored.lastUpdateTick());
    }

    @Test
    void invalidNumericValuesCannotPoisonPersistentState() {
        PlayerRadiation player = new PlayerRadiation();
        player.setTotalDose(Double.NaN);
        player.setRadiationRate(Double.POSITIVE_INFINITY);
        assertEquals(0.0D, player.totalDose());
        assertEquals(0.0D, player.radiationRate());
    }
}
