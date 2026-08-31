package com.shiory.atomicembers.client;

import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.network.ClientRadiationState;
import com.shiory.atomicembers.registry.ModItems;
import com.shiory.atomicembers.radiation.GeigerCounterAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Locale;

@Mod.EventBusSubscriber(modid = AtomicEmbers.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT)
public final class RadiationHud {
    private RadiationHud() {
    }

    @SubscribeEvent
    public static void register(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("radiation", RadiationHud::render);
    }

    private static void render(ForgeGui gui, GuiGraphics graphics, float partialTick,
                               int width, int height) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.options.renderDebug
                || !GeigerCounterAccess.canMeasure(player)) return;

        ClientRadiationState.Snapshot state = ClientRadiationState.get();
        graphics.drawString(minecraft.font, String.format(Locale.ROOT,
                "Radiation: %.6f mrad/s", state.radiationRate()), 5, 5, 0xA8FF76, true);
        int targetY = 15;
        if (GeigerCounterAccess.canMeasureDose(player)) {
            graphics.drawString(minecraft.font, String.format(Locale.ROOT,
                    "Dose: %.1f / %.1f mrad", state.totalDose(), state.maximumDose()),
                    5, 15, 0xA8FF76, true);
            targetY = 25;
        }
        if (state.targetRate() > 0.0D) {
            graphics.drawString(minecraft.font, String.format(Locale.ROOT,
                    "Target: %.6f mrad/s", state.targetRate()), 5, targetY, 0xA8FF76, true);
        }
    }
}
