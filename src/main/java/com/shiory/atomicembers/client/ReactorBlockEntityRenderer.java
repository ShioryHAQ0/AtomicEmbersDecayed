package com.shiory.atomicembers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.feature.reactor.ReactorVariant;
import com.shiory.atomicembers.feature.reactor.blockentity.ReactorInputBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.model.data.ModelData;

public final class ReactorBlockEntityRenderer implements BlockEntityRenderer<ReactorInputBlockEntity> {
    public static final ResourceLocation STANDARD_MODEL = AtomicEmbers.id("block/reactor/molten_salt_reactor");
    public static final ResourceLocation APPRENTICE_MODEL = AtomicEmbers.id("block/reactor/apprentice_molten_salt_reactor");

    public ReactorBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(ReactorInputBlockEntity input, float partialTick, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (!input.formed()) return;
        BakedModel model = Minecraft.getInstance().getModelManager().getModel(
                input.variant() == ReactorVariant.APPRENTICE ? APPRENTICE_MODEL : STANDARD_MODEL);
        pose.pushPose();
        var facing = input.structureFacing();
        pose.translate(0.5D + facing.getStepX() * 2.5D, 0.5D,
                0.5D + facing.getStepZ() * 2.5D);
        float rotation = switch (facing) {
            case SOUTH -> -90.0F;
            case WEST -> 180.0F;
            case NORTH -> 90.0F;
            default -> 0.0F;
        };
        pose.mulPose(Axis.YP.rotationDegrees(rotation));
        pose.translate(0.12577907036175D, -1.4375D, 0.0D);
        int modelLight = exteriorLight(input);
        RenderType renderType = Sheets.solidBlockSheet();
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(
                pose.last(), buffers.getBuffer(renderType), input.getBlockState(),
                model, 1.0F, 1.0F, 1.0F, modelLight, overlay, ModelData.EMPTY, renderType);
        pose.popPose();
    }

    @Override public boolean shouldRenderOffScreen(ReactorInputBlockEntity blockEntity) { return true; }
    @Override public int getViewDistance() { return 64; }

    private static int exteriorLight(ReactorInputBlockEntity input) {
        if (input.getLevel() == null) return 0;
        int combined = 0;
        for (int length = 0; length < com.shiory.atomicembers.feature.reactor.ReactorStructureDefinition.LENGTH;
             length++) {
            combined = brighter(combined, sample(input, length, 2, 0));
            combined = brighter(combined, sample(input, length, -2, 0));
            combined = brighter(combined, sample(input, length, 0, 2));
            combined = brighter(combined, sample(input, length, 0, -2));
        }
        return combined;
    }

    private static int sample(ReactorInputBlockEntity input, int length, int y, int side) {
        var facing = input.structureFacing();
        var right = facing.getClockWise();
        var pos = input.getBlockPos().offset(facing.getStepX() * length + right.getStepX() * side,
                y, facing.getStepZ() * length + right.getStepZ() * side);
        return LevelRenderer.getLightColor(input.getLevel(), pos);
    }

    private static int brighter(int first, int second) {
        int block = Math.max((first >> 4) & 0xFFFF, (second >> 4) & 0xFFFF);
        int sky = Math.max((first >> 20) & 0xFFFF, (second >> 20) & 0xFFFF);
        return block << 4 | sky << 20;
    }
}
