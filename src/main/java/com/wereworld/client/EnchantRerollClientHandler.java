package com.wereworld.client;

import com.wereworld.WereWorld;
import com.wereworld.enchantment.EnchantRerollManager;
import com.wereworld.network.RerollEnchantmentPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(modid = WereWorld.MODID, value = Dist.CLIENT)
public class EnchantRerollClientHandler {

    private static Button guaranteedBtn;

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof EnchantmentScreen screen)) return;
        int panelX = Math.max(4, (screen.width - 176) / 2 - 110);
        int panelY = (screen.height - 166) / 2 + 6;

        event.addListener(Button.builder(Component.translatable("gui.wereworld.reroll_xp"), b -> sendMode(0))
                .bounds(panelX + 4, panelY + 18, 96, 18).build());

        event.addListener(Button.builder(Component.translatable("gui.wereworld.reroll_mineral"), b -> sendMode(1))
                .bounds(panelX + 4, panelY + 40, 96, 18).build());

        guaranteedBtn = Button.builder(Component.translatable("gui.wereworld.reroll_guaranteed"), b -> sendMode(2))
                .bounds(panelX + 4, panelY + 114, 96, 18).build();
        guaranteedBtn.active = isGuaranteedReady();
        event.addListener(guaranteedBtn);
    }

    @SubscribeEvent
    public static void onScreenRenderPre(ScreenEvent.Render.Pre event) {
        if (!(event.getScreen() instanceof EnchantmentScreen screen)) return;
        if (guaranteedBtn != null) {
            guaranteedBtn.active = isGuaranteedReady();
        }

        GuiGraphicsExtractor g = event.getGuiGraphics();
        var font = Minecraft.getInstance().font;
        int panelX = Math.max(4, (screen.width - 176) / 2 - 110);
        int panelY = (screen.height - 166) / 2 + 6;
        int panelW = 104;
        int panelH = 138;

        com.wereworld.client.gui.GothicUiHelper.drawGothicWindow(g, panelX, panelY, panelW, panelH, 0xFFA855F7);
        g.text(font, Component.translatable("gui.wereworld.reroll_title"), panelX + 5, panelY + 5, 0xFFE9D5FF, true);

        // Barra Garantizado XP (0..100)
        int xp = ClientEnchantRerollData.xpRerolls;
        float xpRatio = Math.clamp(xp / (float) EnchantRerollManager.XP_GUARANTEED_TARGET, 0.0F, 1.0F);
        g.text(font, "XP: " + xp + "/" + EnchantRerollManager.XP_GUARANTEED_TARGET, panelX + 5, panelY + 64, 0xFF86EFAC, true);
        drawBar(g, panelX + 5, panelY + 75, panelW - 10, 6, xpRatio, 0xFF22C55E);

        // Barra Garantizado Mineral (0..1000)
        int min = ClientEnchantRerollData.mineralRerolls;
        float minRatio = Math.clamp(min / (float) EnchantRerollManager.MINERAL_GUARANTEED_TARGET, 0.0F, 1.0F);
        g.text(font, "Min: " + min + "/" + EnchantRerollManager.MINERAL_GUARANTEED_TARGET, panelX + 5, panelY + 86, 0xFF7DD3FC, true);
        drawBar(g, panelX + 5, panelY + 97, panelW - 10, 6, minRatio, 0xFF38BDF8);

        if (ClientEnchantRerollData.xpBoost > 0) {
            g.text(font, "§e+" + ClientEnchantRerollData.xpBoost + " Nv.", panelX + 68, panelY + 5, 0xFFFACC15, true);
        }
    }

    private static void drawBar(GuiGraphicsExtractor g, int x, int y, int w, int h, float ratio, int fillCol) {
        com.wereworld.client.gui.GothicUiHelper.drawGothicProgressBar(g, x, y, w, h, ratio, fillCol, 0xFF64748B);
    }

    private static boolean isGuaranteedReady() {
        return ClientEnchantRerollData.xpRerolls >= EnchantRerollManager.XP_GUARANTEED_TARGET
                || ClientEnchantRerollData.mineralRerolls >= EnchantRerollManager.MINERAL_GUARANTEED_TARGET;
    }

    private static void sendMode(int mode) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getConnection() != null) {
            mc.getConnection().send(new ServerboundCustomPayloadPacket(new RerollEnchantmentPayload(mode)));
        }
    }
}
