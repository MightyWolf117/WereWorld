package com.wereworld.event;

import com.wereworld.WereWorld;
import com.wereworld.registry.ModBlocks;
import com.wereworld.registry.ModItems;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = WereWorld.MODID)
public class SteelOverburdenHandler {
    private static final Identifier STEEL_OVERBURDEN_ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "steel_overburden");
    private static final Identifier STEEL_GRAVITY_ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "steel_tool_gravity");

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) {
            return;
        }

        // Se evalúa cada 10 ticks (0.5s) para mantener un rendimiento óptimo
        if (player.tickCount % 10 != 0) {
            return;
        }

        // 1. Evaluación de peso por lingotes y bloques de acero (Reducción de velocidad)
        int ingots = 0;
        int blocks = 0;

        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty()) {
                if (stack.is(ModItems.STEEL_INGOT.get())) {
                    ingots += stack.getCount();
                } else if (stack.is(ModBlocks.STEEL_BLOCK.get().asItem())) {
                    blocks += stack.getCount();
                }
            }
        }

        AttributeInstance speedAttr = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            if (ingots == 0 && blocks == 0) {
                if (speedAttr.hasModifier(STEEL_OVERBURDEN_ID)) {
                    speedAttr.removeModifier(STEEL_OVERBURDEN_ID);
                }
            } else {
                // 0.1% por lingote = 0.001
                // 1.0% por bloque = 0.01
                double penalty = (ingots * 0.001) + (blocks * 0.01);

                // Si transporta >= 100 bloques o >= 1,000 lingotes, la inmovilización es total (100%)
                if (blocks >= 100 || ingots >= 1000 || penalty >= 1.0) {
                    penalty = 1.0;
                }

                // Con Operation.ADD_MULTIPLIED_TOTAL, una cantidad de -1.0 reduce la velocidad en 100% (inmovilización)
                AttributeModifier modifier = new AttributeModifier(
                        STEEL_OVERBURDEN_ID,
                        -penalty,
                        AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                );
                speedAttr.addOrUpdateTransientModifier(modifier);
            }
        }

        // 2. Evaluación de gravedad por herramientas de acero equipadas (Hotbar 0..8 + Offhand, máx 10)
        int steelToolsEquipped = 0;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && isSteelTool(stack)) {
                steelToolsEquipped++;
            }
        }
        if (isSteelTool(player.getOffhandItem())) {
            steelToolsEquipped++;
        }
        steelToolsEquipped = Math.min(10, steelToolsEquipped);

        AttributeInstance gravityAttr = player.getAttribute(Attributes.GRAVITY);
        if (gravityAttr != null) {
            if (steelToolsEquipped == 0) {
                if (gravityAttr.hasModifier(STEEL_GRAVITY_ID)) {
                    gravityAttr.removeModifier(STEEL_GRAVITY_ID);
                }
            } else {
                // +5% de gravedad por cada herramienta equipada
                double bonus = steelToolsEquipped * 0.05;
                AttributeModifier modifier = new AttributeModifier(
                        STEEL_GRAVITY_ID,
                        bonus,
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE
                );
                gravityAttr.addOrUpdateTransientModifier(modifier);
            }
        }
    }

    private static boolean isSteelTool(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return stack.is(ModItems.STEEL_SWORD.get())
                || stack.is(ModItems.STEEL_PICKAXE.get())
                || stack.is(ModItems.STEEL_AXE.get())
                || stack.is(ModItems.STEEL_SHOVEL.get())
                || stack.is(ModItems.STEEL_HOE.get());
    }
}
