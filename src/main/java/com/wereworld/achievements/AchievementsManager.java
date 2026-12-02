package com.wereworld.achievements;

import com.wereworld.WereWorld;
import com.wereworld.lycanthropy.LycanthropyManager;
import com.wereworld.network.SyncAchievementsPayload;
import com.wereworld.nutrition.DietType;
import com.wereworld.nutrition.NutritionManager;
import com.wereworld.registry.ModItems;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Sistema de Logros Retroactivos de WereWorld 2.0:
 * Evalúa automáticamente el progreso pasado y presente del jugador.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class AchievementsManager {

    public static int clientUnlockedMask = 0;

    public static final String[] ACHIEVEMENT_IDS = {
            "first_bite",
            "alpha_ascension",
            "pack_dance",
            "balanced_diet",
            "diet_specialist",
            "nyxar_slayer",
            "cerberus_slayer",
            "pit_survivor",
            "legendary_arsenal"
    };

    public static int evaluateMask(ServerPlayer sp) {
        var pd = sp.getPersistentData();
        int mask = 0;

        if (LycanthropyManager.isLycanthrope(sp)) mask |= (1 << 0);
        if (pd.getBooleanOr("wereworld_is_alpha", false)) mask |= (1 << 1);
        if (pd.getBooleanOr("wereworld_ach_pack_dance", false)) mask |= (1 << 2);

        DietType diet = NutritionManager.getDiet(sp);
        if (diet == DietType.BALANCED) mask |= (1 << 3);
        if (diet == DietType.CARNIVORE || diet == DietType.VEGETARIAN) mask |= (1 << 4);

        if (pd.getBooleanOr("wereworld_ach_nyxar_slain", false)) mask |= (1 << 5);
        if (pd.getBooleanOr("wereworld_ach_cerberus_slain", false) || hasItem(sp, ModItems.CERBERUS_HEART.get())) {
            mask |= (1 << 6);
        }
        if (pd.getBooleanOr("wereworld_ach_pit_cleared", false)) mask |= (1 << 7);

        if (hasItem(sp, ModItems.PRIMORDIAL_WOLF_FANG.get())
                || hasItem(sp, ModItems.LUPINE_GREATSWORD.get())
                || hasItem(sp, ModItems.INFERNAL_PREDATOR_BLADE.get())
                || hasItem(sp, ModItems.ASCENDED_HUNTER_BOW.get())
                || hasItem(sp, ModItems.CURSED_WARRIOR_AXE.get())) {
            mask |= (1 << 8);
        }

        // Persistir retroactivamente y otorgar en la pestaña de Progresos vanilla
        int prev = pd.getIntOr("wereworld_ach_mask", 0);
        int merged = prev | mask;
        if (merged != prev) {
            pd.putInt("wereworld_ach_mask", merged);
        }
        grantVanillaAdvancements(sp, merged);
        return merged;
    }

    private static void grantVanillaAdvancements(ServerPlayer sp, int mask) {
        var server = ((net.minecraft.server.level.ServerLevel) sp.level()).getServer();
        var advs = server.getAdvancements();
        for (int i = 0; i < ACHIEVEMENT_IDS.length; i++) {
            if ((mask & (1 << i)) != 0) {
                var holder = advs.get(net.minecraft.resources.Identifier.fromNamespaceAndPath(WereWorld.MODID, ACHIEVEMENT_IDS[i]));
                if (holder != null && !sp.getAdvancements().getOrStartProgress(holder).isDone()) {
                    sp.getAdvancements().award(holder, "unlock");
                }
            }
        }
    }

    private static boolean hasItem(ServerPlayer sp, net.minecraft.world.item.Item item) {
        for (int i = 0; i < sp.getInventory().getContainerSize(); i++) {
            ItemStack st = sp.getInventory().getItem(i);
            if (st.is(item)) return true;
        }
        return false;
    }

    public static void syncTo(ServerPlayer sp) {
        PacketDistributor.sendToPlayer(sp, new SyncAchievementsPayload(evaluateMask(sp)));
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            syncTo(sp);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer sp && sp.tickCount % 100 == 0) {
            syncTo(sp);
        }
    }
}
