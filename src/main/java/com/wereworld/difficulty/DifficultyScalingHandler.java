package com.wereworld.difficulty;

import com.wereworld.WereWorld;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Aplica la Dificultad Modular por mundo:
 * - Escalado de vida (hasta 9999 HP efectivos, incluso en Fácil)
 * - Escalado de ataque
 * - Escalado de drops
 * - Escalado de frecuencia de spawns naturales
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class DifficultyScalingHandler {

    private static final Identifier DIFF_HP_MOD = Identifier.fromNamespaceAndPath(WereWorld.MODID, "modular_diff_hp");
    private static final Identifier DIFF_ATK_MOD = Identifier.fromNamespaceAndPath(WereWorld.MODID, "modular_diff_atk");
    private static final String TAG_SCALED = "wereworld_diff_scaled";
    private static final String TAG_HP_OVERFLOW_SCALE = "wereworld_diff_hp_scale";

    private static final ThreadLocal<Boolean> SPAWNING_EXTRA = ThreadLocal.withInitial(() -> false);

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            WorldDifficultyData.get((ServerLevel) sp.level()).syncTo(sp);
        }
    }

    @SubscribeEvent
    public static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        if (SPAWNING_EXTRA.get()) return;
        if (!(event.getLevel() instanceof ServerLevel sl)) return;

        WorldDifficultyData data = WorldDifficultyData.get(sl);
        if (!data.isCustomEnabled()) return;

        Mob mob = event.getEntity();
        if (!(mob instanceof Enemy) || event.getSpawnType() != EntitySpawnReason.NATURAL) {
            return;
        }

        double spawnMult = data.getSpawnMultiplier();
        if (spawnMult < 1.0) {
            if (sl.getRandom().nextDouble() > spawnMult) {
                event.setSpawnCancelled(true);
            }
        } else if (spawnMult > 1.0) {
            double extra = spawnMult - 1.0;
            int guaranteed = (int) Math.floor(extra);
            double frac = extra - guaranteed;
            int totalExtra = guaranteed + (sl.getRandom().nextDouble() < frac ? 1 : 0);
            if (totalExtra > 0) {
                SPAWNING_EXTRA.set(true);
                try {
                    for (int i = 0; i < Math.min(totalExtra, 6); i++) {
                        Entity copy = mob.getType().create(sl, EntitySpawnReason.NATURAL);
                        if (copy instanceof Mob copyMob) {
                            double ox = (sl.getRandom().nextDouble() - 0.5) * 4.0;
                            double oz = (sl.getRandom().nextDouble() - 0.5) * 4.0;
                            copyMob.snapTo(mob.getX() + ox, mob.getY(), mob.getZ() + oz, sl.getRandom().nextFloat() * 360.0F, 0.0F);
                            net.neoforged.neoforge.event.EventHooks.finalizeMobSpawn(copyMob, sl, event.getDifficulty(), EntitySpawnReason.NATURAL, null);
                            sl.addFreshEntity(copyMob);
                        }
                    }
                } finally {
                    SPAWNING_EXTRA.set(false);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getLevel() instanceof ServerLevel sl)) return;
        if (!(event.getEntity() instanceof Mob mob)) return;
        if (mob instanceof TamableAnimal tamable && tamable.isTame()) return;

        WorldDifficultyData data = WorldDifficultyData.get(sl);
        if (!data.isCustomEnabled()) return;

        if (mob.getPersistentData().getBooleanOr(TAG_SCALED, false)) {
            return;
        }
        mob.getPersistentData().putBoolean(TAG_SCALED, true);

        // Escalado de Vida (soporta hasta 9999 HP efectivos)
        AttributeInstance hpAttr = mob.getAttribute(Attributes.MAX_HEALTH);
        if (hpAttr != null) {
            hpAttr.removeModifier(DIFF_HP_MOD);
            double baseHp = hpAttr.getValue();
            double desiredHp = Math.clamp(baseHp * data.getHpMultiplier(), 1.0, WorldDifficultyData.MAX_ENTITY_HP_CAP);
            double delta = desiredHp - baseHp;
            if (Math.abs(delta) > 0.01) {
                hpAttr.addPermanentModifier(new AttributeModifier(DIFF_HP_MOD, delta, AttributeModifier.Operation.ADD_VALUE));
            }
            double actualMaxHp = Math.max(1.0, hpAttr.getValue());
            if (desiredHp > actualMaxHp + 0.5) {
                mob.getPersistentData().putDouble(TAG_HP_OVERFLOW_SCALE, actualMaxHp / desiredHp);
            } else {
                mob.getPersistentData().remove(TAG_HP_OVERFLOW_SCALE);
            }
            mob.setHealth((float) actualMaxHp);
        }

        // Escalado de Ataque
        AttributeInstance atkAttr = mob.getAttribute(Attributes.ATTACK_DAMAGE);
        if (atkAttr != null) {
            atkAttr.removeModifier(DIFF_ATK_MOD);
            double multDelta = data.getAttackMultiplier() - 1.0;
            if (Math.abs(multDelta) > 0.001) {
                atkAttr.addPermanentModifier(new AttributeModifier(DIFF_ATK_MOD, multDelta, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        }
    }

    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide() || victim instanceof Player) return;

        double overflowScale = victim.getPersistentData().getDoubleOr(TAG_HP_OVERFLOW_SCALE, 1.0);
        if (overflowScale > 0.0 && overflowScale < 0.999) {
            event.setAmount((float) (event.getAmount() * overflowScale));
        }
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim instanceof Player || !(victim.level() instanceof ServerLevel sl)) return;

        WorldDifficultyData data = WorldDifficultyData.get(sl);
        double dropMult = data.isCustomEnabled() ? data.getDropMultiplier() : 1.0;

        List<ItemEntity> original = new ArrayList<>(event.getDrops());

        // 7 de la Suerte (Oro 2/4/6): paralelo a Saqueo y solo sobre el drop base (tope 200%)
        double goldBonusPct = 0.0;
        int attackerLooting = 0;
        if (event.getSource() != null && event.getSource().getEntity() instanceof ServerPlayer killer) {
            goldBonusPct = Math.min(com.wereworld.rpg.RpgStatsProfile.LUCKY_SEVEN_MAX_DROP_PCT,
                    com.wereworld.rpg.RpgStatsManager.getProfile(killer).luckySevenDropBonusPct);
            var enchReg = sl.registryAccess().lookup(Registries.ENCHANTMENT).orElse(null);
            if (enchReg != null) {
                var lootingHolder = enchReg.get(Enchantments.LOOTING).orElse(null);
                if (lootingHolder != null) {
                    attackerLooting = killer.getMainHandItem().getEnchantmentLevel(lootingHolder);
                }
            }
        }

        // Penalización de misión de Lobos (-75% drops en mobs neutrales y pacíficos, y anula Saqueo)
        if (com.wereworld.faction.FactionQuestManager.isNeutralOrPassiveMob(victim)) {
            Player nearest = sl.getNearestPlayer(victim, 48.0);
            if (nearest != null && com.wereworld.faction.FactionQuestManager.hasDropPenalty(nearest)) {
                int lootingLvl = 0;
                var enchReg = sl.registryAccess().lookup(Registries.ENCHANTMENT).orElse(null);
                if (enchReg != null) {
                    var lootingHolder = enchReg.get(Enchantments.LOOTING).orElse(null);
                    if (lootingHolder != null) {
                        lootingLvl = nearest.getMainHandItem().getEnchantmentLevel(lootingHolder);
                    }
                }
                if (lootingLvl > 0) {
                    dropMult /= (1.0 + lootingLvl * 0.5);
                }
                dropMult *= 0.25;
                goldBonusPct *= 0.25;
            }
        }

        if (dropMult < 0.99) {
            final double fMult = dropMult;
            event.getDrops().removeIf(itemEntity -> sl.getRandom().nextDouble() > fMult);
        } else if (dropMult > 1.01) {
            int extraCopies = (int) Math.floor(dropMult - 1.0);
            double frac = (dropMult - 1.0) - extraCopies;
            for (ItemEntity drop : original) {
                ItemStack baseStack = drop.getItem();
                if (baseStack.isEmpty()) continue;

                int copies = extraCopies + (sl.getRandom().nextDouble() < frac ? 1 : 0);
                for (int i = 0; i < copies; i++) {
                    ItemEntity clone = new ItemEntity(sl, drop.getX(), drop.getY(), drop.getZ(), baseStack.copy());
                    clone.setDefaultPickUpDelay();
                    event.getDrops().add(clone);
                }
            }
        }

        if (goldBonusPct > 0.0) {
            double extraFactor = goldBonusPct / 100.0;
            double lootingNorm = attackerLooting > 0 ? (1.0 + attackerLooting * 0.5) : 1.0;
            for (ItemEntity drop : original) {
                ItemStack baseStack = drop.getItem();
                if (baseStack.isEmpty()) continue;

                double baseCount = Math.max(1.0, baseStack.getCount() / lootingNorm);
                double exactExtra = baseCount * extraFactor;
                int extraCount = (int) Math.floor(exactExtra)
                        + (sl.getRandom().nextDouble() < (exactExtra - Math.floor(exactExtra)) ? 1 : 0);
                int maxStack = Math.max(1, baseStack.getMaxStackSize());
                while (extraCount > 0) {
                    int chunk = Math.min(maxStack, extraCount);
                    ItemStack bonusStack = baseStack.copyWithCount(chunk);
                    ItemEntity clone = new ItemEntity(sl, drop.getX(), drop.getY(), drop.getZ(), bonusStack);
                    clone.setDefaultPickUpDelay();
                    event.getDrops().add(clone);
                    extraCount -= chunk;
                }
            }
        }
    }

    private static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> C_ORES_TAG =
            net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("c", "ores"));

    /**
     * Valida que el bloque minado sea estrictamente un mineral (nunca bloques de construcción/almacenamiento)
     * y que no se haya extraído con Toque de Seda para evitar duplicación infinita de bloques de mena.
     */
    public static boolean isEligibleOreBlock(net.minecraft.world.level.block.state.BlockState state, ServerLevel sl, ItemStack tool) {
        if (state == null || state.isAir()) return false;
        if (tool != null && !tool.isEmpty()
                && com.wereworld.enchantment.ModEnchantments.getLevel(sl, tool, net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH) > 0) {
            return false;
        }
        String path = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock())
                .getPath().toLowerCase(java.util.Locale.ROOT);
        return state.is(C_ORES_TAG) || path.endsWith("_ore") || path.startsWith("ore_") || path.contains("_ore_");
    }

    /**
     * Añade copias extra de los drops de minerales eligibles sin duplicar nunca ítems que correspondan
     * al propio bloque minado (protección adicional contra duplicación infinita de bloques colocables).
     */
    public static void appendBonusOreDrops(ServerLevel sl, net.neoforged.neoforge.event.level.BlockDropsEvent event, double expectedExtraMultiplier) {
        if (expectedExtraMultiplier <= 0.0) return;
        if (!isEligibleOreBlock(event.getState(), sl, event.getTool())) return;

        var selfBlockItem = event.getState().getBlock().asItem();
        int extraCopies = (int) Math.floor(expectedExtraMultiplier);
        double frac = expectedExtraMultiplier - extraCopies;

        List<ItemEntity> original = new ArrayList<>(event.getDrops());
        for (ItemEntity drop : original) {
            ItemStack baseStack = drop.getItem();
            if (baseStack.isEmpty() || baseStack.is(selfBlockItem)) continue;
            int copies = extraCopies + (sl.getRandom().nextDouble() < frac ? 1 : 0);
            for (int i = 0; i < copies; i++) {
                ItemEntity clone = new ItemEntity(sl, drop.getX(), drop.getY(), drop.getZ(), baseStack.copy());
                clone.setDefaultPickUpDelay();
                event.getDrops().add(clone);
            }
        }
    }

    /**
     * Calcula los drops base del mineral sin Fortuna y añade el bono del set de Oro en paralelo (tope 200%).
     */
    public static void appendParallelBaseOreDrops(
            ServerLevel sl,
            net.neoforged.neoforge.event.level.BlockDropsEvent event,
            ServerPlayer sp,
            double expectedExtraMultiplier) {
        double clampedMult = Math.min(2.0, expectedExtraMultiplier);
        if (clampedMult <= 0.0) return;
        if (!isEligibleOreBlock(event.getState(), sl, event.getTool())) return;

        ItemStack baseTool = event.getTool().copy();
        if (!baseTool.isEmpty()) {
            var enchReg = sl.registryAccess().lookup(Registries.ENCHANTMENT).orElse(null);
            if (enchReg != null) {
                var fortuneHolder = enchReg.get(Enchantments.FORTUNE).orElse(null);
                if (fortuneHolder != null) {
                    ItemEnchantments existing = baseTool.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
                    if (existing.getLevel(fortuneHolder) > 0) {
                        ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(existing);
                        mutable.set(fortuneHolder, 0);
                        baseTool.set(DataComponents.ENCHANTMENTS, mutable.toImmutable());
                    }
                }
            }
        }

        Vec3 center = Vec3.atCenterOf(event.getPos());
        LootParams.Builder lootBuilder = new LootParams.Builder(sl)
                .withParameter(LootContextParams.ORIGIN, center)
                .withParameter(LootContextParams.TOOL, baseTool)
                .withOptionalParameter(LootContextParams.THIS_ENTITY, sp)
                .withOptionalParameter(LootContextParams.BLOCK_ENTITY, event.getBlockEntity());

        List<ItemStack> baseDrops = event.getState().getDrops(lootBuilder);
        var selfBlockItem = event.getState().getBlock().asItem();
        int extraCopies = (int) Math.floor(clampedMult);
        double frac = clampedMult - extraCopies;

        for (ItemStack baseStack : baseDrops) {
            if (baseStack.isEmpty() || baseStack.is(selfBlockItem)) continue;
            int copies = extraCopies + (sl.getRandom().nextDouble() < frac ? 1 : 0);
            for (int i = 0; i < copies; i++) {
                ItemEntity clone = new ItemEntity(sl, center.x, center.y, center.z, baseStack.copy());
                clone.setDefaultPickUpDelay();
                event.getDrops().add(clone);
            }
        }
    }

    @SubscribeEvent
    public static void onBlockDrops(net.neoforged.neoforge.event.level.BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof ServerPlayer sp) || !(event.getLevel() instanceof ServerLevel sl)) return;
        double bonusPct = Math.min(com.wereworld.rpg.RpgStatsProfile.LUCKY_SEVEN_MAX_DROP_PCT,
                com.wereworld.rpg.RpgStatsManager.getProfile(sp).luckySevenDropBonusPct);
        if (bonusPct <= 0.0) return;
        if (isEligibleOreBlock(event.getState(), sl, event.getTool())) {
            appendParallelBaseOreDrops(sl, event, sp, bonusPct / 100.0);
            if (sl.getRandom().nextDouble() < 0.25) {
                com.wereworld.rpg.RpgGearManager.damageEquippedAccessories(sp, 1, com.wereworld.item.RpgAccessoryItem.Tier.GOLD);
            }
        }
    }
}
