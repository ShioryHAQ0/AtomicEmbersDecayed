package com.shiory.atomicembers.data;

import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.registry.ModItems;
import com.shiory.atomicembers.registry.ModFluids;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import com.rekindled.embers.RegistryManager;
import com.rekindled.embers.recipe.MeltingRecipeBuilder;
import com.rekindled.embers.recipe.MixingRecipeBuilder;
import com.rekindled.embers.recipe.EmberActivationRecipeBuilder;
import com.rekindled.embers.recipe.AnvilAugmentRecipeBuilder;
import com.rekindled.embers.recipe.AugmentIngredient;
import com.rekindled.embers.recipe.HeatIngredient;
import com.rekindled.embers.recipe.AlchemyRecipeBuilder;
import com.rekindled.embers.recipe.StampingRecipeBuilder;
import com.rekindled.embers.compat.curios.CuriosCompat;
import com.rekindled.embers.datagen.EmbersItemTags;
import com.shiory.atomicembers.compat.embers.AtomicEmbersAugments;
import net.sirplop.aetherworks.AWRegistry;
import net.sirplop.aetherworks.recipe.MetalFormerRecipeBuilder;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.crafting.ConditionalRecipe;
import net.minecraftforge.common.crafting.conditions.ModLoadedCondition;
import net.minecraftforge.common.crafting.conditions.NotCondition;
import com.shiory.atomicembers.registry.ModCentrifugeRecipes;
import com.shiory.atomicembers.registry.ModAnvilRecipes;
import com.shiory.atomicembers.registry.ModReactorRecipes;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import java.util.function.Consumer;

public final class ModRecipes extends RecipeProvider {
    private static final TagKey<Item> URANIUM_INGOTS = forge("ingots/uranium");
    private static final TagKey<Item> URANIUM_238_INGOTS = forge("ingots/uranium_238");
    private static final TagKey<Item> URANIUM_NUGGETS = forge("nuggets/uranium");
    private static final TagKey<Item> URANIUM_238_NUGGETS = forge("nuggets/uranium_238");
    private static final TagKey<Item> URANIUM_PLATES = forge("plates/uranium");
    private static final TagKey<Item> URANIUM_BLOCKS = forge("storage_blocks/uranium");
    private static final TagKey<Item> URANIUM_238_BLOCKS = forge("storage_blocks/uranium_238");
    private static final TagKey<Item> INTERCHANGEABLE_URANIUM_INGOTS =
            atomicTag("interchangeable/uranium_ingots");
    private static final TagKey<Item> INTERCHANGEABLE_URANIUM_PLATES =
            atomicTag("interchangeable/uranium_plates");

    public ModRecipes(PackOutput output) {
        super(output);
    }

    @Override
    protected void buildRecipes(Consumer<FinishedRecipe> recipes) {
        AtomicEmbersAugments.bootstrap();
        tools(recipes, "uranium", URANIUM_INGOTS,
                ModItems.URANIUM_PICKAXE.get(), ModItems.URANIUM_AXE.get(),
                ModItems.URANIUM_SWORD.get(), ModItems.URANIUM_HOE.get(),
                ModItems.URANIUM_SHOVEL.get());
        tools(recipes, "uranium_238", URANIUM_238_INGOTS,
                ModItems.URANIUM_238_PICKAXE.get(), ModItems.URANIUM_238_AXE.get(),
                ModItems.URANIUM_238_SWORD.get(), ModItems.URANIUM_238_HOE.get(),
                ModItems.URANIUM_238_SHOVEL.get());
        storage(recipes, "uranium", URANIUM_INGOTS, URANIUM_NUGGETS,
                URANIUM_BLOCKS, ModItems.URANIUM_INGOT.get(), ModItems.URANIUM_NUGGET.get(),
                ModItems.URANIUM_BLOCK.get());
        storage(recipes, "uranium_238", URANIUM_238_INGOTS, URANIUM_238_NUGGETS,
                URANIUM_238_BLOCKS, ModItems.URANIUM_238_INGOT.get(),
                ModItems.URANIUM_238_NUGGET.get(), ModItems.URANIUM_238_BLOCK.get());
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RTG.get())
                .pattern("CUC").pattern("UAU").pattern("CUC")
                .define('C', Tags.Items.INGOTS_COPPER)
                .define('U', INTERCHANGEABLE_URANIUM_INGOTS)
                .define('A', RegistryManager.EMBER_ACTIVATOR.get())
                .unlockedBy("has_ember_activator", has(RegistryManager.EMBER_ACTIVATOR.get()))
                .save(recipes, atomic("rtg"));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.GEIGER_COUNTER.get())
                .pattern("CA ").pattern("IQA").pattern("CA ")
                .define('C', Tags.Items.INGOTS_COPPER)
                .define('A', forge("nuggets/iron"))
                .define('I', forge("plates/iron"))
                .define('Q', Tags.Items.GEMS_QUARTZ)
                .unlockedBy("has_uranium", has(URANIUM_INGOTS))
                .save(recipes, atomic("geiger_counter"));
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.GOLDEN_DAISY.get())
                .pattern(" G ").pattern("GFG").pattern(" G ")
                .define('G', Tags.Items.NUGGETS_GOLD)
                .define('F', ItemTags.FLOWERS)
                .unlockedBy("has_gold_nugget", has(Tags.Items.NUGGETS_GOLD))
                .save(recipes, atomic("golden_daisy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.REACTOR_INPUT.get())
                .requires(RegistryManager.MECHANICAL_CORE_ITEM.get())
                .requires(INTERCHANGEABLE_URANIUM_INGOTS)
                .unlockedBy("has_mechanical_core", has(RegistryManager.MECHANICAL_CORE_ITEM.get()))
                .save(recipes, atomic("reactor_input"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.REACTOR_OUTPUT.get())
                .requires(ModItems.REACTOR_INPUT.get())
                .unlockedBy("has_reactor_input", has(ModItems.REACTOR_INPUT.get()))
                .save(recipes, atomic("reactor_output"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC,
                        RegistryManager.MECHANICAL_CORE_ITEM.get())
                .requires(ModItems.REACTOR_OUTPUT.get())
                .unlockedBy("has_reactor_output", has(ModItems.REACTOR_OUTPUT.get()))
                .save(recipes, atomic("mechanical_core_from_reactor_output"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.REACTOR_PUMP.get())
                .pattern(" U ").pattern("UP ").pattern(" U ")
                .define('U', INTERCHANGEABLE_URANIUM_PLATES)
                .define('P', RegistryManager.MECHANICAL_PUMP_ITEM.get())
                .unlockedBy("has_mechanical_pump", has(RegistryManager.MECHANICAL_PUMP_ITEM.get()))
                .save(recipes, atomic("reactor_pump"));
        ModItems.FALLBACK_HEAT_DIAL.ifPresent(item -> {
            ResourceLocation id = atomic("heat_dial");
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, item.get())
                    .pattern("C").pattern("P").pattern("L")
                    .define('C', Items.COMPASS)
                    .define('P', Items.PAPER)
                    .define('L', forge("ingots/lead"))
                    .unlockedBy("has_reactor_input", has(ModItems.REACTOR_INPUT.get()))
                    .save(recipe -> ConditionalRecipe.builder()
                            .addCondition(new NotCondition(new ModLoadedCondition("aetherworks")))
                            .addRecipe(recipe).build(recipes, id), id);
        });
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC,
                        ModItems.INVERTED_GEOLOGIC_SEPARATOR.get())
                .requires(RegistryManager.GEOLOGIC_SEPARATOR_ITEM.get())
                .unlockedBy("has_geologic_separator", has(RegistryManager.GEOLOGIC_SEPARATOR_ITEM.get()))
                .save(recipes, atomic("inverted_geo_separator"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC,
                        RegistryManager.GEOLOGIC_SEPARATOR_ITEM.get())
                .requires(ModItems.INVERTED_GEOLOGIC_SEPARATOR.get())
                .unlockedBy("has_inverted_separator", has(ModItems.INVERTED_GEOLOGIC_SEPARATOR.get()))
                .save(recipes, atomic("geologic_separator_from_inverted"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CENTRIFUGE_CORE.get(), 2)
                .pattern("M").pattern("M")
                .define('M', RegistryManager.MECHANICAL_CORE_ITEM.get())
                .unlockedBy("has_mechanical_core", has(RegistryManager.MECHANICAL_CORE_ITEM.get()))
                .save(recipes, atomic("centrifuge_core"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC,
                        RegistryManager.MECHANICAL_CORE_ITEM.get())
                .requires(ModItems.CENTRIFUGE_CORE.get())
                .unlockedBy("has_centrifuge_core", has(ModItems.CENTRIFUGE_CORE.get()))
                .save(recipes, atomic("mechanical_core_from_centrifuge_core"));
        centrifuge(recipes, "uranium_pre_enrichment", 100,
                List.of(fluid("embers:molten_uranium", 5), fluid("aetherworks:aether_gas", 3)),
                fluid("atomicembers:pre_enriched_uranium", 1),
                List.of(fluid("atomicembers:uranium_238", 4),
                        fluid("aetherworks:aether_gas_impure", 2)));
        centrifuge(recipes, "uranium_enrichment", 200,
                List.of(fluid("atomicembers:pre_enriched_uranium", 4),
                        fluid("aetherworks:aether_gas", 3)),
                fluid("atomicembers:enriched_uranium", 1),
                List.of(fluid("atomicembers:uranium_238", 3),
                        fluid("aetherworks:aether_gas_impure", 2)));
        centrifuge(recipes, "hot_red_salt_separation", 1200,
                List.of(fluid("atomicembers:hot_red_salt", 100),
                        fluid("aetherworks:aether_gas", 4)),
                fluid("atomicembers:red_salt", 99),
                List.of(fluid("atomicembers:depleted_red_salt", 1),
                        fluid("atomicembers:radiance", 4)));
        fallbackCentrifuge(recipes, "uranium_pre_enrichment_electrum", 100,
                List.of(fluid("embers:molten_uranium", 5),
                        fluid("embers:molten_electrum", 2)),
                fluid("atomicembers:pre_enriched_uranium", 1),
                List.of(fluid("atomicembers:uranium_238", 4)));
        fallbackCentrifuge(recipes, "uranium_enrichment_electrum", 200,
                List.of(fluid("atomicembers:pre_enriched_uranium", 4),
                        fluid("embers:molten_electrum", 2)),
                fluid("atomicembers:enriched_uranium", 1),
                List.of(fluid("atomicembers:uranium_238", 3)));
        fallbackCentrifuge(recipes, "hot_red_salt_separation_electrum", 1200,
                List.of(fluid("atomicembers:hot_red_salt", 100),
                        fluid("embers:molten_electrum", 2)),
                fluid("atomicembers:red_salt", 99),
                List.of(fluid("atomicembers:depleted_red_salt", 1),
                        fluid("atomicembers:radiance", 4)));
        new ReactorHeatingFinished(atomic("reactor_heating/red_salt"),
                fluid("atomicembers:red_salt", 1000),
                fluid("atomicembers:hot_red_salt", 1000), 100).save(recipes);

        MeltingRecipeBuilder.create(Items.REDSTONE)
                .id(atomic("melting/alchemical_redstone_from_dust"))
                .output(ModFluids.ALCHEMICAL_REDSTONE.source().get(), 144)
                .save(recipes);
        MeltingRecipeBuilder.create(Blocks.REDSTONE_BLOCK.asItem())
                .id(atomic("melting/alchemical_redstone_from_block"))
                .output(ModFluids.ALCHEMICAL_REDSTONE.source().get(), 1296)
                .save(recipes);
        MeltingRecipeBuilder.create(ModItems.URANINITE.get())
                .id(atomic("melting/uraninite"))
                .output(RegistryManager.MOLTEN_URANIUM.FLUID.get(), 20)
                .save(recipes);
        MeltingRecipeBuilder.create(forge("ores/redstone"))
                .id(atomic("melting/alchemical_redstone_from_ore"))
                .output(ModFluids.ALCHEMICAL_REDSTONE.source().get(), 1008)
                .bonus(RegistryManager.MOLTEN_URANIUM.FLUID.get(), 16)
                .save(recipes);
        MixingRecipeBuilder.create(ModFluids.RED_SALT.source().get(), 2)
                .id(atomic("mixing/red_salt"))
                .input(ModFluids.ENRICHED_URANIUM.source().get(), 1)
                .input(ModFluids.ALCHEMICAL_REDSTONE.source().get(), 1)
                .save(recipes);
        EmberActivationRecipeBuilder.create(ModItems.TRANSURANIUM_SHARD.get())
                .id(atomic("ember_activation/transuranium_shard")).ember(4000).save(recipes);
        EmberActivationRecipeBuilder.create(ModItems.TRANSURANIUM_CRYSTAL.get())
                .id(atomic("ember_activation/transuranium_crystal")).ember(16000).save(recipes);
        alchemyRecipes(recipes);
        stampingRecipes(recipes);
        aetherworksMetalFormerRecipes(recipes);
        AnvilAugmentRecipeBuilder.create(AtomicEmbersAugments.GEIGER_COUNTER)
                .id(atomic("dawnstone_anvil/geiger_counter_augment"))
                .tool(AugmentIngredient.of(Ingredient.of(embers("augmentables/armors/helmets")),
                        AtomicEmbersAugments.GEIGER_COUNTER, true))
                .input(ModItems.GEIGER_COUNTER.get()).save(recipes);
        radiationProtectionRecipe(recipes, "uranium", ModItems.URANIUM_PLATE.get());
        radiationProtectionRecipe(recipes, "uranium_238", ModItems.URANIUM_238_PLATE.get());
        AnvilAugmentRecipeBuilder.create(AtomicEmbersAugments.UNQUENCHABLE)
                .id(atomic("dawnstone_anvil/unquenchable"))
                .tool(HeatIngredient.of(Ingredient.of(embers("augmentables"))))
                .input(ModItems.DECAY_HEART.get()).save(recipes);
        recipes.accept(new DecayHeartHeatFinished(
                atomic("dawnstone_anvil/decay_heart_heat")));
    }

    private static void alchemyRecipes(Consumer<FinishedRecipe> out) {
        // Rekindled only cares which aspect types are present. Preserve every old aspect
        // whose maximum demand was non-zero and discard the former numeric ranges.
        alchemy(out, "radiant_amulet", ModItems.RADIANT_AMULET.get(), CuriosCompat.EMBER_AMULET.get(),
                List.of(aspect("copper"), aspect("iron"), aspect("lead"), aspect("silver"),
                        aspect("dawnstone"), aspect("uranium")),
                List.of(Ingredient.of(RegistryManager.EMBER_CARTRIDGE.get()),
                        Ingredient.of(ModItems.RADIANT_GEM.get()),
                        Ingredient.of(RegistryManager.EMBER_CARTRIDGE.get()),
                        Ingredient.of(Tags.Items.DYES_PINK)));
        alchemy(out, "enchanted_golden_daisy",
                new ItemStack(ModItems.ENCHANTED_GOLDEN_DAISY.get(), 5),
                Ingredient.of(ModItems.GOLDEN_DAISY.get()),
                List.of(aspect("dawnstone"), aspect("silver")),
                four(Ingredient.of(Tags.Items.INGOTS_GOLD)));
        alchemy(out, "radiant_tyrfing", ModItems.RADIANT_TYRFING.get(), RegistryManager.TYRFING.get(),
                List.of(aspect("iron"), aspect("lead"), aspect("uranium")),
                List.of(Ingredient.of(ModItems.RADIANT_GEM.get()), Ingredient.of(Tags.Items.INGOTS_IRON),
                        Ingredient.of(Tags.Items.INGOTS_IRON), Ingredient.of(forge("ingots/silver"))));
        alchemy(out, "decay_heart", ModItems.DECAY_HEART.get(), RegistryManager.ANCIENT_MOTIVE_CORE.get(),
                List.of(aspect("uranium"), aspect("lead")),
                List.of(Ingredient.of(ModItems.TRANSURANIUM_GEM.get()), Ingredient.of(Tags.Items.INGOTS_IRON),
                        Ingredient.of(Tags.Items.INGOTS_IRON), Ingredient.of(forge("plates/silver"))));

        rune(out, "rune_tychos_quadrant", ModItems.RUNE_TYCHOS_QUADRANT.get(),
                List.of("silver", "dawnstone", "lead"),
                List.of(Ingredient.of(RegistryManager.FLUID_DIAL_ITEM.get()), Ingredient.of(Tags.Items.GLASS),
                        Ingredient.of(Items.REDSTONE), Ingredient.of(Blocks.GLOWSTONE)));
        rune(out, "rune_sifs_sheaf", ModItems.RUNE_SIFS_SHEAF.get(),
                List.of("lead", "copper", "iron"),
                List.of(Ingredient.of(Items.WHEAT), Ingredient.of(Items.CARROT),
                        Ingredient.of(Items.POTATO), Ingredient.of(Items.BEETROOT)));
        rune(out, "rune_bifrost", ModItems.RUNE_BIFROST.get(),
                List.of("iron", "silver", "uranium"),
                List.of(Ingredient.of(Items.FEATHER), Ingredient.of(Items.ENDER_PEARL),
                        Ingredient.of(Items.CHORUS_FRUIT), Ingredient.of(Items.FIREWORK_ROCKET)));
        rune(out, "rune_andvaranaut", ModItems.RUNE_ANDVARANAUT.get(),
                List.of("uranium", "lead", "copper"),
                List.of(Ingredient.of(forge("ingots/lead")), Ingredient.of(Tags.Items.INGOTS_COPPER),
                        Ingredient.of(forge("ingots/silver")), Ingredient.of(Tags.Items.INGOTS_GOLD)));
        rune(out, "rune_idunns_apple", ModItems.RUNE_IDUNNS_APPLE.get(),
                List.of("dawnstone", "copper", "silver"),
                List.of(Ingredient.of(Items.GOLDEN_APPLE), Ingredient.of(Items.GLISTERING_MELON_SLICE),
                        Ingredient.of(RegistryManager.GLIMMER_CRYSTAL.get()),
                        Ingredient.of(ModItems.GOLDEN_DAISY.get())));

        // Embers Rekindled registers the uranium seed but provides no conversion recipe for it.
        alchemy(out, "uranium_crystal_seed", RegistryManager.URANIUM_CRYSTAL_SEED.ITEM.get(),
                EmbersItemTags.CRYSTAL_SEEDS, List.of(aspect("iron"), aspect("uranium")),
                List.of(Ingredient.of(URANIUM_INGOTS), Ingredient.of(URANIUM_INGOTS),
                        Ingredient.of(URANIUM_INGOTS)));
    }

    private static void stampingRecipes(Consumer<FinishedRecipe> out) {
        StampingRecipeBuilder.create(new ItemStack(ModItems.TRANSURANIUM_SHARD.get(), 4))
                .id(atomic("stamping/transuranium_shards"))
                .stamp(Ingredient.EMPTY).input(ModItems.TRANSURANIUM_CRYSTAL.get()).save(out);
        StampingRecipeBuilder.create(ModItems.URANIUM_GLASS.get()).id(atomic("stamping/uranium_glass"))
                .stamp(Ingredient.EMPTY).input(Tags.Items.SAND)
                .fluid(RegistryManager.MOLTEN_URANIUM.FLUID.get(), 4).save(out);
        StampingRecipeBuilder.create(ModItems.URANIUM_GLASS.get()).id(atomic("stamping/uranium_238_glass"))
                .stamp(Ingredient.EMPTY).input(Tags.Items.SAND).fluid(ModFluids.URANIUM_238.source().get(), 4).save(out);

        metalStamping(out, "uranium", RegistryManager.MOLTEN_URANIUM.FLUID.get(),
                ModItems.URANIUM_INGOT.get(), ModItems.URANIUM_PLATE.get(),
                URANIUM_PLATES, ModItems.URANIUM_SHEETMETAL.get());
        metalStamping(out, "uranium_238", ModFluids.URANIUM_238.source().get(),
                ModItems.URANIUM_238_INGOT.get(), ModItems.URANIUM_238_PLATE.get(),
                forge("plates/uranium_238"), ModItems.URANIUM_238_SHEETMETAL.get());
        StampingRecipeBuilder.create(ModItems.URANIUM_ASPECTUS.get())
                .id(atomic("stamping/uranium_aspectus")).stamp(RegistryManager.PLATE_STAMP.get())
                .input(RegistryManager.EMBER_SHARD.get())
                .fluid(RegistryManager.MOLTEN_URANIUM.FLUID.get(), 90).save(out);

        seedStamp(out, "aluminum", forge("storage_blocks/aluminum"), RegistryManager.ALUMINUM_CRYSTAL_SEED.ITEM.get());
        seedStamp(out, "copper", Tags.Items.STORAGE_BLOCKS_COPPER, RegistryManager.COPPER_CRYSTAL_SEED.ITEM.get());
        seedStamp(out, "dawnstone", forge("storage_blocks/dawnstone"), RegistryManager.DAWNSTONE_CRYSTAL_SEED.ITEM.get());
        seedStamp(out, "gold", Tags.Items.STORAGE_BLOCKS_GOLD, RegistryManager.GOLD_CRYSTAL_SEED.ITEM.get());
        seedStamp(out, "iron", Tags.Items.STORAGE_BLOCKS_IRON, RegistryManager.IRON_CRYSTAL_SEED.ITEM.get());
        seedStamp(out, "lead", forge("storage_blocks/lead"), RegistryManager.LEAD_CRYSTAL_SEED.ITEM.get());
        seedStamp(out, "dwarven_mithril", forge("storage_blocks/dwarven_mithril"), RegistryManager.MITHRIL_CRYSTAL_SEED.ITEM.get());
        seedStamp(out, "nickel", forge("storage_blocks/nickel"), RegistryManager.NICKEL_CRYSTAL_SEED.ITEM.get());
        seedStamp(out, "silver", forge("storage_blocks/silver"), RegistryManager.SILVER_CRYSTAL_SEED.ITEM.get());
        seedStamp(out, "tin", forge("storage_blocks/tin"), RegistryManager.TIN_CRYSTAL_SEED.ITEM.get());
        seedStamp(out, "uranium", URANIUM_BLOCKS, RegistryManager.URANIUM_CRYSTAL_SEED.ITEM.get());
    }

    private static void aetherworksMetalFormerRecipes(Consumer<FinishedRecipe> out) {
        metalFormer(out, "transuranium_gem", MetalFormerRecipeBuilder.create(ModItems.TRANSURANIUM_GEM.get())
                .input(AWRegistry.GEM_AETHER.get())
                .fluid(ModFluids.DEPLETED_RED_SALT.source().get(), 100)
                .temperature(600));
        metalFormer(out, "transuranium_shard", MetalFormerRecipeBuilder.create(ModItems.TRANSURANIUM_SHARD.get())
                .input(RegistryManager.EMBER_SHARD.get())
                .fluid(ModFluids.DEPLETED_RED_SALT.source().get(), 4)
                .temperature(0));
        metalFormer(out, "transuranium_crystal", MetalFormerRecipeBuilder.create(ModItems.TRANSURANIUM_CRYSTAL.get())
                .input(RegistryManager.EMBER_CRYSTAL.get())
                .fluid(ModFluids.DEPLETED_RED_SALT.source().get(), 16)
                .temperature(600));
        metalFormer(out, "radiant_gem", MetalFormerRecipeBuilder.create(ModItems.RADIANT_GEM.get())
                .input(ModItems.TRANSURANIUM_GEM.get())
                .fluid(ModFluids.RADIANCE.source().get(), 500)
                .temperature(0));
    }

    private static void metalFormer(Consumer<FinishedRecipe> out, String name,
                                    MetalFormerRecipeBuilder builder) {
        ResourceLocation id = atomic("metal_former/" + name);
        builder.id(id).save(recipe -> ConditionalRecipe.builder()
                .addCondition(new ModLoadedCondition("aetherworks"))
                .addRecipe(recipe)
                .build(out, id));
    }

    private static void metalStamping(Consumer<FinishedRecipe> out, String name, Fluid fluid,
                                      Item ingot, Item plate, TagKey<Item> plateTag, Item sheetmetal) {
        StampingRecipeBuilder.create(ingot).id(atomic("stamping/" + name + "_ingot"))
                .stamp(RegistryManager.INGOT_STAMP.get()).fluid(fluid, 90).save(out);
        StampingRecipeBuilder.create(plate).id(atomic("stamping/" + name + "_plate"))
                .stamp(RegistryManager.PLATE_STAMP.get()).fluid(fluid, 90).save(out);
        StampingRecipeBuilder.create(sheetmetal).id(atomic("stamping/" + name + "_sheetmetal"))
                .stamp(Ingredient.EMPTY).input(plateTag).save(out);
    }

    private static void seedStamp(Consumer<FinishedRecipe> out, String name,
                                  TagKey<Item> block, Item seed) {
        StampingRecipeBuilder.create(seed).id(atomic("stamping/crystal_seed_" + name))
                .stamp(RegistryManager.INGOT_STAMP.get()).input(block)
                .fluid(ModFluids.RADIANCE.source().get(), 100).save(out);
    }

    private static void rune(Consumer<FinishedRecipe> out, String name, Item output,
                             List<String> aspects, List<Ingredient> inputs) {
        alchemy(out, name, output, ModItems.RADIANT_GEM.get(),
                aspects.stream().map(ModRecipes::aspect).toList(), inputs);
    }

    private static void alchemy(Consumer<FinishedRecipe> out, String name, Item output,
                                Item tablet, List<Ingredient> aspects, List<Ingredient> inputs) {
        alchemy(out, name, output, Ingredient.of(tablet), aspects, inputs);
    }

    private static void alchemy(Consumer<FinishedRecipe> out, String name, Item output,
                                TagKey<Item> tablet, List<Ingredient> aspects, List<Ingredient> inputs) {
        alchemy(out, name, output, Ingredient.of(tablet), aspects, inputs);
    }

    private static void alchemy(Consumer<FinishedRecipe> out, String name, Item output,
                                Ingredient tablet, List<Ingredient> aspects, List<Ingredient> inputs) {
        alchemy(out, name, new ItemStack(output), tablet, aspects, inputs);
    }

    private static void alchemy(Consumer<FinishedRecipe> out, String name, ItemStack output,
                                Ingredient tablet, List<Ingredient> aspects, List<Ingredient> inputs) {
        AlchemyRecipeBuilder.create(output).id(atomic("alchemy/" + name)).tablet(tablet)
                .aspects(aspects.toArray(Ingredient[]::new))
                .inputs(inputs.toArray(Ingredient[]::new)).save(out);
    }

    private static Ingredient aspect(String metal) {
        return Ingredient.of(embers("aspectus/" + metal));
    }

    private static List<Ingredient> four(Ingredient ingredient) {
        return List.of(ingredient, ingredient, ingredient, ingredient);
    }

    private static void radiationProtectionRecipe(Consumer<FinishedRecipe> out, String suffix, Item input) {
        AnvilAugmentRecipeBuilder.create(AtomicEmbersAugments.RADIATION_PROTECTION)
                .id(atomic("dawnstone_anvil/radiation_protection_" + suffix))
                .tool(AugmentIngredient.of(Ingredient.of(embers("augmentables/armors")),
                        AtomicEmbersAugments.RADIATION_PROTECTION, true))
                .input(input).save(out);
    }

    private static void tools(Consumer<FinishedRecipe> out, String suffix, TagKey<Item> ingot,
                              Item pickaxe, Item axe, Item sword, Item hoe, Item shovel) {
        shapedTool(out, "pickaxe_" + suffix, pickaxe, ingot, "III", " S ", " S ");
        shapedTool(out, "axe_" + suffix, axe, ingot, "II ", "IS ", " S ");
        shapedTool(out, "sword_" + suffix, sword, ingot, " I ", " I ", " S ");
        shapedTool(out, "hoe_" + suffix, hoe, ingot, "II ", " S ", " S ");
        shapedTool(out, "shovel_" + suffix, shovel, ingot, " I ", " S ", " S ");
    }

    private static void shapedTool(Consumer<FinishedRecipe> out, String id, Item result,
                                   TagKey<Item> ingot, String first, String second, String third) {
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, result)
                .pattern(first).pattern(second).pattern(third)
                .define('I', ingot).define('S', net.minecraftforge.common.Tags.Items.RODS_WOODEN)
                .unlockedBy("has_material", has(ingot))
                .save(out, atomic(id));
    }

    private static void storage(Consumer<FinishedRecipe> out, String suffix,
                                TagKey<Item> ingots, TagKey<Item> nuggets, TagKey<Item> blocks,
                                Item ingot, Item nugget, Item block) {
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, block)
                .pattern("III").pattern("III").pattern("III").define('I', ingots)
                .unlockedBy("has_ingot", has(ingots))
                .save(out, atomic("block_" + suffix + "_from_ingots"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ingot)
                .pattern("NNN").pattern("NNN").pattern("NNN").define('N', nuggets)
                .unlockedBy("has_nugget", has(nuggets))
                .save(out, atomic("ingot_" + suffix + "_from_nuggets"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ingot, 9)
                .requires(blocks).unlockedBy("has_block", has(blocks))
                .save(out, atomic("ingot_" + suffix + "_from_block"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, nugget, 9)
                .requires(ingots).unlockedBy("has_ingot", has(ingots))
                .save(out, atomic("nugget_" + suffix + "_from_ingot"));
    }

    private static ResourceLocation atomic(String path) {
        return ResourceLocation.fromNamespaceAndPath(AtomicEmbers.MOD_ID, path);
    }

    private static void centrifuge(Consumer<FinishedRecipe> out, String name, int duration,
                                   List<FluidEntry> inputs, FluidEntry main,
                                   List<FluidEntry> secondary) {
        ResourceLocation id = atomic("centrifuge/" + name);
        ConditionalRecipe.builder()
                .addCondition(new ModLoadedCondition("aetherworks"))
                .addRecipe(new CentrifugeFinished(id, duration, inputs, main, secondary))
                .build(out, id);
    }

    private static void fallbackCentrifuge(Consumer<FinishedRecipe> out, String name, int duration,
                                           List<FluidEntry> inputs, FluidEntry main,
                                           List<FluidEntry> secondary) {
        ResourceLocation id = atomic("centrifuge/" + name);
        ConditionalRecipe.builder()
                .addCondition(new NotCondition(new ModLoadedCondition("aetherworks")))
                .addRecipe(new CentrifugeFinished(id, duration, inputs, main, secondary))
                .build(out, id);
    }

    private static FluidEntry fluid(String id, int amount) {
        return new FluidEntry(id, amount);
    }

    private record FluidEntry(String id, int amount) {
        JsonObject json() {
            JsonObject json = new JsonObject();
            json.addProperty("fluid", id);
            json.addProperty("amount", amount);
            return json;
        }
    }

    private record CentrifugeFinished(ResourceLocation getId, int duration,
                                      List<FluidEntry> inputs, FluidEntry main,
                                      List<FluidEntry> secondary) implements FinishedRecipe {
        @Override
        public void serializeRecipeData(JsonObject json) {
            json.addProperty("duration", duration);
            json.addProperty("priority", 100);
            JsonArray inputArray = new JsonArray();
            inputs.forEach(input -> inputArray.add(input.json()));
            json.add("inputs", inputArray);
            json.add("main_output", main.json());
            JsonArray secondaryArray = new JsonArray();
            secondary.forEach(output -> secondaryArray.add(output.json()));
            json.add("secondary_outputs", secondaryArray);
        }

        @Override public RecipeSerializer<?> getType() {
            return ModCentrifugeRecipes.SERIALIZER.get();
        }
        @Nullable @Override public JsonObject serializeAdvancement() { return null; }
        @Nullable @Override public ResourceLocation getAdvancementId() { return null; }
    }

    private record ReactorHeatingFinished(ResourceLocation getId, FluidEntry input,
                                           FluidEntry output, int priority) implements FinishedRecipe {
        void save(Consumer<FinishedRecipe> recipes) { recipes.accept(this); }

        @Override public void serializeRecipeData(JsonObject json) {
            json.add("input", input.json());
            json.add("output", output.json());
            json.addProperty("priority", priority);
        }
        @Override public RecipeSerializer<?> getType() { return ModReactorRecipes.SERIALIZER.get(); }
        @Nullable @Override public JsonObject serializeAdvancement() { return null; }
        @Nullable @Override public ResourceLocation getAdvancementId() { return null; }
    }

    private record DecayHeartHeatFinished(ResourceLocation getId) implements FinishedRecipe {
        @Override public void serializeRecipeData(JsonObject json) {
        }
        @Override public RecipeSerializer<?> getType() { return ModAnvilRecipes.DECAY_HEART_HEAT.get(); }
        @Nullable @Override public JsonObject serializeAdvancement() { return null; }
        @Nullable @Override public ResourceLocation getAdvancementId() { return null; }
    }

    private static TagKey<Item> forge(String path) {
        return ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", path));
    }

    private static TagKey<Item> embers(String path) {
        return ItemTags.create(ResourceLocation.fromNamespaceAndPath("embers", path));
    }

    private static TagKey<Item> atomicTag(String path) {
        return ItemTags.create(ResourceLocation.fromNamespaceAndPath(AtomicEmbers.MOD_ID, path));
    }

}
