package com.shiory.atomicembers.data;

import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.registry.ModItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.FrameType;
import net.minecraft.advancements.RequirementsStrategy;
import net.minecraft.advancements.critereon.ConsumeItemTrigger;
import net.minecraft.advancements.critereon.ImpossibleTrigger;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Consumer;

public final class ModAdvancements implements AdvancementSubProvider {
    private static final ResourceLocation BACKGROUND =
            new ResourceLocation("minecraft", "textures/block/stone.png");

    @Override
    public void generate(HolderLookup.Provider registries, Consumer<Advancement> output) {
        Advancement root = advancement(null, ModItems.RADIANT_GEM.get(), "root", FrameType.TASK,
                false, false)
                .addCriterion("entered_world", PlayerTrigger.TriggerInstance.tick())
                .save(output, AtomicEmbers.id("root").toString());

        Advancement uranium = advancement(root, ModItems.URANIUM_INGOT.get(), "same_as_diamond",
                FrameType.TASK, true, true)
                .addCriterion("has_uranium_ingot",
                        InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.URANIUM_INGOT.get()))
                .save(output, AtomicEmbers.id("same_as_diamond").toString());

        Advancement collector = advancement(root, ModItems.CENTRIFUGE_CORE.get(), "collector",
                FrameType.TASK, true, true)
                .addCriterion("has_centrifuge_core",
                        InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.CENTRIFUGE_CORE.get()))
                .save(output, AtomicEmbers.id("collector").toString());

        advancement(collector, ModItems.INVERTED_GEOLOGIC_SEPARATOR.get(), "collector_ii",
                FrameType.TASK, true, true)
                .addCriterion("has_inverted_geo_separator", InventoryChangeTrigger.TriggerInstance.hasItems(
                        ModItems.INVERTED_GEOLOGIC_SEPARATOR.get()))
                .save(output, AtomicEmbers.id("collector_ii").toString());

        Advancement reactor = advancement(uranium, ModItems.REACTOR_INPUT.get(), "philosophers_reactor",
                FrameType.GOAL, true, true)
                .addCriterion("done", new ImpossibleTrigger.TriggerInstance())
                .save(output, AtomicEmbers.id("philosophers_reactor").toString());

        advancement(root, ModItems.GEIGER_COUNTER.get(), "metallic_taste",
                FrameType.TASK, true, true)
                .addCriterion("done", new ImpossibleTrigger.TriggerInstance())
                .save(output, AtomicEmbers.id("metallic_taste").toString());

        advancement(root, ModItems.GOLDEN_DAISY.get(), "radiation_guard",
                FrameType.TASK, true, true)
                .addCriterion("golden_daisy",
                        ConsumeItemTrigger.TriggerInstance.usedItem(ModItems.GOLDEN_DAISY.get()))
                .addCriterion("enchanted_golden_daisy",
                        ConsumeItemTrigger.TriggerInstance.usedItem(ModItems.ENCHANTED_GOLDEN_DAISY.get()))
                .requirements(RequirementsStrategy.OR)
                .save(output, AtomicEmbers.id("radiation_guard").toString());

        Advancement trembling = advancement(reactor, ModItems.TRANSURANIUM_CRYSTAL.get(), "trembling",
                FrameType.TASK, true, true)
                .addCriterion("shard", InventoryChangeTrigger.TriggerInstance.hasItems(
                        ModItems.TRANSURANIUM_SHARD.get()))
                .addCriterion("crystal", InventoryChangeTrigger.TriggerInstance.hasItems(
                        ModItems.TRANSURANIUM_CRYSTAL.get()))
                .addCriterion("gem", InventoryChangeTrigger.TriggerInstance.hasItems(
                        ModItems.TRANSURANIUM_GEM.get()))
                .requirements(RequirementsStrategy.OR)
                .save(output, AtomicEmbers.id("trembling").toString());

        advancement(trembling, ModItems.RADIANT_AMULET.get(), "alchemys_final_work",
                FrameType.CHALLENGE, true, true)
                .addCriterion("has_radiant_amulet", InventoryChangeTrigger.TriggerInstance.hasItems(
                        ModItems.RADIANT_AMULET.get()))
                .save(output, AtomicEmbers.id("alchemys_final_work").toString());

        advancement(trembling, ModItems.DECAY_HEART.get(), "perpetual_energy",
                FrameType.GOAL, true, true)
                .addCriterion("has_decay_heart", InventoryChangeTrigger.TriggerInstance.hasItems(
                        ModItems.DECAY_HEART.get()))
                .save(output, AtomicEmbers.id("perpetual_energy").toString());
    }

    private static Advancement.Builder advancement(Advancement parent, net.minecraft.world.level.ItemLike icon,
                                                    String name, FrameType frame,
                                                    boolean toast, boolean announce) {
        Advancement.Builder builder = Advancement.Builder.advancement();
        if (parent != null) builder.parent(parent);
        return builder.display(icon,
                Component.translatable("advancement.atomicembers." + name + ".title"),
                Component.translatable("advancement.atomicembers." + name + ".description"),
                parent == null ? BACKGROUND : null, frame, toast, announce, false);
    }
}
