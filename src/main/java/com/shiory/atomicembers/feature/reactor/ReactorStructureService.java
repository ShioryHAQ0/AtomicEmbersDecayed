package com.shiory.atomicembers.feature.reactor;

import com.rekindled.embers.RegistryManager;
import com.shiory.atomicembers.feature.reactor.block.ReactorPortBlock;
import com.shiory.atomicembers.feature.reactor.blockentity.ReactorInputBlockEntity;
import com.shiory.atomicembers.feature.reactor.blockentity.ReactorMemberBlockEntity;
import com.shiory.atomicembers.feature.reactor.blockentity.ReactorOutputBlockEntity;
import com.shiory.atomicembers.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

public final class ReactorStructureService {
    private ReactorStructureService() {}

    public static boolean tryAssemble(ServerLevel level, BlockPos clicked) {
        boolean clickedInput = level.getBlockState(clicked).is(ModBlocks.REACTOR_INPUT.get());
        boolean clickedOutput = level.getBlockState(clicked).is(ModBlocks.REACTOR_OUTPUT.get());
        if (!clickedInput && !clickedOutput) return false;
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            BlockPos master = clickedInput ? clicked
                    : clicked.relative(facing.getOpposite(), ReactorStructureDefinition.LENGTH - 1);
            for (ReactorVariant variant : ReactorVariant.values()) {
                if (validate(level, master, facing, variant) && assemble(level, master, facing, variant)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean disassemble(ServerLevel level, ReactorInputBlockEntity master) {
        if (!master.formed() || master.disassembling()) return false;
        master.setDisassembling(true);
        try {
            BlockPos masterPos = master.getBlockPos();
            Direction facing = master.structureFacing();
            ReactorVariant variant = master.variant();
            for (ReactorStructureCell cell : ReactorStructureDefinition.CELLS) {
                BlockPos pos = cell.worldPos(masterPos, facing);
                if (cell.type().member() && level.getBlockState(pos).is(ModBlocks.REACTOR_MEMBER.get())) {
                    BlockState restored = level.getBlockEntity(pos) instanceof ReactorMemberBlockEntity member
                            && !member.originalState().isAir()
                            ? member.originalState() : originalState(cell.type(), variant);
                    level.setBlock(pos, restored, Block.UPDATE_ALL);
                }
            }
            BlockPos outputPos = ReactorStructureDefinition.cell(
                    ReactorStructureDefinition.OUTPUT_INDEX).worldPos(masterPos, facing);
            if (level.getBlockEntity(outputPos) instanceof ReactorOutputBlockEntity output) {
                output.clearStructure();
            }
            setPortFormed(level, outputPos, false, facing.getOpposite());
            master.clearStructure();
            setPortFormed(level, masterPos, false, facing);
            return true;
        } finally {
            master.setDisassembling(false);
        }
    }

    public static boolean formedStructureIntact(ServerLevel level, ReactorInputBlockEntity master) {
        if (!master.formed()) return false;
        BlockPos origin = master.getBlockPos();
        Direction facing = master.structureFacing();
        for (ReactorStructureCell cell : ReactorStructureDefinition.CELLS) {
            BlockPos pos = cell.worldPos(origin, facing);
            if (!level.hasChunkAt(pos)) continue;
            BlockState state = level.getBlockState(pos);
            boolean valid = switch (cell.type()) {
                case INPUT -> state.is(ModBlocks.REACTOR_INPUT.get())
                        && state.getValue(ReactorPortBlock.FORMED);
                case OUTPUT -> state.is(ModBlocks.REACTOR_OUTPUT.get())
                        && state.getValue(ReactorPortBlock.FORMED);
                default -> state.is(ModBlocks.REACTOR_MEMBER.get());
            };
            if (!valid) return false;
        }
        return true;
    }

    public static boolean recoverFormedLink(ServerLevel level, ReactorInputBlockEntity input) {
        BlockState inputState = input.getBlockState();
        if (!inputState.is(ModBlocks.REACTOR_INPUT.get())
                || !inputState.getValue(ReactorPortBlock.FORMED)) return false;
        Direction facing = inputState.getValue(
                net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
        BlockPos origin = input.getBlockPos();
        ReactorVariant recoveredVariant = ReactorVariant.STANDARD;
        for (ReactorStructureCell cell : ReactorStructureDefinition.CELLS) {
            BlockPos pos = cell.worldPos(origin, facing);
            if (!level.hasChunkAt(pos)) return false;
            BlockState state = level.getBlockState(pos);
            if (cell.type() == ReactorPartType.INPUT) continue;
            if (cell.type() == ReactorPartType.OUTPUT) {
                if (!state.is(ModBlocks.REACTOR_OUTPUT.get())
                        || !state.getValue(ReactorPortBlock.FORMED)) return false;
            } else if (!state.is(ModBlocks.REACTOR_MEMBER.get())) return false;
            if (level.getBlockEntity(pos) instanceof ReactorMemberBlockEntity member && member.formed())
                recoveredVariant = member.variant();
        }
        input.form(ReactorStructureDefinition.INPUT_INDEX, BlockPos.ZERO, facing, recoveredVariant);
        for (ReactorStructureCell cell : ReactorStructureDefinition.CELLS) {
            BlockPos pos = cell.worldPos(origin, facing);
            if (level.getBlockEntity(pos) instanceof ReactorMemberBlockEntity member)
                member.form(cell.index(), origin.subtract(pos), facing, recoveredVariant);
            else if (level.getBlockEntity(pos) instanceof ReactorOutputBlockEntity output)
                output.form(cell.index(), origin.subtract(pos), facing, recoveredVariant);
        }
        return true;
    }

    private static boolean validate(ServerLevel level, BlockPos master, Direction facing,
                                    ReactorVariant variant) {
        for (ReactorStructureCell cell : ReactorStructureDefinition.CELLS) {
            BlockPos pos = cell.worldPos(master, facing);
            if (!level.hasChunkAt(pos) || !matchesOriginal(
                    level.getBlockState(pos), cell.type(), variant)) {
                return false;
            }
        }
        return true;
    }

    private static boolean assemble(ServerLevel level, BlockPos master, Direction facing,
                                    ReactorVariant variant) {
        if (!(level.getBlockEntity(master) instanceof ReactorInputBlockEntity input)) return false;
        BlockPos outputPos = ReactorStructureDefinition.cell(
                ReactorStructureDefinition.OUTPUT_INDEX).worldPos(master, facing);
        if (!(level.getBlockEntity(outputPos) instanceof ReactorOutputBlockEntity)) return false;
        List<ReactorStructureCell> changed = new ArrayList<>();
        for (ReactorStructureCell cell : ReactorStructureDefinition.CELLS) {
            if (!cell.type().member()) continue;
            BlockPos pos = cell.worldPos(master, facing);
            BlockState original = level.getBlockState(pos);
            if (!level.setBlock(pos, ModBlocks.REACTOR_MEMBER.get().defaultBlockState(), Block.UPDATE_ALL)) {
                restore(level, master, facing, variant, changed);
                return false;
            }
            if (!(level.getBlockEntity(pos) instanceof ReactorMemberBlockEntity member)) {
                restore(level, master, facing, variant, changed);
                return false;
            }
            member.form(cell.index(), master.subtract(pos), facing, variant);
            member.setOriginalState(original);
            changed.add(cell);
        }
        setPortFormed(level, master, true, facing);
        setPortFormed(level, outputPos, true, facing.getOpposite());
        input = (ReactorInputBlockEntity) level.getBlockEntity(master);
        ReactorOutputBlockEntity output = (ReactorOutputBlockEntity) level.getBlockEntity(outputPos);
        if (input == null || output == null) {
            restore(level, master, facing, variant, changed);
            return false;
        }
        input.form(ReactorStructureDefinition.INPUT_INDEX, BlockPos.ZERO, facing, variant);
        output.form(ReactorStructureDefinition.OUTPUT_INDEX, master.subtract(outputPos), facing, variant);
        return true;
    }

    private static void restore(ServerLevel level, BlockPos master, Direction facing,
                                ReactorVariant variant, List<ReactorStructureCell> changed) {
        for (ReactorStructureCell cell : changed) {
            level.setBlock(cell.worldPos(master, facing), originalState(cell.type(), variant), Block.UPDATE_ALL);
        }
    }

    private static void setPortFormed(ServerLevel level, BlockPos pos, boolean formed, Direction facing) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof ReactorPortBlock) {
            level.setBlock(pos, state.setValue(ReactorPortBlock.FORMED, formed)
                    .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING,
                            facing), Block.UPDATE_ALL);
        }
    }

    public static BlockState originalState(ReactorPartType type, ReactorVariant variant) {
        return originalBlock(type, variant).defaultBlockState();
    }

    private static boolean matchesOriginal(BlockState state, ReactorPartType type,
                                           ReactorVariant variant) {
        Block expected = originalBlock(type, variant);
        if (state.is(expected)) return true;
        if (expected == ModBlocks.URANIUM_BLOCK.get()
                || expected == ModBlocks.URANIUM_238_BLOCK.get()) {
            return state.is(ModBlocks.URANIUM_BLOCK.get())
                    || state.is(ModBlocks.URANIUM_238_BLOCK.get());
        }
        if (expected == ModBlocks.URANIUM_SHEETMETAL.get()
                || expected == ModBlocks.URANIUM_238_SHEETMETAL.get()) {
            return state.is(ModBlocks.URANIUM_SHEETMETAL.get())
                    || state.is(ModBlocks.URANIUM_238_SHEETMETAL.get());
        }
        return false;
    }

    private static Block originalBlock(ReactorPartType type, ReactorVariant variant) {
        return switch (type) {
            case INPUT -> ModBlocks.REACTOR_INPUT.get();
            case OUTPUT -> ModBlocks.REACTOR_OUTPUT.get();
            case ASHEN_STONE -> RegistryManager.ASHEN_STONE.get();
            case DAWNSTONE -> variant == ReactorVariant.APPRENTICE
                    ? ModBlocks.URANIUM_238_SHEETMETAL.get() : RegistryManager.DAWNSTONE_BLOCK.get();
            case URANIUM_238 -> variant == ReactorVariant.APPRENTICE
                    ? ModBlocks.URANIUM_238_SHEETMETAL.get() : ModBlocks.URANIUM_238_BLOCK.get();
        };
    }

}
