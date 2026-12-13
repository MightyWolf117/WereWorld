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

public record RerollEnchantmentPayload(int mode) implements CustomPacketPayload {
    // mode: 0 = XP reroll, 1 = Mineral reroll, 2 = Open Guaranteed Selector

    public static final CustomPacketPayload.Type<RerollEnchantmentPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "reroll_enchantment"));

    public static final StreamCodec<ByteBuf, RerollEnchantmentPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, RerollEnchantmentPayload::mode,
            RerollEnchantmentPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(RerollEnchantmentPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                switch (payload.mode()) {
                    case 0 -> EnchantRerollManager.rerollWithXp(sp);
                    case 1 -> EnchantRerollManager.rerollWithMinerals(sp);
                    case 2 -> EnchantRerollManager.openGuaranteedSelector(sp);
                }
            }
        });
    }
}
