package com.shiory.atomicembers.registry;

import com.shiory.atomicembers.feature.rtg.block.RtgBlock;
import com.shiory.atomicembers.feature.centrifuge.block.CentrifugeCoreBlock;
import com.shiory.atomicembers.feature.separator.block.InvertedGeologicSeparatorBlock;
import com.shiory.atomicembers.feature.reactor.block.ReactorMemberBlock;
import com.shiory.atomicembers.feature.reactor.block.ReactorPortBlock;
import com.shiory.atomicembers.feature.reactor.block.ReactorPumpBlock;
import com.shiory.atomicembers.feature.reactor.block.FallbackHeatDialBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GlassBlock;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.RegistryObject;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.data.loading.DatagenModLoader;

import java.util.Optional;

public final class ModBlocks {
    public static final boolean FALLBACK_HEAT_DIAL_ENABLED = DatagenModLoader.isRunningDataGen()
            || !ModList.get().isLoaded("aetherworks");
    public static final Optional<RegistryObject<FallbackHeatDialBlock>> FALLBACK_HEAT_DIAL =
            FALLBACK_HEAT_DIAL_ENABLED ? Optional.of(ModRegistries.BLOCKS.register("heat_dial", () ->
                    new FallbackHeatDialBlock(machineProperties().noOcclusion()))) : Optional.empty();
    public static final RegistryObject<ReactorPortBlock> REACTOR_INPUT = ModRegistries.BLOCKS.register(
            "reactor_input", () -> new ReactorPortBlock(true, machineProperties().noOcclusion()));
    public static final RegistryObject<ReactorPortBlock> REACTOR_OUTPUT = ModRegistries.BLOCKS.register(
            "reactor_output", () -> new ReactorPortBlock(false, machineProperties().noOcclusion()));
    public static final RegistryObject<ReactorMemberBlock> REACTOR_MEMBER = ModRegistries.BLOCKS.register(
            "reactor_member", () -> new ReactorMemberBlock(machineProperties().noOcclusion()));
    public static final RegistryObject<ReactorPumpBlock> REACTOR_PUMP = ModRegistries.BLOCKS.register(
            "reactor_pump", () -> new ReactorPumpBlock(machineProperties().noOcclusion()));
    public static final RegistryObject<InvertedGeologicSeparatorBlock> INVERTED_GEOLOGIC_SEPARATOR =
            ModRegistries.BLOCKS.register("geo_separator_inverted", () ->
                    new InvertedGeologicSeparatorBlock(Block.Properties.of()
                            .mapColor(MapColor.COLOR_GRAY).strength(1.6F)
                            .sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistryObject<CentrifugeCoreBlock> CENTRIFUGE_CORE = ModRegistries.BLOCKS.register(
            "centrifuge_core", () -> new CentrifugeCoreBlock(Block.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(3.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()));
    public static final RegistryObject<RtgBlock> RTG = ModRegistries.BLOCKS.register(
            "rtg", () -> new RtgBlock(Block.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(3.0F, 10.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()));
    public static final RegistryObject<Block> URANIUM_BLOCK = metal("block_uranium");
    public static final RegistryObject<Block> URANIUM_238_BLOCK = metal("block_uranium_238");
    public static final RegistryObject<Block> URANIUM_SHEETMETAL = metal("sheetmetal_uranium");
    public static final RegistryObject<Block> URANIUM_238_SHEETMETAL = metal("sheetmetal_uranium_238");
    public static final RegistryObject<Block> URANIUM_GLASS = ModRegistries.BLOCKS.register(
            "glass_uranium",
            () -> new GlassBlock(Block.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GREEN)
                    .strength(0.3F)
                    .sound(SoundType.GLASS)
                    .lightLevel(state -> 5)
                    .noOcclusion()));
    public static final RegistryObject<Block> URANIUM_ORE = ModRegistries.BLOCKS.register(
            "ore_uranium", () -> new DropExperienceBlock(Block.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(1.9F, 16.0F)
                    .requiresCorrectToolForDrops(), UniformInt.of(3, 7)));
    public static final RegistryObject<Block> GRANITE_QUARTZ_ORE = ModRegistries.BLOCKS.register(
            "ore_quartz_granite", () -> new Block(Block.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(1.9F, 16.0F)
                    .requiresCorrectToolForDrops()));

    private ModBlocks() {
    }

    public static void init() {
        // Forces class initialization before the DeferredRegister is attached to the event bus.
    }

    private static RegistryObject<Block> metal(String id) {
        return ModRegistries.BLOCKS.register(id, () -> new Block(Block.Properties.of()
                .mapColor(MapColor.COLOR_BLACK)
                .strength(8.0F, 20.0F)
                .sound(SoundType.METAL)
                .requiresCorrectToolForDrops()));
    }

    private static Block.Properties machineProperties() {
        return Block.Properties.of().mapColor(MapColor.COLOR_ORANGE)
                .strength(3.0F, 10.0F).sound(SoundType.METAL).requiresCorrectToolForDrops();
    }
}
