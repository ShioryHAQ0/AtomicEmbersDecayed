package com.shiory.atomicembers.feature.amulet;

import com.shiory.atomicembers.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.UUID;

final class HealthRuneEffect implements RuneEffect {
    private static final UUID ID = UUID.fromString("9ee0be5c-f11d-4fde-9ebc-4b6db1393785");
    private static final String PERMANENT_TAG = "AtomicEmbersIdunnHealthPermanent";
    private static final String PENDING_TARGET_TAG = "AtomicEmbersIdunnHealthTarget";
    private static final String PENDING_TICKS_TAG = "AtomicEmbersIdunnHealthTicks";
    private static final int REMOVAL_DELAY = 100;
    private static final double HEALTH_PER_RUNE = 4.0D;

    @Override public int passivePriority() { return 20; }
    @Override public int scheduledPriority() { return 40; }
    @Override public void updatePassive(RuneContext context) {
        updateBonus(context.player(), context.count(ModItems.RUNE_IDUNNS_APPLE.get()) * HEALTH_PER_RUNE);
    }
    @Override public void scheduledTick(RuneContext context) {
        int count = context.count(ModItems.RUNE_IDUNNS_APPLE.get());
        if (count <= 0 || context.player().tickCount % 100 != 0) return;
        float missing = context.player().getMaxHealth() - context.player().getHealth();
        double bonus = count * HEALTH_PER_RUNE;
        if (missing < bonus && context.player().getHealth() >= context.player().getMaxHealth() * 0.5F) return;
        int heal = (int) Math.floor(Math.min(bonus, Math.min(missing, context.ember() / 20.0D)));
        if (heal > 0 && context.consume(heal * 20.0D)) context.player().heal(heal);
    }
    @Override public void remove(ServerPlayer player) {
        updateBonus(player, 0.0D);
    }

    private static void updateBonus(ServerPlayer player, double target) {
        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth == null) return;
        CompoundTag data = player.getPersistentData();
        AttributeModifier modifier = maxHealth.getModifier(ID);
        double current = modifier == null ? 0.0D : modifier.getAmount();

        // Upgrade the old transient modifier once, and keep future login health above 20.
        if (current > 0.0D && !data.getBoolean(PERMANENT_TAG)) {
            RuneAttributes.setPermanent(maxHealth, ID, current, true);
            data.putBoolean(PERMANENT_TAG, true);
        }

        if (target > current) {
            apply(player, maxHealth, data, target);
            clearPending(data);
            return;
        }
        if (target == current) {
            clearPending(data);
            return;
        }

        if (!data.contains(PENDING_TICKS_TAG)
                || data.getDouble(PENDING_TARGET_TAG) != target) {
            data.putDouble(PENDING_TARGET_TAG, target);
            data.putInt(PENDING_TICKS_TAG, REMOVAL_DELAY);
            return;
        }

        int remaining = data.getInt(PENDING_TICKS_TAG) - 1;
        if (remaining > 0) {
            data.putInt(PENDING_TICKS_TAG, remaining);
            return;
        }
        apply(player, maxHealth, data, target);
        clearPending(data);
        if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
    }

    private static void apply(ServerPlayer player, AttributeInstance maxHealth,
                              CompoundTag data, double amount) {
        RuneAttributes.setPermanent(maxHealth, ID, amount, false);
        if (amount > 0.0D) data.putBoolean(PERMANENT_TAG, true);
        else data.remove(PERMANENT_TAG);
    }

    private static void clearPending(CompoundTag data) {
        data.remove(PENDING_TARGET_TAG);
        data.remove(PENDING_TICKS_TAG);
    }
}
