package com.wereworld.client;

import com.wereworld.WereWorld;
import com.wereworld.client.gui.GothicUiHelper;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/**
 * Feedback visual ligero para Esencia Corrupta (Sandevistan 1:6):
 * - Marco perimetral cian/carmesí mientras la aceleración está activa.
 * - Badge indicador en la zona superior y ajuste sutil de FOV.
 */
@EventBusSubscriber(modid = WereWorld.MODID, value = Dist.CLIENT)
public class CorruptEssenceClientHandler {

    @SubscribeEvent
    public static void onComputeFov(ViewportEvent.ComputeFov event) {
        if (ClientCorruptEssenceData.active) {
            event.setFOV(event.getFOV() * 1.08F);
        }
    }

    @SubscribeEvent
    public static void onRenderOverlay(RenderGuiEvent.Post event) {
        if (!ClientCorruptEssenceData.active) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gui.hud.isHidden()) return;

        int w = mc.getWindow().getGuiScaledWidth();
        int h = mc.getWindow().getGuiScaledHeight();
        GuiGraphicsExtractor g = event.getGuiGraphics();
        Font font = mc.font;

        // Marco sutil cian Sandevistan alrededor de la pantalla
        int edgeCol = 0x2A22D3EE;
        g.fill(0, 0, w, 6, edgeCol);
        g.fill(0, h - 6, w, h, edgeCol);
        g.fill(0, 6, 6, h - 6, edgeCol);
        g.fill(w - 6, 6, w, h - 6, edgeCol);

        String label = Component.translatable("hud.wereworld.corrupt_essence").getString();
        int bw = font.width(label) + 14;
        int bx = (w - bw) / 2;
        int by = ClientRpgStatsData.hasNyxarEntrance ? 42 : 36;
        GothicUiHelper.drawGothicBadge(g, bx, by, bw, 13, 0xFF22D3EE, 225);
        g.text(font, label, bx + 7, by + 3, 0xFFE0F2FE, true);
    }
}
