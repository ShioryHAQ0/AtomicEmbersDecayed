package com.shiory.atomicembers.feature.reactor.block;

import com.shiory.atomicembers.feature.reactor.ReactorStructureService;
import com.shiory.atomicembers.feature.reactor.blockentity.ReactorInputBlockEntity;
import com.shiory.atomicembers.feature.reactor.blockentity.ReactorMemberBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

public final class ReactorMemberBlock extends BaseEntityBlock {
    public ReactorMemberBlock(Properties properties) { super(properties); }
    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Nullable @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ReactorMemberBlockEntity(pos, state);
    }

    @Override public void onRemove(BlockState state, net.minecraft.world.level.Level level, BlockPos pos,
                                   BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && level instanceof ServerLevel server
                && level.getBlockEntity(pos) instanceof ReactorMemberBlockEntity member
                && member.formed()
                && level.getBlockEntity(member.masterPos()) instanceof ReactorInputBlockEntity master
                && !master.disassembling()) {
            ReactorStructureService.disassemble(server, master);
        }
        super.onRemove(state, level, pos, newState, moving);
    }
}
