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
                int wildLevel = data.getIntOr("wereworld_wild_level", 0);

                // Salvaje Nivel >= 5: +8% de daño a todas las entidades
                if (wildLevel >= 5) {
                    event.setAmount(event.getAmount() * 1.08F);
                }

                // Salvaje Niveles 25 a 45: +1% de daño por cada punto de vida faltante
                if (wildLevel >= 25) {
                    float missingHp = player.getMaxHealth() - player.getHealth();
                    if (missingHp > 0) {
                        float bonus = Math.min(0.45F, missingHp * 0.01F);
                        event.setAmount(event.getAmount() * (1.0F + bonus));
                    }
                }

                // Salvaje Nivel >= 15: 5% de robo de vida
                if (wildLevel >= 15) {
                    player.heal(event.getAmount() * 0.05F);
                }
            }
        }

        // 2. Efectos cuando la víctima es el jugador licántropo
        if (event.getEntity() instanceof Player player && !player.level().isClientSide()) {
            var data = player.getPersistentData();
            if (data.getBooleanOr("wereworld_lycanthrope", false)) {
                int controlLevel = data.getIntOr("wereworld_control_level", 0);

                // Control Nivel >= 10: Reduce daño recibido por mobs hostiles 2% por cada uno en radio a 20 bloques (máx 60%)
                if (controlLevel >= 10 && event.getSource().getEntity() instanceof Enemy) {
                    AABB box = player.getBoundingBox().inflate(20.0);
                    var enemies = player.level().getEntitiesOfClass(LivingEntity.class, box,
                            e -> e instanceof Enemy && e.isAlive());
                    int count = enemies.size();
                    if (count > 0) {
                        float reduction = Math.min(0.60F, count * 0.02F);
                        event.setAmount(event.getAmount() * (1.0F - reduction));
                    }
                }

                // Control Niveles 20 a 45: Reducción de daño según hora del día (mín 1% mediodía/medianoche, máx 12% amanecer/atardecer)
                if (controlLevel >= 20) {
                    long dayTime = player.level().getOverworldClockTime() % 24000L;
                    long distToEquinox = Math.min(Math.abs(dayTime - 0),
                            Math.min(Math.abs(dayTime - 12000), Math.abs(dayTime - 24000)));
                    float factor = Math.max(0.0F, 1.0F - ((float) distToEquinox / 6000.0F));
                    float reduction = 0.01F + (0.11F * factor);
                    event.setAmount(event.getAmount() * (1.0F - reduction));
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

        int controlLevel = data.getIntOr("wereworld_control_level", 0);
        int wildLevel = data.getIntOr("wereworld_wild_level", 0);

        // Control Nivel >= 15: Regeneración I cuando la vida es inferior al 10%
        if (controlLevel >= 15 && player.getHealth() < player.getMaxHealth() * 0.10F) {
            if (!player.hasEffect(MobEffects.REGENERATION)) {
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 40, 0));
            }
        }

        // Salvaje Nivel >= 20: Regeneración según enemigos en 10 metros (máx 1 PV cada 2 ticks)
        if (wildLevel >= 20 && player.getHealth() < player.getMaxHealth()) {
            AABB box = player.getBoundingBox().inflate(10.0);
            var enemies = player.level().getEntitiesOfClass(LivingEntity.class, box,
                    e -> e instanceof Enemy && e.isAlive());
            int count = enemies.size();
            if (count > 0) {
                int interval = Math.max(2, 20 - count * 2);
                if (player.tickCount % interval == 0) {
                    player.heal(1.0F);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onItemUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide()) {
            var data = player.getPersistentData();
            if (data.getBooleanOr("wereworld_lycanthrope", false)) {
                int controlLevel = data.getIntOr("wereworld_control_level", 0);
                int wildLevel = data.getIntOr("wereworld_wild_level", 0);
                ItemStack food = event.getItem();
                FoodProperties props = food.get(DataComponents.FOOD);

                if (props != null) {
                    // Control Nivel >= 25: Consumir cualquier alimento sin penalización,
                    // aportando la mitad a la barra de hambre y conservando la saturación igual.
                    if (controlLevel >= 25) {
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
                    if (wildLevel >= 50) {
                        boolean isMeat = player.level() instanceof ServerLevel serverLevel
                                && AnimalFoodValidator.isAnimalDerivedFood(serverLevel, food);

                        int mod = wildLevel - 49;
                        if (isMeat) {
                            player.getFoodData().setSaturation(player.getFoodData().getSaturationLevel() + mod);
                        } else if (controlLevel < 25) {
                            // Solo penalizar comida no-carne si NO posee el bono de Control Nivel 25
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
