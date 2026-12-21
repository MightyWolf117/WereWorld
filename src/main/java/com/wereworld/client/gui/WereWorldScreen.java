package com.wereworld.client.gui;

import com.unlimited.client.ui.UnlimitedScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/**
 * Base común para las pantallas de WereWorld sobre {@link UnlimitedScreen}:
 * asegura que los paneles de Unlimited se rendericen nítidos sobre el fondo difuminado vanilla
 * y centraliza el retorno limpio a la pantalla padre.
 */
public abstract class WereWorldScreen extends UnlimitedScreen {

    protected final @Nullable Screen parent;

    protected WereWorldScreen(Identifier windowId, Component title, @Nullable Screen parent) {
        super(windowId, title);
        this.parent = parent;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        if (this.parent != null && this.minecraft != null && this.minecraft.gui != null) {
            this.minecraft.gui.setScreen(this.parent);
            return;
        }
        super.onClose();
    }
}
