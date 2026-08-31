package com.shiory.atomicembers.feature.rtg;

import com.shiory.atomicembers.registry.ModItems;
import net.minecraft.world.item.ItemStack;

public final class RtgFuel {
    public static final int MAX_COUNT = 16;
    public static final double EMBER_CAPACITY = 8_000.0D;

    private RtgFuel() {
    }

    public static double emberPerSecond(ItemStack stack) {
        if (stack.is(ModItems.TRANSURANIUM_SHARD.get())) {
            return 0.1D * stack.getCount();
        }
        if (stack.is(ModItems.TRANSURANIUM_GEM.get())) {
            return 1.0D * stack.getCount();
        }
        if (stack.is(ModItems.TRANSURANIUM_CRYSTAL.get())) {
            return 0.4D * stack.getCount();
        }
        return 0.0D;
    }

    public static boolean isFuel(ItemStack stack) {
        return emberPerSecond(stack) > 0.0D;
    }
}
