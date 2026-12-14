package com.starfleettech;

import java.util.List;
import java.util.Map;

/** Item descriptions, database entries and planet notes shown in tooltips and the PDA. */
public final class Lore {
    private Lore() {}

    private static final Map<String, List<String>> TOOLTIPS = Map.ofEntries(
            Map.entry("tricorder", List.of("Right-click a block or creature to scan it.",
                    "Scans fill your PDA database and unlock Fabricator blueprints.",
                    "Right-click a Transporter Pad to change its channel.")),
            Map.entry("phaser", List.of("Right-click: fire a beam (damage mode).",
                    "Sneak + right-click: switch between damage and stun.")),
            Map.entry("pda", List.of("Right-click to open.",
                    "Missions, ship info, scan database, planets and the ship computer.")),
            Map.entry("dilithium_crystal", List.of("Fuel for Warp Consoles (1 per jump)",
                    "and for Fusion Reactors (3000 energy each).",
                    "Mined from Dilithium Ore deep underground.")),
            Map.entry("dilithium_ore", List.of("Glows faintly. Found deep underground (Y -60 to 30).",
                    "Needs an iron pickaxe or better.")),
            Map.entry("helm_console", List.of("Right-click: navigation and drive readout.",
                    "Build it into your ship.")),
            Map.entry("warp_console", List.of("Right-click: choose a destination.",
                    "Sneak + right-click: engage warp (needs 1 Dilithium Crystal).",
                    "The ship needs a Warp Core and an Impulse Engine.",
                    "Everyone within 16 blocks travels with the ship.")),
            Map.entry("warp_core", List.of("Required for warp: your ship needs at least one.",
                    "Right-click to check the ship's drive parts.")),
            Map.entry("impulse_engine", List.of("Required for warp: your ship needs at least one.",
                    "Right-click to check the ship's drive parts.")),
            Map.entry("replicator", List.of("Right-click: cycle the menu.",
                    "Sneak + right-click: replicate the item (costs 1 redstone).",
                    "The menu includes white wool for space suits.")),
            Map.entry("fabricator", List.of("Right-click: cycle unlocked blueprints.",
                    "Sneak + right-click: build the selected one.",
                    "Unlock more blueprints by scanning things with the Tricorder.")),
            Map.entry("power_conduit", List.of("Carries power. Place conduits so reactors",
                    "and machines touch each other.")),
            Map.entry("fusion_reactor", List.of("Right-click with a Dilithium Crystal to fuel it.",
                    "Powers every machine connected through Power Conduits.",
                    "Holds up to 12000 energy.")),
            Map.entry("sensor_array", List.of("Right-click: sensor sweep (costs 100 energy).",
                    "Lists nearby creatures and Dilithium Ore.")),
            Map.entry("rebreather", List.of("Worn on your head: breathe and mine normally underwater.",
                    "Wears out slowly while submerged. Repair with iron ingots on an anvil.")),
            Map.entry("oxygen_tank", List.of("Worn on your chest: doubles your breath underwater",
                    "and makes the Rebreather wear out half as fast.")),
            Map.entry("fins", List.of("Worn on your feet: swim faster.")),
            Map.entry("depth_gauge", List.of("Right-click to read your depth below the surface.")),
            Map.entry("habitat_module", List.of("Refills your air within 6 blocks.",
                    "Connect it to a fueled Fusion Reactor with Power Conduits.")),
            Map.entry("eva_helmet", List.of("Part of the Environmental Suit (4 pieces).",
                    "Protects against planet heat, cold and toxic air.")),
            Map.entry("eva_suit", List.of("Part of the Environmental Suit (4 pieces).",
                    "Protects against planet heat, cold and toxic air.")),
            Map.entry("eva_leggings", List.of("Part of the Environmental Suit (4 pieces).",
                    "Protects against planet heat, cold and toxic air.")),
            Map.entry("eva_boots", List.of("Part of the Environmental Suit (4 pieces).",
                    "Protects against planet heat, cold and toxic air.")),
            Map.entry("transporter_pad", List.of("Right-click with a Tricorder to set the channel (1-8).",
                    "Right-click with an empty hand to beam to another pad",
                    "on the same channel (costs 300 energy)."))
    );

    public static List<String> tooltip(String itemPath) {
        return TOOLTIPS.getOrDefault(itemPath, List.of());
    }

    private static final Map<String, String> SCAN_INFO = Map.ofEntries(
            Map.entry("starfleet_tech:dilithium_ore", "A crystal-bearing ore that powers warp drives and reactors."),
            Map.entry("starfleet_tech:warp_core", "The heart of a warp drive."),
            Map.entry("minecraft:iron_ore", "Iron: the backbone of ship construction."),
            Map.entry("minecraft:deepslate_iron_ore", "Iron: the backbone of ship construction."),
            Map.entry("minecraft:copper_ore", "Copper: used in sensor equipment."),
            Map.entry("minecraft:deepslate_copper_ore", "Copper: used in sensor equipment."),
            Map.entry("minecraft:redstone_ore", "Redstone: carries energy and data."),
            Map.entry("minecraft:deepslate_redstone_ore", "Redstone: carries energy and data."),
            Map.entry("minecraft:cod", "Cod. Its biology data unlocks the Replicator."),
            Map.entry("minecraft:salmon", "Salmon. Its biology data unlocks the Replicator."),
            Map.entry("minecraft:glow_squid", "A bioluminescent deep-water creature."),
            Map.entry("minecraft:guardian", "Hostile guardian of ocean monuments."),
            Map.entry("minecraft:drowned", "A hostile corpse that walks the seabed."),
            Map.entry("minecraft:zombie", "Hostile. Scanning it unlocks the Phaser."),
            Map.entry("minecraft:skeleton", "Hostile. Scanning it unlocks the Phaser."),
            Map.entry("minecraft:creeper", "Hostile. Explodes. Scanning it unlocks the Phaser."),
            Map.entry("minecraft:spider", "Hostile. Scanning it unlocks the Phaser.")
    );

    public static String scanInfo(String id) {
        return SCAN_INFO.getOrDefault(id, "No detailed data yet.");
    }

    private static final Map<String, String> PLANETS = Map.ofEntries(
            Map.entry("minecraft:overworld", "Ocean World. Your crash site. Breathable, wet, and full of life."),
            Map.entry("ad_astra:moon", "The Moon. No air: a space suit and oxygen are needed (Ad Astra)."),
            Map.entry("ad_astra:mars", "Mars. Thin, cold air: a space suit is needed (Ad Astra)."),
            Map.entry("ad_astra:venus", "Venus. Crushing heat and acid: a space suit is needed (Ad Astra)."),
            Map.entry("ad_astra:mercury", "Mercury. Scorched, airless rock (Ad Astra)."),
            Map.entry("ad_astra:glacio", "Glacio. A frozen world in another star system (Ad Astra)."),
            Map.entry("starfleet_tech:vulcan", "Vulcan. Scorching heat. An Environmental Suit is required."),
            Map.entry("starfleet_tech:risa", "Risa. Class M jungle paradise. Breathable and warm."),
            Map.entry("starfleet_tech:bajor", "Bajor. Class M temperate forests. Breathable."),
            Map.entry("starfleet_tech:andoria", "Andoria. Freezing ice world. An Environmental Suit is required."),
            Map.entry("starfleet_tech:cardassia", "Cardassia. Toxic air under a permanent dusk. An Environmental Suit is required."),
            Map.entry("starfleet_tech:betazed", "Betazed. Class M blossom groves under a rose sunset. Breathable."),
            Map.entry("starfleet_tech:ferenginar", "Ferenginar. Class M swamp world, humid and murky. Breathable."),
            Map.entry("starfleet_tech:qonos", "Qo'noS. Volcanic heat under a dark sky. An Environmental Suit is required.")
    );

    public static String planetInfo(String dimension) {
        return PLANETS.getOrDefault(dimension, "Uncharted.");
    }
}
