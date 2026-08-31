package com.shiory.atomicembers.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/** Probes cheap single positions and invokes OreFeature only after hitting granite. */
public final class GraniteQuartzFeature extends Feature<GraniteQuartzConfiguration> {
    public GraniteQuartzFeature(Codec<GraniteQuartzConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<GraniteQuartzConfiguration> context) {
        GraniteQuartzConfiguration config = context.config();
        int chunkMinX = context.origin().getX() & ~15;
        int chunkMinZ = context.origin().getZ() & ~15;
        int minY = Math.max(1, config.minY());
        int maxY = Math.max(minY, config.maxY());
        boolean placed = false;
        BlockPos.MutableBlockPos probe = new BlockPos.MutableBlockPos();

        for (int attempt = 0; attempt < config.attempts(); attempt++) {
            int x = chunkMinX + context.random().nextInt(16);
            int y = minY + context.random().nextInt(maxY - minY + 1);
            int z = chunkMinZ + context.random().nextInt(16);
            probe.set(x, y, z);
            if (!context.level().getBlockState(probe).is(Blocks.GRANITE)) continue;
            placed |= Feature.ORE.place(config.ore(), context.level(), context.chunkGenerator(),
                    context.random(), probe.immutable());
        }
        return placed;
    }
}
