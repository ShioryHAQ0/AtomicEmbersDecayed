package com.shiory.atomicembers.feature.amulet;

import com.rekindled.embers.api.capabilities.EmbersCapabilities;
import com.rekindled.embers.api.power.IEmberCapability;
import com.rekindled.embers.util.EmberInventoryUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

record RuneContext(ServerPlayer player, ItemStack amulet, RadiantAmuletInventory inventory) {
    int count(Item rune) { return inventory.count(rune); }

    double ember() {
        IEmberCapability capability = capability();
        return capability == null ? 0.0D : capability.getEmber();
    }

    boolean consume(double amount) {
        IEmberCapability capability = capability();
        return capability != null && capability.getEmber() + 1.0E-9D >= amount
                && capability.removeAmount(amount, true) >= amount;
    }

    void refill() {
        IEmberCapability capability = capability();
        if (capability == null) return;
        double moved = Math.min(capability.getEmberCapacity() - capability.getEmber(),
                EmberInventoryUtil.getEmberTotal(player));
        if (moved > 0.0D) {
            EmberInventoryUtil.removeEmber(player, moved);
            capability.addAmount(moved, true);
        }
    }

    private IEmberCapability capability() {
        return amulet.getCapability(EmbersCapabilities.EMBER_CAPABILITY).orElse(null);
    }
}
