package com.shiory.atomicembers.feature.amulet;

import com.rekindled.embers.item.EmberStorageItem;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.ChatFormatting;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;
import java.util.List;

public final class RadiantAmuletItem extends EmberStorageItem {
    public static final double EMBER_CAPACITY = 12000.0D;

    public RadiantAmuletItem(Properties properties) {
        super(properties);
    }

    @Override public double getCapacity() { return EMBER_CAPACITY; }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.atomicembers.radiant_amulet.runes")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.atomicembers.radiant_amulet.open")
                .withStyle(ChatFormatting.GRAY));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide && player instanceof ServerPlayer server) {
            NetworkHooks.openScreen(server, new MenuProvider() {
                @Override public Component getDisplayName() {
                    return Component.translatable("item.atomicembers.radiant_amulet");
                }
                @Nullable @Override public AbstractContainerMenu createMenu(
                        int id, Inventory inventory, Player menuPlayer) {
                    return new RadiantAmuletMenu(id, inventory, hand);
                }
            }, buffer -> buffer.writeByte(hand == InteractionHand.MAIN_HAND
                    ? RadiantAmuletMenu.MAIN_HAND : RadiantAmuletMenu.OFF_HAND));
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
