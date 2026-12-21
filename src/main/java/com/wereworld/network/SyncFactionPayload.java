package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.client.ClientFactionData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncFactionPayload(
        String factionId,
        int reputation,
        int rank,
        int repHunters,
        int repWild,
        int repTrue,
        boolean canSummon
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SyncFactionPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "sync_faction"));

    public static final StreamCodec<FriendlyByteBuf, SyncFactionPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, SyncFactionPayload::factionId,
            ByteBufCodecs.INT, SyncFactionPayload::reputation,
            ByteBufCodecs.INT, SyncFactionPayload::rank,
            ByteBufCodecs.INT, SyncFactionPayload::repHunters,
            ByteBufCodecs.INT, SyncFactionPayload::repWild,
            ByteBufCodecs.INT, SyncFactionPayload::repTrue,
            ByteBufCodecs.BOOL, SyncFactionPayload::canSummon,
            SyncFactionPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnClient(SyncFactionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            ClientFactionData.factionId = payload.factionId();
            ClientFactionData.reputation = payload.reputation();
            ClientFactionData.rank = payload.rank();
            ClientFactionData.repHunters = payload.repHunters();
            ClientFactionData.repWild = payload.repWild();
            ClientFactionData.repTrue = payload.repTrue();
            ClientFactionData.canSummon = payload.canSummon();
        });
    }
}
