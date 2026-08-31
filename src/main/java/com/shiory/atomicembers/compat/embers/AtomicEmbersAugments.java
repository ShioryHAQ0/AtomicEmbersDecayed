package com.shiory.atomicembers.compat.embers;

import com.rekindled.embers.api.augment.AugmentUtil;
import com.rekindled.embers.api.augment.IAugment;
import com.rekindled.embers.augment.AugmentBase;
import com.shiory.atomicembers.AtomicEmbers;

public final class AtomicEmbersAugments {
    public static IAugment GEIGER_COUNTER;
    public static IAugment RADIATION_PROTECTION;
    public static IAugment UNQUENCHABLE;

    private AtomicEmbersAugments() {}

    public static void bootstrap() {
        if (GEIGER_COUNTER != null) return;
        GEIGER_COUNTER = AugmentUtil.registerAugment(new SlotlessAugment(
                AtomicEmbers.id("geiger_counter"), 0.0D));
        RADIATION_PROTECTION = AugmentUtil.registerAugment(new SlotlessAugment(
                AtomicEmbers.id("radiation_protection"), 0.0D));
        UNQUENCHABLE = AugmentUtil.registerAugment(new AugmentBase(
                AtomicEmbers.id("unquenchable"), 0.0D));
    }
}
