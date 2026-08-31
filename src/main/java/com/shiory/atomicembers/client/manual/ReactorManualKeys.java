package com.shiory.atomicembers.client.manual;

import com.mojang.blaze3d.platform.InputConstants;
import com.shiory.atomicembers.AtomicEmbers;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = AtomicEmbers.MOD_ID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ReactorManualKeys {
    public static final KeyMapping OPEN = new KeyMapping(
            "key.atomicembers.open_reactor_manual", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_S, "key.categories.atomicembers");

    private ReactorManualKeys() {}

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) { event.register(OPEN); }
}
