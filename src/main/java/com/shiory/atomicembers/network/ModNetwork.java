package com.shiory.atomicembers.network;

import com.shiory.atomicembers.AtomicEmbers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String PROTOCOL = "2";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            AtomicEmbers.id("main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
    private static boolean registered;

    private ModNetwork() {
    }

    public static synchronized void register() {
        if (registered) return;
        int id = 0;
        CHANNEL.messageBuilder(PlayerRadiationSync.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PlayerRadiationSync::encode)
                .decoder(PlayerRadiationSync::decode)
                .consumerMainThread(PlayerRadiationSync::handle)
                .add();
        CHANNEL.messageBuilder(OpenRadiantAmuletPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(OpenRadiantAmuletPacket::encode)
                .decoder(OpenRadiantAmuletPacket::decode)
                .consumerMainThread(OpenRadiantAmuletPacket::handle)
                .add();
        CHANNEL.messageBuilder(MaterialSnapshotSync.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(MaterialSnapshotSync::encode)
                .decoder(MaterialSnapshotSync::decode)
                .consumerMainThread(MaterialSnapshotSync::handle)
                .add();
        registered = true;
    }

    public static void sendRadiation(ServerPlayer player, double targetRate, double maximumDose) {
        player.getCapability(com.shiory.atomicembers.radiation.capability.RadiationCapabilities.PLAYER)
                .ifPresent(data -> CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                        new PlayerRadiationSync(data.totalDose(), data.radiationRate(),
                                targetRate, maximumDose)));
    }

    public static void sendMaterials(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), MaterialSnapshotSync.create());
    }
}
