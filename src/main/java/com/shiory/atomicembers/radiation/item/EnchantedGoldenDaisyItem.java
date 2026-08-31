package com.shiory.atomicembers.radiation.item;

import net.minecraft.world.item.ItemStack;

public final class EnchantedGoldenDaisyItem extends GoldenDaisyItem {
    public EnchantedGoldenDaisyItem(Properties properties) {
        super(properties, 0.80D, 20 * 60 * 5, 3);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    protected String tooltipKey() {
        return "tooltip.atomicembers.enchanted_golden_daisy";
    }
}
