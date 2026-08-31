package com.shiory.atomicembers.feature.reactor.blockentity;

import com.rekindled.embers.api.capabilities.EmbersCapabilities;
import com.shiory.atomicembers.feature.reactor.ReactorPartType;
import com.shiory.atomicembers.feature.reactor.ReactorStructureDefinition;
import com.shiory.atomicembers.registry.ModBlockEntities;
import com.shiory.atomicembers.compat.aetherworks.ReactorHeatCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.Nullable;

public final class ReactorMemberBlockEntity extends ReactorPartBlockEntity {
    private BlockState originalState = Blocks.AIR.defaultBlockState();

    public ReactorMemberBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.REACTOR_MEMBER.get(), pos, state);
    }

    public void setOriginalState(BlockState state) {
        originalState = state;
        setChanged();
    }

    public BlockState originalState() { return originalState; }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (!originalState.isAir())
            tag.putString("OriginalBlock", BuiltInRegistries.BLOCK.getKey(originalState.getBlock()).toString());
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        ResourceLocation id = ResourceLocation.tryParse(tag.getString("OriginalBlock"));
        originalState = id == null ? Blocks.AIR.defaultBlockState()
                : BuiltInRegistries.BLOCK.get(id).defaultBlockState();
    }

    @Override public <T> LazyOptional<T> getCapability(Capability<T> capability,
                                                        @Nullable Direction side) {
        if (!remove && formed && isDawnstoneMember()
                && capability == EmbersCapabilities.EMBER_CAPABILITY && level != null
                && level.getBlockEntity(masterPos()) instanceof ReactorInputBlockEntity master) {
            return master.ember().getCapability(capability, side);
        }
        if (!remove && formed && isDawnstoneMember() && level != null
                && level.getBlockEntity(masterPos()) instanceof ReactorInputBlockEntity master) {
            LazyOptional<T> heat = ReactorHeatCompat.capability(capability, master, side);
            if (heat.isPresent()) return heat;
        }
        return super.getCapability(capability, side);
    }

    private boolean isDawnstoneMember() {
        var cell = ReactorStructureDefinition.cell(structureIndex);
        return cell != null && cell.type() == ReactorPartType.DAWNSTONE;
    }
}
