package com.wereworld.mixin;

import com.wereworld.nutrition.NutritionManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Permite al jugador seguir comiendo aunque la barra de hambre esté llena (50/50)
 * mientras su saturación no haya alcanzado el máximo (50/50).
 */
@Mixin(Player.class)
public abstract class PlayerCanEatMixin {

    @Inject(method = "canEat", at = @At("HEAD"), cancellable = true)
    private void wereworld$blockEatingDuringCorruptEssence(boolean canAlwaysEat, CallbackInfoReturnable<Boolean> cir) {
        Player self = (Player) (Object) this;
        if (com.wereworld.lycanthropy.CorruptEssenceManager.isActive(self)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "canEat", at = @At("RETURN"), cancellable = true)
    private void wereworld$allowEatingForSaturation(boolean canAlwaysEat, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) {
            return;
        }
        Player self = (Player) (Object) this;
        if (com.wereworld.lycanthropy.CorruptEssenceManager.isActive(self)) {
            return;
        }
        double sat = (self instanceof ServerPlayer sp)
                ? NutritionManager.getSaturation(sp)
                : NutritionManager.clientSaturation;
        if (sat < NutritionManager.MAX_SATURATION - 0.01) {
            cir.setReturnValue(true);
        }
    }
}
