package com.wereworld.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Paleta y primitivas de dibujo Gótico Plateado unificadas para todas las ventanas,
 * etiquetas de combate, buffs de comida y marcos de contenedor de WereWorld.
 */
public final class GothicUiHelper {

    public static final int BG_DARK_SLATE = 0xEE0B0F17;
    public static final int BG_PANEL_DEEP = 0xF4090D14;
    public static final int BORDER_SILVER_TOP = 0xFF94A3B8;
    public static final int BORDER_SILVER_SIDE = 0xFF64748B;
    public static final int BORDER_SILVER_BOT = 0xFF475569;
    public static final int CORNER_HIGHLIGHT = 0xFFE2E8F0;

    private GothicUiHelper() {}

    /**
     * Dibuja una ventana completa estilo Gótico Plateado con biselado metálico y esquinas esculpidas.
     */
    public static void drawGothicWindow(GuiGraphicsExtractor g, int x, int y, int w, int h, int accentColor) {
        int accent = 0xFF000000 | (accentColor & 0x00FFFFFF);

        // Fondo oscuro profundo + brillo superior sutil
        g.fill(x, y, x + w, y + h, BG_PANEL_DEEP);
        g.fill(x + 2, y + 1, x + w - 2, y + 3, 0x1CCBD5E1);
        g.fill(x + 2, y + h - 3, x + w - 2, y + h - 1, 0x33000000);

        // Marco exterior plateado con bisel
        g.fill(x - 1, y - 1, x + w + 1, y, BORDER_SILVER_TOP);
        g.fill(x - 1, y + h, x + w + 1, y + h + 1, BORDER_SILVER_BOT);
        g.fill(x - 1, y, x, y + h, BORDER_SILVER_SIDE);
        g.fill(x + w, y, x + w + 1, y + h, BORDER_SILVER_SIDE);

        // Bisel interior oscuro
        g.fill(x, y, x + w, y + 1, 0xFF1E293B);
        g.fill(x, y + h - 1, x + w, y + h, 0xFF05070B);

        // Esquinas esculpidas plateadas + acento de color
        drawCornerBrackets(g, x, y, w, h, accent);
    }

    /**
     * Dibuja únicamente el marco exterior Gótico Plateado alrededor de un contenedor con textura PNG.
     */
    public static void drawGothicContainerFrame(GuiGraphicsExtractor g, int x, int y, int w, int h, int accentColor) {
        int accent = 0xFF000000 | (accentColor & 0x00FFFFFF);
        g.fill(x - 2, y - 2, x + w + 2, y - 1, BORDER_SILVER_TOP);
        g.fill(x - 2, y + h + 1, x + w + 2, y + h + 2, BORDER_SILVER_BOT);
        g.fill(x - 2, y - 1, x - 1, y + h + 1, BORDER_SILVER_SIDE);
        g.fill(x + w + 1, y - 1, x + w + 2, y + h + 1, BORDER_SILVER_SIDE);

        g.fill(x - 1, y - 1, x + w + 1, y, 0xFF0B0F17);
        g.fill(x - 1, y + h, x + w + 1, y + h + 1, 0xFF0B0F17);
        g.fill(x - 1, y, x, y + h, 0xFF0B0F17);
        g.fill(x + w, y, x + w + 1, y + h, 0xFF0B0F17);

        drawCornerBrackets(g, x - 1, y - 1, w + 2, h + 2, accent);
    }

    /**
     * Dibuja una placa/etiqueta compacta estilo Gótico Plateado para buffs de comida, combate y alertas.
     */
    public static void drawGothicBadge(GuiGraphicsExtractor g, int x, int y, int w, int h, int accentColor, int alpha) {
        int a = Math.clamp(alpha, 30, 255);
        int bgAlpha = Math.min(228, a);
        int rgb = accentColor & 0x00FFFFFF;
        int accent = (a << 24) | rgb;
        int topSilver = (a << 24) | 0x94A3B8;
        int botSilver = (a << 24) | 0x475569;
        int sideSilver = (a << 24) | 0x64748B;
        int tick = (a << 24) | 0xE2E8F0;

        g.fill(x, y, x + w, y + h, (bgAlpha << 24) | 0x0B0F17);
        g.fill(x, y, x + w, y + 1, topSilver);
        g.fill(x, y + h - 1, x + w, y + h, botSilver);
        g.fill(x + w - 1, y, x + w, y + h, sideSilver);

        // Gema / barra lateral izquierda de acento + remaches plateados
        g.fill(x, y, x + 3, y + h, accent);
        g.fill(x, y, x + 2, y + 2, tick);
        g.fill(x + w - 2, y, x + w, y + 2, tick);
        g.fill(x + w - 2, y + h - 2, x + w, y + h, tick);
    }

    /**
     * Barra de progreso delgada con marco plateado y relleno de color.
     */
    public static void drawGothicProgressBar(GuiGraphicsExtractor g, int x, int y, int w, int h, float ratio, int fillColor, int borderColor) {
        float clamped = Math.clamp(ratio, 0.0F, 1.0F);
        g.fill(x, y, x + w, y + h, 0xE6080B12);
        g.fill(x, y, x + w, y + 1, 0xFF64748B);
        g.fill(x, y + h - 1, x + w, y + h, 0xFF334155);
        g.fill(x, y, x + 1, y + h, borderColor);
        g.fill(x + w - 1, y, x + w, y + h, borderColor);
        int innerW = Math.max(0, w - 2);
        int fillW = Math.round(innerW * clamped);
        if (fillW > 0 && h > 2) {
            g.fill(x + 1, y + 1, x + 1 + fillW, y + h - 1, fillColor);
            g.fill(x + 1, y + 1, x + 1 + fillW, y + 2, 0x44FFFFFF);
        }
    }

    private static void drawCornerBrackets(GuiGraphicsExtractor g, int x, int y, int w, int h, int accent) {
        // Esquina superior izquierda
        g.fill(x - 2, y - 2, x + 5, y, accent);
        g.fill(x - 2, y, x, y + 5, accent);
        g.fill(x - 2, y - 2, x, y, CORNER_HIGHLIGHT);

        // Esquina superior derecha
        g.fill(x + w - 5, y - 2, x + w + 2, y, accent);
        g.fill(x + w, y, x + w + 2, y + 5, accent);
        g.fill(x + w, y - 2, x + w + 2, y, CORNER_HIGHLIGHT);

        // Esquina inferior izquierda
        g.fill(x - 2, y + h, x + 5, y + h + 2, accent);
        g.fill(x - 2, y + h - 5, x, y + h, accent);
        g.fill(x - 2, y + h, x, y + h + 2, CORNER_HIGHLIGHT);

        // Esquina inferior derecha
        g.fill(x + w - 5, y + h, x + w + 2, y + h + 2, accent);
        g.fill(x + w, y + h - 5, x + w + 2, y + h, accent);
        g.fill(x + w, y + h, x + w + 2, y + h + 2, CORNER_HIGHLIGHT);
    }
}
