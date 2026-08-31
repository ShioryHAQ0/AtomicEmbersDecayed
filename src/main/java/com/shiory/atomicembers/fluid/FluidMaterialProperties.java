package com.shiory.atomicembers.fluid;

public record FluidMaterialProperties(double radiationPerBucket,
                                      double reactivity,
                                      double specificHeatCapacity) {
    public static final FluidMaterialProperties INERT = new FluidMaterialProperties(0.0D, 0.0D, 0.0D);

    public double radiationForAmount(int milliBuckets) {
        return radiationPerBucket * Math.max(0, milliBuckets) / 1000.0D;
    }

    public boolean isReactorFuel() {
        return reactivity > 0.0D && specificHeatCapacity > 0.0D;
    }
}
