package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.client.gui.PitTimerScreen;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record OpenPitTimerPayload(int passiveId) implements CustomPacketPayload {

    public static final Type<OpenPitTimerPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "open_pit_timer"));

    public static final StreamCodec<ByteBuf, OpenPitTimerPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> buf.writeInt(p.passiveId()),
            buf -> new OpenPitTimerPayload(buf.readInt())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(OpenPitTimerPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.gui != null) {
                mc.gui.setScreen(new PitTimerScreen(payload.passiveId()));
            }
        });
    }
}
