package com.shiory.atomicembers.logic.pump;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PumpLeaseMathTest {
    @Test
    void preservesLegacyInclusiveExpiryTick() {
        long expiry = PumpLeaseMath.renewedUntil(100L, PumpLeaseMath.LEGACY_LEASE_TICKS);
        assertEquals(161L, expiry);
        assertFalse(PumpLeaseMath.isExpired(expiry, 161L));
        assertTrue(PumpLeaseMath.isExpired(expiry, 162L));
    }

    @Test
    void calculatesRequestedFlowAndCeilingPumpCount() {
        assertEquals(30, PumpLeaseMath.requestedFlow(3, 10));
        assertEquals(0, PumpLeaseMath.requiredPumps(0, 10));
        assertEquals(1, PumpLeaseMath.requiredPumps(1, 10));
        assertEquals(2, PumpLeaseMath.requiredPumps(11, 10));
    }

    @Test
    void rejectsInvalidDivisorAndIntegerOverflow() {
        assertThrows(IllegalArgumentException.class,
                () -> PumpLeaseMath.requiredPumps(1, 0));
        assertThrows(ArithmeticException.class,
                () -> PumpLeaseMath.requestedFlow(Integer.MAX_VALUE, 2));
    }
}
