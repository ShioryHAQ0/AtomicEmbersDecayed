package com.shiory.atomicembers.persistence;

import net.minecraft.nbt.CompoundTag;
import com.shiory.atomicembers.AtomicEmbers;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.function.Function;
import java.util.function.Supplier;

/** Gateway for future genuinely global state; runtime queues must not use this API. */
public final class SavedDataAccess {
    private SavedDataAccess() {
    }

    public static <T extends SavedData> T getGlobal(MinecraftServer server, String name,
                                                    Function<CompoundTag, T> load,
                                                    Supplier<T> create) {
        if (name.isBlank()) throw new IllegalArgumentException("SavedData name must not be blank");
        return server.overworld().getDataStorage().computeIfAbsent(
                load, create, AtomicEmbers.MOD_ID + "_" + name);
    }
}
