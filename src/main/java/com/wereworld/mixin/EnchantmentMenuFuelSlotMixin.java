package com.wereworld.mixin;

import com.wereworld.item.EnchantedMineralItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.world.inventory.EnchantmentMenu$3")
public class EnchantmentMenuFuelSlotMixin {

    @Inject(method = "mayPlace", at = @At("HEAD"), cancellable = true)
    private void wereworld$allowEnchantedMinerals(ItemStack itemStack, CallbackInfoReturnable<Boolean> cir) {
        if (itemStack.getItem() instanceof EnchantedMineralItem) {
            cir.setReturnValue(true);
        }
    }
}
