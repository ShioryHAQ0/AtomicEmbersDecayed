package com.shiory.atomicembers.feature.rtg.blockentity;

import com.rekindled.embers.api.capabilities.EmbersCapabilities;
import com.rekindled.embers.particle.GlowParticleOptions;
import com.shiory.atomicembers.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class RtgTopBlockEntity extends BlockEntity {
    public RtgTopBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RTG_TOP.get(), pos, state);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, RtgTopBlockEntity top) {
        if (!(level.getBlockEntity(pos.below()) instanceof RtgControllerBlockEntity controller)) {
            return;
        }
        double stored = controller.ember().getEmber();
        for (int i = 0; i < Math.ceil(stored / 500.0D); i++) {
            level.addParticle(GlowParticleOptions.EMBER,
                    pos.getX() + 0.25D + level.random.nextDouble() * 0.5D,
                    pos.getY() + 0.25D + level.random.nextDouble() * 0.5D,
                    pos.getZ() + 0.25D + level.random.nextDouble() * 0.5D,
                    (level.random.nextDouble() * 2.0D - 1.0D) * 0.2D,
                    (level.random.nextDouble() * 2.0D - 1.0D) * 0.2D,
                    (level.random.nextDouble() * 2.0D - 1.0D) * 0.2D);
        }
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(
            @NotNull Capability<T> capability, @Nullable Direction side) {
        if (!remove && capability == EmbersCapabilities.EMBER_CAPABILITY
                && level != null
                && level.getBlockEntity(worldPosition.below()) instanceof RtgControllerBlockEntity controller) {
            return controller.ember().getCapability(capability, side);
        }
        return super.getCapability(capability, side);
    }
}
