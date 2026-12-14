package com.starfleettech;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/** Server side of the Fabricator, Replicator and Warp Console screens. */
public final class Machines {
    public static final int FABRICATOR = 0;
    public static final int REPLICATOR = 1;
    public static final int WARP = 2;

    private Machines() {}

    private static String entry(boolean enabled, String label) {
        return (enabled ? "1|" : "0|") + label;
    }

    private static String line(boolean ok, String text) {
        return (ok ? "+ " : "- ") + text;
    }

    public static void open(ServerPlayer player, ServerLevel level, BlockPos pos, int mode) {
        OpenMachinePacket packet = build(player, level, pos, mode);
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    private static OpenMachinePacket build(ServerPlayer player, ServerLevel level, BlockPos pos, int mode) {
        if (mode == FABRICATOR) {
            return fabricator(player, level, pos);
        }
        if (mode == REPLICATOR) {
            return replicator(player, pos);
        }
        return warp(player, level, pos);
    }

    private static Vec3 worldCenter(ServerLevel level, BlockPos pos) {
        if (ShipBridge.isAvailable()) {
            try {
                return ShipBridge.getWorldPos(level, pos);
            } catch (ReflectiveOperationException | RuntimeException e) {
                // fall through to the plain position
            }
        }
        return Vec3.atCenterOf(pos);
    }

    // ---------------- Fabricator ----------------

    private static boolean hasMaterials(ServerPlayer player, Blueprints.Blueprint blueprint) {
        for (Blueprints.Cost cost : blueprint.costs()) {
            if (FabricatorBlock.count(player, cost.item().get().asItem()) < cost.count()) {
                return false;
            }
        }
        return true;
    }

    private static OpenMachinePacket fabricator(ServerPlayer player, ServerLevel level, BlockPos pos) {
        List<Blueprints.Blueprint> all = Blueprints.ALL;
        int selected = Math.floorMod(PlayerData.getInt(player, FabricatorBlock.SELECTION_KEY), all.size());
        List<String> entries = new ArrayList<>();
        List<String> details = new ArrayList<>();
        boolean canBuild = false;

        for (Blueprints.Blueprint blueprint : all) {
            entries.add(blueprint.isUnlocked(player)
                    ? entry(hasMaterials(player, blueprint), blueprint.name())
                    : entry(false, "[locked] " + blueprint.name()));
        }

        Blueprints.Blueprint blueprint = all.get(selected);
        details.add("Blueprint: " + blueprint.name());
        if (!blueprint.isUnlocked(player)) {
            details.add(line(false, "Locked"));
            details.add("Scan one of these with your Tricorder to unlock it:");
            for (String scan : blueprint.unlockScans()) {
                details.add("  " + scan);
            }
        } else {
            details.add("Materials (needed / you have):");
            boolean materials = true;
            for (Blueprints.Cost cost : blueprint.costs()) {
                Item item = cost.item().get().asItem();
                int have = FabricatorBlock.count(player, item);
                boolean ok = have >= cost.count();
                materials &= ok;
                details.add(line(ok, cost.count() + " x " + item.getDescription().getString() + "  (" + have + ")"));
            }
            boolean power = true;
            if (blueprint.energy() > 0) {
                int available = PowerNet.available(level, pos);
                power = available >= blueprint.energy();
                details.add(line(power, "Energy: " + blueprint.energy() + "  (network has " + available + ")"));
            } else {
                details.add("Energy: none needed");
            }
            canBuild = materials && power;
        }
        return new OpenMachinePacket(FABRICATOR, pos, "Fabricator", entries, selected, details, "Build", canBuild);
    }

    // ---------------- Replicator ----------------

    private static OpenMachinePacket replicator(ServerPlayer player, BlockPos pos) {
        Item[] menu = ReplicatorBlock.menu();
        int selected = ReplicatorBlock.getSelected(player);
        List<String> entries = new ArrayList<>();
        for (Item item : menu) {
            entries.add(entry(true, item.getDescription().getString()));
        }
        int redstone = ReplicatorBlock.countRedstone(player);
        boolean ok = player.getAbilities().instabuild || redstone >= 1;
        List<String> details = new ArrayList<>();
        details.add("Replicates: " + menu[selected].getDescription().getString());
        details.add(line(ok, "Cost: 1 redstone dust  (you have " + redstone + ")"));
        return new OpenMachinePacket(REPLICATOR, pos, "Replicator", entries, selected, details, "Replicate", ok);
    }

    // ---------------- Warp Console ----------------

    private static OpenMachinePacket warp(ServerPlayer player, ServerLevel level, BlockPos pos) {
        int selected = WarpDestinations.getSelected(player);
        List<String> entries = new ArrayList<>();
        for (WarpDestinations.Destination destination : WarpDestinations.LIST) {
            ServerLevel target = level.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, destination.dimension()));
            entries.add(entry(target != null && target != level, destination.name()));
        }

        WarpDestinations.Destination destination = WarpDestinations.LIST.get(selected);
        ServerLevel targetLevel = level.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, destination.dimension()));
        List<String> details = new ArrayList<>();
        details.add("Destination: " + destination.name());
        boolean ready = true;

        if (targetLevel == null) {
            details.add(line(false, "This world is not available here"));
            ready = false;
        } else if (targetLevel == level) {
            details.add(line(false, "You are already here"));
            ready = false;
        } else {
            details.add(line(true, "World available"));
        }

        String dimensionId = destination.dimension().toString();
        Hazards.Type hazard = Hazards.of(dimensionId);
        if (hazard != null || dimensionId.startsWith("ad_astra:")) {
            boolean protectedNow = Hazards.isProtected(player);
            String warning = hazard != null ? Hazards.warning(hazard) : "Airless or hostile world: a space suit is required.";
            details.add(line(protectedNow, warning + (protectedNow ? " (you are protected)" : " (you are NOT protected!)")));
        }

        int crystals = FabricatorBlock.count(player, ModItems.DILITHIUM_CRYSTAL.get());
        boolean fuel = player.getAbilities().instabuild || crystals >= 1;
        details.add(line(fuel, "Dilithium Crystal: 1 needed  (you have " + crystals + ")"));
        ready &= fuel;

        if (!ShipBridge.isAvailable()) {
            details.add(line(false, "Valkyrien Skies and Vtil are required"));
            ready = false;
        } else {
            try {
                Object ship = ShipBridge.getShipAt(level, pos);
                if (ship == null) {
                    details.add(line(false, "This console is not on a ship"));
                    ready = false;
                } else {
                    ShipBridge.ShipParts parts = ShipBridge.countParts(level, ship);
                    details.add(line(parts.warpCores() >= 1, "Warp Core: " + parts.warpCores()));
                    details.add(line(parts.engines() >= 1, "Impulse Engine: " + parts.engines()));
                    ready &= parts.warpReady();
                    int travelers = 0;
                    Vec3 center = ShipBridge.getWorldPos(level, pos);
                    for (ServerPlayer other : level.players()) {
                        if (other.position().distanceTo(center) <= Config.CARRY_RADIUS.get()) {
                            travelers++;
                        }
                    }
                    details.add("Travelers within " + Config.CARRY_RADIUS.get() + " blocks: " + travelers);
                }
            } catch (ReflectiveOperationException | RuntimeException e) {
                details.add(line(false, "Could not read the ship (see the game log)"));
                ready = false;
            }
        }
        return new OpenMachinePacket(WARP, pos, "Warp Console", entries, selected, details, "Engage warp", ready);
    }

    // ---------------- actions from the screen ----------------

    public static void handle(ServerPlayer player, BlockPos pos, int mode, int index, boolean act) {
        ServerLevel level = player.serverLevel();
        if (!level.isLoaded(pos)) {
            return;
        }
        Block block = level.getBlockState(pos).getBlock();
        boolean valid = (mode == FABRICATOR && block instanceof FabricatorBlock)
                || (mode == REPLICATOR && block instanceof ReplicatorBlock)
                || (mode == WARP && block instanceof WarpConsoleBlock);
        if (!valid || player.position().distanceTo(worldCenter(level, pos)) > 10.0) {
            return;
        }

        if (mode == FABRICATOR) {
            List<Blueprints.Blueprint> all = Blueprints.ALL;
            int chosen = Math.max(0, Math.min(index, all.size() - 1));
            PlayerData.putInt(player, FabricatorBlock.SELECTION_KEY, chosen);
            if (act && all.get(chosen).isUnlocked(player)) {
                FabricatorBlock.fabricate(level, pos, player, all.get(chosen));
            }
        } else if (mode == REPLICATOR) {
            int chosen = Math.max(0, Math.min(index, ReplicatorBlock.menu().length - 1));
            ReplicatorBlock.setSelected(player, chosen);
            if (act) {
                ReplicatorBlock.replicate(level, pos, player, chosen);
            }
        } else {
            int chosen = Math.max(0, Math.min(index, WarpDestinations.LIST.size() - 1));
            WarpDestinations.setSelected(player, chosen);
            if (act) {
                WarpConsoleBlock.engage(level, pos, player);
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                        new OpenMachinePacket(-1, pos, "", List.of(), 0, List.of(), "", false));
                return;
            }
        }
        open(player, level, pos, mode);
    }
}
