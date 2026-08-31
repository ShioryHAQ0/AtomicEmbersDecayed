package com.shiory.atomicembers.radiation.capability;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.common.util.LazyOptional;

public final class RadiationAccess {
    private RadiationAccess() {
    }

    public static LazyOptional<PlayerRadiation> player(Player player) {
        return player.getCapability(RadiationCapabilities.PLAYER);
    }

    public static LazyOptional<ChunkRadiation> chunk(LevelChunk chunk) {
        return chunk.getCapability(RadiationCapabilities.CHUNK);
    }
}
