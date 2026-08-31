package com.shiory.atomicembers.feature.centrifuge;

import com.rekindled.embers.blockentity.FluidVesselBlockEntity;
import com.rekindled.embers.blockentity.GeologicSeparatorBlockEntity;
import com.rekindled.embers.recipe.FluidIngredient;
import com.shiory.atomicembers.feature.centrifuge.job.PlannedOutput;
import com.shiory.atomicembers.feature.centrifuge.job.OutputState;
import com.shiory.atomicembers.feature.centrifuge.recipe.CentrifugeRecipe;
import com.shiory.atomicembers.feature.separator.blockentity.InvertedGeologicSeparatorBlockEntity;
import com.rekindled.embers.util.Misc;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class CentrifugePlanner {
    public static final Comparator<BlockPos> POSITION_ORDER = Comparator
            .comparingInt((BlockPos pos) -> pos.getX())
            .thenComparingInt(pos -> pos.getZ())
            .thenComparingInt(pos -> pos.getY());

    private CentrifugePlanner() {}

    public record Drain(BlockPos vessel, FluidStack fluid) {}
    public record InputPlan(List<Drain> drains, Map<net.minecraft.world.level.material.Fluid, Integer> totals) {
        public boolean enoughFor(int batches) {
            if (batches <= 1) return true;
            Map<net.minecraft.world.level.material.Fluid, Integer> remaining = new HashMap<>(totals);
            for (Drain drain : drains) {
                int required = drain.fluid().getAmount() * batches;
                if (remaining.getOrDefault(drain.fluid().getFluid(), 0) < required) return false;
                remaining.merge(drain.fluid().getFluid(), -required, Integer::sum);
            }
            return true;
        }
    }

    public static List<BlockPos> vesselPositions(BlockPos core) {
        BlockPos bottom = core.below(2);
        return horizontalNeighbors(bottom).stream().sorted(POSITION_ORDER).toList();
    }

    public static List<BlockPos> separatorPositions(BlockPos core) {
        BlockPos bottom = core.below(2);
        List<BlockPos> positions = new ArrayList<>();
        positions.addAll(horizontalNeighbors(bottom.above()));
        positions.addAll(horizontalNeighbors(bottom.above(2)));
        positions.sort(POSITION_ORDER);
        return positions;
    }

    private static List<BlockPos> horizontalNeighbors(BlockPos center) {
        return List.of(center.north(), center.south(), center.west(), center.east());
    }

    public static InputPlan planInputs(Level level, BlockPos core, CentrifugeRecipe recipe, int batches) {
        return planInputs(level, core, recipe.inputs(), batches);
    }

    public static InputPlan planInputs(Level level, BlockPos core,
                                       List<FluidIngredient> ingredients, int batches) {
        List<VesselSnapshot> vessels = new ArrayList<>();
        Map<net.minecraft.world.level.material.Fluid, Integer> totals = new HashMap<>();
        for (BlockPos pos : vesselPositions(core)) {
            if (!(level.getBlockEntity(pos) instanceof FluidVesselBlockEntity vessel)) return null;
            IFluidHandler handler = vessel.getCapability(ForgeCapabilities.FLUID_HANDLER, null).orElse(null);
            if (handler == null) return null;
            FluidStack stack = handler.getFluidInTank(0).copy();
            vessels.add(new VesselSnapshot(pos, stack));
            if (!stack.isEmpty()) totals.merge(stack.getFluid(), stack.getAmount(), Integer::sum);
        }

        Map<net.minecraft.world.level.material.Fluid, Integer> requirements = new LinkedHashMap<>();
        if (!assignIngredients(ingredients, 0, totals, requirements, batches)) return null;
        List<Drain> drains = new ArrayList<>();
        for (Map.Entry<net.minecraft.world.level.material.Fluid, Integer> requirement : requirements.entrySet()) {
            int left = requirement.getValue();
            for (VesselSnapshot vessel : vessels) {
                if (left == 0) break;
                if (vessel.stack.isEmpty() || vessel.stack.getFluid() != requirement.getKey()) continue;
                int amount = Math.min(left, vessel.stack.getAmount());
                drains.add(new Drain(vessel.pos, new FluidStack(requirement.getKey(), amount)));
                left -= amount;
            }
            if (left != 0) return null;
        }
        return new InputPlan(List.copyOf(drains), Map.copyOf(totals));
    }

    private static boolean assignIngredients(List<FluidIngredient> ingredients, int index,
                                             Map<net.minecraft.world.level.material.Fluid, Integer> available,
                                             Map<net.minecraft.world.level.material.Fluid, Integer> requirements,
                                             int batches) {
        if (index == ingredients.size()) return true;
        FluidIngredient ingredient = ingredients.get(index);
        List<net.minecraft.world.level.material.Fluid> candidates = available.keySet().stream()
                .filter(ingredient::test)
                .sorted(Comparator.comparing(CentrifugePlanner::fluidId))
                .toList();
        for (var fluid : candidates) {
            int amount = ingredient.getAmount(fluid) * batches;
            int used = requirements.getOrDefault(fluid, 0);
            if (available.getOrDefault(fluid, 0) < used + amount) continue;
            requirements.put(fluid, used + amount);
            if (assignIngredients(ingredients, index + 1, available, requirements, batches)) return true;
            if (used == 0) requirements.remove(fluid); else requirements.put(fluid, used);
        }
        return false;
    }

    private static String fluidId(net.minecraft.world.level.material.Fluid fluid) {
        ResourceLocation id = ForgeRegistries.FLUIDS.getKey(fluid);
        return id == null ? "" : id.toString();
    }

    public static boolean commitInputs(Level level, InputPlan plan) {
        // Complete simulation pass first. No handler is modified until every drain agrees.
        for (Drain drain : plan.drains()) {
            IFluidHandler handler = fluidHandler(level, drain.vessel());
            if (handler == null || handler.drain(drain.fluid(), FluidAction.SIMULATE).getAmount()
                    != drain.fluid().getAmount()) return false;
        }
        for (Drain drain : plan.drains()) {
            IFluidHandler handler = fluidHandler(level, drain.vessel());
            if (handler == null || handler.drain(drain.fluid(), FluidAction.EXECUTE).getAmount()
                    != drain.fluid().getAmount())
                throw new IllegalStateException("A vessel changed during atomic centrifuge input commit at " + drain.vessel());
        }
        return true;
    }

    public static List<PlannedOutput> planSecondaryOutputs(Level level, BlockPos core,
                                                           List<FluidStack> outputs) {
        Set<BlockPos> used = new HashSet<>();
        List<PlannedOutput> result = new ArrayList<>();
        for (FluidStack output : outputs) {
            BlockPos selected = selectSecondaryTarget(level, core, output, used);
            if (selected == null) return null;
            used.add(selected);
            var entity = level.getBlockEntity(selected);
            ResourceLocation targetType = entity == null ? null
                    : ForgeRegistries.BLOCK_ENTITY_TYPES.getKey(entity.getType());
            if (targetType == null) return null;
            result.add(new PlannedOutput(selected.subtract(core), targetType,
                    output, OutputState.PENDING));
        }
        return result;
    }

    @Nullable
    public static BlockPos selectSecondaryTarget(Level level, BlockPos core, FluidStack output,
                                                  Set<BlockPos> reserved) {
        List<BlockPos> positions = separatorPositions(core);
        List<BlockPos> candidates = new ArrayList<>();
        if (Misc.isGaseousFluid(output)) {
            positions.stream().filter(pos -> level.getBlockEntity(pos)
                    instanceof InvertedGeologicSeparatorBlockEntity).forEach(candidates::add);
        }
        positions.stream().filter(pos -> level.getBlockEntity(pos)
                instanceof GeologicSeparatorBlockEntity).forEach(candidates::add);
        for (BlockPos pos : candidates) {
            if (reserved.contains(pos)) continue;
            IFluidHandler handler = fluidHandler(level, pos);
            if (handler != null && handler.fill(output, FluidAction.SIMULATE) == output.getAmount()) {
                return pos;
            }
        }
        return null;
    }

    public static IFluidHandler fluidHandler(Level level, BlockPos pos) {
        var entity = level.getBlockEntity(pos);
        return entity == null ? null
                : entity.getCapability(ForgeCapabilities.FLUID_HANDLER, null).orElse(null);
    }

    private record VesselSnapshot(BlockPos pos, FluidStack stack) {}
}
