package com.wereworld.client;

import com.wereworld.WereWorld;
import com.wereworld.client.gui.BreadOvenScreen;
import com.wereworld.client.gui.CodexCanvasRenderer;
import com.wereworld.client.gui.FoundryScreen;
import com.wereworld.client.gui.GothicUiHelper;
import com.wereworld.network.CollectContainerXpPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import net.minecraft.client.gui.screens.inventory.HopperScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

import java.util.Locale;

/**
 * Panel lateral construido sobre Unlimited API ({@link GothicUiHelper}) para
 * Hornos vanilla,
 * Fundidora, Horno de Pan y Tolvas: muestra la XP acumulada y permite
 * recolectarla con un clic
 * sin extraer el ítem cocinado.
 */
@EventBusSubscriber(modid = WereWorld.MODID, value = Dist.CLIENT)
public final class ContainerXpClientHandler {

    public static final int PANEL_W = 94;
    public static final int PANEL_H = 74;

    private static int activeContainerId = -1;
    private static float activeStoredXp = 0.0F;
    private static boolean activeHasSource = false;

    private static Button collectBtn = null;

    private ContainerXpClientHandler() {
    }

    public static void updateXp(int containerId, float storedXp, boolean hasLinkedSource) {
        activeContainerId = containerId;
        activeStoredXp = Math.max(0.0F, storedXp);
        activeHasSource = hasLinkedSource;
    }

    private static boolean isTargetScreen(Screen screen) {
        return screen instanceof AbstractFurnaceScreen<?>
                || screen instanceof HopperScreen
                || screen instanceof FoundryScreen
                || screen instanceof BreadOvenScreen;
    }

    public static int[] getPanelBounds(AbstractContainerScreen<?> screen) {
        int panelX = Math.min(screen.width - PANEL_W - 4, screen.getLeftPos() + screen.getImageWidth() + 6);
        int panelY = Math.max(6, Math.min(screen.height - PANEL_H - 6, screen.getTopPos() + 8));
        return new int[] { panelX, panelY };
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        collectBtn = null;
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen) || !isTargetScreen(screen)) {
            return;
        }
        int[] pos = getPanelBounds(screen);
        int menuId = screen.getMenu().containerId;

        collectBtn = Button.builder(Component.translatable("gui.wereworld.collect_xp"), b -> sendCollect(menuId))
                .bounds(pos[0] + 7, pos[1] + 50, PANEL_W - 14, 17)
                .build();
        collectBtn.active = (activeContainerId == menuId && activeStoredXp >= 0.01F);
        event.addListener(collectBtn);
    }

    @SubscribeEvent
    public static void onScreenRenderPre(ScreenEvent.Render.Pre event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen) || !isTargetScreen(screen)) {
            return;
        }
        int menuId = screen.getMenu().containerId;
        boolean matches = (activeContainerId == menuId);
        float xp = matches ? activeStoredXp : 0.0F;
        boolean hasSource = matches && activeHasSource;

        if (collectBtn != null) {
            collectBtn.active = hasSource && xp >= 0.01F;
        }

        GuiGraphicsExtractor g = event.getGuiGraphics();
        var font = Minecraft.getInstance().font;
        int[] pos = getPanelBounds(screen);
        int px = pos[0];
        int py = pos[1];
        int accent = (hasSource && xp >= 0.01F) ? 0xFF22C55E : 0xFF64748B;

        GothicUiHelper.drawGothicWindow(g, px, py, PANEL_W, PANEL_H, accent);
        GothicUiHelper.drawDiamondPip(g, px + 10.0F, py + 11.0F, 2.4F, accent, 0xFFF3ECE4);

        String titleTxt = Component.translatable("gui.wereworld.xp_panel_title").getString();
        CodexCanvasRenderer.drawScaledText(g, font, titleTxt, px + 16.0F, py + 8.0F, 0.78F, 0xFF86EFAC, true);

        if (!hasSource) {
            String noSrc = Component.translatable("gui.wereworld.xp_no_source").getString();
            CodexCanvasRenderer.drawCenteredScaledText(g, font, noSrc, px + PANEL_W * 0.5F, py + 24.0F, 0.70F,
                    0xFF94A3B8, false);
            GothicUiHelper.drawSlantedMeter(g, px + 8.0F, py + 37.0F, PANEL_W - 16.0F, 7.0F, 2.0F, 0.0F, 0.0F,
                    0xFF22C55E, 0xDD0A0C12, 0xFF475569);
            return;
        }

        String xpVal = String.format(Locale.ROOT, "%.1f XP", xp);
        CodexCanvasRenderer.drawCenteredScaledText(g, font, xpVal, px + PANEL_W * 0.5F, py + 23.0F, 0.90F,
                xp >= 0.01F ? 0xFFFDE047 : 0xFFCBD5E1, true);

        // Barra logarítmica suave para que tanto 1 XP como 500+ XP se lean con claridad
        float ratio = xp <= 0.0F ? 0.0F : Math.clamp((float) (Math.log10(1.0 + xp) / Math.log10(201.0)), 0.05F, 1.0F);
        GothicUiHelper.drawSlantedMeter(g, px + 8.0F, py + 37.0F, PANEL_W - 16.0F, 7.0F, 2.0F, ratio, ratio,
                0xFF22C55E, 0xDD0A0C12, 0xFF166534);
    }

    private static void sendCollect(int containerId) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getConnection() != null) {
            mc.getConnection().send(new ServerboundCustomPayloadPacket(new CollectContainerXpPayload(containerId)));
        }
    }
}
