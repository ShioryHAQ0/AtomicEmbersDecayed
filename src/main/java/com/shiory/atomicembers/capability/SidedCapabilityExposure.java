package com.shiory.atomicembers.capability;

import net.minecraft.core.Direction;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

/** Side-aware LazyOptional template; null is a distinct unsided capability. */
public final class SidedCapabilityExposure<T> {
    private final Capability<T> capability;
    private final LazyOptional<T> unsided;
    private final Map<Direction, LazyOptional<T>> sided = new EnumMap<>(Direction.class);

    public SidedCapabilityExposure(Capability<T> capability, T unsided,
                                   Function<Direction, @Nullable T> sideFactory) {
        this.capability = capability;
        this.unsided = LazyOptional.of(() -> unsided);
        for (Direction side : Direction.values()) {
            T value = sideFactory.apply(side);
            if (value != null) sided.put(side, LazyOptional.of(() -> value));
        }
    }

    public <C> @NotNull LazyOptional<C> get(Capability<C> requested, @Nullable Direction side) {
        if (requested != capability) return LazyOptional.empty();
        LazyOptional<T> value = side == null ? unsided : sided.get(side);
        return value == null ? LazyOptional.empty() : value.cast();
    }

    public void invalidate() {
        unsided.invalidate();
        sided.values().forEach(LazyOptional::invalidate);
        sided.clear();
    }
}
