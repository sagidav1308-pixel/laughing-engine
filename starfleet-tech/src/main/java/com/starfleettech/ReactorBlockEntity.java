package com.starfleettech;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Stores the energy of a Fusion Reactor. */
public class ReactorBlockEntity extends BlockEntity {
    public static final int CAPACITY = 12000;

    private int energy;

    public ReactorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.REACTOR.get(), pos, state);
    }

    public int getEnergy() {
        return energy;
    }

    /** Adds energy, returns how much was accepted. */
    public int add(int amount) {
        int accepted = Math.max(0, Math.min(amount, CAPACITY - energy));
        energy += accepted;
        setChanged();
        return accepted;
    }

    /** Removes energy, returns how much was taken. */
    public int drain(int amount) {
        int taken = Math.max(0, Math.min(amount, energy));
        energy -= taken;
        setChanged();
        return taken;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Energy", energy);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        energy = tag.getInt("Energy");
    }
}
