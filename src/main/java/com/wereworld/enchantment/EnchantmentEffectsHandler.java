package com.wereworld.enchantment;

import com.wereworld.WereWorld;
import com.wereworld.rpg.RpgStatsManager;
import com.wereworld.rpg.RpgStatsProfile;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manejador de los 5 encantamientos especiales de WereWorld:
 * 1. Arrebatar (Snatch I-III)
 * 2. Abrumar (Overwhelm)
 * 3. Venganza (Vengeance I-IV)
 * 4. Mano Benévola (Benevolent Hand)
 * 5. Aguante (Endurance I-III)
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class EnchantmentEffectsHandler {

    private static final Identifier SNATCH_MOB_HP = Identifier.fromNamespaceAndPath(WereWorld.MODID, "snatch_debuff_hp");
    private static final Identifier SNATCH_MOB_ATK = Identifier.fromNamespaceAndPath(WereWorld.MODID, "snatch_debuff_atk");
    private static final Identifier SNATCH_MOB_ARM = Identifier.fromNamespaceAndPath(WereWorld.MODID, "snatch_debuff_arm");

    public record SnatchEntry(UUID targetId, double hp, double atk, double arm, long expiresAt) {}

    private static final Map<UUID, SnatchEntry> ACTIVE_SNATCHES = new ConcurrentHashMap<>();

    // =========================================================================
    // TICK: Aguante (+30/60/90% durabilidad) & Abrumar (Preparación tras >10s)
    // =========================================================================
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        ServerLevel sl = (ServerLevel) sp.level();
        long now = sl.getGameTime();

        // 1. Aguante I-III: escalar MAX_DAMAGE en inventario, equipo y accesorios RPG (+30%/+60%/+90%)
        if (sp.tickCount % 20 == 0) {
            for (int i = 0; i < sp.getInventory().getContainerSize(); i++) {
                applyEndurance(sl, sp.getInventory().getItem(i));
            }
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                applyEndurance(sl, sp.getItemBySlot(slot));
            }
            var gearData = com.wereworld.rpg.RpgGearManager.getData(sl);
            boolean gearChanged = false;
            for (ItemStack accStack : gearData.getSlots(sp.getUUID())) {
                if (applyEndurance(sl, accStack)) {
                    gearChanged = true;
                }
            }
            if (gearChanged) {
                gearData.setDirty();
            }
        }

        // 2. Abrumar: si pasa >10s (200 ticks) sin recibir ni infligir daño con el arma equipada
        var pd = sp.getPersistentData();
        int overwhelmLvl = ModEnchantments.getLevel(sl, sp.getMainHandItem(), ModEnchantments.OVERWHELM);
        if (overwhelmLvl > 0) {
            long lastCombat = pd.getLongOr("wereworld_last_combat_tick", 0L);
            if (lastCombat == 0L) {
                pd.putLong("wereworld_last_combat_tick", now);
            } else if (now - lastCombat > 200L && !pd.getBooleanOr("wereworld_overwhelm_prep", false)) {
                pd.putBoolean("wereworld_overwhelm_prep", true);
                sl.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, sp.getX(), sp.getY() + 1.2, sp.getZ(), 16, 0.5, 0.6, 0.5, 0.04);
                com.wereworld.network.StatusAlertPayload.send(sp, "overwhelm_prep", "✦ Abrumar: Preparación (100% Perf.)", 0xFACC15, 4500);
                sp.sendSystemMessage(Component.translatable("message.wereworld.overwhelm_ready"), true);
            }
        }

        // 3. Arrebatar: expiración a los 15s
        SnatchEntry entry = ACTIVE_SNATCHES.get(sp.getUUID());
        if (entry != null && now >= entry.expiresAt()) {
            ACTIVE_SNATCHES.remove(sp.getUUID());
            RpgStatsManager.recalculateAndApply(sp);
        }

        // 4. Sincronizar indicadores solo cuando cambien los valores (cero tráfico en reposo)
        if (sp.tickCount % 10 == 0) {
            syncCombatIndicators(sp);
        }
    }

    public static void syncCombatIndicators(ServerPlayer sp) {
        if (!(sp.level() instanceof ServerLevel sl)) return;
        long now = sl.getGameTime();
        var pd = sp.getPersistentData();
        double vPts = pd.getDoubleOr("wereworld_vengeance_pts", 0.0);
        boolean prep = pd.getBooleanOr("wereworld_overwhelm_prep", false);
        long lockUntil = pd.getLongOr("wereworld_pierce_lock_until", 0L);
        int lockSecs = lockUntil > now ? (int) Math.ceil((lockUntil - now) / 20.0) : 0;
        SnatchEntry snatch = ACTIVE_SNATCHES.get(sp.getUUID());
        int snatchSecs = (snatch != null && snatch.expiresAt() > now) ? (int) Math.ceil((snatch.expiresAt() - now) / 20.0) : 0;

        var foodBuff = com.wereworld.nutrition.FoodStatBuffManager.getActiveBuff(sp);
        String fbLabel = foodBuff != null ? foodBuff.label() : "";
        int fbColor = foodBuff != null ? foodBuff.colorRgb() : 0x22C55E;
        int fbSecs = foodBuff != null ? (int) Math.ceil((foodBuff.expiresAtTick() - now) / 20.0) : 0;

        var profile = RpgStatsManager.getProfile(sp);
        double dwPct = profile.finalDeepWoundsPct;
        double ddPct = profile.finalDamageDealtPct;

        int packed = (int) Math.round(vPts) ^ (prep ? 1 << 20 : 0) ^ (lockSecs << 10) ^ (snatchSecs << 22)
                ^ (fbSecs << 4) ^ fbLabel.hashCode() ^ ((int) Math.round(dwPct) << 14) ^ ((int) Math.round(ddPct) << 24);
        if (pd.getIntOr("wereworld_last_ind_hash", Integer.MIN_VALUE) != packed) {
            pd.putInt("wereworld_last_ind_hash", packed);
            com.wereworld.network.SyncCombatIndicatorsPayload.send(sp, vPts, prep, lockSecs, snatchSecs, fbLabel, fbColor, fbSecs, dwPct, ddPct);
        }
    }

    private static boolean applyEndurance(ServerLevel sl, ItemStack stack) {
        if (stack.isEmpty() || !stack.isDamageableItem()) return false;
        int lvl = ModEnchantments.getLevel(sl, stack, ModEnchantments.ENDURANCE);
        if (lvl <= 0) return false;

        int baseMax = stack.getItem().getDefaultInstance().getMaxDamage();
        if (baseMax <= 0) return false;
        int targetMax = (int) Math.round(baseMax * (1.0 + 0.30 * lvl));
        int currentMax = stack.getOrDefault(DataComponents.MAX_DAMAGE, baseMax);
        if (currentMax != targetMax) {
            stack.set(DataComponents.MAX_DAMAGE, targetMax);
            return true;
        }
        return false;
    }

    @SubscribeEvent
    public static void onAccessoryAnvilUpdate(net.neoforged.neoforge.event.AnvilUpdateEvent event) {
        if (!(event.getLeft().getItem() instanceof com.wereworld.item.RpgAccessoryItem)) return;
        ItemStack right = event.getRight();
        if (right.isEmpty()) return;

        var stored = right.get(DataComponents.STORED_ENCHANTMENTS);
        var direct = right.get(DataComponents.ENCHANTMENTS);
        if (hasForbiddenVanillaEnchant(stored) || hasForbiddenVanillaEnchant(direct)) {
            event.setCanceled(true);
        }
    }

    private static boolean hasForbiddenVanillaEnchant(net.minecraft.world.item.enchantment.ItemEnchantments enchantments) {
        if (enchantments == null || enchantments.isEmpty()) return false;
        for (var entry : enchantments.entrySet()) {
            var holder = entry.getKey();
            if (holder.is(Enchantments.UNBREAKING) || holder.is(Enchantments.MENDING)) {
                return true;
            }
        }
        return false;
    }

    // =========================================================================
    // STATS RPG: Arrebatar + Mano Benévola + Bloqueo de Perforación (Abrumar)
    // =========================================================================
    public static void applyRpgStatHooks(ServerPlayer sp, RpgStatsProfile profile, AttributeInstance luckAttr) {
        ServerLevel sl = (ServerLevel) sp.level();
        long now = sl.getGameTime();

        // 1. Arrebatar: suma temporal de stats robadas
        SnatchEntry snatch = ACTIVE_SNATCHES.get(sp.getUUID());
        if (snatch != null && now < snatch.expiresAt()) {
            profile.gearFlatMaxHealth += snatch.hp();
            profile.gearFlatAttack += snatch.atk();
            profile.gearFlatDefense += snatch.arm();
        }

        // 2. Mano Benévola: +2 Suerte por pieza (armadura o accesorio); +80% Suerte final si set completo del mismo material
        int armorBhPieces = 0;
        String firstArmorAsset = null;
        boolean sameArmorMaterial = true;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack armor = sp.getItemBySlot(slot);
            if (armor.isEmpty()) {
                sameArmorMaterial = false;
                continue;
            }
            int lvl = ModEnchantments.getLevel(sl, armor, ModEnchantments.BENEVOLENT_HAND);
            if (lvl > 0) {
                armorBhPieces++;
                var eq = armor.get(DataComponents.EQUIPPABLE);
                String assetKey = (eq != null && eq.assetId().isPresent())
                        ? eq.assetId().get().identifier().toString()
                        : armor.getItem().toString();
                if (firstArmorAsset == null) firstArmorAsset = assetKey;
                else if (!firstArmorAsset.equals(assetKey)) sameArmorMaterial = false;
            } else {
                sameArmorMaterial = false;
            }
        }

        int accBhPieces = 0;
        com.wereworld.item.RpgAccessoryItem.Tier firstAccTier = null;
        boolean sameAccTier = true;
        for (ItemStack accStack : com.wereworld.rpg.RpgGearManager.getData(sl).getSlots(sp.getUUID())) {
            if (accStack.isEmpty() || !(accStack.getItem() instanceof com.wereworld.item.RpgAccessoryItem acc)) {
                sameAccTier = false;
                continue;
            }
            if (ModEnchantments.getLevel(sl, accStack, ModEnchantments.BENEVOLENT_HAND) > 0) {
                accBhPieces++;
                if (firstAccTier == null) firstAccTier = acc.getTier();
                else if (firstAccTier != acc.getTier()) sameAccTier = false;
            } else {
                sameAccTier = false;
            }
        }

        int totalBhPieces = armorBhPieces + accBhPieces;
        if (totalBhPieces > 0) {
            double flatLuck = totalBhPieces * 2.0;
            double totalLuck = (luckAttr != null ? luckAttr.getValue() : 0.0) + flatLuck;
            if ((sameArmorMaterial && armorBhPieces == 4) || (sameAccTier && accBhPieces == 6)) {
                totalLuck *= (1.0 + 0.20 * 4); // +80% Suerte final
            }
            profile.finalLuck = totalLuck;
        }
    }

    public static boolean isPiercingLocked(ServerPlayer sp) {
        long now = ((ServerLevel) sp.level()).getGameTime();
        return sp.getPersistentData().getLongOr("wereworld_pierce_lock_until", 0L) > now;
    }

    public static boolean hasOverwhelmPrep(ServerPlayer sp) {
        return sp.getPersistentData().getBooleanOr("wereworld_overwhelm_prep", false);
    }

    // =========================================================================
    // COMBATE ENTRADA: Venganza (500 pts) + Abrumar (Preparación)
    // =========================================================================
    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        ServerLevel sl = (ServerLevel) event.getEntity().level();
        long now = sl.getGameTime();

        if (event.getEntity() instanceof ServerPlayer spVictim) {
            spVictim.getPersistentData().putLong("wereworld_last_combat_tick", now);
        }

        // Tiro Certero (Arcos): crítico basado en stats del jugador antes del cálculo final
        if (event.getSource().getDirectEntity() instanceof net.minecraft.world.entity.projectile.arrow.AbstractArrow arrow
                && arrow.getPersistentData().getBooleanOr("wereworld_true_shot", false)
                && arrow.getOwner() instanceof ServerPlayer spShooter) {
            var profile = RpgStatsManager.getProfile(spShooter);
            double critChance = profile.getFinalCritChance();
            double critDmgPct = profile.getFinalCritDamage();
            if (profile.hasApexPassive) {
                double missingPct = Math.max(0.0, (1.0 - (spShooter.getHealth() / Math.max(1.0F, spShooter.getMaxHealth()))) * 100.0);
                double steps = missingPct / 1.5;
                critChance = Math.min(100.0, critChance + steps * 2.5);
                critDmgPct += steps * 3.0;
            }
            if (critChance > 0.0 && spShooter.getRandom().nextDouble() * 100.0 < critChance) {
                double extraPct = (critDmgPct >= 100.0) ? (critDmgPct - 100.0) : (critDmgPct * 0.20);
                double critMult = 1.0 + (critDmgPct / 100.0);
                float boosted = event.getAmount() * (float) ((1.0 + extraPct / 100.0) * critMult);
                event.setAmount(boosted);
                com.wereworld.rpg.RpgCombatHandler.markPendingCrit(spShooter.getUUID());
                LivingEntity victim = event.getEntity();
                sl.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT,
                        victim.getX(), victim.getY() + victim.getBbHeight() * 0.6, victim.getZ(), 16, 0.3, 0.4, 0.3, 0.12);
                sl.playSound(null, spShooter.blockPosition(), net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_CRIT,
                        net.minecraft.sounds.SoundSource.PLAYERS, 0.9F, 1.05F);
                com.wereworld.network.StatusAlertPayload.send(spShooter, "true_shot",
                        "✦ Tiro Certero Crítico (+" + Math.round(extraPct) + "%)", 0xFACC15, 2500);
            }
        }

        if (event.getSource().getEntity() instanceof ServerPlayer spAttacker) {
            var pd = spAttacker.getPersistentData();
            pd.putLong("wereworld_last_combat_tick", now);

            // Venganza: si alcanzó 500 pts, añade +500 al siguiente ataque (sin Robo de Vida)
            double vPts = pd.getDoubleOr("wereworld_vengeance_pts", 0.0);
            if (vPts >= 500.0) {
                pd.putDouble("wereworld_vengeance_pts", 0.0);
                pd.putDouble("wereworld_no_lifesteal_bonus", 500.0);
                event.setAmount(event.getAmount() + 500.0F);
                sl.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME, spAttacker.getX(), spAttacker.getY() + 1.0, spAttacker.getZ(), 24, 0.6, 0.5, 0.6, 0.08);
                com.wereworld.network.StatusAlertPayload.send(spAttacker, "vengeance", "✦ ¡Venganza Liberada! (+500 Daño)", 0xEA580C, 3000);
                spAttacker.sendSystemMessage(Component.translatable("message.wereworld.vengeance_unleashed"), true);
                syncCombatIndicators(spAttacker);
            }
        }
    }

    // =========================================================================
    // COMBATE POST: Arrebatar, Abrumar (Ejecución / Castigo) y Acumulación Venganza
    // =========================================================================
    @SubscribeEvent
    public static void onLivingDamagePost(LivingDamageEvent.Post event) {
        if (event.getEntity().level().isClientSide()) return;
        ServerLevel sl = (ServerLevel) event.getEntity().level();
        long now = sl.getGameTime();
        float dealt = event.getInflictedDamage();

        // 1. Venganza: acumular % del daño recibido hasta 500 pts
        if (event.getEntity() instanceof ServerPlayer spVictim && dealt > 0.0F) {
            int maxLvl = 0;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                maxLvl = Math.max(maxLvl, ModEnchantments.getLevel(sl, spVictim.getItemBySlot(slot), ModEnchantments.VENGEANCE));
            }
            for (ItemStack accStack : com.wereworld.rpg.RpgGearManager.getData(sl).getSlots(spVictim.getUUID())) {
                maxLvl = Math.max(maxLvl, ModEnchantments.getLevel(sl, accStack, ModEnchantments.VENGEANCE));
            }
            if (maxLvl > 0) {
                double pct = switch (maxLvl) {
                    case 1 -> 0.025;
                    case 2 -> 0.030;
                    case 3 -> 0.035;
                    default -> 0.045;
                };
                var pd = spVictim.getPersistentData();
                double cur = pd.getDoubleOr("wereworld_vengeance_pts", 0.0);
                double next = Math.min(500.0, cur + dealt * pct);
                pd.putDouble("wereworld_vengeance_pts", next);
                if (next >= 500.0 && cur < 500.0) {
                    sl.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT, spVictim.getX(), spVictim.getY() + 1.0, spVictim.getZ(), 20, 0.5, 0.6, 0.5, 0.1);
                    com.wereworld.network.StatusAlertPayload.send(spVictim, "vengeance", "✦ Venganza Cargada: +500 Daño", 0xF97316, 4000);
                    spVictim.sendSystemMessage(Component.translatable("message.wereworld.vengeance_full"), true);
                }
                syncCombatIndicators(spVictim);
            }
        }

        // 2. Atacante con Arrebatar o Abrumar
        if (event.getSource().getEntity() instanceof ServerPlayer spAttacker) {
            ItemStack weapon = spAttacker.getMainHandItem();
            LivingEntity victim = event.getEntity();

            // Arrebatar I-III
            int snatchLvl = ModEnchantments.getLevel(sl, weapon, ModEnchantments.SNATCH);
            if (snatchLvl > 0 && victim.isAlive() && !(victim instanceof ServerPlayer)) {
                double pct = switch (snatchLvl) {
                    case 1 -> 0.08;
                    case 2 -> 0.15;
                    default -> 0.24;
                };
                double stolenHp = victim.getMaxHealth() * pct;
                double stolenAtk = victim.getAttribute(Attributes.ATTACK_DAMAGE) != null ? victim.getAttributeValue(Attributes.ATTACK_DAMAGE) * pct : 0.0;
                double stolenArm = victim.getAttribute(Attributes.ARMOR) != null ? victim.getAttributeValue(Attributes.ARMOR) * pct : 0.0;

                applySnatchDebuff(victim, SNATCH_MOB_HP, -pct);
                applySnatchDebuff(victim, SNATCH_MOB_ATK, -pct);
                applySnatchDebuff(victim, SNATCH_MOB_ARM, -pct);

                ACTIVE_SNATCHES.put(spAttacker.getUUID(), new SnatchEntry(victim.getUUID(), stolenHp, stolenAtk, stolenArm, now + 300L));
                RpgStatsManager.recalculateAndApply(spAttacker);
                sl.sendParticles(net.minecraft.core.particles.ParticleTypes.WITCH, victim.getX(), victim.getY() + 1.0, victim.getZ(), 14, 0.4, 0.5, 0.4, 0.05);
                sl.sendParticles(net.minecraft.core.particles.ParticleTypes.ENCHANT, spAttacker.getX(), spAttacker.getY() + 1.2, spAttacker.getZ(), 12, 0.4, 0.5, 0.4, 0.2);
                com.wereworld.network.StatusAlertPayload.send(spAttacker, "snatch", "✦ Arrebatar +" + (int) Math.round(pct * 100) + "% Stats (15s)", 0xA855F7, 3500);
            }

            // Abrumar (Preparación)
            var pd = spAttacker.getPersistentData();
            if (pd.getBooleanOr("wereworld_overwhelm_prep", false)) {
                pd.putBoolean("wereworld_overwhelm_prep", false);
                if (victim.isAlive()) {
                    float threshold = victim.getMaxHealth() * 0.10F;
                    if (victim.getHealth() < threshold) {
                        float execDmg = Math.max(1.0F, victim.getHealth());
                        victim.hurtServer(sl, spAttacker.damageSources().playerAttack(spAttacker), execDmg * 2.0F);
                        // 200% del daño de ejecución a mobs alrededor ignorando resistencias
                        for (Mob around : sl.getEntitiesOfClass(Mob.class, victim.getBoundingBox().inflate(6.0),
                                m -> m.isAlive() && m != victim)) {
                            around.getPersistentData().putBoolean("wereworld_ignore_def_res_once", true);
                            around.hurtServer(sl, spAttacker.damageSources().magic(), execDmg * 2.0F);
                        }
                        sl.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME, victim.getX(), victim.getY() + 1.0, victim.getZ(), 28, 1.2, 0.8, 1.2, 0.08);
                        com.wereworld.network.StatusAlertPayload.send(spAttacker, "overwhelm_exec", "✦ ¡EJECUCIÓN! (200% Daño Área)", 0xEF4444, 3000);
                        spAttacker.sendSystemMessage(Component.translatable("message.wereworld.overwhelm_executed"), true);
                    } else {
                        // Castigo: perforación fijada a 0 durante 1 minuto (1200 ticks)
                        pd.putLong("wereworld_pierce_lock_until", now + 1200L);
                        RpgStatsManager.recalculateAndApply(spAttacker);
                        sl.sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE, spAttacker.getX(), spAttacker.getY() + 1.0, spAttacker.getZ(), 18, 0.4, 0.5, 0.4, 0.04);
                        com.wereworld.network.StatusAlertPayload.send(spAttacker, "overwhelm_lock", "✖ Abrumar Fallido: Perforación 0 (60s)", 0x9CA3AF, 4000);
                        spAttacker.sendSystemMessage(Component.translatable("message.wereworld.overwhelm_failed"), true);
                    }
                }
            }
        }
    }

    private static void applySnatchDebuff(LivingEntity mob, Identifier id, double mult) {
        AttributeInstance attr = id.equals(SNATCH_MOB_HP) ? mob.getAttribute(Attributes.MAX_HEALTH)
                : (id.equals(SNATCH_MOB_ATK) ? mob.getAttribute(Attributes.ATTACK_DAMAGE) : mob.getAttribute(Attributes.ARMOR));
        if (attr != null) {
            attr.removeModifier(id);
            attr.addTransientModifier(new AttributeModifier(id, mult, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    @SubscribeEvent
    public static void onEntityTick(net.neoforged.neoforge.event.tick.EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity living) || living.level().isClientSide()) return;
        if (!(living.level() instanceof ServerLevel sl)) return;
        var lpd = living.getPersistentData();
        float deathDmg = lpd.getFloatOr("wereworld_stab_death_dmg", 0.0F);
        if (deathDmg <= 0.0F) return;

        long atTick = lpd.getLongOr("wereworld_stab_death_at", 0L);
        if (sl.getGameTime() >= atTick && living.hurtTime <= 0 && living.isAlive()) {
            String atkId = lpd.getStringOr("wereworld_stab_attacker", "");
            lpd.remove("wereworld_stab_death_dmg");
            lpd.remove("wereworld_stab_death_at");
            lpd.remove("wereworld_stab_attacker");

            ServerPlayer attacker = null;
            if (!atkId.isEmpty()) {
                try {
                    attacker = sl.getServer().getPlayerList().getPlayer(java.util.UUID.fromString(atkId));
                } catch (IllegalArgumentException ignored) {}
            }
            lpd.putBoolean("wereworld_ignore_def_res_once", true);
            living.hurtServer(sl, attacker != null ? attacker.damageSources().playerAttack(attacker) : sl.damageSources().magic(), deathDmg);
            sl.sendParticles(net.minecraft.core.particles.ParticleTypes.SWEEP_ATTACK,
                    living.getX(), living.getY() + living.getBbHeight() * 0.55, living.getZ(),
                    3, 0.25, 0.15, 0.25, 0.0);
            sl.playSound(null, living.blockPosition(), net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_SWEEP,
                    net.minecraft.sounds.SoundSource.PLAYERS, 0.9F, 1.1F);
        }
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getLevel() instanceof ServerLevel sl)) return;
        if (event.getEntity() instanceof net.minecraft.world.entity.projectile.arrow.AbstractArrow arrow
                && arrow.getOwner() instanceof ServerPlayer sp) {
            ItemStack bow = sp.getUseItem().isEmpty() ? sp.getMainHandItem() : sp.getUseItem();
            if (ModEnchantments.getLevel(sl, bow, ModEnchantments.TRUE_SHOT) > 0
                    || ModEnchantments.getLevel(sl, sp.getOffhandItem(), ModEnchantments.TRUE_SHOT) > 0) {
                arrow.getPersistentData().putBoolean("wereworld_true_shot", true);
            }
        }
    }

    @SubscribeEvent
    public static void onMobDeath(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        UUID deadId = event.getEntity().getUUID();
        boolean removed = false;
        for (var it = ACTIVE_SNATCHES.entrySet().iterator(); it.hasNext(); ) {
            var e = it.next();
            if (e.getValue().targetId().equals(deadId)) {
                it.remove();
                removed = true;
                if (event.getEntity().level() instanceof ServerLevel sl) {
                    var player = sl.getServer().getPlayerList().getPlayer(e.getKey());
                    if (player != null) {
                        RpgStatsManager.recalculateAndApply(player);
                    }
                }
            }
        }
    }

    // =========================================================================
    // MANO BENÉVOLA: +15% Saqueo / Fortuna / Probabilidades por cada 10 de Suerte
    // =========================================================================
    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof net.minecraft.world.entity.player.Player) return;
        if (!(event.getEntity().level() instanceof ServerLevel sl)) return;
        if (event.getSource() != null && event.getSource().getEntity() instanceof ServerPlayer sp) {
            if (!hasBenevolentHand(sl, sp)) return;
            double luck = RpgStatsManager.getProfile(sp).finalLuck;
            int looting = ModEnchantments.getLevel(sl, sp.getMainHandItem(), Enchantments.LOOTING);
            double bonusChance = (luck / 10.0) * 0.15 * (1.0 + looting * 0.25);
            if (bonusChance <= 0.05) return;

            List<ItemEntity> extra = new ArrayList<>();
            for (ItemEntity drop : event.getDrops()) {
                ItemStack baseStack = drop.getItem();
                if (baseStack.isEmpty()) continue;
                int guaranteed = (int) Math.floor(bonusChance);
                double frac = bonusChance - guaranteed;
                int copies = guaranteed + (sl.getRandom().nextDouble() < frac ? 1 : 0);
                for (int i = 0; i < copies; i++) {
                    ItemEntity clone = new ItemEntity(sl, drop.getX(), drop.getY(), drop.getZ(), baseStack.copy());
                    clone.setDefaultPickUpDelay();
                    extra.add(clone);
                }
            }
            event.getDrops().addAll(extra);
        }
    }

    @SubscribeEvent
    public static void onBlockDrops(BlockDropsEvent event) {
        if (!(event.getLevel() instanceof ServerLevel sl)) return;
        if (!(event.getBreaker() instanceof ServerPlayer sp)) return;
        if (!com.wereworld.difficulty.DifficultyScalingHandler.isEligibleOreBlock(event.getState(), sl, event.getTool())) return;
        if (!hasBenevolentHand(sl, sp)) return;

        double luck = RpgStatsManager.getProfile(sp).finalLuck;
        int fortune = ModEnchantments.getLevel(sl, event.getTool(), Enchantments.FORTUNE);
        double bonusChance = (luck / 10.0) * 0.15 * (1.0 + fortune * 0.25);
        if (bonusChance <= 0.05) return;

        com.wereworld.difficulty.DifficultyScalingHandler.appendBonusOreDrops(sl, event, Math.min(0.95, bonusChance));
    }

    private static boolean hasBenevolentHand(ServerLevel sl, ServerPlayer sp) {
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (ModEnchantments.getLevel(sl, sp.getItemBySlot(slot), ModEnchantments.BENEVOLENT_HAND) > 0) {
                return true;
            }
        }
        for (ItemStack accStack : com.wereworld.rpg.RpgGearManager.getData(sl).getSlots(sp.getUUID())) {
            if (ModEnchantments.getLevel(sl, accStack, ModEnchantments.BENEVOLENT_HAND) > 0) {
                return true;
            }
        }
        return false;
    }
}
