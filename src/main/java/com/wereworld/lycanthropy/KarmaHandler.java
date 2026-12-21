package com.wereworld.lycanthropy;

import com.wereworld.WereWorld;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.feline.Ocelot;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = WereWorld.MODID)
public class KarmaHandler {

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof Player player && !player.level().isClientSide()) {
            var data = player.getPersistentData();
            if (data.getBooleanOr("wereworld_lycanthrope", false)) {
                LivingEntity victim = event.getEntity();
                int currentKarma = data.getIntOr("wereworld_karma", 0);

                boolean unleashed = com.wereworld.worldgen.LunarPortalManager.isUnleashedBeastActive(player);
                boolean inLunar = player.level().dimension().equals(com.wereworld.worldgen.ModDimensions.LUNAR_DEPTHS_LEVEL);

                if (victim instanceof Enemy) {
                    // Mob hostil eliminado: +2 karma (bloqueado en dimensión lunar o 10:1 si karma < 0 con Bestia Liberada)
                    int gain = 2;
                    if (unleashed && inLunar) {
                        gain = 0;
                    } else if (unleashed && currentKarma < 0) {
                        gain = (player.getRandom().nextFloat() < 0.2F) ? 1 : 0; // 10:1 respecto a +2 (media +0.2)
                    }
                    int newKarma = currentKarma + gain;
                    if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
                        LycanthropyManager.setKarma(sp, newKarma);
                    } else {
                        data.putInt("wereworld_karma", newKarma);
                    }

                    // Contador de muertes para evolución (incremental para no sobrescribir puntos gastados)
                    int kills = data.getIntOr("wereworld_kill_count", 0) + 1;
                    data.putInt("wereworld_kill_count", kills);
                    if (kills % 100 == 0) {
                        data.putInt("wereworld_evolution_points", data.getIntOr("wereworld_evolution_points", 0) + 1);
                    }
                } else if (victim instanceof Animal || victim instanceof Villager) {
                    // Mob pacífico/amistoso eliminado: -2 karma (-20 si karma < 0 con Bestia Liberada)
                    int loss = (unleashed && currentKarma < 0) ? 20 : 2;
                    int newKarma = currentKarma - loss;
                    if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
                        LycanthropyManager.setKarma(sp, newKarma);
                    } else {
                        data.putInt("wereworld_karma", newKarma);
                    }

                    // Al tener Karma negativo (< -100): 20% probabilidad de obtener esmeraldas al matar aldeanos
                    if (victim instanceof Villager && newKarma < -100) {
                        if (victim.getRandom().nextFloat() < 0.20F && victim.level() instanceof ServerLevel sl) {
                            victim.spawnAtLocation(sl, new ItemStack(Items.EMERALD, 1 + victim.getRandom().nextInt(3)));
                        }
                    }
                }

                if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
                    LycanthropyManager.syncToClient(sp);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) {
            return;
        }

        var data = player.getPersistentData();
        if (data.getBooleanOr("wereworld_lycanthrope", false)) {
            int karma = data.getIntOr("wereworld_karma", 0);
            boolean isTransformed = data.getBooleanOr("wereworld_transformed", false);
            var target = event.getTarget();

            // 1. Aldeanos rehúsan tradear con karma negativo en forma licántropa
            if (target instanceof Villager && karma < -100 && isTransformed) {
                event.setCanceled(true);
                player.sendSystemMessage(Component.translatable("message.wereworld.villager_fears_evil"));
                return;
            }

            // 2. Gatos y ocelotes no pueden ser domesticados con karma negativo
            if ((target instanceof Cat || target instanceof Ocelot) && karma < -100) {
                event.setCanceled(true);
                player.sendSystemMessage(Component.translatable("message.wereworld.feline_rejects"));
                return;
            }

            // 3. Lobos salvajes se domestican al primer intento con karma positivo (> 100)
            if (target instanceof Wolf wolf && karma > 100 && !wolf.isTame()) {
                ItemStack held = event.getItemStack();
                if (held.is(Items.BONE) || held.is(Items.BEEF) || held.is(Items.PORKCHOP) || held.is(Items.CHICKEN) || held.is(Items.MUTTON)) {
                    event.setCanceled(true);
                    if (!player.isCreative()) {
                        held.shrink(1);
                    }
                    wolf.tame(player);
                    wolf.level().broadcastEntityEvent(wolf, (byte) 7); // Partículas de corazones
                    player.sendSystemMessage(Component.translatable("message.wereworld.wolf_joins_pack"));
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPetLethalDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim instanceof TamableAnimal pet && pet.isTame() && pet.getOwner() instanceof Player owner && !owner.level().isClientSide()) {
            int karma = owner.getPersistentData().getIntOr("wereworld_karma", 0);
            if (karma > 100 && owner.distanceTo(pet) <= 100.0F) {
                // Si el daño recibido es letal para la mascota
                if (event.getAmount() >= pet.getHealth()) {
                    event.setCanceled(true);
                    pet.setHealth(Math.max(1.0F, pet.getHealth()));
                    owner.hurtServer((ServerLevel) owner.level(), event.getSource(), event.getAmount());
                    owner.sendSystemMessage(Component.translatable("message.wereworld.pet_damage_absorbed"));
                    owner.level().playSound(null, owner.blockPosition(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || player.tickCount % 20 != 0) {
            return;
        }

        var data = player.getPersistentData();
        int karma = data.getIntOr("wereworld_karma", 0);

        // 0. Hostilidad permanente de Golems de Hierro con karma negativo (< 0) en todo momento
        if (karma < 0 && !player.isCreative() && !player.isSpectator() && player.level() instanceof ServerLevel sl) {
            AABB searchBox = player.getBoundingBox().inflate(20.0);
            var golems = sl.getEntitiesOfClass(IronGolem.class, searchBox);
            for (IronGolem golem : golems) {
                if (golem.getTarget() != player) {
                    golem.setTarget(player);
                }
            }
        }

        if (!data.getBooleanOr("wereworld_lycanthrope", false)) {
            return;
        }

        // 1. Ofrendas periódicas de aldeanos con karma positivo (cada ~120s = 2400 ticks)
        if (karma > 100 && player.tickCount % 2400 == 0 && player.level() instanceof ServerLevel sl) {
            AABB searchBox = player.getBoundingBox().inflate(16.0);
            var villagers = sl.getEntitiesOfClass(Villager.class, searchBox);
            if (!villagers.isEmpty()) {
                Villager gifter = villagers.get(sl.getRandom().nextInt(villagers.size()));
                ItemStack[] gifts = {
                        new ItemStack(Items.EMERALD, 1 + sl.getRandom().nextInt(2)),
                        new ItemStack(Items.BREAD, 2 + sl.getRandom().nextInt(3)),
                        new ItemStack(Items.APPLE, 1 + sl.getRandom().nextInt(2)),
                        new ItemStack(Items.COOKIE, 3 + sl.getRandom().nextInt(4)),
                        new ItemStack(Items.PUMPKIN_PIE, 1),
                        new ItemStack(Items.POPPY, 1)
                };
                ItemStack gift = gifts[sl.getRandom().nextInt(gifts.length)];
                gifter.spawnAtLocation(sl, gift);
                sl.playSound(null, gifter.blockPosition(), SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, 1.0F, 1.0F);
                player.sendSystemMessage(Component.translatable("message.wereworld.villager_gift"));
            }
        }
    }
}
