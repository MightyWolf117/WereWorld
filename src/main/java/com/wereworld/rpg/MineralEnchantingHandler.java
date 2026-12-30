package com.wereworld.rpg;

import java.util.Map;

import com.wereworld.WereWorld;
import com.wereworld.registry.ModItems;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Permite encantar una unidad de mineral en la Mesa de Encantamientos consumiendo 10 niveles de XP
 * (Shift + Clic derecho o clic derecho sosteniendo uno de los 10 minerales compatibles).
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class MineralEnchantingHandler {

    private static final int XP_COST_LEVELS = 10;

    public static String getMineralIdForBaseItem(Item item) {
        if (item == Items.IRON_INGOT) return "iron";
        if (item == Items.GOLD_INGOT) return "gold";
        if (item == BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace("copper_block"))) return "copper";
        if (item == ModItems.STEEL_INGOT.get()) return "steel";
        if (item == Items.DIAMOND) return "diamond";
        if (item == Items.EMERALD) return "emerald";
        if (item == ModItems.WOLFITE_INGOT.get()) return "wolfite";
        if (item == ModItems.TRUE_WOLFITE_INGOT.get()) return "true_wolfite";
        if (item == ModItems.SILVER_INGOT.get()) return "silver";
        if (item == ModItems.LEAD_INGOT.get()) return "lead";
        if (item == Items.NETHERITE_INGOT) return "netherite";
        if (item == ModItems.CONCENTRATED_GOLD.get()) return "golden_magic_infusion";
        return null;
    }

    @SubscribeEvent
    public static void onRightClickEnchantingTable(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (!event.getLevel().getBlockState(event.getPos()).is(Blocks.ENCHANTING_TABLE)) {
            return;
        }
        ItemStack held = event.getItemStack();
        if (held.isEmpty()) return;

        // 1. Pasiva [Magia Espiritual]: Botella de cristal vacía -> Botella de XP por 5 niveles
        if (held.is(Items.GLASS_BOTTLE) && player instanceof net.minecraft.server.level.ServerPlayer sp) {
            var profile = RpgStatsManager.getProfile(sp);
            if (profile.isSpiritMagicActive()) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
                if (!sp.isCreative() && sp.experienceLevel < 5) {
                    sp.sendSystemMessage(Component.translatable("message.wereworld.enchant_mineral_no_xp", 5));
                    return;
                }
                if (!sp.isCreative()) {
                    sp.giveExperienceLevels(-5);
                    held.shrink(1);
                }
                ItemStack xpBottle = new ItemStack(Items.EXPERIENCE_BOTTLE, 1);
                if (!sp.getInventory().add(xpBottle) && event.getLevel() instanceof ServerLevel sl) {
                    sp.spawnAtLocation(sl, xpBottle);
                }
                event.getLevel().playSound(null, event.getPos(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 0.9F, 1.3F);
                return;
            }
        }

        String mineralId = getMineralIdForBaseItem(held.getItem());
        if (mineralId == null) return;

        var holder = ModItems.ENCHANTED_MINERALS.get(mineralId);
        if (holder == null) return;

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);

        if (event.getLevel().isClientSide()) {
            return;
        }

        if (!player.isCreative() && player.experienceLevel < XP_COST_LEVELS) {
            player.sendSystemMessage(Component.translatable("message.wereworld.enchant_mineral_no_xp", XP_COST_LEVELS));
            return;
        }

        if (!player.isCreative()) {
            player.giveExperienceLevels(-XP_COST_LEVELS);
            held.shrink(1);
        }

        ItemStack enchanted = new ItemStack(holder.get(), 1);
        if (!player.getInventory().add(enchanted) && event.getLevel() instanceof ServerLevel sl) {
            player.spawnAtLocation(sl, enchanted);
        }

        event.getLevel().playSound(null, event.getPos(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.15F);
        if (event.getLevel() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.ENCHANT,
                    event.getPos().getX() + 0.5, event.getPos().getY() + 1.2, event.getPos().getZ() + 0.5,
                    18, 0.35, 0.35, 0.35, 0.1);
        }
        player.sendSystemMessage(Component.translatable("message.wereworld.enchant_mineral_success", enchanted.getHoverName()));
    }
}
