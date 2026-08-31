package com.shiory.atomicembers.feature.reactor.blockentity;

import com.rekindled.embers.api.capabilities.EmbersCapabilities;
import com.rekindled.embers.api.power.IEmberCapability;
import com.rekindled.embers.power.DefaultEmberCapability;
import com.shiory.atomicembers.fluid.TankNbt;
import com.shiory.atomicembers.config.ReactorConfig;
import com.shiory.atomicembers.compat.aetherworks.ReactorHeatCompat;
import com.shiory.atomicembers.feature.reactor.ReactorVariant;
import com.shiory.atomicembers.feature.reactor.ReactorPumpTracker;
import com.shiory.atomicembers.feature.reactor.ReactorStructureDefinition;
import com.shiory.atomicembers.feature.reactor.recipe.ReactorHeatingRecipe;
import com.shiory.atomicembers.logic.fluid.FluidCommitPlan;
import com.shiory.atomicembers.logic.fluid.FluidCommitPlanner;
import com.shiory.atomicembers.logic.reactor.ReactorSimulation;
import com.shiory.atomicembers.logic.reactor.ReactorSimulationInput;
import com.shiory.atomicembers.logic.reactor.ReactorSimulationResult;
import com.shiory.atomicembers.registry.ModFluids;
import com.shiory.atomicembers.fluid.FluidMaterialProperties;
import com.shiory.atomicembers.fluid.FluidMaterialRegistry;
import com.shiory.atomicembers.registry.ModBlockEntities;
import com.shiory.atomicembers.registry.ModReactorRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.Nullable;

public final class ReactorInputBlockEntity extends ReactorPartBlockEntity {
    public static final int FLUID_CAPACITY = FluidType.BUCKET_VOLUME * 8;
    public static final double EMBER_CAPACITY = 8000.0D;

    private boolean disassembling;
    private final FluidTank inputTank = new FluidTank(FLUID_CAPACITY) {
        @Override public boolean isFluidValid(FluidStack stack) {
            return !stack.isEmpty() && level != null
                    && findFuelRecipe(level, stack.getFluid()) != null;
        }
        @Override protected void onContentsChanged() { changed(); }
    };
    private final FluidTank outputTank = tank();
    private final IFluidHandler inputOnly = restricted(inputTank, true);
    private final IFluidHandler outputOnly = restricted(outputTank, false);
    private final LazyOptional<IFluidHandler> inputCapability = LazyOptional.of(() -> inputOnly);
    private final LazyOptional<IFluidHandler> outputCapability = LazyOptional.of(() -> outputOnly);
    private final IEmberCapability ember = new DefaultEmberCapability() {
        @Override public void onContentsChanged() { super.onContentsChanged(); changed(); }
    };
    private double coreTemperature;
    private double reactorPower;
    private double targetReactorPower;
    private int flowRate;
    private double smoothFlowRate;
    private final ReactorPumpTracker pumpTracker = new ReactorPumpTracker();
    private long nextOverheatAlarmTick;

    public ReactorInputBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.REACTOR_INPUT.get(), pos, state);
        ember.setEmberCapacity(EMBER_CAPACITY);
    }

    @Override public BlockPos masterPos() { return worldPosition; }

    @Override public AABB getRenderBoundingBox() {
        if (!formed) return super.getRenderBoundingBox();
        AABB bounds = new AABB(worldPosition);
        for (var cell : ReactorStructureDefinition.CELLS)
            bounds = bounds.minmax(new AABB(cell.worldPos(worldPosition, structureFacing)));
        return bounds.inflate(0.25D);
    }
    public boolean disassembling() { return disassembling; }
    public void setDisassembling(boolean value) { disassembling = value; }
    public void registerPump(BlockPos pump) {
        if (level instanceof ServerLevel server && formed) pumpTracker.renew(server, pump);
    }
    public boolean isPumpContributing(BlockPos pump) { return pumpTracker.isContributing(pump); }

    public FluidTank inputTank() { return inputTank; }
    public FluidTank outputTank() { return outputTank; }
    public IFluidHandler outputHandler() { return outputOnly; }
    public IEmberCapability ember() { return ember; }
    public double coreTemperature() { return coreTemperature; }
    public double reactorPower() { return reactorPower; }
    public int flowRate() { return flowRate; }
    public double smoothFlowRate() { return smoothFlowRate; }
    public double maximumCoreTemperature() {
        return variant == ReactorVariant.APPRENTICE
                ? ReactorConfig.VALUES.apprenticeMaximumTemperature.get()
                : ReactorConfig.VALUES.standardMaximumTemperature.get();
    }
    public double pumpFailureTemperature() {
        return variant == ReactorVariant.APPRENTICE
                ? ReactorConfig.VALUES.apprenticePumpFailureTemperature.get()
                : ReactorConfig.VALUES.standardPumpFailureTemperature.get();
    }
    public void setCoreTemperature(double value) {
        coreTemperature = Math.max(0.0D, Math.min(value, maximumCoreTemperature()));
        changed();
    }

    /** Accident contract: inventory/energy is discarded, retained heat is halved. */
    public void applyAccidentLosses() {
        inputTank.setFluid(FluidStack.EMPTY);
        outputTank.setFluid(FluidStack.EMPTY);
        ember.setEmber(0.0D);
        coreTemperature *= 0.5D;
        reactorPower = 0.0D;
        targetReactorPower = 0.0D;
        flowRate = 0;
        smoothFlowRate = 0.0D;
        changed();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state,
                                  ReactorInputBlockEntity input) {
        if (!(level instanceof ServerLevel server)
                || Math.floorMod(level.getGameTime() + pos.asLong(), 20L) != 0L) return;
        if (!input.formed && !com.shiory.atomicembers.feature.reactor.ReactorStructureService
                .recoverFormedLink(server, input)) return;
        if (!com.shiory.atomicembers.feature.reactor.ReactorStructureService
                .formedStructureIntact(server, input)) {
            com.shiory.atomicembers.feature.reactor.ReactorStructureService.disassemble(server, input);
            return;
        }
        input.tickReactorSecond(server);
    }

    private void tickReactorSecond(ServerLevel server) {
        int flowPerPump = ReactorConfig.VALUES.pumpFlowMbPerSecond.get();
        int requested = pumpTracker.requestedFlow(server, flowPerPump);
        FluidStack stored = inputTank.getFluid();
        ReactorHeatingRecipe recipe = stored.isEmpty() ? null
                : findFuelRecipe(server, stored.getFluid());
        boolean hasFuel = recipe != null;
        int actualFlow = 0;
        ReactorSimulationResult accepted = null;

        if (recipe != null && requested > 0) {
            IFluidHandler secondary = secondaryOutputHandler();
            if (secondary != null) {
                int candidateMax = Math.min(requested, stored.getAmount());
                int primarySpace = outputTank.fill(
                        new FluidStack(recipe.outputFluid(), candidateMax),
                        IFluidHandler.FluidAction.SIMULATE);
                int secondarySpace = secondary.fill(
                        new FluidStack(ModFluids.RED_SALT.source().get(), candidateMax),
                        IFluidHandler.FluidAction.SIMULATE);
                var planned = FluidCommitPlanner.plan(requested, stored.getAmount(),
                        primarySpace, secondarySpace, ReactorConfig.VALUES.backpressureStepMb.get(),
                        flow -> simulate(recipe, stored.getFluid(), true, flow), ReactorSimulationResult::hotFuelAmount,
                        ReactorSimulationResult::coldFuelAmount);
                if (planned.isPresent() && commitFluidPlan(
                        planned.get(), stored, secondary, recipe.outputFluid())) {
                    accepted = planned.get().simulation();
                    actualFlow = accepted.flowRate();
                }
            }
        }

        if (accepted == null) accepted = simulate(recipe, stored.getFluid(), hasFuel, 0);
        flowRate = actualFlow;
        smoothFlowRate = accepted.smoothFlowRate();
        targetReactorPower = accepted.targetReactorPower();
        reactorPower = accepted.reactorPower();
        if (accepted.exceedsMaximumCoreTemperature()) {
            coreTemperature = maximumCoreTemperature();
            triggerAccident(server, worldPosition, false);
            return;
        }
        coreTemperature = accepted.coreTemperature();
        pumpTracker.assignContributors(actualFlow, flowPerPump);
        if (coreTemperature >= ReactorConfig.VALUES.emberGenerationMinimumTemperature.get()
                && reactorPower > 0.0D) {
            ember.addAmount(reactorPower * ReactorConfig.VALUES.reactorPowerPerEmber.get(), true);
        }
        updateOverheatAlarm(server);
        damageOverheatedPumps(server);
        refreshFallbackHeatDials(server);
        changed();
    }

    private void refreshFallbackHeatDials(ServerLevel server) {
        var dialEntry = com.shiory.atomicembers.registry.ModBlocks.FALLBACK_HEAT_DIAL;
        if (dialEntry.isEmpty()) return;
        var dialBlock = dialEntry.get().get();
        for (var cell : ReactorStructureDefinition.CELLS) {
            if (cell.type() != com.shiory.atomicembers.feature.reactor.ReactorPartType.DAWNSTONE) continue;
            BlockPos memberPos = cell.worldPos(worldPosition, structureFacing);
            for (Direction direction : Direction.values()) {
                BlockPos dialPos = memberPos.relative(direction);
                BlockState dialState = server.getBlockState(dialPos);
                if (!dialState.is(dialBlock)
                        || dialState.getValue(BlockStateProperties.FACING) != direction) continue;
                int power = dialBlock.getAnalogOutputSignal(dialState, server, dialPos);
                if (dialState.getValue(BlockStateProperties.POWER) != power) {
                    server.setBlock(dialPos, dialState.setValue(BlockStateProperties.POWER, power), 2);
                    server.updateNeighbourForOutputSignal(dialPos, dialBlock);
                }
            }
        }
    }

    private boolean commitFluidPlan(FluidCommitPlan<ReactorSimulationResult> plan,
                                    FluidStack snapshot, IFluidHandler secondary,
                                    net.minecraft.world.level.material.Fluid heatedFluid) {
        FluidStack current = inputTank.getFluid();
        if (current.isEmpty() || current.getAmount() != plan.inputSnapshotAmount()
                || !current.isFluidStackIdentical(snapshot)) return false;
        FluidStack hot = new FluidStack(heatedFluid,
                plan.primaryOutputAmount());
        FluidStack cold = new FluidStack(snapshot.getFluid(),
                plan.secondaryOutputAmount());
        if (outputTank.fill(hot, IFluidHandler.FluidAction.SIMULATE) != hot.getAmount()
                || secondary.fill(cold, IFluidHandler.FluidAction.SIMULATE) != cold.getAmount()) return false;
        if (!cold.isEmpty() && secondary.fill(cold, IFluidHandler.FluidAction.EXECUTE) != cold.getAmount()) return false;
        if (!hot.isEmpty() && outputTank.fill(hot, IFluidHandler.FluidAction.EXECUTE) != hot.getAmount()) return false;
        FluidStack drained = inputTank.drain(plan.inputAmount(), IFluidHandler.FluidAction.EXECUTE);
        return drained.getAmount() == plan.inputAmount()
                && drained.isFluidEqual(snapshot);
    }

    private ReactorSimulationResult simulate(@Nullable ReactorHeatingRecipe recipe,
                                             net.minecraft.world.level.material.Fluid inputFluid,
                                             boolean hasFuel, int flow) {
        if (inputFluid == net.minecraft.world.level.material.Fluids.EMPTY)
            inputFluid = ModFluids.RED_SALT.source().get();
        net.minecraft.world.level.material.Fluid outputFluid = recipe == null
                ? ModFluids.HOT_RED_SALT.source().get() : recipe.outputFluid();
        FluidMaterialProperties fuel = FluidMaterialRegistry.get(inputFluid);
        return ReactorSimulation.simulate(new ReactorSimulationInput(hasFuel, flow,
                smoothFlowRate, reactorPower, coreTemperature, fuel.reactivity(), fuel.specificHeatCapacity(),
                inputFluid.getFluidType().getTemperature(),
                outputFluid.getFluidType().getTemperature(),
                ReactorConfig.VALUES.smoothFlowRise.get(), ReactorConfig.VALUES.smoothFlowFallRate.get(),
                0.000001D, ReactorConfig.VALUES.minimumPowerTemperature.get(),
                ReactorConfig.VALUES.powerScalingConstant.get(), ReactorConfig.VALUES.powerResponseRate.get(),
                ReactorConfig.VALUES.heatExchangeStrength.get(),
                variant == ReactorVariant.APPRENTICE
                        ? ReactorConfig.VALUES.apprenticeThermalCapacity.get()
                        : ReactorConfig.VALUES.standardThermalCapacity.get(),
                ReactorConfig.VALUES.heatDissipationPerSecond.get(), maximumCoreTemperature()));
    }

    @Nullable
    private static ReactorHeatingRecipe findFuelRecipe(Level level,
                                                       net.minecraft.world.level.material.Fluid fluid) {
        if (!FluidMaterialRegistry.get(fluid).isReactorFuel()) return null;
        return level.getRecipeManager().getAllRecipesFor(ModReactorRecipes.TYPE.get()).stream()
                .filter(recipe -> recipe.accepts(fluid))
                .sorted(ReactorHeatingRecipe.ORDER)
                .findFirst().orElse(null);
    }

    @Nullable private IFluidHandler secondaryOutputHandler() {
        if (level == null || !formed) return null;
        BlockPos output = ReactorStructureDefinition.cell(ReactorStructureDefinition.OUTPUT_INDEX)
                .worldPos(worldPosition, structureFacing);
        BlockEntity below = level.getBlockEntity(output.below());
        return below == null ? null : below.getCapability(ForgeCapabilities.FLUID_HANDLER, Direction.UP)
                .orElse(null);
    }

    private void damageOverheatedPumps(ServerLevel server) {
        if (coreTemperature < pumpFailureTemperature()) return;
        double chance = ReactorConfig.VALUES.pumpFailureChancePerSecond.get();
        for (BlockPos pump : pumpTracker.registeredPumps()) {
            if (server.random.nextDouble() < chance
                    && server.getBlockState(pump).is(com.shiory.atomicembers.registry.ModBlocks.REACTOR_PUMP.get())) {
                pumpTracker.remove(pump);
                damagePump(server, pump);
                return;
            }
        }
    }

    private void damagePump(ServerLevel server, BlockPos pump) {
        FluidStack lostInput = inputTank.drain(100, IFluidHandler.FluidAction.EXECUTE);
        FluidStack lostOutput = outputTank.drain(100, IFluidHandler.FluidAction.EXECUTE);
        flowRate = 0;
        smoothFlowRate = 0.0D;
        double released = FluidMaterialRegistry.radiation(lostInput)
                + FluidMaterialRegistry.radiation(lostOutput);
        if (released > 0.0D) {
            com.shiory.atomicembers.radiation.RadiationLeakEvents.releaseAccident(server, pump,
                    released * ReactorConfig.VALUES.accidentRadiationSeconds.get());
        }
        if (server.getBlockState(pump).is(
                com.shiory.atomicembers.registry.ModBlocks.REACTOR_PUMP.get())) {
            server.destroyBlock(pump, false);
        }
        changed();
    }

    private void updateOverheatAlarm(ServerLevel server) {
        if (coreTemperature <= ReactorConfig.VALUES.overheatAlarmTemperature.get()) {
            nextOverheatAlarmTick = 0L;
            return;
        }
        if (server.getGameTime() < nextOverheatAlarmTick) return;
        nextOverheatAlarmTick = server.getGameTime()
                + 20L * ReactorConfig.VALUES.overheatAlarmIntervalSeconds.get();
        double radius = ReactorConfig.VALUES.overheatAlarmRadius.get();
        double radiusSquared = radius * radius;
        for (var player : server.players()) {
            if (player.distanceToSqr(worldPosition.getX() + 0.5D,
                    worldPosition.getY() + 0.5D, worldPosition.getZ() + 0.5D) <= radiusSquared) {
                player.sendSystemMessage(Component.translatable(
                        "message.atomicembers.reactor_overheated", worldPosition.getX(),
                        worldPosition.getY(), worldPosition.getZ(), coreTemperature));
            }
        }
        server.playSound(null, worldPosition, SoundEvents.NOTE_BLOCK_BELL.get(),
                SoundSource.BLOCKS, 1.5F, 0.6F);
    }

    private void triggerAccident(ServerLevel server, BlockPos center, boolean destroyPump) {
        notifyAccident(server);
        double released = FluidMaterialRegistry.radiation(inputTank.getFluid())
                + FluidMaterialRegistry.radiation(outputTank.getFluid());
        applyAccidentLosses();
        com.shiory.atomicembers.radiation.RadiationLeakEvents.releaseAccident(server, center,
                released * ReactorConfig.VALUES.accidentRadiationSeconds.get());
        if (destroyPump && server.getBlockState(center).is(
                com.shiory.atomicembers.registry.ModBlocks.REACTOR_PUMP.get())) {
            server.destroyBlock(center, false);
            server.explode(null, center.getX() + 0.5D, center.getY() + 0.5D,
                    center.getZ() + 0.5D, 1.0F, Level.ExplosionInteraction.NONE);
        }
        com.shiory.atomicembers.feature.reactor.ReactorStructureService.disassemble(server, this);
    }

    private void notifyAccident(ServerLevel server) {
        double radius = ReactorConfig.VALUES.overheatAlarmRadius.get();
        double radiusSquared = radius * radius;
        for (var player : server.players()) {
            if (player.distanceToSqr(worldPosition.getX() + 0.5D,
                    worldPosition.getY() + 0.5D, worldPosition.getZ() + 0.5D) <= radiusSquared) {
                player.sendSystemMessage(Component.translatable(
                        "message.atomicembers.reactor_accident", worldPosition.getX(),
                        worldPosition.getY(), worldPosition.getZ()));
            }
        }
    }

    @Override public <T> LazyOptional<T> getCapability(Capability<T> capability,
                                                        @Nullable Direction side) {
        if (!remove && capability == ForgeCapabilities.FLUID_HANDLER) return inputCapability.cast();
        if (!remove && capability == EmbersCapabilities.EMBER_CAPABILITY)
            return ember.getCapability(capability, side);
        return super.getCapability(capability, side);
    }

    public <T> LazyOptional<T> getOutputCapability(Capability<T> capability) {
        return capability == ForgeCapabilities.FLUID_HANDLER
                ? outputCapability.cast() : LazyOptional.empty();
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        TankNbt.save(tag, "InputTank", inputTank);
        TankNbt.save(tag, "OutputTank", outputTank);
        tag.put("Ember", ember.serializeNBT());
        tag.putDouble("CoreTemperature", coreTemperature);
        tag.putDouble("ReactorPower", reactorPower);
        tag.putDouble("TargetReactorPower", targetReactorPower);
        tag.putInt("FlowRate", flowRate);
        tag.putDouble("SmoothFlowRate", smoothFlowRate);
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        TankNbt.load(tag, "InputTank", inputTank);
        TankNbt.load(tag, "OutputTank", outputTank);
        if (tag.contains("Ember")) ember.deserializeNBT(tag.getCompound("Ember"));
        ember.setEmberCapacity(EMBER_CAPACITY);
        coreTemperature = Math.max(0.0D, tag.getDouble("CoreTemperature"));
        reactorPower = Math.max(0.0D, tag.getDouble("ReactorPower"));
        targetReactorPower = Math.max(0.0D, tag.getDouble("TargetReactorPower"));
        flowRate = Math.max(0, tag.getInt("FlowRate"));
        smoothFlowRate = Math.max(0.0D, tag.getDouble("SmoothFlowRate"));
    }

    @Override public void invalidateCaps() {
        super.invalidateCaps();
        inputCapability.invalidate();
        outputCapability.invalidate();
        ember.invalidate();
        ReactorHeatCompat.invalidate(this);
    }

    private FluidTank tank() {
        return new FluidTank(FLUID_CAPACITY) {
            @Override protected void onContentsChanged() { changed(); }
        };
    }

    private static IFluidHandler restricted(FluidTank tank, boolean input) {
        return new IFluidHandler() {
            @Override public int getTanks() { return 1; }
            @Override public FluidStack getFluidInTank(int slot) { return tank.getFluidInTank(slot); }
            @Override public int getTankCapacity(int slot) { return tank.getTankCapacity(slot); }
            @Override public boolean isFluidValid(int slot, FluidStack stack) { return input && tank.isFluidValid(slot, stack); }
            @Override public int fill(FluidStack stack, FluidAction action) { return input ? tank.fill(stack, action) : 0; }
            @Override public FluidStack drain(FluidStack stack, FluidAction action) { return input ? FluidStack.EMPTY : tank.drain(stack, action); }
            @Override public FluidStack drain(int amount, FluidAction action) { return input ? FluidStack.EMPTY : tank.drain(amount, action); }
        };
    }

    private void changed() {
        setChanged();
        if (level instanceof ServerLevel server)
            server.getChunkSource().blockChanged(worldPosition);
    }
}
