package com.shiory.atomicembers.registry;

import com.shiory.atomicembers.feature.rtg.blockentity.RtgControllerBlockEntity;
import com.shiory.atomicembers.feature.rtg.blockentity.RtgTopBlockEntity;
import com.shiory.atomicembers.feature.centrifuge.blockentity.CentrifugeCoreBlockEntity;
import com.shiory.atomicembers.feature.separator.blockentity.InvertedGeologicSeparatorBlockEntity;
import com.shiory.atomicembers.feature.reactor.blockentity.ReactorInputBlockEntity;
import com.shiory.atomicembers.feature.reactor.blockentity.ReactorMemberBlockEntity;
import com.shiory.atomicembers.feature.reactor.blockentity.ReactorOutputBlockEntity;
import com.shiory.atomicembers.feature.reactor.blockentity.ReactorPumpBlockEntity;
import com.shiory.atomicembers.feature.reactor.blockentity.FallbackHeatDialBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.RegistryObject;

import java.util.Optional;

public final class ModBlockEntities {
    public static final Optional<RegistryObject<BlockEntityType<FallbackHeatDialBlockEntity>>>
            FALLBACK_HEAT_DIAL = ModBlocks.FALLBACK_HEAT_DIAL.map(block ->
            ModRegistries.BLOCK_ENTITY_TYPES.register("heat_dial", () -> BlockEntityType.Builder.of(
                    FallbackHeatDialBlockEntity::new, block.get()).build(null)));
    public static final RegistryObject<BlockEntityType<ReactorInputBlockEntity>> REACTOR_INPUT =
            ModRegistries.BLOCK_ENTITY_TYPES.register("reactor_input", () -> BlockEntityType.Builder.of(
                    ReactorInputBlockEntity::new, ModBlocks.REACTOR_INPUT.get()).build(null));
    public static final RegistryObject<BlockEntityType<ReactorOutputBlockEntity>> REACTOR_OUTPUT =
            ModRegistries.BLOCK_ENTITY_TYPES.register("reactor_output", () -> BlockEntityType.Builder.of(
                    ReactorOutputBlockEntity::new, ModBlocks.REACTOR_OUTPUT.get()).build(null));
    public static final RegistryObject<BlockEntityType<ReactorMemberBlockEntity>> REACTOR_MEMBER =
            ModRegistries.BLOCK_ENTITY_TYPES.register("reactor_member", () -> BlockEntityType.Builder.of(
                    ReactorMemberBlockEntity::new, ModBlocks.REACTOR_MEMBER.get()).build(null));
    public static final RegistryObject<BlockEntityType<ReactorPumpBlockEntity>> REACTOR_PUMP =
            ModRegistries.BLOCK_ENTITY_TYPES.register("reactor_pump", () -> BlockEntityType.Builder.of(
                    ReactorPumpBlockEntity::new, ModBlocks.REACTOR_PUMP.get()).build(null));
    public static final RegistryObject<BlockEntityType<InvertedGeologicSeparatorBlockEntity>>
            INVERTED_GEOLOGIC_SEPARATOR = ModRegistries.BLOCK_ENTITY_TYPES.register(
            "geo_separator_inverted", () -> BlockEntityType.Builder.of(
                    InvertedGeologicSeparatorBlockEntity::new,
                    ModBlocks.INVERTED_GEOLOGIC_SEPARATOR.get()).build(null));
    public static final RegistryObject<BlockEntityType<CentrifugeCoreBlockEntity>> CENTRIFUGE_CORE =
            ModRegistries.BLOCK_ENTITY_TYPES.register("centrifuge_core", () ->
                    BlockEntityType.Builder.of(CentrifugeCoreBlockEntity::new,
                            ModBlocks.CENTRIFUGE_CORE.get()).build(null));
    public static final RegistryObject<BlockEntityType<RtgControllerBlockEntity>> RTG_CONTROLLER =
            ModRegistries.BLOCK_ENTITY_TYPES.register("rtg_controller", () ->
                    BlockEntityType.Builder.of(RtgControllerBlockEntity::new, ModBlocks.RTG.get()).build(null));
    public static final RegistryObject<BlockEntityType<RtgTopBlockEntity>> RTG_TOP =
            ModRegistries.BLOCK_ENTITY_TYPES.register("rtg_top", () ->
                    BlockEntityType.Builder.of(RtgTopBlockEntity::new, ModBlocks.RTG.get()).build(null));

    private ModBlockEntities() {
    }

    public static void init() {
    }
}
