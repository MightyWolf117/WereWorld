package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.faction.FactionQuestManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record HunterAmbushChoicePayload(boolean giveToHunters) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<HunterAmbushChoicePayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "hunter_ambush_choice"));

    public static final StreamCodec<FriendlyByteBuf, HunterAmbushChoicePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, HunterAmbushChoicePayload::giveToHunters,
            HunterAmbushChoicePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(HunterAmbushChoicePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                FactionQuestManager.handleAmbushDecision(sp, payload.giveToHunters());
            }
        });
    }
}
