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
        int snatchSecs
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
                    ByteBufCodecs.VAR_INT.decode(buf)
            );
        }

        @Override
        public void encode(ByteBuf buf, SyncCombatIndicatorsPayload p) {
            ByteBufCodecs.DOUBLE.encode(buf, p.vengeancePts);
            ByteBufCodecs.BOOL.encode(buf, p.overwhelmPrep);
            ByteBufCodecs.VAR_INT.encode(buf, p.pierceLockSecs);
            ByteBufCodecs.VAR_INT.encode(buf, p.snatchSecs);
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void send(ServerPlayer player, double vengeancePts, boolean overwhelmPrep, int pierceLockSecs, int snatchSecs) {
        PacketDistributor.sendToPlayer(player, new SyncCombatIndicatorsPayload(vengeancePts, overwhelmPrep, pierceLockSecs, snatchSecs));
    }

    public static void handle(SyncCombatIndicatorsPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            ClientRpgStatsData.vengeancePts = payload.vengeancePts();
            ClientRpgStatsData.overwhelmPrep = payload.overwhelmPrep();
            ClientRpgStatsData.pierceLockSecs = payload.pierceLockSecs();
            ClientRpgStatsData.snatchSecs = payload.snatchSecs();
        });
    }
}
