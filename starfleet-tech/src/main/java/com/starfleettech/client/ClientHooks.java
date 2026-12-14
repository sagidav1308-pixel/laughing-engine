package com.starfleettech.client;

import com.starfleettech.OpenMachinePacket;
import com.starfleettech.OpenPdaPacket;
import net.minecraft.client.Minecraft;

/** Client-only entry points. Only ever called through DistExecutor. */
public final class ClientHooks {
    private ClientHooks() {}

    public static void openMachine(OpenMachinePacket packet) {
        if (packet.mode() < 0) {
            Minecraft.getInstance().setScreen(null);
        } else {
            Minecraft.getInstance().setScreen(new MachineScreen(packet));
        }
    }

    public static void openPda(OpenPdaPacket packet) {
        Minecraft.getInstance().setScreen(new PdaScreen(packet.completed(), packet.scans(), packet.dimension()));
    }
}
