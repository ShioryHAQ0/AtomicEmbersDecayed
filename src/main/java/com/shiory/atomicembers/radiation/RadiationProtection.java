package com.shiory.atomicembers.radiation;

import com.shiory.atomicembers.registry.ModEffects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import com.rekindled.embers.api.augment.AugmentUtil;
import com.shiory.atomicembers.compat.embers.AtomicEmbersAugments;

public final class RadiationProtection {
    private RadiationProtection() {
    }

    public static double wardMultiplier(ServerPlayer player) {
        MobEffectInstance effect = player.getEffect(ModEffects.RADIATION_WARD.get());
        double ward = effect == null ? 1.0D
                : Math.max(0.0D, 1.0D - 0.20D * (effect.getAmplifier() + 1));
        int protectedPieces = 0;
        if (AtomicEmbersAugments.RADIATION_PROTECTION != null) {
            for (var stack : player.getArmorSlots())
                if (AugmentUtil.hasAugment(stack, AtomicEmbersAugments.RADIATION_PROTECTION))
                    protectedPieces++;
        }
        return ward * (1.0D - Math.min(0.96D, protectedPieces * 0.24D));
    }
}
