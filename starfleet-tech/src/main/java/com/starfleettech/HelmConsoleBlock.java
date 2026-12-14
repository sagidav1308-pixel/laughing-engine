package com.starfleettech;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Right-click: shows a navigation and drive readout for the ship this console is part of. */
public class HelmConsoleBlock extends FacingBlock {
    public HelmConsoleBlock(Properties properties) {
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
        if (!ShipBridge.isAvailable()) {
            say(player, "Helm offline: Valkyrien Skies and Vtil must both be installed.", ChatFormatting.RED);
            return InteractionResult.CONSUME;
        }

        try {
            Object ship = ShipBridge.getShipAt(serverLevel, pos);
            if (ship == null) {
                say(player, "This console is not part of a ship.", ChatFormatting.RED);
                return InteractionResult.CONSUME;
            }
            ShipBridge.ShipState shipState = ShipBridge.getState(ship);
            ShipBridge.ShipParts parts = ShipBridge.countParts(serverLevel, ship);

            say(player, "Navigation  |  Dimension: " + level.dimension().location(), ChatFormatting.AQUA);
            say(player, String.format("Position: %.0f, %.0f, %.0f   Speed: %.1f blocks/s",
                    shipState.position().x(), shipState.position().y(), shipState.position().z(),
                    shipState.velocity().length()), ChatFormatting.AQUA);
            if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                Missions.onHelm(serverPlayer, parts.warpReady());
            }
            say(player, "Warp Cores: " + parts.warpCores() + "   Impulse Engines: " + parts.engines()
                            + "   Warp drive: " + (parts.warpReady() ? "READY" : "NOT READY (needs 1 core + 1 engine)")
                            + (parts.truncated() ? "   (very large ship, scan was cut short)" : ""),
                    parts.warpReady() ? ChatFormatting.GREEN : ChatFormatting.YELLOW);
        } catch (ReflectiveOperationException | RuntimeException e) {
            StarfleetTech.LOGGER.error("Helm readout failed", e);
            say(player, "Helm readout failed (see the game log).", ChatFormatting.RED);
        }
        return InteractionResult.CONSUME;
    }

    private static void say(Player player, String text, ChatFormatting color) {
        player.sendSystemMessage(Component.literal("[Helm] " + text).withStyle(color));
    }
}
