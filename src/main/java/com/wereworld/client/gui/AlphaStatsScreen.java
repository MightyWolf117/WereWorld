package com.wereworld.client.gui;

import com.unlimited.client.ui.UiRect;
import com.unlimited.client.ui.UiShapes;
import com.wereworld.WereWorld;
import com.wereworld.client.ClientLycanthropyData;
import com.wereworld.menu.LycanthropeMenu;
import com.wereworld.registry.ModItems;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Ventana dedicada para mejorar las 5 Estadísticas Especiales del Licántropo Alfa
 * (costo: 1 Punto de Evolución o 1 Corazón de Cerbero por mejora).
 */
public class AlphaStatsScreen extends WereWorldScreen {

    private static final int WIN_W = 328;
    private static final int WIN_H = 236;
    private final LycanthropeMenu menu;
    private int px;
    private int py;
    private final Button[] upgradeBtns = new Button[5];

    public AlphaStatsScreen(LycanthropeMenu menu, @Nullable Screen parent) {
        super(Identifier.fromNamespaceAndPath(WereWorld.MODID, "alpha_stats_screen"),
                Component.literal("Habilidades de Alfa"), parent);
        this.menu = menu;
    }

    @Override
    public void onWindowInit() {
        this.px = (this.width - WIN_W) / 2;
        this.py = (this.height - WIN_H) / 2;
        this.addPanel(new GothicUiHelper.ChamferedRpgPanel(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "alpha_stats_panel"),
                UiRect.of(px, py, WIN_W, WIN_H), null, GothicUiHelper.LYCAN_ALPHA_ACCENT, 8.0F));
    }

    @Override
    protected void init() {
        super.init();
        int[] rowYs = {py + 62, py + 88, py + 114, py + 140, py + 166};
        for (int i = 0; i < 5; i++) {
            final int btnId = 4 + i;
            this.upgradeBtns[i] = this.addRenderableWidget(
                    Button.builder(Component.literal("+1"), b -> clickBtn(btnId))
                            .bounds(px + WIN_W - 50, rowYs[i], 36, 18).build());
        }
        this.addRenderableWidget(Button.builder(Component.literal("Volver"), b -> this.onClose())
                .bounds(px + 94, py + 206, 140, 18).build());
        refreshButtons();
    }

    private void clickBtn(int id) {
        if (this.minecraft != null && this.minecraft.gameMode != null && this.menu != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
        }
    }

    private int countCerberusHearts() {
        if (this.minecraft == null || this.minecraft.player == null) return 0;
        int total = 0;
        var item = ModItems.CERBERUS_HEART.get();
        var inv = this.minecraft.player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack st = inv.getItem(i);
            if (!st.isEmpty() && st.is(item)) total += st.getCount();
        }
        return total;
    }

    private void refreshButtons() {
        boolean creative = this.minecraft != null && this.minecraft.player != null && this.minecraft.player.isCreative();
        int evoPts = this.menu != null ? this.menu.getEvolutionPoints() : ClientLycanthropyData.evolutionPoints;
        int hearts = countCerberusHearts();
        boolean canAfford = creative || evoPts >= 1 || hearts >= 1;
        for (int i = 0; i < 5; i++) {
            int val = this.menu != null ? this.menu.getAlphaStat(i) : 0;
            if (this.upgradeBtns[i] != null) {
                this.upgradeBtns[i].active = val < 20 && canAfford;
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        refreshButtons();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);

        g.centeredText(this.font, Component.literal("§6§lEstadísticas Especiales del Alfa"), px + WIN_W / 2, py + 10, 0xFFFBBF24);

        int evoPts = this.menu != null ? this.menu.getEvolutionPoints() : ClientLycanthropyData.evolutionPoints;
        int hearts = countCerberusHearts();
        UiShapes.fillChamferedPanel(g, px + 14, py + 28, WIN_W - 28, 26, 3.0F, 0xEE18121E, 0xF50B080F, 0xFFD97706);
        g.centeredText(this.font, "Costo: §e1 Punto de Evolución §7o §c1 Corazón de Cerbero", px + WIN_W / 2, py + 32, 0xFFE2E8F0);
        g.centeredText(this.font, "Disponibles: §6" + evoPts + " Evol. §7| §c" + hearts + " Corazones", px + WIN_W / 2, py + 43, 0xFFE2E8F0);

        String[] names = {
                "Vida (+1 HP máx.)",
                "Defensa (+1 Armadura)",
                "Velocidad (+0.5 Lobo)",
                "Salto (+0.5 Lobo)",
                "Ataque (+1 Daño)"
        };
        int[] rowYs = {py + 62, py + 88, py + 114, py + 140, py + 166};
        for (int i = 0; i < 5; i++) {
            int val = this.menu != null ? this.menu.getAlphaStat(i) : 0;
            int ry = rowYs[i];
            UiShapes.fillChamferedPanel(g, px + 14, ry, WIN_W - 70, 18, 3.0F, 0xEE14101A, 0xF509070D, 0xFF78716C);
            g.text(this.font, names[i], px + 22, ry + 5, 0xFFF5ECE6, true);
            String valStr = val + "/20";
            g.text(this.font, valStr, px + 168 - this.font.width(valStr), ry + 5, 0xFFFBBF24, true);
            float ratio = Math.clamp(val / 20.0F, 0.0F, 1.0F);
            GothicUiHelper.drawSlantedMeter(g, px + 174, ry + 5, 86, 8, 2.0F, ratio, ratio, 0xFFDC2626, 0xDD0A070D, 0xFF575055);
        }

        g.centeredText(this.font, "§7Velocidad y salto aplican únicamente en forma de Lobo/Alfa.", px + WIN_W / 2, py + 190, 0xFF94A3B8);
    }
}
