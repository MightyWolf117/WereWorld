package com.wereworld.client.gui;

import com.wereworld.registry.ModBlocks;
import com.wereworld.registry.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Catálogo bilingüe completo de WereWorld v3.0.0 para el Bestiario 3D y Wiki ({@link WereWorldCodexScreen}).
 */
public final class CodexData {

    public enum CanvasKind {
        BARS_AND_RING,
        CORRUPTION_WHEEL,
        ITEM_ROW_AND_BARS,
        SMITHING_FLOW_AND_BARS,
        KARMA_BALANCE
    }

    public record BestiaryEntry(
            String entityId,
            int accentColor,
            String tierEs,
            String tierEn,
            String nameEs,
            String nameEn,
            String roleEs,
            String roleEn,
            float[] radar5,
            String hpText,
            float hpRatio,
            String atkText,
            float atkRatio,
            String defText,
            float defRatio,
            String spdText,
            float spdRatio,
            List<String> tagsEs,
            List<String> tagsEn,
            List<String> detailsEs,
            List<String> detailsEn
    ) {
    }

    public record MetricBar(
            String labelEs,
            String labelEn,
            String valEs,
            String valEn,
            float ratio,
            int color
    ) {
    }

    public record WikiTopic(
            String listLabelEs,
            String listLabelEn,
            String titleEs,
            String titleEn,
            String badgeEs,
            String badgeEn,
            int accentColor,
            CanvasKind canvasKind,
            int ringTotal,
            int ringActive,
            String ringTopEs,
            String ringTopEn,
            String ringSubEs,
            String ringSubEn,
            List<MetricBar> bars,
            Supplier<List<ItemStack>> iconSupplier,
            List<String> bulletsEs,
            List<String> bulletsEn
    ) {
    }

    private CodexData() {
    }

    private static void addIfPresent(List<ItemStack> out, DeferredItem<Item> holder) {
        if (holder != null) {
            out.add(new ItemStack(holder.get()));
        }
    }

    private static List<ItemStack> accessories(String... ids) {
        List<ItemStack> list = new ArrayList<>();
        for (String id : ids) {
            addIfPresent(list, ModItems.RPG_ACCESSORIES.get(id));
        }
        return list;
    }

    private static List<ItemStack> minerals(String... ids) {
        List<ItemStack> list = new ArrayList<>();
        for (String id : ids) {
            addIfPresent(list, ModItems.ENCHANTED_MINERALS.get(id));
        }
        return list;
    }

    public static final int[] CORRUPTION_COLORS = {
            0xFF38BDF8, 0xFFA78BFA, 0xFFF59E0B, 0xFFF97316, 0xFFEF4444, 0xFF9333EA
    };

    public static final List<BestiaryEntry> BESTIARY = List.of(
            new BestiaryEntry(
                    "wereworld:werewolf",
                    0xFFD97706,
                    "HOSTIL",
                    "HOSTILE",
                    "Licántropo Común",
                    "Common Werewolf",
                    "Depredador Nocturno · Manada",
                    "Night Predator · Pack",
                    new float[]{0.32F, 0.30F, 0.38F, 0.78F, 0.42F},
                    "16 / 26 / 42", 0.24F,
                    "3 / 5.5 / 7.5", 0.28F,
                    "0 (+8 Noche)", 0.45F,
                    "0.35", 0.78F,
                    List.of("Plata x2.5", "Huye Wolfsbane", "Mordida 8/24/35%"),
                    List.of("Silver x2.5", "Flees Wolfsbane", "Bite 8/24/35%"),
                    List.of(
                            "§6• Furia Nocturna: §f+8 Armadura de noche y desgaste x2 en armadura no-Wolfita.",
                            "§b• Hijo de la Luna: §fCura 2.5 HP/3s en Batalla Sangrienta y +20% Res/renovación.",
                            "§c• Colmillo Afilado: §f+8% Prob. Crít/2s (máx 80%); luego +30% Daño Crít/golpe.",
                            "§e• Manada: §f+8% stats por lobo cercano (máx 40%) + 0.2% robo de vida extra.",
                            "§a• Fuerza de la Naturaleza: §f+10% HP máx/entidad en 30m (14% HP máx golpe)."
                    ),
                    List.of(
                            "§6• Night Fury: §f+8 Armor at night & 2x wear on non-Wolfite armor.",
                            "§b• Son of the Moon: §fHeals 2.5 HP/3s in Bloody Battle & +20% Res/refresh.",
                            "§c• Sharp Fang: §f+8% Crit%/2s (max 80%); then +30% Crit Dmg per hit taken.",
                            "§e• Pack: §f+8% stats per nearby wolf (max 40%) + 0.2% extra lifesteal.",
                            "§a• Force of Nature: §f+10% Max HP/entity in 30m (14% Max HP strike)."
                    )
            ),
            new BestiaryEntry(
                    "wereworld:alpha_werewolf",
                    0xFFEA580C,
                    "ÉLITE",
                    "ELITE",
                    "Licántropo Alfa",
                    "Alpha Werewolf",
                    "Líder de Manada · Mini-Jefe",
                    "Pack Leader · Mini-Boss",
                    new float[]{0.52F, 0.50F, 0.44F, 0.88F, 0.65F},
                    "30 / 50 / 80", 0.42F,
                    "5.5 / 9 / 12", 0.46F,
                    "0 (+8 Noche)", 0.45F,
                    "0.38", 0.88F,
                    List.of("Manada Fija", "Mordida 30/50/75%", "Drop: Carne Alfa"),
                    List.of("Fixed Pack", "Bite 30/50/75%", "Drop: Alpha Meat"),
                    List.of(
                            "§6• Pasiva [Manada] Garantizada: §fLidera manadas y escala con aliados a <=100m.",
                            "§c• Infección Letal: §fProbabilidad de mordida 30% Fácil / 50% Normal / 75% Difícil.",
                            "§e• Aullido y Sangrado: §fMayor alcance, salto brutal y resistencia frente a no-plata.",
                            "§d• Botín Clave: §fCarne de Alfa, Restos de Licántropo y Plantilla de Wolfita."
                    ),
                    List.of(
                            "§6• Guaranteed [Pack]: §fLeads packs and scales with allies within 100m.",
                            "§c• Lethal Bite: §fInfection rate 30% Easy / 50% Normal / 75% Hard.",
                            "§e• Howl & Bleed: §fLonger reach, brutal leap and heavy armor pressure.",
                            "§d• Key Drops: §fAlpha Meat, Werewolf Remains & Wolfite Upgrade Template."
                    )
            ),
            new BestiaryEntry(
                    "wereworld:druid_werewolf",
                    0xFF10B981,
                    "SOPORTE",
                    "SUPPORT",
                    "Licántropo Druida",
                    "Druid Werewolf",
                    "Chamán Lupino · Aliado / Soporte",
                    "Lupine Shaman · Support / Ally",
                    new float[]{0.44F, 0.54F, 0.40F, 0.70F, 0.55F},
                    "28 / 45 / 65", 0.36F,
                    "6 / 12 / 16", 0.55F,
                    "0 (+8 Noche)", 0.42F,
                    "0.34", 0.70F,
                    List.of("Skin Bioma", "Cura 200% Atq", "Drop: Bastón"),
                    List.of("Biome Skin", "200% Atk Heal", "Drop: Staff"),
                    List.of(
                            "§a• Rol Hostil: §fCura (200% Atq) y fortalece al Alfa cada 30s; +10% HP máx.",
                            "§b• Rol Aliado (Nación de los Lobos >=2.5x): §f+50% PV del jugador.",
                            "§e• 5 Vínculos: §f+50% Def como daño, transfiere debuffs, +0.1% Robo/10 Atq,",
                            "  §f-20% daño final recibido y +80% Perforación como Daño Crítico.",
                            "§d• Drop: §fBastón de Druida (se mantiene mientras no ayudes a otras facciones)."
                    ),
                    List.of(
                            "§a• Hostile Role: §fHeals (200% Atk) & buffs Alpha every 30s; +10% Max HP.",
                            "§b• Ally Role (Wolf Nation >=2.5x): §fStarts with +50% of player Max HP.",
                            "§e• 5 Bonds: §f+50% Def as dmg, absorbs debuffs, +0.1% Lifesteal/10 Atk,",
                            "  §f-20% final damage taken & +80% Piercing as Crit Damage.",
                            "§d• Drop: §fDruid Staff (leaves if you aid Hunters or Wild Pack)."
                    )
            ),
            new BestiaryEntry(
                    "wereworld:hunter",
                    0xFF38BDF8,
                    "FACCIÓN",
                    "FACTION",
                    "Cazador",
                    "Hunter",
                    "Infantería · Orden de Cazadores",
                    "Infantry · Order of Hunters",
                    new float[]{0.34F, 0.30F, 0.48F, 0.62F, 0.40F},
                    "40.0", 0.30F,
                    "7.0", 0.32F,
                    "6.0", 0.48F,
                    "0.32", 0.62F,
                    List.of("Espada Plata", "Patrulla x4", "Karma < 0 Hostil"),
                    List.of("Silver Sword", "Patrol x4", "Hostile Karma<0"),
                    List.of(
                            "§b• Equipo: §fArmadura de Acero, Espada de Plata y pociones de Wolfsbane.",
                            "§e• Presencia: §fPatrullas de 4, Cabañas, Cotos (radio 20b) y Aldeas de Cazadores.",
                            "§c• Emboscada: §fAtaca hasta 25% PV con Veneno de Plata máx. en misiones de lobos.",
                            "§a• Karma/Forma: §fNeutral con Karma >=0 humano; hostil en forma bestia."
                    ),
                    List.of(
                            "§b• Gear: §fSteel Armor, Silver Sword and Wolfsbane potions.",
                            "§e• Presence: §fSquads of 4, Cabins, Outposts (20m) & Hunter Villages.",
                            "§c• Ambush: §fStrikes down to 25% HP with max Silver Poison during wolf quests.",
                            "§a• Karma/Form: §fNeutral when human Karma >=0; hostile in beast form."
                    )
            ),
            new BestiaryEntry(
                    "wereworld:hunter_archer",
                    0xFF0EA5E9,
                    "FACCIÓN",
                    "FACTION",
                    "Cazador Arquero",
                    "Hunter Archer",
                    "Tirador · Murallas de Plata",
                    "Marksman · Silver Walls",
                    new float[]{0.30F, 0.32F, 0.46F, 0.64F, 0.44F},
                    "36.0", 0.28F,
                    "7.0 (Arco)", 0.34F,
                    "6.0", 0.46F,
                    "0.32", 0.64F,
                    List.of("Arco Plata", "Alcance", "Escuadrón Aliado"),
                    List.of("Silver Bow", "Ranged", "Ally Squad"),
                    List.of(
                            "§b• Tirador de Muralla: §fProtege las aldeas amuralladas de plata con Arcos de Plata.",
                            "§c• Especialidad: §fMantiene presión constante a distancia contra licántropos.",
                            "§a• Invocación de Facción: §fCon >=2.5x rep. Cazador invocas 2 espadas + 2 arqueros."
                    ),
                    List.of(
                            "§b• Wall Marksman: §fGuards silver-walled villages using Silver Bows.",
                            "§c• Specialty: §fApplies sustained ranged pressure against werewolves.",
                            "§a• Faction Summon: §fAt >=2.5x Hunter rep summon 2 swords + 2 archers."
                    )
            ),
            new BestiaryEntry(
                    "wereworld:hunter_leader",
                    0xFF2563EB,
                    "NPC / LÍDER",
                    "NPC / LEADER",
                    "Líder Cazador",
                    "Hunter Leader",
                    "Comandante · Misiones y Portal",
                    "Commander · Quests & Portal",
                    new float[]{0.50F, 0.46F, 0.68F, 0.62F, 0.52F},
                    "80.0", 0.46F,
                    "11.0", 0.44F,
                    "10.0", 0.68F,
                    "0.32", 0.62F,
                    List.of("Misiones", "Plata Bendita", "Portal Lunar"),
                    List.of("Quests", "Blessed Silver", "Lunar Portal"),
                    List.of(
                            "§b• Misiones: §fAsalto a aldeas de lobos, caza de Alfas, Wither y suministros.",
                            "§e• Recompensa Lunar: §fEntrega Armadura de Plata Bendita (-80% corrupción).",
                            "§6• Portal de Aldea: §fAbre acceso escoltado por 4 cazadores (se corrompen en 3m)."
                    ),
                    List.of(
                            "§b• Quests: §fWolf village raids, Alpha hunts, Wither kills & crafting orders.",
                            "§e• Lunar Grant: §fProvides Blessed Silver Armor (-80% corruption rate).",
                            "§6• Village Portal: §fEscorted by 4 hunters (they corrupt after 3 minutes)."
                    )
            ),
            new BestiaryEntry(
                    "wereworld:true_werewolf",
                    0xFFF59E0B,
                    "CIVILIZADO",
                    "CIVILIZED",
                    "Licántropo Verdadero",
                    "True Werewolf",
                    "Nación de los Lobos · Guardia/Comercio",
                    "Wolf Nation · Guard / Trader",
                    new float[]{0.44F, 0.40F, 0.48F, 0.68F, 0.45F},
                    "55.0", 0.36F,
                    "9.0", 0.38F,
                    "6.0", 0.48F,
                    "0.33", 0.68F,
                    List.of("-50% Precios", "Karma >=0", "Aldea Alta"),
                    List.of("-50% Prices", "Karma >=0", "High Village"),
                    List.of(
                            "§6• Comercio Lunar: §fIntercambia recursos; -50% precios aliado a la Nación.",
                            "§a• Guardia de Ciudad: §fNeutral con Karma positivo; te defiende en su territorio.",
                            "§c• Traición: §fAtacar la aldea o bajar de -20 Karma los vuelve hostiles."
                    ),
                    List.of(
                            "§6• Lunar Trade: §fTrades resources; -50% prices when allied to Wolf Nation.",
                            "§a• City Guard: §fNeutral at positive Karma; defends allies inside village.",
                            "§c• Betrayal: §fRaiding or dropping below -20 Karma turns guards hostile."
                    )
            ),
            new BestiaryEntry(
                    "wereworld:okchan",
                    0xFFEAB308,
                    "NPC / LÍDER",
                    "NPC / LEADER",
                    "Okchan, Alfa Verdadero",
                    "Okchan, True Alpha",
                    "Líder · Nación de los Lobos",
                    "Leader · Wolf Nation",
                    new float[]{0.76F, 0.68F, 0.78F, 0.74F, 0.72F},
                    "220.0", 0.70F,
                    "18.0", 0.68F,
                    "12.0", 0.78F,
                    "0.34", 0.74F,
                    List.of("Lore", "Control Mágico", "Misiones"),
                    List.of("Lore", "Magic Control", "Quests"),
                    List.of(
                            "§6• Líder en Esmoquin: §fRevela que los salvajes perdieron el juicio por la maldición.",
                            "§b• Control Mágico: §f-40% velocidad de corrupción (+20% al alternar forma).",
                            "§e• Misiones: §fCacería, combate y recolección con riesgo de emboscada cazadora."
                    ),
                    List.of(
                            "§6• Tuxedo Leader: §fReveals wild wolves lost their minds to the curse.",
                            "§b• Magic Control: §f-40% corruption rate (+20% on every form toggle).",
                            "§e• Quests: §fHunting, combat and supply runs (trigger Hunter ambush)."
                    )
            ),
            new BestiaryEntry(
                    "wereworld:nyxar_boss",
                    0xFFA855F7,
                    "JEFE FINAL",
                    "FINAL BOSS",
                    "Nyxar, Verdugo Arcano",
                    "Nyxar, Arcane Boss",
                    "5º Piso · Calabozo de Licántropos",
                    "5th Floor · Werewolf Dungeon",
                    new float[]{0.84F, 0.92F, 0.80F, 0.98F, 0.96F},
                    "160 / 240 / 360", 0.82F,
                    "14 / 22 / 28", 0.94F,
                    "12.0", 0.80F,
                    "0.40", 0.98F,
                    List.of("Inmune Plata", "Cap 25% HP", "4 Fases"),
                    List.of("Silver Immune", "25% HP Cap", "4 Phases"),
                    List.of(
                            "§5• Plata Maldita: §fInmune a plata/Wolfsbane. +1000% stats y +500% botín Luna Roja.",
                            "§e• Límite de Daño: §fMáx 25% HP por golpe. Escala por licántropos caídos.",
                            "§c• 4 Fases: §fF1 Distancia/esbirros | F2 Sangrado 10s | F3 Solo melee | F4 Purga.",
                            "§d• Botín: §fFragmento de Energía Arcana (para forjar Wolfita Verdadera)."
                    ),
                    List.of(
                            "§5• Cursed Silver: §fSilver/Wolfsbane immune. +1000% stats in Red Moon.",
                            "§e• Damage Cap: §fMax 25% Max HP per hit. Scales per fallen dungeon wolf.",
                            "§c• 4 Phases: §fP1 Ranged/adds | P2 10s Bleed | P3 Melee only | P4 Purge.",
                            "§d• Drop: §fArcane Energy Fragment (used to forge True Wolfite)."
                    )
            ),
            new BestiaryEntry(
                    "wereworld:cerberus_boss",
                    0xFFEF4444,
                    "JEFE NETHER",
                    "NETHER BOSS",
                    "Cerbero, Guardián",
                    "Cerberus, Guardian",
                    "Bastión del Nether · 3 Cabezas",
                    "Nether Bastion · 3 Heads",
                    new float[]{1.00F, 0.96F, 0.92F, 0.82F, 1.00F},
                    "450.0", 1.00F,
                    "24.0", 0.88F,
                    "14.0", 0.92F,
                    "0.36", 0.82F,
                    List.of("Cap 30% HP", "+20% Robo ∞", "No Espinas"),
                    List.of("30% HP Cap", "+20% Lifesteal ∞", "No Thorns"),
                    List.of(
                            "§c• Regla de Balance (Cap 30%): §fNo recibe más del 30% de su HP máx. por golpe.",
                            "§4• Castigo al Cap: §fSi recibe el cap, recupera 50% del daño y +20% Robo ∞.",
                            "§6• Inmunidades: §fFuego, Espinas vanilla y Espinas Ígneas no le afectan.",
                            "§e• 4 Fases & Drop: §fBolas de fuego/almas; dropea Corazón de Cerbero."
                    ),
                    List.of(
                            "§c• Balance Rule (30% Cap): §fCannot take over 30% Max HP in a single hit.",
                            "§4• Cap Trigger: §fHitting the cap heals 50% of damage & adds +20% Lifesteal ∞.",
                            "§6• Immunities: §fFire, Thorns enchant & Fire Thorns have zero effect.",
                            "§e• 4 Phases & Drop: §fFire/Soul barrages; drops Cerberus Heart."
                    )
            )
    );

    public static final List<WikiTopic> SKILLS_TOPICS = List.of(
            new WikiTopic(
                    "Progresión 0–100", "Progression 0–100",
                    "Progresión RPG y Puntos", "RPG Progression & Points",
                    "NV. 0–100", "LV. 0–100",
                    0xFFF59E0B, CanvasKind.BARS_AND_RING,
                    10, 10, "NV 100", "LV 100", "+500%", "+500%",
                    List.of(
                            new MetricBar("Bono pasivo/nivel", "Passive bonus/level", "+5% (sin Robo/Res)", "+5% (no LS/Res)", 0.72F, 0xFFF59E0B),
                            new MetricBar("Puntos por nivel", "Points per level", "3 pts (+1/+5/+10)", "3 pts (+1/+5/+10)", 0.60F, 0xFF38BDF8),
                            new MetricBar("Reinicio de Build", "Build Reset cost", "50 XP (+10 c/vez)", "50 XP (+10/use)", 0.50F, 0xFFEF4444)
                    ),
                    List::of,
                    List.of(
                            "§e• XP Independiente: §fEmpieza en Nv.0 (1000 XP para Nv.1); no consume XP vanilla.",
                            "§a• Fuentes: §fBajas hostiles/neutrales y logros vanilla o de otros mods (~200 XP).",
                            "§b• Categorías: §fInvierte puntos en Ataque, Defensa o Vida (+1% toda la categoría).",
                            "§c• Reinicio: §fDevuelve todos los puntos; costo base 50 Niveles XP (+10 por reinicio)."
                    ),
                    List.of(
                            "§e• Separate XP: §fStarts at Lv.0 (1000 XP to Lv.1); never consumes vanilla XP.",
                            "§a• Sources: §fMob kills (hostiles yield more) & any mod/vanilla advancement.",
                            "§b• Categories: §fSpend points in Attack, Defense or Health (+1% whole group).",
                            "§c• Reset: §fRefunds all points; costs 50 XP levels (+10 per reset)."
                    )
            ),
            new WikiTopic(
                    "Agilidad y Combos", "Agility & Combos",
                    "Entrenamiento de Agilidad", "Agility Training & Combos",
                    "DESBLOQUEOS", "UNLOCKS",
                    0xFF22C55E, CanvasKind.BARS_AND_RING,
                    3, 3, "NV 40", "LV 40", "3 Hitos", "3 Tiers",
                    List.of(
                            new MetricBar("Reducción caída/expl.", "Fall/blast reduction", "-0.1% / pt Agi", "-0.1% / Agi pt", 0.50F, 0xFF22C55E),
                            new MetricBar("Nv.10 Evasión Expl.", "Lv.10 Blast Evade", "Prob. dinámica", "Dynamic chance", 0.25F, 0xFF38BDF8),
                            new MetricBar("Nv.40 Combo Mazo 3D", "Lv.40 3D Mace Slam", "Radio 3 bloques", "3-block radius", 1.00F, 0xFFF59E0B)
                    ),
                    () -> List.of(new ItemStack(Items.MACE)),
                    List.of(
                            "§a• Entrenamiento: §fBase 1 (100 XP entrenam.); sube al correr 1K blq, caer o sobrevivir explosiones.",
                            "§b• Nv.10 — Evasión de Explosiones: §fProbabilidad de eludir por completo explosiones.",
                            "§e• Nv.20 — Impulso en Pared: §fSalto potenciado al tocar muros laterales.",
                            "§6• Nv.40 — Combo Mazo 3D: §fCaída cinemática garantizada en área de 3 bloques (forma lobo)."
                    ),
                    List.of(
                            "§a• Training: §fStarts at 1 (100 XP); train by sprinting 1K blocks, falls & blasts.",
                            "§b• Lv.10 — Blast Evasion: §fChance to completely dodge incoming explosions.",
                            "§e• Lv.20 — Wall Boost: §fPowered vertical jump boost while touching walls.",
                            "§6• Lv.40 — 3D Mace Combo: §fGuaranteed cinematic 3-block AoE mace slam in wolf form."
                    )
            ),
            new WikiTopic(
                    "Karma x2 y Alfa", "Karma x2 & Alpha",
                    "Karma Exclusivo x2 y Alfa", "Exclusive Karma x2 & Alpha",
                    "EXCLUSIVO x2", "EXCLUSIVE x2",
                    0xFF38BDF8, CanvasKind.KARMA_BALANCE,
                    2, 2, "x2", "x2", "KARMA", "KARMA",
                    List.of(
                            new MetricBar("Stats Alfa Especiales", "Alpha Special Stats", "5 stats (máx 20)", "5 stats (max 20)", 0.80F, 0xFFF59E0B),
                            new MetricBar("Costo por mejora Alfa", "Cost per Alpha pt", "1 Pto Evo / Corazón", "1 Evo Pt / Heart", 0.50F, 0xFFEF4444)
                    ),
                    () -> {
                        List<ItemStack> l = new ArrayList<>();
                        addIfPresent(l, ModItems.CERBERUS_HEART);
                        return l;
                    },
                    List.of(
                            "§b• Karma Positivo (Control x2): §fSolo activa Control y duplica bonos (Regen, Suerte, Comida).",
                            "§c• Karma Negativo (Salvaje x2): §fSolo activa Salvaje y duplica bonos (Daño, Robo, Carrera [B]).",
                            "§7• Karma 0: §fAmbas ramas funcionan a x1. Pantallas divididas: Karma, Dominación y Alfa.",
                            "§6• Ascensión Alfa: §fMejora Vida, Def, Vel, Salto y Atq con 1 Pto. Evolución o 1 Corazón Cerbero."
                    ),
                    List.of(
                            "§b• Positive Karma (Control x2): §fOnly Control active, doubled (Regen, Luck, Food).",
                            "§c• Negative Karma (Wild x2): §fOnly Wild active, doubled (Dmg, Lifesteal, Sprint [B]).",
                            "§7• Karma 0: §fBoth branches run at x1. Dedicated Karma, Domination & Alpha windows.",
                            "§6• Alpha Ascension: §fUpgrade HP, Def, Spd, Jump & Atk using 1 Evo Pt or 1 Cerberus Heart."
                    )
            ),
            new WikiTopic(
                    "Activas [X] y [G]", "Actives [X] & [G]",
                    "Tormenta y Esencia Corrupta", "Fang Storm & Corrupt Essence",
                    "[X] · [G]", "[X] · [G]",
                    0xFFEF4444, CanvasKind.BARS_AND_RING,
                    2, 2, "[X]/[G]", "[X]/[G]", "Activas", "Actives",
                    List.of(
                            new MetricBar("Tormenta de Colmillos [X]", "Fang Storm [X]", "300% -> 80% Atq", "300% -> 80% Atk", 0.90F, 0xFFEF4444),
                            new MetricBar("Esencia Corrupta [G]", "Corrupt Essence [G]", "Aceleración 1:6", "1:6 Time Scale", 0.85F, 0xFFA855F7)
                    ),
                    () -> {
                        List<ItemStack> l = new ArrayList<>();
                        addIfPresent(l, ModItems.TRUE_WOLFITE_KNIFE);
                        addIfPresent(l, ModItems.HARVESTER_SCYTHE);
                        return l;
                    },
                    List.of(
                            "§c• Tormenta de Colmillos [X]: §fReq: >=80% Hambre y Sat., arma pequeña (cuchillo/azada/guadaña).",
                            "  §f10s, radio 20b (±8y), apaga IA para filtrar objetivos, ignora pasivas, 40% crít, -60s forma.",
                            "§5• Esencia Corrupta [G]: §fReq: Licántropo, >=70% Corrupción y >30 Agilidad.",
                            "  §fModo Sandevistan 1:6 (radio 64b); consume 1/s (Sat -> Hambre -> Vida), sin comer."
                    ),
                    List.of(
                            "§c• Fang Storm [X]: §fReq: >=80% Hunger & Sat., small weapon (knife/hoe/scythe).",
                            "  §f10s, 20m radius (±8y), pauses AI to filter targets, ignores caps, 40% crit, 60s lock.",
                            "§5• Corrupt Essence [G]: §fReq: Werewolf, >=70% Corruption & >30 Agility.",
                            "  §f1:6 Sandevistan mode (64m); drains 1/s (Sat -> Hunger -> HP), no eating."
                    )
            ),
            new WikiTopic(
                    "Ramas: APEX / Mist.", "Tree: APEX / Myst.",
                    "Depredación y Misticismo", "Predation & Mysticism",
                    "ÁRBOL RPG", "RPG TREE",
                    0xFFEC4899, CanvasKind.ITEM_ROW_AND_BARS,
                    50, 50, "50/50", "50/50", "2 Ramas", "2 Trees",
                    List.of(
                            new MetricBar("Depredación (50 pasos)", "Predation (50 steps)", "+30 Atq · +40% Crít", "+30 Atk · +40% Crit", 0.90F, 0xFFEF4444),
                            new MetricBar("Misticismo (50 pasos)", "Mysticism (50 steps)", "+50 HP · +250% XP", "+50 HP · +250% XP", 0.85F, 0xFF38BDF8)
                    ),
                    () -> List.of(
                            new ItemStack(ModBlocks.TRUE_WOLFITE_BLOCK.get()),
                            new ItemStack(Items.NETHERITE_BLOCK),
                            new ItemStack(ModItems.ARCANE_ENERGY_FRAGMENT.get()),
                            new ItemStack(Items.EMERALD_BLOCK),
                            new ItemStack(ModBlocks.WOLFITE_BLOCK.get())
                    ),
                    List.of(
                            "§c• Definitiva [Depredador APEX]: §f1 Blq. Wolfita Verd., 1 Blq. Netherita, 64 Frag. Arcano, 100 XP.",
                            "  §f+1% daño/1% HP restante; +2.5% Crít y +3% Daño Crít por 1.5% faltante; +10% Atq racha.",
                            "§d• Definitiva [Magia Espiritual]: §f100 XP, 128 Blq. Esmeralda, 10 Blq. Wolfita.",
                            "  §fConsume Botellas XP (15s), acumula x5 XP; cada 100 XP: +0.5% Res -> 50 Def -> repara 1%."
                    ),
                    List.of(
                            "§c• Ultimate [APEX Predator]: §f1 True Wolfite Blk, 1 Netherite Blk, 64 Arcane Frag, 100 XP.",
                            "  §f+1% dmg/1% left HP; +2.5% Crit & +3% Crit Dmg/1.5% missing HP; +10% Atk streak.",
                            "§d• Ultimate [Spirit Magic]: §f100 XP, 128 Emerald Blks, 10 Wolfite Blks.",
                            "  §fConsumes XP Bottles (15s), stores 5x XP; per 100 XP: +0.5% Res -> 50 Def -> 1% repair."
                    )
            ),
            new WikiTopic(
                    "Ramas: Mura / Ōkami", "Tree: Wall / Ōkami",
                    "Anochecer y Ōkami no kami", "Dusk & Ōkami no kami",
                    "DEFINITIVAS", "ULTIMATES",
                    0xFFD97706, CanvasKind.ITEM_ROW_AND_BARS,
                    50, 50, "DIOS", "GOD", "CD 90m", "90m CD",
                    List.of(
                            new MetricBar("Anochecer (50 pasos)", "Dusk (50 steps)", "+40 Def · +20% Res", "+40 Def · +20% Res", 0.85F, 0xFF94A3B8),
                            new MetricBar("Ōkami (50 pasos)", "Ōkami (50 steps)", "+60% Todo / +250% Rec", "+60% All / +250% Tkn", 1.00F, 0xFFF59E0B)
                    ),
                    () -> {
                        List<ItemStack> l = new ArrayList<>();
                        l.add(new ItemStack(ModBlocks.STEEL_BLOCK.get()));
                        addIfPresent(l, ModItems.ENCHANTED_MINERALS.get("steel"));
                        l.add(new ItemStack(Items.NETHERITE_BLOCK));
                        l.add(new ItemStack(ModBlocks.TRUE_WOLFITE_BLOCK.get()));
                        return l;
                    },
                    List.of(
                            "§b• Definitiva [Mura Inamovible]: §f640 Blq. Acero, 64 Acero Enc., 5 Blq. Netherita.",
                            "  §fTope 25% HP máx primer golpe (CD 10m); en CD +0.8% Def/3s (máx 50x).",
                            "§6• Definitiva [Ōkami no kami]: §f3 Def., 100+ HP, 64 Blq. Wolfita Verd., 100 XP.",
                            "  §f+30 Suerte; revive 75% HP, +100% Res (30s) y +50% Robo (1m). CD 90m."
                    ),
                    List.of(
                            "§b• Ultimate [Immovable Wall]: §f640 Steel Blks, 64 Ench. Steel, 5 Netherite Blks.",
                            "  §fCaps first hit at 25% Max HP (10m CD); on CD +0.8% Def/3s (max 50x).",
                            "§6• Ultimate [Ōkami no kami]: §f3 Ultimates, 100+ HP, 64 True Wolfite Blks, 100 XP.",
                            "  §f+30 Luck; revives at 75% HP, +100% Res (30s) & +50% Lifesteal (1m). 90m CD."
                    )
            )
    );

    public static final List<WikiTopic> RECIPES_TOPICS = List.of(
            new WikiTopic(
                    "Sets: Hierro/Oro/Dia", "Sets: Iron/Gold/Dia",
                    "Sets Accesorios I (2/4/6)", "Accessory Sets I (2/4/6)",
                    "BUILDS RPG", "RPG BUILDS",
                    0xFF38BDF8, CanvasKind.ITEM_ROW_AND_BARS,
                    6, 6, "6/6", "6/6", "Durab.", "Durab.",
                    List.of(
                            new MetricBar("Hierro (Golpe Blindado)", "Iron (Armored Strike)", "+20/45/70% Def (Atq=0)", "+20/45/70% Def (Atk=0)", 0.70F, 0xFF94A3B8),
                            new MetricBar("Oro (7 de la Suerte)", "Gold (Lucky 7)", "+15/38/60% Drops", "+15/38/60% Drops", 0.60F, 0xFFEAB308),
                            new MetricBar("Diamante (Dureza)", "Diamond (Reach/Pierce)", "50%+ Perf. -> Rango", "50%+ Pierce -> Reach", 0.85F, 0xFF38BDF8)
                    ),
                    () -> accessories("iron_gloves", "gold_necklace", "diamond_belt", "iron_pauldrons", "gold_earrings", "diamond_bracers"),
                    List.of(
                            "§7• Hierro (+12 Def/pz): §fAtaques escalan con Defensa (Atq fijado en 0).",
                            "§e• Oro (+3 Suerte/pz): §f+3% drops por 2 Suerte >30 (solo menas/mobs). Crít fijado en 0%.",
                            "§b• Diamante (+8 Atq/pz): §f+2% Perf./4 Atq >80; >100% da rango AoE y brillo Glowing.",
                            "§d• Durabilidad: §f240–1450; sin Irrompibilidad/Reparación (usa Aguante/Mano Benévola)."
                    ),
                    List.of(
                            "§7• Iron (+12 Def/pc): §fAttacks scale using Defense instead of Attack (Atk=0).",
                            "§e• Gold (+3 Luck/pc): §f+3% drops per 2 Luck >30 (ores/mobs only). Crit fixed at 0%.",
                            "§b• Diamond (+8 Atk/pc): §f+2% Pierce/4 Atk >80; >100% adds AoE reach & Glowing.",
                            "§d• Durability: §f240–1450; no Unbreaking/Mending (use Endurance/Benevolent Hand)."
                    )
            ),
            new WikiTopic(
                    "Sets: Neth/Wolf/W.V", "Sets: Neth/Wolf/T.W.",
                    "Sets Accesorios II (2/4/6)", "Accessory Sets II (2/4/6)",
                    "TOPE +300%", "CAP +300%",
                    0xFFA855F7, CanvasKind.ITEM_ROW_AND_BARS,
                    6, 6, "300%", "300%", "Tope", "Cap",
                    List.of(
                            new MetricBar("Netherite (Vitalidad)", "Netherite (Vitality)", "30% HP · Ignora Def", "30% HP · True Dmg", 0.78F, 0xFF64748B),
                            new MetricBar("Wolfita (Desatada)", "Wolfite (Unleashed)", "Absorción máx 60 HP", "Max 60 HP Absorb", 0.90F, 0xFFEF4444),
                            new MetricBar("W. Verd. (Unidad Perf.)", "True W. (Unity)", "+8/14/25% (tope 300%)", "+8/14/25% (300% cap)", 1.00F, 0xFFA855F7)
                    ),
                    () -> accessories("netherite_pauldrons", "wolfite_bracers", "true_wolfite_earrings", "netherite_belt", "wolfite_gloves", "true_wolfite_necklace"),
                    List.of(
                            "§8• Netherite (+15 HP/pz): §fAtq=0, -80% Perf; golpea 30% HP máx (+50% rest. en crít).",
                            "§c• Wolfita (+50% Daño Crít/pz): §fDef=0, mobs 100% crít, +30% Res. Crít/100% >300%.",
                            "  §fSi Daño Crít >400%: 5% del daño en Absorción (tope 60 = 300% HP base).",
                            "§d• W. Verdadera (+10 todo/pz): §f+8/14/25% todas las stats (sin superar 300% global)."
                    ),
                    List.of(
                            "§8• Netherite (+15 HP/pc): §fAtk=0, -80% Pierce; hits 30% Max HP (+50% rem. on crit).",
                            "§c• Wolfite (+50% Crit Dmg/pc): §fDef=0, mobs 100% crit, +30% Crit Res/100% >300%.",
                            "  §fIf Crit Dmg >400%: 5% dmg as Absorption (capped at 60 = 300% base HP).",
                            "§d• True Wolfite (+10 all/pc): §f+8/14/25% all stats (never exceeds 300% total cap)."
                    )
            ),
            new WikiTopic(
                    "Herrería / Heridas", "Smithing / Wounds",
                    "Mesa de Herrería y Cactus", "Smithing Table & Cactus",
                    "HERRERÍA", "SMITHING",
                    0xFFFF5722, CanvasKind.SMITHING_FLOW_AND_BARS,
                    4, 4, "-32%", "-32%", "4 Piezas", "4 Pieces",
                    List.of(
                            new MetricBar("Heridas Profundas (1–4 pz)", "Deep Wounds (1–4 pcs)", "-8 / -16 / -24 / -32%", "-8 / -16 / -24 / -32%", 0.80F, 0xFF22C55E),
                            new MetricBar("Plantillas Adicionales", "Supported Templates", "Wolfita / Netherita", "Wolfite / Netherite", 1.00F, 0xFFA855F7)
                    ),
                    () -> List.of(
                            new ItemStack(ModItems.LUPINE_GREATSWORD.get()),
                            new ItemStack(ModItems.WOLFITE_UPGRADE_TEMPLATE.get()),
                            new ItemStack(ModItems.CERBERUS_HEART.get()),
                            new ItemStack(ModItems.INFERNAL_PREDATOR_BLADE.get())
                    ),
                    List.of(
                            "§6• Espada Infernal (Herrería): §fEspadón Lupino + Plantilla Wolfita + Corazón Cerbero.",
                            "§a• Heridas Profundas: §fCualquier armadura + Plantilla Wolfita/Netherita + §2Cactus§f.",
                            "  §fCada pieza reduce la curación/robo enemigo en 8% (hasta 32% con 4 piezas).",
                            "§e• Ejemplo: §f10% robo sobre 100 de daño -> 10.0 bruto -> §a6.8§f final con -32%."
                    ),
                    List.of(
                            "§6• Infernal Blade (Smithing): §fLupine Greatsword + Wolfite Template + Cerberus Heart.",
                            "§a• Deep Wounds: §fAny armor + Wolfite/Netherite Template + §2Cactus§f.",
                            "  §fEach piece cuts enemy healing/lifesteal by 8% (up to 32% with full set).",
                            "§e• Example: §f10% lifesteal on 100 dmg -> 10.0 raw -> §a6.8§f final with -32%."
                    )
            ),
            new WikiTopic(
                    "Arsenal y Armaduras", "Arsenal & Armor",
                    "Armas Únicas y Bestiales", "Unique Weapons & Beast Armor",
                    "3D MODERN", "MODERN 3D",
                    0xFFD97706, CanvasKind.ITEM_ROW_AND_BARS,
                    6, 6, "3D", "3D", "Dual", "Dual",
                    List.of(
                            new MetricBar("Garras Blindadas (5 tiers)", "Armored Claws (5 tiers)", "x2 Lobos · Dual", "2x Wolf · Dual", 0.80F, 0xFFEF4444),
                            new MetricBar("Wolfita Verdadera", "True Wolfite", "3x Netherita · Inm.", "3x Netherite · Imm.", 1.00F, 0xFFA855F7)
                    ),
                    () -> List.of(
                            new ItemStack(ModItems.PRIMORDIAL_WOLF_FANG.get()),
                            new ItemStack(ModItems.INFERNAL_PREDATOR_BLADE.get()),
                            new ItemStack(ModItems.ASCENDED_HUNTER_BOW.get()),
                            new ItemStack(ModItems.CURSED_WARRIOR_AXE.get()),
                            new ItemStack(ModItems.HARVESTER_SCYTHE.get()),
                            new ItemStack(ModItems.WOLFITE_ARMORED_CLAWS.get())
                    ),
                    List.of(
                            "§c• Armas Únicas: §fColmillo (+300% Atq karma -), Espadón (arrojable), Espada Infernal,",
                            "  §fArco Ascendido (+50 nv XP), Hacha Maldita (giro/90% HP) y Guadaña (10m).",
                            "§6• Armaduras Bestia: §fBlindaje Ligero (+40% Res/tregua), Hielo Fase 0 (anti-calor),",
                            "  §fGuardián Infernal (espinas ígneas), Samurái Lupino y Plata Bendita (-80% corr.)."
                    ),
                    List.of(
                            "§c• Unique Weapons: §fFang (+300% Atk neg karma), Greatsword, Infernal Blade,",
                            "  §fAscended Bow (+50 XP lv), Cursed Axe (spin/90% HP) & Scythe (10m boomerang).",
                            "§6• Beast Armor: §fLight Armor (+40% Res/truce), Ice Phase 0 (heat immune),",
                            "  §fInfernal Guardian (fire thorns), Lupine Samurai & Blessed Silver (-80% corr.)."
                    )
            ),
            new WikiTopic(
                    "Encantos y Minerales", "Enchants & Minerals",
                    "Reroll Híbrido y Minerales", "Hybrid Reroll & Minerals",
                    "+20% PROB.", "+20% RATE",
                    0xFF38BDF8, CanvasKind.ITEM_ROW_AND_BARS,
                    10, 10, "100%", "100%", "Garant.", "Pity",
                    List.of(
                            new MetricBar("Garantizado (XP)", "Guaranteed (XP)", "100 rerolls XP", "100 XP rerolls", 0.50F, 0xFF22C55E),
                            new MetricBar("Garantizado (Mineral)", "Guaranteed (Ore)", "1000 minerales", "1000 minerals", 0.80F, 0xFF38BDF8)
                    ),
                    () -> minerals("iron", "gold", "steel", "diamond", "emerald", "wolfite", "true_wolfite", "silver", "lead", "netherite"),
                    List.of(
                            "§b• Mesa Híbrida: §fReroll con XP (sube nivel) o Mineral (amplía variedad visible).",
                            "  §fAl llenar la barra (100 XP / 1000 mineral) eliges cualquier encantamiento directo.",
                            "§d• Minerales Encantados: §fClic der. en Mesa (-10 XP). Al usarlos en vez de lapislázuli",
                            "  §faumentan +20% prob. encantos del mod. Almacenables en bloques 3x3 + tooltips."
                    ),
                    List.of(
                            "§b• Hybrid Table: §fXP reroll (higher tiers) or Mineral reroll (more visible variety).",
                            "  §fFilling the bar (100 XP / 1000 ores) lets you apply any enchant directly.",
                            "§d• Enchanted Minerals: §fR-click Table (-10 XP). Using instead of lapis grants",
                            "  §f+20% mod enchant rate. Compactable into 3x3 blocks with live tooltips."
                    )
            ),
            new WikiTopic(
                    "Estaciones y JEI", "Stations & JEI",
                    "Estaciones de Trabajo y JEI", "Workstations & Full JEI",
                    "JEI 249/249", "JEI 249/249",
                    0xFF10B981, CanvasKind.ITEM_ROW_AND_BARS,
                    8, 8, "8/8", "8/8", "JEI OK", "JEI OK",
                    List.of(
                            new MetricBar("Fundidora (Velocidad/Lava)", "Foundry (Speed/Lava)", "2.5x · 20,000 ticks", "2.5x · 20,000 ticks", 0.95F, 0xFFFF5722),
                            new MetricBar("Cobertura JEI", "JEI Coverage", "249 / 249 ítems", "249 / 249 items", 1.00F, 0xFF10B981)
                    ),
                    () -> List.of(
                            new ItemStack(ModBlocks.FOUNDRY.get()),
                            new ItemStack(ModBlocks.EXTRACTION_TABLE.get()),
                            new ItemStack(ModBlocks.FOOD_PROCESSING_TABLE.get()),
                            new ItemStack(ModBlocks.LARGE_GLASS_JAR.get()),
                            new ItemStack(ModBlocks.FERMENTATION_BARREL.get()),
                            new ItemStack(ModBlocks.BEVERAGE_BARREL.get()),
                            new ItemStack(ModBlocks.BREAD_OVEN.get()),
                            new ItemStack(ModBlocks.COOKING_POT.get())
                    ),
                    List.of(
                            "§6• Fundidora: §fEntrega XP almacenada, lava 1000 mB = 20k ticks, menas 1–3 lingotes.",
                            "§b• Producción: §fExtracción (azufre/viales), Procesado, Frasco, Fermentación, Bebidas.",
                            "§e• Cocina: §fHorno de Pan (x2 producción) y Olla de Cocción (fogata + extras).",
                            "§a• JEI: §f9 categorías propias, transferencia, Herrería Cactus y Yunque Colmillo."
                    ),
                    List.of(
                            "§6• Foundry: §fGrants stored XP, 1000 mB lava = 20k ticks, raw ores yield 1–3 ingots.",
                            "§b• Processing: §fExtraction (sulfur/vials), Food Table, Glass Jar, Ferment/Drink barrels.",
                            "§e• Cooking: §fBread Oven (2x yield) & Cooking Pot (campfire + optional extras).",
                            "§a• JEI: §f9 custom categories, transfers, Cactus Smithing & Fang Anvil repair."
                    )
            )
    );

    public static final List<WikiTopic> WORLD_TOPICS = List.of(
            new WikiTopic(
                    "3 Facciones", "3 Factions",
                    "Facciones y Reputación", "Factions & Reputation",
                    "RANGOS I–III", "RANKS I–III",
                    0xFFD97706, CanvasKind.BARS_AND_RING,
                    3, 3, "1000", "1000", "Máx Rep", "Max Rep",
                    List.of(
                            new MetricBar("Orden de Cazadores", "Hunter Order", "+15% Jefes / Marca", "+15% Boss / Mark", 0.72F, 0xFF38BDF8),
                            new MetricBar("Manada Salvaje", "Wild Pack", "+18% Atq / +8% Noche", "+18% Atk / +8% Night", 0.80F, 0xFFEF4444),
                            new MetricBar("Nación de los Lobos", "Wolf Nation", "+18% HP / -50% Precio", "+18% HP / -50% Cost", 0.76F, 0xFFF59E0B)
                    ),
                    List::of,
                    List.of(
                            "§b• Orden de Cazadores: §f+15% daño a jefes/lobos, Veneno Plata. Prohibe forma bestia.",
                            "§c• Manada Salvaje (Guarida): §fNeutralidad salvaje, +18% Atq, +8 Robo y +8% stats noche.",
                            "§6• Nación de los Lobos (Okchan): §f-50% precios, +18% HP, +14% Def, -30% daño plata.",
                            "§7• Reputación 0..1000: §fAfectar a Cazadores o Lobos sube reputación con Salvajes."
                    ),
                    List.of(
                            "§b• Hunter Order: §f+15% boss/wolf dmg, Silver Poison. Forbids beast form.",
                            "§c• Wild Pack (Jungle Den): §fWild truce, +18% Atk, +8 LS & +8% night stats.",
                            "§6• Wolf Nation (Okchan): §f-50% trade cost, +18% HP, +14% Def, -30% silver dmg.",
                            "§7• Reputation 0..1000: §fActions affecting Hunters/Wolves raise Wild rep."
                    )
            ),
            new WikiTopic(
                    "Misiones / Aliados", "Quests / Allies",
                    "Emboscada y Aliados >=2.5x", "Ambush & Allies >=2.5x",
                    "2.5x REP", "2.5x REP",
                    0xFFEF4444, CanvasKind.BARS_AND_RING,
                    2, 2, "2.5x", "2.5x", "Aliados", "Allies",
                    List.of(
                            new MetricBar("Cazadores (4 aliados)", "Hunters (4 allies)", "2 espadas + 2 arcos", "2 swords + 2 bows", 0.75F, 0xFF38BDF8),
                            new MetricBar("Druida Aliado (5 bufos)", "Druid Ally (5 buffs)", "+50% HP jugador", "+50% player HP", 0.95F, 0xFF10B981)
                    ),
                    List::of,
                    List.of(
                            "§e• Emboscada Forzada (50b aldea lobos): §fEntregar -> x2 Caz, -x2 Lobo, -75% drops (20k t).",
                            "  §fRechazar -> oleadas c/5k t (Veneno Plata máx, atacan hasta 25% HP, -3x si mueren).",
                            "§b• Aliados Cazadores: §fInvoca 4 guardias; desaparecen si eliminas a un cazador.",
                            "§a• Druida Aliado: §f+50% Def daño, transfiere debuffs, +0.1% Robo/10 Atq, -20% daño, +80% Crít."
                    ),
                    List.of(
                            "§e• Forced Ambush (50m wolf village): §fSurrender -> 2x Hnt, -2x Wolf, -75% drops (20k t).",
                            "  §fRefuse -> waves every 5k t (max Silver Poison, stop at 25% HP, -3x rep if killed).",
                            "§b• Hunter Allies: §fSummons 4 guards; dismissed if you kill any hunter.",
                            "§a• Druid Ally: §f+50% Def dmg, takes debuffs, +0.1% LS/10 Atk, -20% dmg, +80% Crit."
                    )
            ),
            new WikiTopic(
                    "Dimensión Lunar", "Lunar Dimension",
                    "Profundidades Lunares", "Lunar Depths Dimension",
                    "PORTAL (0,0)", "PORTAL (0,0)",
                    0xFFDC2626, CanvasKind.ITEM_ROW_AND_BARS,
                    3, 3, "0,0", "0,0", "Portal", "Portal",
                    List.of(
                            new MetricBar("Spawn de Jefes", "Boss Spawn Rate", "Aumentado", "Boosted", 0.88F, 0xFFEF4444),
                            new MetricBar("Regeneración Faro Rojo", "Red Beacon Respawn", "25,000 ticks", "25,000 ticks", 0.65F, 0xFFDC2626)
                    ),
                    () -> List.of(
                            new ItemStack(ModBlocks.LUNAR_PORTAL.get()),
                            new ItemStack(ModBlocks.TRUE_WOLFITE_BLOCK.get()),
                            new ItemStack(ModBlocks.WOLFSBANE.get()),
                            new ItemStack(Items.NETHER_STAR),
                            new ItemStack(ModBlocks.DARK_PINE_SAPLING.get())
                    ),
                    List.of(
                            "§c• Acceso de Facción: §fLa puerta principal de cada aldea abre un portal de un solo uso.",
                            "§d• Portal Manual: §fMarco tipo End con Blq. Wolfita Verdadera + Wolfsbane exterior + Estrella Wither.",
                            "§e• Pasiva Exclusiva: §fSolo aplica la de la facción que abrió el portal (no acumulable; ON/OFF).",
                            "§4• Faros Rojos: §fBufan licántropos salvajes; al minarse explotan y sueltan XP (25k t)."
                    ),
                    List.of(
                            "§c• Faction Gate: §fEach village main gate opens a one-use return portal with escort.",
                            "§d• Manual Portal: §fEnd-style frame of True Wolfite Blocks + Wolfsbane + drop Wither Star.",
                            "§e• Exclusive Passive: §fOnly the opening faction's passive applies (non-stacking; ON/OFF).",
                            "§4• Red Beacons: §fBuff wild wolves; mining triggers charged explosion & XP (25k t)."
                    )
            ),
            new WikiTopic(
                    "Corrupción (6)", "Corruption (6)",
                    "6 Etapas de Corrupción", "6 Stages of Corruption",
                    "BESTIA ARCANA", "ARCANE BEAST",
                    0xFF9333EA, CanvasKind.CORRUPTION_WHEEL,
                    6, 6, "ETAPA 6", "STAGE 6", "Arcana", "Arcane",
                    List.of(
                            new MetricBar("Purificación", "Purification", "Solo Alcoholes Mod", "Mod Alcohols Only", 0.45F, 0xFF38BDF8)
                    ),
                    () -> {
                        List<ItemStack> l = new ArrayList<>();
                        addIfPresent(l, ModItems.DISTILLED_SPIRIT_BOTTLE);
                        addIfPresent(l, ModItems.BURNING_PURIFICATION_ALCOHOL);
                        addIfPresent(l, ModItems.ANTISEPTIC_ALCOHOL);
                        return l;
                    },
                    List.of(
                            "§b1. Eco: §fSonidos fantasma. §d2. Alucinación: §fModelos 3D cercanos cambian.",
                            "§e3. Sed: §f-40% hambre/sat/FOV, contorno rojo. §64. Furia: §fAtaques aleatorios (mascotas 5m).",
                            "§c5. Límite: §f4 patas, QTE [V] (máx 30/5s). §56. Bestia Arcana: §fNyxar (-10% HP, -5% cura).",
                            "§a• Control: §fPasiva lunar activable/desactivable (/wereworld faction passive). Solo Alcoholes purifican."
                    ),
                    List.of(
                            "§b1. Echo: §fPhantom sounds. §d2. Hallucination: §fNearby 3D mob models shift.",
                            "§e3. Thirst: §f-40% food/sat/FOV, red glow. §64. Fury: §fRandom strikes (pets flee 5m).",
                            "§c5. Limit: §f4-legs, QTE [V] (max 30/5s). §56. Arcane Beast: §fNyxar (-10% HP, -5% heal cap).",
                            "§a• Control: §fLunar passive is toggleable (/wereworld faction passive). Mod Alcohols purify."
                    )
            ),
            new WikiTopic(
                    "Nutrición 50/50", "Nutrition 50/50",
                    "Dietas y Comidas RPG", "Diets & RPG Foods",
                    "50 / 50", "50 / 50",
                    0xFF22C55E, CanvasKind.ITEM_ROW_AND_BARS,
                    3, 3, "50/50", "50/50", "Dietas", "Diets",
                    List.of(
                            new MetricBar("Dieta Balanceada", "Balanced Diet", "+10% todas las stats", "+10% all stats", 0.65F, 0xFF22C55E),
                            new MetricBar("Carnívoro / Vegetariano", "Carnivore / Herbivore", "+15% Ofens. / Defens.", "+15% Off. / Def.", 0.85F, 0xFFF59E0B)
                    ),
                    () -> {
                        List<ItemStack> l = new ArrayList<>();
                        addIfPresent(l, ModItems.ALPHA_FEAST_STEW);
                        addIfPresent(l, ModItems.LUNAR_ROOT_TART);
                        addIfPresent(l, ModItems.ARMORED_MARROW_BROTH);
                        addIfPresent(l, ModItems.COOKED_ALPHA_WEREWOLF_MEAT);
                        addIfPresent(l, ModItems.SATIATING_BREAD);
                        return l;
                    },
                    List.of(
                            "§a• Topes 50/50: §fHambre y Saturación llegan a 50; puedes comer con hambre llena.",
                            "§6• Dietas: §fBalanceada (>10 mixtos: +10%), Carnívora (+15% of.), Vegetariana (+15% def.).",
                            "§e• Comidas RPG: §fEstofado Alfa (+Atq), Tarta Lunar (+Vida), Caldo Médula (+Def).",
                            "§b• Compatibilidad: §fComidas vanilla y Farmer's Delight también otorgan buffs temporales."
                    ),
                    List.of(
                            "§a• 50/50 Caps: §fHunger & Saturation reach 50; eat even at full hunger for saturation.",
                            "§6• Diets: §fBalanced (>10 mixed: +10%), Carnivore (+15% off.), Herbivore (+15% def.).",
                            "§e• RPG Meals: §fAlpha Stew (+Atk), Lunar Tart (+HP), Marrow Broth (+Def).",
                            "§b• Compat: §fVanilla & Farmer's Delight foods also grant timed stat buffs."
                    )
            ),
            new WikiTopic(
                    "Luna Roja y Foso", "Red Moon & Pit",
                    "Luna Roja, Foso y Comandos", "Red Moon, Pit & Commands",
                    "EVENTOS", "EVENTS",
                    0xFFDC2626, CanvasKind.BARS_AND_RING,
                    4, 4, "40%", "40%", "Perf. Máx", "Max Pierce",
                    List.of(
                            new MetricBar("Perf. Fácil / Normal / Dif.", "Pierce Easy / Norm / Hard", "10% / 25% / 40%", "10% / 25% / 40%", 0.40F, 0xFFEF4444),
                            new MetricBar("Foso de los Caídos", "Pit of the Fallen", "30 / 45 / 70% escala", "30 / 45 / 70% scale", 0.70F, 0xFFA855F7)
                    ),
                    List::of,
                    List.of(
                            "§c• Luna Roja (c/10–15 noches, 20m): §fx3 lobos, +50% stats, +Saqueo III, x2 daño recibido.",
                            "§5• Foso de los Caídos: §fDungeon con misiones secundarias (XP fija, reparación, bufos 15–30m).",
                            "  §fRuleta de 10 pasivas (escalada por Suerte) y drops x3 sin salida anticipada.",
                            "§b• /wereworld animations: §fRepite vistas previas visuales de portales, rugidos y Alfa."
                    ),
                    List.of(
                            "§c• Red Moon (10–15 nights, 20m): §f3x wolves, +50% stats, +Looting III, 2x dmg taken.",
                            "§5• Pit of the Fallen: §fDungeon with run quests (fixed XP, repair, 15–30m buffs).",
                            "  §f10-passive roulette (Luck scaled) & 3x drops with no early escape.",
                            "§b• /wereworld animations: §fReplays visual-only previews of portals, roars & Alpha."
                    )
            )
    );
}
