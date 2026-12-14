package com.starfleettech;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Right-click: a sensor sweep of the area around the array (works on ships too). Costs 100 energy. */
public class SensorArrayBlock extends FacingBlock implements PowerNode {
    private static int energyCost() {
        return Config.SENSOR_COST.get();
    }
    private static final double ENTITY_RADIUS = 48.0;
    private static final int ORE_RADIUS = 16;

    public SensorArrayBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.PASS;
        }
        if (!PowerNet.draw(serverLevel, pos, energyCost())) {
            say(player, "Sensor array needs " + energyCost() + " energy. Connect it to a fueled Fusion Reactor "
                    + "through Power Conduits.", ChatFormatting.RED);
            return InteractionResult.CONSUME;
        }

        Vec3 center = Vec3.atCenterOf(pos);
        if (ShipBridge.isAvailable()) {
            try {
                center = ShipBridge.getWorldPos(serverLevel, pos);
            } catch (ReflectiveOperationException | RuntimeException e) {
                StarfleetTech.LOGGER.warn("Sensor array could not convert its position to world coordinates", e);
            }
        }

        int hostile = 0;
        int animals = 0;
        int villagers = 0;
        int players = 0;
        int other = 0;
        double nearestHostile = Double.MAX_VALUE;
        AABB area = new AABB(center, center).inflate(ENTITY_RADIUS);
        List<LivingEntity> entities = serverLevel.getEntitiesOfClass(LivingEntity.class, area, e -> e != player);
        for (LivingEntity entity : entities) {
            if (entity instanceof Enemy) {
                hostile++;
                nearestHostile = Math.min(nearestHostile, entity.position().distanceTo(center));
            } else if (entity instanceof Animal) {
                animals++;
            } else if (entity instanceof AbstractVillager) {
                villagers++;
            } else if (entity instanceof Player) {
                players++;
            } else {
                other++;
            }
        }

        BlockPos origin = BlockPos.containing(center);
        int ore = 0;
        double nearestOre = Double.MAX_VALUE;
        BlockPos nearestOrePos = null;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = -ORE_RADIUS; x <= ORE_RADIUS; x++) {
            for (int y = -ORE_RADIUS; y <= ORE_RADIUS; y++) {
                for (int z = -ORE_RADIUS; z <= ORE_RADIUS; z++) {
                    cursor.set(origin.getX() + x, origin.getY() + y, origin.getZ() + z);
                    if (!serverLevel.isLoaded(cursor)) {
                        continue;
                    }
                    if (serverLevel.getBlockState(cursor).is(ModBlocks.DILITHIUM_ORE.get())) {
                        ore++;
                        double distance = Math.sqrt(x * x + y * y + z * z);
                        if (distance < nearestOre) {
                            nearestOre = distance;
                            nearestOrePos = cursor.immutable();
                        }
                    }
                }
            }
        }

        String biome = serverLevel.getBiome(origin).unwrapKey()
                .map(key -> key.location().toString()).orElse("unknown");
        say(player, "Sensor sweep  |  Dimension: " + serverLevel.dimension().location() + "  |  Biome: " + biome,
                ChatFormatting.AQUA);
        say(player, "Life signs within " + (int) ENTITY_RADIUS + " blocks: " + hostile + " hostile, " + animals
                + " animals, " + villagers + " villagers, " + players + " other players, " + other + " other.",
                ChatFormatting.AQUA);
        if (hostile > 0) {
            say(player, "Nearest hostile: " + Math.round(nearestHostile) + " blocks away.", ChatFormatting.YELLOW);
        }
        if (ore > 0 && nearestOrePos != null) {
            say(player, "Dilithium detected: " + ore + " block(s), nearest about " + Math.round(nearestOre)
                    + " blocks away at " + nearestOrePos.getX() + ", " + nearestOrePos.getY() + ", "
                    + nearestOrePos.getZ() + ".", ChatFormatting.GREEN);
        } else {
            say(player, "No dilithium within " + ORE_RADIUS + " blocks.", ChatFormatting.GRAY);
        }
        level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.7f, 0.6f);
        if (player instanceof ServerPlayer serverPlayer) {
            Missions.onSensor(serverPlayer);
        }
        return InteractionResult.CONSUME;
    }

    private static void say(Player player, String text, ChatFormatting color) {
        player.sendSystemMessage(Component.literal("[Sensors] " + text).withStyle(color));
    }
}
