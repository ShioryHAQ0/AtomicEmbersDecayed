package com.shiory.atomicembers.feature.reactor;

import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.List;

public final class ReactorStructureDefinition {
    public static final int LENGTH = 6;
    public static final int INPUT_INDEX = 0;
    public static final int OUTPUT_INDEX = 37;
    public static final List<ReactorStructureCell> CELLS = createCells();

    private ReactorStructureDefinition() {}

    public static ReactorStructureCell cell(int index) {
        return index >= 0 && index < CELLS.size() ? CELLS.get(index) : null;
    }

    private static List<ReactorStructureCell> createCells() {
        List<ReactorStructureCell> cells = new ArrayList<>(38);
        cells.add(new ReactorStructureCell(INPUT_INDEX, BlockPos.ZERO, ReactorPartType.INPUT));
        int index = 1;
        for (int y = -1; y <= 1; y++) {
            for (int side = -1; side <= 1; side++) {
                for (int length = 1; length < LENGTH - 1; length++) {
                    cells.add(new ReactorStructureCell(index++, new BlockPos(length, y, side),
                            memberType(y, side)));
                }
            }
        }
        cells.add(new ReactorStructureCell(OUTPUT_INDEX,
                new BlockPos(LENGTH - 1, 0, 0), ReactorPartType.OUTPUT));
        return List.copyOf(cells);
    }

    private static ReactorPartType memberType(int y, int side) {
        if (y == 0 && side == 0) return ReactorPartType.ASHEN_STONE;
        if (y == 0 || side == 0) return ReactorPartType.DAWNSTONE;
        return ReactorPartType.URANIUM_238;
    }
}
