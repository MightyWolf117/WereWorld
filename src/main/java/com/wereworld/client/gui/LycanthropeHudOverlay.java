package com.wereworld.client.gui;

import com.wereworld.WereWorld;
import com.wereworld.client.ClientLycanthropyData;
import com.wereworld.registry.ModItems;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * Overlay de visión feral, marco bestial de la hotbar y tooltips de nutrición/obtención.
 *
 * Nota técnica (v3.1.0): eliminados los métodos muertos {@code renderHunterSenseBanner},
 * {@code getHunterBannerBounds}, {@code renderSaturationHud} y el overlay sobre
 * {@code InventoryScreen} vanilla (sustituidos por {@code WereWorldHudOverlays} y
 * {@code WereWorldInventoryScreen}).
 */
@EventBusSubscriber(modid = WereWorld.MODID, value = Dist.CLIENT)
public class LycanthropeHudOverlay {

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui.hud.isHidden() || mc.player == null) {
            return;
        }

        GuiGraphicsExtractor g = event.getGuiGraphics();
        Player player = mc.player;
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();

        if (!ClientLycanthropyData.isLycanthrope && !ClientLycanthropyData.isTransformed) {
            return;
        }

        // Visión feral + marco temático de hotbar (el banner Olfato Feral corre como módulo en WereWorldHudOverlays)
        if (ClientLycanthropyData.isTransformed) {
            renderBeastVisionVignette(g, screenWidth, screenHeight);
            renderHotbarBeastFrame(g, player, screenWidth, screenHeight);
        }
    }

    private static void renderBeastVisionVignette(GuiGraphicsExtractor g, int width, int height) {
        float pulse = (float) (Math.sin(System.currentTimeMillis() * 0.003) * 0.15 + 0.85);
        int baseAlpha = (int) (65 * pulse);
        int tint = ClientLycanthropyData.isAlpha ? 0x2A1500 : 0x2A0000;

        int[] thicknesses = {4, 10, 18, 28, 42};
        float[] fractions = {1.0f, 0.70f, 0.45f, 0.25f, 0.10f};

        for (int i = thicknesses.length - 1; i >= 0; i--) {
            int b = thicknesses[i];
            int a = (int) (baseAlpha * fractions[i]);
            if (a <= 0) continue;
            int col = (a << 24) | tint;
            g.fill(0, 0, width, b, col);
            g.fill(0, height - b, width, height, col);
            g.fill(0, b, b, height - b, col);
            g.fill(width - b, b, width, height - b, col);
        }

        // Sombras de esquinas (efecto visión de túnel)
        int cSize = 48;
        int cAlpha = (int) (baseAlpha * 0.6f);
        int cCol = (cAlpha << 24) | tint;
        g.fill(0, 0, cSize, cSize / 2, cCol);
        g.fill(0, 0, cSize / 2, cSize, cCol);
        g.fill(width - cSize, 0, width, cSize / 2, cCol);
        g.fill(width - cSize / 2, 0, width, cSize, cCol);
        g.fill(0, height - cSize / 2, cSize, height, cCol);
        g.fill(0, height - cSize, cSize / 2, height, cCol);
        g.fill(width - cSize, height - cSize / 2, width, height, cCol);
        g.fill(width - cSize / 2, height - cSize, width, height, cCol);
    }

    private static void renderHotbarBeastFrame(GuiGraphicsExtractor g, Player player, int screenWidth, int screenHeight) {
        int centerX = screenWidth / 2;
        int hotbarX = centerX - 91;
        int hotbarY = screenHeight - 22;

        int base = ClientLycanthropyData.isAlpha ? 0xFFDAA520 : 0xFF8B0000;
        int highlight = ClientLycanthropyData.isAlpha ? 0xFFFFE066 : 0xFFFF4D4D;
        int shadow = 0xFF180000;

        // 1. Tinte sutil en las casillas de la barra de acceso rápido
        g.fill(hotbarX, hotbarY, hotbarX + 182, hotbarY + 22, 0x2A2B0000);

        // 2. Colmillo/Garra izquierda (diseño esculpido no intrusivo)
        g.fill(hotbarX - 5, hotbarY + 2, hotbarX - 1, hotbarY + 20, shadow);
        g.fill(hotbarX - 4, hotbarY + 4, hotbarX - 2, hotbarY + 18, base);
        g.fill(hotbarX - 3, hotbarY + 7, hotbarX - 2, hotbarY + 15, highlight);

        // 3. Colmillo/Garra derecha
        g.fill(hotbarX + 183, hotbarY + 2, hotbarX + 187, hotbarY + 20, shadow);
        g.fill(hotbarX + 184, hotbarY + 4, hotbarX + 186, hotbarY + 18, base);
        g.fill(hotbarX + 184, hotbarY + 7, hotbarX + 185, hotbarY + 15, highlight);

        // 4. Marcador de casilla activa
        int selectedSlot = player.getInventory().getSelectedSlot();
        int selX = hotbarX + (selectedSlot * 20);
        g.fill(selX + 7, hotbarY - 3, selX + 13, hotbarY - 1, highlight);
        g.fill(selX + 8, hotbarY - 2, selX + 12, hotbarY - 1, 0xFFFFFFFF);
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        var food = stack.get(DataComponents.FOOD);
        if (food != null) {
            int nutrition = food.nutrition();
            float saturation = food.saturation();

            event.getToolTip().add(Component.translatable("tooltip.wereworld.food_hunger", nutrition, String.format(java.util.Locale.ROOT, "%.1f", nutrition / 2.0F)));
            event.getToolTip().add(Component.translatable("tooltip.wereworld.food_saturation", String.format(java.util.Locale.ROOT, "%.1f", saturation)));

            // Caso especial: Pan Dulce (SweetBreadRollItem)
            if (stack.is(ModItems.SWEET_BREAD_ROLL.get())) {
                Player player = event.getEntity();
                float currentSat = (player != null) ? player.getFoodData().getSaturationLevel() : 0.0F;
                float totalSat = currentSat + saturation;
                float hearts = totalSat / 2.0F;
                event.getToolTip().add(Component.translatable("tooltip.wereworld.sweet_bread_title"));
                event.getToolTip().add(Component.translatable("tooltip.wereworld.sweet_bread_healing", String.format(java.util.Locale.ROOT, "%.1f", hearts), String.format(java.util.Locale.ROOT, "%.1f", totalSat)));
                event.getToolTip().add(Component.translatable("tooltip.wereworld.sweet_bread_desc"));
            }
        }

        // Reglas de obtención y recetas de estaciones personalizadas (visible en Inventario y JEI)
        appendAcquisitionTooltip(stack, event.getToolTip());
    }

    private static void appendAcquisitionTooltip(ItemStack stack, java.util.List<Component> tooltip) {
        if (stack.is(ModItems.WILD_YEAST.get())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.wild_yeast"));
        } else if (stack.is(ModItems.YEAST_CULTURE.get())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.yeast_culture"));
        } else if (stack.is(ModItems.FRESH_YEAST.get())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.fresh_yeast"));
        } else if (stack.is(ModItems.BREWER_YEAST.get())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.brewer_yeast"));
        } else if (stack.is(ModItems.BURNED_BIOMASS.get())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.burned_biomass"));
        } else if (stack.is(ModItems.MEAD_BOTTLE.get())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.mead_bottle"));
        } else if (stack.is(ModItems.PURE_LIQUOR_BOTTLE.get())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.pure_liquor_bottle"));
        } else if (stack.is(ModItems.DISTILLED_SPIRIT_BOTTLE.get())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.distilled_spirit"));
        } else if (stack.is(ModItems.ANTISEPTIC_ALCOHOL.get())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.antiseptic_alcohol"));
        } else if (stack.is(ModItems.WHEAT_FLOUR.get())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.wheat_flour"));
        } else if (stack.is(ModItems.RICE.get())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.rice"));
        } else if (stack.is(ModItems.COCOA_PASTE.get())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.cocoa_paste"));
        } else if (stack.is(ModItems.STEEL_INGOT.get())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.steel_ingot"));
        } else if (stack.is(ModItems.GALENA_INGOT.get())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.galena_ingot"));
        } else if (stack.is(ModItems.WOLFITE_INGOT.get())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.wolfite_ingot"));
        } else if (stack.is(ModItems.WEREWOLF_BLOOD_VIAL.get())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.werewolf_blood_vial"));
        } else if (stack.is(ModItems.COOKED_RICE_BOWL.get())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.cooked_rice_bowl"));
        } else if (stack.is(ModItems.RICE_SEEDS.get())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.rice_seeds"));
        } else if (stack.is(ModItems.WOLFSBANE.get())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.wolfsbane"));
        } else if (stack.is(ModItems.RAW_SILVER.get())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.raw_silver"));
        } else if (stack.is(ModItems.RAW_LEAD.get())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.raw_lead"));
        } else if (stack.is(ModItems.SULFUR_DUST.get())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.sulfur_dust"));
        } else if (stack.is(ModItems.WEREWOLF_REMAINS.get()) || stack.is(ModItems.WEREWOLF_MEAT.get())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.werewolf_drops"));
        } else if (stack.is(ModItems.ALPHA_WEREWOLF_MEAT.get())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.alpha_meat"));
        } else if (stack.is(ModItems.ARCANE_ENERGY_FRAGMENT.get())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.arcane_energy_fragment"));
            tooltip.add(Component.translatable("tooltip.wereworld.indestructible"));
        } else if (stack.is(ModItems.TRUE_WOLFITE_INGOT.get()) || stack.is(com.wereworld.registry.ModBlocks.TRUE_WOLFITE_BLOCK.get().asItem())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.true_wolfite_ingot"));
            tooltip.add(Component.translatable("tooltip.wereworld.indestructible"));
        } else if (com.wereworld.event.BossAndTrueWolfiteHandler.isTrueWolfiteEquipment(stack)) {
            tooltip.add(Component.translatable("tooltip.wereworld.true_wolfite_gear"));
            tooltip.add(Component.translatable("tooltip.wereworld.indestructible"));
        } else if (stack.getItem() instanceof com.wereworld.item.EnchantedMineralItem) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.enchanted_mineral"));
        } else if (stack.is(ModItems.DENSE_BREAD_ROLL.get()) || stack.is(ModItems.MILK_BREAD_ROLL.get())
                || stack.is(ModItems.SWEET_BREAD_ROLL.get()) || stack.is(ModItems.TASTY_BREAD_ROLL.get())
                || stack.is(ModItems.ARTISAN_BREAD.get()) || stack.is(ModItems.SATIATING_BREAD.get())
                || stack.is(ModItems.CHOCOLATE.get()) || stack.is(ModItems.FRIED_EGG.get())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.bread_oven_x2"));
        } else if (stack.is(ModItems.RAW_DENSE_BREAD_ROLL.get()) || stack.is(ModItems.RAW_MILK_BREAD_ROLL.get())
                || stack.is(ModItems.RAW_SWEET_BREAD_ROLL.get()) || stack.is(ModItems.RAW_TASTY_BREAD_ROLL.get())
                || stack.is(ModItems.RAW_CHOCOLATE.get())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.raw_bakery"));
        } else if (stack.is(ModItems.WEREWOLF_LEATHER.get())) {
            tooltip.add(Component.translatable("tooltip.wereworld.acquire.werewolf_leather"));
        } else if (com.wereworld.event.SpecialGearHandler.isWerewolfLightArmorPiece(stack)) {
            tooltip.add(Component.translatable("tooltip.wereworld.werewolf_light_armor"));
        }
    }
}
