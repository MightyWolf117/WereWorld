package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.achievements.AchievementsManager;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncAchievementsPayload(int mask) implements CustomPacketPayload {

    public static final Type<SyncAchievementsPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "sync_achievements"));

    public static final StreamCodec<ByteBuf, SyncAchievementsPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> buf.writeInt(p.mask()),
            buf -> new SyncAchievementsPayload(buf.readInt())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncAchievementsPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> AchievementsManager.clientUnlockedMask = payload.mask());
    }
}
