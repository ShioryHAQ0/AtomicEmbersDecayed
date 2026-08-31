package com.shiory.atomicembers.feature.reactor.blockentity;

import com.shiory.atomicembers.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.Nullable;

public final class ReactorOutputBlockEntity extends ReactorPartBlockEntity {
    public ReactorOutputBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.REACTOR_OUTPUT.get(), pos, state);
    }

    @Override public <T> LazyOptional<T> getCapability(Capability<T> capability,
                                                        @Nullable Direction side) {
        if (!remove && formed && capability == ForgeCapabilities.FLUID_HANDLER && level != null
                && level.getBlockEntity(masterPos()) instanceof ReactorInputBlockEntity master) {
            return master.getOutputCapability(capability);
        }
        return super.getCapability(capability, side);
    }
}
