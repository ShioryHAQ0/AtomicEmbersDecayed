package com.shiory.atomicembers.registry;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraftforge.registries.RegistryObject;
import net.minecraft.world.food.FoodProperties;
import com.shiory.atomicembers.radiation.item.GoldenDaisyItem;
import com.shiory.atomicembers.radiation.item.EnchantedGoldenDaisyItem;
import com.shiory.atomicembers.radiation.item.EnchantedGeigerCounterItem;
import com.shiory.atomicembers.item.RadiantRuneItem;
import com.shiory.atomicembers.item.RadiantTyrfingItem;
import com.shiory.atomicembers.item.FunctionalTooltipItem;
import net.minecraft.world.item.Rarity;
import com.shiory.atomicembers.feature.amulet.RadiantAmuletItem;

import java.util.Optional;

public final class ModItems {
    public static final Optional<RegistryObject<Item>> FALLBACK_HEAT_DIAL =
            ModBlocks.FALLBACK_HEAT_DIAL.map(block -> blockItem("heat_dial", block));
    private static final FoodProperties MEDICINE = new FoodProperties.Builder()
            .nutrition(0).saturationMod(0.0F).alwaysEat().build();
    public static final RegistryObject<Item> GEIGER_COUNTER = ModRegistries.ITEMS.register(
            "geiger_counter", () -> new FunctionalTooltipItem(new Item.Properties().stacksTo(1),
                    "tooltip.atomicembers.geiger_counter"));
    public static final RegistryObject<Item> ENCHANTED_GEIGER_COUNTER = ModRegistries.ITEMS.register(
            "enchanted_geiger_counter", () -> new EnchantedGeigerCounterItem(
                    new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> GOLDEN_DAISY = ModRegistries.ITEMS.register(
            "golden_daisy", () -> new GoldenDaisyItem(new Item.Properties().food(MEDICINE),
                    0.95D, 20 * 60, 0));
    public static final RegistryObject<Item> ENCHANTED_GOLDEN_DAISY = ModRegistries.ITEMS.register(
            "enchanted_golden_daisy", () -> new EnchantedGoldenDaisyItem(
                    new Item.Properties().food(MEDICINE)));
    public static final RegistryObject<Item> URANIUM_INGOT = material("ingot_uranium");
    public static final RegistryObject<Item> URANIUM_NUGGET = material("nugget_uranium");
    public static final RegistryObject<Item> URANIUM_PLATE = ModRegistries.ITEMS.register(
            "plate_uranium", () -> new FunctionalTooltipItem(new Item.Properties(),
                    "tooltip.atomicembers.uranium_plate.protection"));
    public static final RegistryObject<Item> URANIUM_ASPECTUS = material("aspectus_uranium");
    public static final RegistryObject<Item> URANINITE = material("uraninite");
    public static final RegistryObject<Item> URANIUM_238_INGOT = material("ingot_uranium_238");
    public static final RegistryObject<Item> URANIUM_238_NUGGET = material("nugget_uranium_238");
    public static final RegistryObject<Item> URANIUM_238_PLATE = ModRegistries.ITEMS.register(
            "plate_uranium_238", () -> new FunctionalTooltipItem(new Item.Properties(),
                    "tooltip.atomicembers.uranium_plate.protection"));
    public static final RegistryObject<Item> TRANSURANIUM_GEM = material("gem_transuranium");
    public static final RegistryObject<Item> TRANSURANIUM_SHARD = ModRegistries.ITEMS.register(
            "shard_transuranium", () -> new FunctionalTooltipItem(new Item.Properties(),
                    "tooltip.atomicembers.shard_transuranium.value"));
    public static final RegistryObject<Item> TRANSURANIUM_CRYSTAL = ModRegistries.ITEMS.register(
            "crystal_transuranium", () -> new FunctionalTooltipItem(new Item.Properties(),
                    "tooltip.atomicembers.crystal_transuranium.value"));
    public static final RegistryObject<Item> RADIANT_GEM = material("gem_radiant");
    public static final RegistryObject<Item> RADIANT_TYRFING = ModRegistries.ITEMS.register(
            "radiant_tyrfing", () -> new RadiantTyrfingItem(ModTiers.RADIANT_TYRFING,
                    new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> RADIANT_AMULET = ModRegistries.ITEMS.register(
            "radiant_amulet", () -> new RadiantAmuletItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> RUNE_TYCHOS_QUADRANT = rune("rune_tychos_quadrant");
    public static final RegistryObject<Item> RUNE_SIFS_SHEAF = rune("rune_sifs_sheaf");
    public static final RegistryObject<Item> RUNE_BIFROST = rune("rune_bifrost");
    public static final RegistryObject<Item> RUNE_ANDVARANAUT = rune("rune_andvaranaut");
    public static final RegistryObject<Item> RUNE_IDUNNS_APPLE = rune("rune_idunns_apple");
    public static final RegistryObject<Item> DECAY_HEART = ModRegistries.ITEMS.register(
            "decay_heart", () -> new FunctionalTooltipItem(new Item.Properties(),
                    "tooltip.atomicembers.decay_heart.heat",
                    "tooltip.atomicembers.decay_heart.unquenchable"));
    public static final RegistryObject<Item> URANIUM_PICKAXE = ModRegistries.ITEMS.register(
            "pickaxe_uranium", () -> new PickaxeItem(ModTiers.URANIUM, 1, -2.8F, new Item.Properties()));
    public static final RegistryObject<Item> URANIUM_AXE = ModRegistries.ITEMS.register(
            "axe_uranium", () -> new AxeItem(ModTiers.URANIUM, 6.0F, -3.1F, new Item.Properties()));
    public static final RegistryObject<Item> URANIUM_SWORD = ModRegistries.ITEMS.register(
            "sword_uranium", () -> new SwordItem(ModTiers.URANIUM, 3, -2.4F, new Item.Properties()));
    public static final RegistryObject<Item> URANIUM_HOE = ModRegistries.ITEMS.register(
            "hoe_uranium", () -> new HoeItem(ModTiers.URANIUM, -3, 0.0F, new Item.Properties()));
    public static final RegistryObject<Item> URANIUM_SHOVEL = ModRegistries.ITEMS.register(
            "shovel_uranium", () -> new ShovelItem(ModTiers.URANIUM, 1.5F, -3.0F, new Item.Properties()));
    public static final RegistryObject<Item> URANIUM_238_PICKAXE = ModRegistries.ITEMS.register(
            "pickaxe_uranium_238", () -> new PickaxeItem(ModTiers.URANIUM_238, 1, -2.8F, new Item.Properties()));
    public static final RegistryObject<Item> URANIUM_238_AXE = ModRegistries.ITEMS.register(
            "axe_uranium_238", () -> new AxeItem(ModTiers.URANIUM_238, 6.0F, -3.1F, new Item.Properties()));
    public static final RegistryObject<Item> URANIUM_238_SWORD = ModRegistries.ITEMS.register(
            "sword_uranium_238", () -> new SwordItem(ModTiers.URANIUM_238, 3, -2.4F, new Item.Properties()));
    public static final RegistryObject<Item> URANIUM_238_HOE = ModRegistries.ITEMS.register(
            "hoe_uranium_238", () -> new HoeItem(ModTiers.URANIUM_238, -3, 0.0F, new Item.Properties()));
    public static final RegistryObject<Item> URANIUM_238_SHOVEL = ModRegistries.ITEMS.register(
            "shovel_uranium_238", () -> new ShovelItem(ModTiers.URANIUM_238, 1.5F, -3.0F, new Item.Properties()));

    public static final RegistryObject<Item> URANIUM_BLOCK = blockItem("block_uranium", ModBlocks.URANIUM_BLOCK);
    public static final RegistryObject<Item> URANIUM_238_BLOCK = blockItem(
            "block_uranium_238", ModBlocks.URANIUM_238_BLOCK);
    public static final RegistryObject<Item> URANIUM_SHEETMETAL = blockItem(
            "sheetmetal_uranium", ModBlocks.URANIUM_SHEETMETAL);
    public static final RegistryObject<Item> URANIUM_238_SHEETMETAL = blockItem(
            "sheetmetal_uranium_238", ModBlocks.URANIUM_238_SHEETMETAL);
    public static final RegistryObject<Item> URANIUM_GLASS = blockItem(
            "glass_uranium", ModBlocks.URANIUM_GLASS);
    public static final RegistryObject<Item> URANIUM_ORE = blockItem("ore_uranium", ModBlocks.URANIUM_ORE);
    public static final RegistryObject<Item> GRANITE_QUARTZ_ORE = blockItem(
            "ore_quartz_granite", ModBlocks.GRANITE_QUARTZ_ORE);
    public static final RegistryObject<Item> RTG = blockItem("rtg", ModBlocks.RTG);
    public static final RegistryObject<Item> CENTRIFUGE_CORE = blockItem(
            "centrifuge_core", ModBlocks.CENTRIFUGE_CORE);
    public static final RegistryObject<Item> INVERTED_GEOLOGIC_SEPARATOR = blockItem(
            "geo_separator_inverted", ModBlocks.INVERTED_GEOLOGIC_SEPARATOR);
    public static final RegistryObject<Item> REACTOR_INPUT = blockItem("reactor_input", ModBlocks.REACTOR_INPUT);
    public static final RegistryObject<Item> REACTOR_OUTPUT = blockItem("reactor_output", ModBlocks.REACTOR_OUTPUT);
    public static final RegistryObject<Item> REACTOR_MEMBER = blockItem("reactor_member", ModBlocks.REACTOR_MEMBER);
    public static final RegistryObject<Item> REACTOR_PUMP = blockItem("reactor_pump", ModBlocks.REACTOR_PUMP);

    private ModItems() {
    }

    public static void init() {
    }

    private static RegistryObject<Item> material(String id) {
        return ModRegistries.ITEMS.register(id, () -> new Item(new Item.Properties()));
    }

    private static RegistryObject<Item> rune(String id) {
        return ModRegistries.ITEMS.register(id, () -> new RadiantRuneItem(id, new Item.Properties()));
    }

    private static RegistryObject<Item> blockItem(String id, RegistryObject<? extends net.minecraft.world.level.block.Block> block) {
        return ModRegistries.ITEMS.register(id, () -> new BlockItem(block.get(), new Item.Properties()));
    }
}
