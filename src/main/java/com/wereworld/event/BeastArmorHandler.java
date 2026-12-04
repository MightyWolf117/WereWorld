package com.wereworld.event;

import com.wereworld.WereWorld;
import com.wereworld.entity.ThrownCursedAxeEntity;
import com.wereworld.entity.ThrownGreatswordEntity;
import com.wereworld.entity.ThrownHarvesterScytheEntity;
import com.wereworld.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = WereWorld.MODID)
public class BeastArmorHandler {

    private static final Identifier SAMURAI_REACH_ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "samurai_reach_2x");
    private static final Identifier SAMURAI_ATK_SPEED_ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "samurai_atk_speed_2x");
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    public static boolean hasFullIcePhase0(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.ICE_PHASE0_HELMET.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.ICE_PHASE0_CHESTPLATE.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.ICE_PHASE0_LEGGINGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.ICE_PHASE0_BOOTS.get());
    }

    public static boolean hasFullInfernalGuardian(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.INFERNAL_GUARDIAN_HELMET.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.INFERNAL_GUARDIAN_CHESTPLATE.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.INFERNAL_GUARDIAN_LEGGINGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.INFERNAL_GUARDIAN_BOOTS.get());
    }

    public static boolean hasFullLupineSamurai(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.LUPINE_SAMURAI_HELMET.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.LUPINE_SAMURAI_CHESTPLATE.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.LUPINE_SAMURAI_LEGGINGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.LUPINE_SAMURAI_BOOTS.get());
    }

    private static int getRemainingDurability(ItemStack stack) {
        return Math.max(0, stack.getMaxDamage() - stack.getDamageValue());
    }

    private static void damageArmorCapped(ItemStack stack, int amount, int minRemaining) {
        if (!stack.isDamageableItem() || amount <= 0) return;
        int maxAllowedDamage = Math.max(0, stack.getMaxDamage() - minRemaining);
        int nextDamage = Math.min(maxAllowedDamage, stack.getDamageValue() + amount);
        stack.setDamageValue(nextDamage);
    }

    private static boolean isInfernalThornsActive(Player player) {
        if (!hasFullInfernalGuardian(player)) return false;
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            if (getRemainingDurability(player.getItemBySlot(slot)) <= 20) {
                return false;
            }
        }
        return true;
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        ServerLevel sl = (ServerLevel) sp.level();

        // 1. Hielo Fase 0: congela agua bajo los pies al caminar (solo si se mueve o está en agua, cada 2 ticks)
        if (hasFullIcePhase0(sp) && sp.tickCount % 2 == 0
                && (sp.getDeltaMovement().horizontalDistanceSqr() > 0.0004 || sp.isInWater())) {
            BlockPos feet = sp.blockPosition();
            for (BlockPos p : BlockPos.betweenClosed(feet.offset(-2, -1, -2), feet.offset(2, -1, 2))) {
                BlockState state = sl.getBlockState(p);
                if (state.is(Blocks.WATER) && state.getFluidState().isSource() && sl.getBlockState(p.above()).isAir()) {
                    sl.setBlockAndUpdate(p, Blocks.FROSTED_ICE.defaultBlockState());
                    sl.scheduleTick(p, Blocks.FROSTED_ICE, 60);
                }
            }
        }

        // 2. Guardián Infernal: fuente de calor, derrite nieve, recarga en fuego/lava, drena fuera
        boolean infernal = hasFullInfernalGuardian(sp);
        sp.getPersistentData().putBoolean("wereworld_is_heat_source", infernal);
        if (infernal) {
            BlockPos center = sp.blockPosition();
            if (sp.tickCount % 5 == 0) {
                for (BlockPos p : BlockPos.betweenClosed(center.offset(-3, -1, -3), center.offset(3, 2, 3))) {
                    BlockState bs = sl.getBlockState(p);
                    if (bs.is(Blocks.SNOW) || bs.is(Blocks.POWDER_SNOW)) {
                        sl.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
                    } else if (bs.is(Blocks.SNOW_BLOCK)) {
                        sl.setBlockAndUpdate(p, Blocks.WATER.defaultBlockState());
                    }
                }
            }

            boolean inHeat = sp.isOnFire() || sp.isInLava();
            if (inHeat) {
                for (EquipmentSlot slot : ARMOR_SLOTS) {
                    ItemStack piece = sp.getItemBySlot(slot);
                    if (piece.isDamageableItem() && piece.getDamageValue() > 0) {
                        piece.setDamageValue(Math.max(0, piece.getDamageValue() - 4));
                    }
                }
                if (sp.tickCount % 10 == 0) {
                    sl.sendParticles(ParticleTypes.FLAME, sp.getX(), sp.getY() + 1.0, sp.getZ(), 6, 0.35, 0.5, 0.35, 0.02);
                    com.wereworld.network.StatusAlertPayload.send(sp, "infernal_recharge", "🔥 Guardián Infernal: Recargando", 0xFB923C, 1500);
                }
            } else {
                sp.getPersistentData().remove("wereworld_infernal_heat_triggered");
                if (sp.tickCount % 20 == 0) {
                    for (EquipmentSlot slot : ARMOR_SLOTS) {
                        damageArmorCapped(sp.getItemBySlot(slot), 1, 20);
                    }
                }
            }
        } else {
            sp.getPersistentData().remove("wereworld_infernal_heat_triggered");
        }

        // 3. Samurái Lupino: x2 alcance, x2 velocidad de blandido, cooldown 0 con dos espadas
        boolean samurai = hasFullLupineSamurai(sp);
        AttributeInstance reach = sp.getAttribute(Attributes.ENTITY_INTERACTION_RANGE);
        AttributeInstance atkSpeed = sp.getAttribute(Attributes.ATTACK_SPEED);
        if (reach != null) {
            boolean hasMod = reach.hasModifier(SAMURAI_REACH_ID);
            if (samurai && !hasMod) {
                reach.addTransientModifier(new AttributeModifier(SAMURAI_REACH_ID, 1.0D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            } else if (!samurai && hasMod) {
                reach.removeModifier(SAMURAI_REACH_ID);
            }
        }
        if (atkSpeed != null) {
            boolean hasMod = atkSpeed.hasModifier(SAMURAI_ATK_SPEED_ID);
            if (samurai && !hasMod) {
                atkSpeed.addTransientModifier(new AttributeModifier(SAMURAI_ATK_SPEED_ID, 1.0D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            } else if (!samurai && hasMod) {
                atkSpeed.removeModifier(SAMURAI_ATK_SPEED_ID);
            }
        }
        if (samurai && isDualWieldingSwords(sp)) {
            sp.resetAttackStrengthTicker();
        }
    }

    private static boolean isDualWieldingSwords(Player player) {
        return player.getMainHandItem().is(ItemTags.SWORDS) && player.getOffhandItem().is(ItemTags.SWORDS);
    }

    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity().level().isClientSide()) return;

        // Daño recibido por el jugador
        if (event.getEntity() instanceof ServerPlayer sp) {
            boolean isHeat = event.getSource().is(DamageTypeTags.IS_FIRE)
                    || event.getSource().is(net.minecraft.world.damagesource.DamageTypes.LAVA)
                    || event.getSource().is(net.minecraft.world.damagesource.DamageTypes.HOT_FLOOR);

            // Hielo Fase 0: inmunidad al calor/quemadura con desgaste x10
            if (isHeat && hasFullIcePhase0(sp)) {
                int wear = Math.max(10, Math.round(event.getAmount() * 10.0F));
                int perPiece = Math.max(1, wear / 4);
                for (EquipmentSlot slot : ARMOR_SLOTS) {
                    ItemStack piece = sp.getItemBySlot(slot);
                    if (piece.isDamageableItem()) {
                        piece.hurtAndBreak(perPiece, sp, slot);
                    }
                }
                sp.clearFire();
                if (sp.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.SNOWFLAKE, sp.getX(), sp.getY() + 1.0, sp.getZ(), 12, 0.4, 0.5, 0.4, 0.04);
                }
                com.wereworld.network.StatusAlertPayload.send(sp, "ice_phase0", "❄ Hielo Fase 0: Calor Bloqueado", 0x38BDF8, 2200);
                event.setCanceled(true);
                return;
            }

            // Guardián Infernal: daño único del 10% vida máxima por fuego/lava + espinas ígneas
            if (hasFullInfernalGuardian(sp)) {
                if (isHeat) {
                    if (!sp.getPersistentData().getBooleanOr("wereworld_infernal_heat_triggered", false)) {
                        sp.getPersistentData().putBoolean("wereworld_infernal_heat_triggered", true);
                        event.setAmount(sp.getMaxHealth() * 0.10F);
                    } else {
                        event.setCanceled(true);
                    }
                    return;
                }

                if (isInfernalThornsActive(sp) && event.getSource().getEntity() instanceof LivingEntity attacker && attacker != sp) {
                    ServerLevel sl = (ServerLevel) sp.level();
                    attacker.igniteForSeconds(5.0F);
                    float thornsDmg = 4.0F + sp.getMaxHealth() * 0.05F;
                    attacker.hurtServer(sl, sp.damageSources().thorns(sp), thornsDmg);
                    sl.sendParticles(ParticleTypes.FLAME, attacker.getX(), attacker.getY() + 1.0, attacker.getZ(), 12, 0.3, 0.4, 0.3, 0.05);
                    com.wereworld.network.StatusAlertPayload.send(sp, "infernal_thorns", "🔥 Espinas Ígneas Activadas", 0xF97316, 2000);
                    for (EquipmentSlot slot : ARMOR_SLOTS) {
                        damageArmorCapped(sp.getItemBySlot(slot), 8, 20);
                    }
                }
            }
        }

        // Daño infligido por el jugador con Samurái Lupino + dos espadas o flechas x2
        if (event.getSource().getDirectEntity() instanceof AbstractArrow arrow
                && arrow.getOwner() instanceof ServerPlayer sp
                && hasFullLupineSamurai(sp)) {
            event.setAmount(event.getAmount() * 2.0F);
        }

        if (event.getSource().getEntity() instanceof ServerPlayer sp && hasFullLupineSamurai(sp)) {
            if (isDualWieldingSwords(sp)) {
                ItemStack off = sp.getOffhandItem();
                double offBase = 5.0;
                var mods = off.getAttributeModifiers();
                for (var entry : mods.modifiers()) {
                    if (entry.attribute().equals(Attributes.ATTACK_DAMAGE)) {
                        offBase += entry.modifier().amount();
                    }
                }
                event.setAmount(event.getAmount() + (float) offBase);
                com.wereworld.network.StatusAlertPayload.send(sp, "samurai_dual", "⚔ Estilo Doble Espada", 0xFDE047, 1600);
                if (event.getEntity() instanceof LivingEntity target) {
                    off.hurtEnemy(target, sp);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;

        if ((event.getEntity() instanceof ThrownGreatswordEntity
                || event.getEntity() instanceof ThrownCursedAxeEntity
                || event.getEntity() instanceof ThrownHarvesterScytheEntity)
                && event.getEntity() instanceof Projectile proj
                && proj.getOwner() instanceof ServerPlayer sp
                && hasFullLupineSamurai(sp)) {
            proj.getPersistentData().putBoolean("wereworld_samurai_parabola", true);
            proj.getPersistentData().putInt("wereworld_samurai_slot", sp.getInventory().getSelectedSlot());
        }
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (entity.level().isClientSide()) return;
        if (!(entity instanceof Projectile proj)) return;
        if (!proj.getPersistentData().getBooleanOr("wereworld_samurai_parabola", false)) return;
        if (!(proj.getOwner() instanceof ServerPlayer sp) || !sp.isAlive()) return;

        // Parábola de 3 bloques sobre el jugador que lo sigue en la caída y ejecuta ataque giratorio
        if (proj.tickCount >= 6) {
            Vec3 apex = new Vec3(sp.getX(), sp.getY() + 3.0, sp.getZ());
            Vec3 toApex = apex.subtract(proj.position());
            double dist = toApex.length();
            if (dist > 0.6) {
                proj.setDeltaMovement(toApex.normalize().scale(Math.min(1.4, dist * 0.45)));
            } else {
                proj.setDeltaMovement(sp.getDeltaMovement());
            }

            if (proj.tickCount >= 26 || (sp.onGround() && proj.tickCount >= 14 && dist < 1.5)) {
                ItemStack recovered = ItemStack.EMPTY;
                if (proj instanceof net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile tip && !tip.getItem().isEmpty()) {
                    recovered = tip.getItem().copy();
                } else if (proj instanceof ThrownHarvesterScytheEntity) {
                    recovered = new ItemStack(ModItems.HARVESTER_SCYTHE.get());
                } else if (proj instanceof ThrownCursedAxeEntity) {
                    recovered = new ItemStack(ModItems.CURSED_WARRIOR_AXE.get());
                } else if (proj instanceof ThrownGreatswordEntity) {
                    recovered = new ItemStack(ModItems.LUPINE_GREATSWORD.get());
                }

                if (!recovered.isEmpty()) {
                    int slot = proj.getPersistentData().getIntOr("wereworld_samurai_slot", 0);
                    if (slot >= 0 && slot < 9 && sp.getInventory().getItem(slot).isEmpty()) {
                        sp.getInventory().setItem(slot, recovered);
                        sp.getInventory().setSelectedSlot(slot);
                    } else if (sp.getInventory().add(recovered)) {
                        for (int i = 0; i < 9; i++) {
                            if (sp.getInventory().getItem(i).is(recovered.getItem())) {
                                sp.getInventory().setSelectedSlot(i);
                                break;
                            }
                        }
                    } else {
                        sp.spawnAtLocation((ServerLevel) sp.level(), recovered);
                    }

                    // Ataque giratorio inmediato al recuperar el arma
                    ServerLevel sl = (ServerLevel) sp.level();
                    AABB spinBox = sp.getBoundingBox().inflate(3.5, 1.5, 3.5);
                    for (LivingEntity target : sl.getEntitiesOfClass(LivingEntity.class, spinBox, e -> e.isAlive() && e != sp)) {
                        target.hurtServer(sl, sp.damageSources().playerAttack(sp), 18.0F);
                    }
                    sl.sendParticles(ParticleTypes.SWEEP_ATTACK, sp.getX(), sp.getY() + 1.0, sp.getZ(), 10, 1.5, 0.3, 1.5, 0.0);
                    sl.sendParticles(ParticleTypes.CLOUD, sp.getX(), sp.getY() + 0.4, sp.getZ(), 14, 1.2, 0.2, 1.2, 0.05);
                    com.wereworld.network.StatusAlertPayload.send(sp, "samurai_spin", "⚔ Samurái Lupino: ¡Ataque Giratorio!", 0xEAB308, 2500);
                }
                proj.discard();
            }
        }
    }
}
