package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.client.ClientExplorationJournalData;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.LinkedHashMap;
import java.util.Map;

public record SyncExplorationJournalPayload(Map<String, Integer> kills) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SyncExplorationJournalPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "sync_exploration_journal"));

    public static final StreamCodec<ByteBuf, SyncExplorationJournalPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public SyncExplorationJournalPayload decode(ByteBuf buf) {
            int size = ByteBufCodecs.VAR_INT.decode(buf);
            Map<String, Integer> map = new LinkedHashMap<>();
            for (int i = 0; i < size; i++) {
                String id = ByteBufCodecs.STRING_UTF8.decode(buf);
                int count = ByteBufCodecs.VAR_INT.decode(buf);
                map.put(id, count);
            }
            return new SyncExplorationJournalPayload(map);
        }

        @Override
        public void encode(ByteBuf buf, SyncExplorationJournalPayload payload) {
            ByteBufCodecs.VAR_INT.encode(buf, payload.kills().size());
            payload.kills().forEach((id, count) -> {
                ByteBufCodecs.STRING_UTF8.encode(buf, id);
                ByteBufCodecs.VAR_INT.encode(buf, count);
            });
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncExplorationJournalPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientExplorationJournalData.update(payload.kills()));
    }
}
