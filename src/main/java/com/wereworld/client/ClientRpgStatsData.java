package com.wereworld.client;

import com.wereworld.rpg.RpgStatsProfile;

public class ClientRpgStatsData {
    public static double baseMaxHealth = 20.0;
    public static double baseDefense = 0.0;
    public static double baseAttack = 1.0;

    public static double finalMaxHealth = 20.0;
    public static double finalDefense = 0.0;
    public static double finalAttack = 1.0;
    public static double finalResistance = 0.0;
    public static double finalPiercing = 0.0;
    public static double finalCritChance = RpgStatsProfile.DEFAULT_CRIT_CHANCE;
    public static double finalCritDamage = RpgStatsProfile.DEFAULT_CRIT_DAMAGE;
    public static double finalCritResistance = 0.0;
    public static double finalLuck = 0.0;
    public static double finalLifesteal = 0.0;
    public static double finalDeepWounds = 0.0;
    public static double finalDamageDealt = 0.0;

    // Sets de equipamiento especial (3.0+)
    public static int ironSetPieces = 0;
    public static int goldSetPieces = 0;
    public static int diamondSetPieces = 0;
    public static int netheriteSetPieces = 0;
    public static int wolfiteSetPieces = 0;
    public static int trueWolfiteSetPieces = 0;
    public static double luckySevenDropBonusPct = 0.0;
    public static double diamondBonusRange = 0.0;

    // Aumentos planos y porcentuales por estadística
    public static double flatHealth = 0.0, pctHealth = 0.0;
    public static double flatDefense = 0.0, pctDefense = 0.0;
    public static double flatAttack = 0.0, pctAttack = 0.0;
    public static double flatResistance = 0.0, pctResistance = 0.0;
    public static double flatPiercing = 0.0, pctPiercing = 0.0;
    public static double flatCritChance = 0.0, pctCritChance = 0.0;
    public static double flatCritDamage = 0.0, pctCritDamage = 0.0;

    public static int predationSteps = 0;
    public static int mysticismSteps = 0;
    public static int duskSteps = 0;
    public static int okamiSteps = 0;

    public static boolean hasApexPassive = false;
    public static boolean hasSpiritMagic = false;
    public static boolean hasImmovableWall = false;
    public static boolean hasOkamiGod = false;
    public static int activeSkillBranch = -1;
    public static boolean activeApexPassive = false;
    public static boolean activeSpiritMagic = false;
    public static boolean activeImmovableWall = false;
    public static boolean activeOkamiGod = false;

    public static boolean isUltActive(int branch) {
        return switch (branch) {
            case 0 -> activeApexPassive;
            case 1 -> activeSpiritMagic;
            case 2 -> activeImmovableWall;
            case 3 -> activeOkamiGod;
            default -> false;
        };
    }

    public static int getActiveUltCount() {
        return (activeApexPassive ? 1 : 0) + (activeSpiritMagic ? 1 : 0)
                + (activeImmovableWall ? 1 : 0) + (activeOkamiGod ? 1 : 0);
    }

    public static int getMaxActiveUlts() {
        return activeOkamiGod ? 1 : 2;
    }

    public static int fortressCooldownTicks = 0;
    public static int okamiCooldownTicks = 0;

    // Indicadores de combate v2.1
    public static double vengeancePts = 0.0;
    public static boolean overwhelmPrep = false;
    public static int pierceLockSecs = 0;
    public static int snatchSecs = 0;

    // Indicador de buff de comida v2.1.1
    public static String foodBuffLabel = "";
    public static int foodBuffColor = 0x22C55E;
    public static int foodBuffSecs = 0;
    public static boolean creativeStatsActive = false;

    // Indicador de entrada a la Mazmorra de Nyxar
    public static boolean hasNyxarEntrance = false;
    public static int nyxarX = 0;
    public static int nyxarY = 0;
    public static int nyxarZ = 0;

    public static double getMaxAbsorptionCap() {
        double baseHp = Math.max(1.0, baseMaxHealth);
        double maxHp = Math.max(baseHp, finalMaxHealth);
        return (baseHp * 3.0) + (maxHp * 0.20);
    }
}
