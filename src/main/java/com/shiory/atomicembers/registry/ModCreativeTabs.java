package com.shiory.atomicembers.registry;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {
    public static final RegistryObject<CreativeModeTab> MAIN = ModRegistries.CREATIVE_MODE_TABS.register(
            "main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.atomicembers"))
                    .icon(() -> ModItems.URANIUM_INGOT.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.GEIGER_COUNTER.get());
                        output.accept(ModItems.ENCHANTED_GEIGER_COUNTER.get());
                        output.accept(ModItems.GOLDEN_DAISY.get());
                        output.accept(ModItems.ENCHANTED_GOLDEN_DAISY.get());
                        output.accept(ModItems.URANIUM_INGOT.get());
                        output.accept(ModItems.URANIUM_NUGGET.get());
                        output.accept(ModItems.URANIUM_PLATE.get());
                        output.accept(ModItems.URANIUM_ASPECTUS.get());
                        output.accept(ModItems.URANINITE.get());
                        output.accept(ModItems.URANIUM_238_INGOT.get());
                        output.accept(ModItems.URANIUM_238_NUGGET.get());
                        output.accept(ModItems.URANIUM_238_PLATE.get());
                        output.accept(ModItems.TRANSURANIUM_GEM.get());
                        output.accept(ModItems.TRANSURANIUM_SHARD.get());
                        output.accept(ModItems.TRANSURANIUM_CRYSTAL.get());
                        output.accept(ModItems.RADIANT_GEM.get());
                        output.accept(ModItems.RADIANT_TYRFING.get());
                        output.accept(ModItems.RADIANT_AMULET.get());
                        output.accept(ModItems.RUNE_TYCHOS_QUADRANT.get());
                        output.accept(ModItems.RUNE_SIFS_SHEAF.get());
                        output.accept(ModItems.RUNE_BIFROST.get());
                        output.accept(ModItems.RUNE_ANDVARANAUT.get());
                        output.accept(ModItems.RUNE_IDUNNS_APPLE.get());
                        output.accept(ModItems.DECAY_HEART.get());
                        output.accept(ModItems.URANIUM_PICKAXE.get());
                        output.accept(ModItems.URANIUM_AXE.get());
                        output.accept(ModItems.URANIUM_SWORD.get());
                        output.accept(ModItems.URANIUM_HOE.get());
                        output.accept(ModItems.URANIUM_SHOVEL.get());
                        output.accept(ModItems.URANIUM_238_PICKAXE.get());
                        output.accept(ModItems.URANIUM_238_AXE.get());
                        output.accept(ModItems.URANIUM_238_SWORD.get());
                        output.accept(ModItems.URANIUM_238_HOE.get());
                        output.accept(ModItems.URANIUM_238_SHOVEL.get());
                        output.accept(ModItems.URANIUM_ORE.get());
                        output.accept(ModItems.GRANITE_QUARTZ_ORE.get());
                        output.accept(ModItems.URANIUM_BLOCK.get());
                        output.accept(ModItems.URANIUM_238_BLOCK.get());
                        output.accept(ModItems.URANIUM_SHEETMETAL.get());
                        output.accept(ModItems.URANIUM_238_SHEETMETAL.get());
                        output.accept(ModItems.URANIUM_GLASS.get());
                        output.accept(ModItems.RTG.get());
                        output.accept(ModItems.CENTRIFUGE_CORE.get());
                        output.accept(ModItems.INVERTED_GEOLOGIC_SEPARATOR.get());
                        output.accept(ModItems.REACTOR_INPUT.get());
                        output.accept(ModItems.REACTOR_OUTPUT.get());
                        output.accept(ModItems.REACTOR_PUMP.get());
                        ModItems.FALLBACK_HEAT_DIAL.ifPresent(item -> output.accept(item.get()));
                        for (ModFluids.FluidFamily fluid : ModFluids.ALL) {
                            output.accept(fluid.bucket().get());
                        }
                    })
                    .build());

    private ModCreativeTabs() {
    }

    public static void init() {
    }
}
