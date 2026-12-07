package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.lycanthropy.FangStormManager;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record CancelFangStormPayload() implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<CancelFangStormPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "cancel_fang_storm"));

    public static final StreamCodec<ByteBuf, CancelFangStormPayload> STREAM_CODEC =
            StreamCodec.unit(new CancelFangStormPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(CancelFangStormPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                FangStormManager.cancelPending(sp);
            }
        });
    }
}
