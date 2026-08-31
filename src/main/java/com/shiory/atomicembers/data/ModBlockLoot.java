package com.shiory.atomicembers.data;

import com.shiory.atomicembers.registry.ModBlocks;
import com.shiory.atomicembers.registry.ModItems;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Items;
import net.minecraft.advancements.critereon.EnchantmentPredicate;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.entries.AlternativesEntry;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.functions.ApplyExplosionDecay;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.List;
import java.util.ArrayList;
import java.util.Set;

public final class ModBlockLoot extends BlockLootSubProvider {
    public ModBlockLoot() {
        super(Set.of(), FeatureFlags.VANILLA_SET);
    }

    @Override
    protected void generate() {
        dropSelf(ModBlocks.URANIUM_BLOCK.get());
        dropSelf(ModBlocks.URANIUM_238_BLOCK.get());
        dropSelf(ModBlocks.URANIUM_SHEETMETAL.get());
        dropSelf(ModBlocks.URANIUM_238_SHEETMETAL.get());
        dropWhenSilkTouch(ModBlocks.URANIUM_GLASS.get());
        add(ModBlocks.URANIUM_ORE.get(), block ->
                createSilkTouchDispatchTable(block, uraniumDrops()));
        add(ModBlocks.GRANITE_QUARTZ_ORE.get(), block -> createOreDrop(block, Items.QUARTZ));
        dropSelf(ModBlocks.RTG.get());
        dropSelf(ModBlocks.CENTRIFUGE_CORE.get());
        dropSelf(ModBlocks.INVERTED_GEOLOGIC_SEPARATOR.get());
        dropSelf(ModBlocks.REACTOR_INPUT.get());
        dropSelf(ModBlocks.REACTOR_OUTPUT.get());
        add(ModBlocks.REACTOR_MEMBER.get(), block -> noDrop());
        dropSelf(ModBlocks.REACTOR_PUMP.get());
        ModBlocks.FALLBACK_HEAT_DIAL.ifPresent(entry -> dropSelf(entry.get()));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static LootPoolEntryContainer.Builder<?> uraniumDrops() {
        LootPoolEntryContainer.Builder<?>[] alternatives = new LootPoolEntryContainer.Builder[11];
        int index = 0;
        for (int fortune = 10; fortune >= 1; fortune--) {
            alternatives[index++] = uraniumDrop(fortune, 2 * (fortune + 1));
        }
        alternatives[index] = LootItem.lootTableItem(ModItems.URANINITE.get())
                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                .apply(ApplyExplosionDecay.explosionDecay());
        return AlternativesEntry.alternatives(alternatives);
    }

    private static LootItem.Builder<?> uraniumDrop(int fortune, int maximum) {
        return LootItem.lootTableItem(ModItems.URANINITE.get())
                .when(MatchTool.toolMatches(ItemPredicate.Builder.item().hasEnchantment(
                        new EnchantmentPredicate(Enchantments.BLOCK_FORTUNE,
                                MinMaxBounds.Ints.atLeast(fortune)))))
                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, maximum)))
                .apply(ApplyExplosionDecay.explosionDecay());
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        List<Block> blocks = new ArrayList<>(List.of(
                ModBlocks.URANIUM_BLOCK.get(),
                ModBlocks.URANIUM_238_BLOCK.get(),
                ModBlocks.URANIUM_SHEETMETAL.get(),
                ModBlocks.URANIUM_238_SHEETMETAL.get(),
                ModBlocks.URANIUM_GLASS.get(),
                ModBlocks.URANIUM_ORE.get(),
                ModBlocks.GRANITE_QUARTZ_ORE.get(),
                ModBlocks.RTG.get(),
                ModBlocks.CENTRIFUGE_CORE.get(),
                ModBlocks.INVERTED_GEOLOGIC_SEPARATOR.get(),
                ModBlocks.REACTOR_INPUT.get(), ModBlocks.REACTOR_OUTPUT.get(),
                ModBlocks.REACTOR_MEMBER.get(), ModBlocks.REACTOR_PUMP.get()));
        ModBlocks.FALLBACK_HEAT_DIAL.ifPresent(entry -> blocks.add(entry.get()));
        return blocks;
    }
}
