package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.lycanthropy.DominationHandler;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ToggleBrutalSprintPayload() implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ToggleBrutalSprintPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "toggle_brutal_sprint"));

    public static final StreamCodec<ByteBuf, ToggleBrutalSprintPayload> STREAM_CODEC =
            StreamCodec.unit(new ToggleBrutalSprintPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ToggleBrutalSprintPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                DominationHandler.toggleBrutalSprint(sp);
            }
        });
    }
}
