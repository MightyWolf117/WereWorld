package com.wereworld.client.gui;

import com.unlimited.client.ui.UiRect;
import com.wereworld.WereWorld;
import com.wereworld.client.ClientCorruptionData;
import com.wereworld.client.ClientFactionData;
import com.wereworld.faction.FactionType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * Pantalla RPG de Facciones de WereWorld 3.0 sobre UnlimitedScreen.
 */
public class FactionScreen extends WereWorldScreen {

    private static final int WIN_W = 368;
    private static final int WIN_H = 252;

    private Button lunarPassiveToggleBtn;

    public FactionScreen(Screen parent) {
        super(Identifier.fromNamespaceAndPath(WereWorld.MODID, "faction"),
                Component.translatable("gui.wereworld.faction.title"), parent);
    }

    @Override
    public void onWindowInit() {
        int px = (this.width / 2) - (WIN_W / 2);
        int py = (this.height / 2) - (WIN_H / 2);
        FactionType cur = ClientFactionData.getFaction();
        this.addPanel(new GothicUiHelper.ChamferedRpgPanel(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "faction_main"),
                UiRect.of(px, py, WIN_W, WIN_H), null, cur.colorRgb, 7.0F));
    }

    @Override
    protected void init() {
        super.init();
        int cx = this.width / 2;
        int cy = this.height / 2;
        int px = cx - (WIN_W / 2);
        int py = cy - (WIN_H / 2);

        this.addRenderableWidget(Button.builder(Component.translatable("faction.wereworld.hunters"), b -> sendCmd("wereworld faction join hunters"))
                .bounds(px + 12, py + 76, 112, 18).build());
        this.addRenderableWidget(Button.builder(Component.translatable("faction.wereworld.wild_werewolves"), b -> sendCmd("wereworld faction join wild_werewolves"))
                .bounds(px + 128, py + 76, 112, 18).build());
        this.addRenderableWidget(Button.builder(Component.translatable("faction.wereworld.true_werewolves"), b -> sendCmd("wereworld faction join true_werewolves"))
                .bounds(px + 244, py + 76, 112, 18).build());

        this.lunarPassiveToggleBtn = Button.builder(Component.translatable("gui.wereworld.lunar_passive.toggle_on"),
                        b -> sendCmd("wereworld faction passive toggle"))
                .bounds(px + 270, py + 199, 82, 16).build();
        this.addRenderableWidget(this.lunarPassiveToggleBtn);

        this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.faction.leave"), b -> sendCmd("wereworld faction leave"))
                .bounds(px + 12, py + 224, 78, 18).build());
        Button summonBtn = Button.builder(Component.translatable("gui.wereworld.faction.summon"), b -> sendCmd("wereworld faction summon"))
                .bounds(px + 94, py + 224, 96, 18).build();
        summonBtn.active = ClientFactionData.canSummon;
        this.addRenderableWidget(summonBtn);
        Button portalBtn = Button.builder(Component.translatable("gui.wereworld.faction.portal"), b -> sendCmd("wereworld faction portal"))
                .bounds(px + 194, py + 224, 86, 18).build();
        portalBtn.active = ClientFactionData.getFaction() != FactionType.NONE;
        this.addRenderableWidget(portalBtn);
        this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.close"), b -> this.onClose())
                .bounds(px + 284, py + 224, 72, 18).build());
    }

    private void sendCmd(String cmd) {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.getConnection() != null) {
            mc.getConnection().sendCommand(cmd);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int cx = this.width / 2;
        int cy = this.height / 2;
        int px = cx - (WIN_W / 2);
        int py = cy - (WIN_H / 2);

        FactionType cur = ClientFactionData.getFaction();
        if (this.lunarPassiveToggleBtn != null) {
            FactionType passiveFac = FactionType.byId(ClientCorruptionData.lunarPassiveFaction);
            boolean hasPassive = passiveFac != FactionType.NONE;
            this.lunarPassiveToggleBtn.active = hasPassive;
            this.lunarPassiveToggleBtn.setMessage(Component.translatable(
                    hasPassive && ClientCorruptionData.lunarPassiveEnabled
                            ? "gui.wereworld.lunar_passive.toggle_off"
                            : "gui.wereworld.lunar_passive.toggle_on"));
        }

        super.extractRenderState(g, mouseX, mouseY, partialTick);

        g.centeredText(this.font, this.title, cx, py + 8, 0xFFFDE047);

        // Estado actual
        Component facName = Component.translatable("faction.wereworld." + cur.id);
        g.centeredText(this.font, Component.translatable("gui.wereworld.faction.current", facName, ClientFactionData.rank),
                cx, py + 24, cur.colorRgb);
        g.centeredText(this.font, Component.translatable("gui.wereworld.faction.rep", ClientFactionData.reputation, 1000),
                cx, py + 36, 0xFFCBD5E1);
        GothicUiHelper.drawSlantedMeter(g, px + 30, py + 48, WIN_W - 60, 7, 2.5F,
                ClientFactionData.reputation / 1000.0F, 0.0F, cur.colorRgb, 0xCC0A0E16, 0xFF64748B);
        g.centeredText(this.font, String.format("Rep: Cazadores %d | Salvajes %d | Lobos %d",
                ClientFactionData.repHunters, ClientFactionData.repWild, ClientFactionData.repTrue),
                cx, py + 60, 0xFF94A3B8);

        // Tarjetas de resumen (Ventajas vs Restricciones)
        drawFactionSummary(g, px + 12, py + 100, 112, 92, 0xFF38BDF8,
                "Orden Cazadores", "+15% Daño Jefes", "+Veneno Plata", "-Prohíbe Bestia", "-Enemigo Lobos");
        drawFactionSummary(g, px + 128, py + 100, 112, 92, 0xFFE11D48,
                "Manada Salvaje", "+18% Atq / +Robo", "Aliado Salvajes", "+15% Cura/Kill", "-Todos Hostiles");
        drawFactionSummary(g, px + 244, py + 100, 112, 92, 0xFFF59E0B,
                "Nación Lobos", "+18% Vida/+14%Def", "-50% Precios", "-30% Daño Plata", "-Karma >= -20");

        // Barra exclusiva de Pasiva de Portal Lunar con toggle ON/OFF
        FactionType passiveFac = FactionType.byId(ClientCorruptionData.lunarPassiveFaction);
        boolean hasPassive = passiveFac != FactionType.NONE;
        boolean pEnabled = hasPassive && ClientCorruptionData.lunarPassiveEnabled;
        int pAccent = hasPassive ? passiveFac.colorRgb : 0xFF64748B;
        GothicUiHelper.drawGothicBadge(g, px + 12, py + 196, 344, 22, pAccent, 230);
        String pName = Component.translatable("gui.wereworld.lunar_passive." + passiveFac.id).getString();
        String pState = hasPassive
                ? Component.translatable(pEnabled ? "gui.wereworld.lunar_passive.state_on" : "gui.wereworld.lunar_passive.state_off").getString()
                : "";
        String pLine = Component.translatable("gui.wereworld.lunar_passive.label", pName).getString()
                + (pState.isEmpty() ? "" : " " + pState);
        int maxTextW = 248;
        int rawW = this.font.width(pLine);
        float pScale = rawW > maxTextW ? Math.max(0.62F, (float) maxTextW / rawW) : 0.88F;
        CodexCanvasRenderer.drawScaledText(g, this.font, pLine, px + 20.0F, py + 203.0F, pScale,
                pEnabled ? 0xFFE2E8F0 : 0xFF94A3B8, true);
    }

    private void drawFactionSummary(GuiGraphicsExtractor g, int x, int y, int w, int h, int accent,
                                    String title, String p1, String p2, String c1, String c2) {
        GothicUiHelper.drawGothicBadge(g, x, y, w, h, accent, 225);
        g.text(this.font, title, x + 6, y + 6, accent, true);
        g.text(this.font, p1, x + 6, y + 24, 0xFF86EFAC, false);
        g.text(this.font, p2, x + 6, y + 38, 0xFF86EFAC, false);
        g.text(this.font, c1, x + 6, y + 58, 0xFFFCA5A5, false);
        g.text(this.font, c2, x + 6, y + 72, 0xFFFCA5A5, false);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null && this.minecraft.gui != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }
}
