package com.shiory.atomicembers.material;

import com.shiory.atomicembers.AtomicEmbers;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AtomicEmbers.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MaterialReloadEvents {
    private MaterialReloadEvents() {}

    @SubscribeEvent
    public static void addReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new MaterialDataReloadListener());
    }
}
