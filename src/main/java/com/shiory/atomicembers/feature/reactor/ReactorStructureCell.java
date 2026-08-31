package com.shiory.atomicembers.feature.reactor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public record ReactorStructureCell(int index, BlockPos relativePos, ReactorPartType type) {
    public BlockPos worldPos(BlockPos master, Direction facing) {
        Direction right = facing.getClockWise();
        return master.offset(facing.getStepX() * relativePos.getX()
                        + right.getStepX() * relativePos.getZ(),
                relativePos.getY(),
                facing.getStepZ() * relativePos.getX()
                        + right.getStepZ() * relativePos.getZ());
    }
}
