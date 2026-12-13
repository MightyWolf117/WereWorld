package com.wereworld.faction;

import com.wereworld.WereWorld;
import com.wereworld.entity.AlphaWerewolfEntity;
import com.wereworld.entity.CerberusBossEntity;
import com.wereworld.entity.NyxarBossEntity;
import com.wereworld.entity.TrueWerewolfEntity;
import com.wereworld.entity.WerewolfEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Controlador de progreso de misiones de facción (Líder Cazador y Okchan)
 * y vigilancia de saqueos en la Nación de los Lobos.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class FactionMissionHandler {

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer sp)) {
            return;
        }
        LivingEntity victim = event.getEntity();
        var pd = sp.getPersistentData();

        // 1. Misiones de Líder Cazador
        int hType = pd.getIntOr("wereworld_hunter_mission_type", -1);
        if (hType >= 0) {
            int cur = pd.getIntOr("wereworld_hunter_mission_prog", 0);
            int target = pd.getIntOr("wereworld_hunter_mission_goal", 1);
            boolean match = switch (hType) {
                case 0 -> (victim instanceof WerewolfEntity) && !(victim instanceof AlphaWerewolfEntity);
                case 1 -> (victim instanceof TrueWerewolfEntity);
                case 2 -> (victim instanceof NyxarBossEntity || victim instanceof CerberusBossEntity);
                default -> false;
            };
            if (match && cur < target) {
                cur++;
                pd.putInt("wereworld_hunter_mission_prog", cur);
                sp.sendSystemMessage(Component.literal("§e[Misión Cazador] §fProgreso: §a" + cur + "/" + target));
            }
        }

        // 2. Misiones de Okchan, el Alfa Verdadero
        int oType = pd.getIntOr("wereworld_okchan_mission_type", -1);
        if (oType >= 0 && oType < 2) {
            int cur = pd.getIntOr("wereworld_okchan_mission_prog", 0);
            int target = pd.getIntOr("wereworld_okchan_mission_goal", 1);
            boolean match = switch (oType) {
                case 0 -> (victim instanceof WerewolfEntity) && !(victim instanceof AlphaWerewolfEntity);
                case 1 -> (victim instanceof AlphaWerewolfEntity);
                default -> false;
            };
            if (match && cur < target) {
                cur++;
                pd.putInt("wereworld_okchan_mission_prog", cur);
                sp.sendSystemMessage(Component.literal("§b[Misión de Okchan] §fProgreso: §a" + cur + "/" + target));
            }
        }
    }

    @SubscribeEvent
    public static void onChestOpen(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof ServerPlayer sp)) {
            return;
        }
        if (sp.isCreative() || sp.isSpectator()) {
            return;
        }
        var state = event.getLevel().getBlockState(event.getPos());
        if (!state.is(Blocks.CHEST) && !state.is(Blocks.BARREL)) {
            return;
        }
        int karma = sp.getPersistentData().getIntOr("wereworld_karma", 0);
        if (karma < 0) {
            // Saqueo detectado por guardias licántropos verdaderos
            var guards = event.getLevel().getEntitiesOfClass(
                    TrueWerewolfEntity.class,
                    sp.getBoundingBox().inflate(24.0),
                    tw -> tw.isAlive() && tw.isGuard());
            for (TrueWerewolfEntity guard : guards) {
                guard.setTarget(sp);
            }
            if (!guards.isEmpty()) {
                sp.sendSystemMessage(Component.literal("§c[Nación de los Lobos] ¡Los Guardias Licántropos han detectado tu saqueo!"));
            }
        }
    }
}
