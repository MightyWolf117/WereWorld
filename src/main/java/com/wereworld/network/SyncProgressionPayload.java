package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.client.ClientProgressionData;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncProgressionPayload(
        int progLevel,
        int progXp,
        int progXpNext,
        int skillPoints,
        int invAttack,
        int invDefense,
        int invLife,
        int resetCost,
        int agilityLevel,
        int trainingXp,
        int trainingXpNext,
        boolean maceSlamActive
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SyncProgressionPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "sync_progression"));

    public static final StreamCodec<ByteBuf, SyncProgressionPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public SyncProgressionPayload decode(ByteBuf buf) {
            return new SyncProgressionPayload(
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.BOOL.decode(buf)
            );
        }

        @Override
        public void encode(ByteBuf buf, SyncProgressionPayload p) {
            ByteBufCodecs.VAR_INT.encode(buf, p.progLevel());
            ByteBufCodecs.VAR_INT.encode(buf, p.progXp());
            ByteBufCodecs.VAR_INT.encode(buf, p.progXpNext());
            ByteBufCodecs.VAR_INT.encode(buf, p.skillPoints());
            ByteBufCodecs.VAR_INT.encode(buf, p.invAttack());
            ByteBufCodecs.VAR_INT.encode(buf, p.invDefense());
            ByteBufCodecs.VAR_INT.encode(buf, p.invLife());
            ByteBufCodecs.VAR_INT.encode(buf, p.resetCost());
            ByteBufCodecs.VAR_INT.encode(buf, p.agilityLevel());
            ByteBufCodecs.VAR_INT.encode(buf, p.trainingXp());
            ByteBufCodecs.VAR_INT.encode(buf, p.trainingXpNext());
            ByteBufCodecs.BOOL.encode(buf, p.maceSlamActive());
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncProgressionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            ClientProgressionData.progLevel = payload.progLevel();
            ClientProgressionData.progXp = payload.progXp();
            ClientProgressionData.progXpNext = payload.progXpNext();
            ClientProgressionData.skillPoints = payload.skillPoints();
            ClientProgressionData.invAttack = payload.invAttack();
            ClientProgressionData.invDefense = payload.invDefense();
            ClientProgressionData.invLife = payload.invLife();
            ClientProgressionData.resetCost = payload.resetCost();
            ClientProgressionData.agilityLevel = payload.agilityLevel();
            ClientProgressionData.trainingXp = payload.trainingXp();
            ClientProgressionData.trainingXpNext = payload.trainingXpNext();
            ClientProgressionData.maceSlamActive = payload.maceSlamActive();
        });
    }
}
