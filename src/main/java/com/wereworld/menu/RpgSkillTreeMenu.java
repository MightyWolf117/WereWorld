package com.wereworld.menu;

import com.wereworld.registry.ModBlocks;
import com.wereworld.registry.ModItems;
import com.wereworld.registry.ModMenus;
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
 * Botones:
 *  0..3  = +1 Paso en Rama 0..3 (10 XP c/u)
 *  10..13 = +5 Pasos en Rama 0..3 (50 XP c/u)
 *  20..23 = Desbloquear Pasiva Definitiva de Rama 0..3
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
        data.setDirty();
        RpgStatsManager.recalculateAndApply(sp);
        sp.level().playSound(null, sp.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.8F, 1.2F);
        return true;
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
