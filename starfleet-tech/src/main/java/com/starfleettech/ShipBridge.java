package com.starfleettech;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;
import org.joml.Quaterniondc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Talks to Valkyrien Skies and Vtil through reflection, so this mod has no
 * compile-time dependency on either. Class and method names were read from the
 * Valkyrien Skies 2.4.11 and Vtil 0.5.8 jars for Forge 1.20.1.
 */
public final class ShipBridge {
    private static final String VS_UTILS = "org.valkyrienskies.mod.common.VSGameUtilsKt";
    private static final String SHIP = "org.valkyrienskies.core.api.ships.Ship";
    private static final String LOADED_SERVER_SHIP = "org.valkyrienskies.core.api.ships.LoadedServerShip";
    private static final String SHIP_TRANSFORM = "org.valkyrienskies.core.api.ships.properties.ShipTransform";
    private static final String AABB_INT = "org.joml.primitives.AABBic";
    private static final String TELEPORT_UTIL = "com.github.litermc.vtil.api.teleport.TeleportUtil";
    private static final String TELEPORT_DATA = TELEPORT_UTIL + "$TeleportData";

    /** Safety limit so scanning a huge ship cannot freeze the server. */
    private static final int MAX_SCAN_BLOCKS = 400_000;

    public record ShipState(Vector3dc position, Vector3dc velocity) {}

    public record ShipParts(int warpCores, int engines, boolean truncated) {
        public boolean warpReady() {
            return warpCores >= 1 && engines >= 1;
        }
    }

    public record WarpResult(Vector3dc newPosition) {}

    private ShipBridge() {}

    /** True when both Valkyrien Skies and Vtil are installed. */
    public static boolean isAvailable() {
        return ModList.get().isLoaded("valkyrienskies") && ModList.get().isLoaded("vtil");
    }

    /** Returns the loaded ship that contains this block position, or null if the block is not on a ship. */
    public static Object getShipAt(ServerLevel level, BlockPos pos) throws ReflectiveOperationException {
        Class<?> utils = Class.forName(VS_UTILS);
        Method method = utils.getMethod("getLoadedShipManagingPos", ServerLevel.class, Vec3i.class);
        return method.invoke(null, level, pos);
    }

    /** World position of a block that may be inside a ship. */
    public static Vec3 getWorldPos(ServerLevel level, BlockPos pos) throws ReflectiveOperationException {
        Class<?> utils = Class.forName(VS_UTILS);
        Method method = utils.getMethod("toWorldCoordinates", Level.class, BlockPos.class);
        return (Vec3) method.invoke(null, level, pos);
    }

    public static ShipState getState(Object ship) throws ReflectiveOperationException {
        Class<?> shipClass = Class.forName(SHIP);
        Class<?> transformClass = Class.forName(SHIP_TRANSFORM);
        Object transform = shipClass.getMethod("getTransform").invoke(ship);
        Vector3dc position = (Vector3dc) transformClass.getMethod("getPositionInWorld").invoke(transform);
        Vector3dc velocity = (Vector3dc) shipClass.getMethod("getVelocity").invoke(ship);
        return new ShipState(position, velocity == null ? new Vector3d() : velocity);
    }

    /** Counts Warp Cores and Impulse Engines inside the ship. */
    public static ShipParts countParts(ServerLevel level, Object ship) throws ReflectiveOperationException {
        Class<?> shipClass = Class.forName(SHIP);
        Object box = shipClass.getMethod("getShipAABB").invoke(ship);
        if (box == null) {
            return new ShipParts(0, 0, false);
        }
        Class<?> boxClass = Class.forName(AABB_INT);
        int minX = (Integer) boxClass.getMethod("minX").invoke(box);
        int minY = (Integer) boxClass.getMethod("minY").invoke(box);
        int minZ = (Integer) boxClass.getMethod("minZ").invoke(box);
        int maxX = (Integer) boxClass.getMethod("maxX").invoke(box);
        int maxY = (Integer) boxClass.getMethod("maxY").invoke(box);
        int maxZ = (Integer) boxClass.getMethod("maxZ").invoke(box);

        int cores = 0;
        int engines = 0;
        int scanned = 0;
        boolean truncated = false;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        scan:
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    if (++scanned > MAX_SCAN_BLOCKS) {
                        truncated = true;
                        break scan;
                    }
                    cursor.set(x, y, z);
                    if (!level.isLoaded(cursor)) {
                        continue;
                    }
                    BlockState state = level.getBlockState(cursor);
                    if (state.isAir()) {
                        continue;
                    }
                    if (state.is(ModBlocks.WARP_CORE.get())) {
                        cores++;
                    } else if (state.is(ModBlocks.IMPULSE_ENGINE.get())) {
                        engines++;
                    }
                }
            }
        }
        return new ShipParts(cores, engines, truncated);
    }

    /**
     * Moves the whole ship to the target dimension, keeping its x/z and rotation,
     * at the given height. The ship arrives at rest.
     */
    public static WarpResult warp(Object ship, ServerLevel target, double arrivalX, double arrivalY, double arrivalZ)
            throws ReflectiveOperationException {
        Class<?> shipClass = Class.forName(SHIP);
        Class<?> transformClass = Class.forName(SHIP_TRANSFORM);

        Object transform = shipClass.getMethod("getTransform").invoke(ship);
        Vector3dc position = (Vector3dc) transformClass.getMethod("getPositionInWorld").invoke(transform);
        Quaterniondc rotation = (Quaterniondc) transformClass.getMethod("getShipToWorldRotation").invoke(transform);

        Vector3dc newPosition = new Vector3d(arrivalX, arrivalY, arrivalZ);
        Vector3dc still = new Vector3d();

        Class<?> dataClass = Class.forName(TELEPORT_DATA);
        Constructor<?> dataConstructor = dataClass.getConstructor(
                ServerLevel.class, Vector3dc.class, Quaterniondc.class, Vector3dc.class, Vector3dc.class);
        Object data = dataConstructor.newInstance(target, newPosition, rotation, still, still);

        Class<?> utilClass = Class.forName(TELEPORT_UTIL);
        Class<?> loadedShipClass = Class.forName(LOADED_SERVER_SHIP);
        utilClass.getMethod("teleportShip", loadedShipClass, dataClass).invoke(null, ship, data);
        return new WarpResult(newPosition);
    }

    /** Moves a player or other entity (and its passengers) to another dimension. */
    public static void teleportEntity(Entity entity, ServerLevel target, Vec3 position) throws ReflectiveOperationException {
        Class<?> utilClass = Class.forName(TELEPORT_UTIL);
        utilClass.getMethod("teleportEntity", Entity.class, ServerLevel.class, Vec3.class)
                .invoke(null, entity, target, position);
    }
}
