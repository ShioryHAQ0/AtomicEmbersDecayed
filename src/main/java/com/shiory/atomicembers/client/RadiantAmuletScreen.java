package com.shiory.atomicembers.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.feature.amulet.RadiantAmuletMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class RadiantAmuletScreen extends AbstractContainerScreen<RadiantAmuletMenu> {
    private static final ResourceLocation TEXTURE = AtomicEmbers.id("textures/gui/radiant_amulet.png");

    public RadiantAmuletScreen(RadiantAmuletMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 132;
        inventoryLabelY = 40;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1, 1, 1, 1);
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
