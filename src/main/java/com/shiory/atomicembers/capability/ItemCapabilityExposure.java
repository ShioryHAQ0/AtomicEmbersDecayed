package com.shiory.atomicembers.capability;

import net.minecraft.core.Direction;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Reusable owner for a single item handler. Owners must call {@link #invalidate()}. */
public final class ItemCapabilityExposure implements ICapabilityProvider {
    private final LazyOptional<IItemHandler> handler;

    public ItemCapabilityExposure(IItemHandler handler) {
        this.handler = LazyOptional.of(() -> handler);
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(
            @NotNull Capability<T> capability, @Nullable Direction side) {
        return capability == ForgeCapabilities.ITEM_HANDLER ? handler.cast() : LazyOptional.empty();
    }

    public void invalidate() {
        handler.invalidate();
    }
}
