package com.starfleettech;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Sent by a machine screen: select an entry, and optionally run the machine's action. */
public record MachineActionPacket(int mode, BlockPos pos, int index, boolean act) {

    public static void encode(MachineActionPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.mode());
        buf.writeBlockPos(packet.pos());
        buf.writeVarInt(packet.index());
        buf.writeBoolean(packet.act());
    }

    public static MachineActionPacket decode(FriendlyByteBuf buf) {
        return new MachineActionPacket(buf.readVarInt(), buf.readBlockPos(), buf.readVarInt(), buf.readBoolean());
    }

    public static void handle(MachineActionPacket packet, Supplier<NetworkEvent.Context> context) {
        ServerPlayer sender = context.get().getSender();
        context.get().enqueueWork(() -> {
            if (sender != null) {
                Machines.handle(sender, packet.pos(), packet.mode(), packet.index(), packet.act());
            }
        });
        context.get().setPacketHandled(true);
    }
}
