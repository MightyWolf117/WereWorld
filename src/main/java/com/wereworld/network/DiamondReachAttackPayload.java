package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.rpg.DiamondReachHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record DiamondReachAttackPayload() implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<DiamondReachAttackPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "diamond_reach_attack"));

    public static final StreamCodec<FriendlyByteBuf, DiamondReachAttackPayload> STREAM_CODEC =
            StreamCodec.unit(new DiamondReachAttackPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(DiamondReachAttackPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                DiamondReachHandler.performWideStrike(sp, null);
            }
        });
    }
}
