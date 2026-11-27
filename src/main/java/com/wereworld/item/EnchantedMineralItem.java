package com.wereworld.item;

import java.util.function.Consumer;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/**
 * Mineral encantado para engarzar en accesorios RPG (hasta 5 ranuras por accesorio).
 */
public class EnchantedMineralItem extends Item {

    private final String mineralId;

    public EnchantedMineralItem(String mineralId, Properties properties) {
        super(properties.rarity(Rarity.RARE).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
        this.mineralId = mineralId;
    }

    public String getMineralId() {
        return this.mineralId;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        tooltip.accept(Component.translatable("tooltip.wereworld.mineral." + this.mineralId));
        tooltip.accept(Component.translatable("tooltip.wereworld.mineral.socket_hint"));
    }
}
