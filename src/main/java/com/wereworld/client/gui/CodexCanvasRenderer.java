package com.wereworld.client.gui;

import com.unlimited.client.ui.PolygonRenderState;
import com.unlimited.client.ui.UiAnimator;
import com.unlimited.client.ui.UiShapes;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Primitivas de canvas complejo para el Códice / Bestiario 3D de WereWorld,
 * construidas sobre la geometría vectorial y animaciones de Unlimited API.
 */
public final class CodexCanvasRenderer {

    private CodexCanvasRenderer() {
    }

    /**
     * Dibuja un gráfico de radar pentagonal de 5 ejes con malla concéntrica, polígono relleno
     * y remaches romboidales en cada vértice.
     */
    public static void drawRadarChart(
            GuiGraphicsExtractor g,
            Font font,
            float cx,
            float cy,
            float radius,
            float[] values01,
            String[] labels,
            int accentColor
    ) {
        final int sides = 5;
        final float rot = -(float) Math.PI / 2.0F;
        final double step = (Math.PI * 2.0D) / sides;

        // Malla pentagonal concéntrica
        UiShapes.fillRegularPolygon(g, cx, cy, radius, sides, rot, 0x6612151F, 0x440B0D14);
        UiShapes.strokeRegularPolygon(g, cx, cy, radius * 0.33F, sides, rot, 0.7F, 0x55475569);
        UiShapes.strokeRegularPolygon(g, cx, cy, radius * 0.66F, sides, rot, 0.75F, 0x6664748B);
        UiShapes.strokeRegularPolygon(g, cx, cy, radius, sides, rot, 1.0F, 0xAA94A3B8);

        // Radios desde el centro hacia los 5 vértices exteriores
        float[] vx = new float[sides];
        float[] vy = new float[sides];
        for (int i = 0; i < sides; i++) {
            double angle = rot + i * step;
            float cos = (float) Math.cos(angle);
            float sin = (float) Math.sin(angle);
            UiShapes.drawLine(g, cx, cy, cx + cos * radius, cy + sin * radius, 0.65F, 0x4494A3B8, 0x7794A3B8);

            float v = (values01 != null && i < values01.length) ? Math.clamp(values01[i], 0.08F, 1.0F) : 0.1F;
            vx[i] = cx + cos * radius * v;
            vy[i] = cy + sin * radius * v;
        }

        // Polígono de datos relleno en un único batch
        int centerCol = UiAnimator.withAlpha(accentColor, 0.22F);
        int edgeCol = UiAnimator.withAlpha(accentColor, 0.52F);
        PolygonRenderState.BatchBuilder batch = UiShapes.batch(g);
        for (int i = 0; i < sides; i++) {
            int next = (i + 1) % sides;
            batch.addTriangle(cx, cy, centerCol, vx[i], vy[i], edgeCol, vx[next], vy[next], edgeCol);
        }
        UiShapes.submit(g, batch);

        // Contorno luminoso + remaches romboidales
        UiShapes.strokePolygon(g, vx, vy, 1.35F, accentColor);
        for (int i = 0; i < sides; i++) {
            GothicUiHelper.drawDiamondPip(g, vx[i], vy[i], 2.0F, accentColor, 0xFFF3ECE4);
        }

        // Etiquetas de los 5 ejes
        if (labels != null && font != null) {
            float labelScale = 0.74F;
            float labelDist = radius + 8.5F;
            for (int i = 0; i < sides && i < labels.length; i++) {
                double angle = rot + i * step;
                float lx = cx + (float) Math.cos(angle) * labelDist;
                float ly = cy + (float) Math.sin(angle) * labelDist;
                drawCenteredScaledText(g, font, labels[i], lx, ly - 3.0F, labelScale, 0xFFD8DEE9, true);
            }
        }
    }

    /**
     * Dibuja una vitrina 3D con pedestal octogonal pulsante y renderizado de entidad en vivo.
     */
    public static void drawEntityShowcase(
            GuiGraphicsExtractor g,
            Font font,
            int x,
            int y,
            int w,
            int h,
            @Nullable LivingEntity entity,
            int accentColor,
            String tierLabel,
            int mouseX,
            int mouseY
    ) {
        int borderCol = UiAnimator.withAlpha(accentColor, 0.65F);
        UiShapes.fillChamferedPanel(g, x, y, w, h, 5.0F, 0xF0100D14, 0xF6060508, borderCol);

        // Pedestal octogonal / mágico pulsante
        float pulse = UiAnimator.oscillate(0.55F, 0.45F, 0.85F);
        float pedCx = x + w * 0.5F;
        float pedCy = y + h - 22.0F;
        float pedR = Math.min(w, h) * 0.27F;
        UiShapes.fillRegularPolygon(g, pedCx, pedCy, pedR, 8, (float) (Math.PI / 8.0D),
                UiAnimator.withAlpha(accentColor, 0.16F * pulse), 0x05000000);
        UiShapes.strokeRegularPolygon(g, pedCx, pedCy, pedR, 8, (float) (Math.PI / 8.0D),
                1.0F, UiAnimator.withAlpha(accentColor, 0.55F * pulse));
        UiShapes.strokeRegularPolygon(g, pedCx, pedCy, pedR * 0.72F, 4, 0.0F,
                0.75F, UiAnimator.withAlpha(0xFFF3ECE4, 0.28F * pulse));

        if (entity != null) {
            try {
                int scale = Math.clamp((int) (((h - 18) * 0.58F) / Math.max(0.85F, entity.getBbHeight())), 9, 30);
                float autoAngle = (float) Math.sin(UiAnimator.timeSeconds() * 0.9F) * 0.68F;
                float angleX = autoAngle;
                if (mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h) {
                    float normX = ((mouseX - (x + w * 0.5F)) / Math.max(1.0F, w * 0.5F));
                    float mouseAngle = Math.clamp(normX, -1.0F, 1.0F) * 1.15F;
                    angleX = UiAnimator.lerp(autoAngle, mouseAngle, 0.65F);
                }
                InventoryScreen.renderEntityInInventoryFollowsAngle(
                        g,
                        x + 3, y + 3,
                        x + w - 3, y + h - 14,
                        scale,
                        0.0625F,
                        angleX,
                        -0.10F,
                        entity
                );
            } catch (Exception ignored) {
                drawCenteredScaledText(g, font, "?", x + w * 0.5F, y + h * 0.42F, 1.2F, 0xFF94A3B8, true);
            }
        } else {
            drawCenteredScaledText(g, font, "—", x + w * 0.5F, y + h * 0.42F, 1.0F, 0xFF64748B, false);
        }

        // Placa inferior del tier/categoría
        UiShapes.fillParallelogram(g, x + 6.0F, y + h - 13.0F, Math.max(10.0F, w - 14.0F), 10.0F, 2.0F,
                UiAnimator.withAlpha(accentColor, 0.25F), 0xCC09070B);
        drawCenteredScaledText(g, font, tierLabel, x + w * 0.5F, y + h - 11.0F, 0.72F, 0xFFF3ECE4, true);
    }

    /**
     * Dibuja una fila de estadística con etiqueta, valor alineado a la derecha y medidor inclinado.
     * Escala y trunca dinámicamente para garantizar cero sobreposiciones entre etiqueta y valor.
     */
    public static void drawStatBarRow(
            GuiGraphicsExtractor g,
            Font font,
            int x,
            int y,
            int w,
            String label,
            String valueText,
            float ratio01,
            int fillColor
    ) {
        drawStatBarRow(g, font, x, y, w, label, valueText, ratio01, fillColor, 8.0F, 5.0F);
    }

    /**
     * Variante configurable de {@link #drawStatBarRow} con desplazamiento y grosor de barra propios.
     */
    public static void drawStatBarRow(
            GuiGraphicsExtractor g,
            Font font,
            int x,
            int y,
            int w,
            String label,
            String valueText,
            float ratio01,
            int fillColor,
            float barOffsetY,
            float barHeight
    ) {
        String safeLabel = label != null ? label : "";
        String safeVal = valueText != null ? valueText : "";
        int rawLabelW = font.width(safeLabel);
        int rawValW = font.width(safeVal);
        float sc = 0.74F;
        final float minGap = 6.0F;

        if ((rawLabelW + rawValW) * sc + minGap > w) {
            sc = Math.max(0.56F, (w - minGap) / Math.max(1.0F, (float) (rawLabelW + rawValW)));
        }

        if ((rawLabelW + rawValW) * sc + minGap > w) {
            int availUnscaled = Math.max(16, (int) Math.floor((w - minGap) / sc));
            int ellipsisW = font.width("…");

            if (rawValW > Math.round(availUnscaled * 0.65F)) {
                int maxValPx = Math.max(ellipsisW + 4, (int) Math.floor(availUnscaled * 0.60F));
                safeVal = font.plainSubstrByWidth(safeVal, Math.max(4, maxValPx - ellipsisW)) + "…";
                rawValW = font.width(safeVal);
            }

            int maxLabelPx = Math.max(10, availUnscaled - rawValW);
            if (rawLabelW > maxLabelPx) {
                if (maxLabelPx <= ellipsisW + 2) {
                    safeLabel = "";
                } else {
                    safeLabel = font.plainSubstrByWidth(safeLabel, maxLabelPx - ellipsisW) + "…";
                }
            }
        }

        if (!safeLabel.isEmpty()) {
            drawScaledText(g, font, safeLabel, x, y, sc, 0xFFCBD5E1, false);
        }
        int vw = Math.round(font.width(safeVal) * sc);
        drawScaledText(g, font, safeVal, x + w - vw, y, sc, 0xFFF8FAFC, true);
        GothicUiHelper.drawSlantedMeter(g, x, y + barOffsetY, w, barHeight, 2.0F, ratio01, ratio01,
                fillColor, 0xDD0A0C12, 0xFF5E565C);
    }

    /**
     * Dibuja un anillo radial segmentado con texto central de dos líneas.
     */
    public static void drawSegmentedRing(
            GuiGraphicsExtractor g,
            Font font,
            float cx,
            float cy,
            float innerR,
            float outerR,
            int segments,
            int activeSegments,
            int[] segmentColors,
            String centerTop,
            String centerSub
    ) {
        int total = Math.max(1, segments);
        float gap = 4.0F;
        float step = 360.0F / total;
        float sweep = Math.max(2.0F, step - gap);

        for (int i = 0; i < total; i++) {
            float startDeg = -90.0F + i * step + (gap * 0.5F);
            boolean active = i < activeSegments;
            int col = active
                    ? segmentColors[i % segmentColors.length]
                    : 0x661C1F2A;
            int colEnd = active
                    ? UiAnimator.lerpColor(col, 0xFFFFFFFF, 0.18F)
                    : 0x661C1F2A;
            UiShapes.fillArcRing(g, cx, cy, innerR, outerR, startDeg, sweep, 8, col, colEnd);
        }

        if (centerTop != null && !centerTop.isEmpty()) {
            drawCenteredScaledText(g, font, centerTop, cx, cy - 6.0F, 0.85F, 0xFFFFE082, true);
        }
        if (centerSub != null && !centerSub.isEmpty()) {
            drawCenteredScaledText(g, font, centerSub, cx, cy + 3.0F, 0.66F, 0xFFCBD5E1, false);
        }
    }

    /**
     * Dibuja la balanza dual de Karma Exclusivo (Salvaje x2 a la izquierda, Control x2 a la derecha).
     */
    public static void drawKarmaBalanceBar(
            GuiGraphicsExtractor g,
            Font font,
            int x,
            int y,
            int w,
            String leftLabel,
            String midLabel,
            String rightLabel
    ) {
        float halfW = (w - 14.0F) * 0.5F;
        float midX = x + w * 0.5F;
        float barY = y + 12.0F;

        drawScaledText(g, font, leftLabel, x, y + 2.0F, 0.72F, 0xFFFCA5A5, true);
        int rw = Math.round(font.width(rightLabel) * 0.72F);
        drawScaledText(g, font, rightLabel, x + w - rw, y + 2.0F, 0.72F, 0xFF7DD3FC, true);

        // Rama Salvaje (izquierda, carmesí)
        GothicUiHelper.drawSlantedMeter(g, x, barY, halfW, 7.0F, -2.5F, 1.0F, 1.0F,
                0xFFEF4444, 0xDD1A0B0E, 0xFF7F1D1D);
        // Rama Control (derecha, cian lunar)
        GothicUiHelper.drawSlantedMeter(g, midX + 7.0F, barY, halfW, 7.0F, 2.5F, 1.0F, 1.0F,
                0xFF38BDF8, 0xDD0B151E, 0xFF0C4A6E);

        // Rombo central dorado
        GothicUiHelper.drawDiamondPip(g, midX, barY + 3.5F, 5.5F, 0xFFF59E0B, 0xFFFFF7ED);
        drawCenteredScaledText(g, font, midLabel, midX, barY + 11.0F, 0.68F, 0xFFFDE68A, false);
    }

    /**
     * Dibuja etiquetas biseladas compactas en una sola fila sin desbordar {@code maxW}.
     */
    public static void drawTagChips(
            GuiGraphicsExtractor g,
            Font font,
            int x,
            int y,
            int maxW,
            List<String> tags,
            int accentColor
    ) {
        if (tags == null || tags.isEmpty()) {
            return;
        }
        final float sc = 0.72F;
        int curX = x;
        for (String tag : tags) {
            int tw = Math.round(font.width(tag) * sc);
            int chipW = tw + 10;
            if (curX + chipW > x + maxW) {
                break;
            }
            UiShapes.fillChamferedPanel(g, curX, y, chipW, 11.0F, 2.5F,
                    0xE816131C, 0xF00B090F, UiAnimator.withAlpha(accentColor, 0.55F));
            g.fill(curX + 1, y + 2, curX + 2, y + 9, accentColor);
            drawScaledText(g, font, tag, curX + 5.0F, y + 2.5F, sc, 0xFFF1F5F9, false);
            curX += chipW + 3;
        }
    }

    /**
     * Dibuja una vitrina horizontal de ítems; si {@code smithingFlow} es verdadero y hay 4 ítems
     * ([base, plantilla, adición, resultado]), añade conectores '+' y '→'.
     */
    public static void drawItemShowcaseRow(
            GuiGraphicsExtractor g,
            Font font,
            int x,
            int y,
            int w,
            List<ItemStack> items,
            boolean smithingFlow,
            int accentColor
    ) {
        if (items == null || items.isEmpty()) {
            return;
        }
        if (smithingFlow && items.size() >= 4) {
            int step = 20;
            int totalW = 18 + step + 18 + step + 18 + 22 + 18;
            int startX = x + Math.max(0, (w - totalW) / 2);
            int[] slotXs = {startX, startX + 32, startX + 64, startX + 102};
            for (int i = 0; i < 4; i++) {
                boolean isResult = (i == 3);
                int sx = slotXs[i];
                GothicUiHelper.drawRpgSlot(g, sx + 1, y + 1, accentColor, isResult);
                ItemStack st = items.get(i);
                if (!st.isEmpty()) {
                    g.item(st, sx + 1, y + 1);
                }
            }
            drawCenteredScaledText(g, font, "+", slotXs[0] + 25.0F, y + 5.5F, 0.9F, 0xFFFFD54F, true);
            drawCenteredScaledText(g, font, "+", slotXs[1] + 25.0F, y + 5.5F, 0.9F, 0xFFFFD54F, true);
            drawCenteredScaledText(g, font, "→", slotXs[2] + 30.0F, y + 5.5F, 0.95F, accentColor, true);
            return;
        }

        int count = Math.min(items.size(), Math.max(1, (w + 3) / 21));
        int totalW = count * 21 - 3;
        int startX = x + Math.max(0, (w - totalW) / 2);
        for (int i = 0; i < count; i++) {
            int sx = startX + i * 21;
            GothicUiHelper.drawRpgSlot(g, sx + 1, y + 1, accentColor, false);
            ItemStack st = items.get(i);
            if (!st.isEmpty()) {
                g.item(st, sx + 1, y + 1);
            }
        }
    }

    /**
     * Dibuja un encabezado de sección en paralelogramo con rombo lateral y badge a la derecha.
     */
    public static void drawSectionHeader(
            GuiGraphicsExtractor g,
            Font font,
            int x,
            int y,
            int w,
            String title,
            String badge,
            int accentColor
    ) {
        UiShapes.fillParallelogram(g, x, y, w, 15.0F, 3.0F,
                UiAnimator.withAlpha(accentColor, 0.28F), 0xCC0A080E);
        UiShapes.strokeParallelogram(g, x, y, w, 15.0F, 3.0F, 0.85F, UiAnimator.withAlpha(accentColor, 0.65F));
        GothicUiHelper.drawDiamondPip(g, x + 7.5F, y + 7.5F, 2.6F, accentColor, 0xFFF3ECE4);

        int badgeW = (badge != null && !badge.isEmpty()) ? Math.round(font.width(badge) * 0.72F) + 12 : 0;
        int maxTitleW = Math.max(24, w - 22 - badgeW);
        int rawTitleW = font.width(title);
        float titleScale = rawTitleW > maxTitleW ? Math.max(0.62F, (float) maxTitleW / rawTitleW) : 0.90F;
        drawScaledText(g, font, title, x + 14.0F, y + 4.0F + (1.0F - titleScale) * 2.5F, titleScale, 0xFFFFE082, true);

        if (badge != null && !badge.isEmpty()) {
            int bw = Math.round(font.width(badge) * 0.72F) + 8;
            int bx = x + w - bw - 4;
            UiShapes.fillChamferedPanel(g, bx, y + 2.5F, bw, 10.0F, 2.0F,
                    UiAnimator.withAlpha(accentColor, 0.35F), 0xDD0B090F, UiAnimator.withAlpha(accentColor, 0.7F));
            drawCenteredScaledText(g, font, badge, bx + bw * 0.5F, y + 4.5F, 0.72F, 0xFFF8FAFC, false);
        }
    }

    /**
     * Envuelve y renderiza líneas con formato legacy (§) a escala configurable dentro de [y..maxY].
     */
    public static int drawScaledWrappedLines(
            GuiGraphicsExtractor g,
            Font font,
            List<String> lines,
            int x,
            int y,
            int maxW,
            int maxY,
            float scale,
            int defaultColor
    ) {
        return drawScaledWrappedLines(g, font, lines, x, y, maxW, maxY, scale, defaultColor, 0, 0xFFD97706);
    }

    /**
     * Variante con desplazamiento vertical (scroll) y barra lateral automática si el contenido excede [y..maxY].
     *
     * @return Número máximo de líneas desplazables ({@code 0} si todo cabe sin scroll).
     */
    public static int drawScaledWrappedLines(
            GuiGraphicsExtractor g,
            Font font,
            List<String> lines,
            int x,
            int y,
            int maxW,
            int maxY,
            float scale,
            int defaultColor,
            int scrollLines,
            int accentColor
    ) {
        if (lines == null || lines.isEmpty() || maxW <= 8 || maxY <= y) {
            return 0;
        }
        int lineStep = Math.max(6, Math.round(9.5F * scale));
        int visibleRows = Math.max(1, (maxY - y) / lineStep);

        // Primer paso con ancho completo para saber si hace falta scrollbar
        int fullWrapW = Math.max(24, (int) (maxW / scale));
        java.util.ArrayList<FormattedCharSequence> allLines = new java.util.ArrayList<>();
        for (String line : lines) {
            allLines.addAll(font.split(Component.literal(line), fullWrapW));
        }

        boolean needsScroll = allLines.size() > visibleRows;
        if (needsScroll) {
            int narrowWrapW = Math.max(24, (int) ((maxW - 7) / scale));
            allLines.clear();
            for (String line : lines) {
                allLines.addAll(font.split(Component.literal(line), narrowWrapW));
            }
        }

        int maxScroll = Math.max(0, allLines.size() - visibleRows);
        int start = Math.clamp(scrollLines, 0, maxScroll);
        int end = Math.min(allLines.size(), start + visibleRows);

        int curY = y;
        for (int i = start; i < end; i++) {
            g.pose().pushMatrix();
            g.pose().translate(x, curY);
            g.pose().scale(scale, scale);
            g.text(font, allLines.get(i), 0, 0, defaultColor, false);
            g.pose().popMatrix();
            curY += lineStep;
        }

        if (maxScroll > 0) {
            int trackX = x + maxW - 3;
            int trackH = Math.max(12, visibleRows * lineStep - 2);
            g.fill(trackX, y, trackX + 2, y + trackH, 0x55292524);
            float ratio = (float) visibleRows / allLines.size();
            int thumbH = Math.max(10, Math.round(trackH * ratio));
            float scrollFrac = (float) start / maxScroll;
            int thumbY = y + Math.round((trackH - thumbH) * scrollFrac);
            g.fill(trackX, thumbY, trackX + 2, thumbY + thumbH, UiAnimator.withAlpha(accentColor, 0.90F));
        }
        return maxScroll;
    }

    public static void drawScaledText(
            GuiGraphicsExtractor g,
            Font font,
            String text,
            float x,
            float y,
            float scale,
            int color,
            boolean shadow
    ) {
        if (text == null || text.isEmpty()) {
            return;
        }
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        g.text(font, text, 0, 0, color, shadow);
        g.pose().popMatrix();
    }

    public static void drawCenteredScaledText(
            GuiGraphicsExtractor g,
            Font font,
            String text,
            float cx,
            float y,
            float scale,
            int color,
            boolean shadow
    ) {
        if (text == null || text.isEmpty()) {
            return;
        }
        float halfW = (font.width(text) * scale) * 0.5F;
        drawScaledText(g, font, text, cx - halfW, y, scale, color, shadow);
    }
}
