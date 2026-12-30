package com.wereworld.event;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wereworld.WereWorld;
import com.wereworld.entity.NyxarBossEntity;
import com.wereworld.registry.ModBlocks;
import com.wereworld.registry.ModItems;
import com.wereworld.registry.ModMobEffects;
import com.wereworld.rpg.RpgStatsManager;
import com.wereworld.rpg.RpgStatsProfile;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Manejador central de:
 * 1. Efecto Sangrado (Nyxar Fase 2): acumula daño 10s, detona como daño instantáneo y cura 10% a Nyxar.
 * 2. Fuego exclusivo de Fase 4 de Nyxar y restauración de mascotas al morir un jugador.
 * 3. Indestructibilidad ambiental total de Fragmento de Energía Arcana, Wolfita Verdadera y su equipamiento.
 * 4. Efecto "Depredador APEX" y "Desbordamiento Arcano" respaldados por SavedData global del mundo
 *    (independiente de la entidad Player, inmune a reseteos por muerte, leche o relogueo):
 *    - +150% de desgaste adicional sobre toda pérdida de durabilidad de armadura y herramientas equipadas.
 *    - 1ª muerte durante el efecto: conserva armadura y herramientas de Wolfita Verdadera (limitado a 1 vez).
 *    - 2ª muerte (o siguientes) durante el efecto: reduce su durabilidad en un 60% de la durabilidad total,
 *      sin caer jamás por debajo de 1 punto restante.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class BossAndTrueWolfiteHandler {

    private static final String TAG_BLEED_ACCUM = "wereworld_bleed_accumulated";
    private static final String TAG_BLEED_SOURCE = "wereworld_bleed_source";
    public static final long ARCANE_OVERFLOW_DURATION_TICKS = 36000L; // 30 minutos

    private static final EquipmentSlot[] TRACKED_SLOTS = new EquipmentSlot[]{
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET,
            EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND
    };

    // Rastreo en memoria para aplicar +150% de desgaste exacto ante cualquier pérdida de durabilidad
    private static final Map<UUID, Map<EquipmentSlot, Integer>> LAST_SLOT_DAMAGE = new HashMap<>();
    private static final Map<UUID, List<ItemStack>> SAVED_TRUE_WOLFITE_ON_DEATH = new HashMap<>();
    private static final Map<UUID, Integer> PENDING_DEATH_TIER = new HashMap<>();

    // =========================================================================
    // ESTADO PERSISTENTE EN EL MUNDO (NO LIGADO A LA ENTIDAD DEL JUGADOR)
    // =========================================================================

    public record OverflowRecord(String playerUuid, long expiresAtGameTime, int deathCount) {
        public static final Codec<OverflowRecord> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.fieldOf("player_uuid").forGetter(OverflowRecord::playerUuid),
                Codec.LONG.fieldOf("expires_at").forGetter(OverflowRecord::expiresAtGameTime),
                Codec.INT.fieldOf("death_count").forGetter(OverflowRecord::deathCount)
        ).apply(instance, OverflowRecord::new));
    }

    public static class ArcaneOverflowSavedData extends SavedData {
        public static final Codec<ArcaneOverflowSavedData> CODEC = OverflowRecord.CODEC.listOf()
                .fieldOf("records")
                .xmap(ArcaneOverflowSavedData::new, d -> new ArrayList<>(d.records.values()))
                .codec();

        public static final SavedDataType<ArcaneOverflowSavedData> TYPE = new SavedDataType<>(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "arcane_overflow_state"),
                ArcaneOverflowSavedData::new,
                CODEC
        );

        private final Map<String, OverflowRecord> records = new HashMap<>();

        public ArcaneOverflowSavedData() {}

        public ArcaneOverflowSavedData(List<OverflowRecord> list) {
            for (OverflowRecord r : list) {
                this.records.put(r.playerUuid(), r);
            }
        }

        public OverflowRecord getActive(UUID playerId, long now) {
            String key = playerId.toString();
            OverflowRecord rec = this.records.get(key);
            if (rec == null) {
                return null;
            }
            if (now >= rec.expiresAtGameTime()) {
                this.records.remove(key);
                this.setDirty();
                return null;
            }
            return rec;
        }

        public void startOverflow(UUID playerId, long now) {
            String key = playerId.toString();
            this.records.put(key, new OverflowRecord(key, now + ARCANE_OVERFLOW_DURATION_TICKS, 0));
            this.setDirty();
        }

        public int incrementDeaths(UUID playerId, long now) {
            OverflowRecord rec = getActive(playerId, now);
            if (rec == null) {
                return 0;
            }
            int nextDeaths = rec.deathCount() + 1;
            this.records.put(rec.playerUuid(), new OverflowRecord(rec.playerUuid(), rec.expiresAtGameTime(), nextDeaths));
            this.setDirty();
            return nextDeaths;
        }
    }

    private static ServerLevel getOverworld(ServerLevel anyLevel) {
        ServerLevel overworld = anyLevel.getServer().overworld();
        return overworld != null ? overworld : anyLevel;
    }

    public static ArcaneOverflowSavedData getOverflowData(ServerLevel anyLevel) {
        return getOverworld(anyLevel).getDataStorage().computeIfAbsent(ArcaneOverflowSavedData.TYPE);
    }

    private static long getWorldNow(ServerLevel anyLevel) {
        return getOverworld(anyLevel).getGameTime();
    }

    // =========================================================================
    // 1. SANGRADO (BLEEDING) + INDESTRUCTIBILIDAD DE ITEMS
    // =========================================================================

    @SubscribeEvent
    public static void onLivingDamagePost(LivingDamageEvent.Post event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) return;

        // Acumular daño durante el efecto de Sangrado
        if (entity.hasEffect(ModMobEffects.BLEEDING)) {
            float dmg = event.getInflictedDamage();
            if (dmg > 0.0F) {
                float prev = entity.getPersistentData().getFloatOr(TAG_BLEED_ACCUM, 0.0F);
                entity.getPersistentData().putFloat(TAG_BLEED_ACCUM, prev + dmg);
            }
        }
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (event.getEntity().level().isClientSide()) return;

        // A. Indestructibilidad ambiental y rescate del vacío para items de Wolfita Verdadera / Fragmento Arcano
        if (event.getEntity() instanceof ItemEntity itemEntity) {
            if (isIndestructibleTrueWolfiteItem(itemEntity.getItem())) {
                itemEntity.setPermanentlyInvulnerable(true);
                itemEntity.setUnlimitedLifetime();
                itemEntity.clearFire();
                // Rescate si cae al vacío
                if (itemEntity.getY() < itemEntity.level().getMinY() + 2 && itemEntity.level() instanceof ServerLevel sl) {
                    Player nearest = sl.getNearestPlayer(itemEntity, 128.0);
                    if (nearest != null) {
                        itemEntity.teleportTo(nearest.getX(), nearest.getY() + 1.0, nearest.getZ());
                    } else {
                        int safeY = sl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                itemEntity.blockPosition().getX(), itemEntity.blockPosition().getZ());
                        itemEntity.teleportTo(itemEntity.getX(), Math.max(safeY + 1, sl.getMinY() + 64), itemEntity.getZ());
                    }
                    itemEntity.setDeltaMovement(0, 0.3, 0);
                }
            }
            return;
        }

        // B. Detonación de Sangrado al finalizar los 10 segundos
        if (event.getEntity() instanceof LivingEntity living && living.hasEffect(ModMobEffects.BLEEDING)) {
            MobEffectInstance inst = living.getEffect(ModMobEffects.BLEEDING);
            if (inst != null && inst.getDuration() <= 2 && living.level() instanceof ServerLevel sl) {
                float accumulated = living.getPersistentData().getFloatOr(TAG_BLEED_ACCUM, 0.0F);
                String sourceUuidStr = living.getPersistentData().getStringOr(TAG_BLEED_SOURCE, "");
                living.getPersistentData().remove(TAG_BLEED_ACCUM);
                living.getPersistentData().remove(TAG_BLEED_SOURCE);
                living.removeEffect(ModMobEffects.BLEEDING);

                if (accumulated > 0.0F) {
                    living.hurtServer(sl, sl.damageSources().magic(), accumulated);
                    sl.sendParticles(ParticleTypes.DAMAGE_INDICATOR, living.getX(), living.getY() + 1.0, living.getZ(), 12, 0.4, 0.5, 0.4, 0.1);
                    sl.playSound(null, living.blockPosition(), SoundEvents.PLAYER_HURT_SWEET_BERRY_BUSH, SoundSource.HOSTILE, 1.0F, 0.6F);

                    // Curar a Nyxar por el 10% del daño detonado (30% si la víctima no es licántropo por Plata Maldita)
                    if (!sourceUuidStr.isEmpty()) {
                        try {
                            UUID bossId = UUID.fromString(sourceUuidStr);
                            var bossEnt = sl.getEntity(bossId);
                            if (bossEnt instanceof NyxarBossEntity nyxar && nyxar.isAlive()) {
                                float healPct = com.wereworld.rpg.WerewolfPassiveHandler.isWerewolfOrTransformed(living) ? 0.10F : 0.30F;
                                nyxar.heal(accumulated * healPct);
                                sl.sendParticles(ParticleTypes.HEART, nyxar.getX(), nyxar.getY() + 2.0, nyxar.getZ(), 4, 0.5, 0.5, 0.5, 0.05);
                            }
                        } catch (IllegalArgumentException ignored) {}
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onEntityInvulnerabilityCheck(EntityInvulnerabilityCheckEvent event) {
        if (event.getEntity() instanceof ItemEntity itemEntity && isIndestructibleTrueWolfiteItem(itemEntity.getItem())) {
            // Inmune a lava, fuego, cactus, explosiones, vacío y cualquier fuente ambiental
            event.setInvulnerable(true);
        }
    }

    // =========================================================================
    // 2. DEPREDADOR APEX + DESBORDAMIENTO ARCANO PERSISTENTE + DESGASTE +150%
    // =========================================================================

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ServerLevel sl = (ServerLevel) player.level();
        long now = getWorldNow(sl);
        OverflowRecord activeOverflow = getOverflowData(sl).getActive(player.getUUID(), now);

        // 1. Desgaste +150% exacto sobre cualquier pérdida de durabilidad en equipo equipado durante Desbordamiento Arcano
        trackAndAmplifyDurabilityWear(player, activeOverflow != null);

        if (player.tickCount % 10 != 0) return;

        if (activeOverflow != null) {
            // Mantener SIEMPRE visible y activo Desbordamiento Arcano con el tiempo real restante (no se puede limpiar)
            int remainingTicks = (int) Math.max(1L, Math.min(Integer.MAX_VALUE, activeOverflow.expiresAtGameTime() - now));
            MobEffectInstance cur = player.getEffect(ModMobEffects.ARCANE_OVERFLOW);
            if (cur == null || Math.abs(cur.getDuration() - remainingTicks) > 25) {
                player.addEffect(new MobEffectInstance(ModMobEffects.ARCANE_OVERFLOW, remainingTicks, 0, false, true, true));
            }
            // Jamás permitir Depredador APEX mientras Desbordamiento Arcano siga activo en el mundo
            if (player.hasEffect(ModMobEffects.APEX_PREDATOR)) {
                player.removeEffect(ModMobEffects.APEX_PREDATOR);
            }
            return;
        }

        // Sin Desbordamiento Arcano activo: mantener Depredador APEX indefinidamente si lleva el set completo
        if (isFullTrueWolfiteArmor(player)) {
            MobEffectInstance current = player.getEffect(ModMobEffects.APEX_PREDATOR);
            if (current == null || current.getDuration() < 200) {
                player.addEffect(new MobEffectInstance(ModMobEffects.APEX_PREDATOR, MobEffectInstance.INFINITE_DURATION, 0, false, false, true));
            }
        } else if (player.hasEffect(ModMobEffects.APEX_PREDATOR)) {
            player.removeEffect(ModMobEffects.APEX_PREDATOR);
        }
    }

    private static void trackAndAmplifyDurabilityWear(ServerPlayer player, boolean overflowActive) {
        Map<EquipmentSlot, Integer> slotMap = LAST_SLOT_DAMAGE.computeIfAbsent(player.getUUID(), k -> new HashMap<>());
        for (EquipmentSlot slot : TRACKED_SLOTS) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isEmpty() || !stack.isDamageableItem()) {
                slotMap.remove(slot);
                continue;
            }
            int currentDamage = stack.getDamageValue();
            Integer prevDamage = slotMap.get(slot);
            if (overflowActive && prevDamage != null && currentDamage > prevDamage) {
                int delta = currentDamage - prevDamage;
                // Evitar amplificar saltos enormes de penalización de muerte (ej. 60% maxDur)
                if (delta < Math.max(20, stack.getMaxDamage() / 4)) {
                    int extra = (int) Math.ceil(delta * 1.5); // +150% de desgaste adicional
                    int maxAllowed = isTrueWolfiteEquipment(stack) ? stack.getMaxDamage() - 1 : stack.getMaxDamage();
                    int newDamage = Math.min(maxAllowed, currentDamage + extra);
                    if (newDamage >= stack.getMaxDamage() && !isTrueWolfiteEquipment(stack)) {
                        stack.hurtAndBreak(extra, player, slot);
                    } else {
                        stack.setDamageValue(Math.max(currentDamage, newDamage));
                    }
                    currentDamage = stack.isEmpty() ? 0 : stack.getDamageValue();
                }
            }
            if (!stack.isEmpty()) {
                slotMap.put(slot, currentDamage);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide()) return;

        // Fuego de la Fase 4 de Nyxar: solo afecta a jugadores y a Nyxar
        if (event.getSource().is(DamageTypeTags.IS_FIRE)
                && !(victim instanceof Player)
                && !(victim instanceof NyxarBossEntity)
                && victim.level() instanceof ServerLevel sl) {
            var nearbyPhase4Boss = sl.getEntitiesOfClass(NyxarBossEntity.class, victim.getBoundingBox().inflate(36.0),
                    b -> b.isAlive() && b.getPhase() == 4);
            if (!nearbyPhase4Boss.isEmpty()) {
                event.setCanceled(true);
                return;
            }
        }

        // Activación de DEPREDADOR APEX al sufrir daño fatal (solo si NO está en Desbordamiento Arcano en el mundo)
        if (victim instanceof ServerPlayer player) {
            ServerLevel sl = (ServerLevel) player.level();
            long now = getWorldNow(sl);
            boolean overflowActive = getOverflowData(sl).getActive(player.getUUID(), now) != null;

            if (!overflowActive
                    && player.hasEffect(ModMobEffects.APEX_PREDATOR)
                    && isFullTrueWolfiteArmor(player)
                    && event.getAmount() >= player.getHealth()) {

                event.setCanceled(true);
                player.removeEffect(ModMobEffects.APEX_PREDATOR);

                // 1. Recupera 50% de vida máxima
                float baseHeal = player.getMaxHealth() * 0.50F;
                player.setHealth(Math.max(1.0F, baseHeal));

                // 2. Golpea a todas las entidades hostiles en un radio de 50 bloques con 80% del Ataque + 20% de la Vida Máxima del jugador
                RpgStatsProfile profile = RpgStatsManager.getProfile(player);
                double playerAttack = Math.max(0.0D, player.getAttributeValue(Attributes.ATTACK_DAMAGE));
                double playerMaxHp = Math.max(1.0D, player.getMaxHealth());
                float burstDmg = (float) Math.max(1.0D, (playerAttack * 0.80D) + (playerMaxHp * 0.20D));

                List<LivingEntity> hostiles = sl.getEntitiesOfClass(
                        LivingEntity.class,
                        player.getBoundingBox().inflate(50.0),
                        e -> e.isAlive() && e != player && (e instanceof Enemy));

                int hitCount = 0;
                float totalDamageApplied = 0.0F;
                for (LivingEntity hostile : hostiles) {
                    if (hostile.hurtServer(sl, sl.damageSources().playerAttack(player), burstDmg)) {
                        hitCount++;
                        totalDamageApplied += burstDmg;
                        sl.sendParticles(ParticleTypes.EXPLOSION, hostile.getX(), hostile.getY() + 1.0, hostile.getZ(), 2, 0.3, 0.3, 0.3, 0.05);
                    }
                }

                // 3. Curar al jugador por el valor de daño aplicado; el excedente sobre la vida máxima se convierte
                // en Absorción durante 10 minutos (12,000 ticks) al 50% de efectividad (respetando el tope global).
                float missingHealth = Math.max(0.0F, player.getMaxHealth() - player.getHealth());
                float directHeal = Math.min(missingHealth, totalDamageApplied);
                player.heal(directHeal);
                float overflowHeal = Math.max(0.0F, totalDamageApplied - directHeal);
                if (overflowHeal > 0.0F) {
                    float maxCap = (float) profile.getMaxAbsorptionCap();
                    float absorptionPoints = Math.min(maxCap, overflowHeal * 0.50F);
                    int amplifier = Math.min(255, Math.max(0, (int) (absorptionPoints / 4.0F) - 1));
                    RpgStatsManager.enforceAbsorptionCap(player, profile);
                    player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 12000, amplifier, false, true, true));
                    player.setAbsorptionAmount(absorptionPoints);
                    RpgStatsManager.enforceAbsorptionCap(player, profile);
                }

                // 4. Registrar Desbordamiento Arcano en el SavedData global del mundo por 30 minutos (36,000 ticks)
                getOverflowData(sl).startOverflow(player.getUUID(), now);
                player.addEffect(new MobEffectInstance(ModMobEffects.ARCANE_OVERFLOW, (int) ARCANE_OVERFLOW_DURATION_TICKS, 0, false, true, true));

                // Efectos audiovisuales
                sl.playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.5F, 0.7F);
                sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, player.getX(), player.getY() + 1.0, player.getZ(), 60, 1.5, 1.5, 1.5, 0.15);
                player.sendSystemMessage(Component.translatable("message.wereworld.apex_predator_triggered", hitCount));
            }
        }
    }

    // =========================================================================
    // 3. MUERTE DURANTE DESBORDAMIENTO ARCANO & RESTAURACIÓN DE MASCOTAS
    // =========================================================================

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ServerLevel sl = (ServerLevel) player.level();

        // Restaurar IA de mascotas congeladas por Nyxar cercano si el jugador muere
        var bosses = sl.getEntitiesOfClass(NyxarBossEntity.class, player.getBoundingBox().inflate(48.0), b -> b.isAlive());
        for (NyxarBossEntity boss : bosses) {
            boss.restoreDisabledPets(sl);
        }

        // Registrar muerte en el SavedData global si Desbordamiento Arcano está activo
        long now = getWorldNow(sl);
        int deathTier = getOverflowData(sl).incrementDeaths(player.getUUID(), now);
        if (deathTier > 0) {
            PENDING_DEATH_TIER.put(player.getUUID(), deathTier);
        } else {
            PENDING_DEATH_TIER.remove(player.getUUID());
        }
        LAST_SLOT_DAMAGE.remove(player.getUUID());
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Integer deathTier = PENDING_DEATH_TIER.get(player.getUUID());
        if (deathTier == null || deathTier <= 0) return;

        List<ItemStack> kept = new ArrayList<>();
        var it = event.getDrops().iterator();
        while (it.hasNext()) {
            ItemEntity drop = it.next();
            ItemStack stack = drop.getItem();
            if (isTrueWolfiteEquipment(stack)) {
                ItemStack copy = stack.copy();
                if (deathTier >= 2) {
                    applySixtyPercentPenalty(copy);
                }
                kept.add(copy);
                it.remove();
            }
        }

        if (!kept.isEmpty()) {
            SAVED_TRUE_WOLFITE_ON_DEATH.put(player.getUUID(), kept);
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) return;
        if (!(event.getEntity() instanceof ServerPlayer respawned)) return;
        ServerLevel sl = (ServerLevel) respawned.level();
        UUID playerId = respawned.getUUID();

        // Restaurar efecto visual de Desbordamiento Arcano inmediatamente si sigue activo en el mundo
        long now = getWorldNow(sl);
        OverflowRecord activeOverflow = getOverflowData(sl).getActive(playerId, now);
        if (activeOverflow != null) {
            int remainingTicks = (int) Math.max(1L, Math.min(Integer.MAX_VALUE, activeOverflow.expiresAtGameTime() - now));
            respawned.addEffect(new MobEffectInstance(ModMobEffects.ARCANE_OVERFLOW, remainingTicks, 0, false, true, true));
        }

        Integer deathTier = PENDING_DEATH_TIER.remove(playerId);
        List<ItemStack> saved = SAVED_TRUE_WOLFITE_ON_DEATH.remove(playerId);

        if (saved != null && !saved.isEmpty()) {
            // Caso normal (keepInventory = false): devolver equipo preservado (ya penalizado si deathTier >= 2)
            for (ItemStack stack : saved) {
                if (!respawned.getInventory().add(stack)) {
                    respawned.spawnAtLocation(sl, stack);
                }
            }
        } else if (deathTier != null && deathTier >= 2) {
            // Caso keepInventory = true: aplicar la reducción del 60% directamente al inventario conservado
            for (int i = 0; i < respawned.getInventory().getContainerSize(); i++) {
                ItemStack stack = respawned.getInventory().getItem(i);
                if (isTrueWolfiteEquipment(stack)) {
                    applySixtyPercentPenalty(stack);
                }
            }
        }

        if (deathTier != null && deathTier > 0) {
            if (deathTier == 1) {
                respawned.sendSystemMessage(Component.translatable("message.wereworld.arcane_overflow_saved_first"));
            } else {
                respawned.sendSystemMessage(Component.translatable("message.wereworld.arcane_overflow_saved_second"));
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        LAST_SLOT_DAMAGE.remove(event.getEntity().getUUID());
    }

    private static void applySixtyPercentPenalty(ItemStack stack) {
        if (stack.isEmpty() || !stack.isDamageableItem()) return;
        int maxDur = stack.getMaxDamage();
        int penalty = (int) Math.ceil(maxDur * 0.60);
        // Reduce la durabilidad en un 60% de la durabilidad total, jamás cayendo por debajo de 1 punto restante
        int newDamage = Math.min(maxDur - 1, stack.getDamageValue() + penalty);
        stack.setDamageValue(Math.max(0, newDamage));
    }

    // =========================================================================
    // UTILIDADES DE CLASIFICACIÓN
    // =========================================================================

    public static boolean isFullTrueWolfiteArmor(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.TRUE_WOLFITE_HELMET.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.TRUE_WOLFITE_CHESTPLATE.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.TRUE_WOLFITE_LEGGINGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.TRUE_WOLFITE_BOOTS.get());
    }

    public static boolean isTrueWolfiteEquipment(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return stack.is(ModItems.TRUE_WOLFITE_SWORD.get())
                || stack.is(ModItems.TRUE_WOLFITE_SHOVEL.get())
                || stack.is(ModItems.TRUE_WOLFITE_PICKAXE.get())
                || stack.is(ModItems.TRUE_WOLFITE_AXE.get())
                || stack.is(ModItems.TRUE_WOLFITE_HOE.get())
                || stack.is(ModItems.TRUE_WOLFITE_HELMET.get())
                || stack.is(ModItems.TRUE_WOLFITE_CHESTPLATE.get())
                || stack.is(ModItems.TRUE_WOLFITE_LEGGINGS.get())
                || stack.is(ModItems.TRUE_WOLFITE_BOOTS.get());
    }

    public static boolean isIndestructibleTrueWolfiteItem(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return stack.is(ModItems.ARCANE_ENERGY_FRAGMENT.get())
                || stack.is(ModItems.TRUE_WOLFITE_INGOT.get())
                || stack.is(ModBlocks.TRUE_WOLFITE_BLOCK.get().asItem())
                || isTrueWolfiteEquipment(stack);
    }
}
