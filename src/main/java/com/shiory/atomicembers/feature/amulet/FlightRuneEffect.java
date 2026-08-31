package com.shiory.atomicembers.feature.amulet;

import com.shiory.atomicembers.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;

final class FlightRuneEffect implements RuneEffect {
    private static final String GRANTED_TAG = "AtomicEmbersRadiantAmuletFlight";
    @Override public int passivePriority() { return 0; }
    @Override public int scheduledPriority() { return 0; }
    @Override public void updatePassive(RuneContext context) {
        ServerPlayer player = context.player();
        if (player.isCreative() || player.isSpectator()) return;
        int count = context.count(ModItems.RUNE_BIFROST.get());
        if (count <= 0 || context.ember() < 100.0D / count) { remove(player); return; }
        if (!player.getAbilities().mayfly) {
            player.getAbilities().mayfly = true;
            player.getPersistentData().putBoolean(GRANTED_TAG, true);
            player.onUpdateAbilities();
        }
    }
    @Override public void scheduledTick(RuneContext context) {
        int count = context.count(ModItems.RUNE_BIFROST.get());
        if (count > 0 && context.player().tickCount % 100 == 0
                && context.player().getAbilities().flying
                && !context.consume(100.0D / count)) remove(context.player());
    }
    @Override public void remove(ServerPlayer player) {
        if (!player.getPersistentData().getBoolean(GRANTED_TAG)) return;
        player.getPersistentData().remove(GRANTED_TAG);
        if (!player.isCreative() && !player.isSpectator()) {
            player.getAbilities().flying = false;
            player.getAbilities().mayfly = false;
            player.onUpdateAbilities();
        }
    }
}
