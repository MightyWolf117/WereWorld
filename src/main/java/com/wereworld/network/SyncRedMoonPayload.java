package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.client.ClientRedMoonData;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncRedMoonPayload(boolean active, int remainingTicks) implements CustomPacketPayload {

    public static final Type<SyncRedMoonPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "sync_red_moon"));

    public static final StreamCodec<ByteBuf, SyncRedMoonPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeBoolean(payload.active);
                buf.writeInt(payload.remainingTicks);
            },
            buf -> new SyncRedMoonPayload(buf.readBoolean(), buf.readInt())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncRedMoonPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientRedMoonData.update(payload.active, payload.remainingTicks));
    }
}
