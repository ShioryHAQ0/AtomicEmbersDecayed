package com.shiory.atomicembers.logic.reactor;

public final class ReactorSimulation {
    private ReactorSimulation() {
    }

    public static ReactorSimulationResult simulate(ReactorSimulationInput input) {
        int hotAmount = calculateHotFuelAmount(input);
        int coldAmount = input.flowRate() - hotAmount;
        double smoothFlow = updateSmoothFlow(input);
        double targetPower = input.hasFuel()
                ? input.powerScalingConstant() * smoothFlow * input.fuelReactivity()
                / Math.max(input.coreTemperature(), input.minimumPowerTemperature())
                : 0.0D;
        double power = input.reactorPower()
                + (targetPower - input.reactorPower()) * input.powerResponseRate();
        if (Math.abs(power - targetPower) < 1.0E-9D) {
            power = targetPower;
        }

        double temperatureRange = input.hasFuel()
                ? input.hotFuelTemperature() - input.fuelTemperature() : 0.0D;
        double removedHeat = input.fuelSpecificHeat() * hotAmount * temperatureRange;
        double nextTemperature = input.coreTemperature()
                + (power - removedHeat) / input.coreThermalCapacity()
                - input.coreHeatDissipation();
        boolean exceedsMaximum = nextTemperature > input.maximumCoreTemperature();
        double temperature = clamp(nextTemperature, 0.0D, input.maximumCoreTemperature());
        return new ReactorSimulationResult(input.flowRate(), hotAmount, coldAmount,
                smoothFlow, targetPower, power, temperature, exceedsMaximum);
    }

    public static int calculateHotFuelAmount(ReactorSimulationInput input) {
        if (!input.hasFuel() || input.flowRate() <= 0) {
            return 0;
        }
        double exchange = 1.0D - Math.exp(-input.heatExchangeStrength()
                / (input.fuelSpecificHeat() * input.flowRate()));
        double maximumRise = input.hotFuelTemperature() - input.fuelTemperature();
        double rise = clamp(exchange * (input.coreTemperature() - input.fuelTemperature()),
                0.0D, maximumRise);
        int hotAmount = maximumRise <= 0.0D ? 0
                : (int) Math.floor(input.flowRate() * rise / maximumRise);
        return Math.max(0, Math.min(hotAmount, input.flowRate()));
    }

    public static double updateSmoothFlow(ReactorSimulationInput input) {
        if (!input.hasFuel()) {
            return 0.0D;
        }
        double smooth = input.smoothFlowRate();
        if (smooth < input.flowRate()) {
            smooth = Math.min(input.flowRate(), smooth + input.smoothFlowRise());
        } else if (smooth > input.flowRate()) {
            smooth += (input.flowRate() - smooth) * input.smoothFlowFallRate();
        }
        return Math.abs(smooth - input.flowRate()) < input.smoothFlowSnapThreshold()
                ? input.flowRate() : smooth;
    }

    private static double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(value, maximum));
    }
}
