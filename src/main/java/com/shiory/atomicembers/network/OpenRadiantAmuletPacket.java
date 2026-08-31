package com.shiory.atomicembers.network;

import com.shiory.atomicembers.compat.CuriosRadiationCompat;
import com.shiory.atomicembers.feature.amulet.RadiantAmuletMenu;
import com.shiory.atomicembers.registry.ModItems;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public record OpenRadiantAmuletPacket() {
    public static void encode(OpenRadiantAmuletPacket packet, FriendlyByteBuf buffer) {}
    public static OpenRadiantAmuletPacket decode(FriendlyByteBuf buffer) {
        return new OpenRadiantAmuletPacket();
    }
    public static void handle(OpenRadiantAmuletPacket packet, Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        context.get().enqueueWork(() -> {
            if (player == null || CuriosRadiationCompat.find(player,
                    stack -> stack.is(ModItems.RADIANT_AMULET.get())).isEmpty()) return;
            NetworkHooks.openScreen(player, new MenuProvider() {
                @Override public Component getDisplayName() {
                    return Component.translatable("item.atomicembers.radiant_amulet");
                }
                @Nullable @Override public AbstractContainerMenu createMenu(
                        int id, Inventory inventory, Player menuPlayer) {
                    return new RadiantAmuletMenu(id, inventory, RadiantAmuletMenu.CURIOS);
                }
            }, buffer -> buffer.writeByte(RadiantAmuletMenu.CURIOS));
        });
        context.get().setPacketHandled(true);
    }
}
