package com.shiory.atomicembers.client.manual;

import com.rekindled.embers.RegistryManager;
import com.shiory.atomicembers.config.ReactorConfig;
import com.shiory.atomicembers.feature.reactor.*;
import com.shiory.atomicembers.feature.reactor.blockentity.ReactorInputBlockEntity;
import com.shiory.atomicembers.registry.ModBlocks;
import com.shiory.atomicembers.registry.ModFluids;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ReactorManualScreen extends Screen {
    private static final int PANEL_WIDTH = 380;
    private static final int PANEL_HEIGHT = 240;
    private static final String[] PAGES = {
            "overview", "structure", "ports", "pumps", "heating", "operation", "ember", "safety"
    };
    private final Screen parent;
    private int page;
    private int layer = 1;
    private ReactorVariant variant = ReactorVariant.STANDARD;
    private Button previous, next, layerDown, layerUp, variantButton;

    public ReactorManualScreen(Screen parent) {
        super(Component.translatable("manual.atomicembers.reactor.page.overview.title"));
        this.parent = parent;
    }

    @Override protected void init() {
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;
        previous = addRenderableWidget(Button.builder(Component.translatable("manual.atomicembers.previous"),
                b -> { page--; updateButtons(); }).bounds(left + 12, top + 208, 72, 20).build());
        next = addRenderableWidget(Button.builder(Component.translatable("manual.atomicembers.next"),
                b -> { page++; updateButtons(); }).bounds(left + 296, top + 208, 72, 20).build());
        layerDown = addRenderableWidget(Button.builder(Component.literal("-"),
                b -> { layer--; updateButtons(); }).bounds(left + 96, top + 208, 28, 20).build());
        layerUp = addRenderableWidget(Button.builder(Component.literal("+"),
                b -> { layer++; updateButtons(); }).bounds(left + 128, top + 208, 28, 20).build());
        variantButton = addRenderableWidget(Button.builder(variantLabel(), b -> {
            variant = variant == ReactorVariant.STANDARD ? ReactorVariant.APPRENTICE : ReactorVariant.STANDARD;
            variantButton.setMessage(variantLabel());
        }).bounds(left + 164, top + 208, 120, 20).build());
        updateButtons();
    }

    private void updateButtons() {
        previous.active = page > 0;
        next.active = page < PAGES.length - 1;
        boolean structure = page == 1;
        layerDown.visible = layerUp.visible = variantButton.visible = structure;
        layerDown.active = layer > 0;
        layerUp.active = layer < 2;
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;
        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xFFDBD2B7);
        graphics.fill(left + 3, top + 3, left + PANEL_WIDTH - 3, top + PANEL_HEIGHT - 3, 0xFFF4ECD3);
        graphics.drawCenteredString(font, Component.translatable(
                "manual.atomicembers.reactor.page." + PAGES[page] + ".title"), width / 2, top + 10, 0x4B3521);
        graphics.drawCenteredString(font, Component.literal((page + 1) + " / " + PAGES.length),
                width / 2, top + 190, 0x6A5945);
        ItemStack hovered = page == 1 ? renderStructure(graphics, left, top, mouseX, mouseY)
                : ItemStack.EMPTY;
        if (page != 1) renderTextPage(graphics, left, top);
        super.render(graphics, mouseX, mouseY, partialTick);
        if (!hovered.isEmpty()) graphics.renderTooltip(font, hovered, mouseX, mouseY);
    }

    private void renderTextPage(GuiGraphics graphics, int left, int top) {
        Component body = page == 2 ? Component.translatable(
                "manual.atomicembers.reactor.page.ports.body", ReactorInputBlockEntity.FLUID_CAPACITY,
                ReactorConfig.VALUES.backpressureStepMb.get())
                : page == 3 ? Component.translatable("manual.atomicembers.reactor.page.pumps.body",
                one(ReactorConfig.VALUES.pumpEmberCapacity.get()),
                ReactorConfig.VALUES.pumpFlowMbPerSecond.get(),
                one(ReactorConfig.VALUES.pumpEmberCost.get()),
                ReactorConfig.VALUES.pumpConsumptionIntervalSeconds.get())
                : Component.translatable("manual.atomicembers.reactor.page." + PAGES[page] + ".body",
                one(ReactorConfig.VALUES.emberGenerationMinimumTemperature.get()),
                one(ReactorConfig.VALUES.overheatAlarmTemperature.get()),
                one(pumpFailureTemperature()), one(maximumTemperature()),
                "100", one(ReactorInputBlockEntity.EMBER_CAPACITY),
                ModFluids.RED_SALT.type().get().getTemperature(),
                ModFluids.HOT_RED_SALT.type().get().getTemperature(),
                one(ReactorConfig.VALUES.standardThermalCapacity.get()),
                one(ReactorConfig.VALUES.standardPumpFailureTemperature.get()),
                one(ReactorConfig.VALUES.standardMaximumTemperature.get()),
                one(ReactorConfig.VALUES.apprenticeThermalCapacity.get()),
                one(ReactorConfig.VALUES.apprenticePumpFailureTemperature.get()),
                one(ReactorConfig.VALUES.apprenticeMaximumTemperature.get()));
        int y = top + 34;
        for (FormattedCharSequence line : font.split(body, PANEL_WIDTH - 32)) {
            graphics.drawString(font, line, left + 16, y, 0x3B2C20, false);
            y += 11;
        }
        if (page == 6) drawWrapped(graphics, Component.translatable(
                "manual.atomicembers.reactor.page.ember.heat_gauge"), left + 16, top + 120, PANEL_WIDTH - 32);
    }

    private ItemStack renderStructure(GuiGraphics graphics, int left, int top, int mouseX, int mouseY) {
        int gridX = left + 18, gridY = top + 49, cellSize = 21;
        int wantedY = layer - 1;
        graphics.drawString(font, Component.translatable("manual.atomicembers.reactor.layer", layer + 1),
                gridX, top + 30, 0x4B3521, false);
        ItemStack hovered = ItemStack.EMPTY;
        for (ReactorStructureCell cell : ReactorStructureDefinition.CELLS) {
            if (cell.relativePos().getY() != wantedY) continue;
            int x = gridX + cell.relativePos().getX() * cellSize;
            int y = gridY + (cell.relativePos().getZ() + 1) * cellSize;
            ItemStack stack = stackFor(cell);
            graphics.fill(x - 2, y - 2, x + 18, y + 18, border(cell.type()));
            graphics.renderItem(stack, x, y);
            if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16) hovered = stack;
        }
        if (wantedY == -1) {
            int x = gridX + (ReactorStructureDefinition.LENGTH - 1) * cellSize;
            int y = gridY + cellSize;
            ItemStack vessel = new ItemStack(RegistryManager.FLUID_VESSEL.get());
            graphics.fill(x - 3, y - 3, x + 19, y + 19, 0xFF3B9B65);
            graphics.renderItem(vessel, x, y);
            if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16) hovered = vessel;
        }
        int materialX = left + 174;
        graphics.drawString(font, Component.translatable("manual.atomicembers.reactor.materials"),
                materialX, top + 30, 0x4B3521, false);
        Map<Item, Integer> counts = new LinkedHashMap<>();
        Map<Item, ItemStack> materialStacks = new LinkedHashMap<>();
        for (ReactorStructureCell cell : ReactorStructureDefinition.CELLS) {
            ItemStack stack = stackFor(cell);
            counts.merge(stack.getItem(), 1, Integer::sum);
            materialStacks.putIfAbsent(stack.getItem(), stack);
        }
        int row = 0;
        for (Map.Entry<Item, Integer> material : counts.entrySet()) {
            ItemStack stack = materialStacks.get(material.getKey());
            int y = top + 46 + row++ * 23;
            graphics.renderItem(stack, materialX, y);
            graphics.drawString(font, stack.getHoverName().copy().append(" x" + material.getValue()),
                    materialX + 20, y + 4, 0x3B2C20, false);
        }
        drawWrapped(graphics, Component.translatable("manual.atomicembers.reactor.page.structure.body"),
                left + 16, top + 164, PANEL_WIDTH - 32);
        return hovered;
    }

    private ItemStack stackFor(ReactorStructureCell cell) {
        return new ItemStack(ReactorStructureService.originalState(cell.type(), variant).getBlock());
    }

    private void drawWrapped(GuiGraphics graphics, Component text, int x, int y, int width) {
        for (FormattedCharSequence line : font.split(text, width)) {
            graphics.drawString(font, line, x, y, 0x3B2C20, false); y += 11;
        }
    }

    private Component variantLabel() {
        return Component.translatable("manual.atomicembers.reactor.variant." + variant.name().toLowerCase());
    }
    private double maximumTemperature() { return variant == ReactorVariant.APPRENTICE
            ? ReactorConfig.VALUES.apprenticeMaximumTemperature.get()
            : ReactorConfig.VALUES.standardMaximumTemperature.get(); }
    private double pumpFailureTemperature() { return variant == ReactorVariant.APPRENTICE
            ? ReactorConfig.VALUES.apprenticePumpFailureTemperature.get()
            : ReactorConfig.VALUES.standardPumpFailureTemperature.get(); }
    private static int border(ReactorPartType type) { return type == ReactorPartType.INPUT ? 0xFF3A78C2
            : type == ReactorPartType.OUTPUT ? 0xFFD47B2E : 0xFF6A5945; }
    private static String one(double value) { return String.format(java.util.Locale.ROOT, "%.1f", value); }

    @Override public void onClose() { minecraft.setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }
}
