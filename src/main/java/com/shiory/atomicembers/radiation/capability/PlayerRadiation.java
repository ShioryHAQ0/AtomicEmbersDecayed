package com.shiory.atomicembers.radiation.capability;

import net.minecraft.nbt.CompoundTag;

public final class PlayerRadiation {
    private double totalDose;
    private double radiationRate;

    public double totalDose() { return totalDose; }
    public double radiationRate() { return radiationRate; }
    public void setTotalDose(double value) { totalDose = finiteNonNegative(value); }
    public void setRadiationRate(double value) { radiationRate = finiteNonNegative(value); }

    public CompoundTag serialize() {
        CompoundTag tag = new CompoundTag();
        tag.putDouble("dose", totalDose);
        return tag;
    }

    public void deserialize(CompoundTag tag) {
        setTotalDose(tag.getDouble("dose"));
        radiationRate = 0.0D;
    }

    public void copyPersistentFrom(PlayerRadiation source) {
        setTotalDose(source.totalDose);
    }

    private static double finiteNonNegative(double value) {
        return Double.isFinite(value) ? Math.max(0.0D, value) : 0.0D;
    }
}
