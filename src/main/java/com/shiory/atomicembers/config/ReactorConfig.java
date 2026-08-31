package com.shiory.atomicembers.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ReactorConfig {
    public static final ForgeConfigSpec SPEC;
    public static final Values VALUES;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        VALUES = new Values(builder);
        SPEC = builder.build();
    }

    private ReactorConfig() {}

    public static final class Values {
        public final ForgeConfigSpec.DoubleValue standardMaximumTemperature;
        public final ForgeConfigSpec.DoubleValue apprenticeMaximumTemperature;
        public final ForgeConfigSpec.DoubleValue standardPumpFailureTemperature;
        public final ForgeConfigSpec.DoubleValue apprenticePumpFailureTemperature;
        public final ForgeConfigSpec.DoubleValue pumpFailureChancePerSecond;
        public final ForgeConfigSpec.IntValue pumpFlowMbPerSecond;
        public final ForgeConfigSpec.DoubleValue pumpEmberCapacity;
        public final ForgeConfigSpec.DoubleValue pumpEmberCost;
        public final ForgeConfigSpec.IntValue pumpConsumptionIntervalSeconds;
        public final ForgeConfigSpec.IntValue backpressureStepMb;
        public final ForgeConfigSpec.DoubleValue smoothFlowRise;
        public final ForgeConfigSpec.DoubleValue smoothFlowFallRate;
        public final ForgeConfigSpec.DoubleValue minimumPowerTemperature;
        public final ForgeConfigSpec.DoubleValue powerScalingConstant;
        public final ForgeConfigSpec.DoubleValue powerResponseRate;
        public final ForgeConfigSpec.DoubleValue heatExchangeStrength;
        public final ForgeConfigSpec.DoubleValue standardThermalCapacity;
        public final ForgeConfigSpec.DoubleValue apprenticeThermalCapacity;
        public final ForgeConfigSpec.DoubleValue heatDissipationPerSecond;
        public final ForgeConfigSpec.DoubleValue emberGenerationMinimumTemperature;
        public final ForgeConfigSpec.DoubleValue reactorPowerPerEmber;
        public final ForgeConfigSpec.DoubleValue accidentRadiationSeconds;
        public final ForgeConfigSpec.DoubleValue overheatAlarmTemperature;
        public final ForgeConfigSpec.IntValue overheatAlarmIntervalSeconds;
        public final ForgeConfigSpec.DoubleValue overheatAlarmRadius;

        private Values(ForgeConfigSpec.Builder builder) {
            builder.push("reactor");
            standardMaximumTemperature = builder.defineInRange(
                    "standardMaximumTemperature", 1000.0D, 1.0D, 10000.0D);
            apprenticeMaximumTemperature = builder.defineInRange(
                    "apprenticeMaximumTemperature", 900.0D, 1.0D, 10000.0D);
            standardPumpFailureTemperature = builder.defineInRange(
                    "standardPumpFailureTemperature", 950.0D, 0.0D, 10000.0D);
            apprenticePumpFailureTemperature = builder.defineInRange(
                    "apprenticePumpFailureTemperature", 850.0D, 0.0D, 10000.0D);
            pumpFailureChancePerSecond = builder.defineInRange(
                    "pumpFailureChancePerSecond", 0.1D, 0.0D, 1.0D);
            pumpFlowMbPerSecond = builder.defineInRange("pumpFlowMbPerSecond", 10, 1, 10000);
            pumpEmberCapacity = builder.defineInRange("pumpEmberCapacity", 100.0D, 1.0D, Double.MAX_VALUE);
            pumpEmberCost = builder.defineInRange("pumpEmberCost", 10.0D, 0.0D, Double.MAX_VALUE);
            pumpConsumptionIntervalSeconds = builder.defineInRange(
                    "pumpConsumptionIntervalSeconds", 10, 1, 3600);
            backpressureStepMb = builder.defineInRange("backpressureStepMb", 10, 1, 10000);
            smoothFlowRise = builder.defineInRange("smoothFlowRiseMbPerSecond", 1.0D, 0.0D, Double.MAX_VALUE);
            smoothFlowFallRate = builder.defineInRange("smoothFlowFallRatePerSecond", 0.02D, 0.0D, 1.0D);
            minimumPowerTemperature = builder.defineInRange("minimumPowerTemperature", 300.0D, 1.0D, 10000.0D);
            powerScalingConstant = builder.defineInRange("powerScalingConstant", 47000.0D, 0.0D, Double.MAX_VALUE);
            powerResponseRate = builder.defineInRange("powerResponseRatePerSecond", 0.02D, 0.0D, 1.0D);
            heatExchangeStrength = builder.defineInRange("heatExchangeStrength", 20.0D, 0.0D, Double.MAX_VALUE);
            standardThermalCapacity = builder.defineInRange("standardThermalCapacity", 1000.0D, 0.000001D, Double.MAX_VALUE);
            apprenticeThermalCapacity = builder.defineInRange("apprenticeThermalCapacity", 200.0D, 0.000001D, Double.MAX_VALUE);
            heatDissipationPerSecond = builder.defineInRange("heatDissipationPerSecond", 0.1D, 0.0D, Double.MAX_VALUE);
            emberGenerationMinimumTemperature = builder.defineInRange(
                    "emberGenerationMinimumTemperature", 600.0D, 0.0D, 10000.0D);
            reactorPowerPerEmber = builder.defineInRange(
                    "reactorPowerPerEmber", 0.01D, 0.0D, Double.MAX_VALUE);
            accidentRadiationSeconds = builder.defineInRange(
                    "accidentRadiationSeconds", 1800.0D, 0.0D, Double.MAX_VALUE);
            overheatAlarmTemperature = builder.defineInRange(
                    "overheatAlarmTemperature", 850.0D, 0.0D, 10000.0D);
            overheatAlarmIntervalSeconds = builder.defineInRange(
                    "overheatAlarmIntervalSeconds", 20, 1, 3600);
            overheatAlarmRadius = builder.defineInRange(
                    "overheatAlarmRadius", 64.0D, 0.0D, 1024.0D);
            builder.pop();
        }
    }
}
