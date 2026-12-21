package com.wereworld.menu;

import com.wereworld.lycanthropy.LycanthropyManager;
import com.wereworld.registry.ModMenus;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public class LycanthropeMenu extends AbstractContainerMenu {
    public static final int DATA_COUNT = 12;

    public static final int DATA_KARMA = 0;
    public static final int DATA_CONTROL = 1;
    public static final int DATA_WILD = 2;
    public static final int DATA_EVO_POINTS = 3;
    public static final int DATA_KILLS = 4;
    public static final int DATA_IS_ALPHA = 5;
    public static final int DATA_TRANSFORMED = 6;
    public static final int DATA_ALPHA_HP = 7;
    public static final int DATA_ALPHA_DEF = 8;
    public static final int DATA_ALPHA_SPD = 9;
    public static final int DATA_ALPHA_JUMP = 10;
    public static final int DATA_ALPHA_ATK = 11;

    private final ContainerData data;
    private final Player player;

    public LycanthropeMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, createServerData(playerInventory.player));
    }

    public LycanthropeMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf extraData) {
        this(containerId, playerInventory, new SimpleContainerData(DATA_COUNT));
    }

    public LycanthropeMenu(int containerId, Inventory playerInventory, ContainerData data) {
        super(ModMenus.LYCANTHROPE_MENU.get(), containerId);
        this.player = playerInventory.player;
        this.data = data;
        this.addDataSlots(data);
    }

    private static ContainerData createServerData(Player player) {
        return new ContainerData() {
            @Override
            public int get(int index) {
                var d = player.getPersistentData();
                return switch (index) {
                    case DATA_KARMA -> d.getIntOr("wereworld_karma", 0) + 10000;
                    case DATA_CONTROL -> d.getIntOr("wereworld_control_level", 0);
                    case DATA_WILD -> d.getIntOr("wereworld_wild_level", 0);
                    case DATA_EVO_POINTS -> d.getIntOr("wereworld_evolution_points", 0);
                    case DATA_KILLS -> d.getIntOr("wereworld_kill_count", 0);
                    case DATA_IS_ALPHA -> d.getBooleanOr("wereworld_is_alpha", false) ? 1 : 0;
                    case DATA_TRANSFORMED -> d.getBooleanOr("wereworld_transformed", false) ? 1 : 0;
                    case DATA_ALPHA_HP -> d.getIntOr("wereworld_alpha_health", 0);
                    case DATA_ALPHA_DEF -> d.getIntOr("wereworld_alpha_defense", 0);
                    case DATA_ALPHA_SPD -> d.getIntOr("wereworld_alpha_speed", 0);
                    case DATA_ALPHA_JUMP -> d.getIntOr("wereworld_alpha_jump", 0);
                    case DATA_ALPHA_ATK -> d.getIntOr("wereworld_alpha_attack", 0);
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
                var d = player.getPersistentData();
                switch (index) {
                    case DATA_KARMA -> d.putInt("wereworld_karma", value - 10000);
                    case DATA_CONTROL -> d.putInt("wereworld_control_level", value);
                    case DATA_WILD -> d.putInt("wereworld_wild_level", value);
                    case DATA_EVO_POINTS -> d.putInt("wereworld_evolution_points", value);
                    case DATA_KILLS -> d.putInt("wereworld_kill_count", value);
                    case DATA_IS_ALPHA -> d.putBoolean("wereworld_is_alpha", value == 1);
                    case DATA_TRANSFORMED -> d.putBoolean("wereworld_transformed", value == 1);
                    case DATA_ALPHA_HP -> d.putInt("wereworld_alpha_health", value);
                    case DATA_ALPHA_DEF -> d.putInt("wereworld_alpha_defense", value);
                    case DATA_ALPHA_SPD -> d.putInt("wereworld_alpha_speed", value);
                    case DATA_ALPHA_JUMP -> d.putInt("wereworld_alpha_jump", value);
                    case DATA_ALPHA_ATK -> d.putInt("wereworld_alpha_attack", value);
                }
            }

            @Override
            public int getCount() {
                return DATA_COUNT;
            }
        };
    }

    public int getKarma() {
        return this.data.get(DATA_KARMA) - 10000;
    }

    public int getControlLevel() {
        return this.data.get(DATA_CONTROL);
    }

    public int getWildLevel() {
        return this.data.get(DATA_WILD);
    }

    public int getEvolutionPoints() {
        return this.data.get(DATA_EVO_POINTS);
    }

    public int getKillCount() {
        return this.data.get(DATA_KILLS);
    }

    public boolean isAlpha() {
        return this.data.get(DATA_IS_ALPHA) == 1;
    }

    public boolean isTransformed() {
        return this.data.get(DATA_TRANSFORMED) == 1;
    }

    public int getAlphaStat(int statIndex) {
        return switch (statIndex) {
            case 0 -> this.data.get(DATA_ALPHA_HP);
            case 1 -> this.data.get(DATA_ALPHA_DEF);
            case 2 -> this.data.get(DATA_ALPHA_SPD);
            case 3 -> this.data.get(DATA_ALPHA_JUMP);
            case 4 -> this.data.get(DATA_ALPHA_ATK);
            default -> 0;
        };
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (player.level().isClientSide()) {
            return true;
        }

        var d = player.getPersistentData();
        switch (id) {
            case 0 -> { // Alternar forma
                LycanthropyManager.toggleForm(player);
            }
            case 1 -> { // Mejorar Control (+1 Nivel)
                int current = d.getIntOr("wereworld_control_level", 0);
                if (current < 100 && (player.experienceLevel >= 1 || player.isCreative())) {
                    if (!player.isCreative()) {
                        player.giveExperienceLevels(-1);
                    }
                    d.putInt("wereworld_control_level", current + 1);
                    LycanthropyManager.applyAttributes(player);
                    player.sendSystemMessage(Component.translatable("message.wereworld.control_level_up", current + 1));
                }
            }
            case 2 -> { // Mejorar Salvaje (+1 Nivel)
                int current = d.getIntOr("wereworld_wild_level", 0);
                if (current < 100 && (player.experienceLevel >= 1 || player.isCreative())) {
                    if (!player.isCreative()) {
                        player.giveExperienceLevels(-1);
                    }
                    d.putInt("wereworld_wild_level", current + 1);
                    LycanthropyManager.applyAttributes(player);
                    player.sendSystemMessage(Component.translatable("message.wereworld.wild_level_up", current + 1));
                }
            }
            case 3 -> { // Desbloquear Evolución Alfa
                int points = d.getIntOr("wereworld_evolution_points", 0);
                boolean isAlpha = d.getBooleanOr("wereworld_is_alpha", false);
                if (!isAlpha && (points >= 100 || player.isCreative())) {
                    if (!d.getBooleanOr("wereworld_alpha_cinematic_seen", false)
                            && player instanceof net.minecraft.server.level.ServerPlayer sp) {
                        sp.closeContainer();
                        com.wereworld.lycanthropy.AlphaCinematicManager.startCinematic(sp);
                    } else {
                        d.putBoolean("wereworld_is_alpha", true);
                        LycanthropyManager.applyAttributes(player);
                        player.sendSystemMessage(Component.translatable("message.wereworld.evolved_to_alpha"));
                    }
                }
            }
            case 4 -> upgradeAlphaStat(player, "wereworld_alpha_health", "HP");
            case 5 -> upgradeAlphaStat(player, "wereworld_alpha_defense", "DEF");
            case 6 -> upgradeAlphaStat(player, "wereworld_alpha_speed", "SPD");
            case 7 -> upgradeAlphaStat(player, "wereworld_alpha_jump", "JMP");
            case 8 -> upgradeAlphaStat(player, "wereworld_alpha_attack", "ATK");
        }
        if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
            LycanthropyManager.syncToClient(sp);
        }
        return true;
    }

    private void upgradeAlphaStat(Player player, String tag, String name) {
        var d = player.getPersistentData();
        if (!d.getBooleanOr("wereworld_is_alpha", false)) {
            return;
        }
        int cur = d.getIntOr(tag, 0);
        if (cur >= 20) {
            return;
        }
        if (!player.isCreative()) {
            int evoPts = d.getIntOr("wereworld_evolution_points", 0);
            if (evoPts >= 1) {
                d.putInt("wereworld_evolution_points", evoPts - 1);
            } else if (!consumeCerberusHeart(player)) {
                player.sendSystemMessage(Component.literal("§cNecesitas 1 Punto de Evolución o 1 Corazón de Cerbero para mejorar " + name + "."));
                return;
            }
        }
        d.putInt(tag, cur + 1);
        LycanthropyManager.applyAttributes(player);
        player.sendSystemMessage(Component.translatable("message.wereworld.alpha_stat_upgraded", name, cur + 1));
    }

    private static boolean consumeCerberusHeart(Player player) {
        var heartItem = com.wereworld.registry.ModItems.CERBERUS_HEART.get();
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack st = inv.getItem(i);
            if (!st.isEmpty() && st.is(heartItem)) {
                st.shrink(1);
                return true;
            }
        }
        return false;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.isAlive() && player.getPersistentData().getBooleanOr("wereworld_lycanthrope", false);
    }
}
