package com.shiory.atomicembers.feature.amulet;

import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.compat.CuriosRadiationCompat;
import com.shiory.atomicembers.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Comparator;
import java.util.List;

@Mod.EventBusSubscriber(modid = AtomicEmbers.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RadiantAmuletEffects {
    private static final List<RuneEffect> EFFECTS = List.of(
            new FlightRuneEffect(), new ReachRuneEffect(), new HealthRuneEffect(),
            new SaturationRuneEffect(), new TransmutationRuneEffect());
    private static final List<RuneEffect> PASSIVE_EFFECTS = EFFECTS.stream()
            .sorted(Comparator.comparingInt(RuneEffect::passivePriority)).toList();
    private static final List<RuneEffect> SCHEDULED_EFFECTS = EFFECTS.stream()
            .sorted(Comparator.comparingInt(RuneEffect::scheduledPriority)).toList();

    private RadiantAmuletEffects() {}

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide
                || !(event.player instanceof ServerPlayer player)) return;
        ItemStack amulet = equippedAmulet(player);
        if (amulet.isEmpty()) { EFFECTS.forEach(effect -> effect.remove(player)); return; }
        RuneContext context = new RuneContext(player, amulet, new RadiantAmuletInventory(amulet));
        context.refill();
        PASSIVE_EFFECTS.forEach(effect -> effect.updatePassive(context));
        SCHEDULED_EFFECTS.forEach(effect -> effect.scheduledTick(context));
    }

    @SubscribeEvent public static void attack(AttackEntityEvent event) {
        if (!event.getEntity().level().isClientSide && event.getEntity() instanceof ServerPlayer player)
            dispatchUse(player);
    }
    @SubscribeEvent public static void breakBlock(BlockEvent.BreakEvent event) {
        if (!event.getPlayer().level().isClientSide && event.getPlayer() instanceof ServerPlayer player)
            dispatchUse(player);
    }

    private static void dispatchUse(ServerPlayer player) {
        ItemStack amulet = equippedAmulet(player);
        if (amulet.isEmpty()) return;
        RuneContext context = new RuneContext(player, amulet, new RadiantAmuletInventory(amulet));
        EFFECTS.forEach(effect -> effect.onUse(context));
    }

    private static ItemStack equippedAmulet(ServerPlayer player) {
        ItemStack curios = CuriosRadiationCompat.find(player,
                stack -> stack.is(ModItems.RADIANT_AMULET.get()));
        if (!curios.isEmpty()) return curios;
        return player.getOffhandItem().is(ModItems.RADIANT_AMULET.get())
                ? player.getOffhandItem() : ItemStack.EMPTY;
    }
}
