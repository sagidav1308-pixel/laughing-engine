package com.starfleettech;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Stores energy. Fuel it with Dilithium Crystals. */
public class FusionReactorBlock extends BaseEntityBlock implements PowerNode {
    private static int energyPerCrystal() {
        return Config.CRYSTAL_ENERGY.get();
    }

    public FusionReactorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ReactorBlockEntity(pos, state);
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
        if (!(level.getBlockEntity(pos) instanceof ReactorBlockEntity reactor)) {
            return InteractionResult.PASS;
        }

        ItemStack held = player.getItemInHand(hand);
        if (held.is(ModItems.DILITHIUM_CRYSTAL.get())) {
            if (reactor.getEnergy() + energyPerCrystal() > ReactorBlockEntity.CAPACITY) {
                say(player, "The reactor is too full to take another crystal.", ChatFormatting.YELLOW);
            } else {
                reactor.add(energyPerCrystal());
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
                level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.7f, 0.8f);
                say(player, "Reactor fueled: " + reactor.getEnergy() + " / " + ReactorBlockEntity.CAPACITY
                        + " energy.", ChatFormatting.GREEN);
                if (player instanceof ServerPlayer serverPlayer) {
                    Missions.onRefuel(serverPlayer);
                }
            }
        } else {
            int network = PowerNet.available(level, pos);
            say(player, "Reactor: " + reactor.getEnergy() + " / " + ReactorBlockEntity.CAPACITY
                    + " energy (network total " + network + "). Right-click with a Dilithium Crystal to refuel.",
                    ChatFormatting.AQUA);
        }
        return InteractionResult.CONSUME;
    }

    private static void say(Player player, String text, ChatFormatting color) {
        player.sendSystemMessage(Component.literal("[Power] " + text).withStyle(color));
    }
}
