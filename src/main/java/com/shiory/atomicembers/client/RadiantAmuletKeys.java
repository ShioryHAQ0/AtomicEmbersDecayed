package com.shiory.atomicembers.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.network.ModNetwork;
import com.shiory.atomicembers.network.OpenRadiantAmuletPacket;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

public final class RadiantAmuletKeys {
    public static final KeyMapping OPEN = new KeyMapping(
            "key.atomicembers.open_radiant_amulet", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V, "key.categories.atomicembers");
    private RadiantAmuletKeys() {}

    @Mod.EventBusSubscriber(modid = AtomicEmbers.MOD_ID, value = Dist.CLIENT,
            bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        @SubscribeEvent public static void register(RegisterKeyMappingsEvent event) { event.register(OPEN); }
    }

    @Mod.EventBusSubscriber(modid = AtomicEmbers.MOD_ID, value = Dist.CLIENT,
            bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class Input {
        @SubscribeEvent public static void key(InputEvent.Key event) {
            while (OPEN.consumeClick()) ModNetwork.CHANNEL.sendToServer(new OpenRadiantAmuletPacket());
        }
    }
}
