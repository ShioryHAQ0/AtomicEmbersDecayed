package com.shiory.atomicembers.logic.structure;

public enum HorizontalDirection {
    NORTH(0, -1), EAST(1, 0), SOUTH(0, 1), WEST(-1, 0);

    private final int stepX;
    private final int stepZ;

    HorizontalDirection(int stepX, int stepZ) {
        this.stepX = stepX;
        this.stepZ = stepZ;
    }

    public int stepX() { return stepX; }
    public int stepZ() { return stepZ; }

    public HorizontalDirection clockwise() {
        return values()[(ordinal() + 1) & 3];
    }
}
