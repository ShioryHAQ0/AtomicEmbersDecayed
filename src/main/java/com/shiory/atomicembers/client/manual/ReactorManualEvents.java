package com.shiory.atomicembers.client.manual;

import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.registry.ModItems;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AtomicEmbers.MOD_ID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ReactorManualEvents {
    private static ItemStack tooltipStack = ItemStack.EMPTY;
    private static Screen tooltipScreen;

    private ReactorManualEvents() {}

    @SubscribeEvent
    public static void keyPressed(ScreenEvent.KeyPressed.Pre event) {
        if (!ReactorManualKeys.OPEN.matches(event.getKeyCode(), event.getScanCode())) return;
        ItemStack hovered = ItemStack.EMPTY;
        if (event.getScreen() instanceof AbstractContainerScreen<?> container) {
            Slot slot = container.getSlotUnderMouse();
            if (slot != null) hovered = slot.getItem();
            if (hovered.isEmpty()) hovered = container.getMenu().getCarried();
        }
        if (hovered.isEmpty() && tooltipScreen == event.getScreen()) hovered = tooltipStack;
        if (hovered.is(ModItems.REACTOR_INPUT.get())) {
            event.setCanceled(true);
            Minecraft.getInstance().setScreen(new ReactorManualScreen(event.getScreen()));
        } else if (hovered.is(ModItems.CENTRIFUGE_CORE.get())) {
            event.setCanceled(true);
            Minecraft.getInstance().setScreen(new CentrifugeManualScreen(event.getScreen()));
        }
    }

    @SubscribeEvent
    public static void renderedTooltip(RenderTooltipEvent.Pre event) {
        tooltipStack = event.getItemStack();
        tooltipScreen = Minecraft.getInstance().screen;
    }

    @SubscribeEvent
    public static void screenClosed(ScreenEvent.Closing event) {
        if (tooltipScreen != event.getScreen()) return;
        tooltipStack = ItemStack.EMPTY;
        tooltipScreen = null;
    }

    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent event) {
        if (event.getItemStack().is(ModItems.REACTOR_INPUT.get())) {
            event.getToolTip().add(Component.translatable("tooltip.atomicembers.reactor_input.role"));
            event.getToolTip().add(Component.translatable("tooltip.atomicembers.reactor_input.manual",
                    ReactorManualKeys.OPEN.getTranslatedKeyMessage()));
        } else if (event.getItemStack().is(ModItems.CENTRIFUGE_CORE.get())) {
            event.getToolTip().add(Component.translatable("tooltip.atomicembers.centrifuge_core.role"));
            event.getToolTip().add(Component.translatable("tooltip.atomicembers.centrifuge_core.manual",
                    ReactorManualKeys.OPEN.getTranslatedKeyMessage()));
        }
    }
}
