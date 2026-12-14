package com.starfleettech;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/**
 * Right-click fires a beam. Sneak + right-click switches between damage mode
 * (default) and stun mode (heavy slowness and weakness, no damage).
 */
public class PhaserItem extends Item {
    private static final double RANGE = 40.0;
    private static final float DAMAGE = 10.0f;
    private static final int COOLDOWN_TICKS = 12;
    private static final String STUN_KEY = "stun";

    public PhaserItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                CompoundTag tag = stack.getOrCreateTag();
                boolean stun = !tag.getBoolean(STUN_KEY);
                tag.putBoolean(STUN_KEY, stun);
                player.displayClientMessage(Component.literal(
                        "Phaser set to " + (stun ? "STUN" : "DAMAGE")).withStyle(
                        stun ? ChatFormatting.AQUA : ChatFormatting.RED), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.pass(stack);
        }

        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            fire(serverLevel, player, stack.getOrCreateTag().getBoolean(STUN_KEY));
            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static void fire(ServerLevel level, Player player, boolean stun) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 farEnd = eye.add(look.scale(RANGE));

        BlockHitResult blockHit = level.clip(new ClipContext(
                eye, farEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        double maxDistance = blockHit.getType() == HitResult.Type.MISS
                ? RANGE : blockHit.getLocation().distanceTo(eye);
        Vec3 beamEnd = eye.add(look.scale(maxDistance));

        LivingEntity target = null;
        double best = maxDistance;
        AABB searchBox = player.getBoundingBox().expandTowards(look.scale(maxDistance)).inflate(1.0);
        for (Entity entity : level.getEntities(player, searchBox,
                e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator())) {
            Optional<Vec3> hit = entity.getBoundingBox().inflate(0.3).clip(eye, beamEnd);
            if (hit.isPresent()) {
                double distance = hit.get().distanceTo(eye);
                if (distance < best) {
                    best = distance;
                    target = (LivingEntity) entity;
                }
            }
        }

        double beamLength = target != null ? best : maxDistance;
        int steps = (int) (beamLength * 2);
        for (int i = 1; i <= steps; i++) {
            Vec3 point = eye.add(look.scale(i * 0.5));
            level.sendParticles(ParticleTypes.END_ROD, point.x, point.y, point.z, 1, 0.0, 0.0, 0.0, 0.0);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.8f, stun ? 2.0f : 1.4f);

        if (target != null) {
            if (stun) {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 4));
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 2));
            } else {
                target.hurt(player.damageSources().playerAttack(player), DAMAGE);
            }
        }
    }
}
