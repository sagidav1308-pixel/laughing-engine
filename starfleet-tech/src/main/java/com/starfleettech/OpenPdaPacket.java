package com.starfleettech;

import com.starfleettech.client.ClientHooks;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.List;
import java.util.function.Supplier;

/** Tells the client to open the PDA, with the player's mission and scan progress. */
public record OpenPdaPacket(List<String> completed, List<String> scans, String dimension) {

    public static void encode(OpenPdaPacket packet, FriendlyByteBuf buf) {
        buf.writeCollection(packet.completed(), FriendlyByteBuf::writeUtf);
        buf.writeCollection(packet.scans(), FriendlyByteBuf::writeUtf);
        buf.writeUtf(packet.dimension());
    }

    public static OpenPdaPacket decode(FriendlyByteBuf buf) {
        List<String> completed = buf.readList(FriendlyByteBuf::readUtf);
        List<String> scans = buf.readList(FriendlyByteBuf::readUtf);
        String dimension = buf.readUtf();
        return new OpenPdaPacket(completed, scans, dimension);
    }

    public static void handle(OpenPdaPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.openPda(packet)));
        context.get().setPacketHandled(true);
    }
}
