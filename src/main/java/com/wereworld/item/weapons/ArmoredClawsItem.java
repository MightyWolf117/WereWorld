package com.wereworld.item.weapons;

import net.minecraft.world.item.Item;

/**
 * Línea de armas de Garras Blindadas:
 * - Duplican el ataque en forma de licántropo.
 * - Aplican Sangrado al objetivo.
 * - Permiten encadenar golpes rápidos al mismo mob si no pasan más de 3s entre golpes.
 */
public class ArmoredClawsItem extends Item {

    public ArmoredClawsItem(Properties properties) {
        super(properties);
    }
}
