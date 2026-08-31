package com.shiory.atomicembers.fluid;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FluidInfrastructureTest {
    @Test
    void radiationScalesByMilliBuckets() {
        FluidMaterialProperties properties = new FluidMaterialProperties(11.1D, 1.0D, 1.0D);
        assertEquals(11.1D, properties.radiationForAmount(1000), 1.0E-12D);
        assertEquals(2.775D, properties.radiationForAmount(250), 1.0E-12D);
        assertEquals(0.0D, properties.radiationForAmount(-1), 1.0E-12D);
        assertTrue(properties.isReactorFuel());
        assertFalse(FluidMaterialProperties.INERT.isReactorFuel());
    }
}
