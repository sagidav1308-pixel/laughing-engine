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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;

/**
 * Right-click: open the Fabricator screen.
 * Sneak + right-click: build the blueprint you selected last.
 */
public class FabricatorBlock extends FacingBlock implements PowerNode {
    public static final String SELECTION_KEY = "fabricator_selection";

    public FabricatorBlock(Properties properties) {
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
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.PASS;
        }

        if (player.isShiftKeyDown()) {
            Blueprints.Blueprint chosen = Blueprints.ALL.get(
                    Math.floorMod(PlayerData.getInt(player, SELECTION_KEY), Blueprints.ALL.size()));
            if (chosen.isUnlocked(player)) {
                fabricate(serverLevel, pos, serverPlayer, chosen);
            } else {
                say(player, chosen.name() + " is locked. Open the screen to see what to scan.", ChatFormatting.YELLOW);
            }
        } else {
            Machines.open(serverPlayer, serverLevel, pos, Machines.FABRICATOR);
        }
        return InteractionResult.CONSUME;
    }

    public static void fabricate(ServerLevel level, BlockPos pos, ServerPlayer player, Blueprints.Blueprint blueprint) {
        ItemStack preview = new ItemStack(blueprint.output().get(), blueprint.outputCount());
        if (preview.isEmpty()) {
            say(player, blueprint.name() + " is not available (is the mod that adds it installed?).", ChatFormatting.RED);
            return;
        }
        StringBuilder missing = new StringBuilder();
        for (Blueprints.Cost cost : blueprint.costs()) {
            int have = count(player, cost.item().get().asItem());
            if (have < cost.count()) {
                if (missing.length() > 0) {
                    missing.append(", ");
                }
                missing.append(cost.count() - have).append(" more ")
                        .append(cost.item().get().asItem().getDescription().getString());
            }
        }
        if (missing.length() > 0) {
            say(player, "Missing materials: " + missing, ChatFormatting.RED);
            return;
        }
        if (blueprint.energy() > 0 && !PowerNet.draw(level, pos, blueprint.energy())) {
            say(player, "Not enough power (" + blueprint.energy() + " needed). Connect a fueled Fusion Reactor "
                    + "through Power Conduits so everything touches.", ChatFormatting.RED);
            return;
        }

        for (Blueprints.Cost cost : blueprint.costs()) {
            remove(player, cost.item().get().asItem(), cost.count());
        }
        Missions.giveOrDrop(player, new ItemStack(blueprint.output().get(), blueprint.outputCount()));
        level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.8f, 1.2f);
        say(player, "Fabricated " + blueprint.outputCount() + " x " + blueprint.name() + ".", ChatFormatting.GREEN);
        Missions.onFabricate(player, blueprint.id());
    }

    public static int count(Player player, Item item) {
        int total = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private static void remove(Player player, Item item, int amount) {
        int remaining = amount;
        for (ItemStack stack : player.getInventory().items) {
            if (remaining <= 0) {
                break;
            }
            if (stack.is(item)) {
                int taken = Math.min(remaining, stack.getCount());
                stack.shrink(taken);
                remaining -= taken;
            }
        }
    }

    private static void say(Player player, String text, ChatFormatting color) {
        player.sendSystemMessage(Component.literal("[Fabricator] " + text).withStyle(color));
    }
}
