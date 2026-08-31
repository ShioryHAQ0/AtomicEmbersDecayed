package com.shiory.atomicembers.feature.centrifuge;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

final class CentrifugePlanningTest {
    @Test
    void positionsUseXThenZThenY() {
        List<BlockPos> positions = new ArrayList<>(List.of(
                new BlockPos(1, 2, 0), new BlockPos(-1, 2, 0),
                new BlockPos(0, 2, 1), new BlockPos(0, 1, -1),
                new BlockPos(0, 2, -1), new BlockPos(0, 1, 1),
                new BlockPos(-1, 1, 0), new BlockPos(1, 1, 0)));
        positions.sort(CentrifugePlanner.POSITION_ORDER);
        assertEquals(List.of(
                new BlockPos(-1, 1, 0), new BlockPos(-1, 2, 0),
                new BlockPos(0, 1, -1), new BlockPos(0, 2, -1),
                new BlockPos(0, 1, 1), new BlockPos(0, 2, 1),
                new BlockPos(1, 1, 0), new BlockPos(1, 2, 0)), positions);
    }
}
