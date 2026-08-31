package com.shiory.atomicembers.feature.centrifuge.job;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;

public final class PlannedOutput {
    private BlockPos targetOffset;
    private ResourceLocation targetType;
    private final FluidStack fluid;
    private OutputState state;

    public PlannedOutput(BlockPos targetOffset, ResourceLocation targetType,
                         FluidStack fluid, OutputState state) {
        this.targetOffset = targetOffset.immutable();
        this.targetType = targetType;
        this.fluid = fluid.copy();
        this.state = state;
    }

    public BlockPos targetOffset() { return targetOffset; }
    public ResourceLocation targetType() { return targetType; }
    public FluidStack fluid() { return fluid.copy(); }
    public OutputState state() { return state; }
    public boolean pending() { return state == OutputState.PENDING; }
    public void retarget(BlockPos targetOffset, ResourceLocation targetType) {
        if (!pending()) throw new IllegalStateException("A committed centrifuge output cannot be retargeted");
        this.targetOffset = targetOffset.immutable();
        this.targetType = targetType;
    }
    public void commit() { state = OutputState.COMMITTED; }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putLong("TargetOffset", targetOffset.asLong());
        tag.putString("TargetType", targetType.toString());
        tag.put("Fluid", fluid.writeToNBT(new CompoundTag()));
        tag.putString("State", state.name());
        return tag;
    }

    public static PlannedOutput load(CompoundTag tag) {
        OutputState state;
        try {
            state = OutputState.valueOf(tag.getString("State"));
        } catch (IllegalArgumentException ignored) {
            state = OutputState.PENDING;
        }
        long encoded = tag.contains("TargetOffset") ? tag.getLong("TargetOffset") : tag.getLong("Target");
        ResourceLocation type = ResourceLocation.tryParse(tag.getString("TargetType"));
        if (type == null) type = ResourceLocation.fromNamespaceAndPath("minecraft", "empty");
        return new PlannedOutput(BlockPos.of(encoded), type,
                FluidStack.loadFluidStackFromNBT(tag.getCompound("Fluid")), state);
    }
}
