package com.shiory.atomicembers.feature.reactor;

import com.shiory.atomicembers.logic.pump.PumpLeaseMath;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public final class ReactorPumpTracker {
    private final Map<BlockPos, Long> leases = new HashMap<>();
    private final Set<BlockPos> contributing = new HashSet<>();
    private long nextPruneTick;

    public void renew(ServerLevel level, BlockPos pump) {
        prune(level);
        leases.put(pump.immutable(), PumpLeaseMath.renewedUntil(
                level.getGameTime(), PumpLeaseMath.LEGACY_LEASE_TICKS));
    }

    public void prune(ServerLevel level) {
        long now = level.getGameTime();
        if (now < nextPruneTick) return;
        nextPruneTick = PumpLeaseMath.nextPruneTick(now, PumpLeaseMath.LEGACY_PRUNE_INTERVAL_TICKS);
        Iterator<Map.Entry<BlockPos, Long>> iterator = leases.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            if (PumpLeaseMath.isExpired(entry.getValue(), now) || !level.hasChunkAt(entry.getKey())) {
                contributing.remove(entry.getKey());
                iterator.remove();
            }
        }
    }

    public int requestedFlow(ServerLevel level, int perPump) {
        prune(level);
        return PumpLeaseMath.requestedFlow(leases.size(), perPump);
    }

    public void assignContributors(int flow, int perPump) {
        contributing.clear();
        int count = PumpLeaseMath.requiredPumps(flow, perPump);
        ArrayList<BlockPos> ordered = new ArrayList<>(leases.keySet());
        ordered.sort(Comparator.comparingLong(BlockPos::asLong));
        for (int i = 0; i < count && i < ordered.size(); i++) contributing.add(ordered.get(i));
    }

    public boolean isContributing(BlockPos pump) { return contributing.contains(pump); }
    public ArrayList<BlockPos> registeredPumps() { return new ArrayList<>(leases.keySet()); }
    public void remove(BlockPos pump) { leases.remove(pump); contributing.remove(pump); }
    public void clearContributors() { contributing.clear(); }
}
