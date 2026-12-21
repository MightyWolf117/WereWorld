package com.wereworld.client.gui;

import net.minecraft.client.Minecraft;

/**
 * Abre el Códice / Bestiario 3D oficial de WereWorld en lugar del antiguo libro vanilla estático.
 */
public final class GuideBookScreenOpener {

    private GuideBookScreenOpener() {
    }

    public static void openGuideBook() {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.gui != null) {
            mc.gui.setScreen(new WereWorldCodexScreen());
        }
    }
}
