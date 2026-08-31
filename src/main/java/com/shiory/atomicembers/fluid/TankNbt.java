package com.shiory.atomicembers.fluid;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraftforge.fluids.capability.templates.FluidTank;

public final class TankNbt {
    private TankNbt() {
    }

    public static void save(CompoundTag owner, String key, FluidTank tank) {
        owner.put(key, tank.writeToNBT(new CompoundTag()));
    }

    public static boolean load(CompoundTag owner, String key, FluidTank tank) {
        if (!owner.contains(key, Tag.TAG_COMPOUND)) {
            return false;
        }
        tank.readFromNBT(owner.getCompound(key));
        return true;
    }

    public static CompoundTag save(FluidTank tank) {
        return tank.writeToNBT(new CompoundTag());
    }

    public static void load(CompoundTag serializedTank, FluidTank tank) {
        tank.readFromNBT(serializedTank);
    }
}
