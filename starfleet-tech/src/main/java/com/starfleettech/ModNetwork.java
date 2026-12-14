package com.starfleettech;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(StarfleetTech.MOD_ID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private static boolean registered;

    private ModNetwork() {}

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        CHANNEL.registerMessage(0, OpenPdaPacket.class,
                OpenPdaPacket::encode, OpenPdaPacket::decode, OpenPdaPacket::handle);
        CHANNEL.registerMessage(1, OpenMachinePacket.class,
                OpenMachinePacket::encode, OpenMachinePacket::decode, OpenMachinePacket::handle);
        CHANNEL.registerMessage(2, MachineActionPacket.class,
                MachineActionPacket::encode, MachineActionPacket::decode, MachineActionPacket::handle);
    }
}
