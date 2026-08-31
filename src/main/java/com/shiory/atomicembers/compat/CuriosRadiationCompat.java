package com.shiory.atomicembers.compat;

import com.shiory.atomicembers.radiation.RadiationItemRegistry;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

import java.util.function.Predicate;
import java.util.function.Consumer;

public final class CuriosRadiationCompat {
    private CuriosRadiationCompat() {
    }

    public static boolean contains(LivingEntity entity, Predicate<ItemStack> predicate) {
        if (!ModList.get().isLoaded("curios")) return false;
        return CuriosApi.getCuriosInventory(entity).map(inventory -> {
            for (ICurioStacksHandler handler : inventory.getCurios().values())
                for (int slot = 0; slot < handler.getStacks().getSlots(); slot++)
                    if (predicate.test(handler.getStacks().getStackInSlot(slot))) return true;
            return false;
        }).orElse(false);
    }

    public static double carriedRadiation(LivingEntity entity) {
        if (!ModList.get().isLoaded("curios")) return 0.0D;
        return CuriosApi.getCuriosInventory(entity).map(inventory -> {
            double total = 0.0D;
            for (ICurioStacksHandler handler : inventory.getCurios().values())
                for (int slot = 0; slot < handler.getStacks().getSlots(); slot++)
                    total += RadiationItemRegistry.stackRadiation(
                            handler.getStacks().getStackInSlot(slot));
            return total;
        }).orElse(0.0D);
    }

    public static ItemStack find(LivingEntity entity, Predicate<ItemStack> predicate) {
        if (!ModList.get().isLoaded("curios")) return ItemStack.EMPTY;
        return CuriosApi.getCuriosInventory(entity).map(inventory -> {
            for (ICurioStacksHandler handler : inventory.getCurios().values())
                for (int slot = 0; slot < handler.getStacks().getSlots(); slot++) {
                    ItemStack stack = handler.getStacks().getStackInSlot(slot);
                    if (predicate.test(stack)) return stack;
                }
            return ItemStack.EMPTY;
        }).orElse(ItemStack.EMPTY);
    }

    public static void forEach(LivingEntity entity, Consumer<ItemStack> consumer) {
        if (!ModList.get().isLoaded("curios")) return;
        CuriosApi.getCuriosInventory(entity).ifPresent(inventory -> {
            for (ICurioStacksHandler handler : inventory.getCurios().values())
                for (int slot = 0; slot < handler.getStacks().getSlots(); slot++)
                    consumer.accept(handler.getStacks().getStackInSlot(slot));
        });
    }
}
