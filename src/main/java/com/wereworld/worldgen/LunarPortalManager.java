package com.wereworld.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wereworld.WereWorld;
import com.wereworld.entity.HunterEntity;
import com.wereworld.entity.OkchanEntity;
import com.wereworld.entity.TrueWerewolfEntity;
import com.wereworld.entity.WerewolfEntity;
import com.wereworld.faction.FactionManager;
import com.wereworld.faction.FactionType;
import com.wereworld.lycanthropy.LycanthropyManager;
import com.wereworld.network.SyncDancePayload;
import com.wereworld.registry.ModBlocks;
import com.wereworld.registry.ModEntities;
import com.wereworld.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * Gestor de Portales de Profundidades Lunares:
 * 1. Santuario único y permanente en (0, 0) de la nueva dimensión (diseño templo + pilares de amatista + portal carmesí).
 * 2. Puerta principal de aldea como portal de único uso con fila de escolta (IA congelada hasta entrar) + pactos por facción.
 * 3. Ritual de portal propio (Marco de Wolfita Verdadera + Wolfsbane + Estrella del Wither + 5 licántropos bailando + rayos + onda del 99%).
 * 4. Protección contra entrada pasiva de mobs y corrupción de los 4 Cazadores acompañantes a los 3 minutos.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class LunarPortalManager {

    public static final String TAG_COMPANION_OWNER = "wereworld_companion_owner";
    public static final String TAG_HUNTER_CORRUPT_AT = "wereworld_hunter_corrupt_at";
    public static final String TAG_CORRUPTED_HUNTER = "wereworld_corrupted_hunter";
    public static final String KEY_PORTAL_CD = "wereworld_lunar_portal_cd";
    public static final String KEY_HUNTER_NO_LYCAN_PACT = "wereworld_hunters_no_lycan_pact";
    public static final String KEY_MAGIC_CONTROL = "wereworld_magic_control_learned";
    public static final String KEY_UNLEASHED_BEAST = "wereworld_unleashed_beast_learned";
    public static final String KEY_ACTIVE_LUNAR_PASSIVE = "wereworld_lunar_portal_passive";
    public static final String KEY_LUNAR_PASSIVE_ENABLED = "wereworld_lunar_passive_enabled";

    /**
     * Devuelve la única pasiva de portal lunar asignada al jugador (nunca acumulativa).
     * Migra automáticamente partidas antiguas con múltiples flags legados activos.
     */
    public static FactionType getActiveLunarPassive(Player player) {
        if (player == null) return FactionType.NONE;
        var pd = player.getPersistentData();
        if (pd.contains(KEY_ACTIVE_LUNAR_PASSIVE)) {
            return FactionType.byId(pd.getStringOr(KEY_ACTIVE_LUNAR_PASSIVE, "none"));
        }

        // Migración automática de partidas antiguas con banderas acumuladas
        boolean hasHunters = pd.getBooleanOr(KEY_HUNTER_NO_LYCAN_PACT, false);
        boolean hasMagic = pd.getBooleanOr(KEY_MAGIC_CONTROL, false);
        boolean hasUnleashed = pd.getBooleanOr(KEY_UNLEASHED_BEAST, false);

        FactionType detected = FactionType.NONE;
        FactionType curFaction = FactionManager.getFaction(player);
        if (curFaction == FactionType.HUNTERS && hasHunters) detected = FactionType.HUNTERS;
        else if (curFaction == FactionType.TRUE_WEREWOLVES && hasMagic) detected = FactionType.TRUE_WEREWOLVES;
        else if (curFaction == FactionType.WILD_WEREWOLVES && hasUnleashed) detected = FactionType.WILD_WEREWOLVES;
        else if (hasUnleashed) detected = FactionType.WILD_WEREWOLVES;
        else if (hasMagic) detected = FactionType.TRUE_WEREWOLVES;
        else if (hasHunters) detected = FactionType.HUNTERS;

        pd.putBoolean(KEY_HUNTER_NO_LYCAN_PACT, detected == FactionType.HUNTERS);
        pd.putBoolean(KEY_MAGIC_CONTROL, detected == FactionType.TRUE_WEREWOLVES);
        pd.putBoolean(KEY_UNLEASHED_BEAST, detected == FactionType.WILD_WEREWOLVES);
        pd.putString(KEY_ACTIVE_LUNAR_PASSIVE, detected.id);
        pd.putBoolean(KEY_LUNAR_PASSIVE_ENABLED, detected != FactionType.NONE);
        return detected;
    }

    public static boolean isLunarPassiveEnabled(Player player) {
        return getActiveLunarPassive(player) != FactionType.NONE
                && player.getPersistentData().getBooleanOr(KEY_LUNAR_PASSIVE_ENABLED, true);
    }

    public static boolean isHunterPactActive(Player player) {
        return getActiveLunarPassive(player) == FactionType.HUNTERS && isLunarPassiveEnabled(player);
    }

    public static boolean isMagicControlActive(Player player) {
        return getActiveLunarPassive(player) == FactionType.TRUE_WEREWOLVES && isLunarPassiveEnabled(player);
    }

    public static boolean isUnleashedBeastActive(Player player) {
        return getActiveLunarPassive(player) == FactionType.WILD_WEREWOLVES && isLunarPassiveEnabled(player);
    }

    /**
     * Asigna una única pasiva de portal lunar y limpia los demás flags legados.
     */
    public static void setActiveLunarPassive(ServerPlayer sp, FactionType faction, boolean enabled) {
        var pd = sp.getPersistentData();
        FactionType safe = (faction == null) ? FactionType.NONE : faction;
        boolean finalEnabled = enabled && safe != FactionType.NONE;

        pd.putBoolean(KEY_HUNTER_NO_LYCAN_PACT, false);
        pd.putBoolean(KEY_MAGIC_CONTROL, false);
        pd.putBoolean(KEY_UNLEASHED_BEAST, false);
        pd.putString(KEY_ACTIVE_LUNAR_PASSIVE, safe.id);
        pd.putBoolean(KEY_LUNAR_PASSIVE_ENABLED, finalEnabled);

        if (finalEnabled) {
            if (safe == FactionType.HUNTERS) pd.putBoolean(KEY_HUNTER_NO_LYCAN_PACT, true);
            else if (safe == FactionType.TRUE_WEREWOLVES) pd.putBoolean(KEY_MAGIC_CONTROL, true);
            else if (safe == FactionType.WILD_WEREWOLVES) pd.putBoolean(KEY_UNLEASHED_BEAST, true);
        }
        CorruptionManager.syncTo(sp);
    }

    public static boolean setLunarPassiveEnabled(ServerPlayer sp, boolean enabled) {
        FactionType active = getActiveLunarPassive(sp);
        if (active == FactionType.NONE) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.lunar_passive_none"));
            return false;
        }
        if (enabled && active == FactionType.HUNTERS && LycanthropyManager.isTransformed(sp)) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.portal_hunters_no_beast"));
            return false;
        }
        setActiveLunarPassive(sp, active, enabled);
        Component passiveName = Component.translatable("gui.wereworld.lunar_passive." + active.id);
        sp.sendSystemMessage(Component.translatable(
                enabled ? "message.wereworld.lunar_passive_toggled_on" : "message.wereworld.lunar_passive_toggled_off",
                passiveName));
        return true;
    }

    public static boolean toggleLunarPassive(ServerPlayer sp) {
        if (getActiveLunarPassive(sp) == FactionType.NONE) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.lunar_passive_none"));
            return false;
        }
        return setLunarPassiveEnabled(sp, !isLunarPassiveEnabled(sp));
    }

    public static class LunarSavedData extends SavedData {
        public static final Codec<LunarSavedData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.BOOL.optionalFieldOf("sanctuary_built", false).forGetter(d -> d.sanctuaryBuilt),
                Codec.LONG.optionalFieldOf("sanctuary_pos", 0L).forGetter(d -> d.sanctuaryPosLong)
        ).apply(inst, LunarSavedData::new));

        public static final SavedDataType<LunarSavedData> TYPE = new SavedDataType<>(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "lunar_dimension_v1"),
                LunarSavedData::new,
                CODEC
        );

        public boolean sanctuaryBuilt = false;
        public long sanctuaryPosLong = 0L;

        public LunarSavedData() {}

        public LunarSavedData(boolean built, long posLong) {
            this.sanctuaryBuilt = built;
            this.sanctuaryPosLong = posLong;
        }
    }

    private record ActiveVillageGate(BlockPos gateCenter, String factionId, UUID ownerId, List<UUID> escortUuids) {}
    private static ActiveVillageGate activeVillageGate = null;

    private static class PortalRitual {
        final BlockPos center;
        int tick = 0;
        final List<UUID> dancerIds = new ArrayList<>();
        PortalRitual(BlockPos center) { this.center = center; }
    }
    private static final List<PortalRitual> ACTIVE_RITUALS = new ArrayList<>();
    private static boolean buildingSanctuary = false;

    public static LunarSavedData getData(ServerLevel level) {
        ServerLevel target = level.getServer().getLevel(ModDimensions.LUNAR_DEPTHS_LEVEL);
        if (target == null) target = level;
        return target.getDataStorage().computeIfAbsent(LunarSavedData.TYPE);
    }

    public static BlockPos ensureOriginSanctuary(ServerLevel lunarLevel) {
        LunarSavedData data = lunarLevel.getDataStorage().computeIfAbsent(LunarSavedData.TYPE);
        if (data.sanctuaryBuilt && data.sanctuaryPosLong != 0L) {
            return BlockPos.of(data.sanctuaryPosLong);
        }
        if (buildingSanctuary) {
            return new BlockPos(0, 70, 0);
        }
        buildingSanctuary = true;
        try {
            // Pre-cargar el chunk (0,0) primero para evitar reentrancia de ChunkEvent.Load antes de guardar sanctuaryBuilt
            lunarLevel.getChunk(0, 0);
            if (data.sanctuaryBuilt && data.sanctuaryPosLong != 0L) {
                return BlockPos.of(data.sanctuaryPosLong);
            }
            int y = lunarLevel.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 0, 0);
            if (y < 60) y = 70;
            BlockPos origin = new BlockPos(0, y, 0);
            data.sanctuaryBuilt = true;
            data.sanctuaryPosLong = origin.asLong();
            data.setDirty();
            buildConceptPortalSanctuary(lunarLevel, origin);
            return origin;
        } finally {
            buildingSanctuary = false;
        }
    }

    /**
     * Construye el santuario único de (0, 0) inspirado en la imagen conceptual:
     * Templo de piedra musgosa, escalinata, pilares con cristales de amatista y arco monumental con portal carmesí.
     */
    private static void buildConceptPortalSanctuary(ServerLevel level, BlockPos origin) {
        RandomSource rand = level.getRandom();
        BlockState stoneBrick = Blocks.STONE_BRICKS.defaultBlockState();
        BlockState mossyBrick = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        BlockState chiseled = Blocks.CHISELED_STONE_BRICKS.defaultBlockState();
        BlockState obsidian = Blocks.OBSIDIAN.defaultBlockState();
        BlockState crying = Blocks.CRYING_OBSIDIAN.defaultBlockState();
        BlockState amethyst = Blocks.AMETHYST_BLOCK.defaultBlockState();
        BlockState budAmethyst = Blocks.BUDDING_AMETHYST.defaultBlockState();
        BlockState portal = ModBlocks.LUNAR_PORTAL.get().defaultBlockState();

        // 1. Plataforma y despeje aéreo (17x17)
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                boolean isPool = (Math.abs(dx) >= 3 && Math.abs(dx) <= 5) && (dz >= 2 && dz <= 4);
                BlockState floor = isPool ? Blocks.WATER.defaultBlockState()
                        : ((Math.abs(dx) == 8 || Math.abs(dz) == 8) ? mossyBrick
                        : (rand.nextFloat() < 0.35F ? mossyBrick : stoneBrick));
                level.setBlock(origin.offset(dx, -1, dz), Blocks.STONE_BRICKS.defaultBlockState(), 2);
                level.setBlock(origin.offset(dx, 0, dz), isPool ? Blocks.WATER.defaultBlockState() : floor, 2);
                if (isPool) {
                    level.setBlock(origin.offset(dx, -1, dz), Blocks.SEA_LANTERN.defaultBlockState(), 2);
                }
                for (int dy = 1; dy <= 11; dy++) {
                    level.setBlock(origin.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }

        // 2. Podio escalonado frente al portal
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -3; dz <= 1; dz++) {
                level.setBlock(origin.offset(dx, 1, dz), (dz == 1) ? Blocks.STONE_BRICK_STAIRS.defaultBlockState()
                        .setValue(StairBlock.FACING, Direction.NORTH) : stoneBrick, 2);
            }
        }

        // 3. Arco monumental del portal (dz = -1, ancho 7, alto 8)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = 2; dy <= 8; dy++) {
                boolean borderX = Math.abs(dx) == 3;
                boolean borderY = (dy == 2 || dy == 8);
                BlockPos p = origin.offset(dx, dy, -1);
                if (borderX || borderY) {
                    boolean crystalAccent = (Math.abs(dx) == 3 && (dy == 4 || dy == 7))
                            || (dy == 8 && Math.abs(dx) == 2);
                    BlockState frameMat = crystalAccent
                            ? (rand.nextBoolean() ? amethyst : budAmethyst)
                            : ((Math.abs(dx) == 3 && dy == 5) ? chiseled : (rand.nextFloat() < 0.3F ? crying : obsidian));
                    level.setBlock(p, frameMat, 2);
                } else {
                    level.setBlock(p, portal, 2);
                }
            }
        }

        // 4. Columnas laterales y racimos de amatista iluminando el santuario
        for (int side : new int[]{-6, 6}) {
            for (int pz : new int[]{-5, 0, 5}) {
                for (int dy = 1; dy <= 7; dy++) {
                    level.setBlock(origin.offset(side, dy, pz), dy == 7 ? chiseled : (dy % 2 == 0 ? mossyBrick : stoneBrick), 2);
                }
            }
        }
        for (int[] c : new int[][]{{-5, 5}, {5, 5}, {-5, -4}, {5, -4}}) {
            level.setBlock(origin.offset(c[0], 1, c[1]), amethyst, 2);
            level.setBlock(origin.offset(c[0], 2, c[1]), Blocks.AMETHYST_CLUSTER.defaultBlockState(), 2);
        }

        // 5. Pilares de cimentación bajo la plataforma para evitar santuarios flotantes sobre cañones/agua
        for (int fx : new int[]{-8, 0, 8}) {
            for (int fz : new int[]{-8, 0, 8}) {
                for (int dy = -2; dy >= -24; dy--) {
                    BlockPos fp = origin.offset(fx, dy, fz);
                    BlockState cur = level.getBlockState(fp);
                    if (cur.isSolidRender() && !cur.is(Blocks.WATER)) {
                        break;
                    }
                    level.setBlock(fp, Math.abs(dy) % 3 == 0 ? mossyBrick : stoneBrick, 2);
                }
            }
        }
    }

    /**
     * Activa la puerta principal de la aldea de la facción del jugador como portal único de ida y vuelta.
     */
    public static boolean activateFactionVillagePortal(ServerPlayer sp) {
        if (!(sp.level() instanceof ServerLevel sl) || sl.dimension() != Level.OVERWORLD) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.portal_overworld_only"));
            return false;
        }
        FactionType f = FactionManager.getFaction(sp);
        if (f == FactionType.NONE) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.portal_need_faction"));
            return false;
        }

        FactionType previousPassive = getActiveLunarPassive(sp);
        // Pactos obligatorios según la facción (exclusivo, reemplaza cualquier pasiva previa)
        if (f == FactionType.HUNTERS) {
            if (LycanthropyManager.isTransformed(sp)) {
                sp.sendSystemMessage(Component.translatable("message.wereworld.portal_hunters_no_beast"));
                return false;
            }
            setActiveLunarPassive(sp, FactionType.HUNTERS, true);
            grantBlessedSilverArmor(sp);
            sp.sendSystemMessage(Component.translatable("message.wereworld.portal_hunters_blessed"));
        } else if (f == FactionType.TRUE_WEREWOLVES) {
            setActiveLunarPassive(sp, FactionType.TRUE_WEREWOLVES, true);
            sp.sendSystemMessage(Component.translatable("message.wereworld.portal_true_magic_control"));
        } else if (f == FactionType.WILD_WEREWOLVES) {
            setActiveLunarPassive(sp, FactionType.WILD_WEREWOLVES, true);
            sp.sendSystemMessage(Component.translatable("message.wereworld.portal_wild_unleashed"));
        }
        if (previousPassive != FactionType.NONE && previousPassive != f) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.lunar_passive_replaced",
                    Component.translatable("gui.wereworld.lunar_passive." + previousPassive.id),
                    Component.translatable("gui.wereworld.lunar_passive." + f.id)));
        }

        // Localizar la aldea correspondiente más cercana (puerta principal sur)
        var data = WereWorldStructureGenerator.getDataPublic(sl);
        BlockPos villageCenter;
        int gateOffsetZ;
        if (f == FactionType.HUNTERS) {
            villageCenter = data.findNearestHunterVillage(sp.blockPosition());
            gateOffsetZ = 22;
        } else if (f == FactionType.TRUE_WEREWOLVES) {
            villageCenter = data.findNearestWolfNation(sp.blockPosition());
            gateOffsetZ = 24;
        } else {
            villageCenter = data.findNearestWildDen(sp.blockPosition());
            gateOffsetZ = 7;
        }

        if (villageCenter == null) {
            villageCenter = sp.blockPosition();
            gateOffsetZ = 4;
        }
        BlockPos gateCenter = villageCenter.offset(0, 0, gateOffsetZ);

        // Limpiar portal de aldea anterior si existía
        closeActiveVillageGate(sl);

        // Colocar portal carmesí en el arco de la puerta principal (3x3)
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 0; dy <= 3; dy++) {
                sl.setBlock(gateCenter.offset(dx, dy, 0), ModBlocks.LUNAR_PORTAL.get().defaultBlockState(), 3);
            }
        }

        // Posicionar todas las entidades de la aldea en dos filas de escolta y desactivar su IA hasta que entre el jugador
        List<Mob> nearby = sl.getEntitiesOfClass(Mob.class, new AABB(villageCenter).inflate(48.0),
                m -> m.isAlive() && (m instanceof HunterEntity || m instanceof TrueWerewolfEntity
                        || m instanceof OkchanEntity || m instanceof WerewolfEntity));
        List<UUID> escorts = new ArrayList<>();
        for (int i = 0; i < nearby.size(); i++) {
            Mob m = nearby.get(i);
            m.setNoAi(true);
            m.setTarget(null);
            int rowIdx = i / 2;
            int side = (i % 2 == 0) ? -3 : 3;
            int zOff = -2 - Math.min(18, rowIdx * 2);
            BlockPos slot = gateCenter.offset(side, 0, zOff);
            int sy = sl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, slot.getX(), slot.getZ());
            m.snapTo(slot.getX() + 0.5, Math.max(gateCenter.getY(), sy), slot.getZ() + 0.5, side < 0 ? -90.0F : 90.0F, 0.0F);
            escorts.add(m.getUUID());
        }

        activeVillageGate = new ActiveVillageGate(gateCenter, f.id, sp.getUUID(), escorts);
        sl.playSound(null, gateCenter, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 1.2F, 0.85F);
        sp.sendSystemMessage(Component.translatable("message.wereworld.portal_village_opened",
                gateCenter.getX(), gateCenter.getY(), gateCenter.getZ()));
        return true;
    }

    private static void grantBlessedSilverArmor(ServerPlayer sp) {
        ItemStack[] pieces = {
                new ItemStack(ModItems.BLESSED_SILVER_HELMET.get()),
                new ItemStack(ModItems.BLESSED_SILVER_CHESTPLATE.get()),
                new ItemStack(ModItems.BLESSED_SILVER_LEGGINGS.get()),
                new ItemStack(ModItems.BLESSED_SILVER_BOOTS.get())
        };
        for (ItemStack st : pieces) {
            if (!sp.getInventory().contains(st)) {
                sp.getInventory().add(st);
            }
        }
    }

    private static void closeActiveVillageGate(ServerLevel overworld) {
        if (activeVillageGate == null) return;
        BlockPos gc = activeVillageGate.gateCenter();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 0; dy <= 3; dy++) {
                BlockPos p = gc.offset(dx, dy, 0);
                if (overworld.getBlockState(p).is(ModBlocks.LUNAR_PORTAL.get())) {
                    overworld.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
        for (UUID id : activeVillageGate.escortUuids()) {
            Entity e = overworld.getEntity(id);
            if (e instanceof Mob m && m.isAlive()) {
                m.setNoAi(false);
            }
        }
        activeVillageGate = null;
    }

    @SubscribeEvent
    public static void onChunkLoadSanctuary(ChunkEvent.Load event) {
        if (buildingSanctuary) return;
        if (event.getLevel() instanceof ServerLevel sl && sl.dimension().equals(ModDimensions.LUNAR_DEPTHS_LEVEL)) {
            if (event.getChunk().getPos().x() == 0 && event.getChunk().getPos().z() == 0) {
                LunarSavedData data = sl.getDataStorage().computeIfAbsent(LunarSavedData.TYPE);
                if (!data.sanctuaryBuilt) {
                    ensureOriginSanctuary(sl);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTickPortalAndHunters(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        ServerLevel sl = (ServerLevel) sp.level();
        var pd = sp.getPersistentData();

        int cd = pd.getIntOr(KEY_PORTAL_CD, 0);
        if (cd > 0) {
            pd.putInt(KEY_PORTAL_CD, cd - 1);
        } else {
            BlockPos pos = sp.blockPosition();
            if (sl.getBlockState(pos).is(ModBlocks.LUNAR_PORTAL.get())
                    || sl.getBlockState(pos.above()).is(ModBlocks.LUNAR_PORTAL.get())) {
                handlePlayerEnterPortal(sp, sl, pos);
            }
        }

        // Corrupción de los 4 Cazadores acompañantes a los 3 minutos (3600 ticks) dentro de la dimensión
        if (sp.tickCount % 20 == 0 && sl.dimension().equals(ModDimensions.LUNAR_DEPTHS_LEVEL)) {
            long now = sl.getGameTime();
            List<HunterEntity> companions = sl.getEntitiesOfClass(HunterEntity.class, sp.getBoundingBox().inflate(64.0),
                    h -> h.isAlive() && sp.getStringUUID().equals(h.getPersistentData().getStringOr(TAG_COMPANION_OWNER, "")));
            for (HunterEntity h : companions) {
                long corruptAt = h.getPersistentData().getLongOr(TAG_HUNTER_CORRUPT_AT, 0L);
                if (corruptAt > 0L && now >= corruptAt) {
                    WerewolfEntity corrupted = ModEntities.WEREWOLF.get().create(sl, EntitySpawnReason.CONVERSION);
                    if (corrupted != null) {
                        corrupted.setPos(h.getX(), h.getY(), h.getZ());
                        corrupted.getPersistentData().putBoolean(TAG_CORRUPTED_HUNTER, true);
                        corrupted.setTarget(sp);
                        sl.addFreshEntity(corrupted);
                    }
                    sl.sendParticles(ParticleTypes.SMOKE, h.getX(), h.getY() + 1.0, h.getZ(), 24, 0.5, 0.8, 0.5, 0.06);
                    h.discard();
                    sp.sendSystemMessage(Component.translatable("message.wereworld.hunter_companion_corrupted"));
                }
            }
        }
    }

    private static void handlePlayerEnterPortal(ServerPlayer sp, ServerLevel sl, BlockPos pos) {
        sp.getPersistentData().putInt(KEY_PORTAL_CD, 80);

        if (sl.dimension().equals(ModDimensions.LUNAR_DEPTHS_LEVEL)) {
            // El portal de (0,0) siempre permanece abierto -> regresa al Overworld
            ModDimensions.teleportToOverworld(sp);
            return;
        }

        if (sl.dimension() == Level.OVERWORLD) {
            boolean usedVillageGate = activeVillageGate != null
                    && activeVillageGate.gateCenter().distSqr(pos) <= 36.0;
            String gateFaction = usedVillageGate ? activeVillageGate.factionId() : "";
            if (usedVillageGate) {
                closeActiveVillageGate(sl);
            }

            // Teletransportar al jugador (y acompañantes reales etiquetados con TAG_COMPANION_OWNER)
            ServerLevel lunar = sl.getServer().getLevel(ModDimensions.LUNAR_DEPTHS_LEVEL);
            if (lunar == null) return;
            List<Mob> companions = sl.getEntitiesOfClass(Mob.class, sp.getBoundingBox().inflate(24.0),
                    m -> m.isAlive() && sp.getStringUUID().equals(m.getPersistentData().getStringOr(TAG_COMPANION_OWNER, "")));

            if (ModDimensions.teleportToLunarDepths(sp)) {
                if (usedVillageGate) {
                    FactionType gateF = FactionType.byId(gateFaction);
                    if (gateF != FactionType.NONE && getActiveLunarPassive(sp) != gateF) {
                        setActiveLunarPassive(sp, gateF, true);
                    }
                }
                BlockPos dest = ensureOriginSanctuary(lunar);
                for (Mob comp : companions) {
                    comp.teleport(new TeleportTransition(lunar,
                            new Vec3(dest.getX() + 1.5, dest.getY() + 1.0, dest.getZ() + 4.5),
                            Vec3.ZERO, comp.getYRot(), comp.getXRot(), TeleportTransition.DO_NOTHING));
                }

                // Si entró por el portal de Cazadores con la pasiva activa: aparecen 4 Cazadores de armamento aleatorio que se corrompen en 3 minutos
                if (FactionType.HUNTERS.id.equals(gateFaction) && isHunterPactActive(sp)) {
                    spawnFourRandomHunters(lunar, sp, dest);
                }
            }
        }
    }

    private static void spawnFourRandomHunters(ServerLevel lunar, ServerPlayer sp, BlockPos origin) {
        RandomSource rand = lunar.getRandom();
        long corruptAt = lunar.getGameTime() + 3600L; // 3 minutos
        for (int i = 0; i < 4; i++) {
            boolean archer = rand.nextBoolean();
            HunterEntity h = archer
                    ? ModEntities.HUNTER_ARCHER.get().create(lunar, EntitySpawnReason.REINFORCEMENT)
                    : ModEntities.HUNTER.get().create(lunar, EntitySpawnReason.REINFORCEMENT);
            if (h != null) {
                double ang = (Math.PI / 2.0) * i;
                h.setPos(origin.getX() + 0.5 + Math.cos(ang) * 3.0, origin.getY() + 1.0, origin.getZ() + 4.5 + Math.sin(ang) * 3.0);
                h.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(archer ? ModItems.SILVER_BOW.get()
                        : (rand.nextBoolean() ? ModItems.SILVER_SWORD.get() : ModItems.STEEL_AXE.get())));
                h.setItemSlot(EquipmentSlot.CHEST, new ItemStack(rand.nextBoolean()
                        ? ModItems.SILVER_CHESTPLATE.get() : ModItems.STEEL_CHESTPLATE.get()));
                h.getPersistentData().putString(TAG_COMPANION_OWNER, sp.getStringUUID());
                h.getPersistentData().putLong(TAG_HUNTER_CORRUPT_AT, corruptAt);
                lunar.addFreshEntity(h);
            }
        }
        sp.sendSystemMessage(Component.translatable("message.wereworld.hunter_companions_entered"));
    }

    @SubscribeEvent
    public static void onCorruptedHunterDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer && event.getSource().getEntity() instanceof WerewolfEntity ww) {
            if (ww.getPersistentData().getBooleanOr(TAG_CORRUPTED_HUNTER, false)) {
                event.setAmount(event.getAmount() * 2.5F);
            }
        }
    }

    @SubscribeEvent
    public static void onLevelTickRitual(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel sl) || sl.dimension() != Level.OVERWORLD) return;

        // 1. Detectar Estrella del Wither arrojada dentro del marco de Wolfita Verdadera + Wolfsbane
        if (sl.getGameTime() % 10 == 0) {
            for (ServerPlayer sp : sl.players()) {
                List<ItemEntity> stars = sl.getEntitiesOfClass(ItemEntity.class, sp.getBoundingBox().inflate(24.0),
                        it -> it.isAlive() && it.getItem().is(Items.NETHER_STAR));
                for (ItemEntity star : stars) {
                    BlockPos center = findValidEndStyleFrameCenter(sl, star.blockPosition());
                    if (center != null && !hasActiveRitualAt(center)) {
                        star.discard();
                        startPortalRitual(sl, center);
                        break;
                    }
                }
            }
        }

        // 2. Actualizar rituales activos (8s = 160 ticks)
        Iterator<PortalRitual> it = ACTIVE_RITUALS.iterator();
        while (it.hasNext()) {
            PortalRitual r = it.next();
            r.tick++;
            if (r.tick % 10 == 0) {
                if (BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("lightning_bolt"))
                        .create(sl, EntitySpawnReason.EVENT) instanceof net.minecraft.world.entity.LightningBolt bolt) {
                    bolt.setPos(r.center.getX() + 0.5, r.center.getY(), r.center.getZ() + 0.5);
                    bolt.setVisualOnly(true);
                    sl.addFreshEntity(bolt);
                }
                sl.sendParticles(ParticleTypes.WITCH, r.center.getX() + 0.5, r.center.getY() + 1.0, r.center.getZ() + 0.5,
                        18, 1.5, 0.8, 1.5, 0.08);
            }

            if (r.tick == 5) {
                for (UUID id : r.dancerIds) {
                    Entity e = sl.getEntity(id);
                    if (e != null) {
                        PacketDistributor.sendToPlayersTrackingEntity(e, new SyncDancePayload(e.getId(), 160));
                    }
                }
            }

            if (r.tick >= 160) {
                finishPortalRitual(sl, r);
                it.remove();
            }
        }
    }

    private static boolean hasActiveRitualAt(BlockPos center) {
        for (PortalRitual r : ACTIVE_RITUALS) {
            if (r.center.equals(center)) return true;
        }
        return false;
    }

    private static BlockPos findValidEndStyleFrameCenter(ServerLevel sl, BlockPos dropPos) {
        for (int dy = -1; dy <= 1; dy++) {
            for (int ox = -1; ox <= 1; ox++) {
                for (int oz = -1; oz <= 1; oz++) {
                    BlockPos c = dropPos.offset(ox, dy, oz);
                    boolean ok = true;
                    // Centro 3x3 vacío y anillo exterior 5x5 de Wolfita Verdadera (12 bloques estilo marco End)
                    for (int dx = -2; dx <= 2 && ok; dx++) {
                        for (int dz = -2; dz <= 2 && ok; dz++) {
                            boolean inner = Math.abs(dx) <= 1 && Math.abs(dz) <= 1;
                            boolean corner = Math.abs(dx) == 2 && Math.abs(dz) == 2;
                            if (inner) {
                                BlockState st = sl.getBlockState(c.offset(dx, 0, dz));
                                if (!st.isAir() && !st.canBeReplaced()) ok = false;
                            } else if (!corner) {
                                if (!sl.getBlockState(c.offset(dx, 0, dz)).is(ModBlocks.TRUE_WOLFITE_BLOCK.get())) ok = false;
                            }
                        }
                    }
                    if (!ok) continue;

                    // Rodeado de Wolfsbane por el marco exterior (mínimo 8 flores en el perímetro)
                    int wolfsbaneCount = 0;
                    for (int dx = -3; dx <= 3; dx++) {
                        for (int dz = -3; dz <= 3; dz++) {
                            boolean outerEdge = Math.abs(dx) == 3 || Math.abs(dz) == 3;
                            boolean emptyCorner = Math.abs(dx) == 2 && Math.abs(dz) == 2;
                            if (outerEdge || emptyCorner) {
                                for (int wy = -2; wy <= 1; wy++) {
                                    if (sl.getBlockState(c.offset(dx, wy, dz)).is(ModBlocks.WOLFSBANE.get())) {
                                        wolfsbaneCount++;
                                        break;
                                    }
                                }
                            }
                        }
                    }
                    if (wolfsbaneCount >= 8) {
                        return c;
                    }
                }
            }
        }
        return null;
    }

    private static void startPortalRitual(ServerLevel sl, BlockPos center) {
        PortalRitual ritual = new PortalRitual(center);
        for (int i = 0; i < 5; i++) {
            double ang = (Math.PI * 2.0 / 5.0) * i;
            WerewolfEntity ww = ModEntities.WEREWOLF.get().create(sl, EntitySpawnReason.EVENT);
            if (ww != null) {
                ww.setNoAi(true);
                ww.triggerDance(170);
                ww.getPersistentData().putBoolean("wereworld_cinematic_minion", true);
                double wx = center.getX() + 0.5 + Math.cos(ang) * 4.5;
                double wz = center.getZ() + 0.5 + Math.sin(ang) * 4.5;
                int wy = sl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) wx, (int) wz);
                float yaw = (float) Math.toDegrees(Math.atan2(center.getZ() + 0.5 - wz, center.getX() + 0.5 - wx)) - 90.0F;
                ww.snapTo(wx, wy, wz, yaw, 0.0F);
                sl.addFreshEntity(ww);
                ritual.dancerIds.add(ww.getUUID());
            }
        }
        ACTIVE_RITUALS.add(ritual);
        sl.playSound(null, center, SoundEvents.WITHER_SPAWN, SoundSource.BLOCKS, 1.5F, 0.8F);
    }

    private static void finishPortalRitual(ServerLevel sl, PortalRitual r) {
        // Despawnear los licántropos del ritual
        for (UUID id : r.dancerIds) {
            Entity e = sl.getEntity(id);
            if (e != null) e.discard();
        }
        // Onda expansiva mágica: 99% de la vida restante de todas las entidades en 20 bloques
        List<LivingEntity> victims = sl.getEntitiesOfClass(LivingEntity.class,
                new AABB(r.center).inflate(20.0), LivingEntity::isAlive);
        for (LivingEntity v : victims) {
            float dmg = v.getHealth() * 0.99F;
            if (dmg > 0.0F) {
                v.hurtServer(sl, sl.damageSources().magic(), dmg);
            }
        }
        sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, r.center.getX() + 0.5, r.center.getY() + 0.5, r.center.getZ() + 0.5, 4, 1.5, 0.5, 1.5, 0.0);
        sl.playSound(null, r.center, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1.6F, 0.7F);

        // Abrir el portal carmesí en el 3x3 interior
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                sl.setBlock(r.center.offset(dx, 0, dz), ModBlocks.LUNAR_PORTAL.get().defaultBlockState(), 3);
            }
        }
    }

    @SubscribeEvent
    public static void onServerStop(ServerStoppingEvent event) {
        ACTIVE_RITUALS.clear();
        activeVillageGate = null;
        buildingSanctuary = false;
    }
}
