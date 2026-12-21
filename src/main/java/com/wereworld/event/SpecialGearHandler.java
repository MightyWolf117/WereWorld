package com.wereworld.event;

import com.wereworld.WereWorld;
import com.wereworld.registry.ModItems;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = WereWorld.MODID)
public class SpecialGearHandler {

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) {
            return;
        }

        // ========================================================
        // 1. EFECTO DE PURIFICACIÓN DE LA PLATA (SILVER PURIFICATION)
        // ========================================================
        // Solo escanear inventario si existen efectos activos (evita recorrer 14 slots cada tick)
        if (player.tickCount % 5 == 0 && !player.getActiveEffects().isEmpty() && hasSilverGear(player)) {
            boolean keepLycanNv = player.getPersistentData().getBooleanOr("wereworld_lycanthrope", false)
                    && player.getPersistentData().getBooleanOr("wereworld_transformed", false);
            var activeCopy = new java.util.ArrayList<>(player.getActiveEffects());
            for (MobEffectInstance inst : activeCopy) {
                if (keepLycanNv && inst.getEffect().equals(MobEffects.NIGHT_VISION)) {
                    continue;
                }
                player.removeEffect(inst.getEffect());
            }
            if (player.tickCount % 20 == 0 && player.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0, player.getZ(), 2, 0.2, 0.3, 0.2, 0.02);
            }
        }

        // ========================================================
        // 2. EXCLUSIVIDAD DE ARMADURA DE WOLFITA PARA LICÁNTROPOS TRANSFORMADOS
        // ========================================================
        if (player.tickCount % 5 == 0
                && player.getPersistentData().getBooleanOr("wereworld_lycanthrope", false)
                && player.getPersistentData().getBooleanOr("wereworld_transformed", false)) {
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack armor = player.getItemBySlot(slot);
                if (!armor.isEmpty() && !isWolfiteArmor(armor) && !isWerewolfLightArmorPiece(armor)) {
                    player.setItemSlot(slot, ItemStack.EMPTY);
                    if (!player.getInventory().add(armor) && player.level() instanceof ServerLevel sl) {
                        player.spawnAtLocation(sl, armor);
                    }
                    player.sendSystemMessage(Component.translatable("message.wereworld.armor_rejected"));
                    player.level().playSound(null, player.blockPosition(), SoundEvents.ARMOR_EQUIP_GENERIC.value(), SoundSource.PLAYERS, 1.0F, 0.7F);
                }
            }
        }

        // ========================================================
        // 3. GUERRA INTERNA: REGENERACIÓN PASIVA CADA MINUTO (60s = 1200 ticks)
        // ========================================================
        if (player.tickCount % 1200 == 0) {
            ItemStack mainHand = player.getMainHandItem();
            if (isWolfiteTool(mainHand)) {
                int bonusTicks = player.getPersistentData().getInt("wereworld_internal_war_bonus").orElse(0);
                int totalDuration = 100 + bonusTicks; // 100 ticks = 5s base
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, totalDuration, 1)); // Regeneración II
                if (player.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, player.getX(), player.getY() + 1.0, player.getZ(), 8, 0.2, 0.3, 0.2, 0.03);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        // ========================================================
        // 3b. ARMADURA DE PLATA: REDUCCIÓN DE DAÑO RECIBIDO (10% por pieza, +5% extra por pieza vs licántropos)
        // ========================================================
        int silverPieces = countSilverArmorPieces(player);
        if (silverPieces > 0) {
            float reduction = silverPieces * 0.10F;
            Entity attacker = event.getSource().getEntity();
            if (attacker != null && (attacker.getType().getDescriptionId().contains("werewolf")
                    || attacker.getPersistentData().getBooleanOr("wereworld_transformed", false))) {
                reduction += silverPieces * 0.05F;
            }
            event.setAmount(event.getAmount() * Math.max(0.10F, 1.0F - reduction));
        }

        // ========================================================
        // 4. ARMADURA DE ACERO: REDUCCIÓN DEL 30% DE EXPLOSIONES (SET COMPLETO)
        // ========================================================
        if (isFullSteelArmor(player)) {
            if (event.getSource().is(DamageTypeTags.IS_EXPLOSION)) {
                event.setAmount(event.getAmount() * 0.70F);
                if (player.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.SMOKE, player.getX(), player.getY() + 1.0, player.getZ(), 6, 0.2, 0.2, 0.2, 0.05);
                }
            }
        }

        // ========================================================
        // 5. ARMADURA DE WOLFITA: INMORTALIDAD ANTE EXPLOSIÓN (1 VEZ CADA HORA)
        // ========================================================
        if (isFullWolfiteArmor(player)) {
            if (event.getSource().is(DamageTypeTags.IS_EXPLOSION)) {
                if (event.getAmount() >= player.getHealth()) {
                    long now = player.level().getGameTime();
                    long lastSave = player.getPersistentData().getLong("wereworld_wolfite_explosion_save").orElse(0L);
                    // 60 minutos = 72,000 ticks
                    if (lastSave == 0L || (now - lastSave) >= 72000L) {
                        player.getPersistentData().putLong("wereworld_wolfite_explosion_save", now);
                        event.setAmount(Math.max(0.0F, player.getHealth() - 2.0F)); // Lo deja con 2 PV (1 corazón)
                        player.sendSystemMessage(Component.translatable("message.wereworld.wolfite_saved_explosion"));
                        player.level().playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 0.8F);
                        if (player.level() instanceof ServerLevel sl) {
                            sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, player.getX(), player.getY() + 1.0, player.getZ(), 1, 0, 0, 0, 0);
                            sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, player.getX(), player.getY() + 1.0, player.getZ(), 20, 0.5, 0.5, 0.5, 0.1);
                        }
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLivingKnockBack(LivingKnockBackEvent event) {
        // ========================================================
        // 6. ARMADURA DE WOLFITA: EMPUJE REDUCIDO A CERO (SET COMPLETO)
        // ========================================================
        if (event.getEntity() instanceof Player player) {
            if (isFullWolfiteArmor(player)) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        // ========================================================
        // 7. GUERRA INTERNA: ASESINATO DE ENTIDADES NEUTRALES O AMISTOSAS
        // ========================================================
        if (event.getSource().getEntity() instanceof Player player) {
            ItemStack mainHand = player.getMainHandItem();
            if (isWolfiteTool(mainHand)) {
                LivingEntity victim = event.getEntity();
                boolean isHostile = victim instanceof Enemy
                        || victim.getType().getDescriptionId().contains("werewolf")
                        || victim.getPersistentData().contains("wereworld_lycanthrope");

                if (!isHostile) {
                    // +5 segundos = 100 ticks
                    int currentBonus = player.getPersistentData().getInt("wereworld_internal_war_bonus").orElse(0);
                    player.getPersistentData().putInt("wereworld_internal_war_bonus", currentBonus + 100);
                    player.sendSystemMessage(Component.translatable("message.wereworld.internal_war_fed"));
                    if (player.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.SOUL, victim.getX(), victim.getY() + 0.5, victim.getZ(), 5, 0.2, 0.2, 0.2, 0.02);
                    }
                }
            }
        }
    }

    // ========================================================
    // MÉTODOS DE COMPROBACIÓN DE EQUIPO
    // ========================================================
    private static boolean hasSilverGear(Player player) {
        // Hotbar (ranuras 0 a 8)
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && isSilverItem(stack)) {
                return true;
            }
        }
        // Mano secundaria
        if (isSilverItem(player.getOffhandItem())) {
            return true;
        }
        // Armadura
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (isSilverItem(player.getItemBySlot(slot))) {
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void onLivingChangeTarget(LivingChangeTargetEvent event) {
        if (event.getEntity() instanceof com.wereworld.entity.WerewolfEntity werewolf
                && !(werewolf instanceof com.wereworld.entity.NyxarBossEntity)
                && event.getNewAboutToBeSetTarget() instanceof Player player
                && hasFullWerewolfLightArmor(player)
                && werewolf.getLastHurtByMob() != player) {
            event.setCanceled(true);
        }
    }

    private static int countSilverArmorPieces(Player player) {
        int count = 0;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.is(ModItems.SILVER_HELMET.get())
                    || stack.is(ModItems.SILVER_CHESTPLATE.get())
                    || stack.is(ModItems.SILVER_LEGGINGS.get())
                    || stack.is(ModItems.SILVER_BOOTS.get())) {
                count++;
            }
        }
        return count;
    }

    private static boolean isSilverItem(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return stack.is(ModItems.SILVER_SWORD.get())
                || stack.is(ModItems.SILVER_PICKAXE.get())
                || stack.is(ModItems.SILVER_AXE.get())
                || stack.is(ModItems.SILVER_SHOVEL.get())
                || stack.is(ModItems.SILVER_HOE.get())
                || stack.is(ModItems.SILVER_HELMET.get())
                || stack.is(ModItems.SILVER_CHESTPLATE.get())
                || stack.is(ModItems.SILVER_LEGGINGS.get())
                || stack.is(ModItems.SILVER_BOOTS.get());
    }

    private static boolean isWolfiteTool(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return stack.is(ModItems.WOLFITE_SWORD.get())
                || stack.is(ModItems.WOLFITE_PICKAXE.get())
                || stack.is(ModItems.WOLFITE_AXE.get())
                || stack.is(ModItems.WOLFITE_SHOVEL.get())
                || stack.is(ModItems.WOLFITE_HOE.get());
    }

    private static boolean isWolfiteArmor(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return stack.is(ModItems.WOLFITE_HELMET.get())
                || stack.is(ModItems.WOLFITE_CHESTPLATE.get())
                || stack.is(ModItems.WOLFITE_LEGGINGS.get())
                || stack.is(ModItems.WOLFITE_BOOTS.get())
                || stack.is(ModItems.TRUE_WOLFITE_HELMET.get())
                || stack.is(ModItems.TRUE_WOLFITE_CHESTPLATE.get())
                || stack.is(ModItems.TRUE_WOLFITE_LEGGINGS.get())
                || stack.is(ModItems.TRUE_WOLFITE_BOOTS.get());
    }

    private static boolean isFullSteelArmor(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.STEEL_HELMET.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.STEEL_CHESTPLATE.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.STEEL_LEGGINGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.STEEL_BOOTS.get());
    }

    private static boolean isFullWolfiteArmor(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.WOLFITE_HELMET.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.WOLFITE_CHESTPLATE.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.WOLFITE_LEGGINGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.WOLFITE_BOOTS.get());
    }

    public static boolean isWerewolfLightArmorPiece(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return stack.is(ModItems.WEREWOLF_LIGHT_HELMET.get())
                || stack.is(ModItems.WEREWOLF_LIGHT_CHESTPLATE.get())
                || stack.is(ModItems.WEREWOLF_LIGHT_LEGGINGS.get())
                || stack.is(ModItems.WEREWOLF_LIGHT_BOOTS.get())
                || stack.is(ModItems.ICE_PHASE0_HELMET.get())
                || stack.is(ModItems.ICE_PHASE0_CHESTPLATE.get())
                || stack.is(ModItems.ICE_PHASE0_LEGGINGS.get())
                || stack.is(ModItems.ICE_PHASE0_BOOTS.get())
                || stack.is(ModItems.INFERNAL_GUARDIAN_HELMET.get())
                || stack.is(ModItems.INFERNAL_GUARDIAN_CHESTPLATE.get())
                || stack.is(ModItems.INFERNAL_GUARDIAN_LEGGINGS.get())
                || stack.is(ModItems.INFERNAL_GUARDIAN_BOOTS.get())
                || stack.is(ModItems.LUPINE_SAMURAI_HELMET.get())
                || stack.is(ModItems.LUPINE_SAMURAI_CHESTPLATE.get())
                || stack.is(ModItems.LUPINE_SAMURAI_LEGGINGS.get())
                || stack.is(ModItems.LUPINE_SAMURAI_BOOTS.get());
    }

    public static int countWerewolfLightArmorPieces(Player player) {
        int count = 0;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (isWerewolfLightArmorPiece(player.getItemBySlot(slot))) {
                count++;
            }
        }
        return count;
    }

    public static boolean hasFullWerewolfLightArmor(Player player) {
        return countWerewolfLightArmorPieces(player) == 4;
    }
}
