package com.shiory.atomicembers.feature.centrifuge.block;

import com.rekindled.embers.RegistryManager;
import com.shiory.atomicembers.feature.centrifuge.blockentity.CentrifugeCoreBlockEntity;
import com.shiory.atomicembers.registry.ModBlockEntities;
import com.shiory.atomicembers.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class CentrifugeCoreBlock extends BaseEntityBlock {
    public CentrifugeCoreBlock(Properties properties) { super(properties); }

    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.is(RegistryManager.TINKER_HAMMER.get())) return InteractionResult.PASS;
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof CentrifugeCoreBlockEntity core) {
            boolean formed = core.tryAssemble();
            player.displayClientMessage(Component.translatable(formed
                    ? "message.atomicembers.centrifuge.formed"
                    : "message.atomicembers.centrifuge.invalid"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Nullable @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CentrifugeCoreBlockEntity(pos, state);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        ItemStack stack = new ItemStack(ModItems.CENTRIFUGE_CORE.get());
        BlockEntity entity = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (entity instanceof CentrifugeCoreBlockEntity core) {
            BlockItem.setBlockEntityData(stack, ModBlockEntities.CENTRIFUGE_CORE.get(),
                    core.saveWithFullMetadata());
        }
        return List.of(stack);
    }

    @Nullable @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.CENTRIFUGE_CORE.get(),
                CentrifugeCoreBlockEntity::serverTick);
    }
}
