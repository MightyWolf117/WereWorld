package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.rpg.ProgressionManager;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ResetBuildPayload() implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ResetBuildPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "reset_build"));

    public static final StreamCodec<ByteBuf, ResetBuildPayload> STREAM_CODEC =
            StreamCodec.unit(new ResetBuildPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ResetBuildPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                ProgressionManager.resetBuild(sp);
            }
        });
    }
}
