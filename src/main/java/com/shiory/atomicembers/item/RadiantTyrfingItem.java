package com.shiory.atomicembers.item;

import com.rekindled.embers.datagen.EmbersSounds;
import com.rekindled.embers.item.TyrfingItem;
import com.rekindled.embers.particle.TyrfingParticleOptions;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.List;

public final class RadiantTyrfingItem extends TyrfingItem {
    public RadiantTyrfingItem(Tier tier, Properties properties) {
        super(tier, 3, -2.4F, properties);
    }

    @Override
    public void attack(LivingHurtEvent event, double armor) {
        var target = event.getEntity();
        if (!target.level().isClientSide) target.setHealth(Math.max(0.0F, target.getHealth() * 0.9F));
        target.playSound(EmbersSounds.TYRFING_HIT.get(), 1.0F, 1.0F);
        if (target.level() instanceof ServerLevel server) {
            server.sendParticles(TyrfingParticleOptions.TYRFING,
                    target.getX(), target.getY() + target.getBbHeight() / 2.0D, target.getZ(),
                    80, 0.1D, 0.1D, 0.1D, 0.0D);
        }
        event.setAmount(event.getAmount() / 4.0F * (4.0F + (float) armor));
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.atomicembers.radiant_tyrfing")
                .withStyle(ChatFormatting.GRAY));
    }
}
