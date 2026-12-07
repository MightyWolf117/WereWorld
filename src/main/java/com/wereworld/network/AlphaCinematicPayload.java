package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.client.AlphaCinematicClientHandler;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record AlphaCinematicPayload(boolean active, int durationTicks) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<AlphaCinematicPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "alpha_cinematic"));

    public static final StreamCodec<ByteBuf, AlphaCinematicPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public AlphaCinematicPayload decode(ByteBuf buf) {
            return new AlphaCinematicPayload(ByteBufCodecs.BOOL.decode(buf), ByteBufCodecs.VAR_INT.decode(buf));
        }

        @Override
        public void encode(ByteBuf buf, AlphaCinematicPayload p) {
            ByteBufCodecs.BOOL.encode(buf, p.active);
            ByteBufCodecs.VAR_INT.encode(buf, p.durationTicks);
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void send(ServerPlayer player, boolean active, int durationTicks) {
        PacketDistributor.sendToPlayer(player, new AlphaCinematicPayload(active, durationTicks));
    }

    public static void handle(AlphaCinematicPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> AlphaCinematicClientHandler.setCinematic(payload.active(), payload.durationTicks()));
    }
}
