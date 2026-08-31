package com.shiory.atomicembers.logic.pump;

public final class PumpLeaseMath {
    public static final long LEGACY_LEASE_TICKS = 61L;
    public static final long LEGACY_PRUNE_INTERVAL_TICKS = 20L;

    private PumpLeaseMath() {
    }

    public static long renewedUntil(long currentTick, long lifetimeTicks) {
        if (lifetimeTicks < 0L) {
            throw new IllegalArgumentException("lifetimeTicks must not be negative");
        }
        return Math.addExact(currentTick, lifetimeTicks);
    }

    /** Legacy leases remain valid on their expiry tick and expire on the following tick. */
    public static boolean isExpired(long expiryTick, long currentTick) {
        return expiryTick < currentTick;
    }

    public static int requestedFlow(int activePumps, int flowPerPump) {
        if (activePumps <= 0 || flowPerPump <= 0) {
            return 0;
        }
        return Math.toIntExact((long) activePumps * flowPerPump);
    }

    public static int requiredPumps(int flowRate, int flowPerPump) {
        if (flowRate <= 0) {
            return 0;
        }
        if (flowPerPump <= 0) {
            throw new IllegalArgumentException("flowPerPump must be positive");
        }
        return (int) (((long) flowRate + flowPerPump - 1L) / flowPerPump);
    }

    public static long nextPruneTick(long currentTick, long intervalTicks) {
        if (intervalTicks <= 0L) {
            throw new IllegalArgumentException("intervalTicks must be positive");
        }
        return Math.addExact(currentTick, intervalTicks);
    }
}
