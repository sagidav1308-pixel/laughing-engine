package com.starfleettech;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Map;

/** Dangerous planets. An Environmental Suit (or an Ad Astra space suit) protects you. */
public final class Hazards {
    public enum Type { HEAT, COLD, TOXIC }

    private static final Map<String, Type> BY_DIMENSION = Map.of(
            "starfleet_tech:vulcan", Type.HEAT,
            "starfleet_tech:qonos", Type.HEAT,
            "starfleet_tech:andoria", Type.COLD,
            "starfleet_tech:cardassia", Type.TOXIC);

    private static final String[][] PROTECTIVE_SETS = {
            {"starfleet_tech:eva_helmet", "starfleet_tech:eva_suit", "starfleet_tech:eva_leggings", "starfleet_tech:eva_boots"},
            {"ad_astra:space_helmet", "ad_astra:space_suit", "ad_astra:space_pants", "ad_astra:space_boots"},
            {"ad_astra:netherite_space_helmet", "ad_astra:netherite_space_suit", "ad_astra:netherite_space_pants", "ad_astra:netherite_space_boots"},
            {"ad_astra:jet_suit_helmet", "ad_astra:jet_suit", "ad_astra:jet_suit_pants", "ad_astra:jet_suit_boots"}
    };

    private Hazards() {}

    public static Type of(String dimension) {
        return BY_DIMENSION.get(dimension);
    }

    public static boolean isProtected(Player player) {
        for (String[] set : PROTECTIVE_SETS) {
            if (wearing(player, EquipmentSlot.HEAD, set[0]) && wearing(player, EquipmentSlot.CHEST, set[1])
                    && wearing(player, EquipmentSlot.LEGS, set[2]) && wearing(player, EquipmentSlot.FEET, set[3])) {
                return true;
            }
        }
        return false;
    }

    private static boolean wearing(Player player, EquipmentSlot slot, String id) {
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(player.getItemBySlot(slot).getItem());
        return key != null && key.toString().equals(id);
    }

    public static String warning(Type type) {
        return switch (type) {
            case HEAT -> "Extreme heat! You need an Environmental Suit.";
            case COLD -> "Freezing cold! You need an Environmental Suit.";
            case TOXIC -> "Toxic atmosphere! You need an Environmental Suit.";
        };
    }

    public static void apply(ServerPlayer player, Type type, boolean warn) {
        switch (type) {
            case HEAT -> {
                player.hurt(player.damageSources().onFire(), 1.0f);
                player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 100, 0, true, false, true));
            }
            case COLD -> {
                player.setTicksFrozen(Math.min(player.getTicksRequiredToFreeze() + 60, player.getTicksFrozen() + 80));
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, true, false, true));
            }
            case TOXIC -> {
                player.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0, true, true, true));
                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0, true, false, true));
            }
        }
        if (warn) {
            player.sendSystemMessage(Component.literal("[Hazard] " + warning(type)).withStyle(ChatFormatting.RED));
        }
    }
}
