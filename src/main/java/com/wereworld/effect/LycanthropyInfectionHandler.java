package com.wereworld.effect;

import com.wereworld.lycanthropy.LycanthropyManager;
import com.wereworld.registry.ModMobEffects;
import com.wereworld.registry.ModPotions;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = "wereworld")
public class LycanthropyInfectionHandler {
    private static final Identifier HEALTH_PENALTY_MODIFIER_ID = Identifier.fromNamespaceAndPath("wereworld", "infection_death_health_penalty");
    private static final String DRINK_COUNT_TAG = "LycanthropyResistanceDrinks";
    private static final String PENALTY_TICKS_TAG = "InfectionHealthPenaltyTicks";
    private static final String PENALTY_AMOUNT_TAG = "InfectionHealthPenaltyAmount";

    @SubscribeEvent
    public static void onItemUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide()) {
            ItemStack stack = event.getItem();

            // Detectar si el jugador bebió una Poción de Resistencia a la Licantropía
            if (isResistancePotion(stack)) {
                if (player.hasEffect(ModMobEffects.LYCANTHROPY_INFECTION)) {
                    int drinks = player.getPersistentData().getInt(DRINK_COUNT_TAG).orElse(0) + 1;

                    if (drinks >= 2) {
                        // Cura completa de la infección
                        player.removeEffect(ModMobEffects.LYCANTHROPY_INFECTION);
                        player.getPersistentData().remove(DRINK_COUNT_TAG);

                        // Aplica debilidad durante 30 minutos (36,000 ticks) debido al shock de la cura
                        player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 36000, 0));

                        player.sendSystemMessage(Component.translatable("message.wereworld.infection_purged"));
                        player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 1.0F, 1.0F);
                    } else {
                        player.getPersistentData().putInt(DRINK_COUNT_TAG, drinks);
                        player.sendSystemMessage(Component.translatable("message.wereworld.resistance_potion_half"));
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (event.getEntity() instanceof Player player
                && LycanthropyManager.isLycanthrope(player)
                && event.getEffectInstance().getEffect().value() == ModMobEffects.LYCANTHROPY_INFECTION.get()) {
            // Un jugador que ya es licántropo es inmune a recibir nuevamente el efecto de infección
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide()) {
            if (!LycanthropyManager.isLycanthrope(player) && player.hasEffect(ModMobEffects.LYCANTHROPY_INFECTION)) {
                int brokenPieces = 0;

                // 1. Herramientas en la barra rápida (slots 0 a 8)
                for (int slot = 0; slot < 9; slot++) {
                    ItemStack stack = player.getInventory().getItem(slot);
                    if (!stack.isEmpty() && stack.isDamageableItem()) {
                        if (damageEquipmentByHalf(stack)) {
                            brokenPieces++;
                        }
                    }
                }

                // 2. Mano secundaria
                ItemStack offhand = player.getItemBySlot(EquipmentSlot.OFFHAND);
                if (!offhand.isEmpty() && offhand.isDamageableItem()) {
                    if (damageEquipmentByHalf(offhand)) {
                        brokenPieces++;
                    }
                }

                // 3. Armadura equipada
                for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                    ItemStack armor = player.getItemBySlot(slot);
                    if (!armor.isEmpty() && armor.isDamageableItem()) {
                        if (damageEquipmentByHalf(armor)) {
                            brokenPieces++;
                        }
                    }
                }

                // Si alguna pieza se rompió, aplicar penalización de vida máxima durante 30 minutos (máximo 19 puntos)
                if (brokenPieces > 0) {
                    int existingPenalty = player.getPersistentData().getInt(PENALTY_AMOUNT_TAG).orElse(0);
                    int newPenalty = Math.min(19, existingPenalty + brokenPieces);

                    player.getPersistentData().putInt(PENALTY_AMOUNT_TAG, newPenalty);
                    player.getPersistentData().putInt(PENALTY_TICKS_TAG, 36000); // 30 minutos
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

        // 1. Manejo del final de la infección y transformación
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            // Si ya es licántropo, limpiar cualquier infección o transformación pendiente residual sin reiniciar progreso
            if (LycanthropyManager.isLycanthrope(serverPlayer)) {
                serverPlayer.getPersistentData().remove("wereworld_pending_transformation");
                if (serverPlayer.hasEffect(ModMobEffects.LYCANTHROPY_INFECTION)) {
                    serverPlayer.removeEffect(ModMobEffects.LYCANTHROPY_INFECTION);
                }
            } else {
                // Caso A: El jugador tiene la transformación en espera y regresa al Overworld
                if (serverPlayer.level().dimension() == net.minecraft.world.level.Level.OVERWORLD) {
                    if (serverPlayer.getPersistentData().getBooleanOr("wereworld_pending_transformation", false)) {
                        LycanthropyManager.executeTransformation(serverPlayer);
                    }
                }

                // Caso B: El efecto de infección llega a su fin (<= 2 ticks)
                if (serverPlayer.hasEffect(ModMobEffects.LYCANTHROPY_INFECTION)) {
                    MobEffectInstance inf = serverPlayer.getEffect(ModMobEffects.LYCANTHROPY_INFECTION);
                    if (inf != null && inf.getDuration() <= 2) {
                        serverPlayer.removeEffect(ModMobEffects.LYCANTHROPY_INFECTION);

                        if (serverPlayer.level().dimension() == net.minecraft.world.level.Level.OVERWORLD) {
                            LycanthropyManager.executeTransformation(serverPlayer);
                        } else {
                            // En Nether o End: queda en espera
                            serverPlayer.getPersistentData().putBoolean("wereworld_pending_transformation", true);
                            serverPlayer.sendSystemMessage(Component.translatable("message.wereworld.curse_suppressed_dimension"));
                        }
                    }
                }
            }
        }

        // 2. Penalización de vida máxima por muerte
        if (player.tickCount % 20 == 0) {
            int penaltyTicks = player.getPersistentData().getInt(PENALTY_TICKS_TAG).orElse(0);
            var maxHealthAttr = player.getAttribute(Attributes.MAX_HEALTH);

            if (penaltyTicks > 0) {
                penaltyTicks -= 20;
                player.getPersistentData().putInt(PENALTY_TICKS_TAG, penaltyTicks);

                int penaltyAmount = player.getPersistentData().getInt(PENALTY_AMOUNT_TAG).orElse(1);
                if (maxHealthAttr != null) {
                    maxHealthAttr.removeModifier(HEALTH_PENALTY_MODIFIER_ID);
                    maxHealthAttr.addPermanentModifier(new AttributeModifier(
                            HEALTH_PENALTY_MODIFIER_ID,
                            -penaltyAmount,
                            AttributeModifier.Operation.ADD_VALUE
                    ));
                }
            } else if (maxHealthAttr != null && maxHealthAttr.hasModifier(HEALTH_PENALTY_MODIFIER_ID)) {
                maxHealthAttr.removeModifier(HEALTH_PENALTY_MODIFIER_ID);
                player.getPersistentData().remove(PENALTY_AMOUNT_TAG);
                player.getPersistentData().remove(PENALTY_TICKS_TAG);
                player.sendSystemMessage(Component.translatable("message.wereworld.infection_penalty_recovered"));
            }
        }
    }

    private static boolean damageEquipmentByHalf(ItemStack stack) {
        int maxDamage = stack.getMaxDamage();
        int currentDamage = stack.getDamageValue();
        int remainingDurability = maxDamage - currentDamage;
        int penalty = Math.max(1, remainingDurability / 2);
        int newDamage = currentDamage + penalty;

        if (newDamage >= maxDamage) {
            stack.setCount(0); // Destruye el objeto
            return true;
        } else {
            stack.setDamageValue(newDamage);
            return false;
        }
    }

    private static boolean isResistancePotion(ItemStack stack) {
        if (!stack.is(Items.POTION)) return false;
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        if (contents == null || contents.potion().isEmpty()) return false;
        var p = contents.potion().get().value();
        return p == ModPotions.LYCANTHROPY_RESISTANCE.get()
                || p == ModPotions.LONG_LYCANTHROPY_RESISTANCE.get()
                || p == ModPotions.STRONG_LYCANTHROPY_RESISTANCE.get()
                || p == ModPotions.ULTRA_LYCANTHROPY_RESISTANCE.get();
    }
}
