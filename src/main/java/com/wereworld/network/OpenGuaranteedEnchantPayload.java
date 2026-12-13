package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.client.gui.GuaranteedEnchantScreen;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

public record OpenGuaranteedEnchantPayload(List<EnchantEntry> entries) implements CustomPacketPayload {

    public record EnchantEntry(String id, String displayName, int maxLevel) {}

    public static final CustomPacketPayload.Type<OpenGuaranteedEnchantPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "open_guaranteed_enchant"));

    public static final StreamCodec<ByteBuf, OpenGuaranteedEnchantPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public OpenGuaranteedEnchantPayload decode(ByteBuf buf) {
            int size = ByteBufCodecs.VAR_INT.decode(buf);
            List<EnchantEntry> list = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                list.add(new EnchantEntry(
                        ByteBufCodecs.STRING_UTF8.decode(buf),
                        ByteBufCodecs.STRING_UTF8.decode(buf),
                        ByteBufCodecs.VAR_INT.decode(buf)
                ));
            }
            return new OpenGuaranteedEnchantPayload(list);
        }

        @Override
        public void encode(ByteBuf buf, OpenGuaranteedEnchantPayload p) {
            ByteBufCodecs.VAR_INT.encode(buf, p.entries().size());
            for (EnchantEntry e : p.entries()) {
                ByteBufCodecs.STRING_UTF8.encode(buf, e.id());
                ByteBufCodecs.STRING_UTF8.encode(buf, e.displayName());
                ByteBufCodecs.VAR_INT.encode(buf, e.maxLevel());
            }
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void send(ServerPlayer sp, List<EnchantEntry> entries) {
        PacketDistributor.sendToPlayer(sp, new OpenGuaranteedEnchantPayload(entries));
    }

    public static void handle(OpenGuaranteedEnchantPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.gui != null) {
                mc.gui.setScreen(new GuaranteedEnchantScreen(null, payload.entries()));
            }
        });
    }
}
