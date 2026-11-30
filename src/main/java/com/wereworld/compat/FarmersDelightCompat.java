package com.wereworld.compat;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.fml.ModList;

import java.util.Optional;

/**
 * Puente de compatibilidad opcional con Farmer's Delight.
 * WereWorld es 100% autosuficiente sin este mod; si está cargado,
 * habilita integración de efectos (Nourishment / Comfort) y soporte nativo.
 */
public final class FarmersDelightCompat {

    public static final String MOD_ID = "farmersdelight";
    private static final Identifier NOURISHMENT_ID = Identifier.fromNamespaceAndPath(MOD_ID, "nourishment");
    private static final Identifier COMFORT_ID = Identifier.fromNamespaceAndPath(MOD_ID, "comfort");

    private FarmersDelightCompat() {}

    public static boolean isLoaded() {
        ModList list = ModList.get();
        return list.isLoaded(MOD_ID)
                || list.isLoaded("farmers_delight")
                || list.isLoaded("farmersdelightrefabricated");
    }

    public static boolean hasNourishment(LivingEntity entity) {
        return hasOptionalEffect(entity, NOURISHMENT_ID);
    }

    public static boolean hasComfort(LivingEntity entity) {
        return hasOptionalEffect(entity, COMFORT_ID);
    }

    private static boolean hasOptionalEffect(LivingEntity entity, Identifier effectId) {
        if (!isLoaded()) {
            return false;
        }
        Optional<Holder.Reference<MobEffect>> holder = BuiltInRegistries.MOB_EFFECT.get(effectId);
        return holder.isPresent() && entity.hasEffect(holder.get());
    }
}
