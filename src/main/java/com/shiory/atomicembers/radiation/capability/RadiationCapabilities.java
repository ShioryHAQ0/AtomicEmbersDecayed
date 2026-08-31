package com.shiory.atomicembers.radiation.capability;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;

public final class RadiationCapabilities {
    public static final Capability<PlayerRadiation> PLAYER =
            CapabilityManager.get(new CapabilityToken<>() {});
    public static final Capability<ChunkRadiation> CHUNK =
            CapabilityManager.get(new CapabilityToken<>() {});

    private RadiationCapabilities() {
    }
}
