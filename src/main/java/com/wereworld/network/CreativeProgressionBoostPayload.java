package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.rpg.ProgressionManager;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record CreativeProgressionBoostPayload(int progLevels, int agilityLevels) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<CreativeProgressionBoostPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "creative_prog_boost"));

    public static final StreamCodec<ByteBuf, CreativeProgressionBoostPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CreativeProgressionBoostPayload::progLevels,
            ByteBufCodecs.VAR_INT, CreativeProgressionBoostPayload::agilityLevels,
            CreativeProgressionBoostPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(CreativeProgressionBoostPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                ProgressionManager.creativeBoost(sp, payload.progLevels(), payload.agilityLevels());
            }
        });
    }
}
