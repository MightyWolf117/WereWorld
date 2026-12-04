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
    public static double finalLuck = 0.0;
    public static double finalLifesteal = 0.0;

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

    public static int fortressCooldownTicks = 0;
    public static int okamiCooldownTicks = 0;

    // Indicadores de combate v2.1
    public static double vengeancePts = 0.0;
    public static boolean overwhelmPrep = false;
    public static int pierceLockSecs = 0;
    public static int snatchSecs = 0;
}
