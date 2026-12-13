package com.wereworld.client.gui;

import com.wereworld.Config;
import com.wereworld.WereWorld;
import com.wereworld.client.ClientLycanthropyData;
import com.wereworld.registry.ModItems;
import com.wereworld.registry.ModMobEffects;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.lang.reflect.Field;

@EventBusSubscriber(modid = WereWorld.MODID, value = Dist.CLIENT)
public class LycanthropeHudOverlay {

    private static Field leftPosField;
    private static Field topPosField;

    static {
        try {
            leftPosField = AbstractContainerScreen.class.getDeclaredField("leftPos");
            leftPosField.setAccessible(true);
            topPosField = AbstractContainerScreen.class.getDeclaredField("topPos");
            topPosField.setAccessible(true);
        } catch (Exception ignored) {}
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui.hud.isHidden() || mc.player == null) {
            return;
        }

        GuiGraphicsExtractor g = event.getGuiGraphics();
        Font font = mc.font;
        Player player = mc.player;
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();

        // 0. Telemetría de saturación integrada ahora en RpgPlayerHudOverlay (barra RPG de hambre)
        // Mostrar solo si el jugador es licántropo o está transformado
        if (!ClientLycanthropyData.isLycanthrope && !ClientLycanthropyData.isTransformed) {
            return;
        }

        // Posiciones configurables del HUD (evitar solapamiento con el HUD Media Luna RPG si está activo)
        int x = Config.HUD_STATS_X.get();
        int y = Config.HUD_STATS_Y.get();
        if (Config.VITAL_HUD_ENABLED.get()) {
            int[] vb = RpgPlayerHudOverlay.getVitalFrameBounds(screenWidth, screenHeight);
            if (x < vb[0] + vb[2] && x + 186 > vb[0] && y < vb[1] + vb[3] && y + 54 > vb[1]) {
                y = vb[1] + vb[3] + 6;
            }
        }
        int width = 186;
        int height = 54;

        boolean hasModEffects = player.hasEffect(ModMobEffects.LYCANTHROPY_INFECTION)
                || player.hasEffect(ModMobEffects.SILVER_POISON)
                || player.hasEffect(ModMobEffects.ANTISEPTIC_PROTECTION)
                || player.hasEffect(ModMobEffects.BURNING_PURIFICATION)
                || player.hasEffect(ModMobEffects.CANINE_CAMOUFLAGE)
                || player.hasEffect(ModMobEffects.CANINE_CHANNELING)
                || player.hasEffect(ModMobEffects.LUNAR_GODDESS_CONNECTION)
                || player.hasEffect(ModMobEffects.LYCANTHROPY_RESISTANCE);

        if (hasModEffects) {
            height += 14;
        }

        // ========================================================
        // 1. VISIÓN FERAL / PERSPECTIVA DE BESTIA (PANTALLA COMPLETA)
        // ========================================================
        // Nota: La ventana flotante de estadísticas de licantropía fue trasladada a la pestaña "Bestia" en el Inventario.
        if (ClientLycanthropyData.isTransformed) {
            renderBeastVisionVignette(g, screenWidth, screenHeight);
            renderHunterSenseBanner(g, font, mc, player, screenWidth, x, y, width, height);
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

    private static long lastPreyScanTick = -100L;
    private static int cachedPreyCount = 0;

    public static int[] getHunterBannerBounds(int screenWidth, int statsX, int statsY, int statsW, int statsH) {
        String mode = Config.HUNTER_BANNER_MODE.get().toUpperCase();
        int bannerWidth = 196;
        int bannerHeight = 16;
        int bx;
        int by = Config.HUNTER_BANNER_Y.get();

        if ("CUSTOM".equals(mode)) {
            bx = Math.clamp(Config.HUNTER_BANNER_X.get(), 4, Math.max(4, screenWidth - bannerWidth - 4));
            by = Math.clamp(by, 4, 2000);
        } else if ("BELOW_STATS".equals(mode)) {
            bx = statsX;
            by = statsY + statsH + 4;
            bannerWidth = statsW;
        } else if ("TOP_RIGHT".equals(mode)) {
            bx = screenWidth - bannerWidth - 6;
        } else if ("TOP_CENTER".equals(mode)) {
            bx = (screenWidth / 2) - (bannerWidth / 2);
        } else {
            int centerBx = (screenWidth / 2) - (bannerWidth / 2);
            if (centerBx < statsX + statsW + 8) {
                bx = statsX;
                by = statsY + statsH + 4;
                bannerWidth = statsW;
            } else {
                bx = centerBx;
            }
        }
        return new int[]{bx, by, bannerWidth, bannerHeight};
    }

    private static void renderHunterSenseBanner(GuiGraphicsExtractor g, Font font, Minecraft mc, Player player, int screenWidth, int statsX, int statsY, int statsW, int statsH) {
        String mode = Config.HUNTER_BANNER_MODE.get().toUpperCase();
        if ("OFF".equals(mode)) {
            return;
        }

        if (mc.level != null) {
            long gameTime = mc.level.getGameTime();
            if (gameTime - lastPreyScanTick >= 20L || gameTime < lastPreyScanTick) {
                lastPreyScanTick = gameTime;
                cachedPreyCount = mc.level.getEntitiesOfClass(
                        Mob.class,
                        player.getBoundingBox().inflate(200.0),
                        m -> m.isAlive()
                ).size();
            }
        }
        int preyCount = cachedPreyCount;

        int[] bounds = getHunterBannerBounds(screenWidth, statsX, statsY, statsW, statsH);
        int bx = bounds[0];
        int by = bounds[1];
        int bannerWidth = bounds[2];
        int bannerHeight = bounds[3];

        int frameColor = ClientLycanthropyData.isAlpha ? 0xFFF59E0B : 0xFFE11D48;
        GothicUiHelper.drawGothicBadge(g, bx, by, bannerWidth, bannerHeight, frameColor, 235);

        Component senseText = Component.translatable("hud.wereworld.feral_smell", preyCount);
        int textW = font.width(senseText);
        g.text(font, senseText, bx + (bannerWidth / 2) - (textW / 2), by + 4, 0xFFFFFFFF, true);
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

    // ========================================================
    // 3. INTERFAZ DE INVENTARIO TEMÁTICA DE LICÁNTROPO
    // ========================================================
    @SubscribeEvent
    public static void onScreenRenderPost(ScreenEvent.Render.Post event) {
        if (!ClientLycanthropyData.isTransformed) {
            return;
        }

        if (event.getScreen() instanceof InventoryScreen inv) {
            GuiGraphicsExtractor g = event.getGuiGraphics();
            Font font = Minecraft.getInstance().font;

            int left = (inv.width - 176) / 2;
            int top = (inv.height - 166) / 2;
            if (leftPosField != null && topPosField != null) {
                try {
                    left = leftPosField.getInt(inv);
                    top = topPosField.getInt(inv);
                } catch (Exception ignored) {}
            }

            // 2. Bordes sutiles solo cuando está abierto el inventario normal
            // (el marco Gótico Plateado completo ya lo dibuja InventoryScreenMixin)

            // 3. Insignia compacta de forma centrada debajo del retrato circular (cabe dentro de los 76px sin invadir el inventario)
            int accent = ClientLycanthropyData.isAlpha ? 0xFFFBBF24 : 0xFFE11D48;
            Component tabTitle = Component.literal(ClientLycanthropyData.isAlpha ? "🐺 ALFA" : "🐺 FERAL");
            int tabW = font.width(tabTitle) + 12;
            int tabH = 14;
            int portX = Math.max(4, left - 80);
            int tabX = portX + (76 - tabW) / 2;
            int tabY = top + 84;
            GothicUiHelper.drawGothicBadge(g, tabX, tabY, tabW, tabH, accent, 240);
            g.text(font, tabTitle, tabX + 6, tabY + 3, 0xFFF8FAFC, true);

            // 4. Barra inferior de acceso directo a Licantropía
            Component hintText = Component.translatable("hud.wereworld.inv_power_tree_hint");
            int hintW = font.width(hintText);
            int hintX = left + (176 / 2) - (hintW / 2);
            int hintY = top + 170;
            g.fill(hintX - 4, hintY - 2, hintX + hintW + 4, hintY + 10, 0xEE0B0F17);
            g.fill(hintX - 5, hintY - 3, hintX + hintW + 5, hintY - 2, 0xFF94A3B8);
            g.fill(hintX - 5, hintY + 10, hintX + hintW + 5, hintY + 11, 0xFF475569);
            g.fill(hintX - 5, hintY - 2, hintX - 4, hintY + 10, accent);
            g.fill(hintX + hintW + 4, hintY - 2, hintX + hintW + 5, hintY + 10, accent);
            g.text(font, hintText, hintX, hintY, 0xFFE2E8F0, true);
        }
    }

    private static void renderSaturationHud(GuiGraphicsExtractor g, Font font, Minecraft mc, Player player, int screenWidth, int screenHeight) {
        if (mc.gui.hud.isHidden() || player.isCreative() || player.isSpectator()) {
            return;
        }

        if (player.getVehicle() instanceof net.minecraft.world.entity.LivingEntity) {
            return;
        }

        float saturation = player.getFoodData().getSaturationLevel();
        int centerX = screenWidth / 2;
        int foodY = screenHeight - 39;

        // Resaltado dorado sobre los muslos saturados
        if (saturation > 0.0F) {
            for (int i = 0; i < 10; i++) {
                int drumX = centerX + 82 - (i * 8);
                float drumSat = saturation - (i * 2);
                if (drumSat >= 2.0F) {
                    g.fill(drumX + 1, foodY + 1, drumX + 8, foodY + 8, 0x55FFD700);
                    g.fill(drumX + 2, foodY + 2, drumX + 7, foodY + 7, 0x44FFE066);
                } else if (drumSat > 0.0F) {
                    g.fill(drumX + 1, foodY + 1, drumX + 5, foodY + 8, 0x55FFD700);
                    g.fill(drumX + 2, foodY + 2, drumX + 4, foodY + 7, 0x44FFE066);
                }
            }
        }

        // Indicador numérico encima de la barra de hambre
        String satText = String.format("§6⚡ §e%.1f", saturation);
        int textW = font.width(Component.literal(satText));
        int textX = centerX + 91 - textW;
        int textY = foodY - 9;
        g.text(font, Component.literal(satText), textX, textY, 0xFFFFFFFF, true);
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
