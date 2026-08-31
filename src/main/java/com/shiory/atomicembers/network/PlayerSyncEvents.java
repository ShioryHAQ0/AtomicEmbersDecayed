package com.shiory.atomicembers.network;

import com.shiory.atomicembers.AtomicEmbers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AtomicEmbers.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PlayerSyncEvents {
    public static final double DEFAULT_MAXIMUM_DOSE = 1000.0D;

    private PlayerSyncEvents() {
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) { sync(event); }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) { sync(event); }

    @SubscribeEvent
    public static void changedDimension(PlayerEvent.PlayerChangedDimensionEvent event) { sync(event); }

    private static void sync(PlayerEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ModNetwork.sendRadiation(player, 0.0D, DEFAULT_MAXIMUM_DOSE);
            ModNetwork.sendMaterials(player);
        }
    }
}
