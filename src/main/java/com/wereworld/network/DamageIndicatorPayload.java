package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.client.gui.RpgPlayerHudOverlay;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record DamageIndicatorPayload(double x, double y, double z, float amount, boolean isCrit) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<DamageIndicatorPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "damage_indicator"));

    public static final StreamCodec<ByteBuf, DamageIndicatorPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public DamageIndicatorPayload decode(ByteBuf buf) {
            return new DamageIndicatorPayload(
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.FLOAT.decode(buf),
                    ByteBufCodecs.BOOL.decode(buf)
            );
        }

        @Override
        public void encode(ByteBuf buf, DamageIndicatorPayload p) {
            ByteBufCodecs.DOUBLE.encode(buf, p.x);
            ByteBufCodecs.DOUBLE.encode(buf, p.y);
            ByteBufCodecs.DOUBLE.encode(buf, p.z);
            ByteBufCodecs.FLOAT.encode(buf, p.amount);
            ByteBufCodecs.BOOL.encode(buf, p.isCrit);
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(DamageIndicatorPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> RpgPlayerHudOverlay.addDamageIndicator(
                payload.x(), payload.y(), payload.z(), payload.amount(), payload.isCrit()));
    }
}
