package com.shiory.atomicembers.feature.rtg.blockentity;

import com.rekindled.embers.api.power.IEmberCapability;
import com.rekindled.embers.power.DefaultEmberCapability;
import com.shiory.atomicembers.feature.rtg.RtgFuel;
import com.shiory.atomicembers.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;

public final class RtgControllerBlockEntity extends BlockEntity {
    private final ItemStackHandler fuel = new ItemStackHandler(1) {
        @Override
        public int getSlotLimit(int slot) {
            return RtgFuel.MAX_COUNT;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return RtgFuel.isFuel(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChangedAndSync();
        }
    };
    private final IEmberCapability ember = new DefaultEmberCapability() {
        @Override
        public void onContentsChanged() {
            RtgControllerBlockEntity.this.setChangedAndSync();
        }
    };
    private int generationTicker;

    public RtgControllerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RTG_CONTROLLER.get(), pos, state);
        ember.setEmberCapacity(RtgFuel.EMBER_CAPACITY);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state,
                                  RtgControllerBlockEntity controller) {
        if (++controller.generationTicker >= 20) {
            controller.generationTicker = 0;
            controller.ember.addAmount(RtgFuel.emberPerSecond(controller.fuel.getStackInSlot(0)), true);
        }
    }

    public int insert(ItemStack source) {
        if (!RtgFuel.isFuel(source)) {
            return 0;
        }
        ItemStack offered = source.copy();
        offered.setCount(Math.min(source.getCount(), RtgFuel.MAX_COUNT));
        return offered.getCount() - fuel.insertItem(0, offered, false).getCount();
    }

    public ItemStack extractAll() {
        return fuel.extractItem(0, RtgFuel.MAX_COUNT, false);
    }

    public void dropFuel() {
        if (level != null && !level.isClientSide) {
            ItemStack stack = extractAll();
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, worldPosition.getX() + 0.5D,
                        worldPosition.getY() + 0.5D, worldPosition.getZ() + 0.5D, stack);
            }
        }
    }

    public IEmberCapability ember() {
        return ember;
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        tag.put("Ember", ember.serializeNBT());
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Fuel", fuel.serializeNBT());
        tag.put("Ember", ember.serializeNBT());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("Fuel")) {
            fuel.deserializeNBT(tag.getCompound("Fuel"));
        }
        if (tag.contains("Ember")) {
            ember.deserializeNBT(tag.getCompound("Ember"));
        }
        ember.setEmberCapacity(RtgFuel.EMBER_CAPACITY);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        ember.invalidate();
    }

    private void setChangedAndSync() {
        setChanged();
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.getChunkSource().blockChanged(worldPosition);
        }
    }
}
