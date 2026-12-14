package com.starfleettech;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Refills the air of players within 6 blocks, using power from the grid. */
public class HabitatModuleBlock extends Block implements PowerNode {
    public static final int RADIUS = 6;

    public HabitatModuleBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            int power = PowerNet.available(level, pos);
            player.sendSystemMessage(Component.literal("[Habitat] Refills your air within " + RADIUS
                    + " blocks. Power on this network: " + power
                    + (power < Config.HABITAT_COST.get() ? "  (not enough: connect a fueled Fusion Reactor)" : ""))
                    .withStyle(power >= Config.HABITAT_COST.get() ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
