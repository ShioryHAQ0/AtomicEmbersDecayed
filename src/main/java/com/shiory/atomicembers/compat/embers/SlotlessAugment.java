package com.shiory.atomicembers.compat.embers;

import com.rekindled.embers.augment.AugmentBase;
import net.minecraft.resources.ResourceLocation;

/** An Embers augment which is stored normally but does not consume a heat-level slot. */
public final class SlotlessAugment extends AugmentBase {
    public SlotlessAugment(ResourceLocation name, double cost) {
        super(name, cost);
    }

    @Override
    public boolean countTowardsTotalLevel() {
        return false;
    }
}
