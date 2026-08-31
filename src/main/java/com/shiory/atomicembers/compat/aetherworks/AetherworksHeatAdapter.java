package com.shiory.atomicembers.compat.aetherworks;

import com.shiory.atomicembers.feature.reactor.blockentity.ReactorInputBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.sirplop.aetherworks.api.capabilities.IHeatCapability;
import net.sirplop.aetherworks.capabilities.AWCapabilities;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

public final class AetherworksHeatAdapter implements ReactorHeatCompat.Adapter {
    private final Map<ReactorInputBlockEntity, HeatView> views = new WeakHashMap<>();

    @Override public synchronized <T> LazyOptional<T> capability(Capability<T> capability,
                                                                  ReactorInputBlockEntity master,
                                                                  @Nullable Direction side) {
        if (capability != AWCapabilities.HEAT_CAPABILITY) return LazyOptional.empty();
        return views.computeIfAbsent(master, HeatView::new).holder.cast();
    }

    @Override public synchronized void invalidate(ReactorInputBlockEntity master) {
        HeatView view = views.remove(master);
        if (view != null) view.invalidate();
    }

    private static final class HeatView implements IHeatCapability {
        private final ReactorInputBlockEntity master;
        private final LazyOptional<IHeatCapability> holder = LazyOptional.of(() -> this);

        private HeatView(ReactorInputBlockEntity master) { this.master = master; }
        @Override public double getHeat() { return master.coreTemperature(); }
        @Override public double getHeatCapacity() { return master.maximumCoreTemperature(); }
        @Override public void setHeat(double heat) { master.setCoreTemperature(heat); }
        @Override public void setHeatCapacity(double capacity) { /* Reactor type owns its capacity. */ }
        @Override public double addAmount(double amount, boolean doAdd) {
            double accepted = Math.max(0.0D, Math.min(amount, getHeatCapacity() - getHeat()));
            if (doAdd && accepted > 0.0D) setHeat(getHeat() + accepted);
            return accepted;
        }
        @Override public double removeAmount(double amount, boolean doRemove) {
            double removed = Math.max(0.0D, Math.min(amount, getHeat()));
            if (doRemove && removed > 0.0D) setHeat(getHeat() - removed);
            return removed;
        }
        @Override public CompoundTag serializeNBT() {
            CompoundTag tag = new CompoundTag();
            writeToNBT(tag);
            return tag;
        }
        @Override public void deserializeNBT(CompoundTag tag) { setHeat(tag.getDouble(HEAT)); }
        @Override public void writeToNBT(CompoundTag tag) {
            tag.putDouble(HEAT, getHeat());
            tag.putDouble(HEAT_CAPACITY, getHeatCapacity());
        }
        @Override public void onContentsChanged() { master.setChanged(); }
        @Override public void invalidate() { holder.invalidate(); }
        @Override public <T> LazyOptional<T> getCapability(Capability<T> capability,
                                                           @Nullable Direction side) {
            return AWCapabilities.HEAT_CAPABILITY.orEmpty(capability, holder);
        }
    }
}
