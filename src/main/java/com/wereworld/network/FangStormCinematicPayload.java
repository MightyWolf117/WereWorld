package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.client.FangStormClientHandler;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record FangStormCinematicPayload(boolean active, int durationTicks, double centerX, double centerY, double centerZ, float baseYaw) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<FangStormCinematicPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "fang_storm_cinematic"));

    public static final StreamCodec<ByteBuf, FangStormCinematicPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public FangStormCinematicPayload decode(ByteBuf buf) {
            return new FangStormCinematicPayload(
                    ByteBufCodecs.BOOL.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.FLOAT.decode(buf)
            );
        }

        @Override
        public void encode(ByteBuf buf, FangStormCinematicPayload p) {
            ByteBufCodecs.BOOL.encode(buf, p.active());
            ByteBufCodecs.VAR_INT.encode(buf, p.durationTicks());
            ByteBufCodecs.DOUBLE.encode(buf, p.centerX());
            ByteBufCodecs.DOUBLE.encode(buf, p.centerY());
            ByteBufCodecs.DOUBLE.encode(buf, p.centerZ());
            ByteBufCodecs.FLOAT.encode(buf, p.baseYaw());
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void send(ServerPlayer player, boolean active, int durationTicks, double cx, double cy, double cz, float baseYaw) {
        PacketDistributor.sendToPlayer(player, new FangStormCinematicPayload(active, durationTicks, cx, cy, cz, baseYaw));
    }

    public static void handle(FangStormCinematicPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> FangStormClientHandler.setCinematic(
                payload.active(), payload.durationTicks(),
                payload.centerX(), payload.centerY(), payload.centerZ(), payload.baseYaw()));
    }
}
