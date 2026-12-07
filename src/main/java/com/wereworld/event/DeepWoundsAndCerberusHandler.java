package com.wereworld.event;

import com.wereworld.WereWorld;
import com.wereworld.entity.CerberusBossEntity;
import com.wereworld.network.StatusAlertPayload;
import com.wereworld.registry.ModMobEffects;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;

@EventBusSubscriber(modid = WereWorld.MODID)
public class DeepWoundsAndCerberusHandler {

    public static final String TAG_DEEP_WOUNDS = "wereworld_deep_wounds";

    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    public static boolean hasDeepWounds(ItemStack stack) {
        if (stack.isEmpty()) return false;
        CustomData cd = stack.get(DataComponents.CUSTOM_DATA);
        return cd != null && cd.copyTag().getBooleanOr(TAG_DEEP_WOUNDS, false);
    }

    public static void applyDeepWounds(ItemStack stack) {
        if (stack.isEmpty()) return;
        var tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        tag.putBoolean(TAG_DEEP_WOUNDS, true);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    @SubscribeEvent
    public static void onLivingDamagePost(LivingDamageEvent.Post event) {
        if (event.getEntity().level().isClientSide()) return;

        // 1. Robo de vida acumulado de Cerbero (sin límite)
        if (event.getSource().getEntity() instanceof CerberusBossEntity cerb && cerb.isAlive()) {
            float ls = cerb.getLifestealPct();
            if (ls > 0.0F && event.getInflictedDamage() > 0.0F) {
                cerb.heal(event.getInflictedDamage() * ls);
            }
        }

        // 2. Heridas Profundas: usa la stat RPG total (armadura + comidas) o las piezas en mobs
        if (event.getSource().getEntity() instanceof LivingEntity attacker && attacker != event.getEntity() && attacker.isAlive()) {
            double totalDwPct = 0.0;
            if (event.getEntity() instanceof ServerPlayer spVictim) {
                totalDwPct = com.wereworld.rpg.RpgStatsManager.getProfile(spVictim).finalDeepWoundsPct;
            } else {
                int pieces = 0;
                for (EquipmentSlot slot : ARMOR_SLOTS) {
                    if (hasDeepWounds(event.getEntity().getItemBySlot(slot))) {
                        pieces++;
                    }
                }
                totalDwPct = Math.min(4, pieces) * 8.0;
            }
            if (totalDwPct > 0.0) {
                int amp = Math.max(0, Math.min(10, (int) Math.round(totalDwPct / 8.0) - 1));
                attacker.getPersistentData().putDouble("wereworld_dw_pct", Math.min(90.0, totalDwPct));
                attacker.addEffect(new MobEffectInstance(ModMobEffects.DEEP_WOUNDS, 200, amp, false, true, true));
                if (attacker instanceof ServerPlayer sp) {
                    StatusAlertPayload.send(sp, "deep_wounds",
                            "🌵 Heridas Profundas (-" + Math.round(totalDwPct) + "% Curación)", 0x16A34A, 2200);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLivingHeal(LivingHealEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        MobEffectInstance eff = event.getEntity().getEffect(ModMobEffects.DEEP_WOUNDS);
        if (eff != null) {
            double pct = event.getEntity().getPersistentData().getDoubleOr("wereworld_dw_pct", (eff.getAmplifier() + 1) * 8.0);
            float mult = Math.max(0.0F, 1.0F - (float) (pct / 100.0));
            event.setAmount(event.getAmount() * mult);
        }
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (hasDeepWounds(event.getItemStack())) {
            event.getToolTip().add(Component.translatable("tooltip.wereworld.deep_wounds")
                    .withStyle(ChatFormatting.DARK_GREEN));
        }
    }

    @SubscribeEvent
    public static void onContainerOpen(PlayerContainerEvent.Open event) {
        if (event.getContainer() instanceof net.minecraft.world.inventory.SmithingMenu menu) {
            patchSmithingAdditionSlot(menu);
        }
    }

    public static void patchSmithingAdditionSlot(net.minecraft.world.inventory.SmithingMenu menu) {
        if (menu.slots.size() <= 2) return;
        net.minecraft.world.inventory.Slot orig = menu.slots.get(2);
        if (orig instanceof CactusAwareSlot) return;
        var wrapped = new CactusAwareSlot(orig);
        wrapped.index = orig.index;
        menu.slots.set(2, wrapped);
    }

    private static final class CactusAwareSlot extends net.minecraft.world.inventory.Slot {
        private final net.minecraft.world.inventory.Slot delegate;

        CactusAwareSlot(net.minecraft.world.inventory.Slot delegate) {
            super(delegate.container, delegate.getSlotIndex(), delegate.x, delegate.y);
            this.delegate = delegate;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return stack.is(Items.CACTUS) || delegate.mayPlace(stack);
        }

        @Override
        public void setChanged() {
            delegate.setChanged();
        }
    }
}
