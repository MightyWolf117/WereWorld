package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.block.ContainerXpHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Solicita recolectar la XP acumulada del horno, fundidora, horno de pan o tolva abierta
 * sin retirar el ítem cocinado.
 */
public record CollectContainerXpPayload(int containerId) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<CollectContainerXpPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "collect_container_xp"));

    public static final StreamCodec<FriendlyByteBuf, CollectContainerXpPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CollectContainerXpPayload::containerId,
            CollectContainerXpPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(CollectContainerXpPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                ContainerXpHandler.collectXpFromOpenMenu(sp, payload.containerId());
            }
        });
    }
}
