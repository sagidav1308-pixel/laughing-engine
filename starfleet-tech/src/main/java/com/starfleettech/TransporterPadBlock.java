package com.starfleettech;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Right-click with a Tricorder: change the channel (1-8).
 * Right-click with an empty hand: beam to the next pad on the same channel (300 energy).
 */
public class TransporterPadBlock extends Block implements PowerNode {
    public static final IntegerProperty CHANNEL = IntegerProperty.create("channel", 1, 8);
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 3, 16);
    private static int energyCost() {
        return Config.TRANSPORTER_COST.get();
    }

    public TransporterPadBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(CHANNEL, 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CHANNEL);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        if (!level.isClientSide && level instanceof ServerLevel serverLevel && !oldState.is(state.getBlock())) {
            PadRegistry.get(serverLevel).add(pos);
        }
        super.onPlace(state, level, pos, oldState, moving);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!level.isClientSide && level instanceof ServerLevel serverLevel && !state.is(newState.getBlock())) {
            PadRegistry.get(serverLevel).remove(pos);
        }
        super.onRemove(state, level, pos, newState, moving);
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

        ItemStack held = player.getItemInHand(hand);
        if (held.is(ModItems.TRICORDER.get())) {
            int next = state.getValue(CHANNEL) % 8 + 1;
            level.setBlock(pos, state.setValue(CHANNEL, next), 3);
            say(player, "Pad channel set to " + next + ".", ChatFormatting.AQUA);
            return InteractionResult.CONSUME;
        }

        transport(serverLevel, pos, state, serverPlayer);
        return InteractionResult.CONSUME;
    }

    private void transport(ServerLevel level, BlockPos pos, BlockState state, ServerPlayer player) {
        int channel = state.getValue(CHANNEL);
        List<BlockPos> network = new ArrayList<>();
        network.add(pos);
        for (BlockPos other : PadRegistry.get(level).all()) {
            if (other.equals(pos) || !level.isLoaded(other)) {
                continue;
            }
            BlockState otherState = level.getBlockState(other);
            if (otherState.is(this) && otherState.getValue(CHANNEL) == channel) {
                network.add(other);
            }
        }
        if (network.size() < 2) {
            say(player, "No other pad on channel " + channel + ". Set another pad to the same channel "
                    + "with a Tricorder.", ChatFormatting.YELLOW);
            return;
        }
        if (!PowerNet.draw(level, pos, energyCost())) {
            say(player, "The pad needs " + energyCost() + " energy. Connect it to a fueled Fusion Reactor "
                    + "through Power Conduits.", ChatFormatting.RED);
            return;
        }

        network.sort(Comparator.comparingLong(BlockPos::asLong));
        BlockPos target = network.get((network.indexOf(pos) + 1) % network.size());

        Vec3 destination = Vec3.atCenterOf(target);
        if (ShipBridge.isAvailable()) {
            try {
                destination = ShipBridge.getWorldPos(level, target);
            } catch (ReflectiveOperationException | RuntimeException e) {
                StarfleetTech.LOGGER.warn("Transporter could not convert the target pad to world coordinates", e);
            }
        }
        destination = destination.add(0.0, 0.6, 0.0);

        level.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1.0, player.getZ(),
                40, 0.4, 0.8, 0.4, 0.2);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8f, 1.4f);
        player.teleportTo(destination.x, destination.y, destination.z);
        level.sendParticles(ParticleTypes.PORTAL, destination.x, destination.y + 1.0, destination.z,
                40, 0.4, 0.8, 0.4, 0.2);
        Missions.onTransport(player);
    }

    private static void say(Player player, String text, ChatFormatting color) {
        player.sendSystemMessage(Component.literal("[Transporter] " + text).withStyle(color));
    }
}
