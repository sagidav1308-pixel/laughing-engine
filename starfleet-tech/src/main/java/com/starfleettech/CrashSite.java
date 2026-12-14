package com.starfleettech;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Builds the crash site at world spawn the first time anyone joins a new world:
 * a small islet with ship wreckage, a salvaged Fabricator and a supply chest.
 */
public final class CrashSite {
    private static final int RADIUS = 6;

    private CrashSite() {}

    private static class Flag extends SavedData {
        boolean built;

        static Flag load(CompoundTag tag) {
            Flag flag = new Flag();
            flag.built = tag.getBoolean("Built");
            return flag;
        }

        @Override
        public CompoundTag save(CompoundTag tag) {
            tag.putBoolean("Built", built);
            return tag;
        }
    }

    public static void buildIfNeeded(ServerPlayer player) {
        ServerLevel level = player.server.overworld();
        if (player.level().dimension() != Level.OVERWORLD) {
            return;
        }
        Flag flag = level.getDataStorage().computeIfAbsent(Flag::load, Flag::new, "starfleet_crash");
        if (flag.built) {
            return;
        }
        flag.built = true;
        flag.setDirty();

        BlockPos spawn = level.getSharedSpawnPos();
        int cx = spawn.getX();
        int cz = spawn.getZ();
        int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, cx, cz);

        boolean land = level.getBlockState(new BlockPos(cx, top - 1, cz)).getFluidState().isEmpty();

        // Islet: sand over sandstone, 4 deep, with a flat top at "top - 1".
        if (!land) {
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                if (dx * dx + dz * dz > RADIUS * RADIUS) {
                    continue;
                }
                for (int y = top - 5; y <= top - 1; y++) {
                    BlockPos pos = new BlockPos(cx + dx, y, cz + dz);
                    level.setBlock(pos, y >= top - 2 ? Blocks.SAND.defaultBlockState()
                            : Blocks.SANDSTONE.defaultBlockState(), 3);
                }
                for (int y = top; y <= top + 4; y++) {
                    BlockPos pos = new BlockPos(cx + dx, y, cz + dz);
                    if (!level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }

        }

        // Wreckage: broken hull plates, windows and lanterns.
        int[][] plates = {{-3, -1}, {-3, 0}, {-3, 1}, {3, -2}, {3, -1}, {-1, -3}, {0, -3}, {2, 3}, {1, 3}};
        for (int[] plate : plates) {
            BlockPos base = new BlockPos(cx + plate[0], top, cz + plate[1]);
            level.setBlock(base, Blocks.IRON_BLOCK.defaultBlockState(), 3);
            if ((plate[0] + plate[1]) % 2 == 0) {
                level.setBlock(base.above(), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            }
        }
        level.setBlock(new BlockPos(cx - 3, top + 1, cz), Blocks.GLASS.defaultBlockState(), 3);
        level.setBlock(new BlockPos(cx + 3, top + 1, cz - 1), Blocks.GLASS.defaultBlockState(), 3);
        level.setBlock(new BlockPos(cx - 3, top + 2, cz), Blocks.LANTERN.defaultBlockState(), 3);
        level.setBlock(new BlockPos(cx, top, cz + 3), Blocks.LANTERN.defaultBlockState(), 3);
        level.setBlock(new BlockPos(cx + 2, top, cz - 2), Blocks.GLASS.defaultBlockState(), 3);

        // Salvaged Fabricator and the supply chest.
        level.setBlock(new BlockPos(cx + 1, top, cz - 1), ModBlocks.FABRICATOR.get().defaultBlockState(), 3);
        BlockPos chestPos = new BlockPos(cx - 1, top, cz + 1);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 3);
        if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            ItemStack[] supplies = {
                    new ItemStack(Items.OAK_BOAT, 1),
                    new ItemStack(Items.IRON_PICKAXE, 1),
                    new ItemStack(Items.IRON_INGOT, 10),
                    new ItemStack(Items.REDSTONE, 6),
                    new ItemStack(Items.GLASS, 6),
                    new ItemStack(Items.OAK_LOG, 6),
                    new ItemStack(Items.COOKED_COD, 8),
                    new ItemStack(Items.TORCH, 8)
            };
            for (int i = 0; i < supplies.length; i++) {
                chest.setItem(i, supplies[i]);
            }
            chest.setChanged();
        }

        if (!land) {
            plantTree(level, cx + 4, top, cz - 3);
            plantTree(level, cx - 4, top, cz + 3);
        }

        int standY = level.getHeight(Heightmap.Types.WORLD_SURFACE, cx, cz + 4);
        player.teleportTo(cx + 0.5, standY, cz + 4.5);
        player.sendSystemMessage(Component.literal("[Ship Log] Wreckage located. Check the supply chest and the salvaged Fabricator.")
                .withStyle(ChatFormatting.AQUA));
    }

    private static void plantTree(ServerLevel level, int x, int top, int z) {
        level.setBlock(new BlockPos(x, top - 1, z), Blocks.GRASS_BLOCK.defaultBlockState(), 3);
        for (int y = 0; y < 4; y++) {
            level.setBlock(new BlockPos(x, top + y, z), Blocks.OAK_LOG.defaultBlockState(), 3);
        }
        for (int dy = 2; dy <= 4; dy++) {
            int reach = dy == 4 ? 1 : 2;
            for (int dx = -reach; dx <= reach; dx++) {
                for (int dz = -reach; dz <= reach; dz++) {
                    BlockPos pos = new BlockPos(x + dx, top + dy, z + dz);
                    if (level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, Blocks.OAK_LEAVES.defaultBlockState(), 3);
                    }
                }
            }
        }
    }
}
