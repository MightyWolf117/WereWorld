package com.wereworld.menu;

import com.wereworld.registry.ModBlocks;
import com.wereworld.registry.ModItems;
import com.wereworld.registry.ModMenus;
import com.wereworld.registry.ModMobEffects;
import com.wereworld.rpg.RpgStatsManager;
import com.wereworld.rpg.RpgStatsProfile;
import com.wereworld.rpg.SkillTreeData;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/**
 * Menú del Árbol de Habilidades RPG (4 Ramas de 50 pasos + 4 Pasivas Definitivas).
 * Solo 1 rama puede estar activa a la vez; máximo 2 pasivas definitivas activas (1 si Ōkami está activo).
 * Botones:
 *  0..3   = +1 Paso en Rama 0..3 (10 XP c/u)
 *  10..13 = +5 Pasos en Rama 0..3 (50 XP c/u)
 *  20..23 = Desbloquear Pasiva Definitiva de Rama 0..3
 *  30..33 = Activar/Desactivar Rama 0..3 (exclusiva)
 *  40..43 = Activar/Desactivar Pasiva Definitiva 0..3 (máx 2, o 1 si Ōkami)
 */
public class RpgSkillTreeMenu extends AbstractContainerMenu {

    public RpgSkillTreeMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf extraData) {
        this(containerId, playerInventory);
    }

    public RpgSkillTreeMenu(int containerId, Inventory playerInventory) {
        super(ModMenus.RPG_SKILL_TREE_MENU.get(), containerId);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (!(player instanceof ServerPlayer sp)) return false;
        ServerLevel sl = (ServerLevel) sp.level();
        var data = RpgStatsManager.getData(sl);
        RpgStatsProfile p = data.getOrCreate(sp.getUUID());

        if (id >= 0 && id <= 3) {
            return buySteps(sp, p, data, id, 1);
        }
        if (id >= 10 && id <= 13) {
            return buySteps(sp, p, data, id - 10, 5);
        }
        if (id >= 20 && id <= 23) {
            return unlockUltimate(sp, p, data, id - 20);
        }
        if (id >= 30 && id <= 33) {
            return toggleBranch(sp, p, data, id - 30);
        }
        if (id >= 40 && id <= 43) {
            return toggleUltimate(sp, p, data, id - 40);
        }
        return super.clickMenuButton(player, id);
    }

    private boolean buySteps(ServerPlayer sp, RpgStatsProfile p, RpgStatsManager.RpgStatsSavedData data, int branch, int count) {
        if (branch == 3 && !canUnlockOkamiBranch(sp, p)) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.skill_okami_locked"));
            return false;
        }
        int current = getBranchSteps(p, branch);
        int toBuy = Math.min(count, SkillTreeData.MAX_STEPS - current);
        if (toBuy <= 0) return false;

        int xpCost = toBuy * SkillTreeData.STEP_XP_COST;
        if (!sp.isCreative() && sp.experienceLevel < xpCost) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.skill_no_xp", xpCost));
            return false;
        }
        if (!sp.isCreative()) {
            sp.giveExperienceLevels(-xpCost);
        }

        switch (branch) {
            case 0 -> p.predationSteps += toBuy;
            case 1 -> p.mysticismSteps += toBuy;
            case 2 -> p.duskSteps += toBuy;
            case 3 -> p.okamiSteps += toBuy;
        }
        if (p.activeSkillBranch < 0) {
            p.activeSkillBranch = branch;
        }
        data.setDirty();
        RpgStatsManager.recalculateAndApply(sp);
        sp.level().playSound(null, sp.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.8F, 1.2F);
        return true;
    }

    private boolean toggleBranch(ServerPlayer sp, RpgStatsProfile p, RpgStatsManager.RpgStatsSavedData data, int branch) {
        if (branch == 3 && !canUnlockOkamiBranch(sp, p)) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.skill_okami_locked"));
            return false;
        }
        if (getBranchSteps(p, branch) <= 0) {
            return false;
        }
        p.activeSkillBranch = (p.activeSkillBranch == branch) ? -1 : branch;
        data.setDirty();
        RpgStatsManager.recalculateAndApply(sp);
        sp.level().playSound(null, sp.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.7F,
                p.activeSkillBranch == branch ? 1.25F : 0.85F);
        return true;
    }

    private boolean toggleUltimate(ServerPlayer sp, RpgStatsProfile p, RpgStatsManager.RpgStatsSavedData data, int branch) {
        if (!p.isUltimateUnlocked(branch)) {
            return false;
        }
        int bit = 1 << branch;
        if ((p.activeUltimateMask & bit) != 0) {
            p.activeUltimateMask &= ~bit;
            cleanupDeactivatedUltimate(sp, p, branch);
        } else if (branch == 3) {
            for (int i = 0; i < 3; i++) {
                if ((p.activeUltimateMask & (1 << i)) != 0) {
                    cleanupDeactivatedUltimate(sp, p, i);
                }
            }
            p.activeUltimateMask = 8; // Ōkami exclusivo (1/1)
        } else {
            if (p.isOkamiGodActive()) {
                sp.sendSystemMessage(Component.translatable("message.wereworld.skill_ult_okami_exclusive"));
                return false;
            }
            if (p.getActiveUltimateCount() >= 2) {
                sp.sendSystemMessage(Component.translatable("message.wereworld.skill_ult_max_two"));
                return false;
            }
            p.activeUltimateMask |= bit;
        }
        p.activeUltimateMask = p.sanitizeActiveUltimateMask(p.activeUltimateMask);
        data.setDirty();
        RpgStatsManager.recalculateAndApply(sp);
        sp.level().playSound(null, sp.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.8F,
                (p.activeUltimateMask & bit) != 0 ? 1.3F : 0.8F);
        return true;
    }

    private static void cleanupDeactivatedUltimate(ServerPlayer sp, RpgStatsProfile p, int branch) {
        switch (branch) {
            case 0 -> p.consecutiveCrits = 0;
            case 1 -> {
                sp.removeEffect(ModMobEffects.LYCANTHROPIC_MAGIC);
                p.spiritMagicXpCounter = 0;
                p.spiritMagicResistance = 0.0;
                p.spiritMagicDefense = 0.0;
            }
            case 2 -> {
                sp.removeEffect(ModMobEffects.FORTRESS);
                p.fortressDefenseStacks = 0;
            }
            case 3 -> sp.removeEffect(ModMobEffects.OKAMI_NO_KAMI);
            default -> {}
        }
    }

    private boolean unlockUltimate(ServerPlayer sp, RpgStatsProfile p, RpgStatsManager.RpgStatsSavedData data, int branch) {
        if (branch == 0 && !p.hasApexPassive) {
            // Depredador APEX: 1 Bloque Wolfita Verdadera, 1 Bloque Netherita, 64 Esencia/Fragmentos Arcanos, 100 niveles XP
            if (!sp.isCreative() && (sp.experienceLevel < 100
                    || countItem(sp, ModBlocks.TRUE_WOLFITE_BLOCK.get().asItem()) < 1
                    || countItem(sp, Blocks.NETHERITE_BLOCK.asItem()) < 1
                    || countItem(sp, ModItems.ARCANE_ENERGY_FRAGMENT.get()) < 64)) {
                sp.sendSystemMessage(Component.translatable("message.wereworld.skill_missing_cost"));
                return false;
            }
            if (!sp.isCreative()) {
                sp.giveExperienceLevels(-100);
                consumeItem(sp, ModBlocks.TRUE_WOLFITE_BLOCK.get().asItem(), 1);
                consumeItem(sp, Blocks.NETHERITE_BLOCK.asItem(), 1);
                consumeItem(sp, ModItems.ARCANE_ENERGY_FRAGMENT.get(), 64);
            }
            p.hasApexPassive = true;
        } else if (branch == 1 && !p.hasSpiritMagic) {
            // Magia Espiritual: 100 XP, 2 Stacks Bloques de Esmeralda (128), 10 Bloques de Wolfita
            if (!sp.isCreative() && (sp.experienceLevel < 100
                    || countItem(sp, Blocks.EMERALD_BLOCK.asItem()) < 128
                    || countItem(sp, ModBlocks.WOLFITE_BLOCK.get().asItem()) < 10)) {
                sp.sendSystemMessage(Component.translatable("message.wereworld.skill_missing_cost"));
                return false;
            }
            if (!sp.isCreative()) {
                sp.giveExperienceLevels(-100);
                consumeItem(sp, Blocks.EMERALD_BLOCK.asItem(), 128);
                consumeItem(sp, ModBlocks.WOLFITE_BLOCK.get().asItem(), 10);
            }
            p.hasSpiritMagic = true;
        } else if (branch == 2 && !p.hasImmovableWall) {
            // Mura Inamovible: 10 Stacks Bloques de Acero (640), 64 Acero Encantado, 5 Bloques de Netherita
            Item enchantedSteel = ModItems.ENCHANTED_MINERALS.get("steel").get();
            if (!sp.isCreative() && (countItem(sp, ModBlocks.STEEL_BLOCK.get().asItem()) < 640
                    || countItem(sp, enchantedSteel) < 64
                    || countItem(sp, Blocks.NETHERITE_BLOCK.asItem()) < 5)) {
                sp.sendSystemMessage(Component.translatable("message.wereworld.skill_missing_cost"));
                return false;
            }
            if (!sp.isCreative()) {
                consumeItem(sp, ModBlocks.STEEL_BLOCK.get().asItem(), 640);
                consumeItem(sp, enchantedSteel, 64);
                consumeItem(sp, Blocks.NETHERITE_BLOCK.asItem(), 5);
            }
            p.hasImmovableWall = true;
        } else if (branch == 3 && !p.hasOkamiGod) {
            // El Lobo que se volvió un Dios:
            // Requisitos: Licántropo + Alfa + 3 pasivas previas + 100 XP + 64 Bloques Wolfita Verdadera + mín 100 Vida Máx.
            if (!canUnlockOkamiBranch(sp, p) || !p.hasApexPassive || !p.hasSpiritMagic || !p.hasImmovableWall
                    || p.getFinalMaxHealth() < 100.0) {
                sp.sendSystemMessage(Component.translatable("message.wereworld.skill_okami_ult_locked"));
                return false;
            }
            if (!sp.isCreative() && (sp.experienceLevel < 100
                    || countItem(sp, ModBlocks.TRUE_WOLFITE_BLOCK.get().asItem()) < 64)) {
                sp.sendSystemMessage(Component.translatable("message.wereworld.skill_missing_cost"));
                return false;
            }
            if (!sp.isCreative()) {
                sp.giveExperienceLevels(-100);
                consumeItem(sp, ModBlocks.TRUE_WOLFITE_BLOCK.get().asItem(), 64);
            }
            p.hasOkamiGod = true;
        } else {
            return false;
        }

        if (branch == 3) {
            for (int i = 0; i < 3; i++) {
                if ((p.activeUltimateMask & (1 << i)) != 0) {
                    cleanupDeactivatedUltimate(sp, p, i);
                }
            }
            p.activeUltimateMask = 8;
        } else if (!p.isOkamiGodActive() && p.getActiveUltimateCount() < 2) {
            p.activeUltimateMask |= (1 << branch);
        }
        p.activeUltimateMask = p.sanitizeActiveUltimateMask(p.activeUltimateMask);

        data.setDirty();
        RpgStatsManager.recalculateAndApply(sp);
        sp.level().playSound(null, sp.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0F, 1.1F);
        return true;
    }

    public static boolean canUnlockOkamiBranch(ServerPlayer sp, RpgStatsProfile p) {
        var pd = sp.getPersistentData();
        boolean isLycan = pd.getBooleanOr("wereworld_lycanthrope", false);
        boolean isAlpha = pd.getBooleanOr("wereworld_is_alpha", false);
        boolean all150 = p.predationSteps >= 50 && p.mysticismSteps >= 50 && p.duskSteps >= 50;
        boolean oneUlt = p.hasApexPassive || p.hasSpiritMagic || p.hasImmovableWall;
        return isLycan && isAlpha && all150 && oneUlt;
    }

    private static int getBranchSteps(RpgStatsProfile p, int branch) {
        return switch (branch) {
            case 0 -> p.predationSteps;
            case 1 -> p.mysticismSteps;
            case 2 -> p.duskSteps;
            case 3 -> p.okamiSteps;
            default -> 0;
        };
    }

    private static int countItem(ServerPlayer sp, Item item) {
        int total = 0;
        for (int i = 0; i < sp.getInventory().getContainerSize(); i++) {
            ItemStack s = sp.getInventory().getItem(i);
            if (!s.isEmpty() && s.is(item)) total += s.getCount();
        }
        return total;
    }

    private static void consumeItem(ServerPlayer sp, Item item, int amount) {
        int left = amount;
        for (int i = 0; i < sp.getInventory().getContainerSize() && left > 0; i++) {
            ItemStack s = sp.getInventory().getItem(i);
            if (!s.isEmpty() && s.is(item)) {
                int take = Math.min(left, s.getCount());
                s.shrink(take);
                left -= take;
            }
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}
