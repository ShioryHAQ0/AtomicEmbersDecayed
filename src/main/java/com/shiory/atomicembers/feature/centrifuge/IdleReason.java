package com.shiory.atomicembers.feature.centrifuge;

public enum IdleReason {
    NONE,
    STRUCTURE_INVALID,
    NO_RECIPE,
    INPUT_CHANGED,
    MAIN_OUTPUT_BLOCKED,
    SECONDARY_OUTPUT_BLOCKED,
    EMBER_LOW,
    PENDING_OUTPUT
}
