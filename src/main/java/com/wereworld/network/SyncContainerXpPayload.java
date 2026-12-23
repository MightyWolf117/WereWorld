package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.client.ContainerXpClientHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Sincroniza hacia el cliente la XP acumulada en el contenedor abierto
 * (Hornos vanilla, Fundidora, Horno de Pan o Tolvas vinculadas a ellos).
 */
public record SyncContainerXpPayload(int containerId, float storedXp, boolean hasLinkedSource)
        implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SyncContainerXpPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "sync_container_xp"));

    public static final StreamCodec<FriendlyByteBuf, SyncContainerXpPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SyncContainerXpPayload::containerId,
            ByteBufCodecs.FLOAT, SyncContainerXpPayload::storedXp,
            ByteBufCodecs.BOOL, SyncContainerXpPayload::hasLinkedSource,
            SyncContainerXpPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnClient(SyncContainerXpPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ContainerXpClientHandler.updateXp(
                payload.containerId(), payload.storedXp(), payload.hasLinkedSource()));
    }
}
