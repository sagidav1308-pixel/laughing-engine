package com.starfleettech;

import net.minecraft.world.level.block.Block;

/** Carries power between reactors and machines that touch it. */
public class PowerConduitBlock extends Block implements PowerNode {
    public PowerConduitBlock(Properties properties) {
        super(properties);
    }
}
