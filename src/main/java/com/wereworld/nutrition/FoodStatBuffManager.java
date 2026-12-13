package com.wereworld.nutrition;

import com.wereworld.compat.FarmersDelightCompat;
import com.wereworld.network.StatusAlertPayload;
import com.wereworld.registry.ModItems;
import com.wereworld.rpg.RpgStatsProfile;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sistema de Buffs Temporales de Comidas RPG:
 * - Aplica mejoras temporales a estadísticas individuales o por grupo (Vida, Ataque, Defensa)
 *   para comidas especiales de WereWorld, comidas vanilla y comidas de Farmer's Delight.
 */
public class FoodStatBuffManager {

    public record FoodBuffEntry(
            double pctMaxHp, double pctLifesteal, double flatLuck,
            double pctAtk, double pctPierce, double pctCritChance, double pctCritDmg, double pctDamageDealt,
            double pctDef, double pctRes, double pctDeepWounds,
            long expiresAtTick, String label, int colorRgb
    ) {}

    private static final Map<UUID, FoodBuffEntry> ACTIVE_FOOD_BUFFS = new ConcurrentHashMap<>();

    public static void onEatFood(ServerPlayer sp, ItemStack stack) {
        if (!(sp.level() instanceof ServerLevel sl) || stack.isEmpty()) return;
        long now = sl.getGameTime();
        FoodBuffEntry buff = resolveBuffForFood(stack, now);
        if (buff == null) return;

        ACTIVE_FOOD_BUFFS.put(sp.getUUID(), buff);
        StatusAlertPayload.send(sp, "food_buff", buff.label(), buff.colorRgb(), 3500);
        com.wereworld.rpg.RpgStatsManager.recalculateAndApply(sp);
        com.wereworld.enchantment.EnchantmentEffectsHandler.syncCombatIndicators(sp);
    }

    public static FoodBuffEntry getActiveBuff(ServerPlayer sp) {
        if (!(sp.level() instanceof ServerLevel sl)) return null;
        FoodBuffEntry buff = ACTIVE_FOOD_BUFFS.get(sp.getUUID());
        if (buff == null) return null;
        if (sl.getGameTime() >= buff.expiresAtTick()) {
            ACTIVE_FOOD_BUFFS.remove(sp.getUUID());
            return null;
        }
        return buff;
    }

    private static FoodBuffEntry resolveBuffForFood(ItemStack stack, long now) {
        // 1. Comidas especiales v2.1.1 de WereWorld (Buffs de Grupo completo, 3 min = 3600 ticks)
        if (stack.is(ModItems.ALPHA_FEAST_STEW.get())) {
            return new FoodBuffEntry(0, 0, 0, 25, 15, 15, 35, 15, 0, 0, 0,
                    now + 3600L, "🍖 Estofado Alfa: +Attack Stats (3m)", 0xEF4444);
        }
        if (stack.is(ModItems.LUNAR_ROOT_TART.get())) {
            return new FoodBuffEntry(20, 10, 6, 0, 0, 0, 0, 0, 0, 0, 0,
                    now + 3600L, "🥧 Tarta Lunar: +Life Stats (3m)", 0x22C55E);
        }
        if (stack.is(ModItems.ARMORED_MARROW_BROTH.get())) {
            return new FoodBuffEntry(0, 0, 0, 0, 0, 0, 0, 0, 25, 18, 12,
                    now + 3600L, "🍲 Caldo Blindado: +Defense Stats (3m)", 0x38BDF8);
        }

        // 2. Comidas de WereWorld previas
        if (stack.is(ModItems.COOKED_ALPHA_WEREWOLF_MEAT.get())) {
            return new FoodBuffEntry(0, 0, 0, 20, 0, 0, 15, 10, 0, 0, 0,
                    now + 2400L, "🥩 Carne Alfa: +20% Atq / +10% Daño", 0xDC2626);
        }
        if (stack.is(ModItems.COOKED_WEREWOLF_MEAT.get())) {
            return new FoodBuffEntry(0, 0, 0, 12, 8, 0, 0, 6, 0, 0, 0,
                    now + 1800L, "🥩 Carne Licán.: +12% Atq / +6% Daño", 0xF87171);
        }
        if (stack.is(ModItems.DENSE_BREAD_ROLL.get()) || stack.is(ModItems.MILK_BREAD_ROLL.get())
                || stack.is(ModItems.TASTY_BREAD_ROLL.get()) || stack.is(ModItems.COOKED_RICE_BOWL.get())) {
            return new FoodBuffEntry(0, 0, 0, 0, 0, 0, 0, 0, 12, 6, 4,
                    now + 1800L, "🍞 Pan/Arroz Especial: +12% Def / +4% H.Prof.", 0x60A5FA);
        }

        // 3. Comidas Vanilla (individuales y por grupo)
        if (stack.is(Items.ENCHANTED_GOLDEN_APPLE)) {
            return new FoodBuffEntry(30, 10, 5, 0, 0, 0, 0, 0, 15, 15, 8,
                    now + 3600L, "🍎 Manzana Encantada: +30% Life / +15% Def", 0xFACC15);
        }
        if (stack.is(Items.GOLDEN_APPLE)) {
            return new FoodBuffEntry(15, 5, 3, 0, 0, 0, 0, 0, 0, 0, 0,
                    now + 2400L, "🍏 Manzana Dorada: +Life Stats (2m)", 0xFDE047);
        }
        if (stack.is(Items.GOLDEN_CARROT) || stack.is(Items.GLISTERING_MELON_SLICE)) {
            return new FoodBuffEntry(0, 0, 4, 0, 0, 0, 0, 0, 0, 0, 0,
                    now + 1800L, "🥕 Comida Dorada: +4 Suerte (90s)", 0x4ADE80);
        }
        if (stack.is(Items.COOKED_BEEF) || stack.is(Items.COOKED_PORKCHOP) || stack.is(Items.COOKED_MUTTON)) {
            return new FoodBuffEntry(0, 0, 0, 10, 0, 0, 0, 5, 0, 0, 0,
                    now + 1200L, "🍖 Carne Cocida: +10% Atq / +5% Daño", 0xFB7185);
        }
        if (stack.is(Items.COOKED_CHICKEN) || stack.is(Items.COOKED_RABBIT)) {
            return new FoodBuffEntry(0, 0, 0, 0, 0, 8, 0, 0, 0, 0, 0,
                    now + 1200L, "🍗 Ave/Conejo: +8% Prob. Crítico (60s)", 0xFBBF24);
        }
        if (stack.is(Items.COOKED_SALMON) || stack.is(Items.COOKED_COD)) {
            return new FoodBuffEntry(10, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                    now + 1200L, "🐟 Pescado: +10% Vida Máxima (60s)", 0x34D399);
        }
        if (stack.is(Items.HONEY_BOTTLE) || stack.is(Items.SWEET_BERRIES) || stack.is(Items.GLOW_BERRIES)) {
            return new FoodBuffEntry(0, 5, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                    now + 1200L, "🍯 Dulce: +5% Robo de Vida (60s)", 0xF43F5E);
        }
        if (stack.is(Items.RABBIT_STEW) || stack.is(Items.BEETROOT_SOUP) || stack.is(Items.MUSHROOM_STEW)) {
            return new FoodBuffEntry(0, 0, 0, 0, 0, 0, 0, 0, 15, 10, 8,
                    now + 1800L, "🍲 Estofado: +Defense Stats (90s)", 0x38BDF8);
        }
        if (stack.is(Items.BAKED_POTATO) || stack.is(Items.BREAD) || stack.is(Items.PUMPKIN_PIE)) {
            return new FoodBuffEntry(0, 0, 0, 0, 0, 0, 0, 0, 10, 0, 0,
                    now + 1200L, "🥖 Horno Vanilla: +10% Defensa (60s)", 0x93C5FD);
        }

        // 4. Comidas de Farmer's Delight (cuando el mod está cargado o por namespace/tag meals)
        Identifier key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        var fdMealsTag = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,
                Identifier.fromNamespaceAndPath(FarmersDelightCompat.MOD_ID, "meals"));
        if (key != null && (FarmersDelightCompat.MOD_ID.equals(key.getNamespace())
                || stack.is(fdMealsTag)
                || (FarmersDelightCompat.isLoaded() && !key.getNamespace().equals("minecraft") && !key.getNamespace().equals("wereworld")))) {
            String path = key.getPath().toLowerCase(Locale.ROOT);
            if (path.contains("feast") || path.contains("platter") || path.contains("roast_dinner")) {
                return new FoodBuffEntry(12, 5, 3, 12, 8, 8, 15, 10, 12, 8, 8,
                        now + 3000L, "🍽 Festín FD: +Todas las Stats (2.5m)", 0xF59E0B);
            }
            if (path.contains("steak") || path.contains("chops") || path.contains("burger") || path.contains("bacon") || path.contains("grilled")) {
                return new FoodBuffEntry(0, 0, 0, 15, 8, 8, 15, 8, 0, 0, 0,
                        now + 2400L, "🍔 Plato FD: +Attack Stats (2m)", 0xEF4444);
            }
            if (path.contains("salad") || path.contains("cake") || path.contains("pie") || path.contains("cider") || path.contains("sweet")) {
                return new FoodBuffEntry(15, 6, 4, 0, 0, 0, 0, 0, 0, 0, 0,
                        now + 2400L, "🥗 Postre/Ensalada FD: +Life Stats (2m)", 0x22C55E);
            }
            if (path.contains("soup") || path.contains("stew") || path.contains("pasta") || path.contains("noodle") || path.contains("rice") || path.contains("curry")) {
                return new FoodBuffEntry(0, 0, 0, 0, 0, 0, 0, 0, 15, 12, 8,
                        now + 2400L, "🍜 Sopa/Guiso FD: +Defense Stats (2m)", 0x38BDF8);
            }
        }
        return null;
    }

    private static final Identifier FOOD_LUCK_ID = Identifier.fromNamespaceAndPath("wereworld", "food_buff_luck");

    public static void applyFoodBuffs(ServerPlayer sp, RpgStatsProfile profile, AttributeInstance luckAttr) {
        if (luckAttr != null) {
            luckAttr.removeModifier(FOOD_LUCK_ID);
        }
        if (!(sp.level() instanceof ServerLevel sl)) return;
        FoodBuffEntry buff = ACTIVE_FOOD_BUFFS.get(sp.getUUID());
        if (buff == null) return;
        if (sl.getGameTime() >= buff.expiresAtTick()) {
            ACTIVE_FOOD_BUFFS.remove(sp.getUUID());
            return;
        }
        profile.gearPctMaxHealth += buff.pctMaxHp();
        profile.finalLifestealPct += buff.pctLifesteal();
        profile.gearPctAttack += buff.pctAtk();
        profile.gearFlatPiercing += buff.pctPierce();
        profile.gearFlatCritChance += buff.pctCritChance();
        profile.gearFlatCritDamage += buff.pctCritDmg();
        profile.gearPctDefense += buff.pctDef();
        profile.gearFlatResistance += buff.pctRes();
        profile.finalDamageDealtPct += buff.pctDamageDealt();
        profile.finalDeepWoundsPct += buff.pctDeepWounds();

        if (buff.flatLuck() > 0 && luckAttr != null) {
            luckAttr.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                    FOOD_LUCK_ID, buff.flatLuck(), net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
        }
    }
}
