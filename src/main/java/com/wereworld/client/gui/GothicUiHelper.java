package com.wereworld.client.gui;

import java.util.function.IntPredicate;

import com.unlimited.client.ui.IVisualComponent;
import com.unlimited.client.ui.UiAnimator;
import com.unlimited.client.ui.UiRect;
import com.unlimited.client.ui.UiShapes;
import com.unlimited.client.ui.UiTheme;
import com.unlimited.client.ui.UnlimitedPanel;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

/**
 * Núcleo visual RPG de WereWorld respaldado por Unlimited API ({@link UiShapes}, {@link UiTheme}, {@link UiAnimator}):
 * provee ventanas biseladas, medidores en paralelogramo, arcos radiales, insignias octogonales y paneles modulares.
 */
public final class GothicUiHelper {

    // Paleta Gótica Oscura de Licántropos (Obsidiana Nocturna, Plata Lunar Forjada y Carmesí Sangre)
    public static final int BG_DARK_SLATE = 0xF009080C;
    public static final int BG_PANEL_TOP = 0xF4120E15;
    public static final int BG_PANEL_DEEP = 0xF8060508;
    public static final int BORDER_SILVER_TOP = 0xFFA39E9B;
    public static final int BORDER_SILVER_SIDE = 0xFF6E686B;
    public static final int BORDER_SILVER_BOT = 0xFF3F3A3E;
    public static final int CORNER_HIGHLIGHT = 0xFFE7DFD8;
    public static final int LYCAN_BLOOD_ACCENT = 0xFFB91C1C;
    public static final int LYCAN_ALPHA_ACCENT = 0xFFD97706;
    public static final int LYCAN_MOON_ACCENT = 0xFF9E9794;

    private GothicUiHelper() {}

    /**
     * Construye un {@link UiTheme} de Unlimited adaptado al estilo RPG Gótico Oscuro de Licántropos.
     */
    public static UiTheme createTheme(int accentColor) {
        int accent = 0xFF000000 | (accentColor & 0x00FFFFFF);
        return new UiTheme(
                BG_PANEL_DEEP,
                0xFF09070B,
                BORDER_SILVER_SIDE,
                0xFF17121B,
                0xFFF59E0B,
                0xFFE7DFD8,
                accent
        );
    }

    /**
     * Panel modular de Unlimited con geometría vectorial biselada, cabecera RPG e hilos luminosos animados.
     */
    public static class ChamferedRpgPanel extends UnlimitedPanel {
        private final float chamfer;
        private final int accentColor;

        public ChamferedRpgPanel(Identifier panelId, UiRect bounds, Component title, int accentColor, float chamfer) {
            super(panelId, bounds, title, createTheme(accentColor));
            this.accentColor = 0xFF000000 | (accentColor & 0x00FFFFFF);
            this.chamfer = Math.max(2.0F, chamfer);
        }

        @Override
        public void renderPanel(GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY, float partialTick) {
            if (!isVisible()) {
                return;
            }
            UiRect b = getBounds();
            drawChamferedWindowInternal(graphics, b.x(), b.y(), b.width(), b.height(), this.chamfer, this.accentColor);
            Component title = getTitle();
            if (title != null && font != null && b.width() > 24 && b.height() > 20) {
                UiShapes.fillParallelogram(graphics, b.x() + 10.0F, b.y() + 4.0F, Math.max(20.0F, b.width() - 22.0F), 14.0F, 3.0F,
                        UiAnimator.withAlpha(this.accentColor, 0.24F), 0xAA08060B);
                graphics.centeredText(font, title, b.centerX(), b.y() + 7, getTheme().titleColor());
            }
            for (IVisualComponent child : getChildren()) {
                if (child.isVisible()) {
                    child.render(graphics, mouseX, mouseY, partialTick);
                }
            }
        }
    }

    /**
     * Dibuja una ventana completa estilo RPG Gótico Plateado mediante polígonos vectoriales de {@link UiShapes}.
     */
    public static void drawGothicWindow(GuiGraphicsExtractor g, int x, int y, int w, int h, int accentColor) {
        drawChamferedWindowInternal(g, x, y, w, h, 7.0F, accentColor);
    }

    private static void drawChamferedWindowInternal(GuiGraphicsExtractor g, float x, float y, float w, float h, float chamfer, int accentColor) {
        if (w <= 4.0F || h <= 4.0F) return;
        int accent = 0xFF000000 | (accentColor & 0x00FFFFFF);
        float pulse = UiAnimator.oscillate(0.45F, 0.65F, 1.0F);
        int animatedBorder = UiAnimator.lerpColor(BORDER_SILVER_TOP, accent, pulse * 0.45F);

        // Sombra exterior profunda de obsidiana
        UiShapes.fillChamferedPanel(g, x - 2.0F, y - 2.0F, w + 4.0F, h + 4.0F, chamfer + 1.0F, 0x88020103, 0xAA010002, 0);
        // Cuerpo principal con degradado vertical gótico oscuro
        UiShapes.fillChamferedPanel(g, x, y, w, h, chamfer, BG_PANEL_TOP, BG_PANEL_DEEP, animatedBorder);
        // Bisel interior de hierro lunar y filo carmesí/acento
        if (w > 12.0F && h > 12.0F) {
            UiShapes.fillChamferedPanel(g, x + 2.0F, y + 2.0F, w - 4.0F, h - 4.0F, Math.max(1.5F, chamfer - 1.5F),
                    0x12E7DFD8, 0x08000000, UiAnimator.withAlpha(accent, 0.34F));
        }

        // Remaches romboidales y acentos de esquinas
        drawVectorCornerAccents(g, x, y, w, h, accent);
    }

    /**
     * Dibuja un marco vectorizado RPG alrededor de pantallas de contenedor con textura o fondo propio.
     */
    public static void drawGothicContainerFrame(GuiGraphicsExtractor g, int x, int y, int w, int h, int accentColor) {
        int accent = 0xFF000000 | (accentColor & 0x00FFFFFF);
        float pulse = UiAnimator.oscillate(0.45F, 0.5F, 1.0F);
        int border = UiAnimator.lerpColor(BORDER_SILVER_TOP, accent, pulse * 0.4F);

        UiShapes.fillChamferedPanel(g, x - 2.0F, y - 2.0F, w + 4.0F, h + 4.0F, 4.0F, 0x00000000, 0x00000000, border);
        drawVectorCornerAccents(g, x - 1.0F, y - 1.0F, w + 2.0F, h + 2.0F, accent);
    }

    /**
     * Dibuja una placa o etiqueta compacta RPG biselada usando {@link UiShapes}.
     */
    public static void drawGothicBadge(GuiGraphicsExtractor g, int x, int y, int w, int h, int accentColor, int alpha) {
        if (w <= 2 || h <= 2) return;
        int a = Math.clamp(alpha, 30, 255);
        float aFactor = a / 255.0F;
        int accent = (a << 24) | (accentColor & 0x00FFFFFF);
        int topBg = UiAnimator.withAlpha(0xFF151019, aFactor * 0.95F);
        int botBg = UiAnimator.withAlpha(0xFF070509, aFactor * 0.97F);
        int border = UiAnimator.withAlpha(UiAnimator.lerpColor(BORDER_SILVER_SIDE, accent, 0.45F), aFactor);

        float chamfer = Math.min(4.0F, Math.min(w, h) * 0.25F);
        UiShapes.fillChamferedPanel(g, x, y, w, h, chamfer, topBg, botBg, border);
        // Barra lateral luminosa izquierda + remache superior
        g.fill(x + 1, y + 2, x + 3, y + h - 2, accent);
        drawDiamondPip(g, x + w - 4.0F, y + 4.0F, 1.8F, accent, UiAnimator.withAlpha(CORNER_HIGHLIGHT, aFactor));
    }

    /**
     * Barra de progreso biselada y con brillo superior animado.
     */
    public static void drawGothicProgressBar(GuiGraphicsExtractor g, int x, int y, int w, int h, float ratio, int fillColor, int borderColor) {
        float clamped = Math.clamp(ratio, 0.0F, 1.0F);
        int bgCol = 0xE8080B12;
        UiShapes.fillChamferedPanel(g, x, y, w, h, Math.min(2.5F, h * 0.35F), bgCol, 0xF005070B, borderColor);
        int innerW = Math.max(0, w - 2);
        int fillW = Math.round(innerW * clamped);
        if (fillW > 0 && h > 2) {
            int topFill = UiAnimator.lerpColor(fillColor, 0xFFFFFFFF, 0.22F);
            UiShapes.fillParallelogram(g, x + 1.0F, y + 1.0F, fillW, Math.max(1.0F, h - 2.0F), 1.5F, topFill, fillColor);
            g.fill(x + 1, y + 1, x + 1 + Math.max(1, fillW - 1), y + 2, 0x55FFFFFF);
        }
    }

    /**
     * Dibuja un medidor RPG moderno inclinado en paralelogramo con barra fantasma opcional para trails de daño.
     */
    public static void drawSlantedMeter(
            GuiGraphicsExtractor g,
            float x,
            float y,
            float w,
            float h,
            float skewX,
            float ratio,
            float ghostRatio,
            int fillColor,
            int bgColor,
            int borderColor
    ) {
        float clamped = Math.clamp(ratio, 0.0F, 1.0F);
        float ghost = Math.clamp(Math.max(clamped, ghostRatio), 0.0F, 1.0F);

        UiShapes.fillParallelogram(g, x, y, w, h, skewX, bgColor, UiAnimator.lerpColor(bgColor, 0xFF000000, 0.35F));

        if (ghost > clamped + 0.005F) {
            float ghostW = w * ghost;
            int ghostCol = UiAnimator.withAlpha(0xFFFFFFFF, 0.45F);
            UiShapes.fillParallelogram(g, x, y, ghostW, h, skewX, ghostCol, UiAnimator.withAlpha(fillColor, 0.55F));
        }

        if (clamped > 0.002F) {
            float fillW = Math.max(2.0F, w * clamped);
            int leftCol = UiAnimator.lerpColor(fillColor, 0xFFFFFFFF, 0.16F);
            int rightCol = fillColor;
            UiShapes.fillParallelogram(g, x, y, fillW, h, skewX, leftCol, rightCol);
            // Brillo especular superior del medidor
            UiShapes.fillParallelogram(g, x + 0.5F, y + 0.8F, Math.max(1.0F, fillW - 1.0F), Math.max(1.5F, h * 0.28F),
                    skewX * 0.28F, 0x55FFFFFF, 0x18FFFFFF);
        }

        UiShapes.strokeParallelogram(g, x, y, w, h, skewX, 1.0F, borderColor);
    }

    /**
     * Dibuja un indicador radial/anillo curvo suave con {@link UiShapes#fillArcRing}.
     */
    public static void drawRadialGauge(
            GuiGraphicsExtractor g,
            float cx,
            float cy,
            float innerRadius,
            float outerRadius,
            float ratio,
            int trackColor,
            int startColor,
            int endColor
    ) {
        UiShapes.fillArcRing(g, cx, cy, innerRadius, outerRadius, -90.0F, 360.0F, 28, trackColor, trackColor);
        float clamped = Math.clamp(ratio, 0.0F, 1.0F);
        if (clamped > 0.005F) {
            UiShapes.fillArcRing(g, cx, cy, innerRadius, outerRadius, -90.0F, 360.0F * clamped,
                    Math.max(4, Math.round(28 * clamped)), startColor, endColor);
        }
    }

    /**
     * Dibuja un rombo RPG nítido (pips de stats, marcadores de brújula, remaches).
     */
    public static void drawDiamondPip(GuiGraphicsExtractor g, float cx, float cy, float radius, int fillColor, int borderColor) {
        UiShapes.fillRegularPolygon(g, cx, cy, radius, 4, 0.0F, UiAnimator.lerpColor(fillColor, 0xFFFFFFFF, 0.35F), fillColor);
        if (borderColor != 0) {
            UiShapes.strokeRegularPolygon(g, cx, cy, radius, 4, 0.0F, 0.9F, borderColor);
        }
    }

    private static void drawVectorCornerAccents(GuiGraphicsExtractor g, float x, float y, float w, float h, int accent) {
        float span = Math.min(10.0F, Math.min(w, h) * 0.25F);
        // Destellos lineales en las 4 esquinas
        UiShapes.drawLine(g, x + 2.0F, y - 1.0F, x + 2.0F + span, y - 1.0F, 1.5F, CORNER_HIGHLIGHT, accent);
        UiShapes.drawLine(g, x + w - 2.0F - span, y - 1.0F, x + w - 2.0F, y - 1.0F, 1.5F, accent, CORNER_HIGHLIGHT);
        UiShapes.drawLine(g, x + 2.0F, y + h + 1.0F, x + 2.0F + span, y + h + 1.0F, 1.5F, CORNER_HIGHLIGHT, accent);
        UiShapes.drawLine(g, x + w - 2.0F - span, y + h + 1.0F, x + w - 2.0F, y + h + 1.0F, 1.5F, accent, CORNER_HIGHLIGHT);

        drawDiamondPip(g, x + 3.0F, y + 3.0F, 2.2F, accent, CORNER_HIGHLIGHT);
        drawDiamondPip(g, x + w - 3.0F, y + 3.0F, 2.2F, accent, CORNER_HIGHLIGHT);
        drawDiamondPip(g, x + 3.0F, y + h - 3.0F, 2.2F, accent, CORNER_HIGHLIGHT);
        drawDiamondPip(g, x + w - 3.0F, y + h - 3.0F, 2.2F, accent, CORNER_HIGHLIGHT);
    }

    /**
     * Dibuja un slot de 18x18 exactamente alineado alrededor de la posición (slot.x, slot.y) de un {@link Slot}.
     */
    public static void drawRpgSlot(GuiGraphicsExtractor g, int slotX, int slotY, int accentColor, boolean highlighted) {
        int sx = slotX - 1;
        int sy = slotY - 1;
        int accent = 0xFF000000 | (accentColor & 0x00FFFFFF);
        int topLeft = highlighted ? UiAnimator.lerpColor(0xFF6E686B, accent, 0.72F) : 0xFF262028;
        int botRight = highlighted ? UiAnimator.lerpColor(0xFFA39E9B, accent, 0.85F) : 0xFF5E565C;

        // Marco de hierro forjado 18x18 y pozo oscuro 16x16
        g.fill(sx, sy, sx + 18, sy + 18, 0xFF100C13);
        g.fill(sx + 1, sy + 1, sx + 17, sy + 17, highlighted ? 0xFF18121D : 0xFF08060A);
        g.fill(sx + 1, sy + 1, sx + 17, sy + 2, 0xFF040305);
        g.fill(sx, sy, sx + 18, sy + 1, topLeft);
        g.fill(sx, sy, sx + 1, sy + 18, topLeft);
        g.fill(sx, sy + 17, sx + 18, sy + 18, botRight);
        g.fill(sx + 17, sy, sx + 18, sy + 18, botRight);
    }

    /**
     * Dibuja todas las casillas activas de un menú usando las coordenadas reales de {@link AbstractContainerMenu#slots}
     * para garantizar alineación 1:1 entre textura y slot interactivo.
     */
    public static void drawMenuSlots(
            GuiGraphicsExtractor g,
            AbstractContainerMenu menu,
            int leftPos,
            int topPos,
            int accentColor,
            IntPredicate highlightPredicate
    ) {
        if (menu == null) return;
        for (int i = 0; i < menu.slots.size(); i++) {
            Slot slot = menu.slots.get(i);
            if (!slot.isActive() || slot.x < 0 || slot.y < 0) continue;
            boolean highlight = highlightPredicate != null && highlightPredicate.test(i);
            drawRpgSlot(g, leftPos + slot.x, topPos + slot.y, accentColor, highlight);
        }
    }

    /**
     * Renderiza título de ventana y etiqueta de inventario en tono claro legible sobre paneles oscuros RPG,
     * escalando títulos largos para evitar desbordes horizontales.
     */
    public static void drawRpgContainerLabels(
            GuiGraphicsExtractor g,
            Font font,
            Component title,
            int titleX,
            int titleY,
            int maxTitleWidth,
            Component inventoryTitle,
            int invX,
            int invY
    ) {
        if (font == null) return;
        if (title != null && titleY >= -100) {
            int tw = font.width(title);
            if (maxTitleWidth > 16 && tw > maxTitleWidth) {
                float sc = Math.max(0.62F, (float) maxTitleWidth / (float) tw);
                g.pose().pushMatrix();
                g.pose().translate(titleX, titleY + (1.0F - sc) * 4.0F);
                g.pose().scale(sc, sc);
                g.text(font, title, 0, 0, 0xFFF3ECE4, true);
                g.pose().popMatrix();
            } else {
                g.text(font, title, titleX, titleY, 0xFFF3ECE4, true);
            }
        }
        if (inventoryTitle != null && invY >= -100) {
            g.text(font, inventoryTitle, invX, invY, 0xFFC7BEB8, true);
        }
    }
}
