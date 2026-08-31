package com.shiory.atomicembers.data;

import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public final class ModItemTags extends ItemTagsProvider {
    private static final TagKey<Item> URANIUM_INGOTS = forge("ingots/uranium");
    private static final TagKey<Item> URANIUM_238_INGOTS = forge("ingots/uranium_238");
    private static final TagKey<Item> URANIUM_NUGGETS = forge("nuggets/uranium");
    private static final TagKey<Item> URANIUM_238_NUGGETS = forge("nuggets/uranium_238");
    private static final TagKey<Item> URANIUM_PLATES = forge("plates/uranium");
    private static final TagKey<Item> URANIUM_238_PLATES = forge("plates/uranium_238");
    private static final TagKey<Item> PLATES = forge("plates");
    private static final TagKey<Item> RAW_MATERIALS = forge("raw_materials");
    private static final TagKey<Item> URANIUM_BLOCKS = forge("storage_blocks/uranium");
    private static final TagKey<Item> URANIUM_238_BLOCKS = forge("storage_blocks/uranium_238");
    private static final TagKey<Item> URANIUM_SHEETMETALS = forge("sheetmetals/uranium");
    private static final TagKey<Item> URANIUM_238_SHEETMETALS = forge("sheetmetals/uranium_238");
    private static final TagKey<Item> SHEETMETALS = forge("sheetmetals");
    private static final TagKey<Item> TRANSURANIUM_GEMS = forge("gems/transuranium");
    private static final TagKey<Item> RADIANT_GEMS = forge("gems/radiant");
    private static final TagKey<Item> URANIUM_ORES = forge("ores/uranium");
    private static final TagKey<Item> QUARTZ_ORES = forge("ores/quartz");
    private static final TagKey<Item> CURIOS_CHARM = ItemTags.create(
            ResourceLocation.fromNamespaceAndPath("curios", "charm"));
    private static final TagKey<Item> CURIOS_NECKLACE = ItemTags.create(
            ResourceLocation.fromNamespaceAndPath("curios", "necklace"));
    private static final TagKey<Item> EMBERS_ASPECTUS = embers("aspectus");
    private static final TagKey<Item> EMBERS_URANIUM_ASPECTUS = embers("aspectus/uranium");
    private static final TagKey<Item> EMBERS_AUGMENTABLES = embers("augmentables");
    private static final TagKey<Item> EMBERS_AUGMENTABLE_TOOLS = embers("augmentables/tools");
    private static final TagKey<Item> INTERCHANGEABLE_URANIUM_INGOTS =
            atomic("interchangeable/uranium_ingots");
    private static final TagKey<Item> INTERCHANGEABLE_URANIUM_NUGGETS =
            atomic("interchangeable/uranium_nuggets");
    private static final TagKey<Item> INTERCHANGEABLE_URANIUM_PLATES =
            atomic("interchangeable/uranium_plates");
    private static final TagKey<Item> INTERCHANGEABLE_URANIUM_BLOCKS =
            atomic("interchangeable/uranium_blocks");
    private static final TagKey<Item> INTERCHANGEABLE_URANIUM_SHEETMETALS =
            atomic("interchangeable/uranium_sheetmetals");
    private static final TagKey<Item> ORES_IN_GROUND_STONE = forge("ores_in_ground/stone");
    private static final TagKey<Item> ORE_RATES_SINGULAR = forge("ore_rates/singular");

    public ModItemTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
                       CompletableFuture<TagLookup<Block>> blockTags, ExistingFileHelper files) {
        super(output, lookup, blockTags, AtomicEmbers.MOD_ID, files);
    }

    @Override
    protected void addTags(HolderLookup.Provider lookup) {
        tag(ItemTags.PICKAXES).add(ModItems.URANIUM_PICKAXE.get(), ModItems.URANIUM_238_PICKAXE.get());
        tag(ItemTags.AXES).add(ModItems.URANIUM_AXE.get(), ModItems.URANIUM_238_AXE.get());
        tag(ItemTags.SWORDS).add(ModItems.URANIUM_SWORD.get(), ModItems.URANIUM_238_SWORD.get());
        tag(ItemTags.SWORDS).add(ModItems.RADIANT_TYRFING.get());
        tag(ItemTags.HOES).add(ModItems.URANIUM_HOE.get(), ModItems.URANIUM_238_HOE.get());
        tag(ItemTags.SHOVELS).add(ModItems.URANIUM_SHOVEL.get(), ModItems.URANIUM_238_SHOVEL.get());
        tag(Tags.Items.INGOTS).add(ModItems.URANIUM_INGOT.get(), ModItems.URANIUM_238_INGOT.get());
        tag(URANIUM_INGOTS).add(ModItems.URANIUM_INGOT.get());
        tag(URANIUM_238_INGOTS).add(ModItems.URANIUM_238_INGOT.get());
        tag(Tags.Items.NUGGETS).add(ModItems.URANIUM_NUGGET.get(), ModItems.URANIUM_238_NUGGET.get());
        tag(URANIUM_NUGGETS).add(ModItems.URANIUM_NUGGET.get());
        tag(URANIUM_238_NUGGETS).add(ModItems.URANIUM_238_NUGGET.get());
        tag(URANIUM_PLATES).add(ModItems.URANIUM_PLATE.get());
        tag(URANIUM_238_PLATES).add(ModItems.URANIUM_238_PLATE.get());
        tag(PLATES).add(ModItems.URANIUM_PLATE.get(), ModItems.URANIUM_238_PLATE.get());
        tag(RAW_MATERIALS).add(ModItems.URANINITE.get());
        tag(URANIUM_BLOCKS).add(ModItems.URANIUM_BLOCK.get());
        tag(URANIUM_238_BLOCKS).add(ModItems.URANIUM_238_BLOCK.get());
        tag(Tags.Items.STORAGE_BLOCKS).add(
                ModItems.URANIUM_BLOCK.get(), ModItems.URANIUM_238_BLOCK.get());
        tag(URANIUM_SHEETMETALS).add(ModItems.URANIUM_SHEETMETAL.get());
        tag(URANIUM_238_SHEETMETALS).add(ModItems.URANIUM_238_SHEETMETAL.get());
        tag(SHEETMETALS).add(
                ModItems.URANIUM_SHEETMETAL.get(), ModItems.URANIUM_238_SHEETMETAL.get());
        tag(INTERCHANGEABLE_URANIUM_INGOTS).addTag(URANIUM_INGOTS).addTag(URANIUM_238_INGOTS);
        tag(INTERCHANGEABLE_URANIUM_NUGGETS).addTag(URANIUM_NUGGETS).addTag(URANIUM_238_NUGGETS);
        tag(INTERCHANGEABLE_URANIUM_PLATES).addTag(URANIUM_PLATES).addTag(URANIUM_238_PLATES);
        tag(INTERCHANGEABLE_URANIUM_BLOCKS).addTag(URANIUM_BLOCKS).addTag(URANIUM_238_BLOCKS);
        tag(INTERCHANGEABLE_URANIUM_SHEETMETALS)
                .addTag(URANIUM_SHEETMETALS).addTag(URANIUM_238_SHEETMETALS);
        tag(Tags.Items.GEMS).add(ModItems.TRANSURANIUM_GEM.get(), ModItems.RADIANT_GEM.get());
        tag(TRANSURANIUM_GEMS).add(ModItems.TRANSURANIUM_GEM.get());
        tag(RADIANT_GEMS).add(ModItems.RADIANT_GEM.get());
        tag(Tags.Items.ORES).add(ModItems.URANIUM_ORE.get(), ModItems.GRANITE_QUARTZ_ORE.get());
        tag(URANIUM_ORES).add(ModItems.URANIUM_ORE.get());
        tag(QUARTZ_ORES).add(ModItems.GRANITE_QUARTZ_ORE.get());
        tag(ORES_IN_GROUND_STONE).add(
                ModItems.URANIUM_ORE.get(), ModItems.GRANITE_QUARTZ_ORE.get());
        tag(ORE_RATES_SINGULAR).add(ModItems.URANIUM_ORE.get(), ModItems.GRANITE_QUARTZ_ORE.get());
        tag(Tags.Items.GLASS).add(ModItems.URANIUM_GLASS.get());
        tag(CURIOS_CHARM).add(
                ModItems.GEIGER_COUNTER.get(), ModItems.ENCHANTED_GEIGER_COUNTER.get());
        tag(CURIOS_NECKLACE).add(ModItems.RADIANT_AMULET.get());
        tag(EMBERS_AUGMENTABLE_TOOLS).add(ModItems.RADIANT_TYRFING.get());
        tag(EMBERS_AUGMENTABLES).add(
                ModItems.RADIANT_TYRFING.get(), ModItems.RADIANT_AMULET.get());
        tag(EMBERS_URANIUM_ASPECTUS).add(ModItems.URANIUM_ASPECTUS.get());
        tag(EMBERS_ASPECTUS).addTag(EMBERS_URANIUM_ASPECTUS);
    }

    private static TagKey<Item> forge(String path) {
        return ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", path));
    }

    private static TagKey<Item> embers(String path) {
        return ItemTags.create(ResourceLocation.fromNamespaceAndPath("embers", path));
    }

    private static TagKey<Item> atomic(String path) {
        return ItemTags.create(ResourceLocation.fromNamespaceAndPath(AtomicEmbers.MOD_ID, path));
    }
}
