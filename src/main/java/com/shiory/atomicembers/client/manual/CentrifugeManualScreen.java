package com.shiory.atomicembers.client.manual;

import com.rekindled.embers.RegistryManager;
import com.shiory.atomicembers.feature.centrifuge.blockentity.CentrifugeCoreBlockEntity;
import com.shiory.atomicembers.registry.ModItems;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

public final class CentrifugeManualScreen extends Screen {
    private static final int PANEL_WIDTH = 380;
    private static final int PANEL_HEIGHT = 240;
    private static final String[] PAGES = {
            "overview", "structure", "inputs", "processing", "outputs", "overclock", "status"
    };

    private final Screen parent;
    private int page;
    private int layer;
    private Button previous, next, layerDown, layerUp;

    public CentrifugeManualScreen(Screen parent) {
        super(Component.translatable("manual.atomicembers.centrifuge.page.overview.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;
        previous = addRenderableWidget(Button.builder(Component.translatable("manual.atomicembers.previous"),
                button -> { page--; updateButtons(); }).bounds(left + 12, top + 208, 72, 20).build());
        next = addRenderableWidget(Button.builder(Component.translatable("manual.atomicembers.next"),
                button -> { page++; updateButtons(); }).bounds(left + 296, top + 208, 72, 20).build());
        layerDown = addRenderableWidget(Button.builder(Component.literal("-"),
                button -> { layer--; updateButtons(); }).bounds(left + 140, top + 208, 28, 20).build());
        layerUp = addRenderableWidget(Button.builder(Component.literal("+"),
                button -> { layer++; updateButtons(); }).bounds(left + 212, top + 208, 28, 20).build());
        updateButtons();
    }

    private void updateButtons() {
        previous.active = page > 0;
        next.active = page < PAGES.length - 1;
        boolean structure = page == 1;
        layerDown.visible = layerUp.visible = structure;
        layerDown.active = layer > 0;
        layerUp.active = layer < 2;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;
        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xFFDBD2B7);
        graphics.fill(left + 3, top + 3, left + PANEL_WIDTH - 3, top + PANEL_HEIGHT - 3, 0xFFF4ECD3);
        graphics.drawCenteredString(font, Component.translatable(
                "manual.atomicembers.centrifuge.page." + PAGES[page] + ".title"),
                width / 2, top + 10, 0x4B3521);
        graphics.drawCenteredString(font, Component.literal((page + 1) + " / " + PAGES.length),
                width / 2, top + 190, 0x6A5945);

        ItemStack hovered = page == 1
                ? renderStructure(graphics, left, top, mouseX, mouseY) : ItemStack.EMPTY;
        if (page != 1) renderTextPage(graphics, left, top);
        super.render(graphics, mouseX, mouseY, partialTick);
        if (!hovered.isEmpty()) graphics.renderTooltip(font, hovered, mouseX, mouseY);
    }

    private void renderTextPage(GuiGraphics graphics, int left, int top) {
        Component body = Component.translatable(
                "manual.atomicembers.centrifuge.page." + PAGES[page] + ".body",
                one(CentrifugeCoreBlockEntity.BASE_EMBER_PER_TICK),
                CentrifugeCoreBlockEntity.OVERCLOCK_THRESHOLD,
                CentrifugeCoreBlockEntity.OVERCLOCK_MULTIPLIER,
                8000);
        int y = top + 34;
        for (FormattedCharSequence line : font.split(body, PANEL_WIDTH - 32)) {
            graphics.drawString(font, line, left + 16, y, 0x3B2C20, false);
            y += 11;
        }
    }

    private ItemStack renderStructure(GuiGraphics graphics, int left, int top,
                                      int mouseX, int mouseY) {
        int centerX = left + 92;
        int centerY = top + 91;
        int step = 25;
        graphics.drawString(font, Component.translatable(
                "manual.atomicembers.centrifuge.layer", layer + 1), left + 16, top + 30,
                0x4B3521, false);

        ItemStack center = layer < 2
                ? new ItemStack(RegistryManager.MIXER_CENTRIFUGE_ITEM.get())
                : new ItemStack(ModItems.CENTRIFUGE_CORE.get());
        ItemStack hovered = drawCell(graphics, center, centerX, centerY, 0xFF6A5945,
                mouseX, mouseY) ? center : ItemStack.EMPTY;

        int[][] offsets = {{0, -1}, {-1, 0}, {1, 0}, {0, 1}};
        for (int i = 0; i < offsets.length; i++) {
            ItemStack stack;
            int border;
            if (layer == 0) {
                stack = new ItemStack(RegistryManager.FLUID_VESSEL_ITEM.get());
                border = 0xFF3A78C2;
            } else {
                stack = i % 2 == 0
                        ? new ItemStack(RegistryManager.GEOLOGIC_SEPARATOR_ITEM.get())
                        : new ItemStack(ModItems.INVERTED_GEOLOGIC_SEPARATOR.get());
                border = 0xFF3B9B65;
            }
            int x = centerX + offsets[i][0] * step;
            int y = centerY + offsets[i][1] * step;
            if (drawCell(graphics, stack, x, y, border, mouseX, mouseY)) hovered = stack;
        }

        int textX = left + 190;
        graphics.drawString(font, Component.translatable("manual.atomicembers.centrifuge.structure.legend"),
                textX, top + 38, 0x4B3521, false);
        drawLegend(graphics, new ItemStack(ModItems.CENTRIFUGE_CORE.get()),
                "manual.atomicembers.centrifuge.structure.core", textX, top + 56);
        drawLegend(graphics, new ItemStack(RegistryManager.MIXER_CENTRIFUGE_ITEM.get()),
                "manual.atomicembers.centrifuge.structure.mixer", textX, top + 78);
        drawLegend(graphics, new ItemStack(RegistryManager.FLUID_VESSEL_ITEM.get()),
                "manual.atomicembers.centrifuge.structure.vessels", textX, top + 100);
        drawLegend(graphics, new ItemStack(RegistryManager.GEOLOGIC_SEPARATOR_ITEM.get()),
                "manual.atomicembers.centrifuge.structure.separators", textX, top + 122);
        drawWrapped(graphics, Component.translatable("manual.atomicembers.centrifuge.page.structure.body"),
                left + 16, top + 155, PANEL_WIDTH - 32);
        return hovered;
    }

    private boolean drawCell(GuiGraphics graphics, ItemStack stack, int x, int y, int border,
                             int mouseX, int mouseY) {
        graphics.fill(x - 3, y - 3, x + 19, y + 19, border);
        graphics.renderItem(stack, x, y);
        return mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16;
    }

    private void drawLegend(GuiGraphics graphics, ItemStack stack, String key, int x, int y) {
        graphics.renderItem(stack, x, y);
        graphics.drawString(font, Component.translatable(key), x + 20, y + 4, 0x3B2C20, false);
    }

    private void drawWrapped(GuiGraphics graphics, Component text, int x, int y, int width) {
        for (FormattedCharSequence line : font.split(text, width)) {
            graphics.drawString(font, line, x, y, 0x3B2C20, false);
            y += 11;
        }
    }

    private static String one(double value) {
        return String.format(java.util.Locale.ROOT, "%.1f", value);
    }

    @Override public void onClose() { minecraft.setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }
}
