package com.wereworld.item.weapons;

import com.wereworld.lycanthropy.LycanthropyManager;
import com.wereworld.rpg.RpgStatsManager;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

/**
 * 3. Hoja del Depredador Infernal:
 * - Hereda efectos de la Espada Larga Lupina + daño de fuego + barrido máximo.
 * - Agachado + Clic Derecho: quema 20% de vida actual para sumarla permanentemente a una estadística elegida.
 * - Al arrojarse a la lava, no se quema y obtiene 10 cargas de Cañón Incinerador.
 */
public class InfernalPredatorBladeItem extends LupineGreatswordItem {

    private static final String[] STAT_KEYS = {"attack", "defense", "max_health", "crit_damage", "piercing"};

    public InfernalPredatorBladeItem(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean isInfernal() {
        return true;
    }

    public static int getLavaCharges(ItemStack stack) {
        CustomData cd = stack.get(DataComponents.CUSTOM_DATA);
        return cd != null ? cd.copyTag().getIntOr("lava_charges", 0) : 0;
    }

    public static void setLavaCharges(ItemStack stack, int charges) {
        CustomData cd = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = cd.copyTag();
        tag.putInt("lava_charges", Math.clamp(charges, 0, 10));
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide() && player instanceof ServerPlayer sp) {
                float burnHp = sp.getHealth() * 0.20F;
                if (burnHp >= 1.0F && sp.getHealth() > burnHp + 1.0F) {
                    var pd = sp.getPersistentData();
                    int idx = pd.getIntOr("wereworld_infernal_stat_idx", 0);
                    String statKey = STAT_KEYS[Math.floorMod(idx, STAT_KEYS.length)];
                    pd.putInt("wereworld_infernal_stat_idx", (idx + 1) % STAT_KEYS.length);

                    sp.setHealth(sp.getHealth() - burnHp);
                    String field = "wereworld_infernal_bonus_" + statKey;
                    pd.putDouble(field, pd.getDoubleOr(field, 0.0) + burnHp);
                    RpgStatsManager.recalculateAndApply(sp);
                    level.playSound(null, sp.blockPosition(), SoundEvents.BLAZE_AMBIENT, SoundSource.PLAYERS, 0.9F, 0.8F);
                    sp.sendSystemMessage(Component.translatable("message.wereworld.infernal_burn_stat",
                            String.format("%.1f", burnHp), statKey));
                }
            }
            return InteractionResult.SUCCESS;
        }
        return super.use(level, player, hand);
    }
}
