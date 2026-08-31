package com.shiory.atomicembers.data;

import com.shiory.atomicembers.AtomicEmbers;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.concurrent.CompletableFuture;
import java.util.List;
import net.minecraft.data.advancements.AdvancementProvider;

@Mod.EventBusSubscriber(modid = AtomicEmbers.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class AtomicEmbersDataGenerators {
    private AtomicEmbersDataGenerators() {
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        AtomicEmbers.LOGGER.debug("Gathering {} data providers", AtomicEmbers.NAME);
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper files = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> lookup = event.getLookupProvider();

        generator.addProvider(event.includeClient(), new ModLanguage(output));
        generator.addProvider(event.includeClient(), new ModChineseLanguage(output));
        generator.addProvider(event.includeClient(), new ModItemModels(output, files));
        generator.addProvider(event.includeClient(), new ModBlockStates(output, files));

        generator.addProvider(event.includeServer(), new ModLootTables(output));
        generator.addProvider(event.includeServer(), new ModRecipes(output));
        ModBlockTags blockTags = new ModBlockTags(output, lookup, files);
        generator.addProvider(event.includeServer(), blockTags);
        generator.addProvider(event.includeServer(),
                new ModItemTags(output, lookup, blockTags.contentsGetter(), files));
        generator.addProvider(event.includeServer(), new ModFluidTagsProvider(output, lookup, files));
        generator.addProvider(event.includeServer(), new ModMaterialDefinitions(output));
        generator.addProvider(event.includeServer(), new ModWorldGen(output));
        generator.addProvider(event.includeServer(), new AdvancementProvider(output, lookup,
                List.of(new ModAdvancements())));
    }
}
