package com.shiory.atomicembers.compat.aetherworks;

import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.feature.reactor.blockentity.ReactorInputBlockEntity;
import net.minecraft.core.Direction;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.Nullable;

public final class ReactorHeatCompat {
    private static final Adapter ADAPTER = loadAdapter();

    private ReactorHeatCompat() {}

    public static <T> LazyOptional<T> capability(Capability<T> capability,
                                                  ReactorInputBlockEntity master,
                                                  @Nullable Direction side) {
        return ADAPTER.capability(capability, master, side);
    }

    public static void invalidate(ReactorInputBlockEntity master) { ADAPTER.invalidate(master); }

    private static Adapter loadAdapter() {
        if (!ModList.get().isLoaded("aetherworks")) return Adapter.NONE;
        try {
            return (Adapter) Class.forName(
                    "com.shiory.atomicembers.compat.aetherworks.AetherworksHeatAdapter")
                    .getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException | LinkageError error) {
            AtomicEmbers.LOGGER.error("Aetherworks heat integration could not be initialized", error);
            return Adapter.NONE;
        }
    }

    public interface Adapter {
        Adapter NONE = new Adapter() {};
        default <T> LazyOptional<T> capability(Capability<T> capability,
                                                ReactorInputBlockEntity master,
                                                @Nullable Direction side) {
            return LazyOptional.empty();
        }
        default void invalidate(ReactorInputBlockEntity master) {}
    }
}
