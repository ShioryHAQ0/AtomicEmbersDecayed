package com.shiory.atomicembers.feature.centrifuge.blockentity;

import com.rekindled.embers.blockentity.FluidVesselBlockEntity;
import com.rekindled.embers.blockentity.MixerCentrifugeBottomBlockEntity;
import com.rekindled.embers.blockentity.MixerCentrifugeTopBlockEntity;
import com.rekindled.embers.RegistryManager;
import com.rekindled.embers.recipe.FluidIngredient;
import com.rekindled.embers.recipe.IMixingRecipe;
import com.rekindled.embers.api.capabilities.EmbersCapabilities;
import com.rekindled.embers.api.power.IEmberCapability;
import com.rekindled.embers.power.DefaultEmberCapability;
import com.shiory.atomicembers.feature.centrifuge.CentrifugePlanner;
import com.shiory.atomicembers.feature.centrifuge.CentrifugeState;
import com.shiory.atomicembers.feature.centrifuge.IdleReason;
import com.shiory.atomicembers.feature.centrifuge.job.CentrifugeJob;
import com.shiory.atomicembers.feature.centrifuge.job.PlannedOutput;
import com.shiory.atomicembers.feature.centrifuge.recipe.CentrifugeRecipe;
import com.shiory.atomicembers.registry.ModBlockEntities;
import com.shiory.atomicembers.registry.ModCentrifugeRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

public final class CentrifugeCoreBlockEntity extends BlockEntity {
    public static final double BASE_EMBER_PER_TICK = 0.1D;
    public static final int OVERCLOCK_THRESHOLD = 5;
    public static final int OVERCLOCK_MULTIPLIER = 10;

    private final FluidTank outputTank = new FluidTank(FluidType.BUCKET_VOLUME * 8) {
        @Override protected void onContentsChanged() { setChangedAndSync(); }
    };
    private final IFluidHandler outputOnly = new IFluidHandler() {
        @Override public int getTanks() { return outputTank.getTanks(); }
        @Override public FluidStack getFluidInTank(int tank) { return outputTank.getFluidInTank(tank); }
        @Override public int getTankCapacity(int tank) { return outputTank.getTankCapacity(tank); }
        @Override public boolean isFluidValid(int tank, FluidStack stack) { return false; }
        @Override public int fill(FluidStack resource, FluidAction action) { return 0; }
        @Override public FluidStack drain(FluidStack resource, FluidAction action) { return outputTank.drain(resource, action); }
        @Override public FluidStack drain(int maxDrain, FluidAction action) { return outputTank.drain(maxDrain, action); }
    };
    private final IEmberCapability ember = new DefaultEmberCapability() {
        @Override public void onContentsChanged() { super.onContentsChanged(); setChangedAndSync(); }
    };
    private final LazyOptional<IFluidHandler> fluidHolder = LazyOptional.of(() -> outputOnly);

    private CentrifugeState state = CentrifugeState.UNFORMED;
    private IdleReason idleReason = IdleReason.STRUCTURE_INVALID;
    @Nullable private CentrifugeJob job;
    private long nextStructureCheck;

    public CentrifugeCoreBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CENTRIFUGE_CORE.get(), pos, state);
        ember.setEmberCapacity(8000.0D);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state,
                                  CentrifugeCoreBlockEntity core) {
        if (level.getGameTime() >= core.nextStructureCheck) {
            core.nextStructureCheck = level.getGameTime() + 20;
            core.revalidateStructure();
        }
        core.tickJob();
    }

    public boolean tryAssemble() {
        boolean valid = structureValid();
        state = valid ? CentrifugeState.IDLE : CentrifugeState.UNFORMED;
        idleReason = valid ? IdleReason.NONE : IdleReason.STRUCTURE_INVALID;
        setChangedAndSync();
        return valid;
    }

    private void revalidateStructure() {
        boolean valid = structureValid();
        if (job == null && !valid && state != CentrifugeState.UNFORMED) {
            state = CentrifugeState.UNFORMED;
            idleReason = IdleReason.STRUCTURE_INVALID;
            setChangedAndSync();
        } else if (job != null && !valid && !job.processingComplete()) {
            // An accepted job owns its inputs and output plan. Structure loss does not cancel it.
            state = CentrifugeState.RUNNING;
        }
    }

    private boolean structureValid() {
        if (level == null) return false;
        if (!(level.getBlockEntity(worldPosition.below()) instanceof MixerCentrifugeTopBlockEntity)) return false;
        if (!(level.getBlockEntity(worldPosition.below(2)) instanceof MixerCentrifugeBottomBlockEntity)) return false;
        return CentrifugePlanner.vesselPositions(worldPosition).stream()
                .allMatch(pos -> level.getBlockEntity(pos) instanceof FluidVesselBlockEntity);
    }

    private void tickJob() {
        if (level == null || level.isClientSide) return;
        if (job == null) {
            if (state != CentrifugeState.UNFORMED) startNextJob();
            return;
        }
        if (job.processingComplete()) {
            submitPendingOutputs();
            return;
        }
        if (ember.getEmber() + 1.0E-9D < job.emberPerTick()) {
            state = CentrifugeState.IDLE;
            idleReason = IdleReason.EMBER_LOW;
            return;
        }
        ember.removeAmount(job.emberPerTick(), true);
        job.advance();
        state = CentrifugeState.RUNNING;
        idleReason = IdleReason.NONE;
        setChangedAndSync();
        if (job.processingComplete()) submitPendingOutputs();
    }

    private void startNextJob() {
        idleReason = IdleReason.NONE;
        List<RecipeCandidate> recipes = recipeCandidates();
        for (RecipeCandidate recipe : recipes) {
            CentrifugePlanner.InputPlan input = CentrifugePlanner.planInputs(
                    level, worldPosition, recipe.inputs(), 1);
            if (input == null) continue;
            if (outputTank.fill(recipe.mainOutput(), FluidAction.SIMULATE)
                    != recipe.mainOutput().getAmount()) {
                idleReason = IdleReason.MAIN_OUTPUT_BLOCKED;
                continue;
            }
            List<PlannedOutput> secondary = CentrifugePlanner.planSecondaryOutputs(
                    level, worldPosition, recipe.secondaryOutputs());
            if (secondary == null) {
                idleReason = IdleReason.SECONDARY_OUTPUT_BLOCKED;
                continue;
            }
            boolean overclock = CentrifugePlanner.planInputs(level, worldPosition, recipe.inputs(),
                    OVERCLOCK_THRESHOLD) != null;
            if (!CentrifugePlanner.commitInputs(level, input)) {
                idleReason = IdleReason.INPUT_CHANGED;
                return;
            }
            int multiplier = overclock ? OVERCLOCK_MULTIPLIER : 1;
            job = new CentrifugeJob(recipe.id(), recipe.duration(), multiplier,
                    BASE_EMBER_PER_TICK * multiplier, recipe.mainOutput(), secondary);
            state = CentrifugeState.RUNNING;
            idleReason = IdleReason.NONE;
            setChangedAndSync();
            return;
        }
        state = CentrifugeState.IDLE;
        if (idleReason == IdleReason.NONE) idleReason = IdleReason.NO_RECIPE;
    }

    private List<RecipeCandidate> recipeCandidates() {
        List<RecipeCandidate> result = new ArrayList<>();
        level.getRecipeManager().getAllRecipesFor(ModCentrifugeRecipes.TYPE.get()).stream()
                .sorted(CentrifugeRecipe.ORDER)
                .forEach(recipe -> result.add(new RecipeCandidate(recipe.getId(), recipe.inputs(),
                        recipe.mainOutput(), recipe.secondaryOutputs(), recipe.duration())));
        level.getRecipeManager().getAllRecipesFor(RegistryManager.MIXING.get()).stream()
                .filter(IMixingRecipe.class::isInstance)
                .map(IMixingRecipe.class::cast)
                .sorted(Comparator.comparing(recipe -> recipe.getId().toString()))
                .forEach(recipe -> result.add(new RecipeCandidate(recipe.getId(),
                        List.copyOf(recipe.getDisplayInputFluids()),
                        recipe.getDisplayOutput().copy(), List.of(), 20)));
        return result;
    }

    private record RecipeCandidate(net.minecraft.resources.ResourceLocation id,
                                   List<FluidIngredient> inputs, FluidStack mainOutput,
                                   List<FluidStack> secondaryOutputs, int duration) {
        private RecipeCandidate {
            inputs = List.copyOf(inputs);
            mainOutput = mainOutput.copy();
            secondaryOutputs = secondaryOutputs.stream().map(FluidStack::copy).toList();
        }
    }

    private void submitPendingOutputs() {
        if (job == null) return;
        state = CentrifugeState.IDLE;
        idleReason = IdleReason.PENDING_OUTPUT;
        if (job.mainPending()) {
            FluidStack output = job.mainOutput();
            if (outputTank.fill(output, FluidAction.SIMULATE) != output.getAmount()) return;
            if (outputTank.fill(output, FluidAction.EXECUTE) != output.getAmount()) return;
            job.commitMain();
            setChangedAndSync();
        }
        for (PlannedOutput output : job.secondaryOutputs()) {
            if (!output.pending()) continue;
            BlockPos targetPos = worldPosition.offset(output.targetOffset());
            if (!level.isLoaded(targetPos)) return;
            BlockEntity targetEntity = level.getBlockEntity(targetPos);
            if (targetEntity == null || !output.targetType().equals(
                    ForgeRegistries.BLOCK_ENTITY_TYPES.getKey(targetEntity.getType()))) {
                Set<BlockPos> reserved = reservedSecondaryTargets(output);
                BlockPos replacement = CentrifugePlanner.selectSecondaryTarget(
                        level, worldPosition, output.fluid(), reserved);
                if (replacement == null) return;
                BlockEntity replacementEntity = level.getBlockEntity(replacement);
                ResourceLocation replacementType = replacementEntity == null ? null
                        : ForgeRegistries.BLOCK_ENTITY_TYPES.getKey(replacementEntity.getType());
                if (replacementType == null) return;
                output.retarget(replacement.subtract(worldPosition), replacementType);
                targetPos = replacement;
                // Persist the new frozen target before attempting the actual fluid insertion.
                setChangedAndSync();
            }
            IFluidHandler target = CentrifugePlanner.fluidHandler(level, targetPos);
            FluidStack fluid = output.fluid();
            if (target == null || target.fill(fluid, FluidAction.SIMULATE) != fluid.getAmount()) return;
            if (target.fill(fluid, FluidAction.EXECUTE) != fluid.getAmount()) return;
            output.commit();
            setChangedAndSync();
        }
        if (job.allCommitted()) {
            job = null;
            idleReason = structureValid() ? IdleReason.NONE : IdleReason.STRUCTURE_INVALID;
            state = structureValid() ? CentrifugeState.IDLE : CentrifugeState.UNFORMED;
            setChangedAndSync();
        }
    }

    private Set<BlockPos> reservedSecondaryTargets(PlannedOutput replanning) {
        Set<BlockPos> reserved = new HashSet<>();
        if (job == null) return reserved;
        for (PlannedOutput other : job.secondaryOutputs()) {
            if (other == replanning) continue;
            BlockPos target = worldPosition.offset(other.targetOffset());
            if (!other.pending() || plannedTargetStillValid(other, target)) reserved.add(target);
        }
        return reserved;
    }

    private boolean plannedTargetStillValid(PlannedOutput output, BlockPos target) {
        if (level == null || !level.isLoaded(target)) return true;
        BlockEntity entity = level.getBlockEntity(target);
        return entity != null && output.targetType().equals(
                ForgeRegistries.BLOCK_ENTITY_TYPES.getKey(entity.getType()));
    }

    public CentrifugeState machineState() { return state; }
    public IdleReason idleReason() { return idleReason; }
    @Nullable public CentrifugeJob job() { return job; }
    public FluidTank outputTank() { return outputTank; }
    public IEmberCapability ember() { return ember; }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction side) {
        if (!remove && capability == ForgeCapabilities.FLUID_HANDLER) return fluidHolder.cast();
        if (!remove && capability == EmbersCapabilities.EMBER_CAPABILITY)
            return ember.getCapability(capability, side);
        return super.getCapability(capability, side);
    }

    @Override public void invalidateCaps() {
        super.invalidateCaps();
        fluidHolder.invalidate();
        ember.invalidate();
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString("State", state.name());
        tag.putString("IdleReason", idleReason.name());
        tag.put("OutputTank", outputTank.writeToNBT(new CompoundTag()));
        tag.put("Ember", ember.serializeNBT());
        if (job != null) tag.put("Job", job.save());
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        try { state = CentrifugeState.valueOf(tag.getString("State")); }
        catch (IllegalArgumentException ignored) { state = CentrifugeState.UNFORMED; }
        try { idleReason = IdleReason.valueOf(tag.getString("IdleReason")); }
        catch (IllegalArgumentException ignored) { idleReason = IdleReason.STRUCTURE_INVALID; }
        outputTank.readFromNBT(tag.getCompound("OutputTank"));
        if (tag.contains("Ember")) ember.deserializeNBT(tag.getCompound("Ember"));
        ember.setEmberCapacity(8000.0D);
        job = tag.contains("Job") ? CentrifugeJob.load(tag.getCompound("Job")) : null;
    }

    @Override public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag);
        return tag;
    }
    @Nullable @Override public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    private void setChangedAndSync() {
        setChanged();
        if (level instanceof ServerLevel serverLevel)
            serverLevel.getChunkSource().blockChanged(worldPosition);
    }
}
