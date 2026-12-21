package com.wereworld.enchantment;

import com.wereworld.WereWorld;
import com.wereworld.item.EnchantedMineralItem;
import com.wereworld.network.OpenGuaranteedEnchantPayload;
import com.wereworld.network.OpenGuaranteedEnchantPayload.EnchantEntry;
import com.wereworld.network.SyncEnchantRerollPayload;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEnchantItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = WereWorld.MODID)
public class EnchantRerollManager {

    public static final int XP_GUARANTEED_TARGET = 100;
    public static final int MINERAL_GUARANTEED_TARGET = 1000;

    private static final String TAG_XP_REROLLS = "wereworld_reroll_xp";
    private static final String TAG_MINERAL_REROLLS = "wereworld_reroll_mineral";
    private static final String TAG_XP_BOOST = "wereworld_reroll_xp_boost";

    private static final Map<Integer, Integer> SEED_XP_BOOST = new ConcurrentHashMap<>();

    public static int getSeedXpBoost(int seed) {
        return SEED_XP_BOOST.getOrDefault(seed, 0);
    }

    public static void rerollWithXp(ServerPlayer sp) {
        if (!(sp.containerMenu instanceof EnchantmentMenu menu)) return;
        EnchantmentMenuBridge bridge = (EnchantmentMenuBridge) menu;
        ItemStack target = bridge.wereworld$getEnchantSlots().getItem(0);
        if (target.isEmpty() || !target.isEnchantable()) return;

        if (!sp.isCreative() && sp.experienceLevel < 1) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.reroll_need_xp"), true);
            return;
        }
        if (!sp.isCreative()) {
            sp.giveExperienceLevels(-1);
        }

        var pd = sp.getPersistentData();
        int xpCount = pd.getIntOr(TAG_XP_REROLLS, 0) + 1;
        int boost = Math.min(3, pd.getIntOr(TAG_XP_BOOST, 0) + 1);
        pd.putInt(TAG_XP_REROLLS, xpCount);
        pd.putInt(TAG_XP_BOOST, boost);

        int newSeed = sp.getRandom().nextInt();
        SEED_XP_BOOST.put(newSeed, boost);
        if (SEED_XP_BOOST.size() > 256) SEED_XP_BOOST.clear();
        SEED_XP_BOOST.put(newSeed, boost);

        bridge.wereworld$applySeed(newSeed);
        sp.level().playSound(null, sp.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.8F, 1.3F);
        syncTo(sp);
    }

    public static void rerollWithMinerals(ServerPlayer sp) {
        if (!(sp.containerMenu instanceof EnchantmentMenu menu)) return;
        EnchantmentMenuBridge bridge = (EnchantmentMenuBridge) menu;
        var slots = bridge.wereworld$getEnchantSlots();
        ItemStack target = slots.getItem(0);
        ItemStack fuel = slots.getItem(1);
        if (target.isEmpty() || !target.isEnchantable()) return;

        boolean validFuel = !fuel.isEmpty() && (fuel.is(Items.LAPIS_LAZULI) || fuel.getItem() instanceof EnchantedMineralItem);
        if (!validFuel && !sp.isCreative()) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.reroll_need_mineral"), true);
            return;
        }
        if (!sp.isCreative() && !fuel.isEmpty()) {
            fuel.shrink(1);
            if (fuel.isEmpty()) {
                slots.setItem(1, ItemStack.EMPTY);
            }
        }

        // Capturar las pistas MOSTRADAS al jugador (enchantClue[0..2]), no los encantamientos ocultos internos
        Set<Integer> prevShownClues = new HashSet<>();
        for (int i = 0; i < 3; i++) {
            if (menu.enchantClue[i] >= 0) {
                prevShownClues.add(menu.enchantClue[i]);
            }
        }

        var pd = sp.getPersistentData();
        int mineralCount = pd.getIntOr(TAG_MINERAL_REROLLS, 0) + 1;
        pd.putInt(TAG_MINERAL_REROLLS, mineralCount);
        int curBoost = pd.getIntOr(TAG_XP_BOOST, 0);

        int bestSeed = sp.getRandom().nextInt();
        int bestOverlap = Integer.MAX_VALUE;

        // Buscar semilla que maximice la variedad respecto a los 3 encantamientos mostrados
        for (int attempt = 0; attempt < 24; attempt++) {
            int candSeed = sp.getRandom().nextInt();
            if (curBoost > 0) SEED_XP_BOOST.put(candSeed, curBoost);
            bridge.wereworld$applySeed(candSeed);

            int overlap = 0;
            int validCount = 0;
            for (int i = 0; i < 3; i++) {
                int clue = menu.enchantClue[i];
                if (clue >= 0) {
                    validCount++;
                    if (prevShownClues.contains(clue)) overlap++;
                }
            }
            if (validCount > 0 && overlap == 0) {
                bestSeed = candSeed;
                bestOverlap = 0;
                break;
            }
            if (overlap < bestOverlap) {
                bestOverlap = overlap;
                bestSeed = candSeed;
            }
        }

        if (curBoost > 0) SEED_XP_BOOST.put(bestSeed, curBoost);
        bridge.wereworld$applySeed(bestSeed);
        sp.level().playSound(null, sp.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.2F);
        syncTo(sp);
    }

    public static void openGuaranteedSelector(ServerPlayer sp) {
        if (!(sp.containerMenu instanceof EnchantmentMenu menu) || !(sp.level() instanceof ServerLevel sl)) return;
        var pd = sp.getPersistentData();
        int xpCount = pd.getIntOr(TAG_XP_REROLLS, 0);
        int minCount = pd.getIntOr(TAG_MINERAL_REROLLS, 0);
        if (xpCount < XP_GUARANTEED_TARGET && minCount < MINERAL_GUARANTEED_TARGET) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.reroll_not_ready"), true);
            return;
        }

        EnchantmentMenuBridge bridge = (EnchantmentMenuBridge) menu;
        ItemStack target = bridge.wereworld$getEnchantSlots().getItem(0);
        if (target.isEmpty()) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.reroll_need_item"), true);
            return;
        }

        var reg = sl.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var tagOpt = reg.get(EnchantmentTags.IN_ENCHANTING_TABLE);
        if (tagOpt.isEmpty()) return;

        List<EnchantEntry> entries = new ArrayList<>();
        boolean isBook = target.is(Items.BOOK) || target.is(Items.ENCHANTED_BOOK);
        for (Holder<Enchantment> holder : tagOpt.get()) {
            Enchantment ench = holder.value();
            if (isBook || target.supportsEnchantment(holder)) {
                Identifier id = holder.unwrapKey().map(k -> k.identifier()).orElse(null);
                if (id != null) {
                    entries.add(new EnchantEntry(id.toString(), ench.description().getString(), ench.getMaxLevel()));
                }
            }
        }
        entries.sort((a, b) -> a.displayName().compareToIgnoreCase(b.displayName()));
        OpenGuaranteedEnchantPayload.send(sp, entries);
    }

    public static void applyGuaranteedEnchant(ServerPlayer sp, String enchantIdStr, int level) {
        if (!(sp.containerMenu instanceof EnchantmentMenu menu) || !(sp.level() instanceof ServerLevel sl)) return;
        var pd = sp.getPersistentData();
        int xpCount = pd.getIntOr(TAG_XP_REROLLS, 0);
        int minCount = pd.getIntOr(TAG_MINERAL_REROLLS, 0);
        if (xpCount < XP_GUARANTEED_TARGET && minCount < MINERAL_GUARANTEED_TARGET) return;

        EnchantmentMenuBridge bridge = (EnchantmentMenuBridge) menu;
        var slots = bridge.wereworld$getEnchantSlots();
        ItemStack target = slots.getItem(0);
        if (target.isEmpty()) return;

        Identifier id = Identifier.tryParse(enchantIdStr);
        if (id == null) return;
        var reg = sl.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var key = net.minecraft.resources.ResourceKey.create(Registries.ENCHANTMENT, id);
        var holderOpt = reg.get(key);
        if (holderOpt.isEmpty()) return;

        Holder<Enchantment> holder = holderOpt.get();
        boolean isBook = target.is(Items.BOOK) || target.is(Items.ENCHANTED_BOOK);
        if (!isBook && !target.supportsEnchantment(holder)) return;
        int clampedLevel = Math.clamp(level, 1, holder.value().getMaxLevel());
        ItemStack enchanted = target.getItem().applyEnchantments(target, List.of(new EnchantmentInstance(holder, clampedLevel)));
        slots.setItem(0, enchanted);
        slots.setChanged();

        if (xpCount >= XP_GUARANTEED_TARGET) {
            pd.putInt(TAG_XP_REROLLS, xpCount - XP_GUARANTEED_TARGET);
        } else {
            pd.putInt(TAG_MINERAL_REROLLS, minCount - MINERAL_GUARANTEED_TARGET);
        }

        sp.level().playSound(null, sp.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.0F, 1.1F);
        sp.sendSystemMessage(Component.translatable("message.wereworld.guaranteed_applied",
                holder.value().description(), clampedLevel), true);
        syncTo(sp);
    }

    public static void syncTo(ServerPlayer sp) {
        var pd = sp.getPersistentData();
        PacketDistributor.sendToPlayer(sp, new SyncEnchantRerollPayload(
                pd.getIntOr(TAG_XP_REROLLS, 0),
                pd.getIntOr(TAG_MINERAL_REROLLS, 0),
                pd.getIntOr(TAG_XP_BOOST, 0)
        ));
    }

    @SubscribeEvent
    public static void onPlayerEnchant(PlayerEnchantItemEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            sp.getPersistentData().putInt(TAG_XP_BOOST, 0);
            syncTo(sp);
        }
    }

    @SubscribeEvent
    public static void onContainerOpen(PlayerContainerEvent.Open event) {
        if (event.getEntity() instanceof ServerPlayer sp && event.getContainer() instanceof EnchantmentMenu) {
            syncTo(sp);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            syncTo(sp);
        }
    }
}
