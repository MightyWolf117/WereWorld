package com.wereworld.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.wereworld.lycanthropy.LycanthropyManager;
import com.wereworld.menu.LycanthropeMenu;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;

public class ModCommands {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("wereworld")
                .then(Commands.literal("menu")
                    .executes(context -> {
                        CommandSourceStack source = context.getSource();
                        if (source.getEntity() instanceof ServerPlayer player) {
                            if (!player.getPersistentData().getBooleanOr("wereworld_lycanthrope", false)) {
                                source.sendFailure(Component.translatable("message.wereworld.not_lycanthrope"));
                                return 0;
                            }
                            player.openMenu(new SimpleMenuProvider(
                                (id, inv, p) -> new LycanthropeMenu(id, inv),
                                Component.translatable("gui.wereworld.lycanthrope_menu")
                            ));
                            return 1;
                        }
                        source.sendFailure(Component.translatable("message.wereworld.players_only"));
                        return 0;
                    })
                )
                .then(Commands.literal("form")
                    .executes(context -> {
                        CommandSourceStack source = context.getSource();
                        if (source.getEntity() instanceof ServerPlayer player) {
                            LycanthropyManager.toggleForm(player);
                            return 1;
                        }
                        source.sendFailure(Component.translatable("message.wereworld.players_only"));
                        return 0;
                    })
                )
                .then(Commands.literal("skills")
                    .executes(context -> {
                        if (context.getSource().getEntity() instanceof ServerPlayer player) {
                            player.openMenu(new SimpleMenuProvider(
                                    (id, inv, p) -> new com.wereworld.menu.RpgSkillTreeMenu(id, inv),
                                    Component.translatable("gui.wereworld.skill_tree_title")
                            ));
                            return 1;
                        }
                        return 0;
                    })
                )
                .then(Commands.literal("gear")
                    .executes(context -> {
                        if (context.getSource().getEntity() instanceof ServerPlayer player) {
                            var gearContainer = com.wereworld.rpg.RpgGearManager.getPlayerGearContainer(player);
                            player.openMenu(new SimpleMenuProvider(
                                    (id, inv, p) -> new com.wereworld.menu.RpgGearMenu(id, inv, gearContainer),
                                    Component.translatable("gui.wereworld.gear_title")
                            ));
                            return 1;
                        }
                        return 0;
                    })
                )
                .then(Commands.literal("stats")
                    .executes(context -> {
                        if (context.getSource().getEntity() instanceof ServerPlayer player) {
                            com.wereworld.rpg.RpgStatsManager.recalculateAndApply(player);
                            var p = com.wereworld.rpg.RpgStatsManager.getProfile(player);
                            player.sendSystemMessage(Component.literal(String.format(java.util.Locale.ROOT,
                                    "§6[WereWorld RPG] §fHP: §c%.1f §7(base %.1f) §f| Def: §b%.1f §7(base %.1f) §f| Atk: §6%.1f §7(base %.1f) §f| Res: §a%.1f%% §f| Pierce: §d%.1f%% §f| Crit: §e%.1f%% §7(+%.0f%%)",
                                    p.getFinalMaxHealth(), p.baseMaxHealth,
                                    p.getFinalDefense(), p.baseDefense,
                                    p.getFinalAttack(), p.baseAttack,
                                    p.getFinalResistance(), p.getFinalPiercing(),
                                    p.getFinalCritChance(), p.getFinalCritDamage())));
                            return 1;
                        }
                        return 0;
                    })
                )
                .then(Commands.literal("karma")
                    .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                    .then(Commands.literal("set")
                        .then(Commands.argument("amount", IntegerArgumentType.integer())
                            .executes(context -> {
                                int amount = IntegerArgumentType.getInteger(context, "amount");
                                CommandSourceStack source = context.getSource();
                                if (source.getEntity() instanceof ServerPlayer player) {
                                    player.getPersistentData().putInt("wereworld_karma", amount);
                                    source.sendSuccess(() -> Component.translatable("message.wereworld.karma_set", amount), true);
                                    return 1;
                                }
                                return 0;
                            })
                        )
                    )
                    .then(Commands.literal("add")
                        .then(Commands.argument("amount", IntegerArgumentType.integer())
                            .executes(context -> {
                                int amount = IntegerArgumentType.getInteger(context, "amount");
                                CommandSourceStack source = context.getSource();
                                if (source.getEntity() instanceof ServerPlayer player) {
                                    int cur = player.getPersistentData().getIntOr("wereworld_karma", 0);
                                    player.getPersistentData().putInt("wereworld_karma", cur + amount);
                                    source.sendSuccess(() -> Component.translatable("message.wereworld.karma_modified", cur + amount), true);
                                    return 1;
                                }
                                return 0;
                            })
                        )
                    )
                )
                .then(Commands.literal("transform")
                    .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                    .executes(context -> {
                        CommandSourceStack source = context.getSource();
                        if (source.getEntity() instanceof ServerPlayer player) {
                            LycanthropyManager.executeTransformation(player);
                            source.sendSuccess(() -> Component.translatable("message.wereworld.forced_transformation"), true);
                            return 1;
                        }
                        return 0;
                    })
                )
                .then(Commands.literal("retrogen")
                    .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                    .executes(context -> runRetrogenCommand(context.getSource(), 3))
                    .then(Commands.argument("radius", IntegerArgumentType.integer(1, 8))
                        .executes(context -> runRetrogenCommand(context.getSource(), IntegerArgumentType.getInteger(context, "radius")))
                    )
                )
                .then(Commands.literal("redmoon")
                    .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                    .then(Commands.literal("start")
                        .executes(context -> {
                            var server = context.getSource().getServer();
                            var overworld = server.overworld();
                            if (overworld != null) {
                                com.wereworld.event.RedMoonManager.forceStart(overworld);
                                context.getSource().sendSuccess(() -> Component.translatable("message.wereworld.red_moon_forced_start"), true);
                                return 1;
                            }
                            return 0;
                        })
                    )
                    .then(Commands.literal("stop")
                        .executes(context -> {
                            var server = context.getSource().getServer();
                            var overworld = server.overworld();
                            if (overworld != null) {
                                com.wereworld.event.RedMoonManager.forceStop(overworld);
                                context.getSource().sendSuccess(() -> Component.translatable("message.wereworld.red_moon_forced_stop"), true);
                                return 1;
                            }
                            return 0;
                        })
                    )
                )
                .then(Commands.literal("structure")
                    .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                    .then(Commands.literal("cabin")
                        .executes(context -> {
                            if (context.getSource().getEntity() instanceof ServerPlayer player
                                    && player.level() instanceof net.minecraft.server.level.ServerLevel sl) {
                                var pos = player.blockPosition().offset(8, 0, 8);
                                int y = sl.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ());
                                com.wereworld.worldgen.WereWorldStructureGenerator.generateHunterCabin(sl, new net.minecraft.core.BlockPos(pos.getX(), y, pos.getZ()));
                                context.getSource().sendSuccess(() -> Component.translatable("message.wereworld.structure_cabin_spawned"), true);
                                return 1;
                            }
                            return 0;
                        })
                    )
                    .then(Commands.literal("dungeon")
                        .executes(context -> {
                            if (context.getSource().getEntity() instanceof ServerPlayer player
                                    && player.level() instanceof net.minecraft.server.level.ServerLevel sl) {
                                var pos = player.blockPosition().offset(10, 0, 10);
                                int y = sl.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ());
                                com.wereworld.worldgen.WereWorldStructureGenerator.generateWerewolfDungeon(sl, new net.minecraft.core.BlockPos(pos.getX(), y, pos.getZ()));
                                context.getSource().sendSuccess(() -> Component.translatable("message.wereworld.structure_dungeon_spawned"), true);
                                return 1;
                            }
                            return 0;
                        })
                    )
                )
        );
    }

    private static int runRetrogenCommand(CommandSourceStack source, int radius) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.translatable("message.wereworld.players_only"));
            return 0;
        }
        var level = player.level();
        if (!(level instanceof net.minecraft.server.level.ServerLevel serverLevel)) {
            return 0;
        }
        net.minecraft.world.level.ChunkPos center = player.chunkPosition();
        var data = com.wereworld.worldgen.WereWorldRetrogenHandler.getData(serverLevel);
        int chunksCount = 0;
        int totalOres = 0;
        int totalPlants = 0;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int cx = center.x() + dx;
                int cz = center.z() + dz;
                if (serverLevel.hasChunk(cx, cz)) {
                    var chunk = serverLevel.getChunk(cx, cz);
                    int[] res = com.wereworld.worldgen.WereWorldRetrogenHandler.retrogenerateChunk(serverLevel, chunk, true);
                    data.markProcessed(chunk.getPos().pack());
                    totalOres += res[0];
                    totalPlants += res[1];
                    chunksCount++;
                }
            }
        }
        final int fChunks = chunksCount;
        final int fOres = totalOres;
        final int fPlants = totalPlants;
        source.sendSuccess(() -> Component.translatable("message.wereworld.retrogen_done", fChunks, fOres, fPlants), true);
        return 1;
    }
}
