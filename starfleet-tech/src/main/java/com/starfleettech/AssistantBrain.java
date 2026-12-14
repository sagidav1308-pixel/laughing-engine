package com.starfleettech;

import java.util.List;
import java.util.Locale;
import java.util.Set;

/** The ship computer: a built-in knowledge base that answers questions about the game. Works offline. */
public final class AssistantBrain {
    private record Entry(List<String> keys, String answer) {}

    private static Entry e(String answer, String... keys) {
        return new Entry(List.of(keys), answer);
    }

    private static final List<Entry> KNOWLEDGE = List.of(
            e("Dilithium Ore is found deep underground, roughly Y -60 to 30. Mine it with an iron pickaxe or better. "
                    + "Scan it first with your Tricorder to unlock the Reactor and Warp Core blueprints. "
                    + "A Sensor Array can detect ore nearby.",
                    "dilithium", "crystal", "ore", "fuel"),
            e("Warp: build a Warp Console, a Warp Core and an Impulse Engine into a ship. Right-click the console to pick a "
                    + "destination, sneak + right-click to engage. It costs 1 Dilithium Crystal. Everyone within 16 blocks travels with the ship.",
                    "warp", "jump", "travel", "console", "destination"),
            e("The Fabricator builds your gear. Right-click to cycle blueprints, sneak + right-click to build the selected one. "
                    + "New blueprints unlock when you scan things with the Tricorder. Machines need power from a Fusion Reactor.",
                    "fabricator", "blueprint", "craft", "build"),
            e("Power: place a Fusion Reactor, fuel it by right-clicking with a Dilithium Crystal (3000 energy each, 12000 max), "
                    + "and make sure the reactor, Power Conduits and machines all touch each other. Machines draw from the whole connected network.",
                    "power", "reactor", "energy", "conduit", "electric"),
            e("Transporter Pads come in pairs. Right-click a pad with the Tricorder to change its channel (1-8). "
                    + "Right-click with an empty hand to beam to another pad on the same channel. It costs 300 energy and needs a power connection.",
                    "transporter", "transport", "beam", "pad", "teleport"),
            e("The Sensor Array (right-click, 100 energy) lists creatures within about 48 blocks and finds Dilithium Ore within 16 blocks.",
                    "sensor", "scan room", "detect", "radar"),
            e("The Tricorder scans a block or creature when you right-click it. Scans fill the PDA database and unlock blueprints. "
                    + "Try scanning ores, fish and hostile creatures.",
                    "tricorder", "scan", "scanning"),
            e("The Phaser fires a beam (right-click). Sneak + right-click toggles damage and stun mode. "
                    + "Scan a hostile creature to unlock its blueprint at the Fabricator.",
                    "phaser", "weapon", "gun", "fight", "stun"),
            e("The Replicator turns 1 redstone dust into food or torches. Right-click cycles the menu, sneak + right-click replicates. "
                    + "Scan a fish to unlock the blueprint.",
                    "replicator", "food", "hungry", "eat"),
            e("The Helm Console shows the ship's position, speed and drive parts, and tells you whether the warp drive is ready. "
                    + "Flying is done from the Ship Helm (the Eureka pilot station).",
                    "helm", "fly", "flying", "steer", "pilot", "ship helm", "eureka"),
            e("Your ship needs: a Ship Helm to assemble and fly it, a Helm Console, a Warp Console, at least one Warp Core and one "
                    + "Impulse Engine. Place the parts, then assemble the ship from the Ship Helm.",
                    "ship", "assemble", "repair", "parts"),
            e("The ocean world is where you crashed. Scan fish, dig for iron and dilithium, and dive below Y 30 for deep-sea secrets.",
                    "ocean", "water", "dive", "underwater", "island"),
            e("Planets: the Moon, Mars, Venus, Mercury and Glacio need space suits (Ad Astra). The Class M worlds (Vulcan, Risa, Bajor, "
                    + "Andoria, Cardassia, Betazed, Ferenginar, Qo'noS) are breathable. Open the Planets tab for notes.",
                    "planet", "planets", "moon", "mars", "venus", "mercury", "glacio", "vulcan", "risa", "bajor",
                    "andoria", "cardassia", "betazed", "ferenginar", "qonos", "world"),
            e("Space suits and oxygen come from the Ad Astra mod. Airless worlds (Moon, Mercury, Venus) are deadly without them.",
                    "suit", "oxygen", "air", "breathe", "ad astra"),
            e("The PDA tabs: Missions (your objectives), Ship (drive checklist), Database (everything you scanned), "
                    + "Planets (destination notes) and Computer (me).",
                    "pda", "tabs", "menu"),
            e("Dive gear is made at the Fabricator from the start: Rebreather (helmet) lets you breathe and mine underwater, "
                    + "Oxygen Tank (chest) doubles your breath and slows the Rebreather's wear, Fins (boots) speed you up, "
                    + "and the Depth Gauge shows your depth. A powered Habitat Module refills your air nearby.",
                    "dive", "diving", "rebreather", "oxygen", "tank", "fins", "depth", "habitat", "breath", "drown", "underwater"),
            e("Vulcan and Qo'noS burn, Andoria freezes and Cardassia has toxic air. Wear a full Environmental Suit (4 pieces from "
                    + "the Fabricator) or an Ad Astra space suit. The other planets are safe to breathe.",
                    "hazard", "suit", "environmental", "heat", "cold", "toxic", "poison", "burn", "freez", "hot"),
            e("Ship parts are fabricated: Pilot Station (helm), Antigrav Cells, Gravity Coil, Mass Buffer, Mag-Lock Anchor and "
                    + "Thruster Core all have blueprints at the Fabricator. White wool for space suits comes from the Replicator.",
                    "thruster", "engine", "balloon", "antigrav", "wool", "pilot", "anchor", "ballast", "floater", "coil"),
            e("Blueprints marked [locked] in the Fabricator show which block or creature to scan with your Tricorder to unlock them.",
                    "locked", "unlock", "cant craft", "can't craft", "blueprint missing"),
            e("Hello. I am the ship computer. Ask me about warp, power, the Fabricator, planets, or say 'what next' for your objective.",
                    "hello", "hi", "hey", "who are you", "computer")
    );

    private AssistantBrain() {}

    public static String answer(String question, Set<String> completed, Set<String> scans) {
        String q = question.toLowerCase(Locale.ROOT);

        if (containsAny(q, "what next", "next", "objective", "what should i do", "what do i do", "stuck", "hint", "mission")) {
            Missions.Mission next = Missions.nextOpen(completed);
            if (next == null) {
                return "All missions are complete. Explore the new planets, or go back to the ocean for deep-sea secrets.";
            }
            return "Your next objective is '" + next.title() + "': " + next.text();
        }
        if (containsAny(q, "progress", "how many missions", "done")) {
            return "You have completed " + completed.size() + " of " + Missions.ALL.size()
                    + " missions and scanned " + scans.size() + " things.";
        }

        Entry best = null;
        int bestHits = 0;
        for (Entry entry : KNOWLEDGE) {
            int hits = 0;
            for (String key : entry.keys()) {
                if (q.contains(key)) {
                    hits++;
                }
            }
            if (hits > bestHits) {
                bestHits = hits;
                best = entry;
            }
        }
        if (best != null) {
            return best.answer();
        }
        return "I have no data on that. Try asking about warp, power, the Fabricator, planets or the Tricorder, or ask 'what next'.";
    }

    private static boolean containsAny(String text, String... needles) {
        for (String needle : needles) {
            if (text.contains(needle)) {
                return true;
            }
        }
        return false;
    }
}
