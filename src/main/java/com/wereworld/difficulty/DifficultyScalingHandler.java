package com.wereworld.difficulty;

import com.wereworld.WereWorld;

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
        if (!data.isCustomEnabled()) return;

        double dropMult = data.getDropMultiplier();
        if (Math.abs(dropMult - 1.0) < 0.01) return;

        if (dropMult < 1.0) {
            event.getDrops().removeIf(itemEntity -> sl.getRandom().nextDouble() > dropMult);
            return;
        }

        int extraCopies = (int) Math.floor(dropMult - 1.0);
        double frac = (dropMult - 1.0) - extraCopies;

        List<ItemEntity> original = new ArrayList<>(event.getDrops());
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
}
