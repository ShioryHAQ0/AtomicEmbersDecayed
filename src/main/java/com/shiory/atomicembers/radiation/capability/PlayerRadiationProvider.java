package com.shiory.atomicembers.radiation.capability;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class PlayerRadiationProvider implements ICapabilitySerializable<CompoundTag> {
    private final PlayerRadiation data = new PlayerRadiation();
    private final LazyOptional<PlayerRadiation> optional = LazyOptional.of(() -> data);

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(
            @NotNull Capability<T> capability, @Nullable Direction side) {
        return capability == RadiationCapabilities.PLAYER ? optional.cast() : LazyOptional.empty();
    }

    @Override public CompoundTag serializeNBT() { return data.serialize(); }
    @Override public void deserializeNBT(CompoundTag tag) { data.deserialize(tag); }
    public void invalidate() { optional.invalidate(); }
}
