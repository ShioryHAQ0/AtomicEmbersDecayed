package com.shiory.atomicembers.logic.reactor;

public record ReactorSimulationInput(
        boolean hasFuel, int flowRate, double smoothFlowRate, double reactorPower,
        double coreTemperature, double fuelReactivity, double fuelSpecificHeat,
        double fuelTemperature, double hotFuelTemperature, double smoothFlowRise,
        double smoothFlowFallRate, double smoothFlowSnapThreshold,
        double minimumPowerTemperature, double powerScalingConstant,
        double powerResponseRate, double heatExchangeStrength,
        double coreThermalCapacity, double coreHeatDissipation,
        double maximumCoreTemperature) {
}
