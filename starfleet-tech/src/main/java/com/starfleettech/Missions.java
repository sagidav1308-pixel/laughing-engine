package com.starfleettech;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/** The mission line, and the code that notices when a mission is done. */
public final class Missions {
    public enum Trigger {
        OPEN_PDA, SCAN, HAVE_ITEM, ENTER_DIM, ENTER_DIM_COUNT, WARP, HELM_READY,
        DEPTH, KILL, TRANSPORT, SENSOR, FABRICATE, REFUEL, PROTECTED
    }

    public record Reward(String item, int count) {}

    public record Mission(String id, int chapter, String title, String text, Trigger trigger,
                          String param, List<Reward> rewards) {}

    public static final String[] CHAPTERS = {
            "Chapter 1: Crash Site",
            "Chapter 2: Salvage and Power",
            "Chapter 3: Repair the Ship",
            "Chapter 4: Beneath the Waves",
            "Chapter 5: Beyond the Horizon"
    };

    private static Reward r(String item, int count) {
        return new Reward(item, count);
    }

    private static Mission m(String id, int chapter, String title, String text, Trigger trigger,
                             String param, Reward... rewards) {
        return new Mission(id, chapter, title, text, trigger, param, List.of(rewards));
    }

    private static final String HELMS = "vs_eureka:oak_ship_helm|vs_eureka:spruce_ship_helm|"
            + "vs_eureka:birch_ship_helm|vs_eureka:jungle_ship_helm|vs_eureka:acacia_ship_helm|"
            + "vs_eureka:dark_oak_ship_helm|vs_eureka:crimson_ship_helm|vs_eureka:warped_ship_helm";

    public static final List<Mission> ALL = List.of(
            // Chapter 1
            m("wake", 0, "Systems Check",
                    "Your ship went down on an uncharted ocean world. Open your PDA (right-click it). Then check the supply chest and the salvaged Fabricator at your crash site.",
                    Trigger.OPEN_PDA, "*", r("minecraft:bread", 4)),
            m("first_scan", 0, "First Scan",
                    "Hold your Tricorder and right-click any block. Scans fill your database and unlock blueprints.",
                    Trigger.SCAN, "*", r("minecraft:iron_ingot", 4)),
            m("driftwood", 0, "Driftwood",
                    "Collect some wood. Islands and shorelines have trees.",
                    Trigger.HAVE_ITEM, "#minecraft:logs", r("minecraft:glass", 4)),
            m("marine_biology", 0, "Marine Biology",
                    "Scan a fish (cod or salmon) with your Tricorder. This unlocks the Replicator blueprint.",
                    Trigger.SCAN, "minecraft:cod|minecraft:salmon", r("minecraft:redstone", 4)),
            m("mineral_survey", 0, "Mineral Survey",
                    "Dig down and scan iron ore. This unlocks the Impulse Engine blueprint.",
                    Trigger.SCAN, "minecraft:iron_ore|minecraft:deepslate_iron_ore", r("minecraft:iron_ingot", 6)),
            m("fabricator", 0, "Fabricator",
                    "Pick up the salvaged Fabricator from your crash site (or craft one: iron ingots on the top and bottom rows, redstone, glass, redstone in the middle).",
                    Trigger.HAVE_ITEM, "starfleet_tech:fabricator", r("minecraft:iron_ingot", 6), r("minecraft:redstone", 4)),

            // Chapter 2
            m("dilithium_signature", 1, "Dilithium Signature",
                    "Find Dilithium Ore deep underground (Y -60 to 30) and scan it. This unlocks the Reactor and Warp Core blueprints.",
                    Trigger.SCAN, "starfleet_tech:dilithium_ore", r("minecraft:iron_ingot", 4)),
            m("crystal_harvest", 1, "Crystal Harvest",
                    "Mine Dilithium Ore with an iron pickaxe or better. The crystals are your fuel.",
                    Trigger.HAVE_ITEM, "starfleet_tech:dilithium_crystal", r("minecraft:gold_ingot", 2)),
            m("fusion_reactor", 1, "Fusion Reactor",
                    "Fabricate a Fusion Reactor at your Fabricator (right-click to pick, sneak + right-click to build).",
                    Trigger.HAVE_ITEM, "starfleet_tech:fusion_reactor", r("minecraft:redstone", 6)),
            m("ignition", 1, "Ignition",
                    "Place the reactor and right-click it holding a Dilithium Crystal.",
                    Trigger.REFUEL, "*", r("starfleet_tech:dilithium_crystal", 2)),
            m("first_fabrication", 1, "Powered Fabrication",
                    "Fabricate something that needs power. Place the Fabricator, the reactor and Power Conduits so they all touch.",
                    Trigger.FABRICATE, "helm_console|warp_core|impulse_engine|warp_console|transporter_pad|sensor_array|replicator|phaser",
                    r("minecraft:redstone", 8)),

            // Chapter 3
            m("warp_core", 2, "Warp Core",
                    "Fabricate a Warp Core. The drive needs one.",
                    Trigger.HAVE_ITEM, "starfleet_tech:warp_core", r("minecraft:glass", 4)),
            m("impulse_engine", 2, "Impulse Engine",
                    "Fabricate an Impulse Engine (unlocked by scanning iron ore).",
                    Trigger.HAVE_ITEM, "starfleet_tech:impulse_engine", r("minecraft:gold_ingot", 2)),
            m("helm_console", 2, "Helm Console",
                    "Fabricate a Helm Console for navigation readouts.",
                    Trigger.HAVE_ITEM, "starfleet_tech:helm_console", r("minecraft:iron_ingot", 4)),
            m("warp_console", 2, "Warp Console",
                    "Scan your Warp Core to unlock the Warp Console blueprint, then fabricate one.",
                    Trigger.HAVE_ITEM, "starfleet_tech:warp_console", r("starfleet_tech:dilithium_crystal", 2)),
            m("pilot_station", 2, "Pilot Station",
                    "Obtain a Ship Helm (from the Eureka mod). It is the pilot's station that assembles and flies your ship.",
                    Trigger.HAVE_ITEM, HELMS, r("minecraft:iron_ingot", 6)),
            m("drive_check", 2, "Drive Check",
                    "Build your ship around the helm, then right-click the Helm Console until it says Warp drive: READY.",
                    Trigger.HELM_READY, "*", r("starfleet_tech:dilithium_crystal", 3)),

            // Chapter 4
            m("take_a_breath", 3, "Take a Breath",
                    "Fabricate a Rebreather at the Fabricator. It lets you breathe and work underwater. An Oxygen Tank makes it last longer.",
                    Trigger.HAVE_ITEM, "starfleet_tech:rebreather", r("minecraft:iron_ingot", 3)),
            m("into_the_blue", 3, "Into the Blue",
                    "Swim down below Y 30, underwater.",
                    Trigger.DEPTH, "30", r("minecraft:glass", 4)),
            m("deep_life", 3, "Deep Life",
                    "Scan a deep-sea creature: a glow squid, a guardian or an elder guardian.",
                    Trigger.SCAN, "minecraft:glow_squid|minecraft:guardian|minecraft:elder_guardian",
                    r("minecraft:gold_ingot", 3)),
            m("sensor_sweep", 3, "Sensor Sweep",
                    "Fabricate a Sensor Array (unlocked by scanning copper ore), power it, and right-click it.",
                    Trigger.SENSOR, "*", r("minecraft:redstone", 6)),
            m("beam_me_up", 3, "Beam Me Up",
                    "Fabricate two Transporter Pads (unlocked by scanning redstone ore). Set both to the same channel with the Tricorder, then right-click one.",
                    Trigger.TRANSPORT, "*", r("starfleet_tech:dilithium_crystal", 2)),
            m("hostile_contact", 3, "Hostile Contact",
                    "Defeat a hostile creature while holding a Phaser (unlocked by scanning a hostile creature).",
                    Trigger.KILL, "hostile", r("minecraft:iron_ingot", 6)),

            // Chapter 5
            m("suit_up", 4, "Suit Up",
                    "Some planets are deadly: Vulcan and Qo'noS burn, Andoria freezes, Cardassia is toxic, and airless worlds need a space suit. Wear a full Environmental Suit (4 pieces from the Fabricator) or an Ad Astra space suit BEFORE you warp.",
                    Trigger.PROTECTED, "*", r("minecraft:iron_ingot", 4)),
            m("engage", 4, "Engage",
                    "Sneak + right-click your Warp Console to jump to another world.",
                    Trigger.WARP, "*", r("starfleet_tech:dilithium_crystal", 3)),
            m("one_small_step", 4, "One Small Step",
                    "Reach the Moon. You will need a space suit (Ad Astra).",
                    Trigger.ENTER_DIM, "ad_astra:moon", r("minecraft:gold_ingot", 4)),
            m("class_m", 4, "Class M",
                    "Visit one of the new planets. Risa, Bajor, Betazed and Ferenginar are safe; Vulcan, Qo'noS, Andoria and Cardassia need an Environmental Suit.",
                    Trigger.ENTER_DIM, "starfleet_tech:*", r("starfleet_tech:dilithium_crystal", 3)),
            m("grand_tour", 4, "Grand Tour",
                    "Visit four different new planets.",
                    Trigger.ENTER_DIM_COUNT, "4", r("starfleet_tech:dilithium_crystal", 6)),
            m("home_again", 4, "Home Again",
                    "Warp back to the Ocean World.",
                    Trigger.ENTER_DIM, "minecraft:overworld", r("minecraft:diamond", 2))
    );

    private Missions() {}

    // ---------- helpers ----------

    public static boolean matches(String param, String value) {
        for (String alt : param.split("\\|")) {
            if (alt.equals("*") || alt.equals(value)) {
                return true;
            }
            if (alt.endsWith(":*") && value.startsWith(alt.substring(0, alt.length() - 1))) {
                return true;
            }
        }
        return false;
    }

    public static Mission nextOpen(Set<String> done) {
        for (Mission mission : ALL) {
            if (!done.contains(mission.id())) {
                return mission;
            }
        }
        return null;
    }

    private static void trigger(ServerPlayer player, Trigger trigger, Predicate<String> paramOk) {
        Set<String> done = PlayerData.getSet(player, "missions");
        for (Mission mission : ALL) {
            if (mission.trigger() == trigger && !done.contains(mission.id()) && paramOk.test(mission.param())) {
                complete(player, mission);
            }
        }
    }

    public static void complete(ServerPlayer player, Mission mission) {
        if (!PlayerData.addToSet(player, "missions", mission.id())) {
            return;
        }
        player.sendSystemMessage(Component.literal("[Mission complete] " + mission.title())
                .withStyle(ChatFormatting.GOLD));
        for (Reward reward : mission.rewards()) {
            Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(reward.item()));
            if (item != null && item != Items.AIR) {
                int amount = Math.max(1, (int) Math.ceil(reward.count() * Config.REWARD_MULTIPLIER.get()));
                giveOrDrop(player, new ItemStack(item, amount));
                player.sendSystemMessage(Component.literal("  Reward: " + amount + " x "
                        + item.getDescription().getString()).withStyle(ChatFormatting.YELLOW));
            }
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP,
                SoundSource.PLAYERS, 0.8f, 1.0f);
        Mission next = nextOpen(PlayerData.getSet(player, "missions"));
        if (next != null) {
            player.sendSystemMessage(Component.literal("  New objective: " + next.title())
                    .withStyle(ChatFormatting.AQUA));
        } else {
            player.sendSystemMessage(Component.literal("All missions complete. The stars are yours.")
                    .withStyle(ChatFormatting.GOLD));
        }
    }

    public static void giveOrDrop(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    // ---------- triggers called from the rest of the mod ----------

    public static void onLogin(ServerPlayer player) {
        CompoundTag root = PlayerData.root(player);
        if (root.getBoolean("started")) {
            return;
        }
        root.putBoolean("started", true);
        giveOrDrop(player, new ItemStack(ModItems.PDA.get()));
        giveOrDrop(player, new ItemStack(ModItems.TRICORDER.get()));
        player.sendSystemMessage(Component.literal("[Ship Log] Emergency landing complete. Hull breached, warp drive wrecked.")
                .withStyle(ChatFormatting.AQUA));
        player.sendSystemMessage(Component.literal("[Ship Log] You are on an uncharted ocean world. Salvage, scan, rebuild and find fuel to reach the stars.")
                .withStyle(ChatFormatting.AQUA));
        player.sendSystemMessage(Component.literal("[Ship Log] Right-click your PDA to begin.")
                .withStyle(ChatFormatting.AQUA));
        CrashSite.buildIfNeeded(player);
    }

    public static void onOpenPda(ServerPlayer player) {
        trigger(player, Trigger.OPEN_PDA, p -> true);
    }

    public static void onScan(ServerPlayer player, String id) {
        trigger(player, Trigger.SCAN, p -> matches(p, id));
    }

    public static void onFabricate(ServerPlayer player, String blueprintId) {
        trigger(player, Trigger.FABRICATE, p -> matches(p, blueprintId));
    }

    public static void onRefuel(ServerPlayer player) {
        trigger(player, Trigger.REFUEL, p -> true);
    }

    public static void onSensor(ServerPlayer player) {
        trigger(player, Trigger.SENSOR, p -> true);
    }

    public static void onTransport(ServerPlayer player) {
        trigger(player, Trigger.TRANSPORT, p -> true);
    }

    public static void onHelm(ServerPlayer player, boolean warpReady) {
        if (warpReady) {
            trigger(player, Trigger.HELM_READY, p -> true);
        }
    }

    public static void onWarp(ServerPlayer player, String dimension) {
        trigger(player, Trigger.WARP, p -> true);
        onEnterDimension(player, dimension);
    }

    public static void onKill(ServerPlayer player, boolean hostile, boolean holdingPhaser) {
        trigger(player, Trigger.KILL, p -> p.equals("hostile") ? (hostile && holdingPhaser) : p.equals("*"));
    }

    public static void onEnterDimension(ServerPlayer player, String dimension) {
        PlayerData.addToSet(player, "visited", dimension);
        trigger(player, Trigger.ENTER_DIM, p -> matches(p, dimension));
        int planets = 0;
        for (String visited : PlayerData.getSet(player, "visited")) {
            if (visited.startsWith("starfleet_tech:")) {
                planets++;
            }
        }
        final int count = planets;
        trigger(player, Trigger.ENTER_DIM_COUNT, p -> count >= Integer.parseInt(p));
    }

    /** Called every 2 seconds for each player. */
    public static void onTick(ServerPlayer player) {
        Set<String> done = PlayerData.getSet(player, "missions");
        for (Mission mission : ALL) {
            if (done.contains(mission.id())) {
                continue;
            }
            if (mission.trigger() == Trigger.HAVE_ITEM && hasItem(player, mission.param())) {
                complete(player, mission);
            } else if (mission.trigger() == Trigger.PROTECTED && Hazards.isProtected(player)) {
                complete(player, mission);
            } else if (mission.trigger() == Trigger.DEPTH && player.isUnderWater()
                    && player.getY() <= Double.parseDouble(mission.param())) {
                complete(player, mission);
            }
        }
    }

    private static boolean hasItem(Player player, String param) {
        for (String alt : param.split("\\|")) {
            for (ItemStack stack : player.getInventory().items) {
                if (stack.isEmpty()) {
                    continue;
                }
                if (alt.startsWith("#")) {
                    TagKey<Item> tag = TagKey.create(Registries.ITEM, new ResourceLocation(alt.substring(1)));
                    if (stack.is(tag)) {
                        return true;
                    }
                } else {
                    ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
                    if (key != null && key.toString().equals(alt)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
