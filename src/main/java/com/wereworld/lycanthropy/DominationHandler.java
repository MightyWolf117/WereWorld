package com.wereworld.lycanthropy;

import com.wereworld.WereWorld;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = WereWorld.MODID)
public class DominationHandler {

    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        // 1. Efectos cuando el atacante es el jugador licántropo
        if (event.getSource().getEntity() instanceof Player player && !player.level().isClientSide()) {
            var data = player.getPersistentData();
            if (data.getBooleanOr("wereworld_lycanthrope", false)) {
                int karma = data.getIntOr("wereworld_karma", 0);
                // Karma negativo: solo Rama Salvaje (x2); Karma positivo: Rama Salvaje desactivada
                if (karma <= 0) {
                    int wildMult = (karma < 0) ? 2 : 1;
                    int wildLevel = data.getIntOr("wereworld_wild_level", 0);

                    // Salvaje Nivel >= 5: +8% (x2 = +16%) de daño a todas las entidades
                    if (wildLevel >= 5) {
                        event.setAmount(event.getAmount() * (1.0F + 0.08F * wildMult));
                    }

                    // Salvaje Niveles 25 a 45: +1% (x2 = +2%) de daño por cada punto de vida faltante
                    if (wildLevel >= 25) {
                        float missingHp = player.getMaxHealth() - player.getHealth();
                        if (missingHp > 0) {
                            float bonus = Math.min(0.45F * wildMult, missingHp * 0.01F * wildMult);
                            event.setAmount(event.getAmount() * (1.0F + bonus));
                        }
                    }
                    // Nota: Salvaje Nv.15 (Robo de Vida) y Nv.51-99 (+Daño Licántropo) ahora se aplican
                    // una única vez vía UnlimitedBridge (STAT_LIFESTEAL y STAT_DAMAGE_DEALT_MULTIPLIER).
                }
            }
        }

        // 2. Efectos cuando la víctima es el jugador licántropo
        if (event.getEntity() instanceof Player player && !player.level().isClientSide()) {
            var data = player.getPersistentData();
            if (data.getBooleanOr("wereworld_lycanthrope", false)) {
                int karma = data.getIntOr("wereworld_karma", 0);
                // Karma positivo: solo Rama Control (x2); Karma negativo: Rama Control desactivada
                if (karma >= 0) {
                    int ctrlMult = (karma > 0) ? 2 : 1;
                    int controlLevel = data.getIntOr("wereworld_control_level", 0);

                    // Control Nivel >= 10: Reduce daño recibido por mobs hostiles 2% (x2 = 4%) por cada uno en radio 20 bloques
                    if (controlLevel >= 10 && event.getSource().getEntity() instanceof Enemy) {
                        AABB box = player.getBoundingBox().inflate(20.0);
                        var enemies = player.level().getEntitiesOfClass(LivingEntity.class, box,
                                e -> e instanceof Enemy && e.isAlive());
                        int count = enemies.size();
                        if (count > 0) {
                            float reduction = Math.min(0.75F, count * 0.02F * ctrlMult);
                            event.setAmount(event.getAmount() * (1.0F - reduction));
                        }
                    }

                    // Control Niveles 20 a 45: Reducción de daño según hora del día (x2 con Karma positivo)
                    if (controlLevel >= 20) {
                        long dayTime = player.level().getOverworldClockTime() % 24000L;
                        long distToEquinox = Math.min(Math.abs(dayTime - 0),
                                Math.min(Math.abs(dayTime - 12000), Math.abs(dayTime - 24000)));
                        float factor = Math.max(0.0F, 1.0F - ((float) distToEquinox / 6000.0F));
                        float reduction = Math.min(0.60F, (0.01F + (0.11F * factor)) * ctrlMult);
                        event.setAmount(event.getAmount() * (1.0F - reduction));
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) {
            return;
        }

        var data = player.getPersistentData();
        if (!data.getBooleanOr("wereworld_lycanthrope", false)) {
            return;
        }

        int karma = data.getIntOr("wereworld_karma", 0);
        int ctrlMult = (karma > 0) ? 2 : ((karma == 0) ? 1 : 0);
        int wildMult = (karma < 0) ? 2 : ((karma == 0) ? 1 : 0);
        int controlLevel = data.getIntOr("wereworld_control_level", 0);
        int wildLevel = data.getIntOr("wereworld_wild_level", 0);

        // Control Nivel >= 15: Regeneración I (II con Karma+) cuando la vida es inferior al 10%
        if (ctrlMult > 0 && controlLevel >= 15 && player.getHealth() < player.getMaxHealth() * 0.10F) {
            if (!player.hasEffect(MobEffects.REGENERATION)) {
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 40, ctrlMult - 1));
            }
        }

        // Salvaje Nivel >= 20: Regeneración según enemigos en 10 metros (x2 con Karma-)
        if (wildMult > 0 && wildLevel >= 20 && player.getHealth() < player.getMaxHealth()) {
            AABB box = player.getBoundingBox().inflate(10.0);
            var enemies = player.level().getEntitiesOfClass(LivingEntity.class, box,
                    e -> e instanceof Enemy && e.isAlive());
            int count = enemies.size();
            if (count > 0) {
                int interval = Math.max(2, 20 - count * 2);
                if (player.tickCount % interval == 0) {
                    player.heal(1.0F * wildMult);
                }
            }
        }

        // Carrera Brutal (Nivel 100 Salvaje): -30% (-60% con Karma-) consumo de saturación y hambre al moverse
        boolean isTransformed = data.getBooleanOr("wereworld_transformed", false);
        if (wildMult > 0 && wildLevel >= 100 && isTransformed && data.getBooleanOr("wereworld_brutal_sprint", false)) {
            float saveRatio = Math.min(0.60F, 0.30F * wildMult);
            var food = player.getFoodData();
            float curSat = food.getSaturationLevel();
            float prevSat = data.getFloatOr("wereworld_brutal_prev_sat", curSat);
            if (curSat < prevSat) {
                float restored = curSat + (prevSat - curSat) * saveRatio;
                food.setSaturation(restored);
                curSat = restored;
            }
            data.putFloat("wereworld_brutal_prev_sat", curSat);

            int curFood = food.getFoodLevel();
            int prevFood = data.getIntOr("wereworld_brutal_prev_food", curFood);
            if (curFood < prevFood) {
                float credit = data.getFloatOr("wereworld_brutal_food_credit", 0.0F) + (prevFood - curFood) * saveRatio;
                int refund = (int) credit;
                if (refund > 0) {
                    curFood = Math.min(20, curFood + refund);
                    food.setFoodLevel(curFood);
                    credit -= refund;
                }
                data.putFloat("wereworld_brutal_food_credit", credit);
            }
            data.putInt("wereworld_brutal_prev_food", curFood);
        } else if (data.getBooleanOr("wereworld_brutal_sprint", false)) {
            data.putBoolean("wereworld_brutal_sprint", false);
            LycanthropyManager.applyAttributes(player);
        }
    }

    public static void toggleBrutalSprint(net.minecraft.server.level.ServerPlayer sp) {
        var data = sp.getPersistentData();
        boolean isLycan = data.getBooleanOr("wereworld_lycanthrope", false);
        boolean isTransformed = data.getBooleanOr("wereworld_transformed", false);
        int wildLevel = data.getIntOr("wereworld_wild_level", 0);
        int karma = data.getIntOr("wereworld_karma", 0);
        if (!isLycan || !isTransformed || wildLevel < 100 || karma > 0) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.brutal_sprint_locked"), true);
            return;
        }
        boolean next = !data.getBooleanOr("wereworld_brutal_sprint", false);
        data.putBoolean("wereworld_brutal_sprint", next);
        data.putFloat("wereworld_brutal_prev_sat", sp.getFoodData().getSaturationLevel());
        data.putInt("wereworld_brutal_prev_food", sp.getFoodData().getFoodLevel());
        LycanthropyManager.applyAttributes(sp);
        if (next) {
            com.wereworld.network.StatusAlertPayload.send(sp, "brutal_sprint", "🐾 Carrera Brutal (4 Patas)", 0xEF4444, 3000);
        } else {
            com.wereworld.network.StatusAlertPayload.send(sp, "brutal_sprint", "🐾 Carrera Brutal Desactivada", 0x9CA3AF, 1800);
        }
    }

    private static boolean isBrutalSprintActive(Player player) {
        var d = player.getPersistentData();
        return d.getBooleanOr("wereworld_lycanthrope", false)
                && d.getBooleanOr("wereworld_transformed", false)
                && d.getIntOr("wereworld_wild_level", 0) >= 100
                && d.getIntOr("wereworld_karma", 0) <= 0
                && d.getBooleanOr("wereworld_brutal_sprint", false);
    }

    @SubscribeEvent
    public static void onLivingFall(net.neoforged.neoforge.event.entity.living.LivingFallEvent event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide() && isBrutalSprintActive(player)) {
            int karma = player.getPersistentData().getIntOr("wereworld_karma", 0);
            float mult = (karma < 0) ? 0.70F : 0.85F;
            event.setDamageMultiplier(event.getDamageMultiplier() * mult);
        }
    }

    @SubscribeEvent
    public static void onAttackEntity(net.neoforged.neoforge.event.entity.player.AttackEntityEvent event) {
        if (isBrutalSprintActive(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRightClickItem(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem event) {
        if (isBrutalSprintActive(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock event) {
        if (isBrutalSprintActive(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onEntityInteract(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract event) {
        if (isBrutalSprintActive(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLeftClickBlock(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock event) {
        if (isBrutalSprintActive(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onItemUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide()) {
            var data = player.getPersistentData();
            if (data.getBooleanOr("wereworld_lycanthrope", false)) {
                int karma = data.getIntOr("wereworld_karma", 0);
                boolean ctrlActive = karma >= 0;
                boolean wildActive = karma <= 0;
                int wildMult = (karma < 0) ? 2 : 1;
                int controlLevel = data.getIntOr("wereworld_control_level", 0);
                int wildLevel = data.getIntOr("wereworld_wild_level", 0);
                ItemStack food = event.getItem();
                FoodProperties props = food.get(DataComponents.FOOD);

                if (props != null) {
                    // Control Nivel >= 25: Consumir cualquier alimento sin penalización,
                    // aportando la mitad a la barra de hambre y conservando la saturación igual.
                    if (ctrlActive && controlLevel >= 25) {
                        int nutrition = props.nutrition();
                        int halfReduction = nutrition - (nutrition / 2);
                        if (halfReduction > 0) {
                            player.getFoodData().setFoodLevel(Math.max(0, player.getFoodData().getFoodLevel() - halfReduction));
                        }
                        // Limpiar penalizaciones negativas típicas de alimentos (carne podrida, pollo crudo, patata venenosa, etc.)
                        player.removeEffect(MobEffects.HUNGER);
                        player.removeEffect(MobEffects.POISON);
                        player.removeEffect(MobEffects.NAUSEA);
                    }

                    // Salvaje Niveles 50 a 100: Dieta de Carnívoro Estricto (acepta carnes y recetas con productos animales)
                    if (wildActive && wildLevel >= 50) {
                        boolean isMeat = player.level() instanceof ServerLevel serverLevel
                                && AnimalFoodValidator.isAnimalDerivedFood(serverLevel, food);

                        int mod = wildLevel - 49;
                        if (isMeat) {
                            player.getFoodData().setSaturation(player.getFoodData().getSaturationLevel() + mod * wildMult);
                        } else if (!(ctrlActive && controlLevel >= 25)) {
                            // Solo penalizar comida no-carne si NO posee el bono activo de Control Nivel 25
                            player.getFoodData().setFoodLevel(Math.max(0, player.getFoodData().getFoodLevel() - mod));
                            player.getFoodData().setSaturation(Math.max(0, player.getFoodData().getSaturationLevel() - mod));
                            player.sendSystemMessage(
                                    Component.translatable("message.wereworld.carnivore_rejects_food"));
                        }
                    }
                }
            }
        }
    }
}
