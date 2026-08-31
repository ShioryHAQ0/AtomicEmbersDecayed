package com.shiory.atomicembers.feature.amulet;

import net.minecraft.server.level.ServerPlayer;

interface RuneEffect {
    default int passivePriority() { return 100; }
    default int scheduledPriority() { return 100; }
    default void updatePassive(RuneContext context) {}
    default void scheduledTick(RuneContext context) {}
    default void onUse(RuneContext context) {}
    default void remove(ServerPlayer player) {}
}
