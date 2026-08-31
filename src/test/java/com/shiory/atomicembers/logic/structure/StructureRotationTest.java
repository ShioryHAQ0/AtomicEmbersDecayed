package com.shiory.atomicembers.logic.structure;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StructureRotationTest {
    @Test
    void rotatesLegacyForwardAndRightAxes() {
        Int3 local = new Int3(2, 3, 1);
        assertEquals(new Int3(1, 3, -2), StructureRotation.rotate(local, HorizontalDirection.NORTH));
        assertEquals(new Int3(2, 3, 1), StructureRotation.rotate(local, HorizontalDirection.EAST));
        assertEquals(new Int3(-1, 3, 2), StructureRotation.rotate(local, HorizontalDirection.SOUTH));
        assertEquals(new Int3(-2, 3, -1), StructureRotation.rotate(local, HorizontalDirection.WEST));
    }

    @Test
    void appliesOriginAfterRotation() {
        assertEquals(new Int3(12, 67, 21), StructureRotation.toWorld(
                new Int3(10, 64, 20), new Int3(2, 3, 1), HorizontalDirection.EAST));
    }
}
