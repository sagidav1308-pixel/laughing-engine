package com.starfleettech;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Right-click to read how deep you are below the water surface. */
public class DepthGaugeItem extends Item {
    public DepthGaugeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide) {
            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(player.getX(), player.getEyeY(), player.getZ());
            int depth = 0;
            for (int i = 0; i < 320; i++) {
                cursor.move(0, 1, 0);
                if (!level.getFluidState(cursor).is(FluidTags.WATER)) {
                    break;
                }
                depth++;
            }
            String text = player.isEyeInFluid(FluidTags.WATER)
                    ? "Depth: " + (depth + 1) + " blocks below the surface.  Altitude: Y " + (int) player.getY()
                    : "Not underwater.  Altitude: Y " + (int) player.getY();
            player.sendSystemMessage(Component.literal("[Depth Gauge] " + text).withStyle(ChatFormatting.AQUA));
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
