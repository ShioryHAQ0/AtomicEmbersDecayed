package com.shiory.atomicembers.registry;

import java.util.List;

/**
 * Stable registry paths recovered from Atomic Embers 1.12.2.
 *
 * <p>This catalog deliberately contains strings rather than registry objects. It is the migration
 * contract used by the individual content registrars as they are implemented.</p>
 */
public final class ContentIds {
    public static final List<String> LEGACY_FLUIDS = List.of(
            "uranium",
            "uranium_238",
            "pre_enriched_uranium",
            "enriched_uranium",
            "red_salt",
            "hot_red_salt",
            "depleted_red_salt",
            "radiance"
    );

    public static final List<String> LEGACY_BLOCKS = List.of(
            "uranium",
            "uranium_238",
            "pre_enriched_uranium",
            "enriched_uranium",
            "red_salt",
            "hot_red_salt",
            "depleted_red_salt",
            "radiance",
            "block_uranium",
            "block_uranium_238",
            "sheetmetal_uranium",
            "sheetmetal_uranium_238",
            "glass_uranium",
            "ore_uranium",
            "ore_quartz_granite",
            "seed_uranium",
            "reactor_input",
            "reactor_output",
            "reactor_member",
            "reactor_pump",
            "heat_dial",
            "geo_separator_inverted",
            "rtg"
    );

    public static final List<String> LEGACY_ITEMS = List.of(
            "ingot_uranium",
            "nugget_uranium",
            "plate_uranium",
            "aspectus_uranium",
            "uraninite",
            "geiger_counter",
            "golden_daisy",
            "enchanted_golden_daisy",
            "pickaxe_uranium",
            "axe_uranium",
            "sword_uranium",
            "hoe_uranium",
            "shovel_uranium",
            "ingot_uranium_238",
            "nugget_uranium_238",
            "plate_uranium_238",
            "pickaxe_uranium_238",
            "axe_uranium_238",
            "sword_uranium_238",
            "hoe_uranium_238",
            "shovel_uranium_238",
            "radiant_tyrfing",
            "shard_transuranium",
            "crystal_transuranium",
            "gem_transuranium",
            "gem_radiant",
            "radiant_amulet",
            "rune_tychos_quadrant",
            "rune_sifs_sheaf",
            "rune_bifrost",
            "rune_andvaranaut",
            "rune_idunns_apple",
            "decay_heart"
    );

    public static final List<String> LEGACY_BLOCK_ENTITY_TYPES = List.of(
            "reactor_input",
            "reactor_output",
            "reactor_member",
            "reactor_pump",
            "heat_dial",
            "geo_separator_inverted",
            "rtg_bottom",
            "rtg_top"
    );

    public static final String RADIATION_WARD = "radiation_ward";

    public static final String CENTRIFUGE_CORE = "centrifuge_core";
    public static final String CENTRIFUGE_CORE_BLOCK_ENTITY = "centrifuge_core";
    public static final String CENTRIFUGING_RECIPE_TYPE = "centrifuging";
    public static final String CENTRIFUGING_RECIPE_SERIALIZER = "centrifuging";

    private ContentIds() {
    }
}
