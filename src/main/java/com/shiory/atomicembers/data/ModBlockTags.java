package com.shiory.atomicembers.data;

import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.registry.ModBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public final class ModBlockTags extends BlockTagsProvider {
    private static final TagKey<Block> URANIUM_SHEETMETALS = forge("sheetmetals/uranium");
    private static final TagKey<Block> URANIUM_238_SHEETMETALS = forge("sheetmetals/uranium_238");
    private static final TagKey<Block> URANIUM_ORES = forge("ores/uranium");
    private static final TagKey<Block> QUARTZ_ORES = forge("ores/quartz");
    private static final TagKey<Block> ORES_IN_GROUND_STONE = forge("ores_in_ground/stone");
    private static final TagKey<Block> ORE_RATES_SINGULAR = forge("ore_rates/singular");
    private static final TagKey<Block> INTERCHANGEABLE_URANIUM_BLOCKS =
            atomic("interchangeable/uranium_blocks");
    private static final TagKey<Block> INTERCHANGEABLE_URANIUM_SHEETMETALS =
            atomic("interchangeable/uranium_sheetmetals");
    private static final TagKey<Block> MECH_CORE_PROXYABLE = BlockTags.create(
            ResourceLocation.fromNamespaceAndPath("embers", "mech_core_proxyable"));
    public ModBlockTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
                        ExistingFileHelper files) {
        super(output, lookup, AtomicEmbers.MOD_ID, files);
    }

    @Override
    protected void addTags(HolderLookup.Provider lookup) {
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(
                ModBlocks.URANIUM_BLOCK.get(),
                ModBlocks.URANIUM_238_BLOCK.get(),
                ModBlocks.URANIUM_SHEETMETAL.get(),
                ModBlocks.URANIUM_238_SHEETMETAL.get(),
                ModBlocks.URANIUM_ORE.get(),
                ModBlocks.GRANITE_QUARTZ_ORE.get(),
                ModBlocks.CENTRIFUGE_CORE.get(),
                ModBlocks.INVERTED_GEOLOGIC_SEPARATOR.get(),
                ModBlocks.REACTOR_INPUT.get(), ModBlocks.REACTOR_OUTPUT.get(),
                ModBlocks.REACTOR_MEMBER.get(), ModBlocks.REACTOR_PUMP.get());
        ModBlocks.FALLBACK_HEAT_DIAL.ifPresent(block ->
                tag(BlockTags.MINEABLE_WITH_PICKAXE).add(block.get()));
        tag(BlockTags.NEEDS_IRON_TOOL).add(
                ModBlocks.URANIUM_BLOCK.get(),
                ModBlocks.URANIUM_238_BLOCK.get(),
                ModBlocks.URANIUM_SHEETMETAL.get(),
                ModBlocks.URANIUM_238_SHEETMETAL.get(),
                ModBlocks.URANIUM_ORE.get(),
                ModBlocks.GRANITE_QUARTZ_ORE.get(),
                ModBlocks.CENTRIFUGE_CORE.get(),
                ModBlocks.INVERTED_GEOLOGIC_SEPARATOR.get(),
                ModBlocks.REACTOR_INPUT.get(), ModBlocks.REACTOR_OUTPUT.get(),
                ModBlocks.REACTOR_MEMBER.get(), ModBlocks.REACTOR_PUMP.get());
        ModBlocks.FALLBACK_HEAT_DIAL.ifPresent(block ->
                tag(BlockTags.NEEDS_IRON_TOOL).add(block.get()));
        tag(BlockTags.BEACON_BASE_BLOCKS).add(
                ModBlocks.URANIUM_BLOCK.get(), ModBlocks.URANIUM_238_BLOCK.get());
        tag(Tags.Blocks.STORAGE_BLOCKS).add(
                ModBlocks.URANIUM_BLOCK.get(), ModBlocks.URANIUM_238_BLOCK.get());
        tag(Tags.Blocks.GLASS).add(ModBlocks.URANIUM_GLASS.get());
        tag(URANIUM_SHEETMETALS).add(ModBlocks.URANIUM_SHEETMETAL.get());
        tag(URANIUM_238_SHEETMETALS).add(ModBlocks.URANIUM_238_SHEETMETAL.get());
        tag(INTERCHANGEABLE_URANIUM_BLOCKS).add(
                ModBlocks.URANIUM_BLOCK.get(), ModBlocks.URANIUM_238_BLOCK.get());
        tag(INTERCHANGEABLE_URANIUM_SHEETMETALS).add(
                ModBlocks.URANIUM_SHEETMETAL.get(), ModBlocks.URANIUM_238_SHEETMETAL.get());
        tag(Tags.Blocks.ORES).add(ModBlocks.URANIUM_ORE.get(), ModBlocks.GRANITE_QUARTZ_ORE.get());
        tag(URANIUM_ORES).add(ModBlocks.URANIUM_ORE.get());
        tag(QUARTZ_ORES).add(ModBlocks.GRANITE_QUARTZ_ORE.get());
        tag(ORES_IN_GROUND_STONE).add(
                ModBlocks.URANIUM_ORE.get(), ModBlocks.GRANITE_QUARTZ_ORE.get());
        tag(ORE_RATES_SINGULAR).add(
                ModBlocks.URANIUM_ORE.get(), ModBlocks.GRANITE_QUARTZ_ORE.get());
        tag(MECH_CORE_PROXYABLE).add(
                ModBlocks.REACTOR_INPUT.get(), ModBlocks.REACTOR_OUTPUT.get());
    }

    private static TagKey<Block> forge(String path) {
        return BlockTags.create(ResourceLocation.fromNamespaceAndPath("forge", path));
    }

    private static TagKey<Block> atomic(String path) {
        return BlockTags.create(ResourceLocation.fromNamespaceAndPath(AtomicEmbers.MOD_ID, path));
    }
}
