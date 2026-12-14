package com.starfleettech;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.List;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Supplier;

/** Everything the Fabricator can build, and what you must scan to unlock it. */
public final class Blueprints {
    public record Cost(Supplier<? extends ItemLike> item, int count) {}

    public record Blueprint(String id, String name, List<String> unlockScans,
                            Supplier<? extends ItemLike> output, int outputCount,
                            int energy, List<Cost> costs) {
        public boolean isUnlocked(Player player) {
            if (unlockScans.isEmpty()) {
                return true;
            }
            for (String scan : unlockScans) {
                if (PlayerData.getSet(player, "scans").contains(scan)) {
                    return true;
                }
            }
            return false;
        }
    }

    private static Cost c(Supplier<? extends ItemLike> item, int count) {
        return new Cost(item, count);
    }

    private static Blueprint bp(String id, String name, List<String> unlock,
                                Supplier<? extends ItemLike> output, int count, int energy, Cost... costs) {
        return new Blueprint(id, name, unlock, output, count, energy, List.of(costs));
    }

    private static Supplier<ItemLike> eureka(String path) {
        return () -> {
            Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation("vs_eureka", path));
            return item == null ? Items.AIR : item;
        };
    }

    private static final List<String> NONE = List.of();

    public static final List<Blueprint> ALL = List.of(
            bp("tricorder", "Tricorder", NONE, ModItems.TRICORDER::get, 1, 0,
                    c(() -> Items.IRON_INGOT, 2), c(() -> Items.REDSTONE, 1), c(() -> Items.GLASS, 1)),
            bp("pda", "PDA", NONE, ModItems.PDA::get, 1, 0,
                    c(() -> Items.IRON_INGOT, 2), c(() -> Items.REDSTONE, 2), c(() -> Items.GLASS, 1)),
            bp("pilot_station", "Pilot Station", NONE, eureka("oak_ship_helm"), 1, 0,
                    c(() -> Items.IRON_INGOT, 6), c(() -> Items.REDSTONE, 2), c(() -> Items.GLASS, 1)),
            bp("antigrav_cell", "Antigrav Cell x2", NONE, eureka("balloon"), 2, 0,
                    c(() -> Items.IRON_INGOT, 2), c(() -> Items.GLASS, 2), c(() -> Items.REDSTONE, 1)),
            bp("gravity_coil", "Gravity Coil", NONE, eureka("floater"), 1, 0,
                    c(() -> Items.IRON_INGOT, 3), c(() -> Items.GLASS, 1)),
            bp("mass_buffer", "Mass Buffer", NONE, eureka("ballast"), 1, 0,
                    c(() -> Items.IRON_INGOT, 4), c(() -> Items.GOLD_INGOT, 1)),
            bp("maglock_anchor", "Mag-Lock Anchor", NONE, eureka("anchor"), 1, 0,
                    c(() -> Items.IRON_INGOT, 5)),
            bp("thruster_core", "Thruster Core", NONE, eureka("engine"), 1, 150,
                    c(() -> Items.IRON_INGOT, 8), c(() -> Items.REDSTONE, 4), c(() -> Items.GOLD_INGOT, 1)),
            bp("rebreather", "Rebreather", NONE, ModItems.REBREATHER::get, 1, 0,
                    c(() -> Items.IRON_INGOT, 3), c(() -> Items.GLASS, 2)),
            bp("oxygen_tank", "Oxygen Tank", NONE, ModItems.OXYGEN_TANK::get, 1, 0,
                    c(() -> Items.IRON_INGOT, 4), c(() -> Items.GLASS, 1)),
            bp("fins", "Fins", NONE, ModItems.FINS::get, 1, 0,
                    c(() -> Items.IRON_INGOT, 4)),
            bp("depth_gauge", "Depth Gauge", NONE, ModItems.DEPTH_GAUGE::get, 1, 0,
                    c(() -> Items.IRON_INGOT, 1), c(() -> Items.REDSTONE, 1), c(() -> Items.GLASS, 1)),
            bp("habitat_module", "Habitat Module", NONE, ModBlocks.HABITAT_MODULE::get, 1, 0,
                    c(() -> Items.IRON_INGOT, 6), c(() -> Items.GLASS, 4), c(() -> Items.REDSTONE, 2)),
            bp("eva_helmet", "Environmental Suit: Helmet", NONE, ModItems.EVA_HELMET::get, 1, 150,
                    c(() -> Items.IRON_INGOT, 5), c(() -> Items.GLASS, 2)),
            bp("eva_suit", "Environmental Suit: Body", NONE, ModItems.EVA_SUIT::get, 1, 150,
                    c(() -> Items.IRON_INGOT, 8), c(() -> Items.REDSTONE, 2)),
            bp("eva_leggings", "Environmental Suit: Legs", NONE, ModItems.EVA_LEGGINGS::get, 1, 150,
                    c(() -> Items.IRON_INGOT, 7)),
            bp("eva_boots", "Environmental Suit: Boots", NONE, ModItems.EVA_BOOTS::get, 1, 150,
                    c(() -> Items.IRON_INGOT, 4)),
            bp("power_conduit", "Power Conduit x4", NONE, ModBlocks.POWER_CONDUIT::get, 4, 0,
                    c(() -> Items.IRON_INGOT, 2), c(() -> Items.REDSTONE, 1)),
            bp("helm_console", "Helm Console", NONE, ModBlocks.HELM_CONSOLE::get, 1, 150,
                    c(() -> Items.IRON_INGOT, 5), c(() -> Items.REDSTONE, 3), c(() -> Items.GLASS, 3)),
            bp("fusion_reactor", "Fusion Reactor", List.of("starfleet_tech:dilithium_ore"),
                    ModBlocks.FUSION_REACTOR::get, 1, 0,
                    c(() -> Items.IRON_INGOT, 6), c(() -> Items.REDSTONE, 4),
                    c(() -> Items.GLASS, 2), c(() -> Items.GOLD_INGOT, 2)),
            bp("warp_core", "Warp Core", List.of("starfleet_tech:dilithium_ore"),
                    ModBlocks.WARP_CORE::get, 1, 150,
                    c(() -> Items.IRON_INGOT, 6), c(() -> Items.DIAMOND, 1),
                    c(ModItems.DILITHIUM_CRYSTAL::get, 3), c(() -> Items.GLASS, 2)),
            bp("impulse_engine", "Impulse Engine", List.of("minecraft:iron_ore", "minecraft:deepslate_iron_ore"),
                    ModBlocks.IMPULSE_ENGINE::get, 1, 150,
                    c(() -> Items.IRON_INGOT, 6), c(() -> Items.REDSTONE, 3), c(() -> Items.GOLD_INGOT, 1)),
            bp("warp_console", "Warp Console", List.of("starfleet_tech:warp_core"),
                    ModBlocks.WARP_CONSOLE::get, 1, 150,
                    c(() -> Items.IRON_INGOT, 5), c(() -> Items.REDSTONE, 4),
                    c(ModItems.DILITHIUM_CRYSTAL::get, 1), c(() -> Items.GLASS, 2)),
            bp("transporter_pad", "Transporter Pad x2",
                    List.of("minecraft:redstone_ore", "minecraft:deepslate_redstone_ore"),
                    ModBlocks.TRANSPORTER_PAD::get, 2, 150,
                    c(() -> Items.IRON_INGOT, 4), c(() -> Items.GOLD_INGOT, 3),
                    c(() -> Items.REDSTONE, 3), c(() -> Items.GLASS, 2)),
            bp("sensor_array", "Sensor Array", List.of("minecraft:copper_ore", "minecraft:deepslate_copper_ore"),
                    ModBlocks.SENSOR_ARRAY::get, 1, 150,
                    c(() -> Items.IRON_INGOT, 4), c(() -> Items.REDSTONE, 3),
                    c(() -> Items.GOLD_INGOT, 1), c(() -> Items.GLASS, 2)),
            bp("replicator", "Replicator", List.of("minecraft:cod", "minecraft:salmon"),
                    ModBlocks.REPLICATOR::get, 1, 150,
                    c(() -> Items.IRON_INGOT, 5), c(() -> Items.REDSTONE, 3), c(() -> Items.GLASS, 2)),
            bp("phaser", "Phaser",
                    List.of("minecraft:zombie", "minecraft:skeleton", "minecraft:drowned",
                            "minecraft:spider", "minecraft:creeper"),
                    ModItems.PHASER::get, 1, 150,
                    c(() -> Items.IRON_INGOT, 3), c(() -> Items.REDSTONE, 2),
                    c(() -> Items.GOLD_INGOT, 1), c(() -> Items.GLASS, 1))
    );

    public static List<Blueprint> unlockedFor(Player player) {
        List<Blueprint> result = new ArrayList<>();
        for (Blueprint blueprint : ALL) {
            if (blueprint.isUnlocked(player)) {
                result.add(blueprint);
            }
        }
        return result;
    }
}
