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
        double finalCritResistance,
        double finalLuck,
        double finalLifesteal,
        double finalDeepWounds,
        double finalDamageDealt,
        double flatHealth, double pctHealth,
        double flatDefense, double pctDefense,
        double flatAttack, double pctAttack,
        double flatResistance, double pctResistance,
        double flatPiercing, double pctPiercing,
        double flatCritChance, double pctCritChance,
        double flatCritDamage, double pctCritDamage,
        int predationSteps,
        int mysticismSteps,
        int duskSteps,
        int okamiSteps,
        int ultimateFlags,
        int fortressCooldownTicks,
        int okamiCooldownTicks,
        int ironSetPieces,
        int goldSetPieces,
        int diamondSetPieces,
        int netheriteSetPieces,
        int wolfiteSetPieces,
        int trueWolfiteSetPieces,
        double luckySevenDropBonusPct,
        double diamondBonusRange
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SyncRpgStatsPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "sync_rpg_stats"));

    public static final StreamCodec<ByteBuf, SyncRpgStatsPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public SyncRpgStatsPayload decode(ByteBuf buf) {
            return new SyncRpgStatsPayload(
                    ByteBufCodecs.DOUBLE.decode(buf), ByteBufCodecs.DOUBLE.decode(buf), ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf), ByteBufCodecs.DOUBLE.decode(buf), ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf), ByteBufCodecs.DOUBLE.decode(buf), ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf), ByteBufCodecs.DOUBLE.decode(buf), ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf), ByteBufCodecs.DOUBLE.decode(buf), ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf), ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf), ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf), ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf), ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf), ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf), ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf), ByteBufCodecs.DOUBLE.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.DOUBLE.decode(buf), ByteBufCodecs.DOUBLE.decode(buf)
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
            ByteBufCodecs.DOUBLE.encode(buf, p.finalCritResistance);
            ByteBufCodecs.DOUBLE.encode(buf, p.finalLuck);
            ByteBufCodecs.DOUBLE.encode(buf, p.finalLifesteal);
            ByteBufCodecs.DOUBLE.encode(buf, p.finalDeepWounds);
            ByteBufCodecs.DOUBLE.encode(buf, p.finalDamageDealt);
            ByteBufCodecs.DOUBLE.encode(buf, p.flatHealth);
            ByteBufCodecs.DOUBLE.encode(buf, p.pctHealth);
            ByteBufCodecs.DOUBLE.encode(buf, p.flatDefense);
            ByteBufCodecs.DOUBLE.encode(buf, p.pctDefense);
            ByteBufCodecs.DOUBLE.encode(buf, p.flatAttack);
            ByteBufCodecs.DOUBLE.encode(buf, p.pctAttack);
            ByteBufCodecs.DOUBLE.encode(buf, p.flatResistance);
            ByteBufCodecs.DOUBLE.encode(buf, p.pctResistance);
            ByteBufCodecs.DOUBLE.encode(buf, p.flatPiercing);
            ByteBufCodecs.DOUBLE.encode(buf, p.pctPiercing);
            ByteBufCodecs.DOUBLE.encode(buf, p.flatCritChance);
            ByteBufCodecs.DOUBLE.encode(buf, p.pctCritChance);
            ByteBufCodecs.DOUBLE.encode(buf, p.flatCritDamage);
            ByteBufCodecs.DOUBLE.encode(buf, p.pctCritDamage);
            ByteBufCodecs.VAR_INT.encode(buf, p.predationSteps);
            ByteBufCodecs.VAR_INT.encode(buf, p.mysticismSteps);
            ByteBufCodecs.VAR_INT.encode(buf, p.duskSteps);
            ByteBufCodecs.VAR_INT.encode(buf, p.okamiSteps);
            ByteBufCodecs.VAR_INT.encode(buf, p.ultimateFlags);
            ByteBufCodecs.VAR_INT.encode(buf, p.fortressCooldownTicks);
            ByteBufCodecs.VAR_INT.encode(buf, p.okamiCooldownTicks);
            ByteBufCodecs.VAR_INT.encode(buf, p.ironSetPieces);
            ByteBufCodecs.VAR_INT.encode(buf, p.goldSetPieces);
            ByteBufCodecs.VAR_INT.encode(buf, p.diamondSetPieces);
            ByteBufCodecs.VAR_INT.encode(buf, p.netheriteSetPieces);
            ByteBufCodecs.VAR_INT.encode(buf, p.wolfiteSetPieces);
            ByteBufCodecs.VAR_INT.encode(buf, p.trueWolfiteSetPieces);
            ByteBufCodecs.DOUBLE.encode(buf, p.luckySevenDropBonusPct);
            ByteBufCodecs.DOUBLE.encode(buf, p.diamondBonusRange);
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
            ClientRpgStatsData.finalCritResistance = payload.finalCritResistance();
            ClientRpgStatsData.finalLuck = payload.finalLuck();
            ClientRpgStatsData.finalLifesteal = payload.finalLifesteal();
            ClientRpgStatsData.finalDeepWounds = payload.finalDeepWounds();
            ClientRpgStatsData.finalDamageDealt = payload.finalDamageDealt();
            ClientRpgStatsData.flatHealth = payload.flatHealth();
            ClientRpgStatsData.pctHealth = payload.pctHealth();
            ClientRpgStatsData.flatDefense = payload.flatDefense();
            ClientRpgStatsData.pctDefense = payload.pctDefense();
            ClientRpgStatsData.flatAttack = payload.flatAttack();
            ClientRpgStatsData.pctAttack = payload.pctAttack();
            ClientRpgStatsData.flatResistance = payload.flatResistance();
            ClientRpgStatsData.pctResistance = payload.pctResistance();
            ClientRpgStatsData.flatPiercing = payload.flatPiercing();
            ClientRpgStatsData.pctPiercing = payload.pctPiercing();
            ClientRpgStatsData.flatCritChance = payload.flatCritChance();
            ClientRpgStatsData.pctCritChance = payload.pctCritChance();
            ClientRpgStatsData.flatCritDamage = payload.flatCritDamage();
            ClientRpgStatsData.pctCritDamage = payload.pctCritDamage();
            ClientRpgStatsData.predationSteps = payload.predationSteps();
            ClientRpgStatsData.mysticismSteps = payload.mysticismSteps();
            ClientRpgStatsData.duskSteps = payload.duskSteps();
            ClientRpgStatsData.okamiSteps = payload.okamiSteps();
            int f = payload.ultimateFlags();
            ClientRpgStatsData.hasApexPassive = (f & 1) != 0;
            ClientRpgStatsData.hasSpiritMagic = (f & 2) != 0;
            ClientRpgStatsData.hasImmovableWall = (f & 4) != 0;
            ClientRpgStatsData.hasOkamiGod = (f & 8) != 0;
            ClientRpgStatsData.activeApexPassive = (f & 16) != 0;
            ClientRpgStatsData.activeSpiritMagic = (f & 32) != 0;
            ClientRpgStatsData.activeImmovableWall = (f & 64) != 0;
            ClientRpgStatsData.activeOkamiGod = (f & 128) != 0;
            ClientRpgStatsData.activeSkillBranch = ((f >> 8) & 0x7) - 1;
            ClientRpgStatsData.creativeStatsActive = (f & 2048) != 0;
            ClientRpgStatsData.fortressCooldownTicks = payload.fortressCooldownTicks();
            ClientRpgStatsData.okamiCooldownTicks = payload.okamiCooldownTicks();
            ClientRpgStatsData.ironSetPieces = payload.ironSetPieces();
            ClientRpgStatsData.goldSetPieces = payload.goldSetPieces();
            ClientRpgStatsData.diamondSetPieces = payload.diamondSetPieces();
            ClientRpgStatsData.netheriteSetPieces = payload.netheriteSetPieces();
            ClientRpgStatsData.wolfiteSetPieces = payload.wolfiteSetPieces();
            ClientRpgStatsData.trueWolfiteSetPieces = payload.trueWolfiteSetPieces();
            ClientRpgStatsData.luckySevenDropBonusPct = payload.luckySevenDropBonusPct();
            ClientRpgStatsData.diamondBonusRange = payload.diamondBonusRange();
        });
    }
}
