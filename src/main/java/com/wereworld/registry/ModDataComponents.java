package com.wereworld.registry;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wereworld.WereWorld;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, WereWorld.MODID);

    public record AccessoryData(boolean pureWolfite, List<String> sockets) {
        public static final AccessoryData EMPTY = new AccessoryData(false, List.of());

        public static final Codec<AccessoryData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.BOOL.fieldOf("pure_wolfite").forGetter(AccessoryData::pureWolfite),
                Codec.STRING.listOf().fieldOf("sockets").forGetter(AccessoryData::sockets)
        ).apply(inst, AccessoryData::new));

        public static final StreamCodec<ByteBuf, AccessoryData> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, AccessoryData::pureWolfite,
                ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), AccessoryData::sockets,
                AccessoryData::new
        );

        public AccessoryData withPureWolfite() {
            return new AccessoryData(true, this.sockets);
        }

        public AccessoryData withAddedSocket(String mineralId) {
            List<String> next = new ArrayList<>(this.sockets);
            if (next.size() < 5) {
                next.add(mineralId);
            }
            return new AccessoryData(this.pureWolfite, List.copyOf(next));
        }
    }

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<AccessoryData>> ACCESSORY_DATA =
            DATA_COMPONENTS.registerComponentType("accessory_data", builder -> builder
                    .persistent(AccessoryData.CODEC)
                    .networkSynchronized(AccessoryData.STREAM_CODEC));

    public static void register(IEventBus eventBus) {
        DATA_COMPONENTS.register(eventBus);
    }
}
