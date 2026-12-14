package com.starfleettech;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;

/** Right-click to open the PDA. */
public class PdaItem extends Item {
    public PdaItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            Missions.onOpenPda(serverPlayer);
            OpenPdaPacket packet = new OpenPdaPacket(
                    new ArrayList<>(PlayerData.getSet(serverPlayer, "missions")),
                    new ArrayList<>(PlayerData.getSet(serverPlayer, "scans")),
                    level.dimension().location().toString());
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> serverPlayer), packet);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
