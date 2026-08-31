package com.shiory.atomicembers.feature.separator.blockentity;

import com.rekindled.embers.ConfigManager;
import com.rekindled.embers.util.Misc;
import com.shiory.atomicembers.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.FluidHandlerBlockEntity;
import net.minecraftforge.fluids.capability.templates.FluidTank;

public final class InvertedGeologicSeparatorBlockEntity extends FluidHandlerBlockEntity {
    public InvertedGeologicSeparatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.INVERTED_GEOLOGIC_SEPARATOR.get(), pos, state);
        tank = new FluidTank(ConfigManager.GEO_SEPARATOR_CAPACITY.get()) {
            @Override protected void onContentsChanged() {
                InvertedGeologicSeparatorBlockEntity.this.setChanged();
            }

            @Override
            public int fill(FluidStack resource, FluidAction action) {
                return resource.isEmpty() || !Misc.isGaseousFluid(resource)
                        ? 0 : super.fill(resource, action);
            }
        };
    }

    public FluidTank tank() { return tank; }
}
