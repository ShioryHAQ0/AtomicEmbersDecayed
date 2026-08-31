package com.shiory.atomicembers.logic.structure;

public final class StructureRotation {
    private StructureRotation() {
    }

    /** Local X points forward, local Z points 90 degrees clockwise, matching the legacy reactor. */
    public static Int3 rotate(Int3 local, HorizontalDirection forward) {
        HorizontalDirection right = forward.clockwise();
        return new Int3(forward.stepX() * local.x() + right.stepX() * local.z(),
                local.y(), forward.stepZ() * local.x() + right.stepZ() * local.z());
    }

    public static Int3 toWorld(Int3 origin, Int3 local, HorizontalDirection forward) {
        return origin.add(rotate(local, forward));
    }
}
