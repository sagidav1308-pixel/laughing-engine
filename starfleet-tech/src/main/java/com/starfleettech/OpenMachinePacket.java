package com.starfleettech;

import com.starfleettech.client.ClientHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.List;
import java.util.function.Supplier;

/**
 * Opens (or refreshes) a machine screen. Entries are "1|label" (usable) or "0|label" (greyed out).
 * Detail lines starting with "+ " are shown green, "- " red. A mode below 0 closes the screen.
 */
public record OpenMachinePacket(int mode, BlockPos pos, String title, List<String> entries, int selected,
                                List<String> details, String actionLabel, boolean actionEnabled) {

    public static void encode(OpenMachinePacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.mode());
        buf.writeBlockPos(packet.pos());
        buf.writeUtf(packet.title());
        buf.writeCollection(packet.entries(), FriendlyByteBuf::writeUtf);
        buf.writeVarInt(packet.selected());
        buf.writeCollection(packet.details(), FriendlyByteBuf::writeUtf);
        buf.writeUtf(packet.actionLabel());
        buf.writeBoolean(packet.actionEnabled());
    }

    public static OpenMachinePacket decode(FriendlyByteBuf buf) {
        int mode = buf.readVarInt();
        BlockPos pos = buf.readBlockPos();
        String title = buf.readUtf();
        List<String> entries = buf.readList(FriendlyByteBuf::readUtf);
        int selected = buf.readVarInt();
        List<String> details = buf.readList(FriendlyByteBuf::readUtf);
        String actionLabel = buf.readUtf();
        boolean actionEnabled = buf.readBoolean();
        return new OpenMachinePacket(mode, pos, title, entries, selected, details, actionLabel, actionEnabled);
    }

    public static void handle(OpenMachinePacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.openMachine(packet)));
        context.get().setPacketHandled(true);
    }
}
