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

public record BossRoarEffectPayload(
        int shakeTicks,
        int shakeIntensity,
        String alertText,
        int colorRgb
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<BossRoarEffectPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "boss_roar_effect"));

    public static final StreamCodec<ByteBuf, BossRoarEffectPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public BossRoarEffectPayload decode(ByteBuf buf) {
            return new BossRoarEffectPayload(
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.STRING_UTF8.decode(buf),
                    ByteBufCodecs.INT.decode(buf)
            );
        }

        @Override
        public void encode(ByteBuf buf, BossRoarEffectPayload p) {
            ByteBufCodecs.VAR_INT.encode(buf, p.shakeTicks);
            ByteBufCodecs.VAR_INT.encode(buf, p.shakeIntensity);
            ByteBufCodecs.STRING_UTF8.encode(buf, p.alertText);
            ByteBufCodecs.INT.encode(buf, p.colorRgb);
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void send(ServerPlayer player, int shakeTicks, int shakeIntensity, String alertText, int colorRgb) {
        PacketDistributor.sendToPlayer(player, new BossRoarEffectPayload(shakeTicks, shakeIntensity, alertText, colorRgb));
    }

    public static void handle(BossRoarEffectPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            RpgPlayerHudOverlay.triggerHudShake(payload.shakeTicks(), payload.shakeIntensity());
            if (!payload.alertText().isEmpty()) {
                RpgPlayerHudOverlay.addStatusAlert("boss_roar", payload.alertText(), payload.colorRgb(), 3500);
            }
        });
    }
}
