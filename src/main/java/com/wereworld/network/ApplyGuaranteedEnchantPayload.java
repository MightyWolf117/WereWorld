package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.enchantment.EnchantRerollManager;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ApplyGuaranteedEnchantPayload(String enchantId, int level) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ApplyGuaranteedEnchantPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "apply_guaranteed_enchant"));

    public static final StreamCodec<ByteBuf, ApplyGuaranteedEnchantPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, ApplyGuaranteedEnchantPayload::enchantId,
            ByteBufCodecs.VAR_INT, ApplyGuaranteedEnchantPayload::level,
            ApplyGuaranteedEnchantPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ApplyGuaranteedEnchantPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                EnchantRerollManager.applyGuaranteedEnchant(sp, payload.enchantId(), payload.level());
            }
        });
    }
}
