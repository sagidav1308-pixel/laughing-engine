package com.starfleettech;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, StarfleetTech.MOD_ID);

    public static final RegistryObject<BlockEntityType<ReactorBlockEntity>> REACTOR =
            BLOCK_ENTITIES.register("fusion_reactor",
                    () -> BlockEntityType.Builder.of(ReactorBlockEntity::new,
                            ModBlocks.FUSION_REACTOR.get()).build(null));
}
