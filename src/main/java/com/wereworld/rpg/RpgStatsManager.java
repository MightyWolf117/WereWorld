package com.wereworld.rpg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.wereworld.WereWorld;
import com.wereworld.network.SyncRpgStatsPayload;
import com.wereworld.registry.ModMobEffects;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Gestor central del sistema de estadísticas RPG, árbol de habilidades y efectos pasivos.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class RpgStatsManager {

    public static final Identifier RPG_MAX_HEALTH_ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "rpg_max_health");
    public static final Identifier RPG_DEFENSE_ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "rpg_defense");
    public static final Identifier RPG_ATTACK_ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "rpg_attack");
    public static final Identifier RPG_LUCK_ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "rpg_okami_luck");

    public static final String TAG_ACCUMULATED_XP = "wereworld_accumulated_xp";

    public static class RpgStatsSavedData extends SavedData {
        public static final Codec<RpgStatsSavedData> CODEC = RpgStatsProfile.CODEC.listOf()
                .fieldOf("profiles")
                .xmap(RpgStatsSavedData::new, d -> new ArrayList<>(d.profiles.values()))
                .codec();

        public static final SavedDataType<RpgStatsSavedData> TYPE = new SavedDataType<>(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "rpg_stats_v1"),
                RpgStatsSavedData::new,
                CODEC
        );

        private final Map<String, RpgStatsProfile> profiles = new HashMap<>();

        public RpgStatsSavedData() {}

        public RpgStatsSavedData(List<RpgStatsProfile> list) {
            for (RpgStatsProfile p : list) {
                this.profiles.put(p.playerUuid, p);
                }
            }

        public RpgStatsProfile getOrCreate(UUID playerId) {
            String key = playerId.toString();
            return this.profiles.computeIfAbsent(key, k -> {
                this.setDirty();
                return new RpgStatsProfile(k);
                });
            }
        }

    public static ServerLevel getOverworld(ServerLevel anyLevel) {
        ServerLevel overworld = anyLevel.getServer().overworld();
        return overworld != null ? overworld : anyLevel;
        }

    public static RpgStatsSavedData getData(ServerLevel anyLevel) {
        return getOverworld(anyLevel).getDataStorage().computeIfAbsent(RpgStatsSavedData.TYPE);
        }

    public static RpgStatsProfile getProfile(ServerPlayer player) {
        return getData((ServerLevel) player.level()).getOrCreate(player.getUUID());
        }

    public static long getWorldNow(ServerLevel anyLevel) {
        return getOverworld(anyLevel).getGameTime();
        }

    public static double getMobPiercingPercent(Level level) {
        return com.wereworld.difficulty.WorldDifficultyData.getEffectivePiercing(level);
    }

    /**
     * Recalcula los valores originales (limpiando primero cualquier modificador RPG),
     * aplica los bonos de accesorios + árbol de habilidades + efectos activos y sincroniza al cliente.
     */
    public static void recalculateAndApply(ServerPlayer player) {
        ServerLevel sl = (ServerLevel) player.level();
        RpgStatsSavedData data = getData(sl);
        RpgStatsProfile profile = data.getOrCreate(player.getUUID());
        long now = getWorldNow(sl);

        // 1. Retirar temporalmente los modificadores RPG para leer el valor original puro
        AttributeInstance hpAttr = player.getAttribute(Attributes.MAX_HEALTH);
        AttributeInstance defAttr = player.getAttribute(Attributes.ARMOR);
        AttributeInstance atkAttr = player.getAttribute(Attributes.ATTACK_DAMAGE);
        AttributeInstance luckAttr = player.getAttribute(Attributes.LUCK);

        if (hpAttr != null) hpAttr.removeModifier(RPG_MAX_HEALTH_ID);
        if (defAttr != null) defAttr.removeModifier(RPG_DEFENSE_ID);
        if (atkAttr != null) atkAttr.removeModifier(RPG_ATTACK_ID);
        if (luckAttr != null) luckAttr.removeModifier(RPG_LUCK_ID);

        // Aislamiento de stats base en nuestro motor propio (evita oscilaciones por modificadores externos o cambios de forma)
        double rawHp = hpAttr != null ? hpAttr.getBaseValue() : 20.0;
        double rawDef = defAttr != null ? defAttr.getValue() : 0.0;
        double rawAtk = atkAttr != null ? atkAttr.getValue() : 1.0;

        boolean changed = profile.baseMaxHealth != rawHp
                || profile.baseDefense != rawDef
                || profile.baseAttack != rawAtk;
        profile.baseMaxHealth = rawHp;
        profile.baseDefense = rawDef;
        profile.baseAttack = rawAtk;
        if (changed) {
            data.setDirty();
            }

        // 2. Recalcular bonos de árbol de habilidades + 6 accesorios equipados + dieta + Hoja Infernal
        profile.recomputeSkillBranchTotals();
        RpgGearManager.applyGearBonuses(player, profile);
        ProgressionManager.applyProgressionBonuses(player, profile);
        com.wereworld.nutrition.NutritionManager.applyDietBonuses(player, profile);
        var pd = player.getPersistentData();
        profile.gearFlatAttack += pd.getDoubleOr("wereworld_infernal_bonus_attack", 0.0);
        profile.gearFlatDefense += pd.getDoubleOr("wereworld_infernal_bonus_defense", 0.0);
        profile.gearFlatMaxHealth += pd.getDoubleOr("wereworld_infernal_bonus_max_health", 0.0);
        profile.gearFlatCritDamage += pd.getDoubleOr("wereworld_infernal_bonus_crit_damage", 0.0);
        profile.gearFlatPiercing += pd.getDoubleOr("wereworld_infernal_bonus_piercing", 0.0);
        com.wereworld.dungeon.PitOfTheFallenManager.applyPassive7Sacrifice(player, profile);

        // 2.5 Efectos de poción / estado activos (Resistencia vanilla, Depredador APEX)
        var resEffect = player.getEffect(net.minecraft.world.effect.MobEffects.RESISTANCE);
        if (resEffect != null) {
            profile.gearPctResistance += (resEffect.getAmplifier() + 1) * 20.0;
        }
        if (profile.hasApexPassive || player.hasEffect(ModMobEffects.APEX_PREDATOR)) {
            double maxHpNow = Math.max(1.0, player.getMaxHealth());
            double hpPctRemaining = Math.clamp(player.getHealth() / maxHpNow, 0.0, 1.0) * 100.0;
            double hpPctMissing = Math.max(0.0, 100.0 - hpPctRemaining);
            profile.gearPctAttack += hpPctRemaining;
            profile.gearPctCritChance += (hpPctMissing / 1.5) * 2.5;
            profile.gearPctCritDamage += (hpPctMissing / 1.5) * 3.0;
        }

        // 3. Calcular Suerte y Robo de Vida totales para la ventana de Stats
        double lifeMult = 1.0 + com.wereworld.nutrition.NutritionManager.getDietLifeBonusMultiplier(player)
                + (ProgressionManager.getInvestedLifeCategoryPct(player) / 100.0);
        double okamiLuck = profile.hasOkamiGod ? 30.0 : 0.0;
        if (luckAttr != null && okamiLuck > 0.0) {
            luckAttr.addTransientModifier(new AttributeModifier(RPG_LUCK_ID, okamiLuck, AttributeModifier.Operation.ADD_VALUE));
            }
        profile.finalLuck = (luckAttr != null ? luckAttr.getValue() : okamiLuck) * lifeMult;

        double lifesteal = 0.0;
        int wildLevel = player.getPersistentData().getIntOr("wereworld_wild_level", 0);
        if (wildLevel >= 15) lifesteal += 5.0;
        if (profile.lifestealExpireAt > now) lifesteal += 50.0;
        profile.finalLifestealPct = lifesteal * lifeMult;

        // Heridas Profundas (armadura) y Daño Infligido (Salvaje Nv. 51-99)
        double dwArmor = 0.0;
        for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (com.wereworld.event.DeepWoundsAndCerberusHandler.hasDeepWounds(player.getItemBySlot(s))) {
                dwArmor += 8.0;
            }
        }
        profile.finalDeepWoundsPct = Math.min(32.0, dwArmor);
        boolean isWerewolf = com.wereworld.lycanthropy.LycanthropyManager.isLycanthrope(player)
                && com.wereworld.lycanthropy.LycanthropyManager.isTransformed(player);
        profile.finalDamageDealtPct = (isWerewolf && wildLevel >= 51) ? (Math.min(99, wildLevel) - 50) : 0.0;

        com.wereworld.enchantment.EnchantmentEffectsHandler.applyRpgStatHooks(player, profile, luckAttr);
        com.wereworld.nutrition.FoodStatBuffManager.applyFoodBuffs(player, profile, luckAttr);
        com.wereworld.dungeon.PitQuestManager.applyTimedBuffs(player, profile);
        if (player.hasEffect(com.wereworld.registry.ModMobEffects.HEAT_VULNERABILITY)) {
            profile.gearFlatResistance -= 25.0;
        }

        // Override de Modo Creativo (se configura en Creativo y se conserva en Survival si Override está activo)
        var cpd = player.getPersistentData();
        if (cpd.getBooleanOr("wereworld_creative_stats_active", false)) {
            profile.creativeOverride = true;
            profile.creativeHp = cpd.getDoubleOr("wereworld_cs_hp", 20.0);
            profile.finalLifestealPct = cpd.getDoubleOr("wereworld_cs_ls", 0.0);
            profile.finalLuck = cpd.getDoubleOr("wereworld_cs_luck", 0.0);
            profile.creativeAtk = cpd.getDoubleOr("wereworld_cs_atk", 1.0);
            profile.creativePierce = cpd.getDoubleOr("wereworld_cs_pierce", 0.0);
            profile.creativeCc = cpd.getDoubleOr("wereworld_cs_cc", 5.0);
            profile.creativeCd = cpd.getDoubleOr("wereworld_cs_cd", 50.0);
            profile.creativeDef = cpd.getDoubleOr("wereworld_cs_def", 0.0);
            profile.creativeRes = cpd.getDoubleOr("wereworld_cs_res", 0.0);
            if (luckAttr != null) {
                luckAttr.removeModifier(RPG_LUCK_ID);
                luckAttr.addTransientModifier(new AttributeModifier(RPG_LUCK_ID, profile.finalLuck, AttributeModifier.Operation.ADD_VALUE));
            }
        } else {
            profile.creativeOverride = false;
        }

        // 4. Aplicar únicamente el delta sobre la base original
        double finalHp = profile.creativeOverride ? profile.creativeHp : profile.getFinalMaxHealth();
        double finalDef = profile.creativeOverride ? profile.creativeDef : profile.getFinalDefense();
        double finalAtk = profile.getFinalAttack();

        applyDeltaModifier(hpAttr, RPG_MAX_HEALTH_ID, finalHp - rawHp);
        applyDeltaModifier(defAttr, RPG_DEFENSE_ID, finalDef - rawDef);
        applyDeltaModifier(atkAttr, RPG_ATTACK_ID, finalAtk - rawAtk);

        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
            }

        syncToClient(player, profile, now);
        com.wereworld.enchantment.EnchantmentEffectsHandler.syncCombatIndicators(player);
        }

    private static void applyDeltaModifier(AttributeInstance attr, Identifier id, double delta) {
        if (attr == null) return;
        if (Math.abs(delta) > 0.0001) {
            attr.addTransientModifier(new AttributeModifier(id, delta, AttributeModifier.Operation.ADD_VALUE));
            }
        }

    public static void syncToClient(ServerPlayer player, RpgStatsProfile p, long now) {
        int flags = (p.hasApexPassive ? 1 : 0)
                | (p.hasSpiritMagic ? 2 : 0)
                | (p.hasImmovableWall ? 4 : 0)
                | (p.hasOkamiGod ? 8 : 0);
        int fortCd = (int) Math.max(0L, p.fortressCooldownUntil - now);
        int okamiCd = (int) Math.max(0L, p.okamiCooldownUntil - now);

        PacketDistributor.sendToPlayer(player, new SyncRpgStatsPayload(
                p.baseMaxHealth, p.baseDefense, p.baseAttack,
                p.getFinalMaxHealth(), p.getFinalDefense(), p.getFinalAttack(),
                p.getFinalResistance(), p.getFinalPiercing(),
                p.getFinalCritChance(), p.getFinalCritDamage(),
                p.finalLuck, p.finalLifestealPct,
                p.getFlatBonusMaxHealth(), p.getPctBonusMaxHealth(),
                p.getFlatBonusDefense(), p.getPctBonusDefense(),
                p.getFlatBonusAttack(), p.getPctBonusAttack(),
                p.getFlatBonusResistance(), p.getPctBonusResistance(),
                p.getFlatBonusPiercing(), p.getPctBonusPiercing(),
                p.getFlatBonusCritChance(), p.getPctBonusCritChance(),
                p.getFlatBonusCritDamage(), p.getPctBonusCritDamage(),
                p.predationSteps, p.mysticismSteps, p.duskSteps, p.okamiSteps,
                flags, fortCd, okamiCd
        ));
        }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            recalculateAndApply(sp);
            }
        }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            recalculateAndApply(sp);
            }
        }

    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            recalculateAndApply(sp);
            }
        }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        ServerLevel sl = (ServerLevel) sp.level();
        RpgStatsSavedData data = getData(sl);
        RpgStatsProfile p = data.getOrCreate(sp.getUUID());
        long now = getWorldNow(sl);

        // 1. Gestión de Mura Inamovible / Fortaleza
        if (p.hasImmovableWall) {
            if (now >= p.fortressCooldownUntil) {
                if (!sp.hasEffect(ModMobEffects.FORTRESS)) {
                    sp.addEffect(new MobEffectInstance(ModMobEffects.FORTRESS, MobEffectInstance.INFINITE_DURATION, 0, false, false, true));
                    p.fortressDefenseStacks = 0;
                    }
                } else if (!sp.hasEffect(ModMobEffects.FORTRESS)) {
                // Sin Fortaleza: +0.8% Defensa cada 3 segundos (60 ticks), máx 50 veces
                if (sp.tickCount % 60 == 0 && p.fortressDefenseStacks < 50) {
                    p.fortressDefenseStacks++;
                    }
                }
            }

        // 2. Gestión de Ōkami no kami + curación diferida del excedente de robo de vida
        if (p.hasOkamiGod) {
            if (now >= p.okamiCooldownUntil && !sp.hasEffect(ModMobEffects.OKAMI_NO_KAMI)) {
                sp.addEffect(new MobEffectInstance(ModMobEffects.OKAMI_NO_KAMI, MobEffectInstance.INFINITE_DURATION, 0, false, false, true));
                }
            if (p.storedExcessHeal > 0.0 && now > p.lifestealExpireAt && sp.tickCount % 300 == 0) {
                // Cuando se pierde el robo de vida, cura 10% del valor almacenado cada 15s (300 ticks)
                float healAmt = (float) Math.max(0.5, p.storedExcessHeal * 0.10);
                sp.heal(healAmt);
                p.storedExcessHeal = Math.max(0.0, p.storedExcessHeal - healAmt);
                data.setDirty();
                sl.sendParticles(ParticleTypes.HEART, sp.getX(), sp.getY() + 1.2, sp.getZ(), 4, 0.3, 0.3, 0.3, 0.02);
                }
            }

        // 3. Magia Licántropa: consumir 1 Botella de XP cada 2s (40 ticks) en batalla y acumular 5x XP en enemigo cercano
        if (p.hasSpiritMagic && sp.hasEffect(ModMobEffects.LYCANTHROPIC_MAGIC)) {
            if (sp.tickCount % 40 == 0) {
                consumeXpBottleInBattle(sp, sl, p);
                }
            } else if (!sp.hasEffect(ModMobEffects.LYCANTHROPIC_MAGIC)
                && (p.spiritMagicXpCounter > 0 || p.spiritMagicResistance > 0 || p.spiritMagicDefense > 0)) {
            p.spiritMagicXpCounter = 0;
            p.spiritMagicResistance = 0.0;
            p.spiritMagicDefense = 0.0;
            }

        // 4. Recálculo periódico cada 20 ticks
        if (sp.tickCount % 20 == 0) {
            recalculateAndApply(sp);
            }

        // 3. Regeneración forzada RPG (50/50): 1 saturación = 0.5 corazón (1.0 HP); sin saturación, 2 hambre = 0.5 corazón
        if (sp.getHealth() < sp.getMaxHealth() && sp.isAlive() && !sp.isCreative() && !sp.isSpectator()) {
            double sat = com.wereworld.nutrition.NutritionManager.getSaturation(sp);
            double hunger = com.wereworld.nutrition.NutritionManager.getHunger(sp);
            if (sat > 0.0 && sp.tickCount % 10 == 0) {
                float satCost = (float) Math.min(sat, 1.0);
                sp.heal(satCost);
                com.wereworld.nutrition.NutritionManager.consumeSaturation(sp, satCost);
            } else if (sat <= 0.0 && hunger >= 2.0 && sp.tickCount % 20 == 0) {
                com.wereworld.nutrition.NutritionManager.consumeHunger(sp, 2.0);
                sp.heal(1.0F);
            }
            // Compatibilidad opcional Farmer's Delight: Comfort aporta +0.5 HP extra cada 20 ticks
            if (sp.tickCount % 20 == 0 && com.wereworld.compat.FarmersDelightCompat.hasComfort(sp)) {
                sp.heal(0.5F);
            }
        }
    }

    private static void consumeXpBottleInBattle(ServerPlayer sp, ServerLevel sl, RpgStatsProfile p) {
        // Buscar botella de experiencia en inventario
        int slotFound = -1;
        for (int i = 0; i < sp.getInventory().getContainerSize(); i++) {
            if (sp.getInventory().getItem(i).is(Items.EXPERIENCE_BOTTLE)) {
                slotFound = i;
                break;
                }
            }
        if (slotFound < 0) return;

        // Buscar entidad hostil más cercana en 24 bloques
        List<LivingEntity> enemies = sl.getEntitiesOfClass(LivingEntity.class, sp.getBoundingBox().inflate(24.0),
                e -> e instanceof Enemy && e.isAlive());
        if (enemies.isEmpty()) return;

        LivingEntity nearest = null;
        double bestDist = Double.MAX_VALUE;
        for (LivingEntity e : enemies) {
            double d = e.distanceToSqr(sp);
            if (d < bestDist) {
                bestDist = d;
                nearest = e;
                }
            }
        if (nearest == null) return;

        sp.getInventory().getItem(slotFound).shrink(1);
        int bottleXp = 3 + sp.getRandom().nextInt(5) + sp.getRandom().nextInt(5); // 3..11 XP estándar de botella
        sp.giveExperiencePoints(bottleXp);
        applySpiritMagicXpBonus(sp, p, bottleXp);

        int prevAcc = nearest.getPersistentData().getIntOr(TAG_ACCUMULATED_XP, 0);
        nearest.getPersistentData().putInt(TAG_ACCUMULATED_XP, prevAcc + (bottleXp * 5));

        sl.playSound(null, sp.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.5F, 1.3F);
        sl.sendParticles(ParticleTypes.ENCHANT, nearest.getX(), nearest.getY() + 1.0, nearest.getZ(), 8, 0.3, 0.4, 0.3, 0.05);
        }

    /**
     * Por cada 100 XP obtenidos durante Magia Licántropa:
     * +0.5% Resistencia -> al tope (100%), otorga hasta 50 Defensa -> por encima, repara 1% de herramientas/armadura.
     */
    public static void applySpiritMagicXpBonus(ServerPlayer sp, RpgStatsProfile p, int xpAmount) {
        if (!p.hasSpiritMagic || !sp.hasEffect(ModMobEffects.LYCANTHROPIC_MAGIC) || xpAmount <= 0) {
            return;
            }
        p.spiritMagicXpCounter += xpAmount;
        int procs = p.spiritMagicXpCounter / 100;
        if (procs <= 0) return;
        p.spiritMagicXpCounter %= 100;

        for (int i = 0; i < procs; i++) {
            if (p.getRawResistance() < 100.0) {
                p.spiritMagicResistance += 0.5;
                } else if (p.spiritMagicDefense < 50.0) {
                p.spiritMagicDefense = Math.min(50.0, p.spiritMagicDefense + 1.0);
                } else {
                // Reparar 1% de todas las herramientas y armaduras equipadas
                for (EquipmentSlot slot : new EquipmentSlot[]{
                        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET,
                        EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND}) {
                    ItemStack stack = sp.getItemBySlot(slot);
                    if (!stack.isEmpty() && stack.isDamageableItem() && stack.isDamaged()) {
                        int repair = Math.max(1, (int) Math.ceil(stack.getMaxDamage() * 0.01));
                        stack.setDamageValue(Math.max(0, stack.getDamageValue() - repair));
                        }
                    }
                }
            }
        }
}
