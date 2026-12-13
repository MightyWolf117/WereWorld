package com.wereworld.mixin;

import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Desbloquea los límites artificiales de atributos vanilla (como 1024 en Vida/Suerte, 2048 en Ataque y 30 en Armadura).
 */
@Mixin(RangedAttribute.class)
public class RangedAttributeMixin {

    @Shadow
    @Final
    @Mutable
    private double maxValue;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void wereworld$unlockAttributeCaps(String descriptionId, double defaultValue, double minValue, double maxValue, CallbackInfo ci) {
        if (this.maxValue >= 30.0D && this.maxValue <= 2048.0D) {
            this.maxValue = 1_000_000.0D;
        }
    }
}
