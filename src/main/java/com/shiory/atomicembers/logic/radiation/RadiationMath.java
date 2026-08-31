package com.shiory.atomicembers.logic.radiation;

public final class RadiationMath {
    private RadiationMath() {
    }

    public static double updateLevel(double level, double buffer, double elapsedSeconds,
                                     double riseRatePerSecond, double decayPerSecond) {
        if (buffer > level) {
            double effectiveRate = 1.0D - Math.pow(1.0D - riseRatePerSecond,
                    Math.max(0.0D, elapsedSeconds));
            return level + (buffer - level) * effectiveRate;
        }
        if (buffer < level) {
            return Math.max(buffer, level - decayPerSecond * Math.max(0.0D, elapsedSeconds));
        }
        return level;
    }

    public static int selectedChunkCount(int loadedChunks, double scanRatio, int maximum) {
        if (loadedChunks <= 0 || scanRatio <= 0.0D || maximum <= 0) {
            return 0;
        }
        return Math.min(loadedChunks,
                Math.min((int) Math.ceil(loadedChunks * scanRatio), maximum));
    }

    public static double diffusionRate(double diffusionSpeed, int selectedChunks) {
        return selectedChunks <= 0 ? 0.0D
                : Math.min(1.0D, Math.max(0.0D, diffusionSpeed) / selectedChunks);
    }

    public static double diffusionTransfer(double sourceLevel, double sourceBackground,
                                           double neighborLevel, double neighborBackground,
                                           double minimumDifference, double diffusionRate) {
        double sourceExcess = Math.max(0.0D, sourceLevel - sourceBackground);
        double neighborExcess = Math.max(0.0D, neighborLevel - neighborBackground);
        double difference = sourceExcess - neighborExcess;
        return difference <= minimumDifference ? 0.0D
                : difference * Math.max(0.0D, Math.min(1.0D, diffusionRate));
    }

    public static double backgroundForChunk(long worldSeed, String dimension, int chunkX, int chunkZ,
                                            double minimum, double maximum) {
        double low = Math.max(0.0D, Math.min(minimum, maximum));
        double high = Math.max(low, Math.max(minimum, maximum));
        if (high == low) return low;
        long mixed = mix64(worldSeed ^ ((long) dimension.hashCode() * 0x9E3779B97F4A7C15L)
                ^ ((long) chunkX * 0xC2B2AE3D27D4EB4FL)
                ^ ((long) chunkZ * 0x165667B19E3779F9L));
        double unit = (mixed >>> 11) * 0x1.0p-53;
        return low + (high - low) * unit;
    }

    private static long mix64(long value) {
        value = (value ^ (value >>> 30)) * 0xBF58476D1CE4E5B9L;
        value = (value ^ (value >>> 27)) * 0x94D049BB133111EBL;
        return value ^ (value >>> 31);
    }
}
