package com.starfleettech;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Warp Core and Impulse Engine. They are required parts of the ship's warp drive;
 * right-clicking one reports how many of each part the ship has.
 */
public class DriveBlock extends Block {
    private final String label;

    public DriveBlock(Properties properties, String label) {
        super(properties);
        this.label = label;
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

        if (!ShipBridge.isAvailable()) {
            say(player, label + ": needs Valkyrien Skies and Vtil to be part of a ship.", ChatFormatting.YELLOW);
            return InteractionResult.CONSUME;
        }
        try {
            Object ship = ShipBridge.getShipAt(serverLevel, pos);
            if (ship == null) {
                say(player, label + ": not on a ship yet. The warp drive needs 1 Warp Core and 1 Impulse Engine on the ship.",
                        ChatFormatting.YELLOW);
            } else {
                ShipBridge.ShipParts parts = ShipBridge.countParts(serverLevel, ship);
                say(player, label + " online. Ship drive: " + parts.warpCores() + " Warp Core(s), "
                        + parts.engines() + " Impulse Engine(s). Warp needs at least one of each.",
                        ChatFormatting.GREEN);
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            StarfleetTech.LOGGER.error("Drive readout failed", e);
            say(player, label + ": readout failed (see the game log).", ChatFormatting.RED);
        }
        return InteractionResult.CONSUME;
    }

    private void say(Player player, String text, ChatFormatting color) {
        player.sendSystemMessage(Component.literal("[Drive] " + text).withStyle(color));
    }
}
