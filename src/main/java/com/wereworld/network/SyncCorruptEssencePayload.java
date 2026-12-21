package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.client.ClientCorruptEssenceData;
import com.wereworld.lycanthropy.CorruptEssenceManager;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncCorruptEssencePayload(boolean active) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SyncCorruptEssencePayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "sync_corrupt_essence"));

    public static final StreamCodec<ByteBuf, SyncCorruptEssencePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, SyncCorruptEssencePayload::active,
            SyncCorruptEssencePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncCorruptEssencePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            ClientCorruptEssenceData.active = payload.active();
            var player = Minecraft.getInstance().player;
            if (player != null) {
                player.getPersistentData().putBoolean(CorruptEssenceManager.TAG_ACTIVE, payload.active());
            }
        });
    }
}
