package com.starfleettech;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Remembers where every Transporter Pad is in a dimension. */
public class PadRegistry extends SavedData {
    private final Set<Long> pads = new HashSet<>();

    public static PadRegistry get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(PadRegistry::load, PadRegistry::new, "starfleet_pads");
    }

    public static PadRegistry load(CompoundTag tag) {
        PadRegistry registry = new PadRegistry();
        for (long packed : tag.getLongArray("Pads")) {
            registry.pads.add(packed);
        }
        return registry;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        long[] array = new long[pads.size()];
        int i = 0;
        for (long packed : pads) {
            array[i++] = packed;
        }
        tag.putLongArray("Pads", array);
        return tag;
    }

    public void add(BlockPos pos) {
        if (pads.add(pos.asLong())) {
            setDirty();
        }
    }

    public void remove(BlockPos pos) {
        if (pads.remove(pos.asLong())) {
            setDirty();
        }
    }

    public List<BlockPos> all() {
        List<BlockPos> result = new ArrayList<>();
        for (long packed : pads) {
            result.add(BlockPos.of(packed));
        }
        return result;
    }
}
