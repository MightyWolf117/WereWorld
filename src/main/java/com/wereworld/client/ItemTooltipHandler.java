package com.wereworld.client;

import java.util.List;

import com.wereworld.WereWorld;
import com.wereworld.registry.ModItems;
import com.wereworld.registry.ModPotions;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * Muestra descripciones dinámicas de efectos, duración, reglas de acumulación y origen de crafteo
 * para pociones, bebidas, elixires y consumibles/materiales clave de WereWorld.
 */
@EventBusSubscriber(modid = WereWorld.MODID, value = Dist.CLIENT)
public class ItemTooltipHandler {

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;

        List<Component> tooltip = event.getToolTip();
        Item item = stack.getItem();

        // 1. Pociones de WereWorld (normal, splash, lingering)
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        if (contents != null && contents.potion().isPresent()) {
            Potion p = contents.potion().get().value();
            if (p == ModPotions.LYCANTHROPY_RESISTANCE.get()
                    || p == ModPotions.LONG_LYCANTHROPY_RESISTANCE.get()
                    || p == ModPotions.STRONG_LYCANTHROPY_RESISTANCE.get()
                    || p == ModPotions.ULTRA_LYCANTHROPY_RESISTANCE.get()) {
                tooltip.add(Component.translatable("tooltip.wereworld.potion.lycanthropy_resistance").withStyle(ChatFormatting.GREEN));
                tooltip.add(Component.translatable("tooltip.wereworld.craft.extraction_wolfsbane").withStyle(ChatFormatting.GRAY));
                return;
            } else if (p == ModPotions.SILVER_POISON.get()
                    || p == ModPotions.LONG_SILVER_POISON.get()
                    || p == ModPotions.STRONG_SILVER_POISON.get()
                    || p == ModPotions.ULTRA_SILVER_POISON.get()) {
                tooltip.add(Component.translatable("tooltip.wereworld.potion.silver_poison").withStyle(ChatFormatting.DARK_PURPLE));
                tooltip.add(Component.translatable("tooltip.wereworld.craft.extraction_silver").withStyle(ChatFormatting.GRAY));
                return;
            } else if (p == ModPotions.CANINE_CAMOUFLAGE.get()
                    || p == ModPotions.LONG_CANINE_CAMOUFLAGE.get()) {
                tooltip.add(Component.translatable("tooltip.wereworld.potion.canine_camouflage").withStyle(ChatFormatting.AQUA));
                tooltip.add(Component.translatable("tooltip.wereworld.craft.extraction_remains").withStyle(ChatFormatting.GRAY));
                return;
            } else if (p == ModPotions.LYCANTHROPY_INFECTION.get()) {
                tooltip.add(Component.translatable("tooltip.wereworld.potion.lycanthropy_infection").withStyle(ChatFormatting.DARK_RED));
                tooltip.add(Component.translatable("tooltip.wereworld.craft.extraction_werewolf_meat").withStyle(ChatFormatting.GRAY));
                return;
            } else if (p == ModPotions.QUICK_LYCANTHROPY_INFECTION.get()) {
                tooltip.add(Component.translatable("tooltip.wereworld.potion.quick_lycanthropy_infection").withStyle(ChatFormatting.RED));
                return;
            } else if (p == ModPotions.SUGAR_INFUSION.get()) {
                tooltip.add(Component.translatable("tooltip.wereworld.potion.sugar_infusion").withStyle(ChatFormatting.YELLOW));
                tooltip.add(Component.translatable("tooltip.wereworld.craft.extraction_sugar").withStyle(ChatFormatting.GRAY));
                return;
            } else if (p == ModPotions.MINING_HASTE.get()
                    || p == ModPotions.LONG_MINING_HASTE.get()
                    || p == ModPotions.STRONG_MINING_HASTE.get()) {
                tooltip.add(Component.translatable("tooltip.wereworld.potion.mining_haste").withStyle(ChatFormatting.GOLD));
                tooltip.add(Component.translatable("tooltip.wereworld.craft.extraction_haste").withStyle(ChatFormatting.GRAY));
                return;
            } else if (p == ModPotions.ENHANCED_LUCK.get()
                    || p == ModPotions.LONG_ENHANCED_LUCK.get()
                    || p == ModPotions.STRONG_ENHANCED_LUCK.get()) {
                int luckBonus = p == ModPotions.STRONG_ENHANCED_LUCK.get() ? 6 : 3;
                tooltip.add(Component.translatable("tooltip.wereworld.potion.enhanced_luck", luckBonus).withStyle(ChatFormatting.GREEN));
                tooltip.add(Component.translatable("tooltip.wereworld.potion.enhanced_luck_stack").withStyle(ChatFormatting.DARK_GREEN));
                tooltip.add(Component.translatable("tooltip.wereworld.craft.extraction_enhanced_luck").withStyle(ChatFormatting.GRAY));
                return;
            }
        }

        // 2. Bebidas, licores y elixires de WereWorld
        // (La ruta de obtención de mead_bottle, pure_liquor_bottle, distilled_spirit_bottle,
        //  antiseptic_alcohol y werewolf_blood_vial se muestra desde LycanthropeHudOverlay.)
        if (item == ModItems.MEAD_BOTTLE.get()) {
            tooltip.add(Component.translatable("tooltip.wereworld.drink.mead").withStyle(ChatFormatting.GOLD));
        } else if (item == ModItems.PURE_LIQUOR_BOTTLE.get()) {
            tooltip.add(Component.translatable("tooltip.wereworld.drink.pure_liquor").withStyle(ChatFormatting.YELLOW));
        } else if (item == ModItems.DISTILLED_SPIRIT_BOTTLE.get()) {
            tooltip.add(Component.translatable("tooltip.wereworld.drink.distilled_spirit").withStyle(ChatFormatting.AQUA));
        } else if (item == ModItems.ANTISEPTIC_ALCOHOL.get()) {
            tooltip.add(Component.translatable("tooltip.wereworld.drink.antiseptic_alcohol").withStyle(ChatFormatting.AQUA));
        } else if (item == ModItems.FRUIT_LIQUOR_BOTTLE.get()) {
            tooltip.add(Component.translatable("tooltip.wereworld.drink.fruit_liquor").withStyle(ChatFormatting.LIGHT_PURPLE));
            tooltip.add(Component.translatable("tooltip.wereworld.craft.beverage_barrel").withStyle(ChatFormatting.GRAY));
        } else if (item == ModItems.CANINE_CHANNELING_ELIXIR.get()) {
            tooltip.add(Component.translatable("tooltip.wereworld.drink.canine_channeling").withStyle(ChatFormatting.BLUE));
            tooltip.add(Component.translatable("tooltip.wereworld.craft.beverage_barrel").withStyle(ChatFormatting.GRAY));
        } else if (item == ModItems.BURNING_PURIFICATION_ALCOHOL.get()) {
            tooltip.add(Component.translatable("tooltip.wereworld.drink.burning_purification").withStyle(ChatFormatting.RED));
            tooltip.add(Component.translatable("tooltip.wereworld.craft.beverage_barrel").withStyle(ChatFormatting.GRAY));
        } else if (item == ModItems.LUNAR_GODDESS_CONNECTION.get()) {
            tooltip.add(Component.translatable("tooltip.wereworld.drink.lunar_goddess").withStyle(ChatFormatting.LIGHT_PURPLE));
            tooltip.add(Component.translatable("tooltip.wereworld.craft.beverage_barrel").withStyle(ChatFormatting.GRAY));
        } else if (item == ModItems.WEREWOLF_BLOOD_VIAL.get()) {
            tooltip.add(Component.translatable("tooltip.wereworld.item.werewolf_blood_vial").withStyle(ChatFormatting.DARK_RED));
        }
        // 3. Nuevos materiales y panadería artesanal clave
        // (La obtención de satiating_bread, levaduras y burned_biomass se muestra desde LycanthropeHudOverlay.)
        else if (item == ModItems.CONCENTRATED_GOLD.get()) {
            tooltip.add(Component.translatable("tooltip.wereworld.item.concentrated_gold").withStyle(ChatFormatting.GOLD));
            tooltip.add(Component.translatable("tooltip.wereworld.craft.foundry_concentrated_gold").withStyle(ChatFormatting.GRAY));
        } else if (item == ModItems.ENERGY_IMBUED_APPLE.get()) {
            tooltip.add(Component.translatable("tooltip.wereworld.item.energy_imbued_apple").withStyle(ChatFormatting.LIGHT_PURPLE));
            tooltip.add(Component.translatable("tooltip.wereworld.craft.energy_imbued_apple").withStyle(ChatFormatting.GRAY));
        } else if (item == ModItems.RAW_SATIATING_BREAD_ROLL.get()) {
            tooltip.add(Component.translatable("tooltip.wereworld.item.raw_satiating_bread_roll").withStyle(ChatFormatting.YELLOW));
            tooltip.add(Component.translatable("tooltip.wereworld.craft.bake_bread_oven").withStyle(ChatFormatting.GRAY));
        } else if (item == ModItems.SATIATING_BREAD.get()) {
            tooltip.add(Component.translatable("tooltip.wereworld.item.satiating_bread").withStyle(ChatFormatting.GOLD));
        } else if (item == ModItems.SWEET_BREAD_ROLL.get()) {
            tooltip.add(Component.translatable("tooltip.wereworld.item.sweet_bread_roll").withStyle(ChatFormatting.GOLD));
        } else if (item == ModItems.ALPHA_FEAST_STEW.get()) {
            tooltip.add(Component.translatable("tooltip.wereworld.food.alpha_feast_stew").withStyle(ChatFormatting.GOLD));
        } else if (item == ModItems.LUNAR_ROOT_TART.get()) {
            tooltip.add(Component.translatable("tooltip.wereworld.food.lunar_root_tart").withStyle(ChatFormatting.AQUA));
        } else if (item == ModItems.ARMORED_MARROW_BROTH.get()) {
            tooltip.add(Component.translatable("tooltip.wereworld.food.armored_marrow_broth").withStyle(ChatFormatting.GREEN));
        } else if (item == ModItems.ARTISAN_BREAD.get()) {
            tooltip.add(Component.translatable("tooltip.wereworld.food.artisan_bread").withStyle(ChatFormatting.YELLOW));
        } else if (item == ModItems.CHOCOLATE.get()) {
            tooltip.add(Component.translatable("tooltip.wereworld.food.chocolate").withStyle(ChatFormatting.LIGHT_PURPLE));
        } else if (item == ModItems.BURNED_BIOMASS.get()) {
            tooltip.add(Component.translatable("tooltip.wereworld.item.burned_biomass").withStyle(ChatFormatting.GRAY));
        }
    }
}
