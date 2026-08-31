package com.shiory.atomicembers.client;

import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.config.RadiationConfig;
import com.shiory.atomicembers.radiation.RadiationItemRegistry;
import com.shiory.atomicembers.registry.ModItems;
import com.shiory.atomicembers.radiation.GeigerCounterAccess;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AtomicEmbers.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE,
        value = Dist.CLIENT)
public final class RadiationTooltipEvents {
    private RadiationTooltipEvents() {
    }

    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent event) {
        Player player = event.getEntity();
        if (player == null || !RadiationConfig.VALUES.enabled.get()
                || !RadiationConfig.VALUES.itemRadiation.get()
                || !GeigerCounterAccess.canMeasure(player)) return;
        double perItem = RadiationItemRegistry.radiationPerItem(event.getItemStack())
                * RadiationConfig.VALUES.itemMultiplier.get();
        if (perItem <= 0.0D) return;
        ChatFormatting color = perItem > RadiationConfig.VALUES.itemWarningThreshold.get()
                ? ChatFormatting.RED : ChatFormatting.GRAY;
        event.getToolTip().add(Component.translatable("tooltip.atomicembers.item_radiation",
                String.format(java.util.Locale.ROOT, "%.6f", perItem)).withStyle(color));
        double stack = perItem * event.getItemStack().getCount();
        event.getToolTip().add(Component.translatable("tooltip.atomicembers.stack_radiation",
                String.format(java.util.Locale.ROOT, "%.6f", stack)).withStyle(
                stack > RadiationConfig.VALUES.itemWarningThreshold.get()
                        ? ChatFormatting.RED : ChatFormatting.GRAY));
    }
}
