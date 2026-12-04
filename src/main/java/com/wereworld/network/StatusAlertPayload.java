package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.client.gui.RpgPlayerHudOverlay;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record StatusAlertPayload(String key, String label, int colorRgb, int durationMs) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<StatusAlertPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "status_alert"));

    public static final StreamCodec<ByteBuf, StatusAlertPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public StatusAlertPayload decode(ByteBuf buf) {
            return new StatusAlertPayload(
                    ByteBufCodecs.STRING_UTF8.decode(buf),
                    ByteBufCodecs.STRING_UTF8.decode(buf),
                    ByteBufCodecs.INT.decode(buf),
                    ByteBufCodecs.INT.decode(buf)
            );
        }

        @Override
        public void encode(ByteBuf buf, StatusAlertPayload p) {
            ByteBufCodecs.STRING_UTF8.encode(buf, p.key);
            ByteBufCodecs.STRING_UTF8.encode(buf, p.label);
            ByteBufCodecs.INT.encode(buf, p.colorRgb);
            ByteBufCodecs.INT.encode(buf, p.durationMs);
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void send(ServerPlayer player, String key, String label, int colorRgb, int durationMs) {
        PacketDistributor.sendToPlayer(player, new StatusAlertPayload(key, label, colorRgb, durationMs));
    }

    public static void handle(StatusAlertPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> RpgPlayerHudOverlay.addStatusAlert(
                payload.key(), payload.label(), payload.colorRgb(), payload.durationMs()));
    }
}
