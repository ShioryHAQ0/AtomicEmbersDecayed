package com.shiory.atomicembers.logic.fluid;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FluidCommitPlannerTest {
    private record Split(int flow, int hot, int cold) {}

    @Test
    void reducesFlowUntilBothOutputsFit() {
        FluidCommitPlan<Split> plan = FluidCommitPlanner.plan(
                50, 45, 20, 20, 10,
                flow -> new Split(flow, flow / 2, flow - flow / 2),
                Split::hot, Split::cold).orElseThrow();
        assertEquals(35, plan.inputAmount());
        assertEquals(17, plan.primaryOutputAmount());
        assertEquals(18, plan.secondaryOutputAmount());
        assertEquals(45, plan.inputSnapshotAmount());
        assertTrue(FluidCommitPlanner.snapshotStillValid(45, plan));
        assertFalse(FluidCommitPlanner.snapshotStillValid(44, plan));
    }

    @Test
    void producesNoPlanWhenBackpressureCannotBeCleared() {
        assertTrue(FluidCommitPlanner.plan(20, 20, 0, 0, 10,
                flow -> new Split(flow, flow, 0), Split::hot, Split::cold).isEmpty());
    }

    @Test
    void rejectsNonPositiveBackpressureStep() {
        assertThrows(IllegalArgumentException.class, () -> FluidCommitPlanner.plan(
                10, 10, 10, 10, 0, flow -> new Split(flow, flow, 0),
                Split::hot, Split::cold));
    }
}
