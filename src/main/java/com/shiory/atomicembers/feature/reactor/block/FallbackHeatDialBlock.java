package com.shiory.atomicembers.feature.reactor.block;

import com.rekindled.embers.block.DialBaseBlock;
import com.shiory.atomicembers.feature.reactor.blockentity.FallbackHeatDialBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;

public final class FallbackHeatDialBlock extends DialBaseBlock {
    public FallbackHeatDialBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void getBEData(Direction facing, ArrayList<Component> text,
                             BlockEntity blockEntity, int maxLines) {
        if (blockEntity instanceof FallbackHeatDialBlockEntity dial && dial.display()) {
            text.add(Component.translatable("tooltip.atomicembers.heat_dial",
                    one(dial.temperature()), one(dial.maximumTemperature())));
        }
    }

    @Override public boolean hasAnalogOutputSignal(BlockState state) { return true; }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        var master = FallbackHeatDialBlockEntity.attachedMaster(level, pos, state);
        if (master == null || master.maximumCoreTemperature() <= 0.0D) return 0;
        return Math.max(0, Math.min(15, (int) Math.floor(15.0D
                * master.coreTemperature() / master.maximumCoreTemperature())));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FallbackHeatDialBlockEntity(pos, state);
    }

    @Override public String getDialType() { return "heat"; }

    private static String one(double value) {
        return String.format(java.util.Locale.ROOT, "%.1f", value);
    }
}
