package com.wereworld.client.gui;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Códice Oficial de WereWorld:
 * - Pestaña 0: Bestiario (Mobs, Jefes, Pasivas de Combate y Dificultad)
 * - Pestaña 1: Habilidades RPG (4 Ramas, Pasivas Definitivas y Efectos)
 * - Pestaña 2: Recetario (Crafteos de Equipo Especial, Minerales Encantados,
 * Fundidora, Alquimia y Cocina)
 */
public class WereWorldCodexScreen extends Screen {

        private int currentTab = 0; // 0=Bestiario, 1=Habilidades, 2=Recetario
        private int currentPage = 0;

        private Button[] tabButtons = new Button[3];
        private Button prevButton;
        private Button nextButton;

        public WereWorldCodexScreen() {
                super(Component.translatable("gui.wereworld.codex_title"));
        }

        @Override
        protected void init() {
                super.init();
                int w = 310;
                int h = 216;
                int left = (this.width - w) / 2;
                int top = (this.height - h) / 2;

                String[] tabKeys = {
                                "gui.wereworld.codex.tab_bestiary",
                                "gui.wereworld.codex.tab_skills",
                                "gui.wereworld.codex.tab_recipes"
                };
                for (int i = 0; i < 3; i++) {
                        final int idx = i;
                        this.tabButtons[i] = this.addRenderableWidget(
                                        Button.builder(Component.translatable(tabKeys[i]), b -> {
                                                this.currentTab = idx;
                                                this.currentPage = 0;
                                                refreshNav();
                                        }).bounds(left + 10 + i * 98, top + 22, 94, 18).build());
                }

                this.prevButton = this.addRenderableWidget(
                                Button.builder(Component.literal("<"), b -> {
                                        if (this.currentPage > 0) {
                                                this.currentPage--;
                                                refreshNav();
                                        }
                                }).bounds(left + 12, top + h - 24, 28, 16).build());
                this.nextButton = this.addRenderableWidget(
                                Button.builder(Component.literal(">"), b -> {
                                        int max = getPagesForTab(this.currentTab).size() - 1;
                                        if (this.currentPage < max) {
                                                this.currentPage++;
                                                refreshNav();
                                        }
                                }).bounds(left + w - 40, top + h - 24, 28, 16).build());
                this.addRenderableWidget(
                                Button.builder(Component.translatable("gui.done"), b -> this.onClose())
                                                .bounds(left + (w / 2) - 40, top + h - 24, 80, 16).build());

                refreshNav();
        }

        private void refreshNav() {
                for (int i = 0; i < 3; i++) {
                        this.tabButtons[i].active = (i != this.currentTab);
                }
                int max = getPagesForTab(this.currentTab).size() - 1;
                this.prevButton.active = this.currentPage > 0;
                this.nextButton.active = this.currentPage < max;
        }

        @Override
        public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
                int w = 310;
                int h = 216;
                int left = (this.width - w) / 2;
                int top = (this.height - h) / 2;

                g.fill(left, top, left + w, top + h, 0xF00D1017);
                g.fill(left - 1, top - 1, left + w + 1, top, 0xFFDAA520);
                g.fill(left - 1, top + h, left + w + 1, top + h + 1, 0xFFDAA520);
                g.fill(left - 1, top, left, top + h, 0xFFDAA520);
                g.fill(left + w, top, left + w + 1, top + h, 0xFFDAA520);

                g.text(this.font, this.title, left + 12, top + 8, 0xFFFFD54F, true);

                List<List<String>> pages = getPagesForTab(this.currentTab);
                int pageIdx = Math.clamp(this.currentPage, 0, pages.size() - 1);
                String pageCounter = (pageIdx + 1) + " / " + pages.size();
                g.text(this.font, pageCounter, left + w - 14 - this.font.width(pageCounter), top + 8, 0xFFB0BEC5,
                                false);

                g.fill(left + 10, top + 44, left + w - 10, top + h - 30, 0xFF151922);

                List<String> lines = pages.get(pageIdx);
                int ly = top + 50;
                for (String line : lines) {
                        g.text(this.font, line, left + 16, ly, 0xFFE6EDF3, false);
                        ly += 12;
                }
        }

        private static boolean isSpanish() {
                Minecraft mc = Minecraft.getInstance();
                String lang = (mc != null && mc.getLanguageManager() != null) ? mc.getLanguageManager().getSelected()
                                : "en_us";
                return lang != null && lang.startsWith("es");
        }

        private static List<List<String>> getPagesForTab(int tab) {
                boolean es = isSpanish();
                return switch (tab) {
                        case 0 -> es ? BESTIARY_ES : BESTIARY_EN;
                        case 1 -> es ? SKILLS_ES : SKILLS_EN;
                        default -> es ? RECIPES_ES : RECIPES_EN;
                };
        }

        private static final List<List<String>> BESTIARY_ES = List.of(
                        List.of(
                                        "§6§lLICÁNTROPO COMÚN Y ALFA",
                                        "§7• Común: §fFácil 16 HP/3 Atq | Normal 26 HP/5.5 Atq | Difícil 42 HP/7.5 Atq",
                                        "§7• Alfa: §fFácil 30 HP/5.5 Atq | Normal 50 HP/9 Atq | Difícil 80 HP/12 Atq",
                                        "§e• Perforación de Mobs por Dificultad:",
                                        "  §aPacífico 0% §f| §eFácil 10% §f| §6Normal 25% §f| §cDifícil/Hardcore 40%",
                                        "§b• Habilidades Base: §fVelocidad y +8 Armadura nocturna, salto mejorado,",
                                        "  §fdebilitados por §7Plata (x2.5 daño)§f y §dWolfsbane (huyen de ella)§f.",
                                        "§c• Luna Roja (cada 10-15 noches, 20m): §fx3 spawns, +50% stats, +Saqueo III,",
                                        "  §fx2 spawns hostiles y x2 daño recibido por el jugador."),
                        List.of(
                                        "§4§lPASIVAS DE COMBATE DE LICÁNTROPOS",
                                        "§7Cada licántropo muestra su pasiva encima de su cabeza:",
                                        "§b1. [Hijo de la Luna]: §fCura 2.5 HP/3s con §cBatalla Sangrienta (30s)§f",
                                        "   §fy gana +20% Resistencia por cada renovación del efecto en combate.",
                                        "§c2. [Colmillo Afilado]: §fBajo 100% HP gana +8% Prob. Crít/2s (máx 80%).",
                                        "   §fAl llegar al 80%, cada golpe recibido suma +30% Daño Crítico (máx 300%).",
                                        "§63. [Manada] (Garantizada en Alfas): §f+8% todas las stats por licántropo",
                                        "   §fa <=100m (máx 40%) + 0.2% robo de vida por cada licántropo adicional.",
                                        "§a4. [Fuerza de la Naturaleza]: §f+10% HP Máx por entidad en 30m (máx +80%)",
                                        "   §fy su golpe escala únicamente con su Vida Máxima (14% HP máx, tope 18)."),
                        List.of(
                                        "§4§lNYXAR, EL VERDUGO DE PLATA MALDITA",
                                        "§7Jefe Final del 5º nivel del Calabozo de Licántropos (Inmune a Plata).",
                                        "§4• Pasiva [Plata Maldita]: §f+1000% stats y +500% botín en Luna Roja.",
                                        "  §fPor cada licántropo muerto en el calabozo: +30% HP, -20% Def, +15% Atq.",
                                        "  §fContra no-licántropos: +40% daño y se cura 30% del daño/Sangrado.",
                                        "  §fContra licántropos: +80% Prob. Crítico y Daño Crítico.",
                                        "  §eTope: §fNo recibe más del 25% de su Vida Máx. por golpe/magia/ambiente.",
                                        "§c• 4 Fases: §fF1 Distancia+Esbirros (33%) | F2 Sangrado 10s |",
                                        "  §fF3 Inmune a proyectiles + Cooldown inf. | F4 Corrosión 10% + Fuego.",
                                        "§8• Cazador (Cabañas): §fAcero + Espada de Plata + Wolfsbane; ataca si Karma < 0."));

        private static final List<List<String>> BESTIARY_EN = List.of(
                        List.of(
                                        "§6§lCOMMON & ALPHA WEREWOLVES",
                                        "§7• Common: §fEasy 16 HP/3 Atk | Normal 26 HP/5.5 Atk | Hard 42 HP/7.5 Atk",
                                        "§7• Alpha: §fEasy 30 HP/5.5 Atk | Normal 50 HP/9 Atk | Hard 80 HP/12 Atk",
                                        "§e• Mob Piercing by Difficulty:",
                                        "  §aPeaceful 0% §f| §eEasy 10% §f| §6Normal 25% §f| §cHard/Hardcore 40%",
                                        "§b• Base Traits: §fNight speed & +8 armor, high leap, weak to §7Silver (2.5x)§f,",
                                        "  §fand actively flee from §dWolfsbane§f.",
                                        "§c• Red Moon (every 10-15 nights, 20m): §f3x spawns, +50% stats, +Looting III,",
                                        "  §f2x hostile spawns and 2x incoming damage to players."),
                        List.of(
                                        "§4§lWEREWOLF COMBAT PASSIVES",
                                        "§7Every werewolf displays its passive above its head:",
                                        "§b1. [Son of the Moon]: §fHeals 2.5 HP/3s during §cBloody Battle (30s)§f",
                                        "   §fand gains +20% Resistance per renewal during combat.",
                                        "§c2. [Sharp Fang]: §fBelow 100% HP gains +8% Crit Chance/2s (max 80%).",
                                        "   §fAt 80%, each hit taken adds +30% Crit Damage (max 300%).",
                                        "§63. [Pack] (Guaranteed on Alphas): §f+8% all stats per werewolf within",
                                        "   §f100 blocks (max 40%) + 0.2% lifesteal per extra werewolf (no cap).",
                                        "§a4. [Force of Nature]: §f+10% Max HP per entity within 30m (max +80%)",
                                        "   §fand deals damage based solely on Max HP (14% Max HP, cap 18)."),
                        List.of(
                                        "§4§lNYXAR, EXECUTIONER OF CURSED SILVER",
                                        "§7Final Boss on floor 5 of the 5-level Werewolf Dungeon (Silver Immune).",
                                        "§4• Passive [Cursed Silver]: §f+1000% stats & +500% loot during Red Moon.",
                                        "  §fPer dungeon werewolf slain: +30% Max HP, -20% Def, +15% Atk.",
                                        "  §fVs non-werewolves: +40% dmg & heals 30% of final dmg & Bleeding.",
                                        "  §fVs werewolves: +80% Crit Chance & Crit Damage.",
                                        "  §eDamage Cap: §fMax 25% of Max HP per single hit/magic/environment.",
                                        "§c• 4 Phases: §fP1 Ranged+Minions | P2 10s Bleed | P3 Melee Only+Lock | P4 Fire.",
                                        "§8• Hunter (Cabins): §fSteel Armor + Silver Sword + Wolfsbane; hostile if Karma < 0."));

        private static final List<List<String>> SKILLS_ES = List.of(
                        List.of(
                                        "§c§lRAMA 1: DEPREDACIÓN (50 Pasos - 10 XP c/u)",
                                        "§fTotales de pasos: §c+30 Ataque | +40% Prob. Crítico | +50% Daño Crítico",
                                        "§6Definitiva [Depredador APEX]:",
                                        "§7Costo: 1 Blq. Wolfita Verdadera, 1 Blq. Netherita, 64 Frag. Arcanos, 100 XP.",
                                        "§f• +1% de daño adicional por cada 1% de vida restante.",
                                        "§f• +2.5% Prob. Crítico y +3% Daño Crítico por cada 1.5% de vida faltante.",
                                        "§f• +10% Ataque por cada golpe crítico consecutivo (se reinicia al fallar).",
                                        "§eNota: §fLos críticos ya no dependen de saltar/caer, sino de Prob. Crítico."),
                        List.of(
                                        "§b§lRAMA 2: MISTICISMO (50 Pasos - 10 XP c/u)",
                                        "§fTotales de pasos: §a+50 Vida Máx | +30% Vida Máx | +250% XP Obtenida",
                                        "§dDefinitiva [Magia Espiritual]:",
                                        "§7Costo: 100 XP, 2 Stacks Blq. Esmeralda (128), 10 Blq. Wolfita.",
                                        "§f• Mesa de Encantamientos + Botella vacía (-5 XP) -> Botella de XP.",
                                        "§f• En combate activa §dMagia Licántropa (15s)§f: cada 2s consume 1 Botella XP,",
                                        "  §facumula x5 XP en el enemigo cercano (la suelta al morir) y cada 100 XP:",
                                        "  §f+0.5% Resistencia -> hasta 50 Defensa -> +1% reparación de equipo."),
                        List.of(
                                        "§7§lRAMA 3: ANOCHECER (50 Pasos - 10 XP c/u)",
                                        "§fTotales de pasos: §b+40 Defensa | +40% Defensa | +20% Resistencia",
                                        "§8Definitiva [Mura Inamovible]:",
                                        "§7Costo: 10 Stacks Blq. Acero (640), 64 Acero Encantado, 5 Blq. Netherita.",
                                        "§f• Otorga §bFortaleza§f: el 1er golpe recibido no supera el 25% de tu Vida Máx.",
                                        "§f• Cooldown de 10m (comida dorada/metálica lo reduce en 1:30m).",
                                        "§f• En cooldown ganas +0.8% Defensa cada 3s (máx 50x), pero un golpe fatal",
                                        "  §frompe 1 armadura o accesorio al azar (salvo Tótem o Wolfita Verdadera)."),
                        List.of(
                                        "§6§lRAMA 4: ŌKAMI NO KAMI (50 Pasos - 10 XP c/u)",
                                        "§7Req: Licántropo + Alfa + 50/50 en 3 ramas + 1 Definitiva.",
                                        "§fTotales de pasos: §a+60% Todas las Stats §c| +250% Daño Recibido",
                                        "§6Definitiva [El Lobo que se volvió un Dios]:",
                                        "§7Costo: 3 Definitivas, 100+ HP Máx, 64 Blq. Wolfita Verdadera, 100 XP.",
                                        "§f• +30 Suerte y efecto §6Ōkami no kami§f (prioridad #1 sobre todo; CD 90m):",
                                        "  §fAl morir resucitas con 75% HP, +100% Resistencia y caída máx. 1 (30s),",
                                        "  §fluego +50% Robo de Vida (1m) y el excedente cura 10% cada 15s."));

        private static final List<List<String>> SKILLS_EN = List.of(
                        List.of(
                                        "§c§lBRANCH 1: PREDATION (50 Steps - 10 XP each)",
                                        "§fStep Totals: §c+30 Attack | +40% Crit Chance | +50% Crit Damage",
                                        "§6Ultimate [APEX Predator]:",
                                        "§7Cost: 1 True Wolfite Blk, 1 Netherite Blk, 64 Arcane Frag, 100 XP.",
                                        "§f• +1% bonus damage per 1% remaining HP.",
                                        "§f• +2.5% Crit Chance & +3% Crit Damage per 1.5% missing HP.",
                                        "§f• +10% Attack per consecutive crit (resets on non-crit).",
                                        "§eNote: §fVanilla fall-crits are replaced by probability-based crits."),
                        List.of(
                                        "§b§lBRANCH 2: MYSTICISM (50 Steps - 10 XP each)",
                                        "§fStep Totals: §a+50 Max HP | +30% Max HP | +250% XP Gained",
                                        "§dUltimate [Spirit Magic]:",
                                        "§7Cost: 100 XP, 128 Emerald Blks, 10 Wolfite Blks.",
                                        "§f• Enchanting Table + Empty Bottle (-5 XP) -> XP Bottle.",
                                        "§f• Grants §dLycanthropic Magic (15s)§f in battle: consumes 1 XP Bottle/2s,",
                                        "  §fstores 5x XP on nearest enemy (drops on kill), and per 100 XP:",
                                        "  §f+0.5% Resistance -> up to 50 Defense -> 1% gear repair."),
                        List.of(
                                        "§7§lBRANCH 3: DUSK (50 Steps - 10 XP each)",
                                        "§fStep Totals: §b+40 Defense | +40% Defense | +20% Resistance",
                                        "§8Ultimate [Immovable Wall]:",
                                        "§7Cost: 640 Steel Blks, 64 Enchanted Steel, 5 Netherite Blks.",
                                        "§f• Grants §bFortress§f: caps first hit taken to 25% Max HP.",
                                        "§f• 10m cooldown (golden/metal foods reduce cooldown by 1:30m).",
                                        "§f• On cooldown: +0.8% Defense/3s (max 50x), but a fatal hit shatters",
                                        "  §f1 random armor or accessory (unless Totem or True Wolfite active)."),
                        List.of(
                                        "§6§lBRANCH 4: ŌKAMI NO KAMI (50 Steps - 10 XP each)",
                                        "§7Req: Alpha Lycanthrope + 50/50 in 3 branches + 1 Ultimate.",
                                        "§fStep Totals: §a+60% All Stats §c| +250% Damage Taken",
                                        "§6Ultimate [The Wolf Who Became a God]:",
                                        "§7Cost: 3 Ultimates, 100+ Max HP, 64 True Wolfite Blks, 100 XP.",
                                        "§f• +30 Luck and §6Ōkami no kami§f (#1 priority over all; 90m CD):",
                                        "  §fRevives at 75% HP, +100% Resistance & max 1 fall dmg (30s),",
                                        "  §fthen +50% Lifesteal (1m); excess heal restores 10% every 15s."));

        private static final List<List<String>> RECIPES_ES = List.of(
                        List.of(
                                        "§d§lEQUIPAMIENTO ESPECIAL (6 SLOTS) Y ENGARCES",
                                        "§7Usa §fLingote de Wolfita§7 + material base (Hierro, Oro, Diamante, Wolfita,",
                                        "§7Wolfita Verdadera) en Mesa de Crafteo; §8Netherita§7 en Herrería (desde Diamante):",
                                        "§f• Guantes: §7M W M / M _ M   §f• Collar: §7M M M / M _ M / _ W _",
                                        "§f• Pendientes: §7M _ M / W _ W §f• Cinturón: §7M M M / M W M / M M M",
                                        "§f• Hombreras: §7M W M / M _ M / M _ M  §f• Guardabrazos: §7M W M / M M M",
                                        "§6• Wolfita Pura (+2 todo): §fEn menú [Equipo] inserta Accesorio + Wolfita Verdadera.",
                                        "§b• Minerales Encantados: §fClic derecho en Mesa de Encantamientos con mineral (-10 XP):",
                                        "  §fHierro +5% Perf | Oro +5% Crít | Acero +8% Def | Diamante +5 Atq | Esmeralda +2% Atq",
                                        "  §fWolfita +2.5 HP | Wolfita Verd. +10% Daño Crít | Plata +15% Crít | Plomo +8% Res | Netherita +15% Perf"),
                        List.of(
                                        "§5§lWOLFITA VERDADERA, FUNDIDORA Y BARRILES",
                                        "§d• Lingote de Wolfita Verdadera: §fLingote de Wolfita + Fragmento Arcano (Nyxar).",
                                        "  §fHerramientas/Armadura: Crafteo directo o Herrería sobre Wolfita (3x Netherita).",
                                        "§6• Fundidora (2.5x Velocidad): §fAcero (8 Hierro + 1 Blq. Carbón/Vegetal),",
                                        "  §fGalena (2 Acero + 1 Plomo + 5 Azufre), y cualquier receta no-comida.",
                                        "  §fMinerales brutos dan §a1-3 lingotes§f; bloques crudos dan bloque metálico.",
                                        "§8• Bloque de Carbón Vegetal: §f9 Carbón Vegetal -> 16,000 ticks en cualquier horno.",
                                        "§b• Barril de Fermentación: §fS W S / W B W / S W S (S=Acero, W=Tablones, B=Barril).",
                                        "§e• Barril de Bebidas: §fP B P / S G S / P C P (G=Botella, C=Gancho de hilo)."),
                        List.of(
                                        "§2§lCOCINA, ARROZ Y LEVADURAS",
                                        "§a• Arroz Limpio: §fArroz Cosechado + Cualquier Azada (solo gasta 1 durabilidad).",
                                        "§f• Olla de Cocina (GUI): §fAgua + 6 Arroz + hasta 3 Extras sobre Fogata encendida.",
                                        "§e• Horno de Pan (GUI): §fHornea masas crudas (x2 producción en panadería).",
                                        "§b• Frasco de Cristal Grande (GUI): §fAgua + fruta/trigo cerca de cultivos -> Lev. Salvaje.",
                                        "§6• Cadena de Levaduras (Barril Fermentación, calor 3-5 blq):",
                                        "  §fOxigenación -> Cultivo | Fermentación -> Lev. Fresca -> Lev. Cervecera.",
                                        "§d• Licores (Barril Bebidas): §fAgua + Miel/Azúcar + Lev. Cervecera -> Hidromiel / Licor."));

        private static final List<List<String>> RECIPES_EN = List.of(
                        List.of(
                                        "§d§lSPECIAL EQUIPMENT (6 SLOTS) & SOCKETS",
                                        "§7Craft with §fWolfite Ingot§7 + base material (Iron, Gold, Diamond, Wolfite,",
                                        "§7True Wolfite); §8Netherite§7 in Smithing Table (from Diamond):",
                                        "§f• Gloves: §7M W M / M _ M     §f• Necklace: §7M M M / M _ M / _ W _",
                                        "§f• Earrings: §7M _ M / W _ W   §f• Belt: §7M M M / M W M / M M M",
                                        "§f• Pauldrons: §7M W M / M _ M / M _ M  §f• Bracers: §7M W M / M M M",
                                        "§6• Pure Wolfite (+2 All): §fIn [Gear] GUI combine Accessory + True Wolfite Ingot.",
                                        "§b• Enchanted Minerals: §fRight-click Enchanting Table with mineral (-10 XP):",
                                        "  §fIron +5% Pierce | Gold +5% Crit | Steel +8% Def | Diamond +5 Atk | Emerald +2% Atk",
                                        "  §fWolfite +2.5 HP | True Wolf. +10% CritDmg | Silver +15% Crit | Lead +8% Res | Netherite +15% Pierce"),
                        List.of(
                                        "§5§lTRUE WOLFITE, FOUNDRY & BARRELS",
                                        "§d• True Wolfite Ingot: §fWolfite Ingot + Arcane Energy Fragment (Nyxar).",
                                        "  §fTools/Armor: Crafting or Smithing over Wolfite (3x Netherite durability).",
                                        "§6• Foundry (2.5x Speed): §fSteel (8 Iron + 1 Coal/Charcoal Blk), Galena (2 Steel +",
                                        "  §f1 Lead + 5 Sulfur), and all non-food vanilla smelting recipes.",
                                        "  §fRaw ores yield §a1-3 ingots§f; raw ore blocks smelt into metal blocks.",
                                        "§8• Block of Charcoal: §f9 Charcoal -> 16,000 burn ticks in all furnaces.",
                                        "§b• Fermentation Barrel: §fS W S / W B W / S W S (S=Steel, W=Planks, B=Barrel).",
                                        "§e• Beverage Barrel: §fP B P / S G S / P C P (G=Glass Bottle, C=Tripwire Hook)."),
                        List.of(
                                        "§2§lCOOKING, RICE & YEASTS",
                                        "§a• Clean Rice: §fHarvested Rice + Any Hoe (consumes 1 durability only).",
                                        "§f• Cooking Pot (GUI): §fWater + 6 Rice + up to 3 Extras over a lit Campfire.",
                                        "§e• Bread Oven (GUI): §fBakes raw doughs (2x bakery output).",
                                        "§b• Large Glass Jar (GUI): §fWater + fruit/wheat near crops -> Wild Yeast.",
                                        "§6• Yeast Chain (Fermentation Barrel, heat 3-5 blocks away):",
                                        "  §fOxygenation -> Culture | Fermentation -> Fresh Yeast -> Brewer Yeast.",
                                        "§d• Liquors (Beverage Barrel): §fWater + Honey/Sugar + Brewer Yeast -> Mead / Liquor."));
}
