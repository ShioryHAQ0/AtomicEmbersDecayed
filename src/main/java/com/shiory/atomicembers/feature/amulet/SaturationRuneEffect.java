package com.shiory.atomicembers.feature.amulet;

import com.shiory.atomicembers.registry.ModItems;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

final class SaturationRuneEffect implements RuneEffect {
    @Override public int scheduledPriority() { return 10; }
    @Override public void scheduledTick(RuneContext context) {
        int count = context.count(ModItems.RUNE_SIFS_SHEAF.get());
        if (count > 0 && context.player().tickCount % 600 == 0
                && context.player().getFoodData().getSaturationLevel() < 2.0F * count
                && context.consume(100.0D * count))
            context.player().addEffect(new MobEffectInstance(MobEffects.SATURATION, 600, count - 1));
    }
}
