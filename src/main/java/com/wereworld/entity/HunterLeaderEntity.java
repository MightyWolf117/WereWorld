package com.wereworld.entity;

import com.wereworld.lycanthropy.LycanthropyManager;
import com.wereworld.rpg.ProgressionManager;
import com.wereworld.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Líder de los Cazadores: NPC de facción que asigna misiones de exterminio
 * (Licántropos Salvajes, Licántropos Verdaderos y Jefes).
 */
public class HunterLeaderEntity extends HunterEntity {

    public HunterLeaderEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createLeaderAttributes() {
        return HunterEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 80.0D)
                .add(Attributes.ATTACK_DAMAGE, 11.0D)
                .add(Attributes.ARMOR, 10.0D);
    }

    @Override
    public void equipHunterGear() {
        this.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        this.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.STEEL_CHESTPLATE.get()));
        this.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.STEEL_LEGGINGS.get()));
        this.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.STEEL_BOOTS.get()));
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.SILVER_SWORD.get()));
        this.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide() || hand != InteractionHand.MAIN_HAND || !(player instanceof ServerPlayer sp)) {
            return InteractionResult.SUCCESS;
        }
        if (LycanthropyManager.isTransformed(sp)) {
            sp.sendSystemMessage(Component.literal("§c[Líder Cazador] ¡Un monstruo en nuestra aldea! ¡A las armas!"));
            this.setTarget(sp);
            return InteractionResult.SUCCESS;
        }
        int karma = sp.getPersistentData().getIntOr("wereworld_karma", 0);
        if (karma < 0) {
            sp.sendSystemMessage(Component.literal("§c[Líder Cazador] Tu karma oscuro te delata. No confiamos en ti."));
            return InteractionResult.SUCCESS;
        }

        var pd = sp.getPersistentData();
        var curFaction = com.wereworld.faction.FactionManager.getFaction(sp);
        if (curFaction == com.wereworld.faction.FactionType.WILD_WEREWOLVES
                || curFaction == com.wereworld.faction.FactionType.TRUE_WEREWOLVES) {
            sp.sendSystemMessage(Component.literal("§c[Líder Cazador] ¡Sirves a las bestias! ¡Eres enemigo de la Orden!"));
            this.setTarget(sp);
            return InteractionResult.SUCCESS;
        }
        if (curFaction == com.wereworld.faction.FactionType.NONE) {
            com.wereworld.faction.FactionManager.joinFaction(sp, com.wereworld.faction.FactionType.HUNTERS);
        }

        // Misión secundaria de facción (Asalto / No Muertos & Wither / Armamento & Pociones)
        if (!com.wereworld.faction.FactionType.HUNTERS.id.equals(pd.getStringOr(com.wereworld.faction.FactionQuestManager.KEY_QUEST_FACTION, ""))) {
            com.wereworld.faction.FactionQuestManager.assignHunterSideQuest(sp, 0);
        } else {
            com.wereworld.faction.FactionQuestManager.tryCompleteHunterSideQuest(sp);
        }

        int mType = pd.getIntOr("wereworld_hunter_mission_type", -1);
        int prog = pd.getIntOr("wereworld_hunter_mission_prog", 0);
        int goal = pd.getIntOr("wereworld_hunter_mission_goal", 1);

        if (mType < 0) {
            assignNextMission(sp, 0);
            return InteractionResult.SUCCESS;
        }

        if (prog >= goal) {
            // Entregar recompensa
            sp.getInventory().add(new ItemStack(ModItems.SILVER_INGOT.get(), 6 + mType * 2));
            if (mType == 2) {
                sp.getInventory().add(new ItemStack(ModItems.WOLFITE_INGOT.get(), 2));
            }
            ProgressionManager.grantProgressionXp(sp, 250 + mType * 150);
            com.wereworld.faction.FactionManager.addReputation(sp, 40 + mType * 20);
            sp.playSound(SoundEvents.PLAYER_LEVELUP, 1.0F, 1.2F);
            sp.sendSystemMessage(Component.literal("§a[Líder Cazador] ¡Excelente cacería! Toma tu recompensa y XP de progresión."));
            int next = (mType + 1) % 3;
            assignNextMission(sp, next);
        } else {
            String desc = switch (mType) {
                case 0 -> "Elimina Licántropos Salvajes (" + prog + "/" + goal + ")";
                case 1 -> "Elimina Licántropos Verdaderos (" + prog + "/" + goal + ")";
                default -> "Derrota a un Jefe (Nyxar o Cerbero) (" + prog + "/" + goal + ")";
            };
            sp.sendSystemMessage(Component.literal("§e[Líder Cazador] §fMisión activa: §b" + desc));
        }
        return InteractionResult.SUCCESS;
    }

    private static void assignNextMission(ServerPlayer sp, int type) {
        int goal = switch (type) {
            case 0 -> 5;
            case 1 -> 3;
            default -> 1;
        };
        var pd = sp.getPersistentData();
        pd.putInt("wereworld_hunter_mission_type", type);
        pd.putInt("wereworld_hunter_mission_prog", 0);
        pd.putInt("wereworld_hunter_mission_goal", goal);
        String msg = switch (type) {
            case 0 -> "Caza 5 Licántropos Salvajes que merodean los bosques.";
            case 1 -> "Incursiona contra la Nación de los Lobos y elimina 3 Licántropos Verdaderos.";
            default -> "Derrota a Nyxar o a Cerbero para demostrar tu valía.";
        };
        sp.sendSystemMessage(Component.literal("§6[Líder Cazador] §fNueva misión: §e" + msg));
    }
}
