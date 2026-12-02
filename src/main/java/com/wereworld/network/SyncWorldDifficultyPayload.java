package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.difficulty.WorldDifficultyData;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncWorldDifficultyPayload(
        boolean customEnabled,
        double hpMultiplier,
        double attackMultiplier,
        double mobPiercingPercent,
        double dropMultiplier,
        double spawnMultiplier
) implements CustomPacketPayload {

    public static final Type<SyncWorldDifficultyPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "sync_world_difficulty"));

    public static final StreamCodec<ByteBuf, SyncWorldDifficultyPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> p.write(buf),
            SyncWorldDifficultyPayload::read
    );

    public void write(ByteBuf buf) {
        buf.writeBoolean(customEnabled);
        buf.writeDouble(hpMultiplier);
        buf.writeDouble(attackMultiplier);
        buf.writeDouble(mobPiercingPercent);
        buf.writeDouble(dropMultiplier);
        buf.writeDouble(spawnMultiplier);
    }

    public static SyncWorldDifficultyPayload read(ByteBuf buf) {
        return new SyncWorldDifficultyPayload(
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

    public static void handle(SyncWorldDifficultyPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            WorldDifficultyData.clientCustomEnabled = payload.customEnabled();
            WorldDifficultyData.clientHpMultiplier = payload.hpMultiplier();
            WorldDifficultyData.clientAttackMultiplier = payload.attackMultiplier();
            WorldDifficultyData.clientMobPiercingPercent = payload.mobPiercingPercent();
            WorldDifficultyData.clientDropMultiplier = payload.dropMultiplier();
            WorldDifficultyData.clientSpawnMultiplier = payload.spawnMultiplier();
        });
    }
}
