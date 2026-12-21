package com.wereworld.rpg;

import java.util.List;

import com.wereworld.WereWorld;
import com.wereworld.entity.AlphaWerewolfEntity;
import com.wereworld.entity.NyxarBossEntity;
import com.wereworld.entity.WerewolfEntity;
import com.wereworld.event.RedMoonManager;
import com.wereworld.registry.ModMobEffects;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * Pasivas de Combate de Licántropos y Jefe Final:
 * 1. Hijo de la Luna (son_of_moon): cura 2.5 HP/3s con Batalla Sangrienta + 20%
 * Resistencia por renovación.
 * 2. Colmillo Afilado (sharp_fang): +8% Prob. Crítico cada 2s bajo 100% HP
 * (máx. 80%), luego +30% Daño Crítico por golpe (máx. 300%).
 * 3. Manada (pack - garantizada en Alfas): +8% todas las stats por licántropo
 * en 100m (máx. 40%) + 0.2% robo de vida por licántropo adicional.
 * 4. Fuerza de la Naturaleza (force_of_nature): +10% Vida Máx. por entidad en
 * 30m + 35% de su Vida Máx. como daño extra.
 * 5. Plata Maldita (cursed_silver - Nyxar): +1000% stats y +500% botín en Luna
 * Roja; escala por muertes de licántropos en el calabozo;
 * +40% daño y 30% curación contra no-licántropos; +80% Prob./Daño Crítico
 * contra licántropos.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class WerewolfPassiveHandler {

    public static final String TAG_PASSIVE = "wereworld_passive";
    public static final String TAG_BB_RENEWALS = "wereworld_bloody_battle_renewals";
    public static final String TAG_SHARP_CRIT_CHANCE = "wereworld_sharp_crit_chance";
    public static final String TAG_SHARP_CRIT_DMG = "wereworld_sharp_crit_dmg";
    public static final String TAG_DUNGEON_WW_KILLS = "wereworld_dungeon_ww_kills";

    public static final String PASSIVE_SON_OF_MOON = "son_of_moon";
    public static final String PASSIVE_SHARP_FANG = "sharp_fang";
    public static final String PASSIVE_PACK = "pack";
    public static final String PASSIVE_FORCE_OF_NATURE = "force_of_nature";
    public static final String PASSIVE_CURSED_SILVER = "cursed_silver";

    private static final int BLOODY_BATTLE_TICKS = 600; // 30 segundos

    private static final Identifier PACK_BUFF_ID = Identifier.fromNamespaceAndPath(WereWorld.MODID,
            "passive_pack_buff");
    private static final Identifier NATURE_HP_ID = Identifier.fromNamespaceAndPath(WereWorld.MODID,
            "passive_nature_hp");
    private static final Identifier NYXAR_RED_MOON_ID = Identifier.fromNamespaceAndPath(WereWorld.MODID,
            "nyxar_red_moon_buff");
    private static final Identifier NYXAR_DUNGEON_ID = Identifier.fromNamespaceAndPath(WereWorld.MODID,
            "nyxar_dungeon_buff");

    public static boolean isWerewolfOrTransformed(LivingEntity entity) {
        if (entity instanceof WerewolfEntity)
            return true;
        return entity instanceof Player p && p.getPersistentData().getBooleanOr("wereworld_transformed", false);
    }

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof WerewolfEntity ww)) {
            return;
        }
        var data = ww.getPersistentData();
        String passive = data.getStringOr(TAG_PASSIVE, "");
        if (passive.isEmpty()) {
            if (ww instanceof NyxarBossEntity) {
                passive = PASSIVE_CURSED_SILVER;
            } else if (ww instanceof AlphaWerewolfEntity) {
                passive = PASSIVE_PACK;
            } else {
                String[] normalPool = { PASSIVE_SON_OF_MOON, PASSIVE_SHARP_FANG, PASSIVE_FORCE_OF_NATURE };
                passive = normalPool[ww.getRandom().nextInt(normalPool.length)];
            }
            data.putString(TAG_PASSIVE, passive);
        }

        // Mostrar indicador visual de su pasiva encima del licántropo
        if (!ww.hasCustomName()) {
            ww.setCustomName(
                    net.minecraft.network.chat.Component.translatable("entity.wereworld.passive_tag." + passive));
            ww.setCustomNameVisible(true);
        }

        // Calcular pasivas de área una sola vez al generarse (y reaplicar desde NBT al recargar chunk)
        if (ww.level() instanceof ServerLevel sl) {
            if (PASSIVE_PACK.equals(passive)) {
                double pct;
                if (data.contains("wereworld_passive_pack_pct")) {
                    pct = data.getDoubleOr("wereworld_passive_pack_pct", 0.0);
                } else {
                    int count = sl.getEntitiesOfClass(WerewolfEntity.class, ww.getBoundingBox().inflate(100.0),
                            other -> other != ww && other.isAlive()).size();
                    pct = Math.min(40.0, count * 8.0) / 100.0;
                    data.putDouble("wereworld_passive_pack_pct", pct);
                }
                setModifier(ww.getAttribute(Attributes.MAX_HEALTH), PACK_BUFF_ID, pct, true, ww);
                setModifier(ww.getAttribute(Attributes.ATTACK_DAMAGE), PACK_BUFF_ID, pct, false, ww);
                setModifier(ww.getAttribute(Attributes.ARMOR), PACK_BUFF_ID, pct, false, ww);
            } else if (PASSIVE_FORCE_OF_NATURE.equals(passive)) {
                double pct;
                if (data.contains("wereworld_passive_nature_pct")) {
                    pct = data.getDoubleOr("wereworld_passive_nature_pct", 0.0);
                } else {
                    int entities = sl.getEntitiesOfClass(LivingEntity.class, ww.getBoundingBox().inflate(30.0),
                            e -> e != ww && e.isAlive()).size();
                    pct = Math.min(80.0, entities * 10.0) / 100.0;
                    data.putDouble("wereworld_passive_nature_pct", pct);
                }
                setModifier(ww.getAttribute(Attributes.MAX_HEALTH), NATURE_HP_ID, pct, true, ww);
            }
        }
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (event.getEntity().level().isClientSide() || !(event.getEntity() instanceof LivingEntity living)) {
            return;
        }

        // Limpiar contador de renovaciones si Batalla Sangrienta expiró (cada 20 ticks
        // para evitar consultar NBT cada tick)
        if (living.tickCount % 20 == 0 && !living.hasEffect(ModMobEffects.BLOODY_BATTLE)
                && living.getPersistentData().contains(TAG_BB_RENEWALS)) {
            living.getPersistentData().remove(TAG_BB_RENEWALS);
        }

        if (!(living instanceof WerewolfEntity ww) || !ww.isAlive() || !(ww.level() instanceof ServerLevel sl)
                || com.wereworld.performance.MobPerformanceManager.isHibernated(ww)) {
            return;
        }

        String passive = ww.getPersistentData().getStringOr(TAG_PASSIVE, "");
        int staggeredTick = ww.tickCount + ww.getId();

        switch (passive) {
            case PASSIVE_SON_OF_MOON -> {
                // Cura 2.5 de vida cada 3 segundos (60 ticks) mientras Batalla Sangrienta esté
                // activa
                if (staggeredTick % 60 == 0 && ww.hasEffect(ModMobEffects.BLOODY_BATTLE)) {
                    ww.heal(2.5F);
                    sl.sendParticles(ParticleTypes.HEART, ww.getX(), ww.getY() + 1.5, ww.getZ(), 2, 0.3, 0.3, 0.3,
                            0.02);
                }
            }
            case PASSIVE_SHARP_FANG -> {
                // +8% Prob. Crítico cada 2 segundos (40 ticks) hasta 80% cuando HP < 100%
                if (staggeredTick % 40 == 0 && ww.getHealth() < ww.getMaxHealth()) {
                    int curCrit = ww.getPersistentData().getIntOr(TAG_SHARP_CRIT_CHANCE, 0);
                    if (curCrit < 80) {
                        ww.getPersistentData().putInt(TAG_SHARP_CRIT_CHANCE, Math.min(80, curCrit + 8));
                    }
                }
            }
            case PASSIVE_CURSED_SILVER -> {
                // Nyxar: +1000% stats si Luna Roja activa + escalado por licántropos muertos en
                // dungeon
                if (staggeredTick % 40 == 0) {
                    double redMoonMult = RedMoonManager.isRedMoonActive(sl) ? 10.0 : 0.0; // +1000%
                    setModifier(ww.getAttribute(Attributes.MAX_HEALTH), NYXAR_RED_MOON_ID, redMoonMult, true, ww);
                    setModifier(ww.getAttribute(Attributes.ATTACK_DAMAGE), NYXAR_RED_MOON_ID, redMoonMult, false, ww);
                    setModifier(ww.getAttribute(Attributes.ARMOR), NYXAR_RED_MOON_ID, redMoonMult, false, ww);

                    int kills = ww.getPersistentData().getIntOr(TAG_DUNGEON_WW_KILLS, 0);
                    if (kills > 0) {
                        setModifier(ww.getAttribute(Attributes.MAX_HEALTH), NYXAR_DUNGEON_ID, kills * 0.30, true, ww);
                        setModifier(ww.getAttribute(Attributes.ATTACK_DAMAGE), NYXAR_DUNGEON_ID, kills * 0.15, false,
                                ww);
                        setModifier(ww.getAttribute(Attributes.ARMOR), NYXAR_DUNGEON_ID, Math.max(-0.95, -kills * 0.20),
                                false, ww);
                    }
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onLivingDamagePre(LivingDamageEvent.Pre event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide())
            return;

        float damage = event.getNewDamage();
        if (damage <= 0.0F)
            return;

        Entity rawAttacker = event.getSource().getEntity();
        if (rawAttacker instanceof WerewolfEntity attacker) {
            String passive = attacker.getPersistentData().getStringOr(TAG_PASSIVE, "");

            // Pasiva 2: Colmillo Afilado (crítico por acumulación)
            if (PASSIVE_SHARP_FANG.equals(passive)) {
                int critChance = attacker.getPersistentData().getIntOr(TAG_SHARP_CRIT_CHANCE, 0);
                int critDmg = attacker.getPersistentData().getIntOr(TAG_SHARP_CRIT_DMG, 50);
                if (critChance > 0 && attacker.getRandom().nextInt(100) < critChance) {
                    damage *= (1.0F + (critDmg / 100.0F));
                }
            }

            // Pasiva 4: Fuerza de la Naturaleza (el daño ya NO escala con su Ataque, sino
            // únicamente con su Vida Máxima)
            if (PASSIVE_FORCE_OF_NATURE.equals(passive)) {
                damage = Math.min(18.0F, attacker.getMaxHealth() * 0.14F);
            }

            // Pasiva Boss: Plata Maldita (Nyxar)
            if (PASSIVE_CURSED_SILVER.equals(passive)) {
                if (!isWerewolfOrTransformed(victim)) {
                    // Contra no-licántropos: +40% de daño adicional
                    damage *= 1.40F;
                } else {
                    // Contra licántropos / jugadores transformados: +80% Prob. Crítico y +80% Daño
                    // Crítico
                    if (attacker.getRandom().nextDouble() < 0.80) {
                        damage *= 1.80F;
                    }
                }
            }
        }

        // Pasiva 1: Hijo de la Luna (+20% Resistencia por cada renovación de Batalla
        // Sangrienta)
        if (victim instanceof WerewolfEntity wwVictim
                && !wwVictim.getPersistentData().getBooleanOr(com.wereworld.lycanthropy.FangStormManager.TAG_IGNORE_PASSIVE_DR, false)) {
            String victimPassive = wwVictim.getPersistentData().getStringOr(TAG_PASSIVE, "");
            if (PASSIVE_SON_OF_MOON.equals(victimPassive) && wwVictim.hasEffect(ModMobEffects.BLOODY_BATTLE)) {
                int renewals = wwVictim.getPersistentData().getIntOr(TAG_BB_RENEWALS, 0);
                if (renewals > 0) {
                    double resistance = Math.min(90.0, renewals * 20.0);
                    damage *= (float) (1.0 - resistance / 100.0);
                }
            }
        }

        event.setNewDamage(Math.max(0.0F, damage));
    }

    @SubscribeEvent
    public static void onLivingDamagePost(LivingDamageEvent.Post event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide())
            return;

        Entity attackerEnt = event.getSource().getEntity();
        float finalDmg = event.getInflictedDamage();

        // 1. Batalla Sangrienta: aplicar / renovar 30s al recibir daño de otra entidad
        if (attackerEnt instanceof LivingEntity && finalDmg > 0.0F) {
            if (victim.hasEffect(ModMobEffects.BLOODY_BATTLE)) {
                int renewals = victim.getPersistentData().getIntOr(TAG_BB_RENEWALS, 0) + 1;
                victim.getPersistentData().putInt(TAG_BB_RENEWALS, renewals);
            } else {
                victim.getPersistentData().putInt(TAG_BB_RENEWALS, 0);
            }
            victim.addEffect(
                    new MobEffectInstance(ModMobEffects.BLOODY_BATTLE, BLOODY_BATTLE_TICKS, 0, false, true, true));
        }

        // 2. Pasiva 2 (Colmillo Afilado): al llegar a 80% prob. crítico, cada golpe
        // recibido da +30% daño crítico (máx 300%)
        if (victim instanceof WerewolfEntity wwVictim
                && PASSIVE_SHARP_FANG.equals(wwVictim.getPersistentData().getStringOr(TAG_PASSIVE, ""))
                && wwVictim.getPersistentData().getIntOr(TAG_SHARP_CRIT_CHANCE, 0) >= 80) {
            int curDmg = wwVictim.getPersistentData().getIntOr(TAG_SHARP_CRIT_DMG, 0);
            if (curDmg < 300) {
                wwVictim.getPersistentData().putInt(TAG_SHARP_CRIT_DMG, Math.min(300, curDmg + 30));
            }
        }

        // 3. Robo de vida de Manada (0.2% por licántropo adicional sobre 5, sin límite)
        // & curación de Nyxar
        if (attackerEnt instanceof WerewolfEntity wwAttacker && finalDmg > 0.0F
                && wwAttacker.level() instanceof ServerLevel sl) {
            String passive = wwAttacker.getPersistentData().getStringOr(TAG_PASSIVE, "");
            if (PASSIVE_PACK.equals(passive)) {
                int count = sl.getEntitiesOfClass(WerewolfEntity.class, wwAttacker.getBoundingBox().inflate(100.0),
                        other -> other != wwAttacker && other.isAlive()).size();
                if (count > 5) {
                    float lifesteal = (count - 5) * 0.002F;
                    wwAttacker.heal(finalDmg * lifesteal);
                }
            } else if (PASSIVE_CURSED_SILVER.equals(passive) && !isWerewolfOrTransformed(victim)) {
                // Nyxar se cura 30% del daño final contra no-licántropos
                wwAttacker.heal(finalDmg * 0.30F);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide())
            return;
        // Por cada licántropo eliminado en el calabozo cercano a Nyxar:
        // Nyxar gana +30% Vida Máxima, -20% Defensa y +15% Ataque
        if (event.getEntity() instanceof WerewolfEntity deadWw
                && !(deadWw instanceof NyxarBossEntity)
                && deadWw.level() instanceof ServerLevel sl) {
            List<NyxarBossEntity> bosses = sl.getEntitiesOfClass(
                    NyxarBossEntity.class, deadWw.getBoundingBox().inflate(96.0), LivingEntity::isAlive);
            for (NyxarBossEntity boss : bosses) {
                int kills = boss.getPersistentData().getIntOr(TAG_DUNGEON_WW_KILLS, 0) + 1;
                boss.getPersistentData().putInt(TAG_DUNGEON_WW_KILLS, kills);
            }
        }
    }

    private static void setModifier(AttributeInstance attr, Identifier id, double amount, boolean scaleHp,
            WerewolfEntity ww) {
        if (attr == null)
            return;
        float prevMax = ww.getMaxHealth();
        if (attr.hasModifier(id)) {
            var existing = attr.getModifier(id);
            if (existing != null && Math.abs(existing.amount() - amount) < 0.0001) {
                return;
            }
            attr.removeModifier(id);
        }
        if (Math.abs(amount) > 0.0001) {
            attr.addTransientModifier(
                    new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
        if (scaleHp) {
            float newMax = ww.getMaxHealth();
            if (newMax > prevMax) {
                ww.heal(newMax - prevMax);
            } else if (ww.getHealth() > newMax) {
                ww.setHealth(newMax);
            }
        }
    }
}
