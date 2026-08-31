package com.shiory.atomicembers.feature.reactor.blockentity;

import com.rekindled.embers.api.capabilities.EmbersCapabilities;
import com.rekindled.embers.api.power.IEmberCapability;
import com.rekindled.embers.power.DefaultEmberCapability;
import com.shiory.atomicembers.config.ReactorConfig;
import com.shiory.atomicembers.feature.reactor.block.ReactorPumpBlock;
import com.shiory.atomicembers.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.Nullable;
import com.rekindled.embers.blockentity.MechanicalCoreBlockEntity;
import com.rekindled.embers.ConfigManager;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;

public final class ReactorPumpBlockEntity extends BlockEntity {
    private final IEmberCapability ember = new DefaultEmberCapability() {
        @Override public void onContentsChanged() { super.onContentsChanged(); setChanged(); }
    };
    private int activeSeconds;

    public ReactorPumpBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.REACTOR_PUMP.get(), pos, state);
        ember.setEmberCapacity(ReactorConfig.VALUES.pumpEmberCapacity.get());
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state,
                                  ReactorPumpBlockEntity pump) {
        if (!(level instanceof ServerLevel server)
                || Math.floorMod(level.getGameTime() + pos.asLong(), 20L) != 0L) return;
        ReactorInputBlockEntity master = pump.resolveMaster();
        double cost = ReactorConfig.VALUES.pumpEmberCost.get();
        if (!level.hasNeighborSignal(pos) || master == null || emberBelow(pump, cost)) {
            pump.activeSeconds = 0;
            return;
        }
        master.registerPump(pos);
        if (!master.isPumpContributing(pos)) {
            pump.activeSeconds = 0;
            return;
        }
        if (++pump.activeSeconds >= ReactorConfig.VALUES.pumpConsumptionIntervalSeconds.get()) {
            pump.ember.removeAmount(cost, true);
            pump.activeSeconds = 0;
            pump.setChanged();
        }
    }

    private static boolean emberBelow(ReactorPumpBlockEntity pump, double cost) {
        return pump.ember.getEmber() < cost;
    }

    @Nullable public ReactorInputBlockEntity resolveMaster() {
        if (level == null || !(getBlockState().getBlock() instanceof ReactorPumpBlock)) return null;
        Direction attached = getBlockState().getValue(BlockStateProperties.FACING).getOpposite();
        BlockEntity target = level.getBlockEntity(worldPosition.relative(attached));
        if (target instanceof MechanicalCoreBlockEntity core) {
            MechanicalCoreBlockEntity.BlockEntityDirection proxied = core.getAttachedMultiblock(
                    ConfigManager.MAX_PROXY_DISTANCE.get());
            target = proxied == null ? null : proxied.blockEntity;
        }
        if (target instanceof ReactorInputBlockEntity input && input.formed()) return input;
        if (target instanceof ReactorPartBlockEntity part && part.formed()
                && level.getBlockEntity(part.masterPos()) instanceof ReactorInputBlockEntity input
                && input.formed()) return input;
        return null;
    }

    public double storedEmber() { return ember.getEmber(); }
    public double emberCapacity() { return ember.getEmberCapacity(); }
    public int activeSeconds() { return activeSeconds; }

    @Override public <T> LazyOptional<T> getCapability(Capability<T> capability,
                                                        @Nullable Direction side) {
        if (!remove && capability == EmbersCapabilities.EMBER_CAPABILITY)
            return ember.getCapability(capability, side);
        return super.getCapability(capability, side);
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Ember", ember.serializeNBT());
        tag.putInt("ActiveSeconds", activeSeconds);
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("Ember")) ember.deserializeNBT(tag.getCompound("Ember"));
        ember.setEmberCapacity(ReactorConfig.VALUES.pumpEmberCapacity.get());
        activeSeconds = Math.max(0, tag.getInt("ActiveSeconds"));
    }

    @Override public void invalidateCaps() {
        super.invalidateCaps();
        ember.invalidate();
    }

    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
