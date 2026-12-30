package com.wereworld.integration;

import com.unlimited.api.sanitization.VanillaSanitizer;
import com.unlimited.engine.EnginePolicy;
import com.unlimited.engine.RulePriority;
import com.unlimited.handler.AttributeLimitHandler;
import com.unlimited.handler.CombatEngineHandler;
import com.unlimited.handler.EntityStatsHandler;
import com.unlimited.handler.EntityStatsHandler.EntityStatSheet;
import com.wereworld.WereWorld;
import com.wereworld.dungeon.PitOfTheFallenManager;
import com.wereworld.dungeon.PitQuestManager;
import com.wereworld.enchantment.EnchantmentEffectsHandler;
import com.wereworld.event.DeepWoundsAndCerberusHandler;
import com.wereworld.faction.FactionManager;
import com.wereworld.lycanthropy.LycanthropyManager;
import com.wereworld.nutrition.FoodStatBuffManager;
import com.wereworld.nutrition.NutritionManager;
import com.wereworld.registry.ModMobEffects;
import com.wereworld.rpg.ProgressionManager;
import com.wereworld.rpg.RpgCombatHandler;
import com.wereworld.rpg.RpgGearManager;
import com.wereworld.rpg.RpgStatsManager;
import com.wereworld.rpg.RpgStatsProfile;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Puente central de delegación hacia Unlimited API:
 * - Desbloqueo global de límites vanilla de atributos mediante EnginePolicy y AttributeLimitHandler.
 * - Motor ordenado de estadísticas RPG en EntityStatsHandler + EntityStatSheet + VanillaSanitizer.
 * - Canalización del pipeline de combate (críticos, builds 0-ATK, perforación/resistencia y post-daño)
 *   mediante CombatEngineHandler.
 */
public final class UnlimitedBridge {

    public static final Identifier STAT_MAX_HEALTH = Identifier.fromNamespaceAndPath(WereWorld.MODID, "max_health");
    public static final Identifier STAT_DEFENSE = Identifier.fromNamespaceAndPath(WereWorld.MODID, "defense");
    public static final Identifier STAT_ATTACK = Identifier.fromNamespaceAndPath(WereWorld.MODID, "attack");
    public static final Identifier STAT_LUCK = Identifier.fromNamespaceAndPath(WereWorld.MODID, "luck");
    public static final Identifier STAT_DEEP_WOUNDS = Identifier.fromNamespaceAndPath(WereWorld.MODID, "deep_wounds");

    public static final Identifier BASE_HP_SNAPSHOT = Identifier.withDefaultNamespace("max_health");
    public static final Identifier BASE_DEF_SNAPSHOT = Identifier.withDefaultNamespace("armor");
    public static final Identifier BASE_ATK_SNAPSHOT = Identifier.withDefaultNamespace("attack_damage");

    private static volatile boolean initialized = false;

    private UnlimitedBridge() {
    }

    public static synchronized void init() {
        if (initialized) {
            return;
        }
        initialized = true;

        EnginePolicy.setUnlockAttributeLimits(true);
        EnginePolicy.setAllowZeroDamagePlayerAttacks(true);

        AttributeLimitHandler.setBounds(Attributes.MAX_HEALTH, 1.0D, 1_000_000.0D);
        AttributeLimitHandler.setBounds(Attributes.ATTACK_DAMAGE, 0.0D, 1_000_000.0D);
        AttributeLimitHandler.setBounds(Attributes.MAX_ABSORPTION, 0.0D, 1_000_000.0D);
        AttributeLimitHandler.unlimit(Attributes.ARMOR);
        AttributeLimitHandler.unlimit(Attributes.ARMOR_TOUGHNESS);
        AttributeLimitHandler.unlimit(Attributes.LUCK);

        registerStatRules();
        registerCombatRules();

        WereWorld.LOGGER.info("WereWorld: Unlimited API integrada (motor de estadísticas y combate delegados).");
    }

    private static void registerStatRules() {
        // Regla 1 (HIGHEST): Fuentes base (Árbol, Accesorios, Progresión, Dieta, Infernal, Pozo, Pociones, Lifesteal)
        EntityStatsHandler.registerStatRule(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "base_sources"),
                RulePriority.HIGHEST,
                (entity, sheet) -> {
                    if (!(entity instanceof ServerPlayer player)) return;
                    ServerLevel sl = (ServerLevel) player.level();
                    RpgStatsProfile profile = RpgStatsManager.getProfile(player);
                    long now = RpgStatsManager.getWorldNow(sl);

                    profile.recomputeSkillBranchTotals();
                    RpgGearManager.applyGearBonuses(player, profile);
                    ProgressionManager.applyProgressionBonuses(player, profile);
                    NutritionManager.applyDietBonuses(player, profile);

                    var pd = player.getPersistentData();
                    profile.gearFlatAttack += pd.getDoubleOr("wereworld_infernal_bonus_attack", 0.0);
                    profile.gearFlatDefense += pd.getDoubleOr("wereworld_infernal_bonus_defense", 0.0);
                    profile.gearFlatMaxHealth += pd.getDoubleOr("wereworld_infernal_bonus_max_health", 0.0);
                    profile.gearFlatCritDamage += pd.getDoubleOr("wereworld_infernal_bonus_crit_damage", 0.0);
                    profile.gearFlatPiercing += pd.getDoubleOr("wereworld_infernal_bonus_piercing", 0.0);
                    PitOfTheFallenManager.applyPassive7Sacrifice(player, profile);

                    var resEffect = player.getEffect(MobEffects.RESISTANCE);
                    if (resEffect != null) {
                        profile.gearFlatResistance += (resEffect.getAmplifier() + 1) * 20.0;
                    }
                    if (profile.isApexActive() || player.hasEffect(ModMobEffects.APEX_PREDATOR)) {
                        double maxHpNow = Math.max(1.0, player.getMaxHealth());
                        double hpPctRemaining = Math.clamp(player.getHealth() / maxHpNow, 0.0, 1.0) * 100.0;
                        double hpPctMissing = Math.max(0.0, 100.0 - hpPctRemaining);
                        profile.gearPctAttack += hpPctRemaining;
                        profile.gearPctCritChance += (hpPctMissing / 1.5) * 2.5;
                        profile.gearPctCritDamage += (hpPctMissing / 1.5) * 3.0;
                    }

                    double lifeMult = 1.0 + NutritionManager.getDietLifeBonusMultiplier(player)
                            + (ProgressionManager.getInvestedLifeCategoryPct(player) / 100.0);
                    double okamiLuck = (profile.isOkamiGodActive() ? 30.0 : 0.0) + profile.gearFlatLuck;
                    AttributeInstance luckAttr = player.getAttribute(Attributes.LUCK);
                    if (luckAttr != null && okamiLuck > 0.0) {
                        EntityStatsHandler.applyModifier(player, Attributes.LUCK, RpgStatsManager.RPG_LUCK_ID,
                                okamiLuck, AttributeModifier.Operation.ADD_VALUE, false);
                    }
                    double baseLuck = luckAttr != null ? luckAttr.getValue() : okamiLuck;
                    profile.finalLuck = baseLuck * lifeMult;

                    int karma = pd.getIntOr("wereworld_karma", 0);
                    int wildMult = (karma < 0) ? 2 : ((karma == 0) ? 1 : 0);
                    double lifesteal = profile.gearFlatLifesteal;
                    int wildLevel = pd.getIntOr("wereworld_wild_level", 0);
                    if (wildLevel >= 15 && wildMult > 0) lifesteal += 5.0 * wildMult;
                    if (profile.lifestealExpireAt > now) lifesteal += 50.0;
                    profile.finalLifestealPct = lifesteal * lifeMult;

                    double dwArmor = 0.0;
                    for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                        if (DeepWoundsAndCerberusHandler.hasDeepWounds(player.getItemBySlot(s))) {
                            dwArmor += 8.0;
                        }
                    }
                    profile.finalDeepWoundsPct = Math.min(32.0, dwArmor);
                    boolean isWerewolf = LycanthropyManager.isLycanthrope(player) && LycanthropyManager.isTransformed(player);
                    profile.finalDamageDealtPct = (isWerewolf && wildLevel >= 51 && wildMult > 0)
                            ? (Math.min(99, wildLevel) - 50) * (double) wildMult
                            : 0.0;
                    if (profile.progLevel >= 100) {
                        profile.finalDamageDealtPct += 15.0;
                    }

                    sheet.setBase(EntityStatsHandler.STAT_LIFESTEAL, lifesteal);
                    sheet.setBase(STAT_LUCK, baseLuck);
                }
        );

        // Regla 2 (HIGH): Encantamientos, Comidas, Buffs Temporales de Mazmorra y Facciones
        EntityStatsHandler.registerStatRule(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "external_hooks"),
                RulePriority.HIGH,
                (entity, sheet) -> {
                    if (!(entity instanceof ServerPlayer player)) return;
                    RpgStatsProfile profile = RpgStatsManager.getProfile(player);
                    AttributeInstance luckAttr = player.getAttribute(Attributes.LUCK);
                    EnchantmentEffectsHandler.applyRpgStatHooks(player, profile, luckAttr);
                    FoodStatBuffManager.applyFoodBuffs(player, profile, luckAttr);
                    PitQuestManager.applyTimedBuffs(player, profile);
                    FactionManager.applyFactionBonuses(player, profile);
                    if (player.hasEffect(ModMobEffects.HEAT_VULNERABILITY)) {
                        profile.gearFlatResistance -= 25.0;
                    }
                }
        );

        // Regla 3 (NORMAL): Escalados derivados de Sets (Unidad Perfecta, Wolfita, Oro, Diamante) + Override Creativo
        EntityStatsHandler.registerStatRule(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "derived_sets_and_unity"),
                RulePriority.NORMAL,
                (entity, sheet) -> {
                    if (!(entity instanceof ServerPlayer player)) return;
                    RpgStatsProfile profile = RpgStatsManager.getProfile(player);
                    if (profile.gearPctLuck != 0.0 && profile.finalLuck > 0.0) {
                        profile.finalLuck *= (1.0 + profile.gearPctLuck / 100.0);
                    }
                    double origLuck = Math.max(0.0, sheet.get(STAT_LUCK, 0.0));
                    double origLifesteal = Math.max(0.0, sheet.get(EntityStatsHandler.STAT_LIFESTEAL, 0.0));

                    if (profile.perfectUnityBonusPct > 0.0) {
                        profile.finalLuck = profile.applyPerfectUnity(profile.finalLuck, origLuck);
                        profile.finalLifestealPct = profile.applyPerfectUnity(profile.finalLifestealPct, origLifesteal);
                    }

                    if (profile.unleashedLycanthropyActive) {
                        double critDmg = profile.getFinalCritDamage();
                        int steps = (int) Math.floor(Math.max(0.0, critDmg - 300.0) / 100.0);
                        if (steps > 0) {
                            profile.gearFlatCritResistance += steps * 30.0;
                        }
                    }

                    if (profile.luckySevenActive) {
                        if (profile.finalLuck > 30.0) {
                            profile.luckySevenDropBonusPct += Math.floor((profile.finalLuck - 30.0) / 2.0) * 3.0;
                        }
                        profile.luckySevenDropBonusPct = Math.min(RpgStatsProfile.LUCKY_SEVEN_MAX_DROP_PCT,
                                profile.luckySevenDropBonusPct);
                        profile.luckySevenMitigationChancePct = RpgStatsProfile.computeLuckySevenMitigationChance(
                                profile.goldSetPieces, profile.finalLuck);
                    }

                    if (profile.diamondHardnessActive) {
                        double atkPrePierce = profile.getFinalAttack();
                        if (atkPrePierce > 80.0) {
                            profile.gearFlatPiercing += Math.floor((atkPrePierce - 80.0) / 4.0) * 2.0;
                        }
                        double rawPierce = profile.getRawPiercing();
                        if (rawPierce >= 100.0) {
                            profile.diamondBonusRange = Math.floor((rawPierce - 100.0) / 0.5) * 0.5;
                        }
                    }

                    var cpd = player.getPersistentData();
                    if (cpd.getBooleanOr("wereworld_creative_stats_active", false)) {
                        profile.creativeOverride = true;
                        profile.creativeHp = VanillaSanitizer.positive(cpd.getDoubleOr("wereworld_cs_hp", 20.0), 1.0, 20.0);
                        profile.finalLifestealPct = VanillaSanitizer.nonNegative(cpd.getDoubleOr("wereworld_cs_ls", 0.0), 0.0);
                        profile.finalLuck = VanillaSanitizer.finite(cpd.getDoubleOr("wereworld_cs_luck", 0.0), 0.0);
                        profile.creativeAtk = VanillaSanitizer.nonNegative(cpd.getDoubleOr("wereworld_cs_atk", 1.0), 1.0);
                        profile.creativePierce = VanillaSanitizer.clampFinite(cpd.getDoubleOr("wereworld_cs_pierce", 0.0), 0.0, 100.0, 0.0);
                        profile.creativeCc = VanillaSanitizer.clampFinite(cpd.getDoubleOr("wereworld_cs_cc", 5.0), 0.0, RpgStatsProfile.MAX_CRIT_CHANCE, 5.0);
                        profile.creativeCd = VanillaSanitizer.nonNegative(cpd.getDoubleOr("wereworld_cs_cd", 50.0), 50.0);
                        profile.creativeDef = VanillaSanitizer.nonNegative(cpd.getDoubleOr("wereworld_cs_def", 0.0), 0.0);
                        profile.creativeRes = VanillaSanitizer.clampFinite(cpd.getDoubleOr("wereworld_cs_res", 0.0), 0.0, 95.0, 0.0);
                        EntityStatsHandler.applyModifier(player, Attributes.LUCK, RpgStatsManager.RPG_LUCK_ID,
                                profile.finalLuck, AttributeModifier.Operation.ADD_VALUE, false);
                    } else {
                        profile.creativeOverride = false;
                    }
                }
        );

        // Regla 4 (LOWEST): Publicar métricas sanitizadas en Unlimited EntityStatSheet para consulta uniforme en combate
        EntityStatsHandler.registerStatRule(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "publish_sheet"),
                RulePriority.LOWEST,
                (entity, sheet) -> {
                    if (!(entity instanceof ServerPlayer player)) return;
                    RpgStatsProfile profile = RpgStatsManager.getProfile(player);

                    profile.finalLuck = VanillaSanitizer.finite(profile.finalLuck, 0.0);
                    profile.finalLifestealPct = VanillaSanitizer.nonNegative(profile.finalLifestealPct, 0.0);
                    profile.finalDeepWoundsPct = VanillaSanitizer.clampFinite(profile.finalDeepWoundsPct, 0.0, 100.0, 0.0);
                    profile.finalDamageDealtPct = VanillaSanitizer.nonNegative(profile.finalDamageDealtPct, 0.0);

                    double finalHp = VanillaSanitizer.clampFinite(profile.getFinalMaxHealth(), 1.0, 1_000_000.0, 20.0);
                    double finalDef = VanillaSanitizer.clampFinite(profile.getFinalDefense(), 0.0, 1_000_000.0, 0.0);
                    double finalAtk = VanillaSanitizer.clampFinite(profile.getFinalAttack(), 0.0, 1_000_000.0, 1.0);
                    double finalRes = VanillaSanitizer.clampFinite(profile.getFinalResistance(), 0.0, 100.0, 0.0);
                    double finalPierce = VanillaSanitizer.clampFinite(profile.getFinalPiercing(), 0.0, 100.0, 0.0);
                    double finalCc = VanillaSanitizer.clampFinite(profile.getFinalCritChance(), 0.0, RpgStatsProfile.MAX_CRIT_CHANCE, 5.0);
                    double finalCd = VanillaSanitizer.nonNegative(profile.getFinalCritDamage(), 50.0);
                    double finalCritRes = VanillaSanitizer.clampFinite(profile.getFinalCritResistance(), 0.0, 95.0, 0.0);

                    publishFinalStatsToSheet(sheet, finalHp, finalDef, finalAtk, finalRes, finalPierce,
                            finalCc, finalCd, finalCritRes, profile.finalLuck, profile.finalLifestealPct,
                            profile.finalDeepWoundsPct, profile.finalDamageDealtPct);
                }
        );
    }

    public static void publishFinalStatsToSheet(
            EntityStatSheet sheet,
            double maxHealth, double defense, double attack,
            double resistance, double piercing,
            double critChance, double critDamage, double critResistance,
            double luck, double lifestealPct, double deepWoundsPct, double damageDealtPct) {
        if (sheet == null) return;
        sheet.setBase(STAT_MAX_HEALTH, maxHealth);
        sheet.setBase(STAT_DEFENSE, defense);
        sheet.setBase(STAT_ATTACK, attack);
        sheet.setBase(STAT_LUCK, luck);
        sheet.setBase(STAT_DEEP_WOUNDS, deepWoundsPct);

        sheet.setBase(EntityStatsHandler.STAT_DAMAGE_REDUCTION, resistance);
        sheet.setBase(EntityStatsHandler.STAT_ARMOR_PIERCING, piercing);
        sheet.setBase(EntityStatsHandler.STAT_CRIT_CHANCE, critChance);
        sheet.setBase(EntityStatsHandler.STAT_CRIT_DAMAGE, critDamage);
        sheet.setBase(EntityStatsHandler.STAT_CRIT_RESISTANCE, critResistance);
        sheet.setBase(EntityStatsHandler.STAT_LIFESTEAL, lifestealPct);
        sheet.setBase(EntityStatsHandler.STAT_DAMAGE_DEALT_MULTIPLIER, 1.0 + Math.max(0.0, damageDealtPct) / 100.0);
    }

    private static void registerCombatRules() {
        CombatEngineHandler.registerCriticalHitRule(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "rpg_critical_hits"),
                RulePriority.HIGH,
                RpgCombatHandler::handleCriticalHitRule
        );

        CombatEngineHandler.registerIncomingDamageRule(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "special_builds_incoming"),
                RulePriority.HIGH,
                RpgCombatHandler::handleIncomingSpecialBuildsRule
        );

        CombatEngineHandler.registerDamageMitigationRule(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "rpg_piercing_and_resistance"),
                RulePriority.NORMAL,
                RpgCombatHandler::handleDamageMitigationRule
        );

        CombatEngineHandler.registerPostDamageRule(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "rpg_post_damage"),
                RulePriority.NORMAL,
                RpgCombatHandler::handlePostDamageRule
        );
    }

    public static void ensureMaxAbsorptionAttribute(LivingEntity entity) {
        if (entity instanceof ServerPlayer sp) {
            EntityStatsHandler.ensureAttribute(sp, Attributes.MAX_ABSORPTION, RpgStatsManager.getProfile(sp).getMaxAbsorptionCap());
        } else if (entity != null) {
            EntityStatsHandler.ensureAttribute(entity, Attributes.MAX_ABSORPTION, Math.max(20.0D, entity.getMaxHealth()));
        }
    }
}
