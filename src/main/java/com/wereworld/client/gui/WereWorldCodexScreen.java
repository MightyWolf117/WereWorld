package com.wereworld.client.gui;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/**
 * Códice Oficial de WereWorld:
 * - Pestaña 0: Bestiario (Mobs, Jefes, Pasivas de Combate y Dificultad)
 * - Pestaña 1: Habilidades RPG (4 Ramas, Pasivas Definitivas y Efectos)
 * - Pestaña 2: Recetario Completo (Equipo, Blindaje Ligero, Alimentos, Bebidas, Pociones y Minerales)
 */
public class WereWorldCodexScreen extends Screen {

    private int currentTab = 0; // 0=Bestiario, 1=Habilidades, 2=Recetario, 3=Wiki Pasivas
    private int currentPage = 0;

    private final Button[] tabButtons = new Button[4];
    private Button prevButton;
    private Button nextButton;

    public WereWorldCodexScreen() {
        super(Component.translatable("gui.wereworld.codex_title"));
    }

    private int getCodexWidth() {
        return Math.max(260, Math.min(this.width - 16, 404));
    }

    private int getCodexHeight() {
        return Math.max(190, Math.min(this.height - 16, 224));
    }

    @Override
    protected void init() {
        super.init();
        int w = getCodexWidth();
        int h = getCodexHeight();
        int left = (this.width - w) / 2;
        int top = (this.height - h) / 2;

        String[] tabKeys = {
                "gui.wereworld.codex.tab_bestiary",
                "gui.wereworld.codex.tab_skills",
                "gui.wereworld.codex.tab_recipes",
                "gui.wereworld.codex.tab_wiki"
        };
        int tabGap = 4;
        int tabW = (w - 20 - tabGap * 3) / 4;
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            this.tabButtons[i] = this.addRenderableWidget(
                    Button.builder(Component.translatable(tabKeys[i]), b -> {
                        this.currentTab = idx;
                        this.currentPage = 0;
                        refreshNav();
                    }).bounds(left + 10 + i * (tabW + tabGap), top + 22, tabW, 18).build());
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
        for (int i = 0; i < 4; i++) {
            this.tabButtons[i].active = (i != this.currentTab);
        }
        int max = getPagesForTab(this.currentTab).size() - 1;
        this.prevButton.active = this.currentPage > 0;
        this.nextButton.active = this.currentPage < max;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int w = getCodexWidth();
        int h = getCodexHeight();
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
        g.text(this.font, pageCounter, left + w - 14 - this.font.width(pageCounter), top + 8, 0xFFB0BEC5, false);

        int boxTop = top + 44;
        int boxBottom = top + h - 30;
        g.fill(left + 10, boxTop, left + w - 10, boxBottom, 0xFF151922);

        int maxTextWidth = w - 32;
        List<String> lines = pages.get(pageIdx);
        int ly = boxTop + 6;
        for (String line : lines) {
            for (FormattedCharSequence wrapped : this.font.split(Component.literal(line), maxTextWidth)) {
                if (ly + 10 > boxBottom - 2) {
                    break;
                }
                g.text(this.font, wrapped, left + 16, ly, 0xFFE6EDF3, false);
                ly += 11;
            }
        }
    }

    private static boolean isSpanish() {
        Minecraft mc = Minecraft.getInstance();
        String lang = (mc != null && mc.getLanguageManager() != null) ? mc.getLanguageManager().getSelected() : "en_us";
        return lang != null && lang.startsWith("es");
    }

    private static List<List<String>> getPagesForTab(int tab) {
        boolean es = isSpanish();
        return switch (tab) {
            case 0 -> es ? BESTIARY_ES : BESTIARY_EN;
            case 1 -> es ? SKILLS_ES : SKILLS_EN;
            case 2 -> es ? RECIPES_ES : RECIPES_EN;
            default -> es ? WIKI_ES : WIKI_EN;
        };
    }

    private static final List<List<String>> WIKI_ES = List.of(
            List.of(
                    "§a§lWIKI: PASIVAS DEL JUGADOR (LICANTROPÍA)",
                    "§b• Humanidad / Forma Bestial: §fControl (Lv.0-100) y Salvajismo (Lv.0-100) escalan tu dominio.",
                    "§6• Dieta Carnívora y Regen Forzada: §fCon saturación curas 0.5 corazones/0.5s (1 sat); sin saturación consumes 2 hambre por 0.5 corazones/1s.",
                    "§e• Karma (Protector / Depredador): §fProteger aldeas y cazar hostiles sube a Protector; matar inocentes te vuelve Depredador.",
                    "§7• Blindaje Ligero de Licántropo: §fEquipable en forma bestial (+40% Res. set completo) y concede tregua con licántropos salvo provocación."),
            List.of(
                    "§5§lWIKI: PASIVAS DEFINITIVAS RPG (JUGADOR)",
                    "§c• Depredador APEX: §f+1% daño por 1% HP restante; +2.5% Prob. Crít y +3% Daño Crít por 1.5% HP faltante; +10% Atq por crítico seguido.",
                    "§d• Magia Licántropa (Espiritual): §fConsume Botellas XP en combate (15s), acumula x5 XP en enemigos y cada 100 XP da +0.5% Res -> 50 Def -> repara 1% equipo.",
                    "§b• Mura Inamovible (Fortaleza): §fTope 25% HP máx en primer golpe (10m CD). En CD acumula +0.8% Def cada 3s (máx 50x).",
                    "§6• Ōkami no kami: §fPrioridad #1 (90m CD). Al morir revives con 75% HP, +100% Res (30s) y +50% Robo de Vida (1m)."),
            List.of(
                    "§6§lWIKI 2.0: NUTRICIÓN 50/50, CERBERO Y FOSO",
                    "§e• Nutrición 50/50 y Dietas: §fHambre y Saturación hasta 50. Dieta Balanceada (>10 mixtos: +10% todas las stats), Carnívoro (+15% ofensivas), Vegetariano (+15% defensivas).",
                    "§c• Cerbero y Bastión del Nether: §fJefe bípedo de 3 cabezas y 4 fases en un bastión indestructible del Nether; dropea el Corazón de Cerbero.",
                    "§5• Foso de los Caídos: §fDungeon indestructible con escalado 30%/45%/70%, ruleta de 10 pasivas (influida por Suerte), drops x3 y temporizador sin salida anticipada.",
                    "§a• Licántropo Druida: §fUsa la skin del bioma, cura (200% ataque) y fortalece al Alfa cada 30s, y da +10% vida máxima (Refuerzos)."),
            List.of(
                    "§c§lWIKI: PASIVAS DE MOBS Y ESCALADO",
                    "§7• Licántropos y Alfas: §fFuria Nocturna (+0.35 Vel y +8 Armadura de noche), masticación en reposo (+6 HP), desgaste x2 de armadura no-Wolfita.",
                    "§e• Debilidades: §fHuyen del Acónito (Wolfsbane) y reciben daño crítico extra + veneno de armas de Plata.",
                    "§b• Infección por Mordida: §fNormal 8%/24%/35% y Alfa 30%/50%/75% según dificultad (Fácil/Normal/Difícil).",
                    "§d• Perforación Hostil y Cazadores: §fMobs perforan 10%/25%/40% según dificultad. Los Cazadores patrullan en grupos de 4, rondan cabañas (máx 10/min, tope 15 en 100b) y defienden Cotos de Cazadores (pilar 1x3 rodeado de Wolfsbane: radio 20b, hasta 6)."),
            List.of(
                    "§4§lWIKI: PASIVAS Y FASES DE NYXAR (JEFE)",
                    "§7• Inmunidades: §fInmune a la Plata y no huye del Acónito. Límite de daño: máx. 25% de su vida máxima por golpe.",
                    "§5• Plata Maldita: §f+1000% stats en Luna Roja, se cura 30% del daño a no-licántropos y escala por cada licántropo caído en su calabozo.",
                    "§c• Fases 1 y 2: §fF1 (>70% HP) combate cuerpo a cuerpo; F2 (<=70%) invoca refuerzos licántropos en la arena.",
                    "§4• Fases 3 y 4: §fF3 (<=40%) bloquea proyectiles, perlas y pociones; F4 (<=10%) purga la arena y aplica sangrado de 10s."));

    private static final List<List<String>> WIKI_EN = List.of(
            List.of(
                    "§a§lWIKI: PLAYER PASSIVES (LYCANTHROPY)",
                    "§b• Humanity / Beast Form: §fControl (Lv.0-100) & Savage (Lv.0-100) scale your mastery.",
                    "§6• Carnivore Diet & Forced Regen: §fWith saturation heals 0.5 hearts/0.5s (1 sat); without saturation spends 2 hunger per 0.5 hearts/1s.",
                    "§e• Karma (Protector / Predator): §fDefending villages raises Protector; slaughtering innocents turns you Predator.",
                    "§7• Light Werewolf Armor: §fWearable in werewolf form (+40% Res full set) and grants truce with werewolves unless provoked."),
            List.of(
                    "§5§lWIKI: RPG ULTIMATE PASSIVES (PLAYER)",
                    "§c• APEX Predator: §f+1% dmg per 1% remaining HP; +2.5% Crit% & +3% Crit Dmg per 1.5% missing HP; +10% Atk per consecutive crit.",
                    "§d• Spirit Magic: §fConsumes XP Bottles in battle (15s), stores 5x XP on target, per 100 XP grants +0.5% Res -> 50 Def -> 1% gear repair.",
                    "§b• Fortress (Immovable Wall): §fCaps first hit at 25% Max HP (10m CD). On CD gains +0.8% Def every 3s (max 50x).",
                    "§6• Ōkami no kami: §fPriority #1 (90m CD). On lethal hit revives with 75% HP, +100% Res (30s) & +50% Lifesteal (1m)."),
            List.of(
                    "§c§lWIKI: MOB PASSIVES & SCALING",
                    "§7• Werewolves & Alphas: §fNight Fury (+0.35 Spd & +8 Armor at night), out-of-combat chewing (+6 HP), 2x durability damage vs non-Wolfite gear.",
                    "§e• Weaknesses: §fFlee from Wolfsbane and take extra damage + poison from Silver weapons.",
                    "§b• Bite Infection: §fNormal 8%/24%/35% and Alpha 30%/50%/75% by difficulty (Easy/Normal/Hard).",
                    "§d• Hostile Piercing & Hunters: §fMobs pierce 10%/25%/40% by difficulty. Hunters patrol in groups of 4, spawn near Cabins (max 10/min, cap 15 in 100b), and guard Hunter Outposts (1x3 pillar surrounded by Wolfsbane: 20b radius, up to 6)."),
            List.of(
                    "§4§lWIKI: NYXAR BOSS PASSIVES & PHASES",
                    "§7• Immunities: §fSilver-immune and ignores Wolfsbane. Damage Cap: max 25% of max HP per hit.",
                    "§5• Cursed Silver: §f+1000% stats in Red Moon, heals 30% of damage dealt to non-werewolves, scales per fallen werewolf in dungeon.",
                    "§c• Phases 1 & 2: §fP1 (>70% HP) heavy melee; P2 (<=70%) summons werewolf reinforcements in the arena.",
                    "§4• Phases 3 & 4: §fP3 (<=40%) blocks projectiles, pearls & potions; P4 (<=10%) purges arena and inflicts 10s bleed."));

    private static final List<List<String>> BESTIARY_ES = List.of(
            List.of(
                    "§6§lLICÁNTROPO COMÚN Y ALFA",
                    "§7• Común: §fFácil 16 HP/3 Atq | Normal 26 HP/5.5 Atq | Difícil 42 HP/7.5 Atq",
                    "§7• Alfa: §fFácil 30 HP/5.5 Atq | Normal 50 HP/9 Atq | Difícil 80 HP/12 Atq",
                    "§e• Perforación de Mobs por Dificultad:",
                    "  §aPacífico 0% §f| §eFácil 10% §f| §6Normal 25% §f| §cDifícil/Hardcore 40%",
                    "§b• Habilidades Base: §fVelocidad y +8 Armadura nocturna, salto mejorado,",
                    "  §fdebilitados por §7Plata (x2.5 daño + veneno)§f y §dWolfsbane (huyen)§f.",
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
                    "§b• Base Traits: §fNight speed & +8 armor, high leap, weak to §7Silver (2.5x + poison)§f,",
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
                    "§d§lEQUIPAMIENTO ESPECIAL (6 SLOTS)",
                    "§7Usa §fLingote de Wolfita§7 + material base (Hierro, Oro, Diamante, Wolfita,",
                    "§7Wolfita Verdadera) en Mesa de Crafteo; §8Netherita§7 en Herrería (desde Diamante):",
                    "§f• Guantes: §7M W M / M _ M   §f• Collar: §7M M M / M _ M / _ W _",
                    "§f• Pendientes: §7M _ M / W _ W §f• Cinturón: §7M M M / M W M / M M M",
                    "§f• Hombreras: §7M W M / M _ M / M _ M  §f• Guardabrazos: §7M W M / M M M",
                    "§6• Wolfita Pura (+2 todo): §fEn [Equipo] combina Accesorio + Wolfita Verdadera."),
            List.of(
                    "§6§lBLINDAJE LIGERO DE LICÁNTROPO Y WOLFITA VERDADERA",
                    "§e• Cuero de Licántropo: §f9 Restos de Licántropo (3x3 en Mesa de Crafteo).",
                    "§6• Blindaje Ligero de Licántropo: §fCasco/Pechera/Grebas/Botas con Cuero de Licántropo.",
                    "  §fMisma armadura plana que Oro (11), equipable en §cforma licántropa§f,",
                    "  §aotorga +40% Resistencia (set) y tregua con licántropos si no atacas primero.",
                    "§d• Lingote de Wolfita Verdadera: §fLingote de Wolfita + Fragmento Arcano (Nyxar).",
                    "  §fHerramientas/Armadura: Crafteo o Herrería sobre Wolfita (3x Netherita)."),
            List.of(
                    "§5§lFUNDIDORA, METALES Y CARBÓN VEGETAL",
                    "§6• Fundidora (2.5x Velocidad): §fAcero (8 Hierro + 1 Blq. Carbón/Vegetal),",
                    "  §fGalena (2 Acero + 1 Plomo + 5 Azufre) y toda receta no-comida.",
                    "  §fMinerales brutos dan §a1-3 lingotes§f; bloques crudos dan bloque metálico.",
                    "§8• Bloque de Carbón Vegetal: §f9 Carbón Vegetal -> 16,000 ticks en todo horno.",
                    "§a• Bola de Slime Sintético: §fFrasco de Miel + Alga/Seca + Nieve/Polvo Hueso.",
                    "§a• Bloque de Slime Sintético: §fBlq. Miel + Blq. Alga Seca + Blq. Nieve/Hueso (da 4 bolas).",
                    "§b• Estaciones: §fBarril Fermentación (S W S / W B W / S W S),",
                    "  §fBarril Bebidas (P B P / S G S / P C P), Mesa Extracción, Mesa Procesamiento."),
            List.of(
                    "§2§lALIMENTOS, PANADERÍA Y COCINA",
                    "§a• Mesa Procesamiento / Crafteo: §fArroz Cosechado + Azada -> 3 Arroz; Trigo -> 2 Harina.",
                    "§f• Olla de Cocina: §fAgua + 6 Arroz + hasta 3 Extras sobre Fogata -> Arroz Cocido.",
                    "§e• Horno de Pan (x2 Producción): §fBollo Denso, de Leche, Dulce, Sabroso,",
                    "  §fPan Artesanal (Bollo Sabroso+Harina), Pan Saciante (Bollo Denso+Miel+Trigo).",
                    "§c• Carnes y Otros: §fCarne de Licántropo/Alfa -> versión cocinada (alta saturación);",
                    "  §fHuevo -> Huevo Frito; Cacao Tostado -> Pasta -> Chocolate Crudo -> Chocolate."),
            List.of(
                    "§b§lLEVADURAS, BEBIDAS Y DESTILACIÓN",
                    "§b• Frasco de Cristal Grande: §fAgua + fruta/trigo cerca de cultivos -> Lev. Salvaje.",
                    "§6• Barril de Fermentación (calor a 3-5 blq):",
                    "  §fOxigenación: Agua + Carbohidrato + Lev. Salvaje -> Cultivo de Levadura.",
                    "  §fFermentación: Cultivo -> Lev. Fresca -> Levadura Cervecera.",
                    "§d• Barril de Bebidas: §fAgua + Miel/Azúcar + Lev. Cervecera -> Hidromiel / Licor Puro.",
                    "§f• Destilación: §fLicor Puro al Horno -> Aguardiente; + Hielo -> Alcohol Antiséptico.",
                    "  §fLicor de Frutas: §fAguardiente + Frutas/Bayas en Mesa de Crafteo."),
            List.of(
                    "§d§lALQUIMIA, POCIONES Y ELIXIRES MÍTICOS",
                    "§5• Mesa de Extracción (3 Azufre): §fCarne Alfa + Poción Rara -> Vial de Sangre.",
                    "  §fPoción Rara + Lingote Plata -> Veneno Plata; + Restos/Wolfsbane -> Res. Licantropía.",
                    "  §fMejoras: +Glowstone (Fuerte/Ultra), +Redstone (Larga), +Pólvora/+Aliento Dragón.",
                    "§6• Elixires Míticos (Mesa de Crafteo):",
                    "  §fElixir Canalización Canina: §7Alcohol Antiséptico + Vial Sangre + Polvo Azufre.",
                    "  §fAlcohol Purificación Ardiente: §7Aguardiente + Wolfsbane + Polvo Blaze.",
                    "  §fConexión Diosa Lunar: §7Hidromiel + Carne Alfa + Esencia/Fragmento Arcano."),
            List.of(
                    "§b§lMINERALES ESPECIALES / ENCANTADOS",
                    "§7Clic derecho en Mesa de Encantamientos con mineral/lingote (-10 XP):",
                    "§f• Hierro Enc.: §a+5% Perforación   §f• Oro Enc.: §e+5% Prob. Crítico",
                    "§f• Acero Enc.: §b+8% Defensa       §f• Diamante Enc.: §c+5 Ataque",
                    "§f• Esmeralda Enc.: §a+2% Ataque    §f• Wolfita Enc.: §d+2.5 Vida Máx.",
                    "§f• Wolfita Verd. Enc.: §5+10% Daño Crítico  §f• Plata Enc.: §7+15% Prob. Crítico",
                    "§f• Plomo Enc.: §9+8% Resistencia   §f• Netherita Enc.: §8+15% Perforación"),
            List.of(
                    "§6§lWEREWORLD 2.1: ARSENAL Y ARMADURAS BESTIA",
                    "§e• Bolsa de Caza: §f15 slots exclusivos para drops de mobs.",
                    "§b• Guadaña Cosechador: §fLanzable 10m, gira 3s y regresa a tu hotbar.",
                    "§c• Garras Blindadas (5 tiers): §fx2 daño en licántropo, Sangrado y combos <=3s.",
                    "§3• Hielo Fase 0 (Hielo Azul): §fInmune a calor (x10 desgaste) y congela agua.",
                    "§6• Guardián Infernal: §fRecarga en fuego/lava; fuera otorga espinas ígneas.",
                    "§e• Samurái Lupino: §fx2 alcance/vel./flechas, parábola 3m + giro, doble espada."),
            List.of(
                    "§d§lWEREWORLD 2.1.1: ENCANTOS, COMIDAS Y RAMA SALVAJE",
                    "§d• Encantamientos: §fArrebatar I-III, Abrumar, Venganza I-IV, Mano Benévola,",
                    "  §fAguante I-III, Puñalada, Cosecha Sangrienta, Sublimación y Tiro Certero.",
                    "§a• Comidas RPG: §fEstofado Alfa (+Atk), Tarta Lunar (+Life), Caldo (+Def);",
                    "  §fcomidas vanilla y de Farmer's Delight otorgan buffs temporales.",
                    "§c• Salvaje 51-100: §f+1% daño/nv (51-99) y §cCarrera Brutal [B] (Nv.100):",
                    "  §f4 patas, 3x salto, +50% vel., -15% caída, -30% hambre. Fardo Caña & Grava 4x."));

    private static final List<List<String>> RECIPES_EN = List.of(
            List.of(
                    "§d§lSPECIAL EQUIPMENT (6 SLOTS)",
                    "§7Craft with §fWolfite Ingot§7 + base material (Iron, Gold, Diamond, Wolfite,",
                    "§7True Wolfite); §8Netherite§7 in Smithing Table (from Diamond):",
                    "§f• Gloves: §7M W M / M _ M     §f• Necklace: §7M M M / M _ M / _ W _",
                    "§f• Earrings: §7M _ M / W _ W   §f• Belt: §7M M M / M W M / M M M",
                    "§f• Pauldrons: §7M W M / M _ M / M _ M  §f• Bracers: §7M W M / M M M",
                    "§6• Pure Wolfite (+2 All): §fIn [Gear] GUI combine Accessory + True Wolfite Ingot."),
            List.of(
                    "§6§lWEREWOLF LIGHT ARMOR & TRUE WOLFITE",
                    "§e• Werewolf Leather: §f9 Werewolf Remains (3x3 in Crafting Table).",
                    "§6• Werewolf Light Armor: §fHelmet/Chestplate/Leggings/Boots from Werewolf Leather.",
                    "  §fSame flat armor as Gold (11), wearable in §cwerewolf form§f,",
                    "  §agrants +40% Resistance (full set) & werewolf truce if unprovoked.",
                    "§d• True Wolfite Ingot: §fWolfite Ingot + Arcane Energy Fragment (Nyxar).",
                    "  §fTools/Armor: Crafting or Smithing over Wolfite (3x Netherite durability)."),
            List.of(
                    "§5§lFOUNDRY, METALS & CHARCOAL",
                    "§6• Foundry (2.5x Speed): §fSteel (8 Iron + 1 Coal/Charcoal Blk), Galena (2 Steel +",
                    "  §f1 Lead + 5 Sulfur), and all non-food vanilla smelting recipes.",
                    "  §fRaw ores yield §a1-3 ingots§f; raw ore blocks smelt into metal blocks.",
                    "§8• Block of Charcoal: §f9 Charcoal -> 16,000 burn ticks in all furnaces.",
                    "§a• Synthetic Slime Ball: §fHoney Bottle + Kelp/Dried Kelp + Snowball/Bone Meal.",
                    "§a• Synthetic Slime Block: §fHoney Blk + Dried Kelp Blk + Snow/Bone Blk (uncrafts to 4).",
                    "§b• Stations: §fFermentation Barrel (S W S / W B W / S W S),",
                    "  §fBeverage Barrel (P B P / S G S / P C P), Extraction & Food Processing Tables."),
            List.of(
                    "§2§lFOODS, BAKERY & COOKING",
                    "§a• Processing / Crafting: §fHarvested Rice + Hoe -> 3 Rice; Wheat -> 2 Flour.",
                    "§f• Cooking Pot: §fWater + 6 Rice + up to 3 Extras over lit Campfire -> Rice Bowl.",
                    "§e• Bread Oven (2x Yield): §fDense/Milk/Sweet/Tasty Bread Rolls,",
                    "  §fArtisan Bread (Tasty Roll+Flour), Satiating Bread (Dense Roll+Honey+Wheat).",
                    "§c• Meats & Others: §fWerewolf/Alpha Meat -> Cooked variants (high saturation);",
                    "  §fEgg -> Fried Egg; Roasted Cocoa -> Paste -> Raw Chocolate -> Chocolate."),
            List.of(
                    "§b§lYEASTS, DRINKS & DISTILLATION",
                    "§b• Large Glass Jar: §fWater + fruit/wheat near crops -> Wild Yeast.",
                    "§6• Fermentation Barrel (heat 3-5 blocks away):",
                    "  §fOxygenation: Water + Carbs + Wild Yeast -> Yeast Culture.",
                    "  §fFermentation: Culture -> Fresh Yeast -> Brewer Yeast.",
                    "§d• Beverage Barrel: §fWater + Honey/Sugar + Brewer Yeast -> Mead / Pure Liquor.",
                    "§f• Distillation: §fSmelt Pure Liquor -> Distilled Spirit; + Ice -> Antiseptic Alcohol.",
                    "  §fFruit Liquor: §fDistilled Spirit + Fruits/Berries in Crafting Table."),
            List.of(
                    "§d§lALCHEMY, POTIONS & MYTHIC ELIXIRS",
                    "§5• Extraction Table (3 Sulfur): §fAlpha Meat + Awkward Potion -> Blood Vial.",
                    "  §fAwkward + Silver Ingot -> Silver Poison; + Remains/Wolfsbane -> Lycan. Resist.",
                    "  §fUpgrades: +Glowstone (Strong/Ultra), +Redstone (Long), +Gunpowder/+Dragon Breath.",
                    "§6• Mythic Elixirs (Crafting Table):",
                    "  §fCanine Channeling Elixir: §7Antiseptic Alcohol + Blood Vial + Sulfur.",
                    "  §fBurning Purification Alcohol: §7Distilled Spirit + Wolfsbane + Blaze Powder.",
                    "  §fLunar Goddess Connection: §7Mead + Alpha Meat + Arcane Fragment."),
            List.of(
                    "§b§lSPECIAL / ENCHANTED MINERALS",
                    "§7Right-click Enchanting Table with mineral/ingot (-10 XP):",
                    "§f• Ench. Iron: §a+5% Piercing     §f• Ench. Gold: §e+5% Crit Chance",
                    "§f• Ench. Steel: §b+8% Defense     §f• Ench. Diamond: §c+5 Attack",
                    "§f• Ench. Emerald: §a+2% Attack    §f• Ench. Wolfite: §d+2.5 Max HP",
                    "§f• Ench. True Wolf.: §5+10% CritDmg §f• Ench. Silver: §7+15% Crit Chance",
                    "§f• Ench. Lead: §9+8% Resistance   §f• Ench. Netherite: §8+15% Piercing"),
            List.of(
                    "§6§lWEREWORLD 2.0: UNIQUE WEAPONS & PIT",
                    "§c• Primordial Wolf Fang: §f+300% Atk on negative karma, 10x native looting, blood vial repair, no enchants/offhand.",
                    "§7• Lupine Greatsword: §f2 Steel Blocks; human penalties, 10 base atk (+200% Alpha/Atk>80), throwable into solid block.",
                    "§6• Infernal Predator Blade: §fBurns HP into chosen stat; Lava grants 10 Incinerator Cannon charges.",
                    "§b• Ascended Hunter Bow: §f3 Bows + 6 Ench. Silver Blocks -> Silver Bow; +50 XP levels -> +90% dmg, rockets, Silver Poison.",
                    "§5• Cursed Warrior Axe: §f2 True Wolfite Axes + Cerberus Heart; 3rd-person spin slash & 90% max HP burn throw."),
            List.of(
                    "§6§lWEREWORLD 2.1: HUNTING ARSENAL & BEAST ARMOR",
                    "§e• Hunting Bag: §f15 slots restricted exclusively to mob drops.",
                    "§b• Harvester Scythe: §fThrowable 10m, spins 3s and returns to your hotbar.",
                    "§c• Armored Claws (5 tiers): §f2x werewolf damage, Bleeding & <=3s hit combos.",
                    "§3• Ice Phase 0 (Blue Ice): §fHeat immunity (10x wear) & freezes water.",
                    "§6• Infernal Guardian: §fRecharges in fire/lava; fire thorns aura outside.",
                    "§e• Lupine Samurai: §f2x reach/speed/arrows, 3m parabola + spin, dual swords."),
            List.of(
                    "§d§lWEREWORLD 2.1.1: ENCHANTS, FOODS & SAVAGERY",
                    "§d• Enchantments: §fSnatch I-III, Overwhelm, Vengeance I-IV, Benevolent Hand,",
                    "  §fEndurance I-III, Stab, Blood Harvest, Sublimation & True Shot.",
                    "§a• RPG Foods: §fAlpha Stew (+Atk), Lunar Tart (+Life), Marrow Broth (+Def);",
                    "  §fvanilla & Farmer's Delight meals also grant timed stat buffs.",
                    "§c• Savagery 51-100: §f+1% dmg/lv (51-99) & §cBrutal Sprint [B] (Lv.100):",
                    "  §fQuadruped, 3x jump, +50% speed, -15% fall, -30% hunger. Cane Bale & Flint->Gravel."));
}
