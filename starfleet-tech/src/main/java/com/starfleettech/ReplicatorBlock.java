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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Right-click: open the Replicator screen.
 * Sneak + right-click: replicate your selected item for 1 redstone dust (free in creative mode).
 */
public class ReplicatorBlock extends FacingBlock {
    private static final String KEY = "starfleet_tech_replicator_selection";

    public ReplicatorBlock(Properties properties) {
        super(properties);
    }

    public static Item[] menu() {
        return new Item[]{Items.BREAD, Items.COOKED_BEEF, Items.COOKED_COD,
                Items.BAKED_POTATO, Items.APPLE, Items.TORCH, Items.WHITE_WOOL};
    }

    public static int getSelected(Player player) {
        return Math.floorMod(player.getPersistentData().getInt(KEY), menu().length);
    }

    public static void setSelected(Player player, int index) {
        player.getPersistentData().putInt(KEY, index);
    }

    public static int countRedstone(Player player) {
        int total = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(Items.REDSTONE)) {
                total += stack.getCount();
            }
        }
        return total;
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
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.PASS;
        }
        if (player.isShiftKeyDown()) {
            replicate(serverLevel, pos, serverPlayer, getSelected(player));
        } else {
            Machines.open(serverPlayer, serverLevel, pos, Machines.REPLICATOR);
        }
        return InteractionResult.CONSUME;
    }

    public static void replicate(Level level, BlockPos pos, Player player, int index) {
        Item[] items = menu();
        if (!player.getAbilities().instabuild && !takeRedstone(player)) {
            player.displayClientMessage(Component.literal("The replicator needs 1 redstone dust.")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }
        ItemStack output = new ItemStack(items[Math.max(0, Math.min(index, items.length - 1))]);
        if (!player.getInventory().add(output)) {
            player.drop(output, false);
        }
        level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.6f, 1.6f);
    }

    private static boolean takeRedstone(Player player) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(Items.REDSTONE)) {
                stack.shrink(1);
                return true;
            }
        }
        return false;
    }
}
