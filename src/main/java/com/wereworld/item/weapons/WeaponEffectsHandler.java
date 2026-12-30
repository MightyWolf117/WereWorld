package com.wereworld.item.weapons;

import com.wereworld.WereWorld;
import com.wereworld.entity.WerewolfEntity;
import com.wereworld.item.HuntingBagItem;
import com.wereworld.lycanthropy.LycanthropyManager;
import com.wereworld.registry.ModItems;
import com.wereworld.registry.ModMobEffects;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Manejador central de mecánicas de las 5 Armas Temáticas de WereWorld 2.0.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class WeaponEffectsHandler {

    private static final Identifier HUMAN_GS_SPEED = Identifier.fromNamespaceAndPath(WereWorld.MODID, "human_greatsword_slow");
    private static final Identifier HUMAN_GS_ATK_CD = Identifier.fromNamespaceAndPath(WereWorld.MODID, "human_greatsword_cd");

    private static int clientSpinCameraTicks = 0;
    private static CameraType savedCameraType = null;

    public static void triggerClientThirdPersonSpin(int ticks) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options != null) {
            if (clientSpinCameraTicks <= 0) {
                savedCameraType = mc.options.getCameraType();
            }
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            clientSpinCameraTicks = ticks;
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (clientSpinCameraTicks > 0) {
            clientSpinCameraTicks--;
            if (clientSpinCameraTicks == 0 && savedCameraType != null) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.options != null) {
                    mc.options.setCameraType(savedCameraType);
                }
                savedCameraType = null;
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        ItemStack main = sp.getMainHandItem();

        // 1. Colmillo del Lobo Primigenio: no permite objeto en la segunda mano
        if (main.is(ModItems.PRIMORDIAL_WOLF_FANG.get()) && !sp.getOffhandItem().isEmpty()) {
            ItemStack off = sp.getOffhandItem().copy();
            sp.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, ItemStack.EMPTY);
            if (!sp.getInventory().add(off)) {
                sp.spawnAtLocation((ServerLevel) sp.level(), off);
            }
            sp.sendSystemMessage(Component.translatable("message.wereworld.primordial_fang_no_offhand"), true);
        }

        // 2. Penalizaciones humanas de Espada Larga Lupina / Hoja Infernal
        boolean holdingGreatsword = main.getItem() instanceof LupineGreatswordItem;
        boolean isWerewolf = LycanthropyManager.isLycanthrope(sp) && LycanthropyManager.isTransformed(sp);

        AttributeInstance speed = sp.getAttribute(Attributes.MOVEMENT_SPEED);
        AttributeInstance atkSpeed = sp.getAttribute(Attributes.ATTACK_SPEED);
        if (speed != null) {
            speed.removeModifier(HUMAN_GS_SPEED);
            if (holdingGreatsword && !isWerewolf) {
                speed.addTransientModifier(new AttributeModifier(HUMAN_GS_SPEED, -0.50D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        }
        if (atkSpeed != null) {
            atkSpeed.removeModifier(HUMAN_GS_ATK_CD);
            if (holdingGreatsword && !isWerewolf) {
                atkSpeed.addTransientModifier(new AttributeModifier(HUMAN_GS_ATK_CD, -0.90D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        }
    }

    @SubscribeEvent
    public static void onLivingFall(LivingFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            if (sp.getMainHandItem().getItem() instanceof LupineGreatswordItem) {
                boolean isWerewolf = LycanthropyManager.isLycanthrope(sp) && LycanthropyManager.isTransformed(sp);
                if (!isWerewolf) {
                    event.setDamageMultiplier(event.getDamageMultiplier() * 2.5F);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        // Hoja del Depredador Infernal en lava -> recarga 10 cargas de Cañón Incinerador
        if (event.getEntity() instanceof ItemEntity itemEntity && !itemEntity.level().isClientSide()) {
            ItemStack stack = itemEntity.getItem();
            if (stack.is(ModItems.INFERNAL_PREDATOR_BLADE.get()) && itemEntity.isInLava()) {
                if (InfernalPredatorBladeItem.getLavaCharges(stack) < 10) {
                    InfernalPredatorBladeItem.setLavaCharges(stack, 10);
                    itemEntity.setDeltaMovement(0.0, 0.35, 0.0);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        ItemStack main = sp.getMainHandItem();
        if (main.is(ModItems.INFERNAL_PREDATOR_BLADE.get()) && sp.getAttackStrengthScale(0.5F) >= 0.99F) {
            ServerLevel sl = (ServerLevel) sp.level();
            // Barrido máximo alrededor del objetivo
            AABB sweep = event.getTarget().getBoundingBox().inflate(2.5, 1.0, 2.5);
            for (LivingEntity extra : sl.getEntitiesOfClass(LivingEntity.class, sweep,
                    e -> e.isAlive() && e != sp && e != event.getTarget())) {
                extra.igniteForSeconds(5.0F);
                extra.hurtServer(sl, sp.damageSources().playerAttack(sp), 12.0F);
            }

            // Cañón Incinerador: ráfaga de cargas ígneas hasta 10 veces
            int charges = InfernalPredatorBladeItem.getLavaCharges(main);
            if (charges > 0) {
                InfernalPredatorBladeItem.setLavaCharges(main, charges - 1);
                Vec3 look = sp.getLookAngle();
                for (int i = -1; i <= 1; i++) {
                    Vec3 dir = look.yRot(i * 0.22F);
                    var fb = new net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball(sl, sp, dir);
                    fb.setPos(sp.getX() + dir.x, sp.getEyeY() - 0.2, sp.getZ() + dir.z);
                    sl.addFreshEntity(fb);
                }
                sl.sendParticles(ParticleTypes.FLAME, sp.getX(), sp.getY() + 1.0, sp.getZ(), 18, 0.6, 0.4, 0.6, 0.05);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        if (event.getSource().getEntity() instanceof ServerPlayer sp) {
            ItemStack main = sp.getMainHandItem();
            float dmg = event.getAmount();

            // 1. Colmillo del Lobo Primigenio: +300% ataque (x4) si karma < 0
            if (main.is(ModItems.PRIMORDIAL_WOLF_FANG.get())) {
                if (sp.getPersistentData().getIntOr("wereworld_karma", 0) < 0) {
                    dmg *= 4.0F;
                }
            }

            // 2. Espada Larga Lupina / Hoja Infernal: daño base 10 en licántropo (+200% si Alfa o ataque > 80)
            if (main.getItem() instanceof LupineGreatswordItem) {
                boolean isWerewolf = LycanthropyManager.isLycanthrope(sp) && LycanthropyManager.isTransformed(sp);
                if (isWerewolf) {
                    dmg = Math.max(dmg, 10.0F);
                    boolean isAlpha = sp.getPersistentData().getBooleanOr("wereworld_is_alpha", false);
                    double totalAtk = sp.getAttributeValue(Attributes.ATTACK_DAMAGE);
                    if (isAlpha || totalAtk > 80.0) {
                        dmg *= 3.0F; // +200%
                    }
                }
                if (main.is(ModItems.INFERNAL_PREDATOR_BLADE.get())) {
                    event.getEntity().igniteForSeconds(6.0F);
                }
            }

            // 3. Garras Blindadas: x2 ataque en licántropo, sangrado y combo encadenado <= 3s
            if (main.getItem() instanceof ArmoredClawsItem) {
                boolean isWerewolf = LycanthropyManager.isLycanthrope(sp) && LycanthropyManager.isTransformed(sp);
                if (isWerewolf) {
                    dmg *= 2.0F;
                }
                if (event.getEntity() instanceof LivingEntity target) {
                    target.addEffect(new MobEffectInstance(ModMobEffects.BLEEDING, 100, 1));
                    if (sp.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.CRIMSON_SPORE, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(), 14, 0.35, 0.4, 0.35, 0.05);
                        sl.sendParticles(ParticleTypes.DAMAGE_INDICATOR, target.getX(), target.getY() + target.getBbHeight() * 0.6, target.getZ(), 6, 0.25, 0.3, 0.25, 0.08);
                    }
                    com.wereworld.network.StatusAlertPayload.send(sp, "bleeding", "✦ Sangrado Activado", 0xDC2626, 2200);
                    long now = sp.level().getGameTime();
                    String targetId = target.getStringUUID();
                    String lastId = sp.getPersistentData().getStringOr("wereworld_claws_target", "");
                    long lastTime = sp.getPersistentData().getLongOr("wereworld_claws_time", 0L);
                    int combo = 0;
                    if (targetId.equals(lastId) && (now - lastTime) <= 60L) {
                        combo = Math.min(5, sp.getPersistentData().getIntOr("wereworld_claws_combo", 0) + 1);
                        dmg *= (1.0F + 0.20F * combo);
                        if (sp.level() instanceof ServerLevel sl) {
                            sl.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + 1.0, target.getZ(), 2, 0.2, 0.2, 0.2, 0.0);
                        }
                        com.wereworld.network.StatusAlertPayload.send(sp, "claws_combo", "✦ Combo Garras x" + (combo + 1) + " (+" + (combo * 20) + "%)", 0xFB7185, 2200);
                    }
                    sp.getPersistentData().putString("wereworld_claws_target", targetId);
                    sp.getPersistentData().putLong("wereworld_claws_time", now);
                    sp.getPersistentData().putInt("wereworld_claws_combo", combo);
                }
            }
            event.setAmount(dmg);
        }
        if (event.getSource().getDirectEntity() != null
                && event.getSource().getDirectEntity().getPersistentData().getBooleanOr("wereworld_ascended_max_arrow", false)) {
            event.setAmount(event.getAmount() * 1.9F);
        }
    }

    @SubscribeEvent
    public static void onLivingDamagePre(LivingDamageEvent.Pre event) {
        LivingEntity victim = event.getEntity();
        if (victim.getPersistentData().getBooleanOr("wereworld_ignore_def_res_once", false)) {
            victim.getPersistentData().remove("wereworld_ignore_def_res_once");
            // Bypass directo de armadura/resistencia usando el daño original sin mitigación
            event.setNewDamage(Math.max(event.getNewDamage(), event.getOriginalDamage()));
        }
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof Player || !(event.getEntity().level() instanceof ServerLevel sl)) return;
        for (ItemEntity drop : event.getDrops()) {
            ItemStack stack = drop.getItem();
            if (!stack.isEmpty()) {
                HuntingBagItem.registerObservedMobDrop(stack.getItem());
            }
        }
        if (event.getSource().getEntity() instanceof ServerPlayer sp) {
            if (sp.getMainHandItem().is(ModItems.PRIMORDIAL_WOLF_FANG.get())) {
                // Saqueo x10 nativo
                List<ItemEntity> original = new ArrayList<>(event.getDrops());
                for (ItemEntity drop : original) {
                    ItemStack stack = drop.getItem();
                    if (stack.isEmpty()) continue;
                    for (int i = 0; i < 9; i++) {
                        ItemEntity extra = new ItemEntity(sl, drop.getX(), drop.getY(), drop.getZ(), stack.copy());
                        extra.setDefaultPickUpDelay();
                        event.getDrops().add(extra);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        boolean changed = false;
        var inv = sp.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (HuntingBagItem.stripLegacyMobDropTag(inv.getItem(i))) {
                changed = true;
            }
        }
        if (changed) {
            inv.setChanged();
        }
    }

    @SubscribeEvent
    public static void onContainerOpen(PlayerContainerEvent.Open event) {
        if (!(event.getEntity() instanceof ServerPlayer)) return;
        for (Slot slot : event.getContainer().slots) {
            if (HuntingBagItem.stripLegacyMobDropTag(slot.getItem())) {
                slot.setChanged();
            }
        }
    }

    @SubscribeEvent
    public static void onItemPickupPre(ItemEntityPickupEvent.Pre event) {
        if (event.getPlayer().level().isClientSide()) return;
        HuntingBagItem.stripLegacyMobDropTag(event.getItemEntity().getItem());
    }

    @SubscribeEvent
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        if (event.getLeft().is(ModItems.PRIMORDIAL_WOLF_FANG.get())) {
            if (!event.getRight().is(ModItems.WEREWOLF_BLOOD_VIAL.get())) {
                event.setCanceled(true);
            } else {
                ItemStack out = event.getLeft().copy();
                out.setDamageValue(Math.max(0, out.getDamageValue() - 250));
                event.setOutput(out);
                event.setXpCost(1);
                event.setMaterialCost(1);
            }
        }
    }

    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        ItemStack crafted = event.getCrafting();
        if (crafted.is(ModItems.ASCENDED_HUNTER_BOW.get())) {
            if (sp.experienceLevel >= 50) {
                sp.giveExperienceLevels(-50);
                sp.sendSystemMessage(Component.translatable("message.wereworld.ascended_bow_crafted"));
            } else {
                // Sin 50 niveles de XP, solo se obtiene el Arco Plateado
                crafted.setCount(0);
                ItemStack silverBow = new ItemStack(ModItems.SILVER_BOW.get());
                if (!sp.getInventory().add(silverBow)) {
                    sp.spawnAtLocation((ServerLevel) sp.level(), silverBow);
                }
                sp.sendSystemMessage(Component.translatable("message.wereworld.ascended_bow_need_xp"));
            }
        }
    }

    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel sl)) return;
        if (event.getEntity().getPersistentData().getBooleanOr("wereworld_ascended_arrow", false)) {
            if (event.getRayTraceResult() instanceof net.minecraft.world.phys.EntityHitResult ehr
                    && ehr.getEntity() instanceof LivingEntity target) {
                applySilverPoisonIfVulnerable(target);
            }
        }
    }

    @SubscribeEvent
    public static void onEntityLeave(EntityLeaveLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel sl)) return;
        if (event.getEntity() instanceof FireworkRocketEntity rocket
                && rocket.getPersistentData().getBooleanOr("wereworld_ascended_rocket", false)) {
            AABB area = rocket.getBoundingBox().inflate(5.0);
            List<LivingEntity> hits = sl.getEntitiesOfClass(LivingEntity.class, area,
                    e -> e.isAlive() && e != rocket.getOwner());
            int count = Math.min(5, hits.size());
            float mult = (float) Math.pow(2.0, Math.max(1, count) - 1);
            for (int i = 0; i < count; i++) {
                LivingEntity target = hits.get(i);
                applySilverPoisonIfVulnerable(target);
                target.hurtServer(sl, rocket.damageSources().fireworks(rocket, rocket.getOwner()), 10.0F * mult);
            }
        }
    }

    private static void applySilverPoisonIfVulnerable(LivingEntity target) {
        if (target.is(EntityTypeTags.UNDEAD) || target instanceof WerewolfEntity) {
            target.addEffect(new MobEffectInstance(ModMobEffects.SILVER_POISON, 200, 4));
        }
    }
}
