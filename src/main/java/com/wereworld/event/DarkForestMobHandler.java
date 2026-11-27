package com.wereworld.event;

import java.lang.reflect.Method;
import java.util.List;

import com.wereworld.WereWorld;
import com.wereworld.entity.AlphaWerewolfEntity;
import com.wereworld.entity.WerewolfEntity;
import com.wereworld.registry.ModBiomes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.animal.wolf.WolfVariant;
import net.minecraft.world.entity.animal.wolf.WolfVariants;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;

@EventBusSubscriber(modid = WereWorld.MODID)
public class DarkForestMobHandler {

    private static final List<ResourceKey<WolfVariant>> CLIMATIC_WOLF_VARIANTS = List.of(
            WolfVariants.PALE,
            WolfVariants.WOODS,
            WolfVariants.ASHEN,
            WolfVariants.BLACK,
            WolfVariants.CHESTNUT,
            WolfVariants.RUSTY,
            WolfVariants.SPOTTED,
            WolfVariants.STRIPED,
            WolfVariants.SNOWY
    );

    private static final Method SET_VARIANT_METHOD;
    static {
        Method m = null;
        try {
            for (Method method : Wolf.class.getDeclaredMethods()) {
                if (method.getName().equals("setVariant") && method.getParameterCount() == 1) {
                    m = method;
                    m.setAccessible(true);
                    break;
                }
            }
        } catch (Exception ignored) {}
        SET_VARIANT_METHOD = m;
    }

    @SubscribeEvent
    public static void onCheckSpawnPosition(MobSpawnEvent.PositionCheck event) {
        LevelAccessor level = event.getLevel();
        BlockPos pos = BlockPos.containing(event.getX(), event.getY(), event.getZ());
        if (level.getBiome(pos).is(ModBiomes.DARK_PINE_FOREST)) {
            Entity entity = event.getEntity();
            if (entity instanceof Enemy && !(entity instanceof WerewolfEntity) && !(entity instanceof AlphaWerewolfEntity)) {
                denySpawn(event);
            }
        }
    }

    private static void denySpawn(MobSpawnEvent.PositionCheck event) {
        try {
            Class<?> enumClass = event.getResult().getClass();
            for (Object constant : enumClass.getEnumConstants()) {
                String str = constant.toString();
                if ("FAIL".equals(str) || "DENY".equals(str) || "DISALLOW".equals(str)) {
                    Method m = event.getClass().getMethod("setResult", enumClass);
                    m.invoke(event, constant);
                    break;
                }
            }
        } catch (Exception ignored) {}
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;

        Entity entity = event.getEntity();
        BlockPos pos = entity.blockPosition();

        if (event.getLevel().getBiome(pos).is(ModBiomes.DARK_PINE_FOREST)) {
            // Cancelar cualquier otro mob hostil que no sea licántropo
            if (entity instanceof Enemy && !(entity instanceof WerewolfEntity) && !(entity instanceof AlphaWerewolfEntity)) {
                event.setCanceled(true);
                return;
            }

            // Asignar variante climática aleatoria a lobos
            if (entity instanceof Wolf wolf) {
                applyRandomWolfVariant(wolf, event.getLevel());
            }
        }
    }

    private static void applyRandomWolfVariant(Wolf wolf, LevelAccessor level) {
        if (SET_VARIANT_METHOD == null) return;
        try {
            var registry = level.registryAccess().lookupOrThrow(Registries.WOLF_VARIANT);
            ResourceKey<WolfVariant> randomKey = CLIMATIC_WOLF_VARIANTS.get(wolf.getRandom().nextInt(CLIMATIC_WOLF_VARIANTS.size()));
            registry.get(randomKey).ifPresent(holder -> {
                try {
                    SET_VARIANT_METHOD.invoke(wolf, holder);
                } catch (Exception ignored) {}
            });
        } catch (Exception ignored) {}
    }
}
