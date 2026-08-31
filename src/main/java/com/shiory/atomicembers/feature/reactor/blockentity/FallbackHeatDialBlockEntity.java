package com.shiory.atomicembers.feature.reactor.blockentity;

import com.rekindled.embers.api.tile.IDialEntity;
import com.shiory.atomicembers.feature.reactor.ReactorPartType;
import com.shiory.atomicembers.feature.reactor.ReactorStructureDefinition;
import com.shiory.atomicembers.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Nullable;

public final class FallbackHeatDialBlockEntity extends BlockEntity implements IDialEntity {
    private double temperature;
    private double maximumTemperature;
    private boolean display;

    public FallbackHeatDialBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FALLBACK_HEAT_DIAL.orElseThrow().get(), pos, state);
    }

    public double temperature() { return temperature; }
    public double maximumTemperature() { return maximumTemperature; }
    public boolean display() { return display; }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        ReactorInputBlockEntity master = attachedMaster(level, worldPosition, getBlockState());
        if (master != null) {
            tag.putDouble("Temperature", master.coreTemperature());
            tag.putDouble("MaximumTemperature", master.maximumCoreTemperature());
            tag.putBoolean("Display", true);
        } else {
            tag.putBoolean("Display", false);
        }
        return tag;
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        temperature = tag.getDouble("Temperature");
        maximumTemperature = tag.getDouble("MaximumTemperature");
        display = tag.getBoolean("Display");
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket(int maxLines) {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Nullable
    public static ReactorInputBlockEntity attachedMaster(@Nullable Level level, BlockPos dialPos,
                                                          BlockState dialState) {
        if (level == null || !dialState.hasProperty(BlockStateProperties.FACING)) return null;
        Direction facing = dialState.getValue(BlockStateProperties.FACING);
        BlockEntity attached = level.getBlockEntity(dialPos.relative(facing, -1));
        if (!(attached instanceof ReactorMemberBlockEntity member) || !member.formed()) return null;
        var cell = ReactorStructureDefinition.cell(member.structureIndex());
        return cell != null && cell.type() == ReactorPartType.DAWNSTONE ? member.master() : null;
    }
}
