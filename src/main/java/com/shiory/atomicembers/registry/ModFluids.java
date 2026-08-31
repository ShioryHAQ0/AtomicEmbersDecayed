package com.shiory.atomicembers.registry;

import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.fluid.AtomicFluidType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

public final class ModFluids {
    public static final FluidFamily URANIUM_238 = molten("uranium_238", "molten_uranium", 1500);
    public static final FluidFamily PRE_ENRICHED_URANIUM = molten(
            "pre_enriched_uranium", "molten_pre_enriched_uranium", 1500);
    public static final FluidFamily ENRICHED_URANIUM = molten(
            "enriched_uranium", "molten_enriched_uranium", 1500);
    public static final FluidFamily RED_SALT = molten("red_salt", "molten_red_salt", 600);
    public static final FluidFamily HOT_RED_SALT = molten("hot_red_salt", "molten_red_salt", 750);
    public static final FluidFamily DEPLETED_RED_SALT = molten(
            "depleted_red_salt", "molten_depleted_red_salt", 600);
    public static final FluidFamily ALCHEMICAL_REDSTONE = molten(
            "alchemical_redstone", "alchemic_slurry", 900);
    public static final FluidFamily RADIANCE = register(
            "radiance", "molten_pre_enriched_uranium", 300, 1000, 1000,
            0xB3FFFFFF, 2, 4, 1, false);

    public static final List<FluidFamily> ALL = List.of(
            URANIUM_238, PRE_ENRICHED_URANIUM, ENRICHED_URANIUM,
            RED_SALT, HOT_RED_SALT, DEPLETED_RED_SALT, ALCHEMICAL_REDSTONE, RADIANCE);
    public static final List<FluidFamily> MOLTEN = List.of(
            URANIUM_238, PRE_ENRICHED_URANIUM, ENRICHED_URANIUM,
            RED_SALT, HOT_RED_SALT, DEPLETED_RED_SALT, ALCHEMICAL_REDSTONE);

    private ModFluids() {
    }

    public static void init() {
    }

    private static FluidFamily molten(String id, String texture, int temperature) {
        return register(id, texture, temperature, 2000, 6000,
                0xFFFFFFFF, 30, 4, 2, true);
    }

    private static FluidFamily register(String id, String texture, int temperature,
                                        int density, int viscosity, int tint, int tickRate,
                                        int slopeDistance, int levelDecrease, boolean lavaLike) {
        ResourceLocation still = AtomicEmbers.id("block/" + texture + "_still");
        ResourceLocation flowingTexture = AtomicEmbers.id("block/" + texture + "_flowing");
        RegistryObject<FluidType> type = ModRegistries.FLUID_TYPES.register(id,
                () -> new AtomicFluidType(FluidType.Properties.create()
                        .temperature(temperature).density(density).viscosity(viscosity)
                        .lightLevel(15), still, flowingTexture, tint));

        FluidFamily family = new FluidFamily(id, type);
        family.source = ModRegistries.FLUIDS.register(id,
                () -> new ForgeFlowingFluid.Source(family.properties()));
        family.flowing = ModRegistries.FLUIDS.register(id + "_flowing",
                () -> new ForgeFlowingFluid.Flowing(family.properties()));
        family.block = ModRegistries.BLOCKS.register(id,
                () -> new LiquidBlock(family.source,
                        BlockBehaviour.Properties.copy(lavaLike ? Blocks.LAVA : Blocks.WATER)
                                .lightLevel(state -> 15).noLootTable()));
        family.bucket = ModRegistries.ITEMS.register(id + "_bucket",
                () -> new BucketItem(family.source,
                        new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
        family.tickRate = tickRate;
        family.slopeDistance = slopeDistance;
        family.levelDecrease = levelDecrease;
        return family;
    }

    public static final class FluidFamily {
        private final String id;
        private final RegistryObject<FluidType> type;
        private RegistryObject<FlowingFluid> source;
        private RegistryObject<FlowingFluid> flowing;
        private RegistryObject<LiquidBlock> block;
        private RegistryObject<Item> bucket;
        private int tickRate;
        private int slopeDistance;
        private int levelDecrease;

        private FluidFamily(String id, RegistryObject<FluidType> type) {
            this.id = id;
            this.type = type;
        }

        private ForgeFlowingFluid.Properties properties() {
            return new ForgeFlowingFluid.Properties(type, source, flowing)
                    .block(block).bucket(bucket).tickRate(tickRate)
                    .slopeFindDistance(slopeDistance).levelDecreasePerBlock(levelDecrease);
        }

        public String id() { return id; }
        public RegistryObject<FluidType> type() { return type; }
        public RegistryObject<FlowingFluid> source() { return source; }
        public RegistryObject<FlowingFluid> flowing() { return flowing; }
        public RegistryObject<LiquidBlock> block() { return block; }
        public RegistryObject<Item> bucket() { return bucket; }
    }
}
