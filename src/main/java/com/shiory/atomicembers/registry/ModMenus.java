package com.shiory.atomicembers.registry;

import com.shiory.atomicembers.feature.amulet.RadiantAmuletMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.RegistryObject;

public final class ModMenus {
    public static final RegistryObject<MenuType<RadiantAmuletMenu>> RADIANT_AMULET =
            ModRegistries.MENU_TYPES.register("radiant_amulet", () ->
                    IForgeMenuType.create(RadiantAmuletMenu::fromBuffer));
    private ModMenus() {}
    public static void init() {}
}
