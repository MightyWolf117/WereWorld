package com.wereworld.worldgen;

import com.wereworld.WereWorld;
import com.wereworld.entity.HunterEntity;
import com.wereworld.entity.OkchanEntity;
import com.wereworld.entity.TrueWerewolfEntity;
import com.wereworld.faction.FactionManager;
import com.wereworld.faction.FactionType;
import com.wereworld.lycanthropy.LycanthropyManager;
import com.wereworld.network.SyncCorruptionPayload;
import com.wereworld.nutrition.NutritionManager;
import com.wereworld.registry.ModItems;
import com.wereworld.registry.ModMobEffects;
import com.wereworld.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/**
 * Sistema de Corrupción de Profundidades Lunares (6 Etapas + Estado Bestia Arcano):
 * - Avance bloqueado/modulado por facciones y Armadura de Plata Bendita.
 * - Solo reducible mediante Alcohol Destilado / Antiséptico / Ardiente de Purificación (inmune a leche, miel y /effect clear).
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class CorruptionManager {

    public static final String KEY_CORRUPTION = "wereworld_corruption";
    public static final String KEY_ARCANE_BEAST = "wereworld_arcane_beast";
    public static final String KEY_USABLE_HP_PCT = "wereworld_usable_hp_pct";
    public static final String KEY_QTE_ACTIVE = "wereworld_qte_active";
    public static final String KEY_QTE_PROG = "wereworld_qte_prog";
    public static final String KEY_QTE_TARGET = "wereworld_qte_target";
    public static final String KEY_QTE_TICKS = "wereworld_qte_ticks";
    public static final String KEY_PET_FLEE_UNTIL = "wereworld_pet_flee_until";
    public static final String KEY_STAGE6_TIMER = "wereworld_stage6_chase_ticks";

    public static double getCorruption(Player player) {
        if (player == null) return 0.0;
        return Math.clamp(player.getPersistentData().getDoubleOr(KEY_CORRUPTION, 0.0), 0.0, 100.0);
    }

    public static int getStage(double corruption) {
        if (corruption >= 100.0) return 6;
        if (corruption >= 85.0) return 5;
        if (corruption >= 65.0) return 4;
        if (corruption >= 45.0) return 3;
        if (corruption >= 25.0) return 2;
        if (corruption >= 10.0) return 1;
        return 0;
    }

    public static boolean isArcaneBeast(Player player) {
        return player != null && player.getPersistentData().getBooleanOr(KEY_ARCANE_BEAST, false);
    }

    public static int countBlessedSilverPieces(Player player) {
        int count = 0;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack st = player.getItemBySlot(slot);
            if (st.is(ModItems.BLESSED_SILVER_HELMET.get())
                    || st.is(ModItems.BLESSED_SILVER_CHESTPLATE.get())
                    || st.is(ModItems.BLESSED_SILVER_LEGGINGS.get())
                    || st.is(ModItems.BLESSED_SILVER_BOOTS.get())) {
                count++;
            }
        }
        return count;
    }

    public static void addCorruption(ServerPlayer sp, double delta) {
        var pd = sp.getPersistentData();
        double cur = getCorruption(sp);
        double next = Math.clamp(cur + delta, 0.0, 100.0);
        pd.putDouble(KEY_CORRUPTION, next);

        if (next >= 100.0 && !pd.getBooleanOr(KEY_ARCANE_BEAST, false)) {
            activateArcaneBeast(sp);
        } else if (next < 100.0 && pd.getBooleanOr(KEY_ARCANE_BEAST, false)) {
            deactivateArcaneBeast(sp);
        }

        if (next >= 85.0 && next < 100.0 && !pd.getBooleanOr(KEY_QTE_ACTIVE, false)) {
            startStage5Qte(sp);
        } else if (next < 85.0 && pd.getBooleanOr(KEY_QTE_ACTIVE, false)) {
            pd.putBoolean(KEY_QTE_ACTIVE, false);
        }
        syncTo(sp);
    }

    private static void startStage5Qte(ServerPlayer sp) {
        var pd = sp.getPersistentData();
        int target = 10 + sp.getRandom().nextInt(21); // 10..30 pulsaciones
        pd.putBoolean(KEY_QTE_ACTIVE, true);
        pd.putInt(KEY_QTE_PROG, 0);
        pd.putInt(KEY_QTE_TARGET, target);
        pd.putInt(KEY_QTE_TICKS, 100); // 5 segundos entre acciones
        if (LycanthropyManager.isLycanthrope(sp) && !LycanthropyManager.isTransformed(sp)) {
            LycanthropyManager.toggleForm(sp);
        }
        sp.sendSystemMessage(Component.translatable("message.wereworld.corruption_stage5_qte", target));
    }

    /**
     * Procesa la pulsación del botón de transformar durante el QTE de la Etapa 5.
     * Devuelve true si el evento fue consumido por el QTE (impidiendo volver a humano hasta completarlo).
     */
    public static boolean handleTransformPressForQte(ServerPlayer sp) {
        var pd = sp.getPersistentData();
        if (!pd.getBooleanOr(KEY_QTE_ACTIVE, false)) return false;

        int prog = pd.getIntOr(KEY_QTE_PROG, 0) + 1;
        int target = pd.getIntOr(KEY_QTE_TARGET, 15);
        if (prog >= target) {
            pd.putBoolean(KEY_QTE_ACTIVE, false);
            pd.putInt(KEY_QTE_PROG, 0);
            sp.playSound(SoundEvents.PLAYER_LEVELUP, 0.9F, 1.3F);
            sp.sendSystemMessage(Component.translatable("message.wereworld.corruption_qte_success"));
            syncTo(sp);
            return false; // Permite completar la destransformación si la corrupción < 100%
        }
        pd.putInt(KEY_QTE_PROG, prog);
        pd.putInt(KEY_QTE_TICKS, 100); // Reinicia ventana de 5s
        syncTo(sp);
        return true;
    }

    private static void activateArcaneBeast(ServerPlayer sp) {
        var pd = sp.getPersistentData();
        pd.putBoolean(KEY_ARCANE_BEAST, true);
        pd.putBoolean(KEY_QTE_ACTIVE, false);
        if (!pd.contains(KEY_USABLE_HP_PCT)) {
            pd.putDouble(KEY_USABLE_HP_PCT, 100.0);
        }
        if (LycanthropyManager.isLycanthrope(sp) && !LycanthropyManager.isTransformed(sp)) {
            pd.putBoolean("wereworld_transformed", true);
            LycanthropyManager.applyAttributes(sp);
        }
        sp.playSound(SoundEvents.WITHER_SPAWN, 1.1F, 0.7F);
        sp.sendSystemMessage(Component.translatable("message.wereworld.arcane_beast_awakened"));
    }

    private static void deactivateArcaneBeast(ServerPlayer sp) {
        var pd = sp.getPersistentData();
        pd.putBoolean(KEY_ARCANE_BEAST, false);
        pd.putDouble(KEY_USABLE_HP_PCT, 100.0);
    }

    /**
     * Cada vez que se activan habilidades bajo Estado de Bestia Arcano:
     * - Recibe 10% del HP restante ignorando armadura, defensa y resistencia.
     * - Reduce la vida máxima usable en 5% hasta llegar a 0 y morir.
     */
    public static void applyArcaneBeastAbilityPenalty(ServerPlayer sp) {
        if (!isArcaneBeast(sp)) return;
        var pd = sp.getPersistentData();
        float curHp = sp.getHealth();
        float trueDmg = Math.max(0.5F, curHp * 0.10F);
        double usable = Math.max(0.0, pd.getDoubleOr(KEY_USABLE_HP_PCT, 100.0) - 5.0);
        pd.putDouble(KEY_USABLE_HP_PCT, usable);

        if (usable <= 0.0 || curHp - trueDmg <= 0.0F) {
            sp.kill((ServerLevel) sp.level());
            return;
        }
        sp.setHealth(Math.max(0.5F, curHp - trueDmg));
        float cap = (float) (sp.getMaxHealth() * (usable / 100.0));
        if (sp.getHealth() > cap) {
            sp.setHealth(Math.max(0.5F, cap));
        }
        syncTo(sp);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        ServerLevel sl = (ServerLevel) sp.level();
        var pd = sp.getPersistentData();
        boolean inLunar = sl.dimension().equals(ModDimensions.LUNAR_DEPTHS_LEVEL);

        // 0. Tope de vida máxima usable en Estado de Bestia Arcano
        if (isArcaneBeast(sp)) {
            double usable = pd.getDoubleOr(KEY_USABLE_HP_PCT, 100.0);
            float maxUsable = (float) (sp.getMaxHealth() * (usable / 100.0));
            if (sp.getHealth() > maxUsable) {
                sp.setHealth(Math.max(0.5F, maxUsable));
            }
        }

        // 1. Temporizador de QTE Etapa 5 (5 segundos = 100 ticks entre pulsaciones)
        if (pd.getBooleanOr(KEY_QTE_ACTIVE, false)) {
            int rem = pd.getIntOr(KEY_QTE_TICKS, 0) - 1;
            if (rem <= 0) {
                // Fallo del QTE: +15% corrupción y reinicia QTE
                pd.putBoolean(KEY_QTE_ACTIVE, false);
                sp.sendSystemMessage(Component.translatable("message.wereworld.corruption_qte_failed"));
                addCorruption(sp, 15.0);
            } else {
                pd.putInt(KEY_QTE_TICKS, rem);
                if (sp.tickCount % 5 == 0) syncTo(sp);
            }
        }

        if (sp.tickCount % 20 != 0) return;

        // 2. Avance de Corrupción dentro de Profundidades Lunares
        if (inLunar && !sp.isCreative() && !sp.isSpectator()) {
            double rate = 0.25; // +0.25% / segundo base

            // Pasiva exclusiva según la facción que abrió el portal (mutuamente excluyente y activable/desactivable)
            if (LunarPortalManager.isHunterPactActive(sp)) {
                // Pacto de Cazadores: Armadura de Plata Bendita -20% por pieza (hasta -80% avance)
                int blessed = countBlessedSilverPieces(sp);
                if (blessed > 0) {
                    rate *= Math.max(0.20, 1.0 - blessed * 0.20);
                }
            } else if (LunarPortalManager.isMagicControlActive(sp)) {
                // Control Mágico (Licántropos Verdaderos): -40% avance
                rate *= 0.60;
            } else if (LunarPortalManager.isUnleashedBeastActive(sp)) {
                // Bestia Liberada (Licántropos Salvajes): resiste 100% a cambio de Karma (a 0 karma -> 1.5x velocidad)
                int karma = pd.getIntOr("wereworld_karma", 0);
                if (karma == 0) {
                    rate *= 1.50;
                } else {
                    rate = 0.0;
                    if (sp.tickCount % 40 == 0) {
                        LycanthropyManager.setKarma(sp, karma - 1);
                    }
                }
            }

            if (rate > 0.0) {
                addCorruption(sp, rate);
            }
        }

        // 3. Efectos periódicos por Etapa (solo si corrupción >= 10%)
        double corr = getCorruption(sp);
        int stage = getStage(corr);
        if (stage <= 0) return;

        // Etapa 3+: consumo aleatorio 40% hambre y saturación + pensamientos de la Bestia
        if (stage >= 3 && sp.tickCount % 240 == 0) {
            if (sp.getRandom().nextFloat() < 0.35F) {
                int curFood = sp.getFoodData().getFoodLevel();
                float curSat = sp.getFoodData().getSaturationLevel();
                sp.getFoodData().setFoodLevel(Math.max(0, (int) Math.floor(curFood * 0.60)));
                sp.getFoodData().setSaturation(Math.max(0.0F, curSat * 0.60F));
                NutritionManager.drainHungerAndSaturation(sp, 0.40);
                sp.sendSystemMessage(Component.translatable("message.wereworld.corruption_beast_thought_" + (1 + sp.getRandom().nextInt(3))));
            }
            // Contorno rojo brillante en entidades cercanas
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, sp.getBoundingBox().inflate(24.0), ent -> ent != sp && ent.isAlive())) {
                e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 35, 0, false, false, false));
            }
        }

        // Etapa 4: ataques aleatorios al alcance (mascota no muere y huye 5 minutos)
        if (stage >= 4 && sp.tickCount % 100 == 0 && !sp.isCreative()) {
            List<LivingEntity> reachTargets = sl.getEntitiesOfClass(LivingEntity.class, sp.getBoundingBox().inflate(4.0),
                    e -> e.isAlive() && e != sp);
            if (!reachTargets.isEmpty()) {
                LivingEntity target = reachTargets.get(sp.getRandom().nextInt(reachTargets.size()));
                if (target instanceof TamableAnimal pet && pet.isOwnedBy(sp)) {
                    pet.getPersistentData().putLong(KEY_PET_FLEE_UNTIL, sl.getGameTime() + 6000L);
                    pet.setInSittingPose(false);
                    pet.setTarget(null);
                    pet.getNavigation().moveTo(pet.getX() + (pet.getX() - sp.getX()) * 4.0, pet.getY(),
                            pet.getZ() + (pet.getZ() - sp.getZ()) * 4.0, 1.4D);
                    sp.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
                } else {
                    sp.attack(target);
                }
            }
        }

        // Etapa 5: ruidos de daño de lobo y rugidos
        if (stage >= 5 && sp.tickCount % 80 == 0) {
            sl.playSound(null, sp.blockPosition(), ModSounds.WEREWOLF_VIOLENT_HURT.get(), SoundSource.PLAYERS, 0.9F, 0.85F);
            sl.playSound(null, sp.blockPosition(), ModSounds.WEREWOLF_VIOLENT_GROWL.get(), SoundSource.PLAYERS, 0.8F, 0.75F);
        }

        // Etapa 6: pérdida total de control en 15 bloques contra animales, cazadores o licántropos civilizados
        if (stage >= 6) {
            List<LivingEntity> prey = sl.getEntitiesOfClass(LivingEntity.class, sp.getBoundingBox().inflate(15.0),
                    e -> e.isAlive() && (e instanceof Animal || e instanceof HunterEntity
                            || e instanceof TrueWerewolfEntity || e instanceof OkchanEntity));
            if (!prey.isEmpty()) {
                int timer = pd.getIntOr(KEY_STAGE6_TIMER, 0) + 20;
                LivingEntity nearest = prey.get(0);
                if (sp.distanceToSqr(nearest) <= 12.25) {
                    sp.attack(nearest);
                    pd.putInt(KEY_STAGE6_TIMER, 0);
                } else if (timer >= 200) { // Máximo 10 segundos -> ruge y las entidades huyen
                    pd.putInt(KEY_STAGE6_TIMER, 0);
                    sl.playSound(null, sp.blockPosition(), ModSounds.WEREWOLF_VIOLENT_HOWL.get(), SoundSource.PLAYERS, 1.3F, 0.7F);
                    sl.sendParticles(ParticleTypes.WITCH, sp.getX(), sp.getY() + 1.5, sp.getZ(), 30, 1.2, 0.8, 1.2, 0.08);
                    for (LivingEntity p : prey) {
                        if (p instanceof Mob m) {
                            double dx = m.getX() - sp.getX();
                            double dz = m.getZ() - sp.getZ();
                            double len = Math.max(1.0, Math.hypot(dx, dz));
                            m.getNavigation().moveTo(m.getX() + (dx / len) * 20.0, m.getY(), m.getZ() + (dz / len) * 20.0, 1.4D);
                        }
                    }
                } else {
                    pd.putInt(KEY_STAGE6_TIMER, timer);
                    sp.setDeltaMovement(nearest.position().subtract(sp.position()).normalize().scale(0.38));
                    sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(sp));
                }
            } else {
                pd.putInt(KEY_STAGE6_TIMER, 0);
            }
        }
    }

    @SubscribeEvent
    public static void onIncomingDamageProtectPets(LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer sp
                && event.getEntity() instanceof OwnableEntity own && own.getOwner() != null && sp.getUUID().equals(own.getOwner().getUUID())) {
            if (getStage(getCorruption(sp)) >= 4 && event.getAmount() >= event.getEntity().getHealth()) {
                event.setAmount(Math.max(0.0F, event.getEntity().getHealth() - 1.0F));
            }
        }
    }

    @SubscribeEvent
    public static void onDamagePostArcaneEffects(LivingDamageEvent.Post event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer sp)) return;
        if (!isArcaneBeast(sp)) return;

        // Efectos de Nyxar con 10% de eficiencia (Sangrado breve / Debilidad) y costo arcano
        event.getEntity().addEffect(new MobEffectInstance(ModMobEffects.BLEEDING, 20, 0)); // 10% de 200 ticks = 20 ticks
        event.getEntity().addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 30, 0));
        applyArcaneBeastAbilityPenalty(sp);
    }

    @SubscribeEvent
    public static void onLivingHealCap(LivingHealEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp && isArcaneBeast(sp)) {
            double usable = sp.getPersistentData().getDoubleOr(KEY_USABLE_HP_PCT, 100.0);
            float cap = (float) (sp.getMaxHealth() * (usable / 100.0));
            if (sp.getHealth() >= cap) {
                event.setCanceled(true);
            } else if (sp.getHealth() + event.getAmount() > cap) {
                event.setAmount(Math.max(0.0F, cap - sp.getHealth()));
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerDeathResetArcane(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp && isArcaneBeast(sp)) {
            var pd = sp.getPersistentData();
            pd.putDouble(KEY_CORRUPTION, 99.0);
            deactivateArcaneBeast(sp);
            syncTo(sp);
        }
    }

    @SubscribeEvent
    public static void onUsePurificationAlcohol(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.level().isClientSide()) return;
        ItemStack st = event.getItem();
        double reduce = 0.0;
        if (st.is(ModItems.DISTILLED_SPIRIT_BOTTLE.get())) reduce = 20.0;
        else if (st.is(ModItems.ANTISEPTIC_ALCOHOL.get())) reduce = 30.0;
        else if (st.is(ModItems.BURNING_PURIFICATION_ALCOHOL.get())) reduce = 45.0;
        if (reduce > 0.0 && getCorruption(sp) > 0.0) {
            addCorruption(sp, -reduce);
            sp.sendSystemMessage(Component.translatable("message.wereworld.corruption_purified", (int) reduce));
        }
    }

    @SubscribeEvent
    public static void onLoginOrRespawn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) syncTo(sp);
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) syncTo(sp);
    }

    public static void syncTo(ServerPlayer sp) {
        var pd = sp.getPersistentData();
        double corr = getCorruption(sp);
        FactionType activePassive = LunarPortalManager.getActiveLunarPassive(sp);
        boolean passiveEnabled = LunarPortalManager.isLunarPassiveEnabled(sp);
        PacketDistributor.sendToPlayer(sp, new SyncCorruptionPayload(
                corr,
                getStage(corr),
                isArcaneBeast(sp),
                pd.getDoubleOr(KEY_USABLE_HP_PCT, 100.0),
                pd.getBooleanOr(KEY_QTE_ACTIVE, false),
                pd.getIntOr(KEY_QTE_PROG, 0),
                pd.getIntOr(KEY_QTE_TARGET, 0),
                pd.getIntOr(KEY_QTE_TICKS, 0),
                activePassive.id,
                passiveEnabled
        ));
    }
}
