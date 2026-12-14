package com.starfleettech;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The ship power grid. Reactors, conduits and machines that touch each other
 * form one network. Machines draw energy from every reactor on their network.
 */
public final class PowerNet {
    private static final int MAX_NODES = 512;

    private PowerNet() {}

    public static List<ReactorBlockEntity> findReactors(Level level, BlockPos start) {
        List<ReactorBlockEntity> found = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(start);
        seen.add(start);
        while (!queue.isEmpty() && seen.size() <= MAX_NODES) {
            BlockPos current = queue.poll();
            if (level.getBlockEntity(current) instanceof ReactorBlockEntity reactor) {
                found.add(reactor);
            }
            for (Direction direction : Direction.values()) {
                BlockPos next = current.relative(direction);
                if (seen.contains(next)) {
                    continue;
                }
                if (level.getBlockState(next).getBlock() instanceof PowerNode) {
                    seen.add(next);
                    queue.add(next);
                }
            }
        }
        return found;
    }

    public static int available(Level level, BlockPos start) {
        int total = 0;
        for (ReactorBlockEntity reactor : findReactors(level, start)) {
            total += reactor.getEnergy();
        }
        return total;
    }

    /** Takes energy from the network. Returns false (and takes nothing) if there is not enough. */
    public static boolean draw(Level level, BlockPos start, int amount) {
        if (amount <= 0) {
            return true;
        }
        List<ReactorBlockEntity> reactors = findReactors(level, start);
        int total = 0;
        for (ReactorBlockEntity reactor : reactors) {
            total += reactor.getEnergy();
        }
        if (total < amount) {
            return false;
        }
        int remaining = amount;
        for (ReactorBlockEntity reactor : reactors) {
            if (remaining <= 0) {
                break;
            }
            remaining -= reactor.drain(remaining);
        }
        return true;
    }
}
