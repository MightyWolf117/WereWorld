package com.wereworld.registry;

import com.wereworld.WereWorld;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registro de eventos de sonido personalizados de WereWorld.
 */
public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, WereWorld.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> WEREWOLF_VIOLENT_GROWL =
            register("entity.werewolf.violent_growl");
    public static final DeferredHolder<SoundEvent, SoundEvent> WEREWOLF_VIOLENT_HOWL =
            register("entity.werewolf.violent_howl");
    public static final DeferredHolder<SoundEvent, SoundEvent> WEREWOLF_VIOLENT_HURT =
            register("entity.werewolf.violent_hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> WEREWOLF_VIOLENT_DEATH =
            register("entity.werewolf.violent_death");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, name)));
    }

    public static void register(IEventBus modEventBus) {
        SOUND_EVENTS.register(modEventBus);
    }
}
