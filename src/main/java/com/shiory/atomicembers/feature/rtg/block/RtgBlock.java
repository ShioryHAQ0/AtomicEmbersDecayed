package com.shiory.atomicembers.feature.rtg.block;

import com.shiory.atomicembers.feature.rtg.RtgFuel;
import com.shiory.atomicembers.feature.rtg.blockentity.RtgControllerBlockEntity;
import com.shiory.atomicembers.feature.rtg.blockentity.RtgTopBlockEntity;
import com.shiory.atomicembers.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public final class RtgBlock extends BaseEntityBlock {
    private static final VoxelShape BASE = Shapes.or(
            box(0, 0, 0, 4, 4, 4), box(12, 0, 0, 16, 4, 4),
            box(12, 0, 12, 16, 4, 16), box(0, 0, 12, 4, 4, 16),
            box(1, 0, 1, 15, 3, 15), box(2, 3, 2, 14, 7, 14),
            box(4, 7, 4, 12, 14, 12), box(3, 14, 3, 13, 16, 13),
            box(6, 6, 0, 10, 10, 16), box(0, 6, 6, 16, 10, 10));
    private static final VoxelShape TOP = Shapes.or(
            box(4, 0, 4, 12, 2, 12), box(2, 2, 2, 14, 4, 14),
            box(3, 4, 3, 5, 16, 5), box(7, 4, 3, 9, 16, 5),
            box(11, 4, 3, 13, 16, 5), box(11, 4, 7, 13, 16, 9),
            box(11, 4, 11, 13, 16, 13), box(7, 4, 11, 9, 16, 13),
            box(3, 4, 11, 5, 16, 13), box(3, 4, 7, 5, 16, 9),
            box(3, 6, 5, 5, 8, 11), box(5, 6, 3, 11, 8, 5),
            box(11, 6, 5, 13, 8, 11), box(5, 6, 11, 11, 8, 13));

    public RtgBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER));
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        if (pos.getY() >= context.getLevel().getMaxBuildHeight() - 1
                || !context.getLevel().getBlockState(pos.above()).canBeReplaced(context)) {
            return null;
        }
        return defaultBlockState();
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
                            @Nullable LivingEntity placer, ItemStack stack) {
        level.setBlock(pos.above(), defaultBlockState()
                .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER), UPDATE_ALL);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        DoubleBlockHalf half = state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF);
        Direction counterpartDirection = half == DoubleBlockHalf.LOWER ? Direction.UP : Direction.DOWN;
        if (direction == counterpartDirection
                && (!neighbor.is(this)
                || neighbor.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == half)) {
            return net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (!state.is(replacement.getBlock())) {
            DoubleBlockHalf half = state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF);
            if (half == DoubleBlockHalf.LOWER && level.getBlockEntity(pos) instanceof RtgControllerBlockEntity controller) {
                controller.dropFuel();
            }
            BlockPos otherPos = half == DoubleBlockHalf.LOWER ? pos.above() : pos.below();
            BlockState other = level.getBlockState(otherPos);
            if (other.is(this) && other.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) != half) {
                level.destroyBlock(otherPos, false);
            }
        }
        super.onRemove(state, level, pos, replacement, moving);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        // The upper half is deliberately only an Ember capability port.
        if (state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER) {
            return InteractionResult.PASS;
        }
        if (!(level.getBlockEntity(pos) instanceof RtgControllerBlockEntity controller)) {
            return InteractionResult.PASS;
        }
        ItemStack held = player.getItemInHand(hand);
        boolean extracting = player.isShiftKeyDown() || held.isEmpty();
        if (!extracting && !RtgFuel.isFuel(held)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            if (extracting) {
                ItemStack extracted = controller.extractAll();
                if (!extracted.isEmpty() && !player.getInventory().add(extracted)) {
                    player.drop(extracted, false);
                }
                if (!extracted.isEmpty()) {
                    level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.5F, 1.0F);
                }
            } else {
                int inserted = controller.insert(held);
                if (inserted > 0) {
                    if (!player.getAbilities().instabuild) {
                        held.shrink(inserted);
                    }
                    level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.5F, 1.0F);
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER ? BASE : TOP;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.DOUBLE_BLOCK_HALF);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER
                ? new RtgControllerBlockEntity(pos, state) : new RtgTopBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (!level.isClientSide
                && state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER) {
            return createTickerHelper(type, ModBlockEntities.RTG_CONTROLLER.get(),
                    RtgControllerBlockEntity::serverTick);
        }
        if (level.isClientSide
                && state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER) {
            return createTickerHelper(type, ModBlockEntities.RTG_TOP.get(), RtgTopBlockEntity::clientTick);
        }
        return null;
    }
}
