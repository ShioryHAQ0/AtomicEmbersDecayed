package com.shiory.atomicembers.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record PlayerRadiationSync(double totalDose, double radiationRate,
                                  double targetRate, double maximumDose) {
    static void encode(PlayerRadiationSync message, FriendlyByteBuf buffer) {
        buffer.writeDouble(message.totalDose);
        buffer.writeDouble(message.radiationRate);
        buffer.writeDouble(message.targetRate);
        buffer.writeDouble(message.maximumDose);
    }

    static PlayerRadiationSync decode(FriendlyByteBuf buffer) {
        return new PlayerRadiationSync(buffer.readDouble(), buffer.readDouble(),
                buffer.readDouble(), buffer.readDouble());
    }

    static void handle(PlayerRadiationSync message, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> ClientRadiationState.accept(message));
        ctx.setPacketHandled(true);
    }
}
