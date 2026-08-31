package com.shiory.atomicembers.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class RadiationConfig {
    public static final ForgeConfigSpec SPEC;
    public static final Values VALUES;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        VALUES = new Values(builder);
        SPEC = builder.build();
    }

    private RadiationConfig() {
    }

    public static final class Values {
        public final ForgeConfigSpec.BooleanValue enabled;
        public final ForgeConfigSpec.DoubleValue chunkScanRatio;
        public final ForgeConfigSpec.DoubleValue minimumBackgroundRadiation;
        public final ForgeConfigSpec.DoubleValue maximumBackgroundRadiation;
        public final ForgeConfigSpec.IntValue maximumChunksPerSecond;
        public final ForgeConfigSpec.IntValue containerPollTicks;
        public final ForgeConfigSpec.IntValue fallbackScanTicks;
        public final ForgeConfigSpec.DoubleValue riseRate;
        public final ForgeConfigSpec.DoubleValue decayPerSecond;
        public final ForgeConfigSpec.BooleanValue diffusion;
        public final ForgeConfigSpec.DoubleValue diffusionScanRatio;
        public final ForgeConfigSpec.IntValue maximumDiffusionChunks;
        public final ForgeConfigSpec.DoubleValue diffusionSpeed;
        public final ForgeConfigSpec.DoubleValue minimumDiffusionDifference;
        public final ForgeConfigSpec.BooleanValue itemRadiation;
        public final ForgeConfigSpec.DoubleValue itemMultiplier;
        public final ForgeConfigSpec.DoubleValue fluidContainerMultiplier;
        public final ForgeConfigSpec.DoubleValue itemWarningThreshold;
        public final ForgeConfigSpec.BooleanValue containerLeaks;
        public final ForgeConfigSpec.DoubleValue leakSeconds;
        public final ForgeConfigSpec.DoubleValue maximumDose;
        public final ForgeConfigSpec.DoubleValue fatalDoseMultiplier;
        public final ForgeConfigSpec.DoubleValue exposureMultiplier;
        public final ForgeConfigSpec.DoubleValue doseDecayRate;
        public final ForgeConfigSpec.DoubleValue spawnBlockingRadiation;
        public final ForgeConfigSpec.DoubleValue ignitionRadiation;
        public final ForgeConfigSpec.BooleanValue fatalRadiation;

        private Values(ForgeConfigSpec.Builder builder) {
            builder.push("radiation");
            enabled = builder.define("enabled", true);
            minimumBackgroundRadiation = builder.defineInRange("minimumBackgroundRadiation",
                    0.000002D, 0.0D, Double.MAX_VALUE);
            maximumBackgroundRadiation = builder.defineInRange("maximumBackgroundRadiation",
                    0.000005D, 0.0D, Double.MAX_VALUE);
            chunkScanRatio = builder.defineInRange("chunkScanRatio", 0.01D, 0.0D, 1.0D);
            maximumChunksPerSecond = builder.defineInRange("maximumChunksPerSecond", 100, 1, 10000);
            containerPollTicks = builder.defineInRange("containerPollTicks", 100, 1, 72000);
            fallbackScanTicks = builder.defineInRange("fallbackScanTicks", 1200, 1, 72000);
            riseRate = builder.defineInRange("chunkRiseRatePerSecond", 0.002D, 0.0D, 1.0D);
            decayPerSecond = builder.defineInRange("chunkDecayPerSecond", 0.002D, 0.0D, Double.MAX_VALUE);
            diffusion = builder.define("chunkDiffusion", true);
            diffusionScanRatio = builder.defineInRange("diffusionScanRatio", 0.04D, 0.0D, 1.0D);
            maximumDiffusionChunks = builder.defineInRange("maximumDiffusionChunksPerSecond", 100, 1, 10000);
            diffusionSpeed = builder.defineInRange("diffusionSpeed", 0.5D, 0.0D, Double.MAX_VALUE);
            minimumDiffusionDifference = builder.defineInRange("minimumDiffusionDifference", 0.000001D, 0.0D, Double.MAX_VALUE);
            itemRadiation = builder.define("itemRadiation", true);
            itemMultiplier = builder.defineInRange("itemRadiationMultiplier", 1.0D, 0.0D, Double.MAX_VALUE);
            fluidContainerMultiplier = builder.defineInRange("fluidContainerMultiplier", 10.0D, 0.0D, Double.MAX_VALUE);
            itemWarningThreshold = builder.defineInRange("itemWarningThreshold", 1.0D, 0.0D, Double.MAX_VALUE);
            containerLeaks = builder.define("containerLeaks", true);
            leakSeconds = builder.defineInRange("containerLeakSeconds", 1800.0D, 0.0D, Double.MAX_VALUE);
            maximumDose = builder.defineInRange("maximumPlayerDose", 1000.0D, 1.0D, Double.MAX_VALUE);
            fatalDoseMultiplier = builder.comment(
                            "A player dies at maximumPlayerDose multiplied by this value.")
                    .defineInRange("fatalDoseMultiplier", 1.6D, 1.0D, Double.MAX_VALUE);
            exposureMultiplier = builder.defineInRange("playerExposureMultiplier", 1.0D, 0.0D, Double.MAX_VALUE);
            doseDecayRate = builder.defineInRange("playerDoseDecayRatePerSecond", 0.00001D, 0.0D, 1.0D);
            spawnBlockingRadiation = builder.defineInRange("naturalSpawnBlockingRadiation", 1.0D, 0.0D, Double.MAX_VALUE);
            ignitionRadiation = builder.defineInRange("creatureIgnitionRadiation", 80.0D, 0.0D, Double.MAX_VALUE);
            fatalRadiation = builder.define("fatalRadiation", true);
            builder.pop();
        }
    }
}
