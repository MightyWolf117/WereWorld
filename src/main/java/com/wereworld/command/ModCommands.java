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
        dispatcher.register(Commands.literal("bailar").executes(ctx -> executeDance(ctx.getSource())));
        dispatcher.register(Commands.literal("dance").executes(ctx -> executeDance(ctx.getSource())));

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
                .then(Commands.literal("bastion")
                    .requires(src -> src.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER))
                    .executes(context -> {
                        CommandSourceStack source = context.getSource();
                        var nether = source.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
                        if (nether == null) return 0;
                        net.minecraft.core.BlockPos pos = source.getEntity() instanceof ServerPlayer sp
                                ? sp.blockPosition()
                                : new net.minecraft.core.BlockPos(0, 64, 0);
                        com.wereworld.dungeon.CerberusBastionManager.generateBastion(nether, pos);
                        source.sendSuccess(() -> Component.translatable("message.wereworld.bastion_generated", pos.getX(), pos.getY(), pos.getZ()), true);
                        return 1;
                    })
                )
                .then(Commands.literal("pit")
                    .requires(src -> src.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER))
                    .executes(context -> {
                        CommandSourceStack source = context.getSource();
                        if (source.getEntity() instanceof ServerPlayer sp) {
                            var sl = (net.minecraft.server.level.ServerLevel) sp.level();
                            var pos = com.wereworld.dungeon.PitOfTheFallenManager.generatePit(sl, sp.blockPosition());
                            source.sendSuccess(() -> Component.translatable("message.wereworld.pit_generated", pos.getX(), pos.getY(), pos.getZ()), true);
                            return 1;
                        }
                        return 0;
                    })
                )
                .then(Commands.literal("pit_start")
                    .then(Commands.argument("minutes", IntegerArgumentType.integer(1, 30))
                        .executes(context -> {
                            CommandSourceStack source = context.getSource();
                            if (source.getEntity() instanceof ServerPlayer sp) {
                                int mins = IntegerArgumentType.getInteger(context, "minutes");
                                com.wereworld.dungeon.PitOfTheFallenManager.startRun(sp, mins);
                                return 1;
                            }
                            return 0;
                        })
                    )
                )
                .then(Commands.literal("locate")
                    .requires(src -> src.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER))
                    .then(Commands.argument("target", com.mojang.brigadier.arguments.StringArgumentType.word())
                        .suggests((ctx, builder) -> net.minecraft.commands.SharedSuggestionProvider.suggest(
                                java.util.List.of("dark_pine_forest", "nyxar_dungeon", "hunter_cabin", "hunter_village", "wolf_nation", "wild_den", "cerberus_bastion", "pit_of_fallen"), builder))
                        .executes(context -> executeLocate(context.getSource(),
                                com.mojang.brigadier.arguments.StringArgumentType.getString(context, "target")))
                    )
                )
                .then(Commands.literal("faction")
                    .then(Commands.literal("status").executes(ctx -> {
                        if (ctx.getSource().getEntity() instanceof ServerPlayer sp) {
                            var f = com.wereworld.faction.FactionManager.getFaction(sp);
                            int rep = com.wereworld.faction.FactionManager.getReputation(sp);
                            int rank = com.wereworld.faction.FactionManager.getRank(sp);
                            sp.sendSystemMessage(Component.translatable("gui.wereworld.faction.current",
                                    Component.translatable("faction.wereworld." + f.id), rank));
                            sp.sendSystemMessage(Component.translatable("gui.wereworld.faction.rep", rep, 1000));
                        }
                        return 1;
                    }))
                    .then(Commands.literal("leave").executes(ctx -> {
                        if (ctx.getSource().getEntity() instanceof ServerPlayer sp) {
                            com.wereworld.faction.FactionManager.leaveFaction(sp);
                        }
                        return 1;
                    }))
                    .then(Commands.literal("join")
                        .then(Commands.argument("id", com.mojang.brigadier.arguments.StringArgumentType.word())
                            .suggests((ctx, builder) -> net.minecraft.commands.SharedSuggestionProvider.suggest(
                                    java.util.List.of("hunters", "wild_werewolves", "true_werewolves"), builder))
                            .executes(ctx -> {
                                if (ctx.getSource().getEntity() instanceof ServerPlayer sp) {
                                    String id = com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "id");
                                    com.wereworld.faction.FactionManager.joinFaction(sp, com.wereworld.faction.FactionType.byId(id));
                                }
                                return 1;
                            })
                        )
                    )
                    .then(Commands.literal("summon").executes(ctx -> {
                        if (ctx.getSource().getEntity() instanceof ServerPlayer sp) {
                            com.wereworld.faction.FactionManager.summonFactionAllies(sp);
                        }
                        return 1;
                    }))
                    .then(Commands.literal("portal").executes(ctx -> {
                        if (ctx.getSource().getEntity() instanceof ServerPlayer sp) {
                            com.wereworld.worldgen.LunarPortalManager.activateFactionVillagePortal(sp);
                        }
                        return 1;
                    }))
                    .then(Commands.literal("passive")
                        .executes(ctx -> {
                            if (ctx.getSource().getEntity() instanceof ServerPlayer sp) {
                                com.wereworld.worldgen.LunarPortalManager.toggleLunarPassive(sp);
                            }
                            return 1;
                        })
                        .then(Commands.argument("state", com.mojang.brigadier.arguments.StringArgumentType.word())
                            .suggests((ctx, builder) -> net.minecraft.commands.SharedSuggestionProvider.suggest(
                                    java.util.List.of("on", "off", "toggle"), builder))
                            .executes(ctx -> {
                                if (ctx.getSource().getEntity() instanceof ServerPlayer sp) {
                                    String state = com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "state");
                                    if ("on".equalsIgnoreCase(state)) {
                                        com.wereworld.worldgen.LunarPortalManager.setLunarPassiveEnabled(sp, true);
                                    } else if ("off".equalsIgnoreCase(state)) {
                                        com.wereworld.worldgen.LunarPortalManager.setLunarPassiveEnabled(sp, false);
                                    } else {
                                        com.wereworld.worldgen.LunarPortalManager.toggleLunarPassive(sp);
                                    }
                                }
                                return 1;
                            })
                        )
                    )
                    .then(Commands.literal("addrep")
                        .requires(src -> src.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER))
                        .then(Commands.argument("amount", com.mojang.brigadier.arguments.IntegerArgumentType.integer(-1000, 1000))
                            .executes(ctx -> {
                                if (ctx.getSource().getEntity() instanceof ServerPlayer sp) {
                                    int amt = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "amount");
                                    com.wereworld.faction.FactionManager.addReputation(sp, amt);
                                }
                                return 1;
                            })
                        )
                    )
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
                                    com.wereworld.lycanthropy.LycanthropyManager.setKarma(player, amount);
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
                                    com.wereworld.lycanthropy.LycanthropyManager.setKarma(player, cur + amount);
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
                .then(Commands.literal("dimension")
                    .requires(src -> src.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER))
                    .then(Commands.literal("lunar_depths").executes(ctx -> {
                        if (ctx.getSource().getEntity() instanceof ServerPlayer sp
                                && com.wereworld.worldgen.ModDimensions.teleportToLunarDepths(sp)) {
                            sp.sendSystemMessage(Component.translatable("message.wereworld.dim_tp_lunar_depths"));
                            return 1;
                        }
                        return 0;
                    }))
                    .then(Commands.literal("overworld").executes(ctx -> {
                        if (ctx.getSource().getEntity() instanceof ServerPlayer sp
                                && com.wereworld.worldgen.ModDimensions.teleportToOverworld(sp)) {
                            sp.sendSystemMessage(Component.translatable("message.wereworld.dim_tp_overworld"));
                            return 1;
                        }
                        return 0;
                    }))
                )
                .then(Commands.literal("animations")
                    .executes(ctx -> {
                        if (ctx.getSource().getEntity() instanceof ServerPlayer sp) {
                            VisualAnimationManager.sendList(sp);
                            return 1;
                        }
                        ctx.getSource().sendFailure(Component.translatable("message.wereworld.players_only"));
                        return 0;
                    })
                    .then(Commands.literal("list").executes(ctx -> {
                        if (ctx.getSource().getEntity() instanceof ServerPlayer sp) {
                            VisualAnimationManager.sendList(sp);
                            return 1;
                        }
                        ctx.getSource().sendFailure(Component.translatable("message.wereworld.players_only"));
                        return 0;
                    }))
                    .then(Commands.literal("stop").executes(ctx -> {
                        if (ctx.getSource().getEntity() instanceof ServerPlayer sp) {
                            return VisualAnimationManager.stop(sp, true) ? 1 : 0;
                        }
                        ctx.getSource().sendFailure(Component.translatable("message.wereworld.players_only"));
                        return 0;
                    }))
                    .then(Commands.literal("play")
                        .then(Commands.argument("id", com.mojang.brigadier.arguments.StringArgumentType.word())
                            .suggests((ctx, builder) -> net.minecraft.commands.SharedSuggestionProvider.suggest(
                                    VisualAnimationManager.getAnimationIds(), builder))
                            .executes(ctx -> {
                                if (ctx.getSource().getEntity() instanceof ServerPlayer sp) {
                                    String id = com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "id");
                                    return VisualAnimationManager.play(sp, id) ? 1 : 0;
                                }
                                ctx.getSource().sendFailure(Component.translatable("message.wereworld.players_only"));
                                return 0;
                            })
                        )
                    )
                    .then(Commands.argument("id", com.mojang.brigadier.arguments.StringArgumentType.word())
                        .suggests((ctx, builder) -> net.minecraft.commands.SharedSuggestionProvider.suggest(
                                VisualAnimationManager.getAnimationIds(), builder))
                        .executes(ctx -> {
                            if (ctx.getSource().getEntity() instanceof ServerPlayer sp) {
                                String id = com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "id");
                                return VisualAnimationManager.play(sp, id) ? 1 : 0;
                            }
                            ctx.getSource().sendFailure(Component.translatable("message.wereworld.players_only"));
                            return 0;
                        })
                    )
                )
                .then(Commands.literal("corrupt_essence")
                    .executes(ctx -> {
                        if (ctx.getSource().getEntity() instanceof ServerPlayer sp) {
                            com.wereworld.lycanthropy.CorruptEssenceManager.toggle(sp);
                            return 1;
                        }
                        return 0;
                    })
                )
                .then(Commands.literal("corruption")
                    .then(Commands.literal("info").executes(ctx -> {
                        if (ctx.getSource().getEntity() instanceof ServerPlayer sp) {
                            double cur = com.wereworld.worldgen.CorruptionManager.getCorruption(sp);
                            int stage = com.wereworld.worldgen.CorruptionManager.getStage(cur);
                            sp.sendSystemMessage(Component.literal(String.format(java.util.Locale.ROOT,
                                    "§d=== Corrupción Lunar: %.1f%% (Etapa %d/6) ===", cur, stage)));
                            for (int s = 0; s <= 6; s++) {
                                String mark = (s == stage) ? "§e▶ " : "§7";
                                sp.sendSystemMessage(Component.literal(mark + "Etapa " + s + " (")
                                        .append(Component.translatable("hud.wereworld.corruption_stage.name." + s))
                                        .append(Component.literal("): §f"))
                                        .append(Component.translatable("hud.wereworld.corruption_stage.desc." + s)));
                            }
                            return 1;
                        }
                        return 0;
                    }))
                    .then(Commands.argument("delta", com.mojang.brigadier.arguments.IntegerArgumentType.integer(-100, 100))
                        .requires(src -> src.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER))
                        .executes(ctx -> {
                            if (ctx.getSource().getEntity() instanceof ServerPlayer sp) {
                                int d = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "delta");
                                com.wereworld.worldgen.CorruptionManager.addCorruption(sp, d);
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

    private static int executeDance(CommandSourceStack source) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.translatable("message.wereworld.players_only"));
            return 0;
        }
        if (!LycanthropyManager.isLycanthrope(player) || !LycanthropyManager.isTransformed(player)) {
            source.sendFailure(Component.translatable("message.wereworld.dance_werewolf_only"));
            return 0;
        }
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                player, new com.wereworld.network.SyncDancePayload(player.getId(), 160));
        player.sendSystemMessage(Component.translatable("message.wereworld.dance_started"));

        var dancingPack = player.level().getEntitiesOfClass(
                com.wereworld.entity.WerewolfEntity.class,
                player.getBoundingBox().inflate(24.0),
                w -> w.isAlive() && w.isDancing()
        );
        if (!dancingPack.isEmpty()) {
            player.getPersistentData().putBoolean("wereworld_ach_pack_dance", true);
            player.sendSystemMessage(Component.translatable("message.wereworld.ach_pack_dance_unlocked"));
        }
        return 1;
    }

    private static int executeLocate(CommandSourceStack source, String target) {
        var level = source.getLevel();
        var origin = net.minecraft.core.BlockPos.containing(source.getPosition());
        net.minecraft.core.BlockPos found = null;

        switch (target) {
            case "dark_pine_forest" -> {
                var pair = level.findClosestBiome3d(
                        h -> h.is(com.wereworld.worldgen.ModBiomeInjector.DARK_PINE_FOREST_KEY),
                        origin, 6400, 32, 64);
                if (pair != null) {
                    found = pair.getFirst();
                }
            }
            case "nyxar_dungeon" -> found = com.wereworld.worldgen.WereWorldStructureGenerator
                    .getDataPublic(level.getServer().overworld()).findNearestDungeon(origin);
            case "hunter_cabin" -> found = com.wereworld.worldgen.WereWorldStructureGenerator
                    .getDataPublic(level.getServer().overworld()).findNearestCabin(origin);
            case "hunter_village" -> {
                var ow = level.getServer().overworld();
                found = com.wereworld.worldgen.WereWorldStructureGenerator.getDataPublic(ow).findNearestHunterVillage(origin);
                if (found == null) {
                    found = predictNearestGridCenter(origin, 20, 6, 6);
                }
            }
            case "wolf_nation" -> {
                var ow = level.getServer().overworld();
                found = com.wereworld.worldgen.WereWorldStructureGenerator.getDataPublic(ow).findNearestWolfNation(origin);
                if (found == null) {
                    found = predictNearestGridCenter(origin, 22, 15, 15);
                }
            }
            case "wild_den" -> {
                var ow = level.getServer().overworld();
                found = com.wereworld.worldgen.WereWorldStructureGenerator.getDataPublic(ow).findNearestWildDen(origin);
                if (found == null) {
                    found = predictNearestGridCenter(origin, 19, 10, 10);
                }
            }
            case "cerberus_bastion" -> found = findNearestRegion(level, "cerberus_bastion_", origin);
            case "pit_of_fallen" -> found = findNearestRegion(level, "pit_of_fallen_", origin);
            default -> {
                source.sendFailure(Component.translatable("message.wereworld.locate_unknown", target));
                return 0;
            }
        }

        if (found == null) {
            source.sendFailure(Component.translatable("message.wereworld.locate_not_found", target));
            return 0;
        }
        final var f = found;
        Component coords = net.minecraft.network.chat.ComponentUtils.wrapInSquareBrackets(
                Component.literal(f.getX() + ", " + f.getY() + ", " + f.getZ())
        ).withStyle(style -> style
                .withColor(net.minecraft.ChatFormatting.GREEN)
                .withClickEvent(new net.minecraft.network.chat.ClickEvent.SuggestCommand("/tp @s " + f.getX() + " " + (f.getY() + 2) + " " + f.getZ())));
        source.sendSuccess(() -> Component.translatable("message.wereworld.locate_found", target, coords), false);
        return 1;
    }

    private static net.minecraft.core.BlockPos findNearestRegion(net.minecraft.server.level.ServerLevel level, String prefix, net.minecraft.core.BlockPos from) {
        net.minecraft.core.BlockPos best = null;
        double bestSq = Double.MAX_VALUE;
        for (var reg : com.wereworld.dungeon.DungeonProtectionSavedData.get(level).getRegions()) {
            if (reg.id().startsWith(prefix)) {
                var center = new net.minecraft.core.BlockPos(
                        (reg.minX() + reg.maxX()) / 2,
                        reg.minY() + 3,
                        (reg.minZ() + reg.maxZ()) / 2);
                double d = center.distSqr(from);
                if (d < bestSq) {
                    bestSq = d;
                    best = center;
                }
            }
        }
        return best;
    }

    private static net.minecraft.core.BlockPos predictNearestGridCenter(net.minecraft.core.BlockPos origin, int grid, int offX, int offZ) {
        int ocx = Math.floorDiv(origin.getX(), 16);
        int ocz = Math.floorDiv(origin.getZ(), 16);
        int bestCx = Math.floorDiv(ocx, grid) * grid + offX;
        int bestCz = Math.floorDiv(ocz, grid) * grid + offZ;
        return new net.minecraft.core.BlockPos(bestCx * 16 + 8, 80, bestCz * 16 + 8);
    }
}
