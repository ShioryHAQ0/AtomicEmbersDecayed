package com.shiory.atomicembers.radiation;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class RadiationTargetScanner {
    private RadiationTargetScanner() {
    }

    public static double targetRadiation(ServerPlayer player) {
        HitResult hit = player.pick(5.0D, 1.0F, false);
        if (!(hit instanceof BlockHitResult blockHit)) return 0.0D;
        return FluidRadiationScanner.scanTarget(player.level(), blockHit.getBlockPos());
    }
}
