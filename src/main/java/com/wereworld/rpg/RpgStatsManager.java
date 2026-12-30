package com.wereworld.rpg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.unlimited.api.sanitization.VanillaSanitizer;
import com.unlimited.handler.EntityStatsHandler;
import com.unlimited.handler.EntityStatsHandler.EntityStatSheet;
import com.wereworld.WereWorld;
import com.wereworld.integration.UnlimitedBridge;
import com.wereworld.lycanthropy.LycanthropyManager;
import com.wereworld.network.SyncRpgStatsPayload;
import com.wereworld.registry.ModMobEffects;

import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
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
    public static final Identifier RPG_DIAMOND_RANGE_ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "rpg_diamond_range");
    public static final Identifier RPG_MAX_ABSORPTION_ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "rpg_max_absorption");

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
     * Recalcula los valores originales (aislados vía Unlimited EntityStatSheet),
     * ejecuta las reglas priorizadas de Unlimited API, aplica deltas seguros y sincroniza al cliente.
     */
    public static void recalculateAndApply(ServerPlayer player) {
        UnlimitedBridge.init();
        ServerLevel sl = (ServerLevel) player.level();
        RpgStatsSavedData data = getData(sl);
        RpgStatsProfile profile = data.getOrCreate(player.getUUID());
        long now = getWorldNow(sl);

        // 1. Retirar modificadores gestionados por WereWorld para leer el valor puro vanilla/externo
        EntityStatsHandler.removeModifier(player, Attributes.MAX_HEALTH, RPG_MAX_HEALTH_ID);
        EntityStatsHandler.removeModifier(player, Attributes.ARMOR, RPG_DEFENSE_ID);
        EntityStatsHandler.removeModifier(player, Attributes.ATTACK_DAMAGE, RPG_ATTACK_ID);
        EntityStatsHandler.removeModifier(player, Attributes.LUCK, RPG_LUCK_ID);
        EntityStatsHandler.removeModifier(player, Attributes.ENTITY_INTERACTION_RANGE, RPG_DIAMOND_RANGE_ID);
        EntityStatsHandler.removeModifier(player, Attributes.MAX_ABSORPTION, RPG_MAX_ABSORPTION_ID);

        AttributeInstance hpAttr = player.getAttribute(Attributes.MAX_HEALTH);
        AttributeInstance defAttr = player.getAttribute(Attributes.ARMOR);
        AttributeInstance atkAttr = player.getAttribute(Attributes.ATTACK_DAMAGE);

        double rawHp = VanillaSanitizer.positive(hpAttr != null ? hpAttr.getBaseValue() : 20.0, 1.0, 20.0);
        double rawDef = VanillaSanitizer.nonNegative(defAttr != null ? defAttr.getValue() : 0.0, 0.0);
        double rawAtk = VanillaSanitizer.nonNegative(atkAttr != null ? atkAttr.getValue() : 1.0, 1.0);

        double lycanHp = getModifierAmount(hpAttr, LycanthropyManager.HEALTH_MODIFIER_ID);
        double lycanDef = getModifierAmount(defAttr, LycanthropyManager.ARMOR_MODIFIER_ID);
        double lycanAtk = getModifierAmount(atkAttr, LycanthropyManager.ATTACK_MODIFIER_ID);

        double vanillaDef = Math.max(0.0, rawDef - lycanDef);
        double vanillaAtk = Math.max(0.0, rawAtk - lycanAtk);

        boolean changed = Math.abs(profile.baseMaxHealth - rawHp) > 0.0001
                || Math.abs(profile.baseDefense - vanillaDef) > 0.0001
                || Math.abs(profile.baseAttack - vanillaAtk) > 0.0001;
        profile.baseMaxHealth = rawHp;
        profile.baseDefense = vanillaDef;
        profile.baseAttack = vanillaAtk;
        profile.lycanFlatMaxHealth = lycanHp;
        profile.lycanFlatDefense = lycanDef;
        profile.lycanFlatAttack = lycanAtk;
        if (changed) {
            data.setDirty();
        }

        // Registrar snapshot base aislado y ejecutar todas las reglas en EntityStatsHandler
        EntityStatSheet sheet = EntityStatsHandler.getStats(player);
        sheet.recordBaseSnapshot(UnlimitedBridge.BASE_HP_SNAPSHOT, rawHp);
        sheet.recordBaseSnapshot(UnlimitedBridge.BASE_DEF_SNAPSHOT, vanillaDef);
        sheet.recordBaseSnapshot(UnlimitedBridge.BASE_ATK_SNAPSHOT, vanillaAtk);
        sheet = EntityStatsHandler.recalculate(player);

        // 2. Aplicar únicamente el delta sanitizado sobre los atributos vanilla/NeoForge
        double finalHp = sheet.get(UnlimitedBridge.STAT_MAX_HEALTH, profile.getFinalMaxHealth());
        double finalDef = sheet.get(UnlimitedBridge.STAT_DEFENSE, profile.getFinalDefense());
        double finalAtk = sheet.get(UnlimitedBridge.STAT_ATTACK, profile.getFinalAttack());

        applyDeltaModifier(player, Attributes.MAX_HEALTH, RPG_MAX_HEALTH_ID, finalHp - (rawHp + lycanHp), true);
        applyDeltaModifier(player, Attributes.ARMOR, RPG_DEFENSE_ID, finalDef - rawDef, false);
        applyDeltaModifier(player, Attributes.ATTACK_DAMAGE, RPG_ATTACK_ID, finalAtk - rawAtk, false);
        if (profile.diamondBonusRange > 0.0) {
            EntityStatsHandler.applyModifier(player, Attributes.ENTITY_INTERACTION_RANGE, RPG_DIAMOND_RANGE_ID,
                    Math.min(64.0, profile.diamondBonusRange), AttributeModifier.Operation.ADD_VALUE, false);
        }
        enforceAbsorptionCap(player, profile);

        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }

        syncToClient(player, profile, now);
        com.wereworld.enchantment.EnchantmentEffectsHandler.syncCombatIndicators(player);
    }

    private static double getModifierAmount(AttributeInstance attr, Identifier id) {
        if (attr == null) return 0.0;
        AttributeModifier mod = attr.getModifier(id);
        return mod != null ? mod.amount() : 0.0;
    }

    public static void enforceAbsorptionCap(ServerPlayer player, RpgStatsProfile profile) {
        if (player == null || profile == null) return;
        double maxAbsorbCap = VanillaSanitizer.nonNegative(profile.getMaxAbsorptionCap(), 60.0);
        EntityStatsHandler.removeModifier(player, Attributes.MAX_ABSORPTION, RPG_MAX_ABSORPTION_ID);
        AttributeInstance maxAbsAttr = player.getAttribute(Attributes.MAX_ABSORPTION);
        double rawMaxAbs = maxAbsAttr != null ? maxAbsAttr.getValue() : 0.0;
        applyDeltaModifier(player, Attributes.MAX_ABSORPTION, RPG_MAX_ABSORPTION_ID, maxAbsorbCap - rawMaxAbs, false);
        if (player.getAbsorptionAmount() > (float) maxAbsorbCap) {
            player.setAbsorptionAmount((float) maxAbsorbCap);
        }
    }

    private static void applyDeltaModifier(ServerPlayer player, Holder<Attribute> attr, Identifier id, double delta, boolean persistent) {
        double safeDelta = VanillaSanitizer.finite(delta, 0.0D);
        if (Math.abs(safeDelta) > 0.0001D) {
            EntityStatsHandler.applyModifier(player, attr, id, safeDelta, AttributeModifier.Operation.ADD_VALUE, persistent);
        }
    }

    public static void syncToClient(ServerPlayer player, RpgStatsProfile p, long now) {
        int flags = (p.hasApexPassive ? 1 : 0)
                | (p.hasSpiritMagic ? 2 : 0)
                | (p.hasImmovableWall ? 4 : 0)
                | (p.hasOkamiGod ? 8 : 0)
                | (p.isApexActive() ? 16 : 0)
                | (p.isSpiritMagicActive() ? 32 : 0)
                | (p.isImmovableWallActive() ? 64 : 0)
                | (p.isOkamiGodActive() ? 128 : 0)
                | (((p.activeSkillBranch + 1) & 0x7) << 8)
                | (p.creativeOverride ? 2048 : 0);
        int fortCd = (int) Math.max(0L, p.fortressCooldownUntil - now);
        int okamiCd = (int) Math.max(0L, p.okamiCooldownUntil - now);

        PacketDistributor.sendToPlayer(player, new SyncRpgStatsPayload(
                p.baseMaxHealth, p.baseDefense, p.baseAttack,
                p.getFinalMaxHealth(), p.getFinalDefense(), p.getFinalAttack(),
                p.getFinalResistance(), p.getFinalPiercing(),
                p.getFinalCritChance(), p.getFinalCritDamage(), p.getFinalCritResistance(),
                p.finalLuck, p.finalLifestealPct, p.finalDeepWoundsPct, p.finalDamageDealtPct,
                p.getFlatBonusMaxHealth(), p.getPctBonusMaxHealth(),
                p.getFlatBonusDefense(), p.getPctBonusDefense(),
                p.getFlatBonusAttack(), p.getPctBonusAttack(),
                p.getFlatBonusResistance(), p.getPctBonusResistance(),
                p.getFlatBonusPiercing(), p.getPctBonusPiercing(),
                p.getFlatBonusCritChance(), p.getPctBonusCritChance(),
                p.getFlatBonusCritDamage(), p.getPctBonusCritDamage(),
                p.predationSteps, p.mysticismSteps, p.duskSteps, p.okamiSteps,
                flags, fortCd, okamiCd,
                p.ironSetPieces, p.goldSetPieces, p.diamondSetPieces,
                p.netheriteSetPieces, p.wolfiteSetPieces, p.trueWolfiteSetPieces,
                p.luckySevenDropBonusPct, p.diamondBonusRange
        ));
        }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            ServerLevel sl = (ServerLevel) sp.level();
            RpgStatsProfile profile = getData(sl).getOrCreate(sp.getUUID());
            double savedHp = profile.lastSavedHealth;
            recalculateAndApply(sp);
            if (savedHp > 0.0D && sp.isAlive()) {
                float targetHp = (float) Math.min(sp.getMaxHealth(), savedHp);
                if (targetHp > sp.getHealth() || (savedHp < sp.getHealth() && savedHp > 0.5D)) {
                    sp.setHealth(Math.max(1.0F, targetHp));
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            recalculateAndApply(sp);
            RpgStatsSavedData data = getData((ServerLevel) sp.level());
            data.getOrCreate(sp.getUUID()).lastSavedHealth = sp.getMaxHealth();
            data.setDirty();
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            RpgStatsSavedData data = getData((ServerLevel) sp.level());
            RpgStatsProfile profile = data.getOrCreate(sp.getUUID());
            profile.lastSavedHealth = sp.isAlive() ? sp.getHealth() : -1.0D;
            data.setDirty();
            EntityStatsHandler.clearEntity(sp);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangeGameMode(PlayerEvent.PlayerChangeGameModeEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            if (event.getNewGameMode() != GameType.CREATIVE
                    && sp.getPersistentData().getBooleanOr("wereworld_creative_stats_active", false)) {
                sp.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                        "§e[Override Creativo Activo] §7Tus stats siguen fijadas manualmente para pruebas (desactívalo en Creativo)."));
            }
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
    public static void onMobEffectAdded(MobEffectEvent.Added event) {
        if (event.getEntity() instanceof ServerPlayer sp && event.getEffectInstance().is(MobEffects.ABSORPTION)) {
            enforceAbsorptionCap(sp, getProfile(sp));
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        ServerLevel sl = (ServerLevel) sp.level();
        RpgStatsSavedData data = getData(sl);
        RpgStatsProfile p = data.getOrCreate(sp.getUUID());
        long now = getWorldNow(sl);

        if (sp.tickCount % 20 == 0 && sp.isAlive()) {
            double curHp = sp.getHealth();
            if (Math.abs(curHp - p.lastSavedHealth) > 0.25D) {
                p.lastSavedHealth = curHp;
                data.setDirty();
            }
        }

        // 1. Gestión de Mura Inamovible / Fortaleza
        if (p.isImmovableWallActive()) {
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
        } else if (sp.hasEffect(ModMobEffects.FORTRESS)) {
            sp.removeEffect(ModMobEffects.FORTRESS);
            p.fortressDefenseStacks = 0;
        }

        // 2. Gestión de Ōkami no kami + curación diferida del excedente de robo de vida
        if (p.isOkamiGodActive()) {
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
        } else if (sp.hasEffect(ModMobEffects.OKAMI_NO_KAMI)) {
            sp.removeEffect(ModMobEffects.OKAMI_NO_KAMI);
        }

        // 3. Magia Licántropa: consumir 1 Botella de XP cada 2s (40 ticks) en batalla y acumular 5x XP en enemigo cercano
        if (p.isSpiritMagicActive() && sp.hasEffect(ModMobEffects.LYCANTHROPIC_MAGIC)) {
            if (sp.tickCount % 40 == 0) {
                consumeXpBottleInBattle(sp, sl, p);
                }
            } else if (!sp.hasEffect(ModMobEffects.LYCANTHROPIC_MAGIC)
                && (p.spiritMagicXpCounter > 0 || p.spiritMagicResistance > 0 || p.spiritMagicDefense > 0)) {
            p.spiritMagicXpCounter = 0;
            p.spiritMagicResistance = 0.0;
            p.spiritMagicDefense = 0.0;
            }

        // 4. Recálculo periódico cada 20 ticks y tope estricto de absorción global
        if (sp.tickCount % 20 == 0) {
            recalculateAndApply(sp);
        } else {
            double maxAbsCap = p.getMaxAbsorptionCap();
            if (sp.getAbsorptionAmount() > (float) maxAbsCap + 0.001F || sp.getMaxAbsorption() > (float) maxAbsCap + 0.01F) {
                enforceAbsorptionCap(sp, p);
            }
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
        if (!p.isSpiritMagicActive() || !sp.hasEffect(ModMobEffects.LYCANTHROPIC_MAGIC) || xpAmount <= 0) {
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
