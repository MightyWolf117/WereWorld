package com.wereworld.network;

import com.wereworld.WereWorld;
import com.wereworld.nutrition.DietType;
import com.wereworld.nutrition.NutritionManager;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

public record SyncNutritionPayload(
        double hunger,
        double saturation,
        int animalCount,
        int plantCount,
        int mixedCount,
        int dietOrdinal,
        List<String> recentFoods
) implements CustomPacketPayload {

    public static final Type<SyncNutritionPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "sync_nutrition"));

    public static final StreamCodec<ByteBuf, SyncNutritionPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> p.write(buf),
            SyncNutritionPayload::read
    );

    public void write(ByteBuf buf) {
        buf.writeDouble(hunger);
        buf.writeDouble(saturation);
        buf.writeInt(animalCount);
        buf.writeInt(plantCount);
        buf.writeInt(mixedCount);
        buf.writeInt(dietOrdinal);
        buf.writeInt(recentFoods.size());
        for (String entry : recentFoods) {
            ByteBufCodecs.STRING_UTF8.encode(buf, entry);
        }
    }

    public static SyncNutritionPayload read(ByteBuf buf) {
        double hunger = buf.readDouble();
        double saturation = buf.readDouble();
        int animal = buf.readInt();
        int plant = buf.readInt();
        int mixed = buf.readInt();
        int diet = buf.readInt();
        int size = Math.min(16, Math.max(0, buf.readInt()));
        List<String> recent = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            recent.add(ByteBufCodecs.STRING_UTF8.decode(buf));
        }
        return new SyncNutritionPayload(hunger, saturation, animal, plant, mixed, diet, recent);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncNutritionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            NutritionManager.clientHunger = payload.hunger();
            NutritionManager.clientSaturation = payload.saturation();
            NutritionManager.clientAnimalCount = payload.animalCount();
            NutritionManager.clientPlantCount = payload.plantCount();
            NutritionManager.clientMixedCount = payload.mixedCount();
            DietType[] values = DietType.values();
            int ord = Math.clamp(payload.dietOrdinal(), 0, values.length - 1);
            NutritionManager.clientDietType = values[ord];
            NutritionManager.clientRecentFoods = payload.recentFoods();
        });
    }
}
