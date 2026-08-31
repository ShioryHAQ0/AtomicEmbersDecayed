package com.shiory.atomicembers.feature.amulet;

import com.shiory.atomicembers.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.ForgeMod;

import java.util.UUID;

final class ReachRuneEffect implements RuneEffect {
    private static final UUID BLOCK_ID = UUID.fromString("cfa5cd36-1482-47d8-9a03-7241211a6b65");
    private static final UUID ENTITY_ID = UUID.fromString("90f92256-f570-4d60-a29a-2791ea39d93a");

    @Override public int passivePriority() { return 10; }
    @Override public void updatePassive(RuneContext context) {
        int count = context.count(ModItems.RUNE_TYCHOS_QUADRANT.get());
        double amount = count > 0 && context.ember() >= count ? count : 0.0D;
        RuneAttributes.set(context.player().getAttribute(ForgeMod.BLOCK_REACH.get()), BLOCK_ID, amount);
        RuneAttributes.set(context.player().getAttribute(ForgeMod.ENTITY_REACH.get()), ENTITY_ID, amount);
    }
    @Override public void onUse(RuneContext context) {
        int count = context.count(ModItems.RUNE_TYCHOS_QUADRANT.get());
        if (count > 0) context.consume(count);
    }
    @Override public void remove(ServerPlayer player) {
        RuneAttributes.set(player.getAttribute(ForgeMod.BLOCK_REACH.get()), BLOCK_ID, 0.0D);
        RuneAttributes.set(player.getAttribute(ForgeMod.ENTITY_REACH.get()), ENTITY_ID, 0.0D);
    }
}
