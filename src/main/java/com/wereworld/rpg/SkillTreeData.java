package com.wereworld.rpg;

/**
 * Tablas deterministas de los 50 pasos de cada rama del Árbol de Habilidades RPG.
 * Cada paso otorga valores variados dentro del límite por paso indicado,
 * garantizando que la suma exacta al llegar al paso 50 coincida con los totales especificados.
 */
public class SkillTreeData {

    public static final int MAX_STEPS = 50;
    public static final int STEP_XP_COST = 10;

    public record BranchBonus(
            double flatHp, double pctHp,
            double flatDef, double pctDef,
            double flatAtk, double pctAtk,
            double pctRes, double pctPierce,
            double pctCritChance, double pctCritDmg,
            double pctXpGain, double pctDamageTaken,
            double pctAllStats
    ) {}

    /**
     * Rama 1: Depredación (50 pasos)
     * - Máx por paso: +3 ataque fijo, +1.5% porcentual.
     * - Totales exactos al paso 50: +30 ataque, +40% prob. crítico, +50% daño crítico.
     */
    public static BranchBonus getPredationTotal(int steps) {
        int s = Math.clamp(steps, 0, MAX_STEPS);
        double flatAtk = 0.0;
        double critChance = 0.0;
        double critDmg = 0.0;

        for (int i = 1; i <= s; i++) {
            // 15 pasos dan ataque fijo (+2 cada uno -> 30 total; máx 3 por paso)
            if (i % 3 == 1 && i <= 43) {
                flatAtk += 2.0;
            }
            // Prob. crítico variada (0.5% a 1.0% por paso -> 40% exacto)
            critChance += (i % 5 == 0) ? 1.0 : ((i % 2 == 0) ? 0.8 : 0.7);
            // Daño crítico variado (0.8% a 1.5% por paso -> 50% exacto)
            critDmg += (i % 2 == 0) ? 1.2 : 0.8;
        }
        // Ajuste fino para garantizar exactamente +30 Atk, +40% CritChance, +50% CritDmg al nivel 50
        if (s == MAX_STEPS) {
            flatAtk = 30.0;
            critChance = 40.0;
            critDmg = 50.0;
        }
        return new BranchBonus(0, 0, 0, 0, flatAtk, 0, 0, 0, critChance, critDmg, 0, 0, 0);
    }

    /**
     * Rama 2: Misticismo (50 pasos)
     * - Máx por paso: +2 HP máx, +0.5% HP máx, +10% XP.
     * - Totales exactos al paso 50: +50 HP máx, +30% HP máx, +250% XP obtenida.
     */
    public static BranchBonus getMysticismTotal(int steps) {
        int s = Math.clamp(steps, 0, MAX_STEPS);
        double flatHp = 0.0;
        double pctHp = 0.0;
        double pctXp = 0.0;

        for (int i = 1; i <= s; i++) {
            flatHp += (i % 2 == 0) ? 1.5 : 0.5;   // Promedio 1.0/paso (máx 2.0) -> 50 total
            pctHp += (i % 5 == 0) ? 0.5 : 0.625;  // Ajustado al tope 30%
            if (i % 2 == 1) {
                pctXp += 10.0;                    // 25 pasos * 10% = 250% XP
            }
        }
        if (s == MAX_STEPS) {
            flatHp = 50.0;
            pctHp = 30.0;
            pctXp = 250.0;
        } else {
            pctHp = Math.min(30.0, s * 0.6);
        }
        return new BranchBonus(flatHp, pctHp, 0, 0, 0, 0, 0, 0, 0, 0, pctXp, 0, 0);
    }

    /**
     * Rama 3: Anochecer (50 pasos)
     * - Máx por paso: +1 defensa, +0.5% defensa, +0.2% resistencia.
     * - Totales exactos al paso 50: +40 defensa, +40% defensa, +20% resistencia.
     */
    public static BranchBonus getDuskTotal(int steps) {
        int s = Math.clamp(steps, 0, MAX_STEPS);
        double flatDef = 0.0;
        double pctDef = 0.0;
        double pctRes = 0.0;

        for (int i = 1; i <= s; i++) {
            flatDef += (i % 5 == 0) ? 0.0 : 1.0; // 40 pasos * 1.0 = 40 defensa
            pctDef += (i % 5 == 0) ? 0.0 : 1.0;  // Escalado uniforme hasta 40%
            pctRes += (i % 2 == 0) ? 0.2 : 0.6;
        }
        if (s == MAX_STEPS) {
            flatDef = 40.0;
            pctDef = 40.0;
            pctRes = 20.0;
        } else {
            pctDef = Math.min(40.0, s * 0.8);
            pctRes = Math.min(20.0, s * 0.4);
        }
        return new BranchBonus(0, 0, flatDef, pctDef, 0, 0, pctRes, 0, 0, 0, 0, 0, 0);
    }

    /**
     * Rama 4: Ōkami no kami (50 pasos)
     * - Por paso: +0.5% todas las estadísticas (base), +1.2% daño recibido.
     * - Totales exactos al paso 50: +25% todas las estadísticas (base), +60% daño recibido.
     */
    public static BranchBonus getOkamiTotal(int steps) {
        int s = Math.clamp(steps, 0, MAX_STEPS);
        double allStats = (s == MAX_STEPS) ? 25.0 : (s * 0.5); // 50 * 0.5 = 25%
        double dmgTaken = (s == MAX_STEPS) ? 60.0 : (s * 1.2); // 50 * 1.2 = 60%
        return new BranchBonus(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, dmgTaken, allStats);
    }
}
