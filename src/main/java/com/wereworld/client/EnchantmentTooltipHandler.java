package com.wereworld.client;

import com.wereworld.WereWorld;
import com.wereworld.enchantment.ModEnchantments;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * Muestra en el tooltip de cualquier objeto encantado con encantamientos de WereWorld
 * una descripción dinámica de su efecto según el nivel aplicado.
 */
@EventBusSubscriber(modid = WereWorld.MODID, value = Dist.CLIENT)
public class EnchantmentTooltipHandler {

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;

        ItemEnchantments enchants = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        if (enchants.isEmpty()) {
            enchants = stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
        }
        if (enchants.isEmpty()) return;

        for (var entry : enchants.entrySet()) {
            ResourceKey<Enchantment> key = entry.getKey().unwrapKey().orElse(null);
            if (key == null || !WereWorld.MODID.equals(key.identifier().getNamespace())) continue;
            int lvl = entry.getIntValue();
            if (lvl <= 0) continue;

            Component desc = describeEnchantment(key, lvl);
            if (desc != null) {
                event.getToolTip().add(desc);
            }
        }
    }

    private static Component describeEnchantment(ResourceKey<Enchantment> key, int lvl) {
        if (key.equals(ModEnchantments.SNATCH)) {
            int pct = Math.min(30, lvl * 10);
            return Component.translatable("tooltip.wereworld.ench.snatch", pct).withStyle(ChatFormatting.LIGHT_PURPLE);
        } else if (key.equals(ModEnchantments.OVERWHELM)) {
            return Component.translatable("tooltip.wereworld.ench.overwhelm", lvl * 100).withStyle(ChatFormatting.GOLD);
        } else if (key.equals(ModEnchantments.VENGEANCE)) {
            int maxPts = lvl * 400;
            return Component.translatable("tooltip.wereworld.ench.vengeance", maxPts).withStyle(ChatFormatting.RED);
        } else if (key.equals(ModEnchantments.BENEVOLENT_HAND)) {
            return Component.translatable("tooltip.wereworld.ench.benevolent_hand", lvl * 100).withStyle(ChatFormatting.GREEN);
        } else if (key.equals(ModEnchantments.ENDURANCE)) {
            int durPct = lvl * 30;
            return Component.translatable("tooltip.wereworld.ench.endurance", durPct).withStyle(ChatFormatting.AQUA);
        } else if (key.equals(ModEnchantments.STAB)) {
            int dmgPct = lvl * 25;
            return Component.translatable("tooltip.wereworld.ench.stab", dmgPct).withStyle(ChatFormatting.DARK_RED);
        } else if (key.equals(ModEnchantments.BLOOD_HARVEST)) {
            int lsPct = lvl * 4;
            return Component.translatable("tooltip.wereworld.ench.blood_harvest", lsPct).withStyle(ChatFormatting.DARK_RED);
        } else if (key.equals(ModEnchantments.SUBLIMATION)) {
            int subPct = lvl * 15;
            return Component.translatable("tooltip.wereworld.ench.sublimation", subPct).withStyle(ChatFormatting.YELLOW);
        } else if (key.equals(ModEnchantments.TRUE_SHOT)) {
            int critPct = lvl * 20;
            return Component.translatable("tooltip.wereworld.ench.true_shot", critPct).withStyle(ChatFormatting.BLUE);
        }
        return null;
    }
}
