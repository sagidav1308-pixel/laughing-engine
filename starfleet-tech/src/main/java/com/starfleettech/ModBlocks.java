package com.starfleettech;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, StarfleetTech.MOD_ID);

    // Ship parts.
    public static final RegistryObject<Block> HELM_CONSOLE = registerBlock("helm_console",
            () -> new HelmConsoleBlock(metal(3.0f).lightLevel(state -> 6)));

    public static final RegistryObject<Block> IMPULSE_ENGINE = registerBlock("impulse_engine",
            () -> new DriveBlock(metal(3.0f).lightLevel(state -> 8), "Impulse Engine"));

    public static final RegistryObject<Block> WARP_CORE = registerBlock("warp_core",
            () -> new DriveBlock(metal(4.0f).lightLevel(state -> 12), "Warp Core"));

    public static final RegistryObject<Block> WARP_CONSOLE = registerBlock("warp_console",
            () -> new WarpConsoleBlock(metal(3.0f).lightLevel(state -> 10)));

    // Tech.
    public static final RegistryObject<Block> REPLICATOR = registerBlock("replicator",
            () -> new ReplicatorBlock(metal(3.0f).lightLevel(state -> 6)));

    public static final RegistryObject<Block> FABRICATOR = registerBlock("fabricator",
            () -> new FabricatorBlock(metal(3.0f).lightLevel(state -> 6)));

    public static final RegistryObject<Block> POWER_CONDUIT = registerBlock("power_conduit",
            () -> new PowerConduitBlock(metal(2.0f).lightLevel(state -> 3)));

    public static final RegistryObject<Block> FUSION_REACTOR = registerBlock("fusion_reactor",
            () -> new FusionReactorBlock(metal(4.0f).lightLevel(state -> 12)));

    public static final RegistryObject<Block> SENSOR_ARRAY = registerBlock("sensor_array",
            () -> new SensorArrayBlock(metal(3.0f).lightLevel(state -> 6)));

    public static final RegistryObject<Block> TRANSPORTER_PAD = registerBlock("transporter_pad",
            () -> new TransporterPadBlock(metal(3.0f).noOcclusion().lightLevel(state -> 8)));

    public static final RegistryObject<Block> HABITAT_MODULE = registerBlock("habitat_module",
            () -> new HabitatModuleBlock(metal(3.0f).lightLevel(state -> 10)));

    // World.
    public static final RegistryObject<Block> DILITHIUM_ORE = registerBlock("dilithium_ore",
            () -> new Block(BlockBehaviour.Properties.of()
                    .strength(3.0f, 3.0f).requiresCorrectToolForDrops().sound(SoundType.STONE)
                    .lightLevel(state -> 4)));

    private static BlockBehaviour.Properties metal(float strength) {
        return BlockBehaviour.Properties.of()
                .strength(strength).requiresCorrectToolForDrops().sound(SoundType.METAL);
    }

    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block) {
        RegistryObject<T> registered = BLOCKS.register(name, block);
        ModItems.ITEMS.register(name, () -> new BlockItem(registered.get(), new Item.Properties()));
        return registered;
    }
}
