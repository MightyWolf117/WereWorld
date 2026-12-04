package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.client.ClientLycanthropyData;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncLycanthropyPayload(
        boolean isLycanthrope,
        boolean isTransformed,
        boolean isAlpha,
        int karma,
        int controlLevel,
        int wildLevel,
        int evolutionPoints,
        int alphaHp,
        int alphaDef,
        int alphaSpd,
        int alphaJump,
        int alphaAtk,
        boolean isBrutalSprint
) implements CustomPacketPayload {

    public static final Type<SyncLycanthropyPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "sync_lycanthropy"));

    public static final StreamCodec<ByteBuf, SyncLycanthropyPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> payload.write(buf),
            SyncLycanthropyPayload::read
    );

    public void write(ByteBuf buf) {
        buf.writeBoolean(isLycanthrope);
        buf.writeBoolean(isTransformed);
        buf.writeBoolean(isAlpha);
        buf.writeInt(karma);
        buf.writeInt(controlLevel);
        buf.writeInt(wildLevel);
        buf.writeInt(evolutionPoints);
        buf.writeInt(alphaHp);
        buf.writeInt(alphaDef);
        buf.writeInt(alphaSpd);
        buf.writeInt(alphaJump);
        buf.writeInt(alphaAtk);
        buf.writeBoolean(isBrutalSprint);
    }

    public static SyncLycanthropyPayload read(ByteBuf buf) {
        return new SyncLycanthropyPayload(
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readInt(),
                buf.readInt(),
                buf.readInt(),
                buf.readInt(),
                buf.readInt(),
                buf.readInt(),
                buf.readInt(),
                buf.readInt(),
                buf.readInt(),
                buf.readBoolean()
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncLycanthropyPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientLycanthropyData.update(payload));
    }
}
