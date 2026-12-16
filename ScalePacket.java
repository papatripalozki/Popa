package com.tinysize;

import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public class ScalePacket {
    private final UUID id;
    private final float scale;

    public ScalePacket(UUID id, float scale) {
        this.id = id;
        this.scale = scale;
    }

    public static void encode(ScalePacket packet, FriendlyByteBuf buf) {
        buf.writeUUID(packet.id);
        buf.writeFloat(packet.scale);
    }

    public static ScalePacket decode(FriendlyByteBuf buf) {
        return new ScalePacket(buf.readUUID(), buf.readFloat());
    }

    public static void handle(ScalePacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.apply(packet.id, packet.scale)));
        ctx.get().setPacketHandled(true);
    }
}
