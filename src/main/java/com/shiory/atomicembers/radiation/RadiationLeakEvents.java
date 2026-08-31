package com.shiory.atomicembers.radiation;

import com.rekindled.embers.RegistryManager;
import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.config.RadiationConfig;
import com.shiory.atomicembers.fluid.FluidMaterialRegistry;
import com.shiory.atomicembers.radiation.capability.RadiationCapabilities;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

@Mod.EventBusSubscriber(modid = AtomicEmbers.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RadiationLeakEvents {
    private static final long CANDIDATE_LIFETIME_TICKS = 2L;
    private static final double DROP_MATCH_DISTANCE_SQUARED = 4.0D;
    private static final Map<ResourceKey<Level>, Map<BlockPos, Candidate>> CANDIDATES = new HashMap<>();

    private RadiationLeakEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void breakBlock(BlockEvent.BreakEvent event) {
        if (!event.isCanceled() && event.getLevel() instanceof ServerLevel level)
            capture(level, event.getPos(), event.getState().getBlock());
    }

    @SubscribeEvent
    public static void explosion(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        for (BlockPos pos : event.getAffectedBlocks())
            capture(level, pos, level.getBlockState(pos).getBlock());
    }

    /** Item entities have their final stack capability/NBT by the time they join the level. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void itemEntityCreated(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)
                || !(event.getEntity() instanceof ItemEntity itemEntity)) return;
        Map<BlockPos, Candidate> candidates = CANDIDATES.get(level.dimension());
        if (candidates == null || candidates.isEmpty()) return;
        long now = level.getGameTime();
        Map.Entry<BlockPos, Candidate> nearest = null;
        double nearestDistance = DROP_MATCH_DISTANCE_SQUARED;
        for (Map.Entry<BlockPos, Candidate> entry : candidates.entrySet()) {
            Candidate candidate = entry.getValue();
            long age = now - candidate.createdTick;
            if (age < 0L || age > CANDIDATE_LIFETIME_TICKS || candidate.retaining) continue;
            BlockPos pos = entry.getKey();
            double distance = itemEntity.distanceToSqr(
                    pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D);
            if (distance <= nearestDistance) {
                nearest = entry;
                nearestDistance = distance;
            }
        }
        if (nearest == null) return;
        Candidate candidate = nearest.getValue();
        ItemStack stack = itemEntity.getItem();
        if (containsOpaqueContainerData(stack)) {
            candidate.retainedByOpaqueDrop = true;
            return;
        }
        candidate.remainingRadiation = Math.max(0.0D,
                candidate.remainingRadiation - containedFluidRadiation(stack));
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        Map<BlockPos, Candidate> candidates = CANDIDATES.get(level.dimension());
        if (candidates == null) return;
        Iterator<Map.Entry<BlockPos, Candidate>> iterator = candidates.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            Candidate candidate = entry.getValue();
            if (level.getGameTime() - candidate.createdTick < CANDIDATE_LIFETIME_TICKS) continue;
            iterator.remove();
            if (!candidate.retaining && !candidate.retainedByOpaqueDrop
                    && candidate.remainingRadiation > 0.0D && level.hasChunkAt(entry.getKey())
                    && !level.getBlockState(entry.getKey()).is(candidate.original))
                release(level, entry.getKey(), candidate.remainingRadiation
                        * RadiationConfig.VALUES.leakSeconds.get());
        }
        if (candidates.isEmpty()) CANDIDATES.remove(level.dimension());
    }

    @SubscribeEvent
    public static void unload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) CANDIDATES.remove(level.dimension());
    }

    private static void capture(ServerLevel level, BlockPos pos, Block block) {
        if (!RadiationConfig.VALUES.enabled.get() || !RadiationConfig.VALUES.containerLeaks.get()) return;
        BlockPos leakPos = FluidRadiationScanner.canonicalLeakPos(level, pos);
        double radiation = FluidRadiationScanner.scanLeak(level, leakPos);
        if (radiation <= 0.0D) return;
        boolean retaining = block == RegistryManager.MECHANICAL_CORE.get()
                || block == RegistryManager.FLUID_VESSEL.get();
        CANDIDATES.computeIfAbsent(level.dimension(), ignored -> new HashMap<>())
                .putIfAbsent(leakPos.immutable(), new Candidate(level.getGameTime(), block, radiation, retaining));
    }

    private static double containedFluidRadiation(ItemStack stack) {
        if (stack.isEmpty()) return 0.0D;
        try {
            return stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).map(handler -> {
                double total = 0.0D;
                for (int tank = 0; tank < handler.getTanks(); tank++)
                    total += FluidMaterialRegistry.radiation(handler.getFluidInTank(tank));
                return total * stack.getCount();
            }).orElse(0.0D);
        } catch (RuntimeException ignored) {
            return 0.0D;
        }
    }

    private static boolean containsOpaqueContainerData(ItemStack stack) {
        if (!stack.hasTag()) return false;
        var tag = stack.getTag();
        return tag != null && (tag.contains("BlockEntityTag", 10)
                || tag.contains("ForgeCaps", 10));
    }

    private static void release(ServerLevel level, BlockPos center, double amount) {
        if (amount <= 0.0D) return;
        int centerX = center.getX() >> 4, centerZ = center.getZ() >> 4;
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
            var chunk = level.getChunkSource().getChunkNow(centerX + dx, centerZ + dz);
            if (chunk != null) chunk.getCapability(RadiationCapabilities.CHUNK).ifPresent(data -> {
                data.setLevel(data.level() + amount);
                data.setBuffer(data.buffer() + amount);
                chunk.setUnsaved(true);
            });
        }
    }

    public static void releaseAccident(ServerLevel level, BlockPos center, double amount) {
        release(level, center, amount);
    }

    private static final class Candidate {
        private final long createdTick;
        private final Block original;
        private final boolean retaining;
        private double remainingRadiation;
        private boolean retainedByOpaqueDrop;

        private Candidate(long createdTick, Block original, double radiation, boolean retaining) {
            this.createdTick = createdTick;
            this.original = original;
            this.remainingRadiation = radiation;
            this.retaining = retaining;
        }
    }
}
