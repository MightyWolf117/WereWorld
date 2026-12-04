package com.wereworld.item;

import com.wereworld.menu.HuntingBagMenu;
import com.wereworld.registry.ModItems;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.Set;

/**
 * Bolsa de Caza (15 Slots): solo admite guardar drops de mobs.
 */
public class HuntingBagItem extends Item {

    private static final TagKey<Item> TAG_RAW_MEAT = TagKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("c", "foods/raw_meat"));

    private static final Set<Item> ALLOWED_MOB_DROPS = Set.of(
            Items.ROTTEN_FLESH, Items.BONE, Items.ARROW, Items.GUNPOWDER, Items.STRING, Items.SPIDER_EYE,
            Items.FERMENTED_SPIDER_EYE, Items.ENDER_PEARL, Items.BLAZE_ROD, Items.BLAZE_POWDER, Items.GHAST_TEAR,
            Items.SLIME_BALL, Items.MAGMA_CREAM, Items.PRISMARINE_SHARD, Items.PRISMARINE_CRYSTALS,
            Items.PHANTOM_MEMBRANE, Items.LEATHER, Items.RABBIT_HIDE, Items.RABBIT_FOOT, Items.FEATHER,
            Items.INK_SAC, Items.GLOW_INK_SAC, Items.SHULKER_SHELL, Items.WITHER_SKELETON_SKULL,
            Items.SKELETON_SKULL, Items.ZOMBIE_HEAD, Items.CREEPER_HEAD, Items.NETHER_STAR,
            Items.TOTEM_OF_UNDYING, Items.BREEZE_ROD, Items.ARMADILLO_SCUTE, Items.TURTLE_SCUTE,
            Items.NAUTILUS_SHELL, Items.BEEF, Items.PORKCHOP, Items.CHICKEN, Items.MUTTON, Items.RABBIT,
            Items.COD, Items.SALMON, Items.TROPICAL_FISH, Items.PUFFERFISH, Items.EGG, Items.GOLD_NUGGET,
            Items.IRON_INGOT, Items.COPPER_INGOT, Items.EMERALD, Items.REDSTONE, Items.GLOWSTONE_DUST,
            Items.STICK, Items.GLASS_BOTTLE, Items.SUGAR, Items.HONEYCOMB,
            ModItems.WEREWOLF_REMAINS.get(), ModItems.WEREWOLF_MEAT.get(), ModItems.ALPHA_WEREWOLF_MEAT.get(),
            ModItems.CERBERUS_HEART.get(), ModItems.WEREWOLF_BLOOD_VIAL.get()
    );

    public HuntingBagItem(Properties properties) {
        super(properties);
    }

    public static boolean isValidMobDrop(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (ALLOWED_MOB_DROPS.contains(stack.getItem()) || stack.is(TAG_RAW_MEAT) || stack.is(ItemTags.WOOL)) {
            return true;
        }
        var custom = stack.get(DataComponents.CUSTOM_DATA);
        return custom != null && custom.copyTag().getBooleanOr("wereworld_mob_drop", false);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide() && player instanceof ServerPlayer sp) {
            int bagSlot = hand == InteractionHand.MAIN_HAND ? sp.getInventory().getSelectedSlot() : 40;
            sp.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new HuntingBagMenu(id, inv, bagSlot),
                    Component.translatable("item.wereworld.hunting_bag")
            ), buf -> buf.writeInt(bagSlot));
        }
        return InteractionResult.SUCCESS;
    }
}
