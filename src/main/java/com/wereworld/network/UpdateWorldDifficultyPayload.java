package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.difficulty.WorldDifficultyData;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record UpdateWorldDifficultyPayload(
        boolean customEnabled,
        double hpMultiplier,
        double attackMultiplier,
        double mobPiercingPercent,
        double dropMultiplier,
        double spawnMultiplier
) implements CustomPacketPayload {

    public static final Type<UpdateWorldDifficultyPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "update_world_difficulty"));

    public static final StreamCodec<ByteBuf, UpdateWorldDifficultyPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> p.write(buf),
            UpdateWorldDifficultyPayload::read
    );

    public void write(ByteBuf buf) {
        buf.writeBoolean(customEnabled);
        buf.writeDouble(hpMultiplier);
        buf.writeDouble(attackMultiplier);
        buf.writeDouble(mobPiercingPercent);
        buf.writeDouble(dropMultiplier);
        buf.writeDouble(spawnMultiplier);
    }

    public static UpdateWorldDifficultyPayload read(ByteBuf buf) {
        return new UpdateWorldDifficultyPayload(
                buf.readBoolean(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble()
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(UpdateWorldDifficultyPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            ServerLevel sl = (ServerLevel) sp.level();
            if (sl.getServer().isDedicatedServer() && !sp.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
                sp.sendSystemMessage(Component.translatable("gui.wereworld.difficulty.no_permission"));
                return;
            }
            WorldDifficultyData data = WorldDifficultyData.get(sl);
            data.update(
                    payload.customEnabled(),
                    payload.hpMultiplier(),
                    payload.attackMultiplier(),
                    payload.mobPiercingPercent(),
                    payload.dropMultiplier(),
                    payload.spawnMultiplier()
            );
            data.syncAll(sl);
        });
    }
}
