package com.shiory.atomicembers.radiation;

import com.shiory.atomicembers.compat.CuriosRadiationCompat;
import com.shiory.atomicembers.registry.ModItems;
import net.minecraft.world.entity.LivingEntity;
import com.rekindled.embers.api.augment.AugmentUtil;
import com.shiory.atomicembers.compat.embers.AtomicEmbersAugments;

public final class GeigerCounterAccess {
    private GeigerCounterAccess() {
    }

    public static boolean canMeasure(LivingEntity entity) {
        return entity.getMainHandItem().is(ModItems.GEIGER_COUNTER.get())
                || entity.getOffhandItem().is(ModItems.GEIGER_COUNTER.get())
                || canMeasureDose(entity)
                || entity.getArmorSlots().iterator().hasNext() && hasDetectorAugment(entity)
                || CuriosRadiationCompat.contains(entity,
                stack -> stack.is(ModItems.GEIGER_COUNTER.get()));
    }

    public static boolean canMeasureDose(LivingEntity entity) {
        return entity.getMainHandItem().is(ModItems.ENCHANTED_GEIGER_COUNTER.get())
                || entity.getOffhandItem().is(ModItems.ENCHANTED_GEIGER_COUNTER.get())
                || CuriosRadiationCompat.contains(entity,
                stack -> stack.is(ModItems.ENCHANTED_GEIGER_COUNTER.get()));
    }

    private static boolean hasDetectorAugment(LivingEntity entity) {
        if (AtomicEmbersAugments.GEIGER_COUNTER == null) return false;
        for (var stack : entity.getArmorSlots())
            if (AugmentUtil.hasAugment(stack, AtomicEmbersAugments.GEIGER_COUNTER)) return true;
        return false;
    }
}
