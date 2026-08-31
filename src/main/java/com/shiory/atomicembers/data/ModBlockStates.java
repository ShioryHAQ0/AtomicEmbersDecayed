package com.shiory.atomicembers.data;

import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.registry.ModBlocks;
import com.shiory.atomicembers.registry.ModFluids;
import net.minecraft.data.PackOutput;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraftforge.client.model.generators.ConfiguredModel;
import net.minecraftforge.client.model.generators.ModelFile;

public final class ModBlockStates extends BlockStateProvider {
    public ModBlockStates(PackOutput output, ExistingFileHelper files) {
        super(output, AtomicEmbers.MOD_ID, files);
    }

    @Override
    protected void registerStatesAndModels() {
        cube(ModBlocks.URANIUM_BLOCK.get(), "block_uranium");
        cube(ModBlocks.URANIUM_238_BLOCK.get(), "block_uranium");
        cube(ModBlocks.URANIUM_SHEETMETAL.get(), "sheetmetal_uranium");
        cube(ModBlocks.URANIUM_238_SHEETMETAL.get(), "sheetmetal_uranium_238");
        simpleBlock(ModBlocks.URANIUM_GLASS.get(),
                models().getExistingFile(mcLoc("block/lime_stained_glass")));
        simpleBlockItem(ModBlocks.URANIUM_GLASS.get(),
                models().getExistingFile(mcLoc("block/lime_stained_glass")));
        cube(ModBlocks.URANIUM_ORE.get(), "ore_uranium");
        cube(ModBlocks.GRANITE_QUARTZ_ORE.get(), "ore_quartz_granite");
        getVariantBuilder(ModBlocks.RTG.get())
                .partialState().with(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER)
                .modelForState().modelFile(models().getExistingFile(modLoc("block/rtg_bottom"))).addModel()
                .partialState().with(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER)
                .modelForState().modelFile(models().getExistingFile(modLoc("block/rtg_top"))).addModel();
        simpleBlock(ModBlocks.CENTRIFUGE_CORE.get(),
                models().getExistingFile(modLoc("block/centrifuge_core")));
        getVariantBuilder(ModBlocks.INVERTED_GEOLOGIC_SEPARATOR.get()).forAllStates(state -> {
            int y = switch (state.getValue(BlockStateProperties.HORIZONTAL_FACING)) {
                case SOUTH -> 180;
                case WEST -> 270;
                case EAST -> 90;
                default -> 0;
            };
            return ConfiguredModel.builder()
                    .modelFile(models().getExistingFile(modLoc("block/geo_separator_inverted")))
                    // X flips the separator upside down; the extra half-turn preserves its front.
                    .rotationX(180).rotationY((y + 180) % 360).build();
        });
        ModelFile invisibleReactorPart = models().getBuilder("reactor_member_formed");
        getVariantBuilder(ModBlocks.REACTOR_INPUT.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(com.shiory.atomicembers.feature.reactor.block.ReactorPortBlock.FORMED)
                        ? invisibleReactorPart : models().getExistingFile(modLoc("block/old_mech_core"))).build());
        getVariantBuilder(ModBlocks.REACTOR_OUTPUT.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(com.shiory.atomicembers.feature.reactor.block.ReactorPortBlock.FORMED)
                        ? invisibleReactorPart : models().getExistingFile(modLoc("block/old_mech_core"))).build());
        simpleBlock(ModBlocks.REACTOR_MEMBER.get(), invisibleReactorPart);
        getVariantBuilder(ModBlocks.REACTOR_PUMP.get()).forAllStates(state -> {
            var facing = state.getValue(BlockStateProperties.FACING);
            int x = switch (facing) {
                case DOWN -> 180;
                case NORTH, SOUTH, WEST, EAST -> 90;
                default -> 0;
            };
            int y = switch (facing) {
                case SOUTH -> 180;
                case WEST -> 270;
                case EAST -> 90;
                default -> 0;
            };
            return ConfiguredModel.builder().modelFile(externalModel("block/catalytic_plug"))
                    .rotationX(x).rotationY(y).build();
        });
        ModBlocks.FALLBACK_HEAT_DIAL.ifPresent(entry -> {
            ModelFile model = models().getBuilder("heat_dial").parent(externalModel("block/dial"))
                    .texture("dial", net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                            "embers", "block/ember_dial"))
                    .texture("particle", net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                            "embers", "block/ember_dial"));
            directionalBlock(entry.get(), model);
        });
        for (ModFluids.FluidFamily fluid : ModFluids.ALL) {
            simpleBlock(fluid.block().get(), models().getBuilder(fluid.id())
                    .texture("particle", modLoc("block/" + fluidTexture(fluid.id()) + "_still")));
        }
    }

    private ModelFile externalModel(String path) {
        return new ModelFile.UncheckedModelFile(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("embers", path));
    }

    private void cube(net.minecraft.world.level.block.Block block, String texture) {
        String id = block.builtInRegistryHolder().key().location().getPath();
        simpleBlockWithItem(block, models().cubeAll(id, modLoc("block/" + texture)));
    }

    private static String fluidTexture(String id) {
        return switch (id) {
            case "uranium", "uranium_238" -> "molten_uranium";
            case "pre_enriched_uranium", "radiance" -> "molten_pre_enriched_uranium";
            case "enriched_uranium" -> "molten_enriched_uranium";
            case "red_salt", "hot_red_salt" -> "molten_red_salt";
            case "depleted_red_salt" -> "molten_depleted_red_salt";
            case "alchemical_redstone" -> "alchemic_slurry";
            default -> throw new IllegalArgumentException("Unknown fluid " + id);
        };
    }
}
