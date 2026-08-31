package com.shiory.atomicembers.advancement;

import com.shiory.atomicembers.AtomicEmbers;
import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class ModAdvancementGrants {
    public static final ResourceLocation PHILOSOPHERS_REACTOR = AtomicEmbers.id("philosophers_reactor");
    public static final ResourceLocation METALLIC_TASTE = AtomicEmbers.id("metallic_taste");

    private ModAdvancementGrants() {}

    public static void grant(ServerPlayer player, ResourceLocation id) {
        Advancement advancement = player.server.getAdvancements().getAdvancement(id);
        if (advancement != null) player.getAdvancements().award(advancement, "done");
    }
}
