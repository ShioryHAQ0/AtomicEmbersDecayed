package com.shiory.atomicembers.network;

public final class ClientRadiationState {
    private static volatile Snapshot snapshot = Snapshot.EMPTY;

    private ClientRadiationState() {
    }

    public static Snapshot get() { return snapshot; }
    static void accept(PlayerRadiationSync payload) {
        snapshot = new Snapshot(nonNegative(payload.totalDose()),
                nonNegative(payload.radiationRate()), nonNegative(payload.targetRate()),
                positive(payload.maximumDose()));
    }

    private static double nonNegative(double value) {
        return Double.isFinite(value) ? Math.max(0.0D, value) : 0.0D;
    }

    private static double positive(double value) {
        return Double.isFinite(value) && value > 0.0D ? value : 1.0D;
    }

    public record Snapshot(double totalDose, double radiationRate,
                           double targetRate, double maximumDose) {
        public static final Snapshot EMPTY = new Snapshot(0.0D, 0.0D, 0.0D, 1.0D);
    }
}
