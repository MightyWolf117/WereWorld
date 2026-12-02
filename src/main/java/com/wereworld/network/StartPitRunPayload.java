package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.dungeon.PitOfTheFallenManager;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record StartPitRunPayload(int minutes, String sacrificeStat) implements CustomPacketPayload {

    public static final Type<StartPitRunPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "start_pit_run"));

    public static final StreamCodec<ByteBuf, StartPitRunPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeInt(p.minutes());
                ByteBufCodecs.STRING_UTF8.encode(buf, p.sacrificeStat());
            },
            buf -> new StartPitRunPayload(buf.readInt(), ByteBufCodecs.STRING_UTF8.decode(buf))
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(StartPitRunPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                if (!payload.sacrificeStat().isEmpty()) {
                    sp.getPersistentData().putString("wereworld_pit_sacrifice_stat", payload.sacrificeStat());
                }
                PitOfTheFallenManager.startRun(sp, payload.minutes());
            }
        });
    }
}
