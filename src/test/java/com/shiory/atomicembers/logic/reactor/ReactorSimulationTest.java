package com.shiory.atomicembers.logic.reactor;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReactorSimulationTest {
    private static ReactorSimulationInput input(boolean fuel, int flow, double smooth,
                                                double power, double temperature) {
        return new ReactorSimulationInput(fuel, flow, smooth, power, temperature,
                1.0D, 1.0D, 600.0D, 750.0D, 1.0D, 0.02D, 0.001D,
                300.0D, 47000.0D, 0.02D, 20.0D, 1000.0D,
                0.1D, 1000.0D);
    }

    @Test
    void legacyReferenceStepIsStable() {
        ReactorSimulationResult result = ReactorSimulation.simulate(
                input(true, 10, 0.0D, 0.0D, 700.0D));
        assertEquals(5, result.hotFuelAmount());
        assertEquals(5, result.coldFuelAmount());
        assertEquals(1.0D, result.smoothFlowRate(), 1.0E-12D);
        assertEquals(67.14285714285714D, result.targetReactorPower(), 1.0E-10D);
        assertEquals(1.3428571428571427D, result.reactorPower(), 1.0E-12D);
        assertEquals(700.0D + (result.reactorPower() - 750.0D) / 1000.0D - 0.1D,
                result.coreTemperature(), 1.0E-12D);
    }

    @Test
    void noFuelResetsSmoothedFlowAndCoolsCore() {
        ReactorSimulationResult result = ReactorSimulation.simulate(
                input(false, 0, 8.0D, 100.0D, 500.0D));
        assertEquals(0.0D, result.smoothFlowRate());
        assertEquals(0.0D, result.targetReactorPower());
        assertEquals(98.0D, result.reactorPower(), 1.0E-12D);
        assertEquals(499.998D, result.coreTemperature(), 1.0E-12D);
    }

    @Test
    void overheatIsReportedBeforeTemperatureIsClamped() {
        ReactorSimulationResult result = ReactorSimulation.simulate(
                input(true, 0, 1000.0D, 1_000_000.0D, 999.0D));
        assertTrue(result.exceedsMaximumCoreTemperature());
        assertEquals(1000.0D, result.coreTemperature());
    }
}
