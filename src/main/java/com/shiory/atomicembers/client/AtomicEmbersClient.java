package com.shiory.atomicembers.client;

import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.registry.ModBlocks;
import com.shiory.atomicembers.registry.ModFluids;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import com.shiory.atomicembers.registry.ModBlockEntities;
import com.shiory.atomicembers.registry.ModItems;
import com.rekindled.embers.item.TyrfingItem;
import com.shiory.atomicembers.registry.ModMenus;
import net.minecraft.client.gui.screens.MenuScreens;

@Mod.EventBusSubscriber(modid = AtomicEmbers.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT)
public final class AtomicEmbersClient {
    private AtomicEmbersClient() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemBlockRenderTypes.setRenderLayer(
                ModBlocks.URANIUM_GLASS.get(), RenderType.translucent()));
        event.enqueueWork(() -> ModFluids.ALL.forEach(fluid -> {
            ItemBlockRenderTypes.setRenderLayer(fluid.source().get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(fluid.flowing().get(), RenderType.translucent());
        }));
        event.enqueueWork(() -> MenuScreens.register(ModMenus.RADIANT_AMULET.get(),
                RadiantAmuletScreen::new));
        AtomicEmbers.LOGGER.debug("Initializing {} client", AtomicEmbers.NAME);
    }

    @SubscribeEvent
    public static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.REACTOR_INPUT.get(),
                ReactorBlockEntityRenderer::new);
    }

    @SubscribeEvent
    public static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
        event.register(ReactorBlockEntityRenderer.STANDARD_MODEL);
        event.register(ReactorBlockEntityRenderer.APPRENTICE_MODEL);
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register(new TyrfingItem.ColorHandler(), ModItems.RADIANT_TYRFING.get());
    }
}
