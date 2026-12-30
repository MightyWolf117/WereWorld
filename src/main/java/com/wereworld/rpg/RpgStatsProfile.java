package com.wereworld.rpg;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Perfil externo de estadísticas RPG de un jugador.
 * Separa explícitamente los valores base originales, el progreso del Árbol de Habilidades,
 * los bonos de accesorios equipados y las reglas de desbordamiento >100%.
 */
public class RpgStatsProfile {

    public static final double DEFAULT_CRIT_CHANCE = 5.0;  // 5% base
    public static final double DEFAULT_CRIT_DAMAGE = 50.0; // +50% daño crítico base (1.5x)
    public static final double MAX_CRIT_CHANCE = 75.0;     // Tope duro de prob. crítico
    public static final double CRIT_OVERFLOW_TO_DAMAGE_RATIO = 0.1; // +0.1% daño crítico por cada 1% excedente
    public static final double LUCKY_SEVEN_MAX_DROP_PCT = 200.0;
    public static final double LUCKY_SEVEN_MAX_MITIGATION_CHANCE = 50.0;
    public static final double LUCKY_SEVEN_DAMAGE_REDUCTION = 0.45;
    public static final double LUCKY_SEVEN_HEAVY_HIT_HP_RATIO = 0.30;

    public static double computeLuckySevenMitigationChance(int goldPieces, double finalLuck) {
        if (goldPieces < 2) return 0.0;
        double baseTierPct = goldPieces >= 6 ? 60.0 : (goldPieces >= 4 ? 38.0 : 15.0);
        double stepsToCap = Math.ceil(Math.max(0.0, LUCKY_SEVEN_MAX_DROP_PCT - baseTierPct) / 3.0);
        double luckForCap = 30.0 + stepsToCap * 2.0;
        double surplusLuck = Math.max(0.0, finalLuck - luckForCap);
        return Math.min(LUCKY_SEVEN_MAX_MITIGATION_CHANCE, Math.floor(surplusLuck / 10.0) * 0.5);
    }

    public record StatMod(double flat, double pct) {
        public static final Codec<StatMod> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.DOUBLE.fieldOf("flat").forGetter(StatMod::flat),
                Codec.DOUBLE.fieldOf("pct").forGetter(StatMod::pct)
        ).apply(inst, StatMod::new));
    }

    public record SkillProgress(
            int predationSteps, int mysticismSteps, int duskSteps, int okamiSteps,
            boolean hasApexPassive, boolean hasSpiritMagic, boolean hasImmovableWall, boolean hasOkamiGod,
            long fortressCooldownUntil, long okamiCooldownUntil, long lifestealExpireAt, double storedExcessHeal,
            int activeBranch, int activeUltimateMask
    ) {
        public static final SkillProgress EMPTY = new SkillProgress(0, 0, 0, 0, false, false, false, false, 0L, 0L, 0L, 0.0, -1, 0);

        public static final Codec<SkillProgress> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.INT.fieldOf("predation").forGetter(SkillProgress::predationSteps),
                Codec.INT.fieldOf("mysticism").forGetter(SkillProgress::mysticismSteps),
                Codec.INT.fieldOf("dusk").forGetter(SkillProgress::duskSteps),
                Codec.INT.fieldOf("okami").forGetter(SkillProgress::okamiSteps),
                Codec.BOOL.fieldOf("u_apex").forGetter(SkillProgress::hasApexPassive),
                Codec.BOOL.fieldOf("u_spirit").forGetter(SkillProgress::hasSpiritMagic),
                Codec.BOOL.fieldOf("u_wall").forGetter(SkillProgress::hasImmovableWall),
                Codec.BOOL.fieldOf("u_okami").forGetter(SkillProgress::hasOkamiGod),
                Codec.LONG.fieldOf("cd_fortress").forGetter(SkillProgress::fortressCooldownUntil),
                Codec.LONG.fieldOf("cd_okami").forGetter(SkillProgress::okamiCooldownUntil),
                Codec.LONG.fieldOf("ls_expire").forGetter(SkillProgress::lifestealExpireAt),
                Codec.DOUBLE.fieldOf("stored_heal").forGetter(SkillProgress::storedExcessHeal),
                Codec.INT.optionalFieldOf("active_branch", -1).forGetter(SkillProgress::activeBranch),
                Codec.INT.optionalFieldOf("active_ult_mask", -1).forGetter(SkillProgress::activeUltimateMask)
        ).apply(inst, SkillProgress::new));
    }

    public static final Codec<RpgStatsProfile> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("player_uuid").forGetter(p -> p.playerUuid),
            Codec.DOUBLE.fieldOf("base_hp").forGetter(p -> p.baseMaxHealth),
            Codec.DOUBLE.fieldOf("base_def").forGetter(p -> p.baseDefense),
            Codec.DOUBLE.fieldOf("base_atk").forGetter(p -> p.baseAttack),
            StatMod.CODEC.fieldOf("hp_mod").forGetter(p -> new StatMod(p.flatMaxHealth, p.pctMaxHealth)),
            StatMod.CODEC.fieldOf("def_mod").forGetter(p -> new StatMod(p.flatDefense, p.pctDefense)),
            StatMod.CODEC.fieldOf("atk_mod").forGetter(p -> new StatMod(p.flatAttack, p.pctAttack)),
            StatMod.CODEC.fieldOf("res_mod").forGetter(p -> new StatMod(p.flatResistance, p.pctResistance)),
            StatMod.CODEC.fieldOf("pierce_mod").forGetter(p -> new StatMod(p.flatPiercing, p.pctPiercing)),
            StatMod.CODEC.fieldOf("crit_chance_mod").forGetter(p -> new StatMod(p.flatCritChance, p.pctCritChance)),
            StatMod.CODEC.fieldOf("crit_dmg_mod").forGetter(p -> new StatMod(p.flatCritDamage, p.pctCritDamage)),
            SkillProgress.CODEC.optionalFieldOf("skills", SkillProgress.EMPTY).forGetter(RpgStatsProfile::packSkills),
            Codec.DOUBLE.optionalFieldOf("last_health", -1.0).forGetter(p -> p.lastSavedHealth)
    ).apply(instance, RpgStatsProfile::new));

    public final String playerUuid;

    // Valores originales/base sin bonos RPG
    public double baseMaxHealth = 20.0;
    public double baseDefense = 0.0;
    public double baseAttack = 1.0;
    public double lastSavedHealth = -1.0;

    // Bonos persistentes manuales
    public double flatMaxHealth = 0.0;
    public double flatDefense = 0.0;
    public double flatAttack = 0.0;
    public double flatResistance = 0.0;
    public double flatPiercing = 0.0;
    public double flatCritChance = 0.0;
    public double flatCritDamage = 0.0;

    public double pctMaxHealth = 0.0;
    public double pctDefense = 0.0;
    public double pctAttack = 0.0;
    public double pctResistance = 0.0;
    public double pctPiercing = 0.0;
    public double pctCritChance = 0.0;
    public double pctCritDamage = 0.0;

    // Progreso de las 4 ramas del Árbol de Habilidades
    public int predationSteps = 0;
    public int mysticismSteps = 0;
    public int duskSteps = 0;
    public int okamiSteps = 0;
    public boolean hasApexPassive = false;
    public boolean hasSpiritMagic = false;
    public boolean hasImmovableWall = false;
    public boolean hasOkamiGod = false;
    public int activeSkillBranch = -1;   // -1 = ninguna, 0..3 = única rama activa
    public int activeUltimateMask = 0;   // bits 1=APEX, 2=Magia, 4=Mura, 8=Ōkami (máx 2, o 1 con Ōkami)
    public long fortressCooldownUntil = 0L;
    public long okamiCooldownUntil = 0L;
    public long lifestealExpireAt = 0L;
    public double storedExcessHeal = 0.0;

    // Bonos transientes calculados desde accesorios + árbol de habilidades + efectos activos
    public transient double gearFlatMaxHealth = 0.0;
    public transient double gearFlatDefense = 0.0;
    public transient double gearFlatAttack = 0.0;
    public transient double gearFlatResistance = 0.0;
    public transient double gearFlatPiercing = 0.0;
    public transient double gearFlatCritChance = 0.0;
    public transient double gearFlatCritDamage = 0.0;
    public transient double gearFlatCritResistance = 0.0;

    public transient double gearPctMaxHealth = 0.0;
    public transient double gearPctDefense = 0.0;
    public transient double gearPctAttack = 0.0;
    public transient double gearPctResistance = 0.0;
    public transient double gearPctPiercing = 0.0;
    public transient double gearPctCritChance = 0.0;
    public transient double gearPctCritDamage = 0.0;
    public transient double gearPctCritResistance = 0.0;

    // Modificadores planos de Licantropía/Alfa aislados de la base vanilla
    public transient double lycanFlatMaxHealth = 0.0;
    public transient double lycanFlatDefense = 0.0;
    public transient double lycanFlatAttack = 0.0;
    public transient int progLevel = 0;

    public transient double skillFlatMaxHealth = 0.0;
    public transient double skillFlatDefense = 0.0;
    public transient double skillFlatAttack = 0.0;
    public transient double skillPctMaxHealth = 0.0;
    public transient double skillPctDefense = 0.0;
    public transient double skillPctResistance = 0.0;
    public transient double skillPctCritChance = 0.0;
    public transient double skillPctCritDamage = 0.0;
    public transient double skillPctAllStats = 0.0;
    public transient double skillPctXpGain = 0.0;
    public transient double skillPctDamageTaken = 0.0;

    // Estados de batalla dinámicos
    public transient int consecutiveCrits = 0;
    public transient int fortressDefenseStacks = 0; // 0..50 (+0.8% c/u)
    public transient int spiritMagicXpCounter = 0;
    public transient double spiritMagicResistance = 0.0;
    public transient double spiritMagicDefense = 0.0;
    public transient double finalLuck = 0.0;
    public transient double finalLifestealPct = 0.0;

    public RpgStatsProfile(String playerUuid) {
        this.playerUuid = playerUuid;
    }

    public RpgStatsProfile(
            String playerUuid,
            double baseMaxHealth, double baseDefense, double baseAttack,
            StatMod hpMod, StatMod defMod, StatMod atkMod,
            StatMod resMod, StatMod pierceMod, StatMod critChanceMod, StatMod critDmgMod,
            SkillProgress skills,
            double lastSavedHealth) {
        this.playerUuid = playerUuid;
        this.baseMaxHealth = baseMaxHealth;
        this.baseDefense = baseDefense;
        this.baseAttack = baseAttack;
        this.lastSavedHealth = lastSavedHealth;
        this.flatMaxHealth = hpMod.flat();
        this.pctMaxHealth = hpMod.pct();
        this.flatDefense = defMod.flat();
        this.pctDefense = defMod.pct();
        this.flatAttack = atkMod.flat();
        this.pctAttack = atkMod.pct();
        this.flatResistance = resMod.flat();
        this.pctResistance = resMod.pct();
        this.flatPiercing = pierceMod.flat();
        this.pctPiercing = pierceMod.pct();
        this.flatCritChance = critChanceMod.flat();
        this.pctCritChance = critChanceMod.pct();
        this.flatCritDamage = critDmgMod.flat();
        this.pctCritDamage = critDmgMod.pct();
        this.predationSteps = skills.predationSteps();
        this.mysticismSteps = skills.mysticismSteps();
        this.duskSteps = skills.duskSteps();
        this.okamiSteps = skills.okamiSteps();
        this.hasApexPassive = skills.hasApexPassive();
        this.hasSpiritMagic = skills.hasSpiritMagic();
        this.hasImmovableWall = skills.hasImmovableWall();
        this.hasOkamiGod = skills.hasOkamiGod();
        this.fortressCooldownUntil = skills.fortressCooldownUntil();
        this.okamiCooldownUntil = skills.okamiCooldownUntil();
        this.lifestealExpireAt = skills.lifestealExpireAt();
        this.storedExcessHeal = skills.storedExcessHeal();
        this.activeSkillBranch = Math.clamp(skills.activeBranch(), -1, 3);
        if (skills.activeUltimateMask() < 0) {
            int initMask = 0;
            if (this.hasOkamiGod) {
                initMask = 8;
            } else {
                if (this.hasApexPassive) initMask |= 1;
                if (this.hasSpiritMagic) initMask |= 2;
                if (this.hasImmovableWall && Integer.bitCount(initMask) < 2) initMask |= 4;
            }
            this.activeUltimateMask = initMask;
        } else {
            this.activeUltimateMask = sanitizeActiveUltimateMask(skills.activeUltimateMask());
        }
    }

    private SkillProgress packSkills() {
        return new SkillProgress(
                this.predationSteps, this.mysticismSteps, this.duskSteps, this.okamiSteps,
                this.hasApexPassive, this.hasSpiritMagic, this.hasImmovableWall, this.hasOkamiGod,
                this.fortressCooldownUntil, this.okamiCooldownUntil, this.lifestealExpireAt, this.storedExcessHeal,
                this.activeSkillBranch, this.activeUltimateMask);
    }

    public int sanitizeActiveUltimateMask(int rawMask) {
        int unlocked = (this.hasApexPassive ? 1 : 0)
                | (this.hasSpiritMagic ? 2 : 0)
                | (this.hasImmovableWall ? 4 : 0)
                | (this.hasOkamiGod ? 8 : 0);
        int m = rawMask & unlocked;
        if ((m & 8) != 0) {
            return 8; // Ōkami activo: máximo 1 pasiva definitiva
        }
        int out = 0;
        int count = 0;
        for (int i = 0; i < 3; i++) {
            int bit = 1 << i;
            if ((m & bit) != 0 && count < 2) {
                out |= bit;
                count++;
            }
        }
        return out;
    }

    public boolean isUltimateUnlocked(int branch) {
        return switch (branch) {
            case 0 -> this.hasApexPassive;
            case 1 -> this.hasSpiritMagic;
            case 2 -> this.hasImmovableWall;
            case 3 -> this.hasOkamiGod;
            default -> false;
        };
    }

    public boolean isUltimateActive(int branch) {
        return branch >= 0 && branch <= 3
                && isUltimateUnlocked(branch)
                && (this.activeUltimateMask & (1 << branch)) != 0;
    }

    public boolean isApexActive() { return isUltimateActive(0); }
    public boolean isSpiritMagicActive() { return isUltimateActive(1); }
    public boolean isImmovableWallActive() { return isUltimateActive(2); }
    public boolean isOkamiGodActive() { return isUltimateActive(3); }
    public int getActiveUltimateCount() { return Integer.bitCount(sanitizeActiveUltimateMask(this.activeUltimateMask)); }
    public int getMaxActiveUltimates() { return isOkamiGodActive() ? 1 : 2; }

    public void recomputeSkillBranchTotals() {
        this.skillFlatMaxHealth = 0.0;
        this.skillFlatDefense = 0.0;
        this.skillFlatAttack = 0.0;
        this.skillPctMaxHealth = 0.0;
        this.skillPctDefense = 0.0;
        this.skillPctResistance = 0.0;
        this.skillPctCritChance = 0.0;
        this.skillPctCritDamage = 0.0;
        this.skillPctAllStats = 0.0;
        this.skillPctXpGain = 0.0;
        this.skillPctDamageTaken = 0.0;

        switch (this.activeSkillBranch) {
            case 0 -> {
                var b1 = SkillTreeData.getPredationTotal(this.predationSteps);
                this.skillFlatAttack = b1.flatAtk();
                this.skillPctCritChance = b1.pctCritChance();
                this.skillPctCritDamage = b1.pctCritDmg();
            }
            case 1 -> {
                var b2 = SkillTreeData.getMysticismTotal(this.mysticismSteps);
                this.skillFlatMaxHealth = b2.flatHp();
                this.skillPctMaxHealth = b2.pctHp();
                this.skillPctXpGain = b2.pctXpGain();
            }
            case 2 -> {
                var b3 = SkillTreeData.getDuskTotal(this.duskSteps);
                this.skillFlatDefense = b3.flatDef();
                this.skillPctDefense = b3.pctDef();
                this.skillPctResistance = b3.pctRes();
            }
            case 3 -> {
                var b4 = SkillTreeData.getOkamiTotal(this.okamiSteps);
                this.skillPctAllStats = b4.pctAllStats();
                this.skillPctDamageTaken = b4.pctDamageTaken();
            }
            default -> {}
        }
    }

    public double applyPerfectUnityPct(double preUnityPct) {
        if (this.perfectUnityBonusPct <= 0.0) return preUnityPct;
        return Math.max(preUnityPct, Math.min(preUnityPct + this.perfectUnityBonusPct, 300.0));
    }

    public double applyPerfectUnity(double currentVal, double origVal) {
        if (this.perfectUnityBonusPct <= 0.0 || currentVal <= 0.0) return currentVal;
        double boosted = currentVal * (1.0 + this.perfectUnityBonusPct / 100.0);
        double cap300 = origVal * 4.0; // Base 100% + 300% escalado máximo
        return Math.max(currentVal, Math.min(boosted, cap300));
    }

    public double getRawResistance() {
        return Math.max(0.0, getFlatBonusResistance() * (1.0 + getPctBonusResistance() / 100.0));
    }

    public double getRawPiercing() {
        double v = Math.max(0.0, (this.flatPiercing + this.gearFlatPiercing)
                * (1.0 + getPctBonusPiercing() / 100.0));
        if (this.inexhaustibleVitalityActive) {
            v *= 0.20; // Reduce el 80% de la perforación máxima
        }
        return v;
    }

    public double getMaxAbsorptionCap() {
        double baseHp = Math.max(1.0, this.baseMaxHealth);
        double maxHp = Math.max(baseHp, getFinalMaxHealth());
        return (baseHp * 3.0) + (maxHp * 0.20);
    }

    public double getRawCritChance() {
        if (this.luckySevenActive) return 0.0;
        return Math.max(0.0, DEFAULT_CRIT_CHANCE * (1.0 + getPctBonusCritChance() / 100.0) + getFlatBonusCritChance());
    }

    public double getFinalMaxHealth() {
        if (this.creativeOverride) return Math.max(1.0, this.creativeHp);
        double hp = Math.max(1.0, this.baseMaxHealth * (1.0 + getPctBonusMaxHealth() / 100.0) + getFlatBonusMaxHealth());
        if (this.progLevel >= 25) {
            hp *= 1.15;
        }
        return hp;
    }

    public double getFinalDefense() {
        if (this.creativeOverride) return Math.max(0.0, this.creativeDef);
        if (this.unleashedLycanthropyActive) return 0.0;
        double resOverflow = Math.max(0.0, getRawResistance() - 100.0);
        double def = Math.max(0.0, this.baseDefense * (1.0 + getPctBonusDefense() / 100.0) + getFlatBonusDefense() + resOverflow);
        if (this.progLevel >= 75) {
            def *= 1.15;
        }
        return def;
    }

    public double getFinalAttack() {
        if (this.creativeOverride) return this.creativeAtk;
        if (this.armoredStrikeActive || this.inexhaustibleVitalityActive) return 0.0;
        double pierceOverflow = this.diamondHardnessActive ? 0.0 : Math.max(0.0, getRawPiercing() - 100.0);
        double atk = Math.max(0.5, this.baseAttack * (1.0 + getPctBonusAttack() / 100.0) + getFlatBonusAttack() + pierceOverflow);
        if (this.progLevel >= 50) {
            atk *= 1.15;
        }
        return atk;
    }

    public double getFinalResistance() {
        if (this.creativeOverride) return Math.clamp(this.creativeRes, 0.0, 95.0);
        return Math.clamp(getRawResistance(), 0.0, 100.0);
    }

    public double getFinalPiercing() {
        if (this.creativeOverride) return Math.clamp(this.creativePierce, 0.0, 100.0);
        return Math.clamp(getRawPiercing(), 0.0, 100.0);
    }

    public double getFinalCritChance() {
        if (this.creativeOverride) return Math.clamp(this.creativeCc, 0.0, MAX_CRIT_CHANCE);
        if (this.luckySevenActive) return 0.0;
        return Math.clamp(getRawCritChance(), 0.0, MAX_CRIT_CHANCE);
    }

    public double getFinalCritDamage() {
        if (this.creativeOverride) return Math.max(0.0, this.creativeCd);
        double critOverflow = Math.max(0.0, getRawCritChance() - MAX_CRIT_CHANCE) * CRIT_OVERFLOW_TO_DAMAGE_RATIO;
        return Math.max(0.0, DEFAULT_CRIT_DAMAGE * (1.0 + getPctBonusCritDamage() / 100.0) + getFlatBonusCritDamage() + critOverflow);
    }

    public double getFinalCritResistance() {
        double v = Math.max(0.0, this.gearFlatCritResistance * (1.0 + applyPerfectUnityPct(this.gearPctCritResistance + this.skillPctAllStats) / 100.0));
        return Math.clamp(v, 0.0, 95.0);
    }

    public transient boolean creativeOverride = false;
    public transient double creativeHp = 20.0, creativeDef = 0.0, creativeAtk = 1.0;
    public transient double creativeRes = 0.0, creativePierce = 0.0, creativeCc = 5.0, creativeCd = 50.0;
    public transient double finalDeepWoundsPct = 0.0;
    public transient double finalDamageDealtPct = 0.0;

    // Estados de sets de equipamiento especial (3.0+)
    public transient int ironSetPieces = 0;
    public transient int goldSetPieces = 0;
    public transient int diamondSetPieces = 0;
    public transient int netheriteSetPieces = 0;
    public transient int wolfiteSetPieces = 0;
    public transient int trueWolfiteSetPieces = 0;
    public transient double gearFlatLuck = 0.0;
    public transient double gearPctLuck = 0.0;
    public transient double gearFlatLifesteal = 0.0;
    public transient boolean armoredStrikeActive = false;       // Hierro 2/4/6
    public transient boolean luckySevenActive = false;          // Oro 2/4/6
    public transient double luckySevenDropBonusPct = 0.0;
    public transient double luckySevenMitigationChancePct = 0.0;
    public transient boolean diamondHardnessActive = false;     // Diamante 2/4/6
    public transient double diamondBonusRange = 0.0;
    public transient boolean inexhaustibleVitalityActive = false; // Netherite 2/4/6
    public transient boolean unleashedLycanthropyActive = false;  // Wolfita 2/4/6
    public transient double perfectUnityBonusPct = 0.0;         // Wolfita Verdadera 2/4/6 (12/18/29%)

    public double getFlatBonusMaxHealth() { return this.flatMaxHealth + this.gearFlatMaxHealth + this.skillFlatMaxHealth + this.lycanFlatMaxHealth; }
    public double getPctBonusMaxHealth() { return applyPerfectUnityPct(this.pctMaxHealth + this.gearPctMaxHealth + this.skillPctMaxHealth + this.skillPctAllStats); }

    public double getFlatBonusDefense() { return this.flatDefense + this.gearFlatDefense + this.skillFlatDefense + this.spiritMagicDefense + this.lycanFlatDefense; }
    public double getPctBonusDefense() { return applyPerfectUnityPct(this.pctDefense + this.gearPctDefense + this.skillPctDefense + (this.fortressDefenseStacks * 0.8) + this.skillPctAllStats); }

    public double getFlatBonusAttack() { return this.flatAttack + this.gearFlatAttack + this.skillFlatAttack + this.lycanFlatAttack; }
    public double getPctBonusAttack() {
        double consecutivePct = this.isApexActive() ? (this.consecutiveCrits * 10.0) : 0.0;
        return applyPerfectUnityPct(this.pctAttack + this.gearPctAttack + consecutivePct + this.skillPctAllStats);
    }

    public double getFlatBonusResistance() { return this.flatResistance + this.gearFlatResistance + this.spiritMagicResistance; }
    public double getPctBonusResistance() { return applyPerfectUnityPct(this.pctResistance + this.gearPctResistance + this.skillPctResistance + this.skillPctAllStats); }

    public double getFlatBonusPiercing() { return this.flatPiercing + this.gearFlatPiercing; }
    public double getPctBonusPiercing() { return applyPerfectUnityPct(this.pctPiercing + this.gearPctPiercing + this.skillPctAllStats); }

    public double getFlatBonusCritChance() { return this.flatCritChance + this.gearFlatCritChance; }
    public double getPctBonusCritChance() { return applyPerfectUnityPct(this.pctCritChance + this.gearPctCritChance + this.skillPctCritChance + this.skillPctAllStats); }

    public double getFlatBonusCritDamage() { return this.flatCritDamage + this.gearFlatCritDamage; }
    public double getPctBonusCritDamage() { return applyPerfectUnityPct(this.pctCritDamage + this.gearPctCritDamage + this.skillPctCritDamage + this.skillPctAllStats); }
}
