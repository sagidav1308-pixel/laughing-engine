package com.starfleettech;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap;

/** Looks outward from a point for the nearest dry land, so ships do not land in an ocean. */
public final class LandingFinder {
    public record Landing(double x, double z, int surface) {}

    private static final int STEP = 64;

    private LandingFinder() {}

    public static Landing find(ServerLevel level, double startX, double startZ, int radius) {
        int sx = (int) Math.floor(startX);
        int sz = (int) Math.floor(startZ);
        Landing first = null;
        int rings = radius / STEP;
        for (int r = 0; r <= rings; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                        continue;
                    }
                    int x = sx + dx * STEP;
                    int z = sz + dz * STEP;
                    level.getChunk(x >> 4, z >> 4);
                    int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
                    if (first == null) {
                        first = new Landing(x, z, top);
                    }
                    if (top > level.getMinBuildHeight() + 1
                            && level.getBlockState(new BlockPos(x, top - 1, z)).getFluidState().isEmpty()) {
                        return new Landing(x, z, top);
                    }
                }
            }
        }
        return first;
    }
}
