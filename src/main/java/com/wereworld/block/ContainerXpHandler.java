package com.wereworld.block;

import com.wereworld.WereWorld;
import com.wereworld.block.entity.BreadOvenBlockEntity;
import com.wereworld.block.entity.FoundryBlockEntity;
import com.wereworld.menu.BreadOvenMenu;
import com.wereworld.menu.FoundryMenu;
import com.wereworld.mixin.AbstractFurnaceAccessor;
import com.wereworld.mixin.AbstractFurnaceMenuAccessor;
import com.wereworld.mixin.HopperMenuAccessor;
import com.wereworld.network.SyncContainerXpPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Rastrea, sincroniza y permite recolectar la XP acumulada en Hornos vanilla,
 * Fundidora, Horno de Pan y Tolvas conectadas hacia arriba (incluyendo cadenas
 * verticales),
 * sin necesidad de retirar el ítem cocinado.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public final class ContainerXpHandler {

    private static final int MAX_HOPPER_CHAIN_UP = 6;
    private static final Map<UUID, Float> LAST_SYNCED_XP = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> LAST_SYNCED_MENU = new ConcurrentHashMap<>();

    private ContainerXpHandler() {
    }

    @SubscribeEvent
    public static void onContainerOpen(PlayerContainerEvent.Open event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            syncForOpenMenu(sp, event.getContainer(), true);
        }
    }

    @SubscribeEvent
    public static void onContainerClose(PlayerContainerEvent.Close event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            LAST_SYNCED_XP.remove(sp.getUUID());
            LAST_SYNCED_MENU.remove(sp.getUUID());
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp))
            return;
        if (sp.tickCount % 10 != 0)
            return;
        AbstractContainerMenu menu = sp.containerMenu;
        if (isSupportedMenu(menu)) {
            syncForOpenMenu(sp, menu, false);
        }
    }

    private static boolean isSupportedMenu(AbstractContainerMenu menu) {
        return menu instanceof AbstractFurnaceMenu
                || menu instanceof HopperMenu
                || menu instanceof FoundryMenu
                || menu instanceof BreadOvenMenu;
    }

    private static void syncForOpenMenu(ServerPlayer sp, AbstractContainerMenu menu, boolean force) {
        if (!(sp.level() instanceof ServerLevel sl) || !isSupportedMenu(menu))
            return;

        BlockEntity source = resolveXpSource(sl, menu);
        boolean hasSource = source != null;
        float xp = hasSource ? computeStoredXp(sl, source) : 0.0F;

        UUID id = sp.getUUID();
        Integer prevMenu = LAST_SYNCED_MENU.get(id);
        Float prevXp = LAST_SYNCED_XP.get(id);
        if (force || prevMenu == null || prevMenu != menu.containerId
                || prevXp == null || Math.abs(prevXp - xp) >= 0.01F) {
            LAST_SYNCED_MENU.put(id, menu.containerId);
            LAST_SYNCED_XP.put(id, xp);
            PacketDistributor.sendToPlayer(sp, new SyncContainerXpPayload(menu.containerId, xp, hasSource));
        }
    }

    public static void collectXpFromOpenMenu(ServerPlayer sp, int containerId) {
        AbstractContainerMenu menu = sp.containerMenu;
        if (menu == null || menu.containerId != containerId || !isSupportedMenu(menu))
            return;
        if (!(sp.level() instanceof ServerLevel sl))
            return;

        BlockEntity source = resolveXpSource(sl, menu);
        if (source == null) {
            syncForOpenMenu(sp, menu, true);
            return;
        }

        float stored = computeStoredXp(sl, source);
        if (stored <= 0.0F) {
            syncForOpenMenu(sp, menu, true);
            return;
        }

        int awarded = 0;
        if (source instanceof FoundryBlockEntity foundry) {
            awarded = Mth.floor(stored);
            foundry.awardStoredExperience(sp);
        } else if (source instanceof BreadOvenBlockEntity oven) {
            awarded = Mth.floor(stored);
            oven.awardStoredExperience(sp);
        } else if (source instanceof AbstractFurnaceBlockEntity furnace) {
            awarded = Mth.floor(stored);
            furnace.awardUsedRecipesAndPopExperience(sp);
            furnace.setChanged();
        }

        sp.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.7F, 1.0F + sp.getRandom().nextFloat() * 0.2F);
        int displayXp = Math.max(awarded, stored >= 0.5F ? 1 : 0);
        sp.sendSystemMessage(Component.translatable("message.wereworld.xp_collected", displayXp), true);
        syncForOpenMenu(sp, menu, true);
    }

    private static @Nullable BlockEntity resolveXpSource(ServerLevel sl, AbstractContainerMenu menu) {
        if (menu instanceof FoundryMenu fm) {
            return fm.getContainer() instanceof FoundryBlockEntity f ? f : null;
        }
        if (menu instanceof BreadOvenMenu bom) {
            return bom.getContainer() instanceof BreadOvenBlockEntity b ? b : null;
        }
        if (menu instanceof AbstractFurnaceMenu afm) {
            Container c = ((AbstractFurnaceMenuAccessor) afm).wereworld$getContainer();
            return c instanceof AbstractFurnaceBlockEntity f ? f : null;
        }
        if (menu instanceof HopperMenu hm) {
            Container c = ((HopperMenuAccessor) hm).wereworld$getHopper();
            if (c instanceof HopperBlockEntity hopper) {
                return findXpSourceAbove(sl, hopper.getBlockPos());
            }
        }
        return null;
    }

    /**
     * Sube desde una tolva (atravesando hasta {@link #MAX_HOPPER_CHAIN_UP} tolvas
     * apiladas)
     * para localizar un Horno vanilla, Fundidora (LEFT o RIGHT) u Horno de Pan
     * alimentándola.
     */
    private static @Nullable BlockEntity findXpSourceAbove(ServerLevel sl, BlockPos startPos) {
        BlockPos cur = startPos;
        for (int i = 0; i < MAX_HOPPER_CHAIN_UP; i++) {
            BlockPos above = cur.above();
            BlockEntity be = sl.getBlockEntity(above);
            if (be instanceof AbstractFurnaceBlockEntity || be instanceof FoundryBlockEntity
                    || be instanceof BreadOvenBlockEntity) {
                return be;
            }
            BlockState aboveState = sl.getBlockState(above);
            if (aboveState.getBlock() instanceof FoundryBlock) {
                BlockPos masterPos = FoundryBlock.getMasterPos(aboveState, above);
                if (sl.getBlockEntity(masterPos) instanceof FoundryBlockEntity foundry) {
                    return foundry;
                }
            }
            if (be instanceof HopperBlockEntity) {
                cur = above;
                continue;
            }
            break;
        }
        return null;
    }

    public static float computeStoredXp(ServerLevel sl, BlockEntity source) {
        if (source instanceof FoundryBlockEntity foundry) {
            return Math.max(0.0F, foundry.getStoredExperience());
        }
        if (source instanceof BreadOvenBlockEntity oven) {
            return Math.max(0.0F, oven.getStoredExperience());
        }
        if (source instanceof AbstractFurnaceBlockEntity furnace) {
            var map = ((AbstractFurnaceAccessor) furnace).wereworld$getRecipesUsed();
            if (map == null || map.isEmpty())
                return 0.0F;
            float total = 0.0F;
            for (var entry : map.reference2IntEntrySet()) {
                int count = entry.getIntValue();
                if (count <= 0)
                    continue;
                var opt = sl.recipeAccess().byKey(entry.getKey());
                if (opt.isPresent() && opt.get().value() instanceof AbstractCookingRecipe cooking) {
                    total += Math.max(0.0F, cooking.experience()) * count;
                }
            }
            return total;
        }
        return 0.0F;
    }
}
