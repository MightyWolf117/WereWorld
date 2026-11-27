package com.wereworld.event;

import com.wereworld.WereWorld;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Preserva las herramientas con durabilidad (como azadas al procesar arroz u otros alimentos
 * de WereWorld en la mesa de crafteo o en el inventario 2x2):
 * - En lugar de consumir y destruir la herramienta al 100% de durabilidad, descuenta 1 punto
 *   de durabilidad por crafteo y la mantiene en la cuadrícula (compatible con clic y Shift+clic,
 *   JEI y Libro de Crafteo Vanilla).
 * - Si la herramienta alcanza su durabilidad máxima, se rompe normalmente con su sonido.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class CraftingToolDurabilityHandler {

    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        ItemStack crafted = event.getCrafting();
        if (crafted.isEmpty() || crafted.isDamageableItem()) {
            // No intervenir en crafteos de herramientas/armaduras (ej. reparación en cuadrícula)
            return;
        }

        // Aplicar solo a recetas cuyo resultado pertenezca a WereWorld (ej. arroz y alimentos)
        var resultId = BuiltInRegistries.ITEM.getKey(crafted.getItem());
        if (resultId == null || !WereWorld.MODID.equals(resultId.getNamespace())) {
            return;
        }

        Player player = event.getEntity();
        Container craftMatrix = event.getInventory();
        int size = craftMatrix.getContainerSize();

        for (int i = 0; i < size; i++) {
            ItemStack ingredient = craftMatrix.getItem(i);
            if (!ingredient.isEmpty() && ingredient.isDamageableItem()) {
                int nextDamage = ingredient.getDamageValue() + 1;
                if (nextDamage < ingredient.getMaxDamage()) {
                    // Descontar 1 punto de durabilidad y compensar el removeItem(slot, 1) de ResultSlot.onTake
                    ingredient.setDamageValue(nextDamage);
                    ingredient.grow(1);
                } else {
                    // La herramienta se queda sin durabilidad y se rompe normalmente
                    if (!player.level().isClientSide()) {
                        player.level().playSound(null, player.blockPosition(), SoundEvents.ITEM_BREAK.value(),
                                SoundSource.PLAYERS, 0.8F, 0.9F + player.getRandom().nextFloat() * 0.2F);
                    }
                }
            }
        }
    }
}
