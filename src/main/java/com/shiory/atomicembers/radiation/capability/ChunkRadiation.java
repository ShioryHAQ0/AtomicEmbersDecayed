package com.shiory.atomicembers.radiation.capability;

import net.minecraft.nbt.CompoundTag;

public final class ChunkRadiation {
    public static final double DEFAULT_MINIMUM = 0.000002D;
    public static final double DEFAULT_MAXIMUM_BACKGROUND = 0.000005D;

    private double background;
    private double level;
    private double buffer;
    private long lastUpdateTick = -1L;
    private boolean backgroundInitialized;

    public ChunkRadiation() {
        background = DEFAULT_MINIMUM;
        level = background;
        buffer = background;
    }

    public ChunkRadiation(double background) {
        this();
        setBackground(background);
    }

    public double background() { return background; }
    public double level() { return level; }
    public double buffer() { return buffer; }
    public long lastUpdateTick() { return lastUpdateTick; }
    public boolean backgroundInitialized() { return backgroundInitialized; }
    public void setLevel(double value) { level = Math.max(background, finite(value, background)); }
    public void setBuffer(double value) { buffer = Math.max(background, finite(value, background)); }
    public void setLastUpdateTick(long value) { lastUpdateTick = value; }

    public void setBackground(double value) {
        background = Math.max(0.0D, finite(value, DEFAULT_MINIMUM));
        level = Math.max(level, background);
        buffer = Math.max(buffer, background);
        backgroundInitialized = true;
    }

    public boolean initializeBackground(double value) {
        if (backgroundInitialized) return false;
        setBackground(value);
        level = background;
        buffer = background;
        return true;
    }

    public CompoundTag serialize() {
        CompoundTag tag = new CompoundTag();
        tag.putDouble("background", background);
        tag.putDouble("level", level);
        return tag;
    }

    public void deserialize(CompoundTag tag) {
        if (tag.contains("background")) setBackground(tag.getDouble("background"));
        setLevel(tag.getDouble("level"));
        buffer = background;
        lastUpdateTick = -1L;
    }

    private static double finite(double value, double fallback) {
        return Double.isFinite(value) ? value : fallback;
    }
}
