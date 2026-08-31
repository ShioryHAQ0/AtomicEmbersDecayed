package com.shiory.atomicembers.feature.reactor.block;

import com.shiory.atomicembers.feature.reactor.blockentity.ReactorPumpBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Nullable;
import com.shiory.atomicembers.registry.ModBlockEntities;
import net.minecraft.world.level.Level;
import com.shiory.atomicembers.config.ReactorConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public final class ReactorPumpBlock extends BaseEntityBlock {
    public ReactorPumpBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(BlockStateProperties.FACING, Direction.UP));
    }
    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Nullable @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(BlockStateProperties.FACING, context.getClickedFace());
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(BlockStateProperties.FACING);
    }
    @Nullable @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ReactorPumpBlockEntity(pos, state);
    }
    @Nullable @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type,
                ModBlockEntities.REACTOR_PUMP.get(), ReactorPumpBlockEntity::serverTick);
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.level.BlockGetter level,
                                List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.atomicembers.reactor_pump.header")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.atomicembers.reactor_pump.description",
                        ReactorConfig.VALUES.pumpFlowMbPerSecond.get())
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.atomicembers.reactor_pump.compatible")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.atomicembers.reactor_pump.compatible.reactor")
                .withStyle(ChatFormatting.GRAY));
    }
}
