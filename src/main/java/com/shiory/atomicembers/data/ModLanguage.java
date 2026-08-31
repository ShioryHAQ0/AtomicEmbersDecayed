package com.shiory.atomicembers.data;

import com.shiory.atomicembers.AtomicEmbers;
import com.shiory.atomicembers.registry.ModBlocks;
import com.shiory.atomicembers.registry.ModItems;
import com.shiory.atomicembers.registry.ModFluids;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.LanguageProvider;

public final class ModLanguage extends LanguageProvider {
    public ModLanguage(PackOutput output) {
        super(output, AtomicEmbers.MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add("itemGroup.atomicembers", "Atomic Embers");
        advancement("root", "Atomic Embers",
                "Begin with uranium, radiation, and molten salt to explore new uses for Ember alchemy.");
        advancement("same_as_diamond", "As Tough as Diamond!",
                "Process uraninite into uranium. Uranium tools can mine at diamond level.");
        advancement("collector", "Collector I",
                "Craft a Mixing Centrifuge Core from Mechanical Cores, then use it to build a multi-output centrifuge.");
        advancement("collector_ii", "Collector II",
                "Obtain an Inverted Geologic Separator and attach it to a Mixing Centrifuge to collect fluid byproducts.");
        advancement("philosophers_reactor", "Philosopher's Reactor",
                "Assemble a molten salt reactor to heat Red Salt and turn reactor power into Ember.");
        advancement("metallic_taste", "A Metallic Taste",
                "Reach 40% of the radiation limit. Use a Geiger Counter, protection, and Golden Daisies to stay safe.");
        advancement("radiation_guard", "Radiation Ward",
                "Eat a Golden Daisy to reduce accumulated dose and temporarily resist incoming radiation.");
        advancement("trembling", "It's Shivering!",
                "Separate Depleted Red Salt in a Mixing Centrifuge to obtain valuable transuranium material.");
        advancement("alchemys_final_work", "The Last Work of Alchemy",
                "Create a Radiant Amulet, stack runes inside it, and supply Ember to empower their effects.");
        advancement("perpetual_energy", "Perpetual Energy",
                "Create a Heart of Decay and apply it on a Dawnstone Anvil to empower heated equipment.");
        addItem(ModItems.GEIGER_COUNTER, "Geiger Counter");
        addItem(ModItems.ENCHANTED_GEIGER_COUNTER, "Enchanted Geiger Counter");
        addItem(ModItems.GOLDEN_DAISY, "Golden Daisy");
        addItem(ModItems.ENCHANTED_GOLDEN_DAISY, "Enchanted Golden Daisy");
        add("tooltip.atomicembers.geiger_counter",
                "Carry or wear as a charm to display radiation rate and targeted fluid radiation.");
        add("tooltip.atomicembers.enchanted_geiger_counter",
                "Displays radiation rate, targeted fluid radiation, and accumulated dose.");
        add("tooltip.atomicembers.golden_daisy",
                "Consumes to remove 5% of accumulated dose and grants 20% radiation protection for 1 minute.");
        add("tooltip.atomicembers.enchanted_golden_daisy",
                "Consumes to remove 20% of accumulated dose and grants 80% radiation protection for 5 minutes.");
        addEffect(com.shiory.atomicembers.registry.ModEffects.RADIATION_WARD, "Radiation Ward");
        add("tooltip.atomicembers.item_radiation", "Radiation per item: %s mrad/s");
        add("tooltip.atomicembers.stack_radiation", "Stack radiation: %s mrad/s");
        addItem(ModItems.URANIUM_INGOT, "Uranium Ingot");
        addItem(ModItems.URANIUM_NUGGET, "Uranium Nugget");
        addItem(ModItems.URANIUM_PLATE, "Uranium Plate");
        add("tooltip.atomicembers.uranium_plate.protection",
                "Applies slotless Radiation Protection to armor on a Dawnstone Anvil.");
        addItem(ModItems.URANIUM_ASPECTUS, "Uranium Aspectus");
        addItem(ModItems.URANINITE, "Uraninite");
        addItem(ModItems.URANIUM_238_INGOT, "Uranium-238 Ingot");
        addItem(ModItems.URANIUM_238_NUGGET, "Uranium-238 Nugget");
        addItem(ModItems.URANIUM_238_PLATE, "Uranium-238 Plate");
        addItem(ModItems.TRANSURANIUM_GEM, "Transuranium Gem");
        addItem(ModItems.TRANSURANIUM_SHARD, "Transuranium Shard");
        addItem(ModItems.TRANSURANIUM_CRYSTAL, "Transuranium Crystal");
        add("tooltip.atomicembers.shard_transuranium.value", "Ember yield: 4,000");
        add("tooltip.atomicembers.crystal_transuranium.value", "Ember yield: 16,000");
        addItem(ModItems.RADIANT_GEM, "Radiant Gem");
        addItem(ModItems.RADIANT_TYRFING, "Radiant Tyrfing");
        addItem(ModItems.RADIANT_AMULET, "Radiant Amulet");
        add("tooltip.atomicembers.radiant_amulet.runes",
                "Stores three stacks of runes; rune effects stack.");
        add("tooltip.atomicembers.radiant_amulet.open",
                "Right-click, or press the amulet key while worn, to open.");
        add("key.atomicembers.open_radiant_amulet", "Open Radiant Amulet");
        addItem(ModItems.RUNE_TYCHOS_QUADRANT, "Tycho's Quadrant Rune");
        addItem(ModItems.RUNE_SIFS_SHEAF, "Sif's Sheaf Rune");
        addItem(ModItems.RUNE_BIFROST, "Bifrost Rune");
        addItem(ModItems.RUNE_ANDVARANAUT, "Andvaranaut Rune");
        addItem(ModItems.RUNE_IDUNNS_APPLE, "Idunn's Apple Rune");
        addItem(ModItems.DECAY_HEART, "Heart of Decay");
        add("tooltip.atomicembers.decay_heart.heat",
                "Heat level 0: adds 500 heat on a Dawnstone Anvil.");
        add("tooltip.atomicembers.decay_heart.unquenchable",
                "Heat level 1 or higher: applies Unquenchable in an available augment slot.");
        add("tooltip.atomicembers.radiant_tyrfing",
                "Before the strike lands, removes 10% of the target's current health.");
        add("tooltip.atomicembers.rune_tychos_quadrant.1", "Extends the wearer's reach.");
        add("tooltip.atomicembers.rune_sifs_sheaf.1", "Brings abundance to the wearer.");
        add("tooltip.atomicembers.rune_bifrost.1", "Opens a path through the sky.");
        add("tooltip.atomicembers.rune_andvaranaut.1", "Transmutes suffering into strength.");
        add("tooltip.atomicembers.rune_idunns_apple.1", "Strengthens the wearer's vitality.");
        add("embers.tooltip.augment.atomicembers.geiger_counter", "Radiation Detection");
        add("embers.tooltip.augment.atomicembers.radiation_protection", "Radiation Protection");
        add("embers.tooltip.augment.atomicembers.unquenchable", "Unquenchable %s");
        addItem(ModItems.URANIUM_PICKAXE, "Uranium Pickaxe");
        addItem(ModItems.URANIUM_AXE, "Uranium Axe");
        addItem(ModItems.URANIUM_SWORD, "Uranium Sword");
        addItem(ModItems.URANIUM_HOE, "Uranium Hoe");
        addItem(ModItems.URANIUM_SHOVEL, "Uranium Shovel");
        addItem(ModItems.URANIUM_238_PICKAXE, "Uranium-238 Pickaxe");
        addItem(ModItems.URANIUM_238_AXE, "Uranium-238 Axe");
        addItem(ModItems.URANIUM_238_SWORD, "Uranium-238 Sword");
        addItem(ModItems.URANIUM_238_HOE, "Uranium-238 Hoe");
        addItem(ModItems.URANIUM_238_SHOVEL, "Uranium-238 Shovel");
        addBlock(ModBlocks.URANIUM_BLOCK, "Uranium Block");
        addBlock(ModBlocks.URANIUM_238_BLOCK, "Uranium-238 Block");
        addBlock(ModBlocks.URANIUM_SHEETMETAL, "Uranium Sheetmetal");
        addBlock(ModBlocks.URANIUM_238_SHEETMETAL, "Uranium-238 Sheetmetal");
        addBlock(ModBlocks.URANIUM_GLASS, "Uranium Glass");
        addBlock(ModBlocks.URANIUM_ORE, "Uranium Ore");
        addBlock(ModBlocks.GRANITE_QUARTZ_ORE, "Granite Quartz Ore");
        addBlock(ModBlocks.RTG, "Radioisotope Thermoelectric Generator");
        addBlock(ModBlocks.CENTRIFUGE_CORE, "Mixing Centrifuge Core");
        addBlock(ModBlocks.INVERTED_GEOLOGIC_SEPARATOR, "Inverted Geologic Separator");
        addBlock(ModBlocks.REACTOR_INPUT, "Molten Salt Reactor Input");
        addBlock(ModBlocks.REACTOR_OUTPUT, "Molten Salt Reactor Output");
        addBlock(ModBlocks.REACTOR_MEMBER, "Formed Molten Salt Reactor");
        addBlock(ModBlocks.REACTOR_PUMP, "Molten Salt Reactor Pump");
        add("tooltip.atomicembers.reactor_pump.header", "Reactor Component");
        add("tooltip.atomicembers.reactor_pump.description",
                "Provides %s mB/s flow while supplied with Ember and enabled by redstone.");
        add("tooltip.atomicembers.reactor_pump.compatible", "Compatible with:");
        add("tooltip.atomicembers.reactor_pump.compatible.reactor", " Molten Salt Reactor ports");
        add("block.atomicembers.heat_dial", "Heat Gauge");
        add("tooltip.atomicembers.heat_dial", "Core temperature: %s / %s C");
        add("message.atomicembers.reactor_accident",
                "Reactor accident at [%s, %s, %s]!");
        add("manual.atomicembers.previous", "Previous");
        add("manual.atomicembers.next", "Next");
        add("key.atomicembers.open_reactor_manual", "Open Machine Tutorial");
        add("key.categories.atomicembers", "Atomic Embers");
        add("tooltip.atomicembers.reactor_input.role",
                "The controller and fuel input port of a molten salt reactor.");
        add("tooltip.atomicembers.reactor_input.manual",
                "Hover this item and press [%s] to open the reactor manual.");
        add("tooltip.atomicembers.centrifuge_core.role",
                "The controller, Ember input, and main output of a mixing centrifuge.");
        add("tooltip.atomicembers.centrifuge_core.manual",
                "Hover this item and press [%s] to open the centrifuge tutorial.");
        add("manual.atomicembers.centrifuge.layer", "Structure layer %s / 3");
        add("manual.atomicembers.centrifuge.structure.legend", "Components");
        add("manual.atomicembers.centrifuge.structure.core", "Centrifuge Core x1");
        add("manual.atomicembers.centrifuge.structure.mixer", "Mixer Centrifuge x1");
        add("manual.atomicembers.centrifuge.structure.vessels", "Fluid Vessels x4");
        add("manual.atomicembers.centrifuge.structure.separators", "Separators x0-8");
        add("manual.atomicembers.centrifuge.page.overview.title", "Mixing Centrifuge");
        add("manual.atomicembers.centrifuge.page.overview.body",
                "The mixing centrifuge upgrades an Embers mixer into a timed processing machine. It can run dedicated multi-output recipes as well as ordinary Embers mixer recipes; ordinary mixer recipes take 1 second. Inputs are accepted before processing begins, and products are produced only when processing finishes.");
        add("manual.atomicembers.centrifuge.page.structure.title", "Building the Structure");
        add("manual.atomicembers.centrifuge.page.structure.body",
                "Place the core above the mixer, surround the lower mixer block with four Fluid Vessels, then strike the core with a Tinker's Hammer. Either kind of Geologic Separator may optionally occupy the four side positions on both upper layers.");
        add("manual.atomicembers.centrifuge.page.inputs.title", "Supplying Fluids");
        add("manual.atomicembers.centrifuge.page.inputs.body",
                "The four Fluid Vessels form one input pool. Before a recipe starts, every required extraction is simulated; fluids are consumed only if the complete plan succeeds. When the same fluid spans several Vessels, extraction follows a fixed x, then z, then y coordinate order.");
        add("manual.atomicembers.centrifuge.page.processing.title", "Processing");
        add("manual.atomicembers.centrifuge.page.processing.body",
                "Each recipe has its own processing time. The core consumes %1$s Ember per tick while working. Once inputs have been accepted, structure or fluid changes do not cancel the job; only insufficient Ember pauses it. Restore Ember to continue from the current progress.");
        add("manual.atomicembers.centrifuge.page.outputs.title", "Products and Separators");
        add("manual.atomicembers.centrifuge.page.outputs.body",
                "The main product is available only through the core. Each secondary product is assigned whole to one optional separator when the job starts. A destroyed or invalid target may be replaced by another available separator, but a merely full target remains blocked. Pending products are retained and consume no Ember.");
        add("manual.atomicembers.centrifuge.page.overclock.title", "Overclocking");
        add("manual.atomicembers.centrifuge.page.overclock.body",
                "If the input pool contains enough material for at least %2$s executions when a job starts, overclocking activates automatically. Processing speed and Ember consumption are both multiplied by %3$s. Only the current execution's ingredients are consumed.");
        add("manual.atomicembers.centrifuge.page.status.title", "Status and Troubleshooting");
        add("manual.atomicembers.centrifuge.page.status.body",
                "The core stores up to %4$s Ember and 8,000 mB of main product. Jade can show the current output, remaining progress in seconds, overclocking, and the reason an idle machine cannot start. Check structure, recipe inputs, Ember, the core output, and separator capacity in that order.");
        add("atomicembers.research.page.radiant_amulet", "Radiant Amulet");
        add("atomicembers.research.page.radiant_amulet.title", "Alchemy's Final Work");
        add("atomicembers.research.page.radiant_amulet.tags",
                "Radiant;Amulet;Rune;Ember;Curio;Jewelry;");
        add("atomicembers.research.page.radiant_amulet.desc",
                "The Ember Amulet proved that jewelry could shape Ember use. The Radiant Amulet carries that idea further: it stores 12,000 Ember and holds three stacks of runes. More copies of a rune strengthen its effect, drawing Ember from the amulet. The runes shown above grant reach, sustenance, flight, transmutation of harmful effects, and vitality.");
        add("atomicembers.research.page.radiant_tyrfing", "Radiant Tyrfing");
        add("atomicembers.research.page.radiant_tyrfing.title", "A Light Beyond the Blade");
        add("atomicembers.research.page.radiant_tyrfing.tags",
                "Radiant;Tyrfing;Sword;Weapon;Alchemy;");
        add("atomicembers.research.page.radiant_tyrfing.desc",
                "Tyrfing was already a weapon that made armor betray its wearer. Reworking it with radiant material pushes that principle into living flesh: before an ordinary strike lands, the blade removes 10% of the target's current health. The remaining strike retains Tyrfing's unusual response to armor.");
        add("manual.atomicembers.reactor.layer", "Structure layer %s/3");
        add("manual.atomicembers.reactor.variant.standard", "Standard Reactor");
        add("manual.atomicembers.reactor.variant.apprentice", "Apprentice Reactor");
        add("manual.atomicembers.reactor.materials", "Required Materials");
        add("manual.atomicembers.reactor.page.overview.title", "Molten Salt Reactor");
        add("manual.atomicembers.reactor.page.overview.body",
                "The reactor circulates Molten Red Salt through its core, producing Hot Red Salt and Ember. The Standard reactor is steadier and safer; the Apprentice reactor uses cheaper sheetmetal but is more demanding to control.");
        add("manual.atomicembers.reactor.page.structure.title", "Structure");
        add("manual.atomicembers.reactor.page.structure.body",
                "Uranium and Uranium-238 versions of the shown blocks are interchangeable. The Vessel below the output is optional. Strike either port with the Tinker's Hammer to assemble or disassemble.");
        add("manual.atomicembers.reactor.page.ports.title", "Fuel and Outputs");
        add("manual.atomicembers.reactor.page.ports.body",
                "The input accepts only Molten Red Salt. Hot Red Salt leaves through the output port. Unheated Red Salt leaves through a fluid container directly below the output port. Keep both destinations clear so fuel can circulate.");
        add("manual.atomicembers.reactor.page.pumps.title", "Reactor Pumps");
        add("manual.atomicembers.reactor.page.pumps.body",
                "A pump must face an input/output port, or a correctly oriented Mechanical Core attached to one. Supply Ember, then apply a redstone signal to switch the pump on. Each working pump provides %2$s mB/s; inactive pumps do not consume Ember.");
        add("manual.atomicembers.reactor.page.ember.title", "Generating Ember");
        add("manual.atomicembers.reactor.page.ember.body",
                "Once the reactor is hot enough, circulating fuel produces Ember. On a formed reactor, the blocks shown as Dawnstone in the Standard diagram—or the matching sheetmetal blocks in the Apprentice diagram—act as Ember output points.");
        add("manual.atomicembers.reactor.page.ember.heat_gauge",
                "A heat gauge attached to any of these same positions reads the reactor temperature.");
        add("manual.atomicembers.reactor.page.heating.title", "Heating Salt");
        add("manual.atomicembers.reactor.page.heating.body",
                "A cold reactor does not heat itself while idle. Before 600 C, circulate Molten Red Salt to warm the core. Lower temperatures use fuel more efficiently, while higher temperatures produce Hot Red Salt faster. Heat exchange becomes less efficient as flow increases.");
        add("manual.atomicembers.reactor.page.operation.title", "Operating Advice");
        add("manual.atomicembers.reactor.page.operation.body",
                "Stable operation is a balance between temperature and flow. Whenever possible, keep the reactor running until its fuel is exhausted. If you must shut it down early, reduce flow gradually instead of stopping every pump at once. The Mixing Centrifuge can process Hot Red Salt back into Red Salt.");
        add("manual.atomicembers.reactor.page.safety.title", "Safety and Troubleshooting");
        add("manual.atomicembers.reactor.page.safety.body",
                "Standard reactor: pumps may fail above %10$s C; an accident begins at %11$s C. Apprentice reactor: pumps may fail above %13$s C; an accident begins at %14$s C. The Standard reactor has greater heat capacity and a higher safety factor. The Apprentice reactor has less of both, so it changes temperature faster and is harder to control. Pump failure can leak radioactive fuel. An accident empties fuel and Ember, releases radiation, and breaks apart the structure.");
        add("message.atomicembers.reactor_overheated",
                "Reactor at [%s, %s, %s] is overheating! Core temperature: %.1f °C");
        add("jade.atomicembers.reactor.temperature", "Core temperature: %s / %s °C");
        add("jade.atomicembers.reactor.power", "Reactor power: %s");
        add("jade.atomicembers.reactor.ember", "Ember buffer: %s");
        add("jade.atomicembers.reactor.flow", "Flow: %s mB/s");
        add("jade.atomicembers.reactor.fuel_blocked",
                "Fuel blocked! Dangerous heating may occur");
        add("message.atomicembers.reactor.assembled", "Molten salt reactor assembled");
        add("message.atomicembers.reactor.disassembled", "Molten salt reactor disassembled");
        add("message.atomicembers.reactor.structure_invalid", "No valid reactor structure found");
        add("jade.atomicembers.reactor.pump_ember", "Pump Ember: %s / %s");
        add("jade.atomicembers.reactor.pump_state", "Pump state: %s");
        add("jade.atomicembers.reactor.pump_state.detached", "Detached");
        add("jade.atomicembers.reactor.pump_state.standby", "Standby");
        add("jade.atomicembers.reactor.pump_state.active", "Active");
        add("message.atomicembers.centrifuge.formed", "Mixing centrifuge formed");
        add("message.atomicembers.centrifuge.invalid", "Mixing centrifuge structure is incomplete");
        add("jade.atomicembers.centrifuge.state", "State: %s");
        add("jade.atomicembers.centrifuge.state.unformed", "Unformed");
        add("jade.atomicembers.centrifuge.state.idle", "Idle");
        add("jade.atomicembers.centrifuge.state.running", "Running");
        add("jade.atomicembers.centrifuge.recipe", "Output: %s");
        add("jade.atomicembers.centrifuge.progress", "Progress: %s / %s s");
        add("jade.atomicembers.centrifuge.pending_output", "Output blocked");
        add("jade.atomicembers.centrifuge.overclock", "Overclock: %sx");
        add("jade.atomicembers.centrifuge.reason", "Reason: %s");
        for (String reason : new String[]{"structure_invalid", "no_recipe", "input_changed",
                "main_output_blocked", "secondary_output_blocked", "ember_low", "pending_output"}) {
            add("jade.atomicembers.centrifuge.reason." + reason,
                    reason.replace('_', ' '));
        }
        add("config.jade.plugin_atomicembers.centrifuge_status", "Mixing Centrifuge Status");
        add("config.jade.plugin_atomicembers.reactor_status", "Molten Salt Reactor Status");
        add("jei.atomicembers.centrifuge", "Mixing Centrifuge");
        add("jei.atomicembers.centrifuge.time", "%s s");
        add("jei.atomicembers.centrifuge.main_output", "Core output");
        add("jei.atomicembers.centrifuge.secondary_output", "Geologic Separator output");
        add("jei.atomicembers.reactor_heating", "Reactor Heating");
        add("jei.atomicembers.reactor_heating.note",
                "Actual conversion depends on temperature and flow.");
        fluid(ModFluids.URANIUM_238, "Molten Uranium-238");
        fluid(ModFluids.PRE_ENRICHED_URANIUM, "Molten Pre-Enriched Uranium");
        fluid(ModFluids.ENRICHED_URANIUM, "Molten Enriched Uranium");
        fluid(ModFluids.RED_SALT, "Molten Red Salt");
        fluid(ModFluids.HOT_RED_SALT, "Hot Molten Red Salt");
        fluid(ModFluids.DEPLETED_RED_SALT, "Molten Depleted Red Salt");
        fluid(ModFluids.ALCHEMICAL_REDSTONE, "Alchemical Redstone");
        fluid(ModFluids.RADIANCE, "Radiance");
    }

    private void fluid(ModFluids.FluidFamily fluid, String name) {
        add("fluid_type.atomicembers." + fluid.id(), name);
        add("block.atomicembers." + fluid.id(), name);
        add("item.atomicembers." + fluid.id() + "_bucket", name + " Bucket");
    }

    private void advancement(String id, String title, String description) {
        add("advancement.atomicembers." + id + ".title", title);
        add("advancement.atomicembers." + id + ".description", description);
    }
}
