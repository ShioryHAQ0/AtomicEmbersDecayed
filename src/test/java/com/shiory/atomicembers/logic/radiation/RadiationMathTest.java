package com.shiory.atomicembers.logic.radiation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RadiationMathTest {
    @Test
    void riseComposesExponentiallyAcrossElapsedSeconds() {
        double twoSeconds = RadiationMath.updateLevel(0.0D, 10.0D,
                2.0D, 0.002D, 0.002D);
        assertEquals(10.0D * (1.0D - Math.pow(0.998D, 2.0D)),
                twoSeconds, 1.0E-12D);
    }

    @Test
    void decayCannotUndershootCurrentBuffer() {
        assertEquals(4.0D, RadiationMath.updateLevel(
                5.0D, 4.0D, 1000.0D, 0.002D, 0.002D));
    }

    @Test
    void diffusionUsesExcessAboveEachBackgroundAndConservesTransfer() {
        int selected = RadiationMath.selectedChunkCount(1000, 0.04D, 100);
        assertEquals(40, selected);
        double rate = RadiationMath.diffusionRate(0.5D, selected);
        assertEquals(0.0125D, rate, 1.0E-12D);
        assertEquals(0.1D, RadiationMath.diffusionTransfer(
                10.0D, 1.0D, 3.0D, 2.0D, 0.000001D, rate), 1.0E-12D);
    }

    @Test
    void minimumDifferenceSuppressesTinyTransfers() {
        assertEquals(0.0D, RadiationMath.diffusionTransfer(
                1.0000005D, 1.0D, 0.0D, 0.0D, 0.000001D, 0.5D));
    }

    @Test
    void chunkBackgroundIsStableBoundedAndDimensionSensitive() {
        double first = RadiationMath.backgroundForChunk(1234L, "minecraft:overworld",
                10, -20, 0.000002D, 0.000005D);
        assertEquals(first, RadiationMath.backgroundForChunk(1234L, "minecraft:overworld",
                10, -20, 0.000002D, 0.000005D));
        assertTrue(first >= 0.000002D && first < 0.000005D);
        assertNotEquals(first, RadiationMath.backgroundForChunk(1234L, "minecraft:the_nether",
                10, -20, 0.000002D, 0.000005D));
    }
}
