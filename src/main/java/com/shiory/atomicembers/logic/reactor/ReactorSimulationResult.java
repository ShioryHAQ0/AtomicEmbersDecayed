package com.shiory.atomicembers.logic.reactor;

public record ReactorSimulationResult(
        int flowRate, int hotFuelAmount, int coldFuelAmount,
        double smoothFlowRate, double targetReactorPower, double reactorPower,
        double coreTemperature, boolean exceedsMaximumCoreTemperature) {
}
