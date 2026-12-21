package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.client.gui.HunterAmbushScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record OpenHunterAmbushPayload() implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<OpenHunterAmbushPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "open_hunter_ambush"));

    public static final StreamCodec<FriendlyByteBuf, OpenHunterAmbushPayload> STREAM_CODEC =
            StreamCodec.unit(new OpenHunterAmbushPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnClient(OpenHunterAmbushPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.player != null) {
                mc.gui.setScreen(new HunterAmbushScreen());
            }
        });
    }
}
