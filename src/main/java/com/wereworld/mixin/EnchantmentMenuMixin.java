package com.wereworld.mixin;

import com.wereworld.WereWorld;
import com.wereworld.enchantment.EnchantRerollManager;
import com.wereworld.enchantment.EnchantmentMenuBridge;
import com.wereworld.item.EnchantedMineralItem;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedRandom;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentMenu.class)
public class EnchantmentMenuMixin implements EnchantmentMenuBridge {

    @Shadow
    @Final
    private Container enchantSlots;

    @Shadow
    @Final
    private DataSlot enchantmentSeed;

    @Shadow
    @Final
    private RandomSource random;

    @Unique
    @Override
    public void wereworld$applySeed(int seed) {
        this.enchantmentSeed.set(seed);
        ((EnchantmentMenu) (Object) this).slotsChanged(this.enchantSlots);
    }

    @Unique
    @Override
    public Container wereworld$getEnchantSlots() {
        return this.enchantSlots;
    }

    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void wereworld$allowEnchantedMineralQuickMove(Player player, int slotIndex, CallbackInfoReturnable<ItemStack> cir) {
        if (slotIndex < 2) return;
        EnchantmentMenu self = (EnchantmentMenu) (Object) this;
        Slot slot = self.slots.get(slotIndex);
        if (slot == null || !slot.hasItem()) return;
        ItemStack stack = slot.getItem();
        if (!(stack.getItem() instanceof EnchantedMineralItem)) return;

        Slot fuelSlot = self.slots.get(1);
        ItemStack fuelStack = fuelSlot.getItem();
        ItemStack copy = stack.copy();
        int max = Math.min(fuelSlot.getMaxStackSize(stack), stack.getMaxStackSize());
        if (fuelStack.isEmpty()) {
            int move = Math.min(stack.getCount(), max);
            fuelSlot.setByPlayer(stack.split(move));
            slot.setChanged();
            cir.setReturnValue(copy);
        } else if (ItemStack.isSameItemSameComponents(fuelStack, stack) && fuelStack.getCount() < max) {
            int move = Math.min(stack.getCount(), max - fuelStack.getCount());
            fuelStack.grow(move);
            stack.shrink(move);
            fuelSlot.setChanged();
            slot.setChanged();
            cir.setReturnValue(copy);
        }
    }

    @Inject(method = "getEnchantmentList", at = @At("RETURN"), cancellable = true)
    private void wereworld$boostModEnchantmentChance(
            RegistryAccess access,
            ItemStack itemStack,
            int slot,
            int enchantmentCost,
            CallbackInfoReturnable<List<EnchantmentInstance>> cir
    ) {
        List<EnchantmentInstance> current = cir.getReturnValue();
        if (current == null || current.isEmpty()) {
            return;
        }

        // Aplicar boost de nivel por Reroll de XP si existe para esta semilla
        int xpBoost = EnchantRerollManager.getSeedXpBoost(this.enchantmentSeed.get());
        if (xpBoost > 0) {
            List<EnchantmentInstance> boosted = new ArrayList<>(current.size());
            for (EnchantmentInstance inst : current) {
                int maxLvl = inst.enchantment().value().getMaxLevel();
                int newLvl = Math.min(maxLvl, inst.level() + xpBoost);
                boosted.add(new EnchantmentInstance(inst.enchantment(), newLvl));
            }
            current = boosted;
            cir.setReturnValue(current);
        }

        if (!(this.enchantSlots.getItem(1).getItem() instanceof EnchantedMineralItem)) {
            return;
        }

        boolean alreadyHasModEnchant = current.stream().anyMatch(inst ->
                inst.enchantment().unwrapKey()
                        .map(k -> WereWorld.MODID.equals(k.identifier().getNamespace()))
                        .orElse(false));
        if (alreadyHasModEnchant) {
            return;
        }

        if (this.random.nextFloat() < 0.20F) {
            Optional<HolderSet.Named<Enchantment>> tag = access.lookupOrThrow(Registries.ENCHANTMENT)
                    .get(EnchantmentTags.IN_ENCHANTING_TABLE);
            if (tag.isEmpty()) {
                return;
            }
            List<EnchantmentInstance> modAvailable = EnchantmentHelper
                    .getAvailableEnchantmentResults(enchantmentCost, itemStack, tag.get().stream())
                    .stream()
                    .filter(inst -> inst.enchantment().unwrapKey()
                            .map(k -> WereWorld.MODID.equals(k.identifier().getNamespace()))
                            .orElse(false))
                    .toList();
            if (modAvailable.isEmpty()) {
                return;
            }
            Optional<EnchantmentInstance> picked = WeightedRandom.getRandomItem(
                    this.random, modAvailable, EnchantmentInstance::weight);
            if (picked.isPresent()) {
                List<EnchantmentInstance> updated = new ArrayList<>(current);
                updated.set(0, picked.get());
                cir.setReturnValue(updated);
            }
        }
    }
}
