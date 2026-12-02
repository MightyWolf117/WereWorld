package com.wereworld.network;

import com.wereworld.WereWorld;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public record SyncDancePayload(int entityId, int durationTicks) implements CustomPacketPayload {

    public static final Map<Integer, Long> DANCING_UNTIL_TICK = new ConcurrentHashMap<>();

    public static final Type<SyncDancePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "sync_dance"));

    public static final StreamCodec<ByteBuf, SyncDancePayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeInt(p.entityId());
                buf.writeInt(p.durationTicks());
            },
            buf -> new SyncDancePayload(buf.readInt(), buf.readInt())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncDancePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            var level = context.player().level();
            if (payload.durationTicks() <= 0) {
                DANCING_UNTIL_TICK.remove(payload.entityId());
            } else {
                DANCING_UNTIL_TICK.put(payload.entityId(), level.getGameTime() + payload.durationTicks());
            }
        });
    }

    public static boolean isEntityDancingClient(int entityId, long gameTime) {
        Long until = DANCING_UNTIL_TICK.get(entityId);
        if (until == null) return false;
        if (until <= gameTime) {
            DANCING_UNTIL_TICK.remove(entityId);
            return false;
        }
        return true;
    }
}
