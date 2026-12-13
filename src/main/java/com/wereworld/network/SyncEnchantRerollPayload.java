package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.client.ClientEnchantRerollData;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncEnchantRerollPayload(int xpRerolls, int mineralRerolls, int xpBoost) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SyncEnchantRerollPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "sync_enchant_reroll"));

    public static final StreamCodec<ByteBuf, SyncEnchantRerollPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SyncEnchantRerollPayload::xpRerolls,
            ByteBufCodecs.VAR_INT, SyncEnchantRerollPayload::mineralRerolls,
            ByteBufCodecs.VAR_INT, SyncEnchantRerollPayload::xpBoost,
            SyncEnchantRerollPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncEnchantRerollPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            ClientEnchantRerollData.xpRerolls = payload.xpRerolls();
            ClientEnchantRerollData.mineralRerolls = payload.mineralRerolls();
            ClientEnchantRerollData.xpBoost = payload.xpBoost();
        });
    }
}
