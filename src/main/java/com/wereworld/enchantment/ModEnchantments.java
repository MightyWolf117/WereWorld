package com.wereworld.enchantment;

import com.wereworld.WereWorld;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;

public class ModEnchantments {
    public static final ResourceKey<Enchantment> SNATCH = key("snatch");
    public static final ResourceKey<Enchantment> OVERWHELM = key("overwhelm");
    public static final ResourceKey<Enchantment> VENGEANCE = key("vengeance");
    public static final ResourceKey<Enchantment> BENEVOLENT_HAND = key("benevolent_hand");
    public static final ResourceKey<Enchantment> ENDURANCE = key("endurance");
    public static final ResourceKey<Enchantment> STAB = key("stab");
    public static final ResourceKey<Enchantment> BLOOD_HARVEST = key("blood_harvest");
    public static final ResourceKey<Enchantment> SUBLIMATION = key("sublimation");
    public static final ResourceKey<Enchantment> TRUE_SHOT = key("true_shot");

    private static ResourceKey<Enchantment> key(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath(WereWorld.MODID, name));
    }

    public static int getLevel(Level level, ItemStack stack, ResourceKey<Enchantment> enchKey) {
        if (stack.isEmpty() || level == null) return 0;
        var reg = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var holder = reg.get(enchKey);
        return holder.map(stack::getEnchantmentLevel).orElse(0);
    }
}
