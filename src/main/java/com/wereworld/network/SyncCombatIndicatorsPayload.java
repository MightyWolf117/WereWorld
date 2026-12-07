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

public record SyncCombatIndicatorsPayload(
        double vengeancePts,
        boolean overwhelmPrep,
        int pierceLockSecs,
        int snatchSecs,
        String foodBuffLabel,
        int foodBuffColor,
        int foodBuffSecs,
        double deepWoundsPct,
        double damageDealtPct
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SyncCombatIndicatorsPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "sync_combat_indicators"));

    public static final StreamCodec<ByteBuf, SyncCombatIndicatorsPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public SyncCombatIndicatorsPayload decode(ByteBuf buf) {
            return new SyncCombatIndicatorsPayload(
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.BOOL.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.STRING_UTF8.decode(buf),
                    ByteBufCodecs.INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf)
            );
        }

        @Override
        public void encode(ByteBuf buf, SyncCombatIndicatorsPayload p) {
            ByteBufCodecs.DOUBLE.encode(buf, p.vengeancePts);
            ByteBufCodecs.BOOL.encode(buf, p.overwhelmPrep);
            ByteBufCodecs.VAR_INT.encode(buf, p.pierceLockSecs);
            ByteBufCodecs.VAR_INT.encode(buf, p.snatchSecs);
            ByteBufCodecs.STRING_UTF8.encode(buf, p.foodBuffLabel);
            ByteBufCodecs.INT.encode(buf, p.foodBuffColor);
            ByteBufCodecs.VAR_INT.encode(buf, p.foodBuffSecs);
            ByteBufCodecs.DOUBLE.encode(buf, p.deepWoundsPct);
            ByteBufCodecs.DOUBLE.encode(buf, p.damageDealtPct);
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void send(ServerPlayer player, double vengeancePts, boolean overwhelmPrep,
                            int pierceLockSecs, int snatchSecs,
                            String foodBuffLabel, int foodBuffColor, int foodBuffSecs,
                            double deepWoundsPct, double damageDealtPct) {
        PacketDistributor.sendToPlayer(player, new SyncCombatIndicatorsPayload(
                vengeancePts, overwhelmPrep, pierceLockSecs, snatchSecs,
                foodBuffLabel, foodBuffColor, foodBuffSecs, deepWoundsPct, damageDealtPct));
    }

    public static void handle(SyncCombatIndicatorsPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            ClientRpgStatsData.vengeancePts = payload.vengeancePts();
            ClientRpgStatsData.overwhelmPrep = payload.overwhelmPrep();
            ClientRpgStatsData.pierceLockSecs = payload.pierceLockSecs();
            ClientRpgStatsData.snatchSecs = payload.snatchSecs();
            ClientRpgStatsData.foodBuffLabel = payload.foodBuffLabel();
            ClientRpgStatsData.foodBuffColor = payload.foodBuffColor();
            ClientRpgStatsData.foodBuffSecs = payload.foodBuffSecs();
            ClientRpgStatsData.finalDeepWounds = payload.deepWoundsPct();
            ClientRpgStatsData.finalDamageDealt = payload.damageDealtPct();
        });
    }
}
