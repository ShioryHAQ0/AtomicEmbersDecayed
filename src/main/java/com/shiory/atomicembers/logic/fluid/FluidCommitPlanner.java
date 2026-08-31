package com.shiory.atomicembers.logic.fluid;

import java.util.Optional;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;

public final class FluidCommitPlanner {
    private FluidCommitPlanner() {
    }

    public static <T> Optional<FluidCommitPlan<T>> plan(
            int requestedFlow, int inputAmount, int primarySpace, int secondarySpace,
            int backpressureStep, IntFunction<T> simulation,
            ToIntFunction<T> hotAmount, ToIntFunction<T> coldAmount) {
        if (backpressureStep <= 0) {
            throw new IllegalArgumentException("backpressureStep must be positive");
        }
        int candidate = Math.max(0, Math.min(requestedFlow, inputAmount));
        while (candidate > 0) {
            T result = simulation.apply(candidate);
            int hot = hotAmount.applyAsInt(result);
            int cold = coldAmount.applyAsInt(result);
            if (hot >= 0 && cold >= 0 && hot + cold == candidate
                    && hot <= primarySpace && cold <= secondarySpace) {
                return Optional.of(new FluidCommitPlan<>(result, inputAmount,
                        candidate, hot, cold));
            }
            candidate = Math.max(0, candidate - backpressureStep);
        }
        return Optional.empty();
    }

    public static boolean snapshotStillValid(int currentAmount, FluidCommitPlan<?> plan) {
        return currentAmount == plan.inputSnapshotAmount();
    }
}
