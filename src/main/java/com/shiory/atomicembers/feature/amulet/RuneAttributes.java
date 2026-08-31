package com.shiory.atomicembers.feature.amulet;

import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.util.UUID;

final class RuneAttributes {
    private RuneAttributes() {}

    static void set(AttributeInstance attribute, UUID id, double amount) {
        if (attribute == null) return;
        AttributeModifier old = attribute.getModifier(id);
        if (old != null && old.getAmount() == amount) return;
        if (old != null) attribute.removeModifier(old);
        if (amount != 0.0D) attribute.addTransientModifier(new AttributeModifier(
                id, "Atomic Embers radiant amulet", amount, AttributeModifier.Operation.ADDITION));
    }

    static void setPermanent(AttributeInstance attribute, UUID id, double amount, boolean force) {
        if (attribute == null) return;
        AttributeModifier old = attribute.getModifier(id);
        if (!force && old != null && old.getAmount() == amount) return;
        if (old != null) attribute.removeModifier(old);
        if (amount != 0.0D) attribute.addPermanentModifier(new AttributeModifier(
                id, "Atomic Embers radiant amulet", amount, AttributeModifier.Operation.ADDITION));
    }
}
