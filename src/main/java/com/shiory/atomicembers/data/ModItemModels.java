package com.shiory.atomicembers.data;

import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.registry.ModItems;
import com.shiory.atomicembers.registry.ModFluids;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraft.world.item.ItemDisplayContext;

public final class ModItemModels extends ItemModelProvider {
    public ModItemModels(PackOutput output, ExistingFileHelper files) {
        super(output, AtomicEmbers.MOD_ID, files);
    }

    @Override
    protected void registerModels() {
        generated("geiger_counter", "geiger_counter");
        generated("enchanted_geiger_counter", "geiger_counter");
        generated("golden_daisy", "golden_daisy");
        generated("enchanted_golden_daisy", "golden_daisy");
        generated("ingot_uranium", "ingot_uranium");
        generated("nugget_uranium", "nugget_uranium");
        generated("plate_uranium", "plate_uranium");
        generated("aspectus_uranium", "aspectus_uranium");
        generated("uraninite", "uraninite");
        generated("ingot_uranium_238", "ingot_uranium");
        generated("nugget_uranium_238", "nugget_uranium");
        generated("plate_uranium_238", "plate_uranium");
        generated("gem_transuranium", "gem_transuranium");
        generated("shard_transuranium", "shard_transuranium");
        generated("crystal_transuranium", "crystal_transuranium");
        generated("gem_radiant", "gem_radiant");
        getBuilder("radiant_tyrfing").parent(new ModelFile.UncheckedModelFile(mcLoc("item/handheld")))
                .texture("layer0", modLoc("item/radiant_tyrfing"))
                .texture("layer1", ResourceLocation.fromNamespaceAndPath("embers", "item/tyrfing_gem"));
        generated("radiant_amulet", "radiant_amulet");
        generated("rune_tychos_quadrant", "rune1");
        generated("rune_sifs_sheaf", "rune2");
        generated("rune_bifrost", "rune3");
        generated("rune_andvaranaut", "rune4");
        generated("rune_idunns_apple", "rune5");
        generated("decay_heart", "decay_heart");
        generated("pickaxe_uranium", "pickaxe_uranium");
        generated("axe_uranium", "axe_uranium");
        generated("sword_uranium", "sword_uranium");
        generated("hoe_uranium", "hoe_uranium");
        generated("shovel_uranium", "shovel_uranium");
        generated("pickaxe_uranium_238", "pickaxe_uranium");
        generated("axe_uranium_238", "axe_uranium");
        generated("sword_uranium_238", "sword_uranium");
        generated("hoe_uranium_238", "hoe_uranium");
        generated("shovel_uranium_238", "shovel_uranium");
        withExistingParent("rtg", modLoc("block/rtg_top"));
        withExistingParent("centrifuge_core", modLoc("block/centrifuge_core"));
        invertedBlockItem();
        withExistingParent("reactor_input", modLoc("block/old_mech_core"));
        withExistingParent("reactor_output", modLoc("block/old_mech_core"));
        externalParent("reactor_member", "item/mechanical_core");
        externalParent("reactor_pump", "item/catalytic_plug");
        ModItems.FALLBACK_HEAT_DIAL.ifPresent(item -> getBuilder("heat_dial")
                .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
                .texture("layer0", ResourceLocation.fromNamespaceAndPath("embers", "item/fluid_dial")));
        for (ModFluids.FluidFamily fluid : ModFluids.ALL) {
            getBuilder(fluid.id() + "_bucket")
                    .parent(new ModelFile.UncheckedModelFile(
                            ResourceLocation.fromNamespaceAndPath("embers", "item/bucket_fluid")))
                    .customLoader(DynamicFluidContainerModelBuilder::begin)
                    .fluid(fluid.source().get())
                    .coverIsMask(false)
                    .flipGas(true)
                    .end();
        }
    }

    private void generated(String id, String texture) {
        singleTexture(id, mcLoc("item/generated"), "layer0", modLoc("item/" + texture));
    }

    private void externalParent(String id, String path) {
        getBuilder(id).parent(new ModelFile.UncheckedModelFile(
                ResourceLocation.fromNamespaceAndPath("embers", path)));
    }

    private void invertedBlockItem() {
        var transforms = withExistingParent("geo_separator_inverted",
                modLoc("block/geo_separator_inverted")).transforms();
        transforms.transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)
                .rotation(75, 45, 180).translation(0, 2.5F, 0).scale(0.375F).end();
        transforms.transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
                .rotation(75, 225, 180).translation(0, 2.5F, 0).scale(0.375F).end();
        transforms.transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND)
                .rotation(0, 45, 180).scale(0.4F).end();
        transforms.transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
                .rotation(0, 225, 180).scale(0.4F).end();
        transforms.transform(ItemDisplayContext.GUI)
                .rotation(30, 225, 180).scale(0.625F).end();
        transforms.transform(ItemDisplayContext.GROUND)
                .rotation(0, 0, 180).translation(0, 3, 0).scale(0.25F).end();
        transforms.transform(ItemDisplayContext.FIXED)
                .rotation(0, 0, 180).scale(0.5F).end();
        transforms.transform(ItemDisplayContext.HEAD)
                .rotation(0, 180, 180).translation(0, 13, 7).end();
        transforms.end();
    }
}
