package com.starfleettech;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Once a second: dive gear effects, habitat air refills and planet hazards. */
@Mod.EventBusSubscriber(modid = StarfleetTech.MOD_ID)
public final class GearEvents {
    private GearEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || player.tickCount % 20 != 0) {
            return;
        }
        diveGear(player);
        habitat(player);
        hazards(player);
    }

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        if (player.isEyeInFluid(FluidTags.WATER)
                && player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.REBREATHER.get())) {
            float speed = event.getNewSpeed() * 5.0f;
            if (!player.onGround()) {
                speed *= 5.0f;
            }
            event.setNewSpeed(speed);
        }
    }

    private static void diveGear(ServerPlayer player) {
        int seconds = player.tickCount / 20;
        boolean submerged = player.isEyeInFluid(FluidTags.WATER);
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        ItemStack feet = player.getItemBySlot(EquipmentSlot.FEET);

        if (submerged && head.is(ModItems.REBREATHER.get())) {
            player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 60, 0, true, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.CONDUIT_POWER, 60, 0, true, false, true));
            int period = chest.is(ModItems.OXYGEN_TANK.get()) ? 10 : 5;
            if (seconds % period == 0) {
                head.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(EquipmentSlot.HEAD));
            }
        }
        if (submerged && chest.is(ModItems.OXYGEN_TANK.get())) {
            player.setAirSupply(Math.min(player.getMaxAirSupply(), player.getAirSupply() + 10));
            if (seconds % 10 == 0) {
                chest.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(EquipmentSlot.CHEST));
            }
        }
        if (player.isInWater() && feet.is(ModItems.FINS.get())) {
            player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 60, 0, true, false, true));
        }
    }

    private static void habitat(ServerPlayer player) {
        if (player.getAirSupply() >= player.getMaxAirSupply()) {
            return;
        }
        ServerLevel level = player.serverLevel();
        BlockPos origin = player.blockPosition();
        int r = HabitatModuleBlock.RADIUS;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    cursor.set(origin.getX() + x, origin.getY() + y, origin.getZ() + z);
                    if (level.getBlockState(cursor).is(ModBlocks.HABITAT_MODULE.get())
                            && PowerNet.draw(level, cursor.immutable(), Config.HABITAT_COST.get())) {
                        player.setAirSupply(player.getMaxAirSupply());
                        return;
                    }
                }
            }
        }
    }

    private static void hazards(ServerPlayer player) {
        if (!Config.HAZARDS_ENABLED.get() || player.isCreative() || player.isSpectator()) {
            return;
        }
        Hazards.Type type = Hazards.of(player.level().dimension().location().toString());
        if (type == null || Hazards.isProtected(player)) {
            return;
        }
        int seconds = player.tickCount / 20;
        if (seconds % 2 == 0) {
            Hazards.apply(player, type, seconds % 10 == 0);
        }
    }
}
