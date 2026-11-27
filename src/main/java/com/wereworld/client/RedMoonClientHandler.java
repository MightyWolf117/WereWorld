package com.wereworld.client;

import com.wereworld.WereWorld;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/**
 * Efectos visuales del cliente durante el evento de la Luna Roja:
 * - Tiñe la niebla y atmósfera nocturna de rojo carmesí.
 * - Muestra la textura de la Luna Llena Roja y el temporizador del evento en el HUD.
 */
@EventBusSubscriber(modid = WereWorld.MODID, value = Dist.CLIENT)
public class RedMoonClientHandler {

    public static final Identifier RED_MOON_TEXTURE = Identifier.fromNamespaceAndPath(
            WereWorld.MODID, "textures/environment/red_moon.png");

    @SubscribeEvent
    public static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
        if (!ClientRedMoonData.isRedMoonActive) {
            return;
        }
        // Mezclar intensamente la niebla nocturna hacia un rojo sangre atmosférico
        event.setRed(Math.min(1.0F, event.getRed() * 0.45F + 0.36F));
        event.setGreen(event.getGreen() * 0.16F);
        event.setBlue(event.getBlue() * 0.18F);
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        if (!ClientRedMoonData.isRedMoonActive) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui.hud.isHidden() || mc.player == null) {
            return;
        }

        GuiGraphicsExtractor g = event.getGuiGraphics();
        Font font = mc.font;
        int w = mc.getWindow().getGuiScaledWidth();
        int h = mc.getWindow().getGuiScaledHeight();

        // 1. Halo carmesí sutil en los bordes de la pantalla
        float pulse = (float) (Math.sin(System.currentTimeMillis() * 0.0025) * 0.2 + 0.8);
        int edgeAlpha = (int) (42 * pulse);
        int crimson = (edgeAlpha << 24) | 0x6A0000;
        g.fill(0, 0, w, 6, crimson);
        g.fill(0, h - 6, w, h, crimson);
        g.fill(0, 6, 6, h - 6, crimson);
        g.fill(w - 6, 6, w, h - 6, crimson);

        // 2. Panel superior derecho con el icono de la Luna Llena Roja y duración restante
        int totalSec = Math.max(0, ClientRedMoonData.remainingTicks / 20);
        int mins = totalSec / 60;
        int secs = totalSec % 60;
        String timeStr = String.format(java.util.Locale.ROOT, "%02d:%02d", mins, secs);

        Component title = Component.translatable("hud.wereworld.red_moon_active", timeStr);
        int textW = font.width(title);
        int boxW = Math.max(138, textW + 30);
        int boxH = 24;
        int bx = w - boxW - 6;
        int by = 6;

        g.fill(bx, by, bx + boxW, by + boxH, 0xDD1A0404);
        g.fill(bx - 1, by - 1, bx + boxW + 1, by, 0xFFCC1111);
        g.fill(bx - 1, by + boxH, bx + boxW + 1, by + boxH + 1, 0xFFCC1111);
        g.fill(bx - 1, by, bx, by + boxH, 0xFFCC1111);
        g.fill(bx + boxW, by, bx + boxW + 1, by + boxH, 0xFFCC1111);

        // Textura de la Luna Llena Roja (16x16 renderizada desde textura 64x64)
        g.blit(RenderPipelines.GUI_TEXTURED, RED_MOON_TEXTURE, bx + 4, by + 4, 0.0F, 0.0F, 16, 16, 16, 16);
        g.text(font, title, bx + 24, by + 8, 0xFFFF5555, true);
    }
}
