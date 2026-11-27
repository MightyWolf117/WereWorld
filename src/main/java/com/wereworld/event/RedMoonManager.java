package com.wereworld.event;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wereworld.WereWorld;
import com.wereworld.entity.AlphaWerewolfEntity;
import com.wereworld.entity.NyxarBossEntity;
import com.wereworld.entity.WerewolfEntity;
import com.wereworld.network.SyncRedMoonPayload;
import com.wereworld.registry.ModEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Gestor del evento aleatorio "Luna Roja" (Red Moon):
 * - Ocurre aleatoriamente cada 10 a 15 noches en el Overworld.
 * - Dura un ciclo completo de día y noche (24,000 ticks), manteniendo la noche activa.
 * - Aumenta x3 la aparición de licántropos salvajes y x2 sus estadísticas.
 * - Aumenta x2 la aparición de los demás mobs hostiles.
 * - Aplica botín equivalente a +3 de Saqueo (acumulable con Saqueo del arma).
 * - Los jugadores reciben el doble de daño de todas las fuentes.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class RedMoonManager {

    public static final int RED_MOON_DURATION_TICKS = 24000;
    private static final Identifier RED_MOON_BUFF_ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "red_moon_buff");

    public static class RedMoonSavedData extends SavedData {
        public static final Codec<RedMoonSavedData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.BOOL.fieldOf("active").forGetter(d -> d.active),
                Codec.INT.fieldOf("remaining_ticks").forGetter(d -> d.remainingTicks),
                Codec.INT.fieldOf("nights_until_next").forGetter(d -> d.nightsUntilNext),
                Codec.LONG.fieldOf("last_night_day").forGetter(d -> d.lastNightDay)
        ).apply(instance, RedMoonSavedData::new));

        public static final SavedDataType<RedMoonSavedData> TYPE = new SavedDataType<>(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "red_moon_data"),
                RedMoonSavedData::new,
                CODEC
        );

        public boolean active = false;
        public int remainingTicks = 0;
        public int nightsUntilNext = 12;
        public long lastNightDay = -1L;

        public RedMoonSavedData() {}

        public RedMoonSavedData(boolean active, int remainingTicks, int nightsUntilNext, long lastNightDay) {
            this.active = active;
            this.remainingTicks = remainingTicks;
            this.nightsUntilNext = nightsUntilNext;
            this.lastNightDay = lastNightDay;
        }
    }

    public static RedMoonSavedData getData(ServerLevel overworld) {
        return overworld.getDataStorage().computeIfAbsent(RedMoonSavedData.TYPE);
    }

    public static boolean isRedMoonActive(Level level) {
        if (level instanceof ServerLevel sl) {
            ServerLevel overworld = sl.getServer().overworld();
            return overworld != null && getData(overworld).active;
        }
        return false;
    }

    public static void forceStart(ServerLevel overworld) {
        RedMoonSavedData data = getData(overworld);
        data.active = true;
        data.remainingTicks = RED_MOON_DURATION_TICKS;
        data.nightsUntilNext = 10 + overworld.getRandom().nextInt(6);
        data.setDirty();
        onRedMoonStart(overworld, data);
    }

    public static void forceStop(ServerLevel overworld) {
        RedMoonSavedData data = getData(overworld);
        if (data.active) {
            data.active = false;
            data.remainingTicks = 0;
            data.setDirty();
            onRedMoonEnd(overworld);
        }
    }

    private static void setOverworldTime(ServerLevel overworld, long targetTicks) {
        overworld.dimensionType().defaultClock().ifPresent(clock ->
                overworld.clockManager().setTotalTicks(clock, targetTicks));
    }

    private static void onRedMoonStart(ServerLevel overworld, RedMoonSavedData data) {
        // Ajustar la hora al anochecer profundo (noche de luna llena)
        long currentDay = overworld.getOverworldClockTime() / 24000L;
        long fullMoonDay = currentDay - (currentDay % 8L);
        setOverworldTime(overworld, fullMoonDay * 24000L + 18000L);

        for (ServerPlayer player : overworld.getServer().getPlayerList().getPlayers()) {
            player.sendSystemMessage(Component.translatable("message.wereworld.red_moon_start"));
            overworld.playSound(null, player.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.4F, 0.55F);
            PacketDistributor.sendToPlayer(player, new SyncRedMoonPayload(true, data.remainingTicks));
        }
    }

    private static void onRedMoonEnd(ServerLevel overworld) {
        // Remover buffs de todos los licántropos cargados
        for (ServerPlayer player : overworld.players()) {
            List<WerewolfEntity> nearby = overworld.getEntitiesOfClass(
                    WerewolfEntity.class, player.getBoundingBox().inflate(128.0));
            for (WerewolfEntity ww : nearby) {
                removeRedMoonBuff(ww);
            }
        }
        for (ServerPlayer player : overworld.getServer().getPlayerList().getPlayers()) {
            player.sendSystemMessage(Component.translatable("message.wereworld.red_moon_end"));
            PacketDistributor.sendToPlayer(player, new SyncRedMoonPayload(false, 0));
        }
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) {
            return;
        }
        RedMoonSavedData data = getData(level);
        long dayTime = level.getOverworldClockTime();
        long timeOfDay = dayTime % 24000L;
        long dayNumber = dayTime / 24000L;

        if (!data.active) {
            // Detectar inicio de noche (13000 - 14000) una sola vez por día
            if (timeOfDay >= 13000L && timeOfDay < 14000L && dayNumber != data.lastNightDay) {
                data.lastNightDay = dayNumber;
                data.nightsUntilNext--;
                if (data.nightsUntilNext <= 0) {
                    data.active = true;
                    data.remainingTicks = RED_MOON_DURATION_TICKS;
                    data.nightsUntilNext = 10 + level.getRandom().nextInt(6); // 10 a 15 noches
                    data.setDirty();
                    onRedMoonStart(level, data);
                } else {
                    data.setDirty();
                }
            }
            return;
        }

        // Luna Roja activa
        data.remainingTicks--;
        if (data.remainingTicks <= 0) {
            data.active = false;
            data.remainingTicks = 0;
            data.setDirty();
            onRedMoonEnd(level);
            return;
        }

        // Mantener el ciclo nocturno durante los 24,000 ticks completos
        if (data.remainingTicks % 20 == 0) {
            long fullMoonBase = (dayNumber - (dayNumber % 8L)) * 24000L;
            if (timeOfDay < 15000L || timeOfDay > 21000L) {
                setOverworldTime(level, fullMoonBase + 18000L);
            }
            data.setDirty();
            syncToAll(level, data);
        }

        // Cada 40 ticks: aplicar stats x2 a licántropos salvajes cercanos
        if (level.getGameTime() % 40 == 0) {
            for (ServerPlayer player : level.players()) {
                List<WerewolfEntity> werewolves = level.getEntitiesOfClass(
                        WerewolfEntity.class, player.getBoundingBox().inflate(96.0),
                        ww -> !(ww instanceof NyxarBossEntity) && ww.isAlive());
                for (WerewolfEntity ww : werewolves) {
                    applyRedMoonBuff(ww);
                }
            }
        }

        // Cada 120 ticks: aumentar x3 aparición de licántropos salvajes y x2 otros hostiles
        if (level.getGameTime() % 120 == 0 && !level.players().isEmpty()) {
            spawnExtraRedMoonMobs(level);
        }
    }

    private static void spawnExtraRedMoonMobs(ServerLevel level) {
        RandomSource rng = level.getRandom();
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator()) continue;

            AABB localBox = player.getBoundingBox().inflate(56.0);
            int nearbyWerewolves = level.getEntitiesOfClass(WerewolfEntity.class, localBox).size();
            int nearbyHostiles = level.getEntitiesOfClass(Mob.class, localBox, m -> m instanceof Enemy).size();

            // 3x licántropos salvajes (hasta 12 alrededor del jugador)
            if (nearbyWerewolves < 12) {
                int toSpawn = 1 + rng.nextInt(2);
                for (int i = 0; i < toSpawn; i++) {
                    BlockPos spawnPos = findSafeSurfaceSpawn(level, player.blockPosition(), rng);
                    if (spawnPos != null) {
                        boolean spawnAlpha = rng.nextFloat() < 0.14F;
                        WerewolfEntity ww = spawnAlpha
                                ? ModEntities.ALPHA_WEREWOLF.get().create(level, EntitySpawnReason.NATURAL)
                                : ModEntities.WEREWOLF.get().create(level, EntitySpawnReason.NATURAL);
                        if (ww != null) {
                            ww.setPos(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5);
                            applyRedMoonBuff(ww);
                            level.addFreshEntity(ww);
                        }
                    }
                }
            }

            // 2x otros mobs hostiles (hasta 24 en el área)
            if (nearbyHostiles < 24) {
                BlockPos spawnPos = findSafeSurfaceSpawn(level, player.blockPosition(), rng);
                if (spawnPos != null) {
                    String mobId = switch (rng.nextInt(4)) {
                        case 0 -> "zombie";
                        case 1 -> "skeleton";
                        case 2 -> "spider";
                        default -> "creeper";
                    };
                    EntityType<?> type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace(mobId));
                    if (type != null) {
                        var hostile = type.create(level, EntitySpawnReason.NATURAL);
                        if (hostile != null) {
                            hostile.setPos(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5);
                            level.addFreshEntity(hostile);
                        }
                    }
                }
            }
        }
    }

    private static BlockPos findSafeSurfaceSpawn(ServerLevel level, BlockPos center, RandomSource rng) {
        for (int attempt = 0; attempt < 6; attempt++) {
            double angle = rng.nextDouble() * Math.PI * 2.0;
            double dist = 22.0 + rng.nextDouble() * 24.0;
            int x = center.getX() + (int) (Math.cos(angle) * dist);
            int z = center.getZ() + (int) (Math.sin(angle) * dist);
            if (!level.hasChunk(x >> 4, z >> 4)) continue;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos pos = new BlockPos(x, y, z);
            if (pos.getY() > level.getMinY() + 2
                    && level.getBlockState(pos).isAir()
                    && level.getBlockState(pos.above()).isAir()
                    && level.getBlockState(pos.below()).isSolidRender()) {
                return pos;
            }
        }
        return null;
    }

    private static void applyRedMoonBuff(WerewolfEntity ww) {
        addMultiplier(ww.getAttribute(Attributes.MAX_HEALTH), 0.50, true, ww);
        addMultiplier(ww.getAttribute(Attributes.ATTACK_DAMAGE), 0.50, false, ww);
        addMultiplier(ww.getAttribute(Attributes.ARMOR), 0.50, false, ww);
        addMultiplier(ww.getAttribute(Attributes.MOVEMENT_SPEED), 0.25, false, ww);
    }

    private static void removeRedMoonBuff(WerewolfEntity ww) {
        removeMod(ww.getAttribute(Attributes.MAX_HEALTH));
        removeMod(ww.getAttribute(Attributes.ATTACK_DAMAGE));
        removeMod(ww.getAttribute(Attributes.ARMOR));
        removeMod(ww.getAttribute(Attributes.MOVEMENT_SPEED));
        if (ww.getHealth() > ww.getMaxHealth()) {
            ww.setHealth(ww.getMaxHealth());
        }
    }

    private static void addMultiplier(AttributeInstance attr, double amount, boolean healToMax, WerewolfEntity ww) {
        if (attr != null && !attr.hasModifier(RED_MOON_BUFF_ID)) {
            attr.addTransientModifier(new AttributeModifier(RED_MOON_BUFF_ID, amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            if (healToMax) {
                ww.setHealth(ww.getMaxHealth());
            }
        }
    }

    private static void removeMod(AttributeInstance attr) {
        if (attr != null && attr.hasModifier(RED_MOON_BUFF_ID)) {
            attr.removeModifier(RED_MOON_BUFF_ID);
        }
    }

    private static void syncToAll(ServerLevel overworld, RedMoonSavedData data) {
        SyncRedMoonPayload payload = new SyncRedMoonPayload(data.active, data.remainingTicks);
        for (ServerPlayer player : overworld.getServer().getPlayerList().getPlayers()) {
            PacketDistributor.sendToPlayer(player, payload);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp && sp.level() instanceof ServerLevel sl) {
            ServerLevel overworld = sl.getServer().overworld();
            if (overworld != null) {
                RedMoonSavedData data = getData(overworld);
                PacketDistributor.sendToPlayer(sp, new SyncRedMoonPayload(data.active, data.remainingTicks));
            }
        }
    }

    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide()) {
            if (isRedMoonActive(player.level())) {
                // El jugador recibe el doble de daño de todas las fuentes durante la Luna Roja
                event.setAmount(event.getAmount() * 2.0F);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        if (!isRedMoonActive(event.getEntity().level())) {
            return;
        }
        // Solo si la muerte fue causada por un jugador
        if (!(event.getSource().getEntity() instanceof Player)) {
            return;
        }
        // Efecto equivalente a +3 de Saqueo (acumulable con Saqueo del arma del jugador)
        RandomSource rng = event.getEntity().getRandom();
        for (ItemEntity drop : event.getDrops()) {
            ItemStack stack = drop.getItem();
            if (stack.isEmpty()) continue;
            if (stack.getMaxStackSize() > 1) {
                int extra = rng.nextInt(4); // 0..3 extras igual que Looting III
                if (extra > 0) {
                    stack.setCount(Math.min(stack.getMaxStackSize(), stack.getCount() + extra));
                }
            }
        }
    }
}
