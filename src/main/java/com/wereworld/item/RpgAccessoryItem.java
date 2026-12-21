package com.wereworld.item;

import java.util.List;
import java.util.function.Consumer;

import com.wereworld.enchantment.ModEnchantments;
import com.wereworld.registry.ModDataComponents;
import com.wereworld.registry.ModDataComponents.AccessoryData;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * Accesorio RPG independiente de la armadura (compatible con humanos y licántropos transformados).
 * Cada tier habilita una build distinta (Defensa, Suerte/Drops, Perforación/Alcance, Vida Máxima, Crítico o Comodín).
 */
public class RpgAccessoryItem extends Item {

    public enum SlotType {
        GLOVES(0, "gloves"),
        NECKLACE(1, "necklace"),
        EARRINGS(2, "earrings"),
        BELT(3, "belt"),
        PAULDRONS(4, "pauldrons"),
        BRACERS(5, "bracers");

        public final int index;
        public final String id;

        SlotType(int index, String id) {
            this.index = index;
            this.id = id;
        }
    }

    public enum Tier {
        IRON("iron", 0, 0, 12, 0, 0, 320, 14),
        GOLD("gold", 0, 0, 0, 3, 0, 240, 22),
        DIAMOND("diamond", 0, 8, 0, 0, 0, 580, 12),
        NETHERITE("netherite", 15, 0, 0, 0, 0, 860, 15),
        WOLFITE("wolfite", 0, 0, 0, 0, 50, 1080, 18),
        TRUE_WOLFITE("true_wolfite", 10, 10, 10, 0, 0, 1450, 22);

        public final String id;
        public final int baseHp;
        public final int baseAtk;
        public final int baseDef;
        public final int baseLuck;
        public final int baseCritDamage;
        public final int maxDurability;
        public final int enchantValue;

        Tier(String id, int baseHp, int baseAtk, int baseDef, int baseLuck, int baseCritDamage, int maxDurability, int enchantValue) {
            this.id = id;
            this.baseHp = baseHp;
            this.baseAtk = baseAtk;
            this.baseDef = baseDef;
            this.baseLuck = baseLuck;
            this.baseCritDamage = baseCritDamage;
            this.maxDurability = maxDurability;
            this.enchantValue = enchantValue;
        }
    }

    private final SlotType slotType;
    private final Tier tier;

    public RpgAccessoryItem(SlotType slotType, Tier tier, Properties properties) {
        super(properties.stacksTo(1).component(ModDataComponents.ACCESSORY_DATA.get(), AccessoryData.EMPTY));
        this.slotType = slotType;
        this.tier = tier;
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        if (enchantment.is(Enchantments.UNBREAKING) || enchantment.is(Enchantments.MENDING)) {
            return false;
        }
        if (enchantment.is(ModEnchantments.ENDURANCE)
                || enchantment.is(ModEnchantments.BENEVOLENT_HAND)
                || enchantment.is(ModEnchantments.VENGEANCE)) {
            return true;
        }
        return super.supportsEnchantment(stack, enchantment);
    }

    public SlotType getSlotType() {
        return this.slotType;
    }

    public Tier getTier() {
        return this.tier;
    }

    public int getEffectiveHp(ItemStack stack) {
        if (this.tier.baseHp <= 0) return 0;
        AccessoryData data = stack.getOrDefault(ModDataComponents.ACCESSORY_DATA.get(), AccessoryData.EMPTY);
        return this.tier.baseHp + (data.pureWolfite() ? 2 : 0);
    }

    public int getEffectiveAtk(ItemStack stack) {
        if (this.tier.baseAtk <= 0) return 0;
        AccessoryData data = stack.getOrDefault(ModDataComponents.ACCESSORY_DATA.get(), AccessoryData.EMPTY);
        return this.tier.baseAtk + (data.pureWolfite() ? 2 : 0);
    }

    public int getEffectiveDef(ItemStack stack) {
        if (this.tier.baseDef <= 0) return 0;
        AccessoryData data = stack.getOrDefault(ModDataComponents.ACCESSORY_DATA.get(), AccessoryData.EMPTY);
        return this.tier.baseDef + (data.pureWolfite() ? 2 : 0);
    }

    public int getEffectiveLuck(ItemStack stack) {
        if (this.tier.baseLuck <= 0) return 0;
        AccessoryData data = stack.getOrDefault(ModDataComponents.ACCESSORY_DATA.get(), AccessoryData.EMPTY);
        return this.tier.baseLuck + (data.pureWolfite() ? 1 : 0);
    }

    public int getEffectiveCritDamage(ItemStack stack) {
        if (this.tier.baseCritDamage <= 0) return 0;
        AccessoryData data = stack.getOrDefault(ModDataComponents.ACCESSORY_DATA.get(), AccessoryData.EMPTY);
        return this.tier.baseCritDamage + (data.pureWolfite() ? 10 : 0);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        AccessoryData data = stack.getOrDefault(ModDataComponents.ACCESSORY_DATA.get(), AccessoryData.EMPTY);

        tooltip.accept(Component.translatable("tooltip.wereworld.accessory.slot." + this.slotType.id));
        switch (this.tier) {
            case IRON -> tooltip.accept(Component.translatable("tooltip.wereworld.accessory.unit_iron", getEffectiveDef(stack)).withStyle(ChatFormatting.GRAY));
            case GOLD -> tooltip.accept(Component.translatable("tooltip.wereworld.accessory.unit_gold", getEffectiveLuck(stack)).withStyle(ChatFormatting.GOLD));
            case DIAMOND -> tooltip.accept(Component.translatable("tooltip.wereworld.accessory.unit_diamond", getEffectiveAtk(stack)).withStyle(ChatFormatting.AQUA));
            case NETHERITE -> tooltip.accept(Component.translatable("tooltip.wereworld.accessory.unit_netherite", getEffectiveHp(stack)).withStyle(ChatFormatting.DARK_RED));
            case WOLFITE -> tooltip.accept(Component.translatable("tooltip.wereworld.accessory.unit_wolfite", getEffectiveCritDamage(stack)).withStyle(ChatFormatting.RED));
            case TRUE_WOLFITE -> tooltip.accept(Component.translatable("tooltip.wereworld.accessory.base_stats",
                    getEffectiveHp(stack), getEffectiveAtk(stack), getEffectiveDef(stack)).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        tooltip.accept(Component.translatable("tooltip.wereworld.accessory.set." + this.tier.id).withStyle(ChatFormatting.YELLOW));

        if (data.pureWolfite()) {
            tooltip.accept(Component.translatable("tooltip.wereworld.accessory.pure_wolfite"));
        }

        List<String> sockets = data.sockets();
        tooltip.accept(Component.translatable("tooltip.wereworld.accessory.sockets", sockets.size()));
        for (String mineralId : sockets) {
            tooltip.accept(Component.translatable("tooltip.wereworld.mineral." + mineralId));
        }
    }
}
