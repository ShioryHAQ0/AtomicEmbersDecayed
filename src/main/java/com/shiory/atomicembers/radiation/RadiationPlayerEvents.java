package com.shiory.atomicembers.radiation;

import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.config.RadiationConfig;
import com.shiory.atomicembers.network.ModNetwork;
import com.shiory.atomicembers.radiation.capability.RadiationCapabilities;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import com.shiory.atomicembers.advancement.ModAdvancementGrants;

@Mod.EventBusSubscriber(modid = AtomicEmbers.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RadiationPlayerEvents {
    private static final int UPDATE_TICKS = 20;

    private RadiationPlayerEvents() {
    }

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START || event.player.level().isClientSide
                || !(event.player instanceof ServerPlayer player)
                || !RadiationConfig.VALUES.enabled.get()
                || Math.floorMod(player.level().getGameTime() + player.getUUID().hashCode(),
                UPDATE_TICKS) != 0L) return;

        LevelChunk chunk = player.serverLevel().getChunkAt(player.blockPosition());
        double chunkRate = chunk.getCapability(RadiationCapabilities.CHUNK)
                .map(data -> data.level()).orElse(0.0D);
        double itemRate = RadiationItemRegistry.carriedRadiation(player);
        double rate = chunkRate + itemRate;
        double target = RadiationTargetScanner.targetRadiation(player);
        double receivedRate = rate * RadiationProtection.wardMultiplier(player);

        player.getCapability(RadiationCapabilities.PLAYER).ifPresent(data -> {
            data.setRadiationRate(rate);
            if (!player.isCreative() && !player.isSpectator()) {
                double dose = data.totalDose()
                        * (1.0D - RadiationConfig.VALUES.doseDecayRate.get());
                dose += receivedRate * RadiationConfig.VALUES.exposureMultiplier.get();
                double maximumDose = RadiationConfig.VALUES.maximumDose.get();
                double fatalDose = maximumDose * RadiationConfig.VALUES.fatalDoseMultiplier.get();
                dose = Math.min(fatalDose, dose);
                data.setTotalDose(dose);
                applyEffects(player, dose / maximumDose);
                if (dose >= maximumDose * 0.40D) {
                    ModAdvancementGrants.grant(player, ModAdvancementGrants.METALLIC_TASTE);
                }
                if (receivedRate > RadiationConfig.VALUES.ignitionRadiation.get())
                    player.setSecondsOnFire(2);
                if (RadiationConfig.VALUES.fatalRadiation.get()
                        && dose >= fatalDose) {
                    var holder = player.serverLevel().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                            .getHolderOrThrow(RadiationDamageTypes.RADIATION);
                    player.hurt(new net.minecraft.world.damagesource.DamageSource(holder), Float.MAX_VALUE);
                }
            }
            ModNetwork.sendRadiation(player, target, RadiationConfig.VALUES.maximumDose.get());
        });
    }

    private static void applyEffects(ServerPlayer player, double fraction) {
        int duration = 30;
        if (fraction >= 0.90D) {
            add(player, MobEffects.WEAKNESS, duration, 2); add(player, MobEffects.DIG_SLOWDOWN, duration, 2);
            add(player, MobEffects.HUNGER, duration, 1); add(player, MobEffects.POISON, duration, 0);
            add(player, MobEffects.WITHER, duration, 0);
        } else if (fraction >= 0.80D) {
            add(player, MobEffects.WEAKNESS, duration, 1); add(player, MobEffects.DIG_SLOWDOWN, duration, 1);
            add(player, MobEffects.HUNGER, duration, 0); add(player, MobEffects.POISON, duration, 0);
        } else if (fraction >= 0.70D) {
            add(player, MobEffects.WEAKNESS, duration, 1); add(player, MobEffects.DIG_SLOWDOWN, duration, 0);
            add(player, MobEffects.HUNGER, duration, 0);
        } else if (fraction >= 0.55D) {
            add(player, MobEffects.WEAKNESS, duration, 0); add(player, MobEffects.DIG_SLOWDOWN, duration, 0);
        } else if (fraction >= 0.40D) add(player, MobEffects.WEAKNESS, duration, 0);
    }

    private static void add(ServerPlayer player, net.minecraft.world.effect.MobEffect effect,
                            int duration, int amplifier) {
        player.addEffect(new MobEffectInstance(effect, duration, amplifier, true, true));
    }
}
