package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.client.ClientCorruptionData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncCorruptionPayload(
        double corruption,
        int stage,
        boolean arcaneBeast,
        double usableHpPct,
        boolean qteActive,
        int qteProgress,
        int qteTarget,
        int qteTicksLeft,
        String lunarPassiveFaction,
        boolean lunarPassiveEnabled
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SyncCorruptionPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "sync_corruption"));

    public static final StreamCodec<FriendlyByteBuf, SyncCorruptionPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public SyncCorruptionPayload decode(FriendlyByteBuf buf) {
            return new SyncCorruptionPayload(
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.BOOL.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.BOOL.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.STRING_UTF8.decode(buf),
                    ByteBufCodecs.BOOL.decode(buf)
            );
        }

        @Override
        public void encode(FriendlyByteBuf buf, SyncCorruptionPayload p) {
            ByteBufCodecs.DOUBLE.encode(buf, p.corruption);
            ByteBufCodecs.VAR_INT.encode(buf, p.stage);
            ByteBufCodecs.BOOL.encode(buf, p.arcaneBeast);
            ByteBufCodecs.DOUBLE.encode(buf, p.usableHpPct);
            ByteBufCodecs.BOOL.encode(buf, p.qteActive);
            ByteBufCodecs.VAR_INT.encode(buf, p.qteProgress);
            ByteBufCodecs.VAR_INT.encode(buf, p.qteTarget);
            ByteBufCodecs.VAR_INT.encode(buf, p.qteTicksLeft);
            ByteBufCodecs.STRING_UTF8.encode(buf, p.lunarPassiveFaction != null ? p.lunarPassiveFaction : "none");
            ByteBufCodecs.BOOL.encode(buf, p.lunarPassiveEnabled);
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnClient(SyncCorruptionPayload p, IPayloadContext context) {
        context.enqueueWork(() -> {
            ClientCorruptionData.corruption = p.corruption();
            ClientCorruptionData.stage = p.stage();
            ClientCorruptionData.arcaneBeast = p.arcaneBeast();
            ClientCorruptionData.usableHpPct = p.usableHpPct();
            ClientCorruptionData.qteActive = p.qteActive();
            ClientCorruptionData.qteProgress = p.qteProgress();
            ClientCorruptionData.qteTarget = p.qteTarget();
            ClientCorruptionData.qteTicksLeft = p.qteTicksLeft();
            ClientCorruptionData.lunarPassiveFaction = p.lunarPassiveFaction() != null ? p.lunarPassiveFaction() : "none";
            ClientCorruptionData.lunarPassiveEnabled = p.lunarPassiveEnabled();
        });
    }
}
