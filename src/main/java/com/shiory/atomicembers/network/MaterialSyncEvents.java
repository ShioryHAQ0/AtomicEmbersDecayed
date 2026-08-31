package com.shiory.atomicembers.network;

import com.shiory.atomicembers.AtomicEmbers;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AtomicEmbers.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MaterialSyncEvents {
    private MaterialSyncEvents() {}

    @SubscribeEvent
    public static void datapackSync(OnDatapackSyncEvent event) {
        if (event.getPlayer() != null) {
            ModNetwork.sendMaterials(event.getPlayer());
        } else {
            event.getPlayerList().getPlayers().forEach(ModNetwork::sendMaterials);
        }
    }
}
