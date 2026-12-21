package com.wereworld.lycanthropy;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.wereworld.WereWorld;
import com.wereworld.mixin.EntityAccessor;
import com.wereworld.network.StatusAlertPayload;
import com.wereworld.network.SyncCorruptEssencePayload;
import com.wereworld.nutrition.NutritionManager;
import com.wereworld.rpg.AgilityManager;
import com.wereworld.worldgen.CorruptionManager;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Habilidad activable "Esencia Corrupta" (estilo Sandevistan):
 * - Relación 1:6 frente a las demás entidades y eventos cercanos (el entorno local avanza a 1/6 de tick).
 * - Requisitos: ser Licántropo, >=70% de Corrupción y >30 de Agilidad.
 * - Consumo: 1 punto/s en orden estricto Saturación -> Hambre -> Vida; prohíbe ingerir alimentos mientras esté activa.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class CorruptEssenceManager {

    public static final String TAG_ACTIVE = "wereworld_corrupt_essence_active";
    private static final String TAG_DRAIN_TICKS = "wereworld_corrupt_essence_drain_ticks";

    public static final double REQUIRED_CORRUPTION = 70.0;
    public static final int REQUIRED_AGILITY = 31; // "más de 30 de agilidad"
    private static final double TIME_FIELD_RADIUS_SQR = 64.0 * 64.0;

    private record ActiveAnchor(ResourceKey<Level> dimension, Vec3 pos) {}

    private static final Map<UUID, ActiveAnchor> ACTIVE_PLAYERS = new ConcurrentHashMap<>();
    private static final Map<ResourceKey<Level>, Map<UUID, Vec3>> ACTIVE_BY_LEVEL = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> SANDEVISTAN_LAST_HIT = new ConcurrentHashMap<>();

    public static boolean isActive(Player player) {
        if (player == null) return false;
        if (player.level().isClientSide()) {
            return player.getPersistentData().getBooleanOr(TAG_ACTIVE, false);
        }
        return ACTIVE_PLAYERS.containsKey(player.getUUID());
    }

    public static void toggle(ServerPlayer sp) {
        if (isActive(sp)) {
            deactivate(sp, "message.wereworld.corrupt_essence_off");
            return;
        }
        if (!canActivate(sp, true)) {
            return;
        }
        activate(sp);
    }

    public static boolean canActivate(ServerPlayer sp, boolean notify) {
        if (!LycanthropyManager.isLycanthrope(sp)) {
            if (notify) sp.sendSystemMessage(Component.translatable("message.wereworld.not_lycanthrope"), true);
            return false;
        }
        double corr = CorruptionManager.getCorruption(sp);
        if (corr < REQUIRED_CORRUPTION) {
            if (notify) sp.sendSystemMessage(Component.translatable("message.wereworld.corrupt_essence_need_corruption"), true);
            return false;
        }
        int agi = AgilityManager.getAgility(sp);
        if (agi <= 30) {
            if (notify) sp.sendSystemMessage(Component.translatable("message.wereworld.corrupt_essence_need_agility"), true);
            return false;
        }
        if (!sp.isCreative() && !sp.isSpectator() && !hasAnyResource(sp)) {
            if (notify) sp.sendSystemMessage(Component.translatable("message.wereworld.corrupt_essence_no_resources"), true);
            return false;
        }
        return true;
    }

    private static boolean hasAnyResource(ServerPlayer sp) {
        return NutritionManager.getSaturation(sp) > 0.0
                || NutritionManager.getHunger(sp) > 0.0
                || sp.getHealth() > 1.0F;
    }

    private static void activate(ServerPlayer sp) {
        UUID id = sp.getUUID();
        var pd = sp.getPersistentData();
        pd.putBoolean(TAG_ACTIVE, true);
        pd.putInt(TAG_DRAIN_TICKS, 0);
        registerAnchor(id, sp.level().dimension(), sp.position());

        if (sp.isUsingItem() && sp.getUseItem().has(DataComponents.FOOD)) {
            sp.stopUsingItem();
        }

        if (sp.level() instanceof ServerLevel sl) {
            sl.playSound(null, sp.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.9F, 1.45F);
            sl.sendParticles(new DustParticleOptions(0x22D3EE, 1.4F), sp.getX(), sp.getY() + 1.0, sp.getZ(), 20, 0.4, 0.7, 0.4, 0.05);
        }
        StatusAlertPayload.send(sp, "corrupt_essence", "⚡ Esencia Corrupta (1:6)", 0x22D3EE, 2600);
        sp.sendSystemMessage(Component.translatable("message.wereworld.corrupt_essence_on"), true);
        syncTo(sp, true);
    }

    public static void deactivate(ServerPlayer sp, String messageKey) {
        UUID id = sp.getUUID();
        boolean wasActive = ACTIVE_PLAYERS.containsKey(id) || sp.getPersistentData().getBooleanOr(TAG_ACTIVE, false);
        sp.getPersistentData().putBoolean(TAG_ACTIVE, false);
        sp.getPersistentData().remove(TAG_DRAIN_TICKS);
        removeAnchor(id);
        if (wasActive) {
            if (sp.level() instanceof ServerLevel sl) {
                sl.playSound(null, sp.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.7F, 0.9F);
            }
            if (messageKey != null) {
                sp.sendSystemMessage(Component.translatable(messageKey), true);
            }
        }
        syncTo(sp, false);
    }

    private static void registerAnchor(UUID id, ResourceKey<Level> dim, Vec3 pos) {
        ActiveAnchor prev = ACTIVE_PLAYERS.put(id, new ActiveAnchor(dim, pos));
        if (prev != null && !prev.dimension().equals(dim)) {
            Map<UUID, Vec3> oldMap = ACTIVE_BY_LEVEL.get(prev.dimension());
            if (oldMap != null) oldMap.remove(id);
        }
        ACTIVE_BY_LEVEL.computeIfAbsent(dim, k -> new ConcurrentHashMap<>()).put(id, pos);
    }

    private static void removeAnchor(UUID id) {
        ActiveAnchor prev = ACTIVE_PLAYERS.remove(id);
        if (prev != null) {
            Map<UUID, Vec3> map = ACTIVE_BY_LEVEL.get(prev.dimension());
            if (map != null) {
                map.remove(id);
            }
        }
    }

    public static void syncTo(ServerPlayer sp, boolean active) {
        PacketDistributor.sendToPlayer(sp, new SyncCorruptEssencePayload(active));
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onEntityTickPre(EntityTickEvent.Pre event) {
        if (ACTIVE_PLAYERS.isEmpty()) return;
        Entity entity = event.getEntity();
        if (entity instanceof Player) return;
        if (!(entity.level() instanceof ServerLevel sl)) return;

        Map<UUID, Vec3> levelPlayers = ACTIVE_BY_LEVEL.get(sl.dimension());
        if (levelPlayers == null || levelPlayers.isEmpty()) return;

        // 1 tick activo cada 6 ticks reales => entorno local a 1/6 de velocidad (ahorra ~83% de CPU)
        if (sl.getGameTime() % 6L == 0L) return;

        double ex = entity.getX();
        double ey = entity.getY();
        double ez = entity.getZ();
        for (Vec3 pPos : levelPlayers.values()) {
            double dx = ex - pPos.x;
            double dy = ey - pPos.y;
            double dz = ez - pPos.z;
            if (dx * dx + dy * dy + dz * dz <= TIME_FIELD_RADIUS_SQR) {
                event.setCanceled(true);
                return;
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (ACTIVE_PLAYERS.isEmpty() || event.getEntity().level().isClientSide()) return;
        if (event.getSource().getEntity() instanceof ServerPlayer attacker && isActive(attacker)) {
            LivingEntity victim = event.getEntity();
            if (victim instanceof Player) return;
            long now = ((ServerLevel) attacker.level()).getGameTime();
            long prevHit = SANDEVISTAN_LAST_HIT.getOrDefault(victim.getUUID(), 0L);
            // Evitar que los frames de invulnerabilidad queden congelados 6x más tiempo mientras el mob está ralentizado
            if (now - prevHit >= 10L) {
                ((EntityAccessor) victim).wereworld$setInvulnerableTime(0);
                SANDEVISTAN_LAST_HIT.put(victim.getUUID(), now);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || !(sp.level() instanceof ServerLevel sl)) return;
        if (!isActive(sp)) return;

        if (!LycanthropyManager.isLycanthrope(sp)
                || CorruptionManager.getCorruption(sp) < REQUIRED_CORRUPTION
                || AgilityManager.getAgility(sp) <= 30) {
            deactivate(sp, "message.wereworld.corrupt_essence_off");
            return;
        }

        registerAnchor(sp.getUUID(), sl.dimension(), sp.position());

        if (sp.isUsingItem() && sp.getUseItem().has(DataComponents.FOOD)) {
            sp.stopUsingItem();
        }

        // Estela visual ligera al moverse
        if (sp.tickCount % 2 == 0 && sp.getDeltaMovement().horizontalDistanceSqr() > 0.002) {
            sl.sendParticles(new DustParticleOptions(0x22D3EE, 1.1F), sp.getX(), sp.getY() + 0.9, sp.getZ(), 2, 0.25, 0.35, 0.25, 0.01);
            sl.sendParticles(new DustParticleOptions(0xDC2626, 1.0F), sp.getX(), sp.getY() + 0.8, sp.getZ(), 1, 0.2, 0.3, 0.2, 0.01);
        }

        // Consumo de 1 punto por segundo: Saturación -> Hambre -> Vida
        var pd = sp.getPersistentData();
        int drainTicks = pd.getIntOr(TAG_DRAIN_TICKS, 0) + 1;
        if (drainTicks >= 20) {
            pd.putInt(TAG_DRAIN_TICKS, 0);
            if (!sp.isCreative() && !sp.isSpectator()) {
                double sat = NutritionManager.getSaturation(sp);
                double hunger = NutritionManager.getHunger(sp);
                float hp = sp.getHealth();

                if (sat > 0.0) {
                    NutritionManager.consumeSaturation(sp, 1.0);
                } else if (hunger > 0.0) {
                    NutritionManager.consumeHunger(sp, 1.0);
                } else if (hp > 1.0F) {
                    sp.setHealth(Math.max(1.0F, hp - 1.0F));
                } else {
                    deactivate(sp, "message.wereworld.corrupt_essence_depleted");
                }
            }
        } else {
            pd.putInt(TAG_DRAIN_TICKS, drainTicks);
        }
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        if (isActive(player) && event.getItemStack().has(DataComponents.FOOD)) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
            if (player instanceof ServerPlayer sp) {
                sp.sendSystemMessage(Component.translatable("message.wereworld.corrupt_essence_no_eat"), true);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingUseItemStart(LivingEntityUseItemEvent.Start event) {
        if (event.getEntity() instanceof Player player && isActive(player) && event.getItem().has(DataComponents.FOOD)) {
            event.setCanceled(true);
            if (player instanceof ServerPlayer sp) {
                sp.sendSystemMessage(Component.translatable("message.wereworld.corrupt_essence_no_eat"), true);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp && isActive(sp)) {
            deactivate(sp, null);
        }
        SANDEVISTAN_LAST_HIT.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            sp.getPersistentData().putBoolean(TAG_ACTIVE, false);
            sp.getPersistentData().remove(TAG_DRAIN_TICKS);
            removeAnchor(sp.getUUID());
            syncTo(sp, false);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            deactivate(sp, null);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            sp.getPersistentData().putBoolean(TAG_ACTIVE, false);
            removeAnchor(sp.getUUID());
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        ACTIVE_PLAYERS.clear();
        ACTIVE_BY_LEVEL.clear();
        SANDEVISTAN_LAST_HIT.clear();
    }
}
