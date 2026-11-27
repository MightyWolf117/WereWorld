package com.wereworld.event;

import com.wereworld.WereWorld;

import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = WereWorld.MODID)
public class VillagerFollowHandler {
    private static class FollowTarget {
        final UUID playerId;
        final Villager villager;
        int ticksRemaining;

        FollowTarget(UUID playerId, Villager villager, int ticksRemaining) {
            this.playerId = playerId;
            this.villager = villager;
            this.ticksRemaining = ticksRemaining;
        }
    }

    private static final Map<UUID, FollowTarget> ACTIVE_FOLLOWS = new ConcurrentHashMap<>();

    public static void makeVillagerFollow(Villager villager, Player player, int durationTicks) {
        ACTIVE_FOLLOWS.put(villager.getUUID(), new FollowTarget(player.getUUID(), villager, durationTicks));
        villager.getNavigation().moveTo(player, 0.6);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || ACTIVE_FOLLOWS.isEmpty()) {
            return;
        }

        UUID pId = player.getUUID();
        Iterator<Map.Entry<UUID, FollowTarget>> it = ACTIVE_FOLLOWS.entrySet().iterator();

        while (it.hasNext()) {
            Map.Entry<UUID, FollowTarget> entry = it.next();
            FollowTarget target = entry.getValue();

            if (target.playerId.equals(pId)) {
                target.ticksRemaining--;

                if (target.ticksRemaining <= 0 || !target.villager.isAlive() || !player.isAlive()
                        || target.villager.level() != player.level()) {
                    it.remove();
                    continue;
                }

                if (target.ticksRemaining % 10 == 0) {
                    target.villager.getNavigation().moveTo(player, 0.65);
                }
            }
        }
    }
}
