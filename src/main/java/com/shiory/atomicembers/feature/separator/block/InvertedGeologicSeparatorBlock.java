package com.shiory.atomicembers.feature.separator.block;

import com.shiory.atomicembers.feature.separator.blockentity.InvertedGeologicSeparatorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

public final class InvertedGeologicSeparatorBlock extends BaseEntityBlock {
    private static final VoxelShape SHAPE = box(0, 8, 0, 16, 16, 16);

    public InvertedGeologicSeparatorBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(
                BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
    }

    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos,
                                         CollisionContext context) { return SHAPE; }

    @Nullable @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        Direction facing = face.getAxis().isHorizontal()
                ? face.getOpposite() : context.getHorizontalDirection();
        return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(BlockStateProperties.HORIZONTAL_FACING);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof InvertedGeologicSeparatorBlockEntity entity))
            return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);
        IFluidHandler handler = entity.getCapability(ForgeCapabilities.FLUID_HANDLER,
                hit.getDirection()).orElse(null);
        if (handler != null && FluidUtil.interactWithFluidHandler(player, hand, handler))
            return InteractionResult.sidedSuccess(level.isClientSide);
        return held.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).isPresent()
                ? InteractionResult.CONSUME_PARTIAL : InteractionResult.PASS;
    }

    @Nullable @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new InvertedGeologicSeparatorBlockEntity(pos, state);
    }
}
