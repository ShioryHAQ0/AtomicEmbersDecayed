package com.shiory.atomicembers.radiation.item;

import com.shiory.atomicembers.radiation.capability.RadiationCapabilities;
import com.shiory.atomicembers.registry.ModEffects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class GoldenDaisyItem extends Item {
    private final double remainingDoseMultiplier;
    private final int wardDuration;
    private final int wardAmplifier;

    public GoldenDaisyItem(Properties properties, double remainingDoseMultiplier,
                           int wardDuration, int wardAmplifier) {
        super(properties);
        this.remainingDoseMultiplier = remainingDoseMultiplier;
        this.wardDuration = wardDuration;
        this.wardAmplifier = wardAmplifier;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide && entity instanceof ServerPlayer player) {
            player.getCapability(RadiationCapabilities.PLAYER).ifPresent(radiation ->
                    radiation.setTotalDose(radiation.totalDose() * remainingDoseMultiplier));
            player.addEffect(new MobEffectInstance(ModEffects.RADIATION_WARD.get(),
                    wardDuration, wardAmplifier));
        }
        return result;
    }

    protected String tooltipKey() {
        return "tooltip.atomicembers.golden_daisy";
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(tooltipKey()).withStyle(ChatFormatting.GRAY));
    }
}
