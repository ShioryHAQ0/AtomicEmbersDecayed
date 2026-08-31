package com.shiory.atomicembers.feature.amulet;

import com.shiory.atomicembers.registry.ModItems;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.ArrayList;
import java.util.Comparator;

final class TransmutationRuneEffect implements RuneEffect {
    @Override public int scheduledPriority() { return 30; }
    @Override public void scheduledTick(RuneContext context) {
        int count = context.count(ModItems.RUNE_ANDVARANAUT.get());
        if (count <= 0 || context.player().tickCount % 200 != 0) return;
        var bad = new ArrayList<MobEffectInstance>();
        for (MobEffectInstance effect : context.player().getActiveEffects())
            if (!effect.getEffect().isBeneficial()) bad.add(effect);
        bad.sort(Comparator.comparingInt(TransmutationRuneEffect::priorityOf)
                .thenComparing(e -> String.valueOf(net.minecraftforge.registries.ForgeRegistries.MOB_EFFECTS
                        .getKey(e.getEffect()))));
        for (MobEffectInstance effect : bad) {
            int level = Math.min(effect.getAmplifier() + 1, count);
            double cost = level * 100.0D;
            if (context.ember() < cost) continue;
            MobEffect target = converted(effect.getEffect());
            if (!context.player().removeEffect(effect.getEffect()) || !context.consume(cost)) continue;
            context.player().removeEffect(target);
            context.player().addEffect(new MobEffectInstance(target, effect.getDuration(), level - 1,
                    effect.isAmbient(), effect.isVisible()));
        }
    }
    private static int priorityOf(MobEffectInstance effect) {
        return effect.getEffect() == MobEffects.DIG_SLOWDOWN ? 0
                : effect.getEffect() == MobEffects.MOVEMENT_SLOWDOWN ? 1
                : effect.getEffect() == MobEffects.WEAKNESS ? 2 : 3;
    }
    private static MobEffect converted(MobEffect effect) {
        return effect == MobEffects.DIG_SLOWDOWN ? MobEffects.DIG_SPEED
                : effect == MobEffects.MOVEMENT_SLOWDOWN ? MobEffects.MOVEMENT_SPEED
                : effect == MobEffects.WEAKNESS ? MobEffects.DAMAGE_BOOST : MobEffects.DAMAGE_RESISTANCE;
    }
}
