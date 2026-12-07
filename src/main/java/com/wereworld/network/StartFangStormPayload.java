package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.lycanthropy.FangStormManager;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

public record StartFangStormPayload(List<String> selectedTypeIds) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<StartFangStormPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "start_fang_storm"));

    public static final StreamCodec<ByteBuf, StartFangStormPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public StartFangStormPayload decode(ByteBuf buf) {
            int size = ByteBufCodecs.VAR_INT.decode(buf);
            List<String> list = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                list.add(ByteBufCodecs.STRING_UTF8.decode(buf));
            }
            return new StartFangStormPayload(list);
        }

        @Override
        public void encode(ByteBuf buf, StartFangStormPayload p) {
            ByteBufCodecs.VAR_INT.encode(buf, p.selectedTypeIds().size());
            for (String id : p.selectedTypeIds()) {
                ByteBufCodecs.STRING_UTF8.encode(buf, id);
            }
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(StartFangStormPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                FangStormManager.confirmAndStart(sp, payload.selectedTypeIds());
            }
        });
    }
}
