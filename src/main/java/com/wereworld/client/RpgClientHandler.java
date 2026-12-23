package com.wereworld.client;

import java.lang.reflect.Field;

import com.wereworld.WereWorld;
import com.wereworld.client.gui.CreativeStatsScreen;
import com.wereworld.event.DeepWoundsAndCerberusHandler;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.SmithingScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

/**
 * Hooks de cliente sobre pantallas vanilla:
 * 1. Parchea el slot de adición en {@link SmithingScreen} para soportar recetas de Heridas Profundas.
 * 2. Añade el botón de acceso al editor de estadísticas RPG en {@link CreativeModeInventoryScreen}.
 *
 * Nota técnica (v3.1.0): la interfaz legacy acoplada a {@code InventoryScreen} y el overlay vacío de
 * {@code RenderGuiEvent.Post} fueron eliminados al ser sustituidos por {@code WereWorldInventoryScreen}
 * y {@code WereWorldHudOverlays} sobre Unlimited API.
 */
@EventBusSubscriber(modid = WereWorld.MODID, value = Dist.CLIENT)
public class RpgClientHandler {

    private static Field leftPosField;
    private static Field topPosField;

    static {
        try {
            leftPosField = AbstractContainerScreen.class.getDeclaredField("leftPos");
            leftPosField.setAccessible(true);
            topPosField = AbstractContainerScreen.class.getDeclaredField("topPos");
            topPosField.setAccessible(true);
        } catch (Exception ignored) {}
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof SmithingScreen smithingScreen) {
            DeepWoundsAndCerberusHandler.patchSmithingAdditionSlot(smithingScreen.getMenu());
            return;
        }
        if (event.getScreen() instanceof CreativeModeInventoryScreen creativeInv) {
            Minecraft mcCheck = Minecraft.getInstance();
            if (mcCheck.player != null && mcCheck.player.isCreative()) {
                int cLeft = (creativeInv.width - 195) / 2;
                int cTop = (creativeInv.height - 136) / 2;
                if (leftPosField != null && topPosField != null) {
                    try {
                        cLeft = leftPosField.getInt(creativeInv);
                        cTop = topPosField.getInt(creativeInv);
                    } catch (Exception ignored) {}
                }
                Button creativeBtn = Button.builder(Component.translatable("gui.wereworld.creative_stats_button"), b -> {
                            Minecraft mc = Minecraft.getInstance();
                            if (mc != null && mc.gui != null && mc.player != null && mc.player.isCreative()) {
                                mc.gui.setScreen(new CreativeStatsScreen(creativeInv));
                            }
                        })
                        .bounds(Math.max(4, cLeft - 58), cTop + 4, 54, 16)
                        .build();
                event.addListener(creativeBtn);
            }
        }
    }
}
