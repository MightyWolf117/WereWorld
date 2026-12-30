package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.rpg.RpgStatsManager;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record UpdateCreativeStatsPayload(
        boolean active,
        double maxHp,
        double lifesteal,
        double luck,
        double attack,
        double piercing,
        double critChance,
        double critDamage,
        double defense,
        double resistance
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<UpdateCreativeStatsPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "update_creative_stats"));

    public static final StreamCodec<ByteBuf, UpdateCreativeStatsPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public UpdateCreativeStatsPayload decode(ByteBuf buf) {
            return new UpdateCreativeStatsPayload(
                    ByteBufCodecs.BOOL.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf)
            );
        }

        @Override
        public void encode(ByteBuf buf, UpdateCreativeStatsPayload p) {
            ByteBufCodecs.BOOL.encode(buf, p.active);
            ByteBufCodecs.DOUBLE.encode(buf, p.maxHp);
            ByteBufCodecs.DOUBLE.encode(buf, p.lifesteal);
            ByteBufCodecs.DOUBLE.encode(buf, p.luck);
            ByteBufCodecs.DOUBLE.encode(buf, p.attack);
            ByteBufCodecs.DOUBLE.encode(buf, p.piercing);
            ByteBufCodecs.DOUBLE.encode(buf, p.critChance);
            ByteBufCodecs.DOUBLE.encode(buf, p.critDamage);
            ByteBufCodecs.DOUBLE.encode(buf, p.defense);
            ByteBufCodecs.DOUBLE.encode(buf, p.resistance);
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(UpdateCreativeStatsPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            // Restricción estricta: únicamente jugadores explícitamente en Modo Creativo
            if (!sp.isCreative() || sp.gameMode.getGameModeForPlayer() != GameType.CREATIVE) {
                return;
            }
            var pd = sp.getPersistentData();
            pd.putBoolean("wereworld_creative_stats_active", payload.active());
            if (payload.active()) {
                pd.putDouble("wereworld_cs_hp", Math.clamp(payload.maxHp(), 1.0, 100000.0));
                pd.putDouble("wereworld_cs_ls", Math.clamp(payload.lifesteal(), 0.0, 1000.0));
                pd.putDouble("wereworld_cs_luck", Math.clamp(payload.luck(), -100.0, 10000.0));
                pd.putDouble("wereworld_cs_atk", Math.clamp(payload.attack(), 0.0, 100000.0));
                pd.putDouble("wereworld_cs_pierce", Math.clamp(payload.piercing(), 0.0, 100.0));
                pd.putDouble("wereworld_cs_cc", Math.clamp(payload.critChance(), 0.0, 100.0));
                pd.putDouble("wereworld_cs_cd", Math.clamp(payload.critDamage(), 0.0, 10000.0));
                pd.putDouble("wereworld_cs_def", Math.clamp(payload.defense(), 0.0, 100000.0));
                pd.putDouble("wereworld_cs_res", Math.clamp(payload.resistance(), 0.0, 95.0));
            }
            RpgStatsManager.recalculateAndApply(sp);
            if (payload.active()) {
                sp.setHealth(sp.getMaxHealth());
            }
        });
    }
}
