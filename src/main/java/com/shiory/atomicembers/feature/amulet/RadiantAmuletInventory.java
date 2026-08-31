package com.shiory.atomicembers.feature.amulet;

import com.shiory.atomicembers.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;

public final class RadiantAmuletInventory extends ItemStackHandler {
    public static final int SIZE = 3;
    private static final String TAG = "RadiantAmuletInventory";
    private final ItemStack amulet;

    public RadiantAmuletInventory(ItemStack amulet) {
        super(SIZE);
        this.amulet = amulet;
        CompoundTag root = amulet.getTag();
        if (root != null && root.contains(TAG, Tag.TAG_COMPOUND))
            deserializeNBT(root.getCompound(TAG));
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return stack.is(ModItems.RUNE_TYCHOS_QUADRANT.get())
                || stack.is(ModItems.RUNE_SIFS_SHEAF.get())
                || stack.is(ModItems.RUNE_BIFROST.get())
                || stack.is(ModItems.RUNE_ANDVARANAUT.get())
                || stack.is(ModItems.RUNE_IDUNNS_APPLE.get());
    }

    @Override
    protected void onContentsChanged(int slot) {
        amulet.getOrCreateTag().put(TAG, serializeNBT());
    }

    public int count(net.minecraft.world.item.Item item) {
        int count = 0;
        for (int slot = 0; slot < SIZE; slot++)
            if (getStackInSlot(slot).is(item)) count += getStackInSlot(slot).getCount();
        return count;
    }
}
