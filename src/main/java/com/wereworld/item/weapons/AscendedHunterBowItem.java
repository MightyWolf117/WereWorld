package com.wereworld.item.weapons;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * 4. Arco Plateado (sin consumir 50 niveles de XP) y Arco del Cazador Ascendido:
 * - Arco Plateado: x3 alcance de proyectil.
 * - Arco del Cazador Ascendido: tarda el doble en tensar (40 ticks), +90% daño a carga máxima,
 *   proyectil sin caída/pérdida de fuerza, Veneno de Plata máximo a no muertos y licántropos,
 *   y puede disparar Cohetes de Fuegos Artificiales.
 */
public class AscendedHunterBowItem extends BowItem {

    private final boolean ascended;

    public AscendedHunterBowItem(Properties properties, boolean ascended) {
        super(properties);
        this.ascended = ascended;
    }

    public boolean isAscended() {
        return ascended;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack bow = player.getItemInHand(hand);
        boolean hasRocket = ascended && findFireworkRocket(player) >= 0;
        boolean hasArrow = !player.getProjectile(bow).isEmpty();
        if (!player.hasInfiniteMaterials() && !hasArrow && !hasRocket) {
            return InteractionResult.FAIL;
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player)) return false;

        int charge = this.getUseDuration(stack, entity) - timeLeft;
        float power = ascended
                ? Math.min(1.0F, charge / 40.0F)
                : BowItem.getPowerForTime(charge);
        if (power < 0.1F) return false;

        if (!level.isClientSide() && level instanceof ServerLevel sl) {
            // Si es Arco Ascendido y tiene cohete en mano secundaria o inventario (y sin flecha prioritaria o cohete en offhand)
            if (ascended && (player.getOffhandItem().is(Items.FIREWORK_ROCKET) || (player.getProjectile(stack).isEmpty() && findFireworkRocket(player) >= 0))) {
                int slot = player.getOffhandItem().is(Items.FIREWORK_ROCKET) ? -1 : findFireworkRocket(player);
                ItemStack rocketStack = slot < 0 ? player.getOffhandItem() : player.getInventory().getItem(slot);
                FireworkRocketEntity rocket = new FireworkRocketEntity(sl, rocketStack.copyWithCount(1), player,
                        player.getX(), player.getEyeY() - 0.15, player.getZ(), true);
                rocket.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, power * 2.8F, 0.2F);
                rocket.getPersistentData().putBoolean("wereworld_ascended_rocket", true);
                sl.addFreshEntity(rocket);
                if (!player.hasInfiniteMaterials()) {
                    rocketStack.shrink(1);
                }
                stack.hurtAndBreak(1, player, player.getUsedItemHand());
                sl.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 1.0F, 1.0F);
                player.awardStat(Stats.ITEM_USED.get(this));
                return true;
            }

            ItemStack ammo = player.getProjectile(stack);
            if (ammo.isEmpty() && !player.hasInfiniteMaterials()) {
                return false;
            }
            if (ammo.isEmpty()) {
                ammo = new ItemStack(Items.ARROW);
            }

            ArrowItem arrowItem = (ArrowItem) (ammo.getItem() instanceof ArrowItem a ? a : Items.ARROW);
            AbstractArrow arrow = arrowItem.createArrow(sl, ammo, player, stack);
            float velocity = ascended ? power * 4.5F : power * 9.0F; // Plateado x3 alcance
            arrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, velocity, ascended ? 0.1F : 0.6F);
            if (power >= 1.0F) {
                arrow.setCritArrow(true);
            }
            if (ascended) {
                arrow.setNoGravity(true); // No pierde fuerza ni cae
                if (power >= 1.0F) {
                    arrow.getPersistentData().putBoolean("wereworld_ascended_max_arrow", true); // +90% daño a carga máxima
                }
                arrow.getPersistentData().putBoolean("wereworld_ascended_arrow", true);
            }
            sl.addFreshEntity(arrow);

            if (!player.hasInfiniteMaterials()) {
                ammo.shrink(1);
            }
            stack.hurtAndBreak(1, player, player.getUsedItemHand());
            sl.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F, 0.9F);
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        return true;
    }

    private static int findFireworkRocket(Player player) {
        if (player.getOffhandItem().is(Items.FIREWORK_ROCKET)) {
            return -1;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(Items.FIREWORK_ROCKET)) {
                return i;
            }
        }
        return -2;
    }
}
