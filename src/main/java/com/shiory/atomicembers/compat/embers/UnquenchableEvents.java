package com.shiory.atomicembers.compat.embers;

import com.rekindled.embers.api.augment.AugmentUtil;
import com.rekindled.embers.api.capabilities.EmbersCapabilities;
import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.compat.CuriosRadiationCompat;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AtomicEmbers.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class UnquenchableEvents {
    private UnquenchableEvents() {}

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide
                || event.player.tickCount % 20 != 0
                || AtomicEmbersAugments.UNQUENCHABLE == null) return;
        event.player.getInventory().items.forEach(UnquenchableEvents::update);
        event.player.getInventory().offhand.forEach(UnquenchableEvents::update);
        event.player.getInventory().armor.forEach(UnquenchableEvents::update);
        CuriosRadiationCompat.forEach(event.player, UnquenchableEvents::update);
    }

    private static void update(ItemStack stack) {
        if (stack.isEmpty()) return;
        int level = AugmentUtil.getAugmentLevel(stack, AtomicEmbersAugments.UNQUENCHABLE);
        if (level <= 0) return;
        if (AugmentUtil.hasHeat(stack)) AugmentUtil.addHeat(stack, level);
        stack.getCapability(EmbersCapabilities.EMBER_CAPABILITY).ifPresent(capability -> {
            if (capability.getEmberCapacity() > 0.0D) capability.addAmount(level, true);
        });
    }
}
