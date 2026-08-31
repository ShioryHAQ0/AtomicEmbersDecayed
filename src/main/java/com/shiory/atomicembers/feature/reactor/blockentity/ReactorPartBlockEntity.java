package com.shiory.atomicembers.feature.reactor.blockentity;

import com.shiory.atomicembers.feature.reactor.ReactorVariant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;

public abstract class ReactorPartBlockEntity extends BlockEntity {
    protected boolean formed;
    protected int structureIndex = -1;
    protected BlockPos masterOffset = BlockPos.ZERO;
    protected Direction structureFacing = Direction.NORTH;
    protected ReactorVariant variant = ReactorVariant.STANDARD;

    protected ReactorPartBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void form(int index, BlockPos masterOffset, Direction facing, ReactorVariant variant) {
        this.formed = true;
        this.structureIndex = index;
        this.masterOffset = masterOffset.immutable();
        this.structureFacing = facing;
        this.variant = variant;
        setChanged();
    }

    public void clearStructure() {
        formed = false;
        structureIndex = -1;
        masterOffset = BlockPos.ZERO;
        setChanged();
    }

    public boolean formed() { return formed; }
    public int structureIndex() { return structureIndex; }
    public Direction structureFacing() { return structureFacing; }
    public ReactorVariant variant() { return variant; }
    public BlockPos masterPos() { return worldPosition.offset(masterOffset); }

    public ReactorInputBlockEntity master() {
        if (this instanceof ReactorInputBlockEntity input) return formed ? input : null;
        return formed && level != null
                && level.getBlockEntity(masterPos()) instanceof ReactorInputBlockEntity input
                ? input : null;
    }

    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean("Formed", formed);
        tag.putInt("StructureIndex", structureIndex);
        tag.putLong("MasterOffset", masterOffset.asLong());
        tag.putString("StructureFacing", structureFacing.getName());
        tag.putString("Variant", variant.name());
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        formed = tag.getBoolean("Formed");
        structureIndex = tag.getInt("StructureIndex");
        masterOffset = BlockPos.of(tag.getLong("MasterOffset"));
        Direction savedFacing = Direction.byName(tag.getString("StructureFacing"));
        structureFacing = savedFacing != null && savedFacing.getAxis().isHorizontal()
                ? savedFacing : Direction.NORTH;
        try { variant = ReactorVariant.valueOf(tag.getString("Variant")); }
        catch (IllegalArgumentException ignored) { variant = ReactorVariant.STANDARD; }
    }
}
