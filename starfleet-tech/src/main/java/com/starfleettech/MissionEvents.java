package com.starfleettech;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = StarfleetTech.MOD_ID)
public final class MissionEvents {
    private MissionEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (event.player instanceof ServerPlayer player && player.tickCount % 40 == 0) {
            Missions.onTick(player);
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Missions.onLogin(player);
        }
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ResourceLocation to = event.getTo().location();
            Missions.onEnterDimension(player, to.toString());
        }
    }

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer dead) {
            CompoundTag root = PlayerData.root(dead);
            root.putString("death_dim", dead.level().dimension().location().toString());
            root.putInt("death_x", dead.getBlockX());
            root.putInt("death_y", dead.getBlockY());
            root.putInt("death_z", dead.getBlockZ());
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CompoundTag root = PlayerData.root(player);
            if (root.contains("death_dim")) {
                player.sendSystemMessage(net.minecraft.network.chat.Component.literal("[Ship Log] You died at "
                        + root.getInt("death_x") + ", " + root.getInt("death_y") + ", " + root.getInt("death_z")
                        + " in " + root.getString("death_dim") + ".")
                        .withStyle(net.minecraft.ChatFormatting.YELLOW));
            }
        }
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer player) {
            LivingEntity dead = event.getEntity();
            boolean holdingPhaser = player.getMainHandItem().is(ModItems.PHASER.get());
            Missions.onKill(player, dead instanceof Enemy, holdingPhaser);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        CompoundTag original = event.getOriginal().getPersistentData();
        if (original.contains(PlayerData.ROOT)) {
            event.getEntity().getPersistentData().put(PlayerData.ROOT, original.getCompound(PlayerData.ROOT).copy());
        }
    }
}
