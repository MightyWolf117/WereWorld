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

public record InvestSkillPointPayload(String category, int amount) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<InvestSkillPointPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "invest_skill_point"));

    public static final StreamCodec<ByteBuf, InvestSkillPointPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, InvestSkillPointPayload::category,
            ByteBufCodecs.VAR_INT, InvestSkillPointPayload::amount,
            InvestSkillPointPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(InvestSkillPointPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                ProgressionManager.investSkillPoint(sp, payload.category(), payload.amount());
            }
        });
    }
}
