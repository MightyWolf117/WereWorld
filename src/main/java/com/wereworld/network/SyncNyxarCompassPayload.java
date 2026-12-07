package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.client.ClientRpgStatsData;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncNyxarCompassPayload(
        boolean active,
        int x,
        int y,
        int z
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SyncNyxarCompassPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "sync_nyxar_compass"));

    public static final StreamCodec<ByteBuf, SyncNyxarCompassPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public SyncNyxarCompassPayload decode(ByteBuf buf) {
            return new SyncNyxarCompassPayload(
                    ByteBufCodecs.BOOL.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf)
            );
        }

        @Override
        public void encode(ByteBuf buf, SyncNyxarCompassPayload p) {
            ByteBufCodecs.BOOL.encode(buf, p.active);
            ByteBufCodecs.VAR_INT.encode(buf, p.x);
            ByteBufCodecs.VAR_INT.encode(buf, p.y);
            ByteBufCodecs.VAR_INT.encode(buf, p.z);
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void send(ServerPlayer player, boolean active, int x, int y, int z) {
        PacketDistributor.sendToPlayer(player, new SyncNyxarCompassPayload(active, x, y, z));
    }

    public static void handle(SyncNyxarCompassPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            ClientRpgStatsData.hasNyxarEntrance = payload.active();
            ClientRpgStatsData.nyxarX = payload.x();
            ClientRpgStatsData.nyxarY = payload.y();
            ClientRpgStatsData.nyxarZ = payload.z();
        });
    }
}
