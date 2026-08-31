package com.shiory.atomicembers.registry;

import com.shiory.atomicembers.AtomicEmbers;
import com.rekindled.embers.util.EmbersTiers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.common.TierSortingRegistry;

import java.util.List;

public final class ModTiers {
    public static final TagKey<Block> NEEDS_URANIUM_TOOL = BlockTags.create(
            ResourceLocation.fromNamespaceAndPath(AtomicEmbers.MOD_ID, "needs_uranium_tool"));

    public static final Tier URANIUM = new ForgeTier(3, 181, 19.0F, 3.0F, 5,
            NEEDS_URANIUM_TOOL, () -> Ingredient.of(ModItems.URANIUM_INGOT.get()));
    public static final Tier URANIUM_238 = new ForgeTier(3, 181, 19.0F, 3.0F, 5,
            NEEDS_URANIUM_TOOL, () -> Ingredient.of(ModItems.URANIUM_238_INGOT.get()));
    public static final Tier RADIANT_TYRFING = new ForgeTier(2, 512, 7.5F, 8.0F, 24,
            com.rekindled.embers.datagen.EmbersBlockTags.NEEDS_TYRFING,
            () -> Ingredient.of(com.rekindled.embers.RegistryManager.ASH.get()));

    private ModTiers() {
    }

    public static void register() {
        TierSortingRegistry.registerTier(URANIUM,
                ResourceLocation.fromNamespaceAndPath(AtomicEmbers.MOD_ID, "uranium"),
                List.of(Tiers.DIAMOND), List.of(Tiers.NETHERITE));
        TierSortingRegistry.registerTier(URANIUM_238,
                ResourceLocation.fromNamespaceAndPath(AtomicEmbers.MOD_ID, "uranium_238"),
                List.of(Tiers.DIAMOND), List.of(Tiers.NETHERITE));
        TierSortingRegistry.registerTier(RADIANT_TYRFING,
                ResourceLocation.fromNamespaceAndPath(AtomicEmbers.MOD_ID, "radiant_tyrfing"),
                List.of(EmbersTiers.TYRFING), List.of(Tiers.DIAMOND));
    }
}
