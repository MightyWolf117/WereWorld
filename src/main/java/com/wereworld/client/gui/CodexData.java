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
 * Catálogo bilingüe completo de WereWorld v3.2.0 para el Bestiario 3D y Wiki ({@link WereWorldCodexScreen}).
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
                    "Escalado y Topes", "Scaling & Caps",
                    "Motor de Escalado v3.2.0", "Scaling Engine v3.2.0",
                    "BASE VANILLA", "VANILLA BASE",
                    0xFFF97316, CanvasKind.BARS_AND_RING,
                    3, 3, "75%", "75%", "Tope Crít", "Crit Cap",
                    List.of(
                            new MetricBar("Tope Prob. Crítica", "Crit Chance Cap", "75% (1:0.1 -> D.Crít)", "75% (1:0.1 -> Crit D)", 0.75F, 0xFFEF4444),
                            new MetricBar("Tope Absorción Global", "Global Absorption Cap", "300% base + 20% máx", "300% base + 20% max", 0.85F, 0xFFF59E0B),
                            new MetricBar("Unidad Perfecta (W.V)", "Perfect Unity (T.W.)", "+300% escalado máx", "+300% scaling cap", 1.00F, 0xFFA855F7)
                    ),
                    List::of,
                    List.of(
                            "§6• Fórmula Base-First (v3.2.0): §fHP, Def, Atq, Prob.Crít (5%) y D.Crít (50%) usan:",
                            "  §eFinal = base * (1 + pct/100) + plano + excedentes§f (sin inflar planos).",
                            "§c• Crítico (Tope 75%): §fCada §e1%§f sobre 75% se convierte en §e+0.1%§f Daño Crítico.",
                            "§e• Absorción Global (todas las fuentes): §fTope = §e(300% HP base) + (20% HP máx)§f.",
                            "  §fAplica a pociones, comida, Wolfita, APEX y estofado de acónito.",
                            "§b• Resistencia y Perforación: §fTope 100%; el excedente de Res. pasa a Def. y Perf. a Atq.",
                            "  §fCon §bDiamante 2+§f, la Perf. >100% da rango AoE (0.5% -> +0.5 blq) en lugar de Atq.",
                            "§d• Aislamiento: §fLicantropía/Alfa y Resistencia (efecto) van como planos separados.",
                            "§7• Rueda del ratón: §fDesplaza este panel cuando aparezca la barra lateral."
                    ),
                    List.of(
                            "§6• Base-First Formula (v3.2.0): §fHP, Def, Atk, Crit% (5%) & Crit Dmg (50%) use:",
                            "  §eFinal = base * (1 + pct/100) + flat + overflow§f (no flat inflation).",
                            "§c• Crit Cap (75%): §fEvery §e1%§f above 75% converts to §e+0.1%§f Crit Damage.",
                            "§e• Global Absorption (all sources): §fCap = §e(300% base HP) + (20% max HP)§f.",
                            "  §fApplies to potions, food, Wolfite, APEX & wolfsbane stew.",
                            "§b• Resistance & Piercing: §fCap 100%; extra Res -> Def and extra Pierce -> Atk.",
                            "  §fWith §bDiamond 2+§f, Pierce >100% grants AoE reach (0.5% -> +0.5m) instead of Atk.",
                            "§d• Isolation: §fLycan/Alpha stats & Resistance effect are applied as isolated flats.",
                            "§7• Mouse wheel: §fScroll this panel whenever the right scrollbar appears."
                    )
            ),
            new WikiTopic(
                    "Progresión 0–100", "Progression 0–100",
                    "Progresión RPG y Puntos", "RPG Progression & Points",
                    "NV. 0–100", "LV. 0–100",
                    0xFFF59E0B, CanvasKind.BARS_AND_RING,
                    10, 10, "NV 100", "LV 100", "4 Hitos", "4 Tiers",
                    List.of(
                            new MetricBar("Hitos cada 25 niveles", "Milestones every 25 lvls", "+15% final c/u (4)", "+15% final each (4)", 0.72F, 0xFFF59E0B),
                            new MetricBar("Puntos por nivel", "Points per level", "3 pts (+0.2% base/pt)", "3 pts (+0.2% base/pt)", 0.60F, 0xFF38BDF8),
                            new MetricBar("Reinicio de Build", "Build Reset cost", "10 XP (+2 c/u, máx 50)", "10 XP (+2/use, max 50)", 0.35F, 0xFFEF4444)
                    ),
                    List::of,
                    List.of(
                            "§e• Sin +5%/nivel: §fSustituido por §e4 hitos finales independientes§f (×1.15):",
                            "  §fNv.25 HP Máx · Nv.50 Ataque · Nv.75 Defensa · Nv.100 +15% Daño Infligido.",
                            "  §7(No se mezclan con el % de rama ni con el tope de Wolfita Verdadera.)",
                            "§a• Fuentes de XP RPG: §fBajas hostiles/neutrales y logros vanilla o de otros mods.",
                            "§b• Puntos (3/nivel): §fAtaque, Defensa o Vida (+0.2% de la base por punto).",
                            "  §fVida también multiplica Suerte, Robo de Vida y otros bonos vía lifeMult.",
                            "§c• Reinicio de Build: §fDevuelve todos los puntos; costo 10 XP (+2 c/vez, máx 50)."
                    ),
                    List.of(
                            "§e• No +5%/level: §fReplaced by §e4 independent final milestones§f (×1.15):",
                            "  §fLv.25 Max HP · Lv.50 Attack · Lv.75 Defense · Lv.100 +15% Damage Dealt.",
                            "  §7(Never stacked into branch % or True Wolfite's 300% cap.)",
                            "§a• RPG XP Sources: §fMob kills (hostiles yield more) & any vanilla/mod advancement.",
                            "§b• Points (3/level): §fAttack, Defense or Health (+0.2% of base per point).",
                            "  §fHealth category also scales Luck & Lifesteal through lifeMult.",
                            "§c• Build Reset: §fRefunds all points; costs 10 XP levels (+2/reset, cap 50)."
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
                            "§6• Nv.40 — Combo Mazo 3D: §fCaída cinemática garantizada en área de 3 bloques (forma lobo).",
                            "§5• Requisito Esencia Corrupta [G]: §fRequiere >30 de Agilidad además de >=70% Corrupción."
                    ),
                    List.of(
                            "§a• Training: §fStarts at 1 (100 XP); train by sprinting 1K blocks, falls & blasts.",
                            "§b• Lv.10 — Blast Evasion: §fChance to completely dodge incoming explosions.",
                            "§e• Lv.20 — Wall Boost: §fPowered vertical jump boost while touching walls.",
                            "§6• Lv.40 — 3D Mace Combo: §fGuaranteed cinematic 3-block AoE mace slam in wolf form.",
                            "§5• Corrupt Essence [G] Req: §fRequires >30 Agility plus >=70% Corruption."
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
                            "§e• Regla Exclusiva: §fKarma >0 activa §bsolo Control x2§f; Karma <0 §csolo Salvaje x2§f; Karma 0 ambas x1.",
                            "§b• Rama Control (Nv.5..100, bono x2 si Karma>0):",
                            "  §fNv.5 +10%(20%) Salud hum. | Nv.10 -2%(4%) daño hostil | Nv.15 Regen HP<10%",
                            "  §fNv.20 Prot. horaria x1(x2) | Nv.25 Comer sin penal. | Nv.50 +20%(40%) Suerte",
                            "  §fNv.51–100: +0.5(+1.0) HP por nivel invertido.",
                            "§c• Rama Salvaje (Nv.5..100, bono x2 si Karma<0):",
                            "  §fNv.5 +8%(16%) Daño total | Nv.10 +2(+4) Atq | Nv.15 5%(10%) Robo Vida",
                            "  §fNv.20 Curación veloz | Nv.25 +1%(2%) Daño/HP falt. | Nv.50 Dieta carnívora",
                            "  §fNv.51–99: +1%(2%) Daño infligido/nv | Nv.100 Carrera Brutal [B].",
                            "§a• Karma >+100: §fAldeanos regalan ítems, -10% precio, lobo 1 hueso, absorbe daño letal mascotas (100m).",
                            "§4• Karma <-100: §fAldeanos/fauna huyen, gatos rechazan, Golems atacan, 20% esmeralda/aldeano.",
                            "§6• Ascensión Alfa: §f5 stats (máx 20) con 1 Pto. Evolución (c/100 kills) o 1 Corazón Cerbero."
                    ),
                    List.of(
                            "§e• Exclusive Rule: §fKarma >0 activates §bonly Control x2§f; Karma <0 §conly Wild x2§f; 0 = both x1.",
                            "§b• Control Branch (Lv.5..100, x2 if Karma>0):",
                            "  §fLv.5 +10%(20%) human HP | Lv.10 -2%(4%) hostile dmg | Lv.15 Regen HP<10%",
                            "  §fLv.20 Hourly prot. x1(x2) | Lv.25 No eat penalty | Lv.50 +20%(40%) Luck",
                            "  §fLv.51–100: +0.5(+1.0) HP per invested level.",
                            "§c• Wild Branch (Lv.5..100, x2 if Karma<0):",
                            "  §fLv.5 +8%(16%) Total Dmg | Lv.10 +2(+4) Atk | Lv.15 5%(10%) Lifesteal",
                            "  §fLv.20 Fast healing | Lv.25 +1%(2%) Dmg/missing HP | Lv.50 Carnivore diet",
                            "  §fLv.51–99: +1%(2%) Dmg dealt/lv | Lv.100 Brutal Sprint [B].",
                            "§a• Karma >+100: §fVillager gifts, -10% price, 1-bone wolf tame, absorbs lethal pet hits (100m).",
                            "§4• Karma <-100: §fVillagers/prey flee, cats refuse, Golems aggro, 20% emerald/villager.",
                            "§6• Alpha Ascension: §f5 stats (max 20) using 1 Evo Pt (per 100 kills) or 1 Cerberus Heart."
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
                            "  §fModo Sandevistan 1:6 (radio 64b); consume 1/s (Sat -> Hambre -> Vida), sin comer.",
                            "§e• Carrera Brutal [B]: §fSe desbloquea al llegar a Salvaje Nv.100."
                    ),
                    List.of(
                            "§c• Fang Storm [X]: §fReq: >=80% Hunger & Sat., small weapon (knife/hoe/scythe).",
                            "  §f10s, 20m radius (±8y), pauses AI to filter targets, ignores caps, 40% crit, 60s lock.",
                            "§5• Corrupt Essence [G]: §fReq: Werewolf, >=70% Corruption & >30 Agility.",
                            "  §f1:6 Sandevistan mode (64m); drains 1/s (Sat -> Hunger -> HP), no eating.",
                            "§e• Brutal Sprint [B]: §fUnlocked at Wild Level 100."
                    )
            ),
            new WikiTopic(
                    "Ramas: APEX / Mist.", "Tree: APEX / Myst.",
                    "Depredación y Misticismo", "Predation & Mysticism",
                    "ÁRBOL RPG", "RPG TREE",
                    0xFFEC4899, CanvasKind.ITEM_ROW_AND_BARS,
                    50, 50, "50/50", "50/50", "1 Rama", "1 Tree",
                    List.of(
                            new MetricBar("Depredación (50 pasos)", "Predation (50 steps)", "+30 Atq · +40%C · +50%DC", "+30 Atk · +40%C · +50%CD", 0.90F, 0xFFEF4444),
                            new MetricBar("Misticismo (50 pasos)", "Mysticism (50 steps)", "+50 HP · +30% HP · +250%XP", "+50 HP · +30% HP · +250%XP", 0.85F, 0xFF38BDF8)
                    ),
                    () -> List.of(
                            new ItemStack(ModBlocks.TRUE_WOLFITE_BLOCK.get()),
                            new ItemStack(Items.NETHERITE_BLOCK),
                            new ItemStack(ModItems.ARCANE_ENERGY_FRAGMENT.get()),
                            new ItemStack(Items.EMERALD_BLOCK),
                            new ItemStack(ModBlocks.WOLFITE_BLOCK.get())
                    ),
                    List.of(
                            "§e• Regla v3.2.0: §fSolo §e1 rama activa§f a la vez (el progreso se conserva).",
                            "  §fLos % escalan solo sobre la §ebase original§f. Definitivas activas: máx §a2§f (o §61§f con Ōkami).",
                            "§c• Rama Depredación (50 pasos x 10 XP): §f+30 Atq plano, +40% Prob. Crít y +50% Daño Crít base.",
                            "  §c[Depredador APEX]: §fReq: 1 Blq. Wolfita Verd., 1 Blq. Netherita, 64 Frag. Arcano, 100 XP.",
                            "  §fEfecto: +10% Atq por crítico consecutivo (se reinicia si desactivas la definitiva).",
                            "§b• Rama Misticismo (50 pasos x 10 XP): §f+50 HP plano, +30% HP base, +250% XP obtenida.",
                            "  §d[Magia Espiritual]: §fReq: 100 XP, 128 Blq. Esmeralda, 10 Blq. Wolfita.",
                            "  §fEfecto: Clic der. con botella vacía en Mesa Enc. (-5 XP) -> Botella XP + Def/Res espiritual."
                    ),
                    List.of(
                            "§e• Rule v3.2.0: §fOnly §e1 active branch§f at a time (progress is saved).",
                            "  §fPercentages scale on §eoriginal base§f only. Active ultimates: max §a2§f (or §61§f with Ōkami).",
                            "§c• Predation Branch (50x10 XP): §f+30 flat Atk, +40% base Crit% & +50% base Crit Dmg.",
                            "  §c[APEX Predator]: §fReq: 1 True Wolfite Blk, 1 Netherite Blk, 64 Arcane Frag, 100 XP.",
                            "  §fEffect: +10% Atk per consecutive crit (cleared when toggled off).",
                            "§b• Mysticism Branch (50x10 XP): §f+50 flat HP, +30% base HP, +250% XP gained.",
                            "  §d[Spirit Magic]: §fReq: 100 XP, 128 Emerald Blks, 10 Wolfite Blks.",
                            "  §fEffect: R-click Enchanting Table with empty bottle (-5 XP) -> XP Bottle + spirit Def/Res."
                    )
            ),
            new WikiTopic(
                    "Ramas: Mura / Ōkami", "Tree: Wall / Ōkami",
                    "Anochecer y Ōkami no kami", "Dusk & Ōkami no kami",
                    "DEFINITIVAS", "ULTIMATES",
                    0xFFD97706, CanvasKind.ITEM_ROW_AND_BARS,
                    50, 50, "DIOS", "GOD", "CD 90m", "90m CD",
                    List.of(
                            new MetricBar("Anochecer (50 pasos)", "Dusk (50 steps)", "+40 Def · +40%Def · +20%Res", "+40 Def · +40%Def · +20%Res", 0.85F, 0xFF94A3B8),
                            new MetricBar("Ōkami (50 pasos)", "Ōkami (50 steps)", "+25% Base / +60% Rec", "+25% Base / +60% Tkn", 0.70F, 0xFFF59E0B)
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
                            "§b• Rama Anochecer (50 pasos x 10 XP): §f+40 Def plano, +40% Def y +20% Res. base.",
                            "  §b[Mura Inamovible]: §fReq: 640 Blq. Acero, 64 Acero Enc., 5 Blq. Netherita.",
                            "  §fEfecto: Tope 25% HP máx primer golpe (CD 10m); en CD gana +0.8% Def/3s (máx 50x = +40%).",
                            "§6• Rama Ōkami (50 pasos x 10 XP): §f+25% todas stats base (+0.5%/paso) / +60% daño rec. (+1.2%/paso).",
                            "  §6[El Lobo que se volvió un Dios]: §fReq: 3 Def., 100+ HP, 64 Blq. Wolfita Verd., 100 XP.",
                            "  §fEfecto: +30 Suerte; revive 75% HP, +100% Res (30s) y +50% Robo (1m, CD 90m).",
                            "  §cExclusiva: §fAl activar Ōkami solo puedes tener §e1/1 definitiva activa§f."
                    ),
                    List.of(
                            "§b• Dusk Branch (50x10 XP): §f+40 flat Def, +40% base Def & +20% base Res.",
                            "  §b[Immovable Wall]: §fReq: 640 Steel Blks, 64 Ench. Steel, 5 Netherite Blks.",
                            "  §fEffect: Caps first hit at 25% Max HP (10m CD); on CD +0.8% Def/3s (max 50x = +40%).",
                            "§6• Ōkami Branch (50x10 XP): §f+25% all base stats (+0.5%/step) / +60% dmg taken (+1.2%/step).",
                            "  §6[The Wolf Who Became a God]: §fReq: 3 Ultimates, 100+ HP, 64 True Wolfite Blks, 100 XP.",
                            "  §fEffect: +30 Luck; revives 75% HP, +100% Res (30s) & +50% Lifesteal (1m, 90m CD).",
                            "  §cExclusive: §fWhen Ōkami is active, only §e1/1 ultimate§f can be active."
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
                            new MetricBar("Oro (7 de la Suerte)", "Gold (Lucky 7)", "Tope +200% base · -45% daño", "+200% base cap · -45% dmg", 0.75F, 0xFFEAB308),
                            new MetricBar("Diamante (Dureza)", "Diamond (Reach/Pierce)", "50%+ Perf. -> Rango", "50%+ Pierce -> Reach", 0.85F, 0xFF38BDF8)
                    ),
                    () -> accessories("iron_gloves", "gold_necklace", "diamond_belt", "iron_pauldrons", "gold_earrings", "diamond_bracers"),
                    List.of(
                            "§7• Hierro (+12 Def/pz) — Golpe Blindado: §f+20/45/70% Def; Atq fijado en 0.",
                            "  §fTus ataques ahora usan §bDefensa§f como valor ofensivo.",
                            "§e• Oro (+3 Suerte/pz) — 7 de la Suerte: §fProb.Crít=0%. +15/38/60% (+3%/2 Suerte >30)",
                            "  §fa drops §ebase§f (tope +200%, paralelo a Fortuna/Saqueo). Excedente: +0.5% por 10 Suerte",
                            "  §f(máx 50%) de reducir §e45%§f daño final de explosiones y golpes >30% HP máx.",
                            "§b• Diamante (+8 Atq/pz) — Dureza Diamantina: §f50% Perf. +2%/4 Atq >80.",
                            "  §fSobre 100%, cada 0.5% extra da +0.5 rango AoE y brillo Glowing a objetivos.",
                            "§d• Durabilidad: §f240–1450; sin Irrompibilidad/Reparación (usa Aguante/Mano Benévola)."
                    ),
                    List.of(
                            "§7• Iron (+12 Def/pc) — Armored Strike: §f+20/45/70% Def; Attack fixed to 0.",
                            "  §fYour attacks scale using §bDefense§f as their offensive stat.",
                            "§e• Gold (+3 Luck/pc) — Lucky Seven: §fCrit%=0%. +15/38/60% (+3%/2 Luck >30)",
                            "  §fto §ebase§f drops (cap +200%, parallel to Fortune/Looting). Surplus: +0.5% per 10 Luck",
                            "  §f(max 50%) chance to cut §e45%§f final damage from blasts & hits >30% Max HP.",
                            "§b• Diamond (+8 Atk/pc) — Diamond Hardness: §f50% Pierce +2%/4 Atk >80.",
                            "  §fAbove 100%, each 0.5% adds +0.5 AoE reach & Glowing outline on targets.",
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
                            new MetricBar("Wolfita (Desatada)", "Wolfite (Unleashed)", "Abs: 300% base + 20% máx", "Abs: 300% base + 20% max", 0.90F, 0xFFEF4444),
                            new MetricBar("W. Verd. (Unidad Perf.)", "True W. (Unity)", "+12/18/29% (tope 300%)", "+12/18/29% (300% cap)", 1.00F, 0xFFA855F7)
                    ),
                    () -> accessories("netherite_pauldrons", "wolfite_bracers", "true_wolfite_earrings", "netherite_belt", "wolfite_gloves", "true_wolfite_necklace"),
                    List.of(
                            "§8• Netherite (+15 HP/pz) — Vitalidad Inagotable: §fAtq=0, -80% Perf.",
                            "  §fGolpes escalan con §f30% HP máx§f e ignoran 100% Def. En crít: +50% HP restante.",
                            "§c• Wolfita (+50% D.Crít/pz) — Licantropía Desatada: §f+20% D.Crít/2 pz, Def=0.",
                            "  §fMobs 100% crít, +30% Res.Crít por 100% D.Crít >300%. Si D.Crít >400%: 5% daño en",
                            "  §fAbsorción (tope global: 300% HP base + 20% HP máx).",
                            "§d• W. Verdadera (+8 HP/Atq/Def/pz) — Unidad Perfecta: §f+12/18/29% todas stats",
                            "  §f(sin superar +300% global; nunca reduce valores actuales)."
                    ),
                    List.of(
                            "§8• Netherite (+15 HP/pc) — Inexhaustible Vitality: §fAtk=0, -80% Pierce.",
                            "  §fAttacks scale with §f30% Max HP§f & ignore 100% Def. On crit: +50% remaining HP.",
                            "§c• Wolfite (+50% Crit Dmg/pc) — Unleashed Lycanthropy: §f+20% Crit Dmg/2 pcs, Def=0.",
                            "  §fMobs 100% crit, +30% Crit Res per 100% Crit Dmg >300%. >400%: 5% dmg as",
                            "  §fAbsorption (global cap: 300% base HP + 20% max HP).",
                            "§d• True Wolfite (+8 HP/Atk/Def/pc) — Perfect Unity: §f+12/18/29% all stats",
                            "  §f(capped at +300% global; never drops below current values)."
                    )
            ),
            new WikiTopic(
                    "Armaduras Material", "Material Armors",
                    "Armaduras de Material", "Material Armor Passives",
                    "5 SETS", "5 SETS",
                    0xFF94A3B8, CanvasKind.ITEM_ROW_AND_BARS,
                    5, 5, "5/5", "5/5", "Sets", "Sets",
                    List.of(
                            new MetricBar("Plata / Plata Bendita", "Silver / Blessed Silver", "-10%(-15% lobo) / -80% corr.", "-10%(-15% wolf) / -80% corr.", 0.80F, 0xFFCBD5E1),
                            new MetricBar("Acero (Full Set)", "Steel (Full Set)", "-30% expl. · Peso inv.", "-30% blast · Weight", 0.65F, 0xFF64748B),
                            new MetricBar("Wolfita / W. Verdadera", "Wolfite / True Wolfite", "0 emp. / APEX & Indest.", "0 KB / APEX & Indest.", 1.00F, 0xFFA855F7)
                    ),
                    () -> List.of(
                            new ItemStack(ModItems.SILVER_HELMET.get()),
                            new ItemStack(ModItems.BLESSED_SILVER_HELMET.get()),
                            new ItemStack(ModItems.STEEL_HELMET.get()),
                            new ItemStack(ModItems.WOLFITE_HELMET.get()),
                            new ItemStack(ModItems.TRUE_WOLFITE_HELMET.get())
                    ),
                    List.of(
                            "§f• Plata (2/5/6/2): §fPurifica efectos (hotbar/off/armad.), -10% daño/pz (+5% extra vs lobos).",
                            "§b• Plata Bendita (3/6/7/3): §fOtorgada por Cazadores; §b-80%§f velocidad de corrupción lunar.",
                            "§7• Acero (2/5/7/2): §fSet: -30% daño explosión. §8Peso: §f-0.1%/lingote, -1%/blq (100 blq=0 vel).",
                            "  §fHerramientas acero: +5% gravedad c/u en hotbar/offhand (máx 10 = +50%).",
                            "§9• Wolfita (3/6/8/3): §fPermitida en forma bestia. Set: empuje 0 y salva de explosión letal",
                            "  §f(deja 2 HP, CD 60m). Herram. Wolfita: §eGuerra Interna§f (Regen II c/60s, +5s/baja pacíf.).",
                            "§d• W. Verdadera (4/8/10/4, 111 dur.): §fIndestructible (rescata del vacío). Set: §dAPEX§f",
                            "  §f(al morir: 50% HP, daña hostiles 50m con 80% Atq+20% HP máx, cura y exced. 50% -> Abs.). Desborde: +150% desgaste."
                    ),
                    List.of(
                            "§f• Silver (2/5/6/2): §fPurifies effects (hotbar/off/armor), -10% dmg/pc (+5% extra vs wolves).",
                            "§b• Blessed Silver (3/6/7/3): §fHunter grant; §b-80%§f lunar corruption buildup rate.",
                            "§7• Steel (2/5/7/2): §fSet: -30% blast dmg. §8Weight: §f-0.1%/ingot, -1%/blk (100 blks=0 spd).",
                            "  §fSteel tools: +5% gravity each in hotbar/offhand (max 10 = +50%).",
                            "§9• Wolfite (3/6/8/3): §fAllowed in beast form. Set: 0 knockback & lethal blast save",
                            "  §f(leaves 2 HP, 60m CD). Wolfite tools: §eInternal War§f (Regen II/60s, +5s/peaceful kill).",
                            "§d• True Wolfite (4/8/10/4, 111 dur.): §fIndestructible (void rescue). Set: §dAPEX§f",
                            "  §f(on death: 50% HP, hits hostiles 50m for 80% Atk+20% max HP, heals & 50% overflow -> Abs.). Overflow: +150% wear."
                    )
            ),
            new WikiTopic(
                    "Armaduras Bestiales", "Beast Armors",
                    "Armaduras para Licántropo", "Beast-Compatible Armors",
                    "4 SETS", "4 SETS",
                    0xFFF97316, CanvasKind.ITEM_ROW_AND_BARS,
                    4, 4, "4/4", "4/4", "Bestia", "Beast",
                    List.of(
                            new MetricBar("Blindaje Ligero (1/3/5/2)", "Light Armor (1/3/5/2)", "Tregua lobos · Sin rechazo", "Wolf truce · No eject", 0.50F, 0xFF94A3B8),
                            new MetricBar("Hielo / Guardián Inf.", "Ice / Infernal Guardian", "Anti-calor / Espinas", "Anti-heat / Thorns", 0.85F, 0xFF38BDF8),
                            new MetricBar("Samurái Lupino", "Lupine Samurai", "x2 Rango · Doble Espada", "2x Reach · Dual Sword", 1.00F, 0xFFEAB308)
                    ),
                    () -> List.of(
                            new ItemStack(ModItems.WEREWOLF_LIGHT_HELMET.get()),
                            new ItemStack(ModItems.ICE_PHASE0_HELMET.get()),
                            new ItemStack(ModItems.INFERNAL_GUARDIAN_HELMET.get()),
                            new ItemStack(ModItems.LUPINE_SAMURAI_HELMET.get())
                    ),
                    List.of(
                            "§7• Exclusividad Bestia: §fEn forma licántropo solo se admiten Wolfita, W. Verd. y estos 4 sets.",
                            "§a• Blindaje Ligero (1/3/5/2): §fLos licántropos (no Nyxar) son neutrales si no los atacas.",
                            "§b• Hielo Fase 0 (3/6/8/3): §fCongela agua en 5x5 al caminar; §binmune a fuego/lava§f",
                            "  §f(a cambio de x10 desgaste de durabilidad repartido en las 4 piezas).",
                            "§6• Guardián Infernal: §fFuente de calor, derrite nieve (7x7), recarga en fuego/lava (-4 dmg/t);",
                            "  §fdrena 1 dur/s fuera (mín 20). Fuego=único 10% HP. Espinas: 4+5% HP máx + fuego 5s (8 dur).",
                            "§e• Samurái Lupino: §fx2 alcance, x2 vel. ataque, flechas x2; doble espada = sin cooldown y",
                            "  §fsuma daño offhand; armas lanzadas vuelven en parábola (3m) girando."
                    ),
                    List.of(
                            "§7• Beast Exclusivity: §fIn beast form only Wolfite, True W. & these 4 sets stay equipped.",
                            "§a• Light Armor (1/3/5/2): §fWerewolves (not Nyxar) ignore you unless provoked.",
                            "§b• Ice Phase 0 (3/6/8/3): §fFreezes water 5x5 underfoot; §bfire/lava immune§f",
                            "  §f(drains 10x durability wear split across all 4 pieces).",
                            "§6• Infernal Guardian: §fHeat source, melts snow (7x7), recharges in fire/lava (-4 dmg/t);",
                            "  §fdrains 1 dur/s outside (min 20). Heat=single 10% HP. Thorns: 4+5% HP + 5s burn (8 dur).",
                            "§e• Lupine Samurai: §f2x reach, 2x atk speed, 2x arrows; dual swords = zero cooldown &",
                            "  §fadds offhand damage; thrown weapons orbit 3m overhead spinning."
                    )
            ),
            new WikiTopic(
                    "Armas Únicas I", "Unique Weapons I",
                    "Armas Únicas: Melee", "Unique Weapons: Melee",
                    "MELEE", "MELEE",
                    0xFFEF4444, CanvasKind.ITEM_ROW_AND_BARS,
                    4, 4, "4/4", "4/4", "Dual", "Dual",
                    List.of(
                            new MetricBar("Colmillo Primigenio", "Primordial Fang", "x4 Karma- · Saqueo x10", "4x Karma- · Loot x10", 0.90F, 0xFFEF4444),
                            new MetricBar("Espadón / Hoja Infernal", "Greatsword / Infernal", "x3 Alfa/Atq>80 · 10 carg.", "3x Alpha/80+ · 10 chg", 0.95F, 0xFFF97316),
                            new MetricBar("Garras Blindadas (5 tiers)", "Armored Claws (5 tiers)", "x2 Lobo · +20%/combo", "2x Wolf · +20%/combo", 0.85F, 0xFFFB7185)
                    ),
                    () -> List.of(
                            new ItemStack(ModItems.PRIMORDIAL_WOLF_FANG.get()),
                            new ItemStack(ModItems.LUPINE_GREATSWORD.get()),
                            new ItemStack(ModItems.INFERNAL_PREDATOR_BLADE.get()),
                            new ItemStack(ModItems.WOLFITE_ARMORED_CLAWS.get())
                    ),
                    List.of(
                            "§c• Colmillo Primigenio: §f+300% daño (x4) si Karma <0; Saqueo x10 nativo. Bloquea offhand,",
                            "  §fno admite encantamientos y se repara +250 dur. con Vial de Sangre (mano o yunque).",
                            "§6• Espadón Lupino: §fHumano: -50% vel., -90% atk spd, caída x2.5. Licántropo: daño mín 10,",
                            "  §f+200% (x3) si Alfa o Atq >80. Lanzable en lobo (rompe vegetación 10m y se clava).",
                            "§4• Hoja Depredador Infernal: §fHereda Espadón + fuego 6s + barrido (12 daño). Shift+Clic der.:",
                            "  §fquema 20% HP actual para sumarlo permanente a una stat. En lava: 10 cargas (3 bolas fuego).",
                            "§d• Garras Blindadas (Plata/Acero/Galena/Wolfita/W.Verd.): §fRender dual; x2 en lobo,",
                            "  §fSangrado (5s) y combo al mismo objetivo <=3s (+20% por golpe, máx 5 = +100%)."
                    ),
                    List.of(
                            "§c• Primordial Fang: §f+300% dmg (4x) if Karma <0; native 10x Looting. Blocks offhand,",
                            "  §fcannot be enchanted; repairs +250 dur. with Blood Vial (hand or anvil).",
                            "§6• Lupine Greatsword: §fHuman: -50% spd, -90% atk spd, 2.5x fall. Werewolf: min 10 dmg,",
                            "  §f+200% (3x) if Alpha or Atk >80. Throwable in wolf form (clears 10m plants, sticks).",
                            "§4• Infernal Predator Blade: §fInherits Greatsword + 6s fire + sweep (12 dmg). Shift+R-click:",
                            "  §fburns 20% current HP permanently into a cycling stat. Lava: 10 charges (3 fireballs).",
                            "§d• Armored Claws (Silver/Steel/Galena/Wolfite/True W.): §fDual render; 2x in wolf,",
                            "  §fBleeding (5s) & chain combo <=3s (+20%/hit, max 5 = +100%)."
                    )
            ),
            new WikiTopic(
                    "Armas Únicas II", "Unique Weapons II",
                    "Armas Únicas: Rango y Arroj.", "Unique Weapons: Ranged & Thrown",
                    "RANGO", "RANGED",
                    0xFF38BDF8, CanvasKind.ITEM_ROW_AND_BARS,
                    4, 4, "4/4", "4/4", "3D", "3D",
                    List.of(
                            new MetricBar("Arco Plateado / Ascendido", "Silver / Ascended Bow", "x3 vel. / +90% & Cohete", "3x vel. / +90% & Rocket", 0.90F, 0xFF38BDF8),
                            new MetricBar("Hacha Maldita", "Cursed Warrior Axe", "Giro 26 · 90% HP expl.", "Spin 26 · 90% HP blast", 0.95F, 0xFFA855F7),
                            new MetricBar("Guadaña Cosechador", "Harvester Scythe", "Búmeran 10m · 3s giro", "10m Boomerang · 3s spin", 0.85F, 0xFF22C55E)
                    ),
                    () -> List.of(
                            new ItemStack(ModItems.SILVER_BOW.get()),
                            new ItemStack(ModItems.ASCENDED_HUNTER_BOW.get()),
                            new ItemStack(ModItems.CURSED_WARRIOR_AXE.get()),
                            new ItemStack(ModItems.HARVESTER_SCYTHE.get())
                    ),
                    List.of(
                            "§f• Arco Plateado: §fx3 alcance/velocidad de flecha (también se entrega si crafteas el Ascendido",
                            "  §fsin tener 50 niveles de XP disponibles).",
                            "§b• Arco Cazador Ascendido: §fConsume 50 nv XP al craftear. Carga 40t, sin caída, +90% daño",
                            "  §fa carga máx, Veneno Plata máx (no muertos/lobos). Dispara cohetes (10*2^(n-1), máx 5).",
                            "§5• Hacha Guerrero Maldito: §fClic der. / Shift+Clic der.: §dCorte Giratorio§f 3ª persona",
                            "  §f(26 daño, radio 4.5m, ignora 100% Def/Res). Carga >=8t: arroja explosión 90% HP máx.",
                            "§a• Guadaña de Cosechador: §fCarga >=6t: lanza guadaña giratoria (10 blq, gira 3s en destino)",
                            "  §fdañando en cada tick válido y regresando sola al slot original. Compatible con [X]."
                    ),
                    List.of(
                            "§f• Silver Bow: §f3x arrow range/velocity (also granted if crafting Ascended Bow",
                            "  §fwithout 50 XP levels available).",
                            "§b• Ascended Hunter Bow: §fCosts 50 XP lv on craft. 40t draw, no gravity, +90% full-charge",
                            "  §fdmg, max Silver Poison (undead/wolves). Fires fireworks (10*2^(n-1), max 5 targets).",
                            "§5• Cursed Warrior Axe: §fTap / Shift+R-click: §d3rd-person Spin Slash§f",
                            "  §f(26 dmg, 4.5m radius, ignores 100% Def/Res). Charge >=8t: throws 90% Max HP blast.",
                            "§a• Harvester Scythe: §fCharge >=6t: spinning boomerang (10m, hovers 3s at apex)",
                            "  §fdamaging per tick before returning to original slot. Works with [X] Fang Storm."
                    )
            ),
            new WikiTopic(
                    "Herrería / Heridas", "Smithing / Wounds",
                    "Herrería, Cactus y Notch", "Smithing, Cactus & Notch",
                    "HERRERÍA", "SMITHING",
                    0xFFFF5722, CanvasKind.SMITHING_FLOW_AND_BARS,
                    4, 4, "-32%", "-32%", "4 Piezas", "4 Pieces",
                    List.of(
                            new MetricBar("Heridas Profundas (1–4 pz)", "Deep Wounds (1–4 pcs)", "-8 / -16 / -24 / -32%", "-8 / -16 / -24 / -32%", 0.80F, 0xFF22C55E),
                            new MetricBar("Manzana de Notch", "Notch Apple", "8 Infus. + 1 Manz. -> Horno", "8 Infus. + 1 Apple -> Smelt", 1.00F, 0xFFF59E0B)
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
                            "  §fEjemplo: 10% robo sobre 100 de daño -> 10.0 bruto -> §a6.8§f final con -32%.",
                            "§e• Manzana Dorada Encantada (v3.1.0): §fRodea 1 Manzana Dorada con 8 §dInfusiones de Magia",
                            "  §dDorada§f -> Manzana Imbuida -> fundir/cocinar en cualquier horno (5.0 XP)."
                    ),
                    List.of(
                            "§6• Infernal Blade (Smithing): §fLupine Greatsword + Wolfite Template + Cerberus Heart.",
                            "§a• Deep Wounds: §fAny armor + Wolfite/Netherite Template + §2Cactus§f.",
                            "  §fEach piece cuts enemy healing/lifesteal by 8% (up to 32% with full set).",
                            "  §fExample: 10% lifesteal on 100 dmg -> 10.0 raw -> §a6.8§f final with -32%.",
                            "§e• Enchanted Golden Apple (v3.1.0): §fSurround 1 Golden Apple with 8 §dGolden Magic",
                            "  §dInfusions§f -> Energy-Imbued Apple -> smelt/cook in any furnace (5.0 XP)."
                    )
            ),
            new WikiTopic(
                    "Encantos y Minerales", "Enchants & Minerals",
                    "12 Minerales y 9 Encantos", "12 Minerals & 9 Enchants",
                    "+20% PROB.", "+20% RATE",
                    0xFF38BDF8, CanvasKind.ITEM_ROW_AND_BARS,
                    12, 12, "12/12", "12/12", "9 Enc.", "9 Ench.",
                    List.of(
                            new MetricBar("Garantizado (XP)", "Guaranteed (XP)", "100 rerolls XP", "100 XP rerolls", 0.50F, 0xFF22C55E),
                            new MetricBar("Garantizado (Mineral)", "Guaranteed (Ore)", "1000 minerales", "1000 minerals", 0.80F, 0xFF38BDF8)
                    ),
                    () -> minerals("iron", "gold", "copper", "steel", "diamond", "emerald", "wolfite", "true_wolfite", "silver", "lead", "netherite", "golden_magic_infusion"),
                    List.of(
                            "§b• Mesa Híbrida: §fReroll XP (nivel) o Mineral (variedad). Garant.: 100 XP / 1000 min.",
                            "  §fClic der. con mineral (-10 XP) -> Encantado (+20% prob. mod en vez de lapislázuli; blq. 3x3).",
                            "§e• 12 Engarces (5/accesorio): §fHierro +5% Perf | Oro +5% Crít | §6Cobre (blq.) +10% Suerte§f",
                            "  §fAcero +8% Def | Diam. +5 Atq | Esmer. +2% Atq | Wolf. +2.5 HP | W.Verd +10% D.Crít",
                            "  §fPlata +15% Crít | Plomo +8% Res | Nether. +15% Perf | §dInfusión Dorada +1% Robo§f.",
                            "§d• 9 Encantamientos del Mod (tooltip dinámico por nivel):",
                            "  §fArrebatar (-10%/nv, máx 30%, 15s) | Abrumar (10s -> 100% Perf +100%/nv)",
                            "  §fVenganza (acumula 400/nv) | Mano Benévola (+2 Suerte/pz, +80% set, +100%/nv drop)",
                            "  §fAguante (+30%/nv durab.) | Puñalada (+25%/nv cortas) | Cosecha (+4%/nv robo guadaña)",
                            "  §fSublimación (+15%/nv vel. atq) | Tiro Certero (flechas crít, +20%/nv D.Crít)."
                    ),
                    List.of(
                            "§b• Hybrid Table: §fXP reroll (tier) or Mineral (variety). Pity: 100 XP / 1000 ores.",
                            "  §fR-click mineral (-10 XP) -> Enchanted (+20% mod rate vs lapis; 3x3 blocks).",
                            "§e• 12 Sockets (5/accessory): §fIron +5% Pierce | Gold +5% Crit | §6Copper (blk) +10% Luck§f",
                            "  §fSteel +8% Def | Dia. +5 Atk | Emer. +2% Atk | Wolf. +2.5 HP | True W. +10% Crit Dmg",
                            "  §fSilver +15% Crit | Lead +8% Res | Nether. +15% Pierce | §dGold Infusion +1% Lifesteal§f.",
                            "§d• 9 Mod Enchantments (live tooltip per level):",
                            "  §fSnatch (10%/lv, max 30%, 15s) | Overwhelm (10s -> 100% Pierce +100%/lv)",
                            "  §fVengeance (stores 400/lv) | Benevolent Hand (+2 Luck/pc, +80% set, +100%/lv drops)",
                            "  §fEndurance (+30%/lv durab.) | Stab (+25%/lv short) | Blood Harvest (+4%/lv scythe LS)",
                            "  §fSublimation (+15%/lv atk spd) | True Shot (crit arrows, +20%/lv Crit Dmg)."
                    )
            ),
            new WikiTopic(
                    "Estaciones y JEI", "Stations & JEI",
                    "Estaciones, Tolvas y Pociones", "Workstations, Hoppers & Potions",
                    "JEI 249/249", "JEI 249/249",
                    0xFF10B981, CanvasKind.ITEM_ROW_AND_BARS,
                    8, 8, "8/8", "8/8", "JEI OK", "JEI OK",
                    List.of(
                            new MetricBar("Fundidora (Velocidad/Lava)", "Foundry (Speed/Lava)", "2.5x · 20,000 ticks", "2.5x · 20,000 ticks", 0.95F, 0xFFFF5722),
                            new MetricBar("Suerte Mejorada (8/16/6m)", "Enhanced Luck (8/16/6m)", "+3/+6 · Tope 30:00", "+3/+6 · Cap 30:00", 0.90F, 0xFF22C55E),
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
                            "§6• Fundidora: §fXP acumulada, lava 1000 mB=20k ticks, menas 1–3, aleación Oro Concentrado.",
                            "§b• Tolvas y XP (v3.2.0): §fTodas las mesas soportan tolvas; hornos/tolvas muestran panel XP",
                            "  §flateral (botón recolectar sin sacar ítems; excluido en JEI). Barriles muestran agua cargada.",
                            "§e• Cocina: §fHorno de Pan (x2, incluye Bollo Saciente) y Olla de Cocción (fogata + extras).",
                            "§a• Poción Suerte Mejorada: §fInfusión Azucarada + Pan Dulce cocinado -> +3 Suerte (8:00),",
                            "  §fRedstone -> 16:00, Glowstone -> +6 (6:00). Beber acumula hasta §e30:00§f (nivel mayor reemplaza).",
                            "§d• JEI: §f9 categorías propias, transferencia, Herrería Cactus/Infernal y Yunque Colmillo."
                    ),
                    List.of(
                            "§6• Foundry: §fStored XP, 1000 mB lava=20k ticks, ores 1–3 ingots, Concentrated Gold alloy.",
                            "§b• Hoppers & XP (v3.2.0): §fAll stations support hoppers; furnaces/hoppers show side XP",
                            "  §fpanel (collect button, JEI-excluded). Barrels display loaded water level.",
                            "§e• Cooking: §fBread Oven (2x, incl. Satiating Bread Roll) & Cooking Pot (campfire + extras).",
                            "§a• Enhanced Luck Potion: §fSugared Infusion + cooked Sweet Bread -> +3 Luck (8:00),",
                            "  §fRedstone -> 16:00, Glowstone -> +6 (6:00). Stacks duration up to §e30:00§f (higher tier replaces).",
                            "§d• JEI: §f9 custom categories, transfers, Cactus/Infernal Smithing & Fang Anvil repair."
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
