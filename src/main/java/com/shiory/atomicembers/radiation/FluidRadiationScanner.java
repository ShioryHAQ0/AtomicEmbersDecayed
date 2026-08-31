package com.shiory.atomicembers.radiation;

import com.rekindled.embers.blockentity.MixerCentrifugeBottomBlockEntity;
import com.rekindled.embers.blockentity.MixerCentrifugeTopBlockEntity;
import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.fluid.FluidMaterialRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.capability.IFluidHandler;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/** Safely resolves every distinct fluid handler exposed by a block entity. */
public final class FluidRadiationScanner {
    private FluidRadiationScanner() {
    }

    /** Returns -1 when the block entity exposes no fluid handler. */
    public static double scan(BlockEntity entity) {
        if (entity == null) return -1.0D;
        Set<IFluidHandler> handlers = Collections.newSetFromMap(new IdentityHashMap<>());
        IFluidHandler unsided = handler(entity, null);
        if (unsided != null) {
            handlers.add(unsided);
        } else {
            for (Direction side : Direction.values()) {
                IFluidHandler sided = handler(entity, side);
                if (sided != null) handlers.add(sided);
            }
        }
        if (handlers.isEmpty()) return -1.0D;
        double total = 0.0D;
        for (IFluidHandler handler : handlers) {
            try {
                AtomicEmbers.LOGGER.debug("Radiation scan handler tanks begin: pos={}, handler={}",
                        entity.getBlockPos(), handler.getClass().getName());
                int tanks = handler.getTanks();
                AtomicEmbers.LOGGER.debug("Radiation scan handler tanks resolved: pos={}, tanks={}",
                        entity.getBlockPos(), tanks);
                for (int tank = 0; tank < tanks; tank++) {
                    AtomicEmbers.LOGGER.debug("Radiation scan tank read begin: pos={}, tank={}/{}",
                            entity.getBlockPos(), tank, tanks);
                    total += FluidMaterialRegistry.radiation(handler.getFluidInTank(tank));
                    AtomicEmbers.LOGGER.debug("Radiation scan tank read end: pos={}, tank={}/{}",
                            entity.getBlockPos(), tank, tanks);
                }
            } catch (RuntimeException ignored) {
                // A broken third-party capability must not break radiation ticking or world saving.
            }
        }
        return total;
    }

    /** Scans the complete mixer when either its upper or lower block is selected. */
    public static double scanTarget(Level level, BlockPos pos) {
        BlockEntity selected = level.getBlockEntity(pos);
        if (selected instanceof MixerCentrifugeTopBlockEntity) {
            BlockEntity lower = level.getBlockEntity(pos.below());
            return lower instanceof MixerCentrifugeBottomBlockEntity
                    ? sum(scan(selected), scan(lower)) : Math.max(0.0D, scan(selected));
        }
        if (selected instanceof MixerCentrifugeBottomBlockEntity) {
            BlockEntity upper = level.getBlockEntity(pos.above());
            return upper instanceof MixerCentrifugeTopBlockEntity
                    ? sum(scan(selected), scan(upper)) : Math.max(0.0D, scan(selected));
        }
        return Math.max(0.0D, scan(selected));
    }

    public static BlockPos canonicalLeakPos(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof MixerCentrifugeTopBlockEntity
                ? pos.below() : pos;
    }

    public static double scanLeak(Level level, BlockPos canonicalPos) {
        BlockEntity entity = level.getBlockEntity(canonicalPos);
        if (entity instanceof MixerCentrifugeBottomBlockEntity) {
            BlockEntity upper = level.getBlockEntity(canonicalPos.above());
            return upper instanceof MixerCentrifugeTopBlockEntity
                    ? sum(scan(entity), scan(upper)) : Math.max(0.0D, scan(entity));
        }
        return Math.max(0.0D, scan(entity));
    }

    private static double sum(double first, double second) {
        return Math.max(0.0D, first) + Math.max(0.0D, second);
    }

    private static IFluidHandler handler(BlockEntity entity, Direction side) {
        try {
            AtomicEmbers.LOGGER.debug(
                    "Radiation capability query begin: pos={}, type={}, side={}",
                    entity.getBlockPos(), entity.getClass().getName(), side);
            IFluidHandler result = entity.getCapability(
                    ForgeCapabilities.FLUID_HANDLER, side).orElse(null);
            AtomicEmbers.LOGGER.debug(
                    "Radiation capability query end: pos={}, type={}, side={}, present={}",
                    entity.getBlockPos(), entity.getClass().getName(), side, result != null);
            return result;
        } catch (RuntimeException exception) {
            AtomicEmbers.LOGGER.warn(
                    "Radiation capability query failed: pos={}, type={}, side={}",
                    entity.getBlockPos(), entity.getClass().getName(), side, exception);
            return null;
        }
    }
}
