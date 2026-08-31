package com.shiory.atomicembers.logic.fluid;

public record FluidCommitPlan<T>(T simulation, int inputSnapshotAmount,
                                 int inputAmount, int primaryOutputAmount,
                                 int secondaryOutputAmount) {
    public FluidCommitPlan {
        if (inputSnapshotAmount < 0 || inputAmount <= 0
                || primaryOutputAmount < 0 || secondaryOutputAmount < 0
                || primaryOutputAmount + secondaryOutputAmount != inputAmount) {
            throw new IllegalArgumentException("Invalid fluid commit plan");
        }
    }
}
