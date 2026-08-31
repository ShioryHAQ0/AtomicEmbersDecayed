package com.shiory.atomicembers.feature.reactor.block;

import com.shiory.atomicembers.feature.reactor.blockentity.ReactorInputBlockEntity;
import com.shiory.atomicembers.feature.reactor.blockentity.ReactorOutputBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Nullable;
import com.rekindled.embers.RegistryManager;
import com.shiory.atomicembers.feature.reactor.ReactorStructureService;
import com.shiory.atomicembers.feature.reactor.blockentity.ReactorInputBlockEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import com.shiory.atomicembers.registry.ModBlockEntities;
import net.minecraft.server.level.ServerPlayer;
import com.shiory.atomicembers.advancement.ModAdvancementGrants;

public final class ReactorPortBlock extends BaseEntityBlock {
    public static final BooleanProperty FORMED = BooleanProperty.create("formed");
    private final boolean input;

    public ReactorPortBlock(boolean input, Properties properties) {
        super(properties);
        this.input = input;
        registerDefaultState(stateDefinition.any()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH)
                .setValue(FORMED, false));
    }

    public boolean input() { return input; }
    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Nullable @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,
                context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(BlockStateProperties.HORIZONTAL_FACING, FORMED);
    }

    @Nullable @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return input ? new ReactorInputBlockEntity(pos, state) : new ReactorOutputBlockEntity(pos, state);
    }

    @Nullable @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        return !input || level.isClientSide ? null : createTickerHelper(type,
                ModBlockEntities.REACTOR_INPUT.get(), ReactorInputBlockEntity::serverTick);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!player.getItemInHand(hand).is(RegistryManager.TINKER_HAMMER.get())) {
            BlockEntity entity = level.getBlockEntity(pos);
            if (entity != null) {
                var fluid = entity.getCapability(ForgeCapabilities.FLUID_HANDLER, hit.getDirection());
                if (fluid.isPresent() && FluidUtil.interactWithFluidHandler(player, hand,
                        fluid.orElseThrow(IllegalStateException::new)))
                    return InteractionResult.sidedSuccess(level.isClientSide);
            }
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server) {
            boolean success;
            if (state.getValue(FORMED)) {
                ReactorInputBlockEntity master = resolveMaster(server, pos);
                success = master != null && ReactorStructureService.disassemble(server, master);
            } else {
                success = ReactorStructureService.tryAssemble(server, pos);
                if (success && player instanceof ServerPlayer serverPlayer) {
                    ModAdvancementGrants.grant(serverPlayer,
                            ModAdvancementGrants.PHILOSOPHERS_REACTOR);
                }
            }
            if (!success) {
                player.displayClientMessage(Component.translatable(
                        "message.atomicembers.reactor.structure_invalid"), true);
                return InteractionResult.FAIL;
            }
            player.displayClientMessage(Component.translatable(state.getValue(FORMED)
                    ? "message.atomicembers.reactor.disassembled"
                    : "message.atomicembers.reactor.assembled"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Nullable
    private static ReactorInputBlockEntity resolveMaster(ServerLevel level, BlockPos pos) {
        BlockEntity entity = level.getBlockEntity(pos);
        if (entity instanceof ReactorInputBlockEntity input) return input;
        if (entity instanceof ReactorOutputBlockEntity output && output.formed()
                && level.getBlockEntity(output.masterPos()) instanceof ReactorInputBlockEntity input) return input;
        return null;
    }

    @Override public void onRemove(BlockState state, Level level, BlockPos pos,
                                   BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && state.getValue(FORMED)
                && level instanceof ServerLevel server) {
            ReactorInputBlockEntity master = resolveMaster(server, pos);
            if (master != null && !master.disassembling()) {
                ReactorStructureService.disassemble(server, master);
            }
        }
        super.onRemove(state, level, pos, newState, moving);
    }
}
