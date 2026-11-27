package com.wereworld.item;

import java.util.List;
import java.util.function.Consumer;

import com.wereworld.registry.ModDataComponents;
import com.wereworld.registry.ModDataComponents.AccessoryData;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/**
 * Accesorio RPG independiente de la armadura (compatible con humanos y licántropos transformados).
 * Soporta mejora con Wolfita Verdadera (+2 a cada stat base) y hasta 5 engarces de minerales encantados.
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
        IRON("iron", 2, 2, 2),
        GOLD("gold", 1, 4, 1),
        DIAMOND("diamond", 3, 3, 3),
        NETHERITE("netherite", 5, 5, 5),
        WOLFITE("wolfite", 7, 7, 7),
        TRUE_WOLFITE("true_wolfite", 10, 10, 10);

        public final String id;
        public final int baseHp;
        public final int baseAtk;
        public final int baseDef;

        Tier(String id, int baseHp, int baseAtk, int baseDef) {
            this.id = id;
            this.baseHp = baseHp;
            this.baseAtk = baseAtk;
            this.baseDef = baseDef;
        }
    }

    private final SlotType slotType;
    private final Tier tier;

    public RpgAccessoryItem(SlotType slotType, Tier tier, Properties properties) {
        super(properties.stacksTo(1).component(ModDataComponents.ACCESSORY_DATA.get(), AccessoryData.EMPTY));
        this.slotType = slotType;
        this.tier = tier;
    }

    public SlotType getSlotType() {
        return this.slotType;
    }

    public Tier getTier() {
        return this.tier;
    }

    public int getEffectiveHp(ItemStack stack) {
        AccessoryData data = stack.getOrDefault(ModDataComponents.ACCESSORY_DATA.get(), AccessoryData.EMPTY);
        return this.tier.baseHp + (data.pureWolfite() ? 2 : 0);
    }

    public int getEffectiveAtk(ItemStack stack) {
        AccessoryData data = stack.getOrDefault(ModDataComponents.ACCESSORY_DATA.get(), AccessoryData.EMPTY);
        return this.tier.baseAtk + (data.pureWolfite() ? 2 : 0);
    }

    public int getEffectiveDef(ItemStack stack) {
        AccessoryData data = stack.getOrDefault(ModDataComponents.ACCESSORY_DATA.get(), AccessoryData.EMPTY);
        return this.tier.baseDef + (data.pureWolfite() ? 2 : 0);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        AccessoryData data = stack.getOrDefault(ModDataComponents.ACCESSORY_DATA.get(), AccessoryData.EMPTY);

        tooltip.accept(Component.translatable("tooltip.wereworld.accessory.slot." + this.slotType.id));
        tooltip.accept(Component.translatable("tooltip.wereworld.accessory.base_stats",
                getEffectiveHp(stack), getEffectiveAtk(stack), getEffectiveDef(stack)));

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
