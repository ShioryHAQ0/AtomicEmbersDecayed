package com.shiory.atomicembers.feature.amulet;

import com.shiory.atomicembers.registry.ModItems;
import com.shiory.atomicembers.registry.ModMenus;
import com.shiory.atomicembers.compat.CuriosRadiationCompat;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public final class RadiantAmuletMenu extends AbstractContainerMenu {
    private static final int RUNE_SLOTS = RadiantAmuletInventory.SIZE;
    private final Inventory playerInventory;
    public static final int MAIN_HAND = 0, OFF_HAND = 1, CURIOS = 2;
    private final int source;
    private final RadiantAmuletInventory runes;

    public RadiantAmuletMenu(int id, Inventory inventory, InteractionHand hand) {
        this(id, inventory, hand == InteractionHand.MAIN_HAND ? MAIN_HAND : OFF_HAND);
    }

    public RadiantAmuletMenu(int id, Inventory inventory, int source) {
        super(ModMenus.RADIANT_AMULET.get(), id);
        this.playerInventory = inventory;
        this.source = source;
        this.runes = new RadiantAmuletInventory(amulet(inventory.player));
        for (int i = 0; i < RUNE_SLOTS; i++) addSlot(new SlotItemHandler(runes, i, 62 + i * 18, 17));
        for (int row = 0; row < 3; row++) for (int column = 0; column < 9; column++)
            addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 50 + row * 18));
        for (int column = 0; column < 9; column++)
            addSlot(new Slot(inventory, column, 8 + column * 18, 108));
    }

    public static RadiantAmuletMenu fromBuffer(int id, Inventory inventory, FriendlyByteBuf buffer) {
        return new RadiantAmuletMenu(id, inventory, buffer.readByte());
    }

    @Override public boolean stillValid(Player player) {
        return amulet(player).is(ModItems.RADIANT_AMULET.get());
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (source == MAIN_HAND && slotId == RUNE_SLOTS + 27
                + playerInventory.selected) return;
        super.clicked(slotId, button, clickType, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack source = slot.getItem();
        ItemStack copy = source.copy();
        if (index < RUNE_SLOTS) {
            if (!moveItemStackTo(source, RUNE_SLOTS, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(source, 0, RUNE_SLOTS, false)) return ItemStack.EMPTY;
        if (source.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        return copy;
    }

    private ItemStack amulet(Player player) {
        if (source == MAIN_HAND) return player.getMainHandItem();
        if (source == OFF_HAND) return player.getOffhandItem();
        return CuriosRadiationCompat.find(player, stack -> stack.is(ModItems.RADIANT_AMULET.get()));
    }
}
