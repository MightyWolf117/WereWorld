package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.client.FangStormClientHandler;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

public record OpenFangStormFilterPayload(List<TargetEntry> entries) implements CustomPacketPayload {

    public record TargetEntry(String typeId, String displayName, String categoryTag, int count) {}

    public static final CustomPacketPayload.Type<OpenFangStormFilterPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "open_fang_storm_filter"));

    public static final StreamCodec<ByteBuf, OpenFangStormFilterPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public OpenFangStormFilterPayload decode(ByteBuf buf) {
            int size = ByteBufCodecs.VAR_INT.decode(buf);
            List<TargetEntry> list = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                String typeId = ByteBufCodecs.STRING_UTF8.decode(buf);
                String name = ByteBufCodecs.STRING_UTF8.decode(buf);
                String cat = ByteBufCodecs.STRING_UTF8.decode(buf);
                int count = ByteBufCodecs.VAR_INT.decode(buf);
                list.add(new TargetEntry(typeId, name, cat, count));
            }
            return new OpenFangStormFilterPayload(list);
        }

        @Override
        public void encode(ByteBuf buf, OpenFangStormFilterPayload p) {
            ByteBufCodecs.VAR_INT.encode(buf, p.entries().size());
            for (TargetEntry e : p.entries()) {
                ByteBufCodecs.STRING_UTF8.encode(buf, e.typeId());
                ByteBufCodecs.STRING_UTF8.encode(buf, e.displayName());
                ByteBufCodecs.STRING_UTF8.encode(buf, e.categoryTag());
                ByteBufCodecs.VAR_INT.encode(buf, e.count());
            }
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void send(ServerPlayer player, List<TargetEntry> entries) {
        PacketDistributor.sendToPlayer(player, new OpenFangStormFilterPayload(entries));
    }

    public static void handle(OpenFangStormFilterPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> FangStormClientHandler.openFilterScreen(payload.entries()));
    }
}
