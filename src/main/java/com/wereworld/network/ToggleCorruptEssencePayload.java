package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.lycanthropy.CorruptEssenceManager;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ToggleCorruptEssencePayload() implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ToggleCorruptEssencePayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "toggle_corrupt_essence"));

    public static final StreamCodec<ByteBuf, ToggleCorruptEssencePayload> STREAM_CODEC =
            StreamCodec.unit(new ToggleCorruptEssencePayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ToggleCorruptEssencePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                CorruptEssenceManager.toggle(sp);
            }
        });
    }
}
