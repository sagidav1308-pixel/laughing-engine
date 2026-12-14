package com.starfleettech;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;

import java.util.LinkedHashSet;
import java.util.Set;

/** Small helpers for the per-player data this mod stores (missions, scans, selections). */
public final class PlayerData {
    public static final String ROOT = "starfleet_tech";

    private PlayerData() {}

    public static CompoundTag root(Player player) {
        CompoundTag persistent = player.getPersistentData();
        if (!persistent.contains(ROOT, Tag.TAG_COMPOUND)) {
            persistent.put(ROOT, new CompoundTag());
        }
        return persistent.getCompound(ROOT);
    }

    public static Set<String> getSet(Player player, String key) {
        ListTag list = root(player).getList(key, Tag.TAG_STRING);
        Set<String> result = new LinkedHashSet<>();
        for (int i = 0; i < list.size(); i++) {
            result.add(list.getString(i));
        }
        return result;
    }

    /** Adds a value to a stored set. Returns true if it was not there before. */
    public static boolean addToSet(Player player, String key, String value) {
        CompoundTag root = root(player);
        ListTag list = root.getList(key, Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            if (list.getString(i).equals(value)) {
                return false;
            }
        }
        list.add(StringTag.valueOf(value));
        root.put(key, list);
        return true;
    }

    public static int getInt(Player player, String key) {
        return root(player).getInt(key);
    }

    public static void putInt(Player player, String key, int value) {
        root(player).putInt(key, value);
    }
}
