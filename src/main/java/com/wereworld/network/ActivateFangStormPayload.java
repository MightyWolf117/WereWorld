package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.lycanthropy.FangStormManager;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ActivateFangStormPayload() implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ActivateFangStormPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "activate_fang_storm"));

    public static final StreamCodec<ByteBuf, ActivateFangStormPayload> STREAM_CODEC =
            StreamCodec.unit(new ActivateFangStormPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ActivateFangStormPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                FangStormManager.tryActivate(sp);
            }
        });
    }
}
