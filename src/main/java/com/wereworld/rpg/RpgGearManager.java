package com.wereworld.rpg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wereworld.WereWorld;
import com.wereworld.item.RpgAccessoryItem;
import com.wereworld.registry.ModDataComponents;
import com.wereworld.registry.ModDataComponents.AccessoryData;

import net.minecraft.core.NonNullList;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * Almacenamiento persistente externo de los 6 slots de equipamiento especial RPG:
 * Guantes, Collar, Pendientes, Cinturón, Hombreras y Guardabrazos.
 */
public class RpgGearManager {

    public static final int GEAR_SLOTS = 6;

    public record GearRecord(String playerUuid, List<ItemStack> stacks) {
        public static final Codec<GearRecord> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.STRING.fieldOf("player_uuid").forGetter(GearRecord::playerUuid),
                ItemStack.OPTIONAL_CODEC.listOf().fieldOf("stacks").forGetter(GearRecord::stacks)
        ).apply(inst, GearRecord::new));
    }

    public static class RpgGearSavedData extends SavedData {
        public static final Codec<RpgGearSavedData> CODEC = GearRecord.CODEC.listOf()
                .fieldOf("gear_records")
                .xmap(RpgGearSavedData::new, d -> d.packAll())
                .codec();

        public static final SavedDataType<RpgGearSavedData> TYPE = new SavedDataType<>(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "rpg_gear_v1"),
                RpgGearSavedData::new,
                CODEC
        );

        private final Map<String, NonNullList<ItemStack>> inventories = new HashMap<>();

        public RpgGearSavedData() {}

        public RpgGearSavedData(List<GearRecord> list) {
            for (GearRecord rec : list) {
                NonNullList<ItemStack> slots = NonNullList.withSize(GEAR_SLOTS, ItemStack.EMPTY);
                for (int i = 0; i < Math.min(GEAR_SLOTS, rec.stacks().size()); i++) {
                    slots.set(i, rec.stacks().get(i).copy());
                }
                this.inventories.put(rec.playerUuid(), slots);
            }
        }

        private List<GearRecord> packAll() {
            List<GearRecord> out = new ArrayList<>();
            for (var entry : this.inventories.entrySet()) {
                out.add(new GearRecord(entry.getKey(), new ArrayList<>(entry.getValue())));
            }
            return out;
        }

        public NonNullList<ItemStack> getSlots(UUID playerId) {
            return this.inventories.computeIfAbsent(playerId.toString(), k -> {
                this.setDirty();
                return NonNullList.withSize(GEAR_SLOTS, ItemStack.EMPTY);
            });
        }
    }

    public static RpgGearSavedData getData(ServerLevel anyLevel) {
        ServerLevel overworld = anyLevel.getServer().overworld();
        ServerLevel target = overworld != null ? overworld : anyLevel;
        return target.getDataStorage().computeIfAbsent(RpgGearSavedData.TYPE);
    }

    public static Container getPlayerGearContainer(ServerPlayer player) {
        RpgGearSavedData data = getData((ServerLevel) player.level());
        NonNullList<ItemStack> slots = data.getSlots(player.getUUID());
        return new Container() {
            @Override public int getContainerSize() { return GEAR_SLOTS; }
            @Override public boolean isEmpty() {
                for (ItemStack s : slots) if (!s.isEmpty()) return false;
                return true;
            }
            @Override public ItemStack getItem(int slot) { return slots.get(slot); }
            @Override public ItemStack removeItem(int slot, int amount) {
                ItemStack cur = slots.get(slot);
                if (cur.isEmpty()) return ItemStack.EMPTY;
                ItemStack res = cur.split(amount);
                setChanged();
                return res;
            }
            @Override public ItemStack removeItemNoUpdate(int slot) {
                ItemStack cur = slots.get(slot);
                slots.set(slot, ItemStack.EMPTY);
                return cur;
            }
            @Override public void setItem(int slot, ItemStack stack) {
                slots.set(slot, stack);
                setChanged();
            }
            @Override public void setChanged() {
                data.setDirty();
                RpgStatsManager.recalculateAndApply(player);
            }
            @Override public boolean stillValid(Player p) { return true; }
            @Override public void clearContent() {
                slots.clear();
                setChanged();
            }
        };
    }

    /**
     * Calcula y aplica los bonos de los 6 accesorios equipados sobre el perfil RPG del jugador.
     */
    public static void applyGearBonuses(ServerPlayer player, RpgStatsProfile profile) {
        profile.gearFlatMaxHealth = 0.0;
        profile.gearFlatDefense = 0.0;
        profile.gearFlatAttack = 0.0;
        profile.gearFlatResistance = 0.0;
        profile.gearFlatPiercing = 0.0;
        profile.gearFlatCritChance = 0.0;
        profile.gearFlatCritDamage = 0.0;
        profile.gearFlatCritResistance = 0.0;

        profile.gearPctMaxHealth = 0.0;
        profile.gearPctDefense = 0.0;
        profile.gearPctAttack = 0.0;
        profile.gearPctResistance = 0.0;
        profile.gearPctPiercing = 0.0;
        profile.gearPctCritChance = 0.0;
        profile.gearPctCritDamage = 0.0;
        profile.gearPctCritResistance = 0.0;

        profile.ironSetPieces = 0;
        profile.goldSetPieces = 0;
        profile.diamondSetPieces = 0;
        profile.netheriteSetPieces = 0;
        profile.wolfiteSetPieces = 0;
        profile.trueWolfiteSetPieces = 0;
        profile.gearFlatLuck = 0.0;
        profile.gearPctLuck = 0.0;
        profile.gearFlatLifesteal = 0.0;
        profile.armoredStrikeActive = false;
        profile.luckySevenActive = false;
        profile.luckySevenDropBonusPct = 0.0;
        profile.luckySevenMitigationChancePct = 0.0;
        profile.diamondHardnessActive = false;
        profile.diamondBonusRange = 0.0;
        profile.inexhaustibleVitalityActive = false;
        profile.unleashedLycanthropyActive = false;
        profile.perfectUnityBonusPct = 0.0;

        int lightPieces = com.wereworld.event.SpecialGearHandler.countWerewolfLightArmorPieces(player);
        if (lightPieces > 0) {
            profile.gearFlatResistance += lightPieces * 10.0; // +10% resistencia por pieza (+40% set completo)
        }

        int[] tierCounts = new int[RpgAccessoryItem.Tier.values().length];
        NonNullList<ItemStack> slots = getData((ServerLevel) player.level()).getSlots(player.getUUID());
        for (ItemStack stack : slots) {
            if (stack.isEmpty() || !(stack.getItem() instanceof RpgAccessoryItem acc)) {
                continue;
            }
            tierCounts[acc.getTier().ordinal()]++;

            // 1. Stats por unidad según tier del accesorio
            profile.gearFlatMaxHealth += acc.getEffectiveHp(stack);
            profile.gearFlatAttack += acc.getEffectiveAtk(stack);
            profile.gearFlatDefense += acc.getEffectiveDef(stack);
            profile.gearFlatLuck += acc.getEffectiveLuck(stack);
            profile.gearFlatCritDamage += acc.getEffectiveCritDamage(stack);

            // 2. Stats de los hasta 5 minerales encantados engarzados
            AccessoryData data = stack.getOrDefault(ModDataComponents.ACCESSORY_DATA.get(), AccessoryData.EMPTY);
            for (String mineralId : data.sockets()) {
                switch (mineralId) {
                    case "iron" -> profile.gearFlatPiercing += 5.0;          // +5% perforación
                    case "gold" -> profile.gearFlatCritChance += 5.0;        // +5% prob. crítico
                    case "copper" -> profile.gearPctLuck += 10.0;            // +10% suerte
                    case "steel" -> profile.gearPctDefense += 8.0;           // +8% defensa
                    case "diamond" -> profile.gearFlatAttack += 5.0;         // +5 ataque
                    case "emerald" -> profile.gearPctAttack += 2.0;          // +2% ataque
                    case "wolfite" -> profile.gearFlatMaxHealth += 2.5;      // +2.5 vida máxima
                    case "true_wolfite" -> profile.gearFlatCritDamage += 10.0; // +10% daño crítico
                    case "silver" -> profile.gearFlatCritChance += 15.0;     // +15% prob. crítico
                    case "lead" -> profile.gearFlatResistance += 8.0;        // +8% resistencia
                    case "netherite" -> profile.gearFlatPiercing += 15.0;    // +15% perforación
                    case "golden_magic_infusion" -> profile.gearFlatLifesteal += 1.0; // +1% robo de vida
                }
            }
        }

        // 3. Efectos de Set (2 / 4 / 6 piezas)
        int ironCount = tierCounts[RpgAccessoryItem.Tier.IRON.ordinal()];
        profile.ironSetPieces = ironCount;
        if (ironCount >= 2) {
            profile.armoredStrikeActive = true;
            profile.gearPctDefense += (ironCount >= 6 ? 70.0 : (ironCount >= 4 ? 45.0 : 20.0));
        }

        int goldCount = tierCounts[RpgAccessoryItem.Tier.GOLD.ordinal()];
        profile.goldSetPieces = goldCount;
        if (goldCount >= 2) {
            profile.luckySevenActive = true;
            profile.luckySevenDropBonusPct = (goldCount >= 6 ? 60.0 : (goldCount >= 4 ? 38.0 : 15.0));
        }

        int diamondCount = tierCounts[RpgAccessoryItem.Tier.DIAMOND.ordinal()];
        profile.diamondSetPieces = diamondCount;
        if (diamondCount >= 2) {
            profile.diamondHardnessActive = true;
            profile.gearFlatPiercing += 50.0;
        }

        int netheriteCount = tierCounts[RpgAccessoryItem.Tier.NETHERITE.ordinal()];
        profile.netheriteSetPieces = netheriteCount;
        if (netheriteCount >= 2) {
            profile.inexhaustibleVitalityActive = true;
        }

        int wolfiteCount = tierCounts[RpgAccessoryItem.Tier.WOLFITE.ordinal()];
        profile.wolfiteSetPieces = wolfiteCount;
        if (wolfiteCount >= 2) {
            profile.unleashedLycanthropyActive = true;
            int pairs = wolfiteCount / 2; // 1, 2 o 3 pares -> +20%, +40%, +60%
            profile.gearPctCritDamage += pairs * 20.0;
        }

        int trueWolfiteCount = tierCounts[RpgAccessoryItem.Tier.TRUE_WOLFITE.ordinal()];
        profile.trueWolfiteSetPieces = trueWolfiteCount;
        if (trueWolfiteCount >= 2) {
            profile.perfectUnityBonusPct = (trueWolfiteCount >= 6 ? 29.0 : (trueWolfiteCount >= 4 ? 18.0 : 12.0));
        }
    }

    /**
     * Aplica desgaste de durabilidad a los equipamientos especiales equipados.
     * Si onlyTier != null, desgasta únicamente los accesorios de ese tier (ej. Oro al minar minerales).
     */
    public static void damageEquippedAccessories(ServerPlayer player, int amount, RpgAccessoryItem.Tier onlyTier) {
        if (player == null || amount <= 0 || player.isCreative() || player.isSpectator()) return;
        if (!(player.level() instanceof ServerLevel sl)) return;

        RpgGearSavedData data = getData(sl);
        NonNullList<ItemStack> slots = data.getSlots(player.getUUID());
        boolean changed = false;
        boolean brokenAny = false;

        for (int i = 0; i < slots.size(); i++) {
            ItemStack stack = slots.get(i);
            if (stack.isEmpty() || !(stack.getItem() instanceof RpgAccessoryItem acc) || !stack.isDamageableItem()) {
                continue;
            }
            if (onlyTier != null && acc.getTier() != onlyTier) {
                continue;
            }

            int nextDamage = stack.getDamageValue() + amount;
            if (nextDamage >= stack.getMaxDamage()) {
                net.minecraft.network.chat.Component brokenName = stack.getHoverName().copy();
                slots.set(i, ItemStack.EMPTY);
                changed = true;
                brokenAny = true;
                sl.playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.ITEM_BREAK.value(),
                        net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 0.9F);
                player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.wereworld.accessory_broke", brokenName));
            } else {
                stack.setDamageValue(nextDamage);
                changed = true;
            }
        }

        if (changed) {
            data.setDirty();
        }
        if (brokenAny) {
            RpgStatsManager.recalculateAndApply(player);
        }
    }
}
