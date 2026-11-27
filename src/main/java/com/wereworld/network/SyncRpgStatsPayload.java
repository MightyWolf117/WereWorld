package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.client.ClientRpgStatsData;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncRpgStatsPayload(
        double baseMaxHealth,
        double baseDefense,
        double baseAttack,
        double finalMaxHealth,
        double finalDefense,
        double finalAttack,
        double finalResistance,
        double finalPiercing,
        double finalCritChance,
        double finalCritDamage,
        double finalLuck,
        double finalLifesteal,
        int predationSteps,
        int mysticismSteps,
        int duskSteps,
        int okamiSteps,
        int ultimateFlags,
        int fortressCooldownTicks,
        int okamiCooldownTicks
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SyncRpgStatsPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "sync_rpg_stats"));

    public static final StreamCodec<ByteBuf, SyncRpgStatsPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public SyncRpgStatsPayload decode(ByteBuf buf) {
            return new SyncRpgStatsPayload(
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf)
            );
        }

        @Override
        public void encode(ByteBuf buf, SyncRpgStatsPayload p) {
            ByteBufCodecs.DOUBLE.encode(buf, p.baseMaxHealth);
            ByteBufCodecs.DOUBLE.encode(buf, p.baseDefense);
            ByteBufCodecs.DOUBLE.encode(buf, p.baseAttack);
            ByteBufCodecs.DOUBLE.encode(buf, p.finalMaxHealth);
            ByteBufCodecs.DOUBLE.encode(buf, p.finalDefense);
            ByteBufCodecs.DOUBLE.encode(buf, p.finalAttack);
            ByteBufCodecs.DOUBLE.encode(buf, p.finalResistance);
            ByteBufCodecs.DOUBLE.encode(buf, p.finalPiercing);
            ByteBufCodecs.DOUBLE.encode(buf, p.finalCritChance);
            ByteBufCodecs.DOUBLE.encode(buf, p.finalCritDamage);
            ByteBufCodecs.DOUBLE.encode(buf, p.finalLuck);
            ByteBufCodecs.DOUBLE.encode(buf, p.finalLifesteal);
            ByteBufCodecs.VAR_INT.encode(buf, p.predationSteps);
            ByteBufCodecs.VAR_INT.encode(buf, p.mysticismSteps);
            ByteBufCodecs.VAR_INT.encode(buf, p.duskSteps);
            ByteBufCodecs.VAR_INT.encode(buf, p.okamiSteps);
            ByteBufCodecs.VAR_INT.encode(buf, p.ultimateFlags);
            ByteBufCodecs.VAR_INT.encode(buf, p.fortressCooldownTicks);
            ByteBufCodecs.VAR_INT.encode(buf, p.okamiCooldownTicks);
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncRpgStatsPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            ClientRpgStatsData.baseMaxHealth = payload.baseMaxHealth();
            ClientRpgStatsData.baseDefense = payload.baseDefense();
            ClientRpgStatsData.baseAttack = payload.baseAttack();
            ClientRpgStatsData.finalMaxHealth = payload.finalMaxHealth();
            ClientRpgStatsData.finalDefense = payload.finalDefense();
            ClientRpgStatsData.finalAttack = payload.finalAttack();
            ClientRpgStatsData.finalResistance = payload.finalResistance();
            ClientRpgStatsData.finalPiercing = payload.finalPiercing();
            ClientRpgStatsData.finalCritChance = payload.finalCritChance();
            ClientRpgStatsData.finalCritDamage = payload.finalCritDamage();
            ClientRpgStatsData.finalLuck = payload.finalLuck();
            ClientRpgStatsData.finalLifesteal = payload.finalLifesteal();
            ClientRpgStatsData.predationSteps = payload.predationSteps();
            ClientRpgStatsData.mysticismSteps = payload.mysticismSteps();
            ClientRpgStatsData.duskSteps = payload.duskSteps();
            ClientRpgStatsData.okamiSteps = payload.okamiSteps();
            int f = payload.ultimateFlags();
            ClientRpgStatsData.hasApexPassive = (f & 1) != 0;
            ClientRpgStatsData.hasSpiritMagic = (f & 2) != 0;
            ClientRpgStatsData.hasImmovableWall = (f & 4) != 0;
            ClientRpgStatsData.hasOkamiGod = (f & 8) != 0;
            ClientRpgStatsData.fortressCooldownTicks = payload.fortressCooldownTicks();
            ClientRpgStatsData.okamiCooldownTicks = payload.okamiCooldownTicks();
        });
    }
}
