package com.wereworld.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class GuideBookScreenOpener {
    public static void openGuideBook() {
        Minecraft mc = Minecraft.getInstance();
        String lang = (mc != null && mc.getLanguageManager() != null) ? mc.getLanguageManager().getSelected() : "en_us";
        boolean isSpanish = lang != null && lang.startsWith("es");

        List<Component> pages = new ArrayList<>();

        if (isSpanish) {
            buildSpanishPages(pages);
        } else {
            buildEnglishPages(pages);
        }

        if (mc != null && mc.gui != null) {
            mc.gui.setScreen(new BookViewScreen(new BookViewScreen.BookAccess(pages)));
        }
    }

    private static void buildSpanishPages(List<Component> pages) {
        // Página 1: Bienvenida
        pages.add(Component.literal(
                "§1§lWEREWORLD\n" +
                "§0§oCrónicas de la Luna\n\n" +
                "§0Bienvenido a WereWorld.\n" +
                "En este grimorio\n" +
                "hallarás los secretos\n" +
                "de la maldición lupina,\n" +
                "metales sagrados,\n" +
                "alquimia y las bestias\n" +
                "que acechan la noche."
        ));

        // Página 2: La Infección
        pages.add(Component.literal(
                "§4§lLA INFECCIÓN\n\n" +
                "§0El mordisco de un\n" +
                "hombre lobo transmite\n" +
                "la §cInfección de Sangre§0.\n\n" +
                "§0Durante la infección\n" +
                "sufrirás debilidad.\n" +
                "Al caer la noche,\n" +
                "despertarás convertido\n" +
                "en un §4Licántropo§0."
        ));

        // Página 3: Curar Infección
        pages.add(Component.literal(
                "§2§lCURAR INFECCIÓN\n\n" +
                "§0Para purificarte\n" +
                "antes de transformarte:\n\n" +
                "§2• Estofado Wolfsbane\n" +
                "§b• Alcohol Antiséptico\n" +
                "§6• Licor Purificación\n\n" +
                "§8Tras la primera noche,\n" +
                "el pacto es eterno."
        ));

        // Página 4: Formas Lupinas
        pages.add(Component.literal(
                "§1§lFORMAS LUPINAS\n\n" +
                "§0Alterna de forma\n" +
                "con la tecla [§6V§0].\n\n" +
                "§2Forma Humana:§0\n" +
                "§0Conserva tu humanidad.\n" +
                "Puedes equipar\n" +
                "armaduras normales\n" +
                "y los aldeanos no te\n" +
                "temerán al verte."
        ));

        // Página 5: Forma Bestia
        pages.add(Component.literal(
                "§4§lFORMA BESTIA\n\n" +
                "§0Al liberar a la bestia\n" +
                "con [§6V§0] obtienes:\n\n" +
                "§c• Velocidad +50%\n" +
                "§c• Alcance +3 a +5 blq\n" +
                "§c• Ataque voraz\n" +
                "§c• Visión Nocturna\n" +
                "§c• Sentidos de cazador\n\n" +
                "§8Tus armaduras se\n" +
                "desequipan al mutar."
        ));

        // Página 6: Menú de Licantropía
        pages.add(Component.literal(
                "§5§lMENÚ DE BESTIA\n\n" +
                "§0Presiona [§6H§0] para\n" +
                "abrir tu menú de poder.\n\n" +
                "§0Allí podrás:\n" +
                "§b• Subir de Senda\n" +
                "§6• Ver tu Karma\n" +
                "§c• Mejorar stats Alfa\n" +
                "§e• Consultar bonos"
        ));

        // Página 7: Senda de Control
        pages.add(Component.literal(
                "§2§lSENDA DE CONTROL\n\n" +
                "§0Enfocada en dominar\n" +
                "tu lado humano:\n\n" +
                "§a• Nv.5: +10% Vida\n" +
                "§a• Nv.15: Regen HP<10%\n" +
                "§a• Nv.25: Comer sin\n" +
                "  penalización (1/2\n" +
                "  hambre, igual sat.)\n" +
                "§a• Nv.50: +20% Suerte\n\n" +
                "§8Ganas temple y calma."
        ));

        // Página 8: Senda Salvaje
        pages.add(Component.literal(
                "§4§lSENDA SALVAJE\n\n" +
                "§0El poder destructivo\n" +
                "de la bestia pura:\n\n" +
                "§c• Nv.5: +8% Daño total\n" +
                "§c• Nv.10: +2 Daño base\n" +
                "§c• Nv.15: 5% Robo vida\n" +
                "§c• Nv.50: Dieta carnívora\n\n" +
                "§8Fuerza bruta voraz."
        ));

        // Página 9: Karma: El Protector
        pages.add(Component.literal(
                "§6§lEL PROTECTOR\n\n" +
                "§a[+200] Karma Protector:§0\n" +
                "§0Caza monstruos de la\n" +
                "noche para defender\n" +
                "a las aldeas.\n\n" +
                "§2Beneficios:§0\n" +
                "§0Los aldeanos ofrecerán\n" +
                "grandes descuentos y\n" +
                "los golems te cuidarán."
        ));

        // Página 10: Karma: El Depredador
        pages.add(Component.literal(
                "§c§lEL DEPREDADOR\n\n" +
                "§c[-200] Depredador:§0\n" +
                "§0Atacar aldeanos o\n" +
                "ganado te vuelve una\n" +
                "amenaza temida.\n\n" +
                "§4Consecuencias:§0\n" +
                "§0Los Golems de Hierro\n" +
                "te atacarán a matar\n" +
                "en cuanto te huelan."
        ));

        // Página 11: Hombre Lobo Común
        pages.add(Component.literal(
                "§4§lHOMBRE LOBO\n\n" +
                "§0Acecha en bosques y\n" +
                "taigas. Caza en manada.\n\n" +
                "§cDe noche duplica su\n" +
                "velocidad y defensa.\n\n" +
                "§8Débil al fuego y a\n" +
                "las armas de plata pura."
        ));

        // Página 12: Hombre Lobo Alfa
        pages.add(Component.literal(
                "§6§lHOMBRE LOBO ALFA\n\n" +
                "§0Depredador supremo de\n" +
                "5 metros de altura.\n\n" +
                "§cInflige sangrado voraz\n" +
                "y aullidos aturdidores.\n\n" +
                "§6Botín Legendario:§0\n" +
                "§0Corazón Alfa y cortes\n" +
                "Tomahawk de carne."
        ));

        // Página 13: Bosque Pinos Oscuros
        pages.add(Component.literal(
                "§2§lPINOS OSCUROS\n\n" +
                "§0Bioma continental con\n" +
                "árboles gigantes de más\n" +
                "de 40 bloques de alto.\n\n" +
                "§0Suelo de podzol,\n" +
                "niebla densa, manadas\n" +
                "lupinas y flores\n" +
                "silvestres de Wolfsbane."
        ));

        // Página 14: Wolfsbane (Acónito)
        pages.add(Component.literal(
                "§5§lWOLFSBANE\n\n" +
                "§0Flor sagrada violeta\n" +
                "que repele licántropos.\n\n" +
                "§2Aparición:§0\n" +
                "§0Crece en bosques,\n" +
                "taigas, prados y pantanos.\n\n" +
                "§8Esencial para estofados\n" +
                "y pociones curativas."
        ));

        // Página 15: La Plata Sagrada
        pages.add(Component.literal(
                "§7§lPLATA SAGRADA\n\n" +
                "§0Metal bendito contra\n" +
                "la plaga lupina:\n\n" +
                "§f• Daño x2.5 a bestias\n" +
                "§f• Purifica debilidades\n" +
                "§c• Quema y envenena a\n" +
                "  jugadores licántropos\n" +
                "  al empuñarla."
        ));

        // Página 16: Plomo y Azufre
        pages.add(Component.literal(
                "§8§lPLOMO Y AZUFRE\n\n" +
                "§8Plomo:§0\n" +
                "§0Metal pesado para\n" +
                "balística y frascos.\n\n" +
                "§6Azufre:§0\n" +
                "§0Mineral amarillo\n" +
                "reactivo para pólvora\n" +
                "y fermentación."
        ));

        // Página 17: El Acero
        pages.add(Component.literal(
                "§8§lEL ACERO\n\n" +
                "§0Forjado uniendo\n" +
                "hierro y carbón en\n" +
                "el Horno de Fundición.\n\n" +
                "§8Armadura Completa:§0\n" +
                "§0Absorbe un §630% del\n" +
                "daño por explosiones§0\n" +
                "y posee gran dureza."
        ));

        // Página 18: La Sagrada Wolfita
        pages.add(Component.literal(
                "§6§lLA WOLFITA\n\n" +
                "§0Metal lunar exclusivo\n" +
                "para licántropos:\n\n" +
                "§e• Inmunidad al empuje\n" +
                "§e• Regeneración pasiva\n" +
                "§e• Absorbe un impacto\n" +
                "  mortal cada hora,\n" +
                "  salvándote la vida."
        ));

        // Página 19: Cocina Feral
        pages.add(Component.literal(
                "§e§lCOCINA FERAL\n\n" +
                "§6Pan Dulce:§0\n" +
                "§0Desata un §dPico de\n" +
                "Azúcar§0 que consume tu\n" +
                "saturación y la vuelve\n" +
                "curación instantánea.\n\n" +
                "§cCarne de Alfa:§0\n" +
                "§0Nutrición lupina tope."
        ));

        // Página 20: Alquimia Lupina
        pages.add(Component.literal(
                "§d§lALQUIMIA LUPINA\n\n" +
                "§0Elixires del mod:\n\n" +
                "§b• Alcohol Antiséptico\n" +
                "§6• Licor Purificación\n" +
                "§d• Conexión Lunar\n" +
                "§5• Elixir Canalización\n\n" +
                "§8Poderes destilados."
        ));

        // Página 21: Cultivo de Levaduras
        pages.add(Component.literal(
                "§6§lLEVADURAS\n\n" +
                "§01. §eFrasco Vidrio:§0\n" +
                "Agua + fruta/trigo cerca\n" +
                "de cultivos -> §aSalvaje§0.\n\n" +
                "§02. §eBarril Ferment.:§0\n" +
                "Calor a 3-5 bloques:\n" +
                "• Oxigen.: -> §bCultivo§0\n" +
                "• Ferment.: -> §6Fresca§0\n" +
                "  y luego §dCervecera§0."
        ));

        // Página 22: Barril de Bebidas
        pages.add(Component.literal(
                "§5§lBARRIL BEBIDAS\n\n" +
                "§0Añade en orden:\n" +
                "1. Cubo de Agua\n" +
                "2. Miel o Azúcar\n" +
                "3. Levadura Cervecera\n\n" +
                "§0Espera 1 min y extrae\n" +
                "con 3 botellas:\n" +
                "• Miel -> §6Hidromiel§0\n" +
                "• Azúcar -> §fLicor Puro§0"
        ));

        // Página 23: Instintos de Caza
        pages.add(Component.literal(
                "§c§lVISIÓN Y OLFATO\n\n" +
                "§0En forma bestia:\n\n" +
                "§c• Viñeta Feral:§0\n" +
                "  Visión de túnel.\n" +
                "§e• Olfato Feral:§0\n" +
                "  Conteo de presas (200m).\n" +
                "§a• Brillo de Presa:§0\n" +
                "  Mobs resplandecientes."
        ));

        // Página 24: La Luna Roja
        pages.add(Component.literal(
                "§4§lLA LUNA ROJA\n\n" +
                "§0Ocurre al azar cada\n" +
                "§c10-15 noches§0 y dura\n" +
                "un ciclo completo.\n\n" +
                "§c• Licántropos: x3 spawn\n" +
                "  y stats x2\n" +
                "§c• Otros hostiles: x2\n" +
                "§6• Botín: +Saqueo III\n" +
                "  (acumulable)\n" +
                "§4• Daño recibido: x2"
        ));

        // Página 25: Cazadores y Wolfsbane
        pages.add(Component.literal(
                "§8§lCAZADORES\n\n" +
                "§0Habitan en §6Cabañas\n" +
                "de Cazadores§0 equipados\n" +
                "con Acero, Plata y\n" +
                "pociones Wolfsbane.\n\n" +
                "§cKarma Negativo (<0):§0\n" +
                "Cazadores y Golems te\n" +
                "atacan siempre.\n" +
                "§5Nota:§0 Los licántropos\n" +
                "huyen de la Wolfsbane."
        ));

        // Página 26: Calabozo de Licántropos
        pages.add(Component.literal(
                "§4§lCALABOZO LUPINO\n\n" +
                "§0Mazmorra subterránea\n" +
                "de §c5 niveles§0 repleta\n" +
                "de licántropos salvajes\n" +
                "y de §64 a 8 Alfas§0.\n\n" +
                "§0En el 5º piso aguarda\n" +
                "el Jefe Final:\n" +
                "§4Nyxar, el Verdugo de\n" +
                "Plata Maldita§0."
        ));

        // Página 27: Nyxar (4 Fases)
        pages.add(Component.literal(
                "§4§lNYXAR (4 FASES)\n\n" +
                "§0Inmune a la Plata.\n" +
                "§6F1 (>70%):§0 Distancia e\n" +
                "invoca esbirros (33%).\n" +
                "§cF2 (40-70%):§0 Sangrado\n" +
                "10s (detona y cura 10%).\n" +
                "§5F3 (10-40%):§0 Solo\n" +
                "cuerpo a cuerpo; anula\n" +
                "proyectiles y objetos.\n" +
                "§4F4 (<10%):§0 Corrosión\n" +
                "10% y fuego maldito."
        ));

        // Página 28: Wolfita Verdadera
        pages.add(Component.literal(
                "§5§lWOLFITA VERDADERA\n\n" +
                "§0Nyxar suelta el\n" +
                "§dFragmento Arcano§0.\n" +
                "Únelo a un Lingote de\n" +
                "Wolfita para forjar\n" +
                "§5Wolfita Verdadera§0.\n\n" +
                "§b• 3x durabilidad que\n" +
                "  la Netherita.\n" +
                "§b• Indestructible ante\n" +
                "  lava, fuego y vacío."
        ));

        // Página 29: Depredador APEX
        pages.add(Component.literal(
                "§6§lDEPREDADOR APEX\n\n" +
                "§0Set completo de Wolfita\n" +
                "Verdadera. Al morir:\n" +
                "§a• Cura 50% + aniquila\n" +
                "  hostiles (50 blq, 300%)\n" +
                "  y convierte exceso en\n" +
                "  Absorción (10m, 50%).\n" +
                "§dDesbordamiento (30m):§0\n" +
                "+150% desgaste; guarda\n" +
                "equipo 1ª muerte (-60%\n" +
                "en 2ª, mín. 1 dur.)."
        ));

        // Página 30: Controles y Atajos
        pages.add(Component.literal(
                "§3§lCONTROLES\n\n" +
                "§0Atajos del mod:\n\n" +
                "§6[V]§0 - Transformación\n" +
                "§6[H]§0 - Menú Licantropía\n\n" +
                "§8Reasigna estas teclas\n" +
                "en Opciones > Controles\n" +
                "> WereWorld."
        ));
    }

    private static void buildEnglishPages(List<Component> pages) {
        // Page 1: Welcome
        pages.add(Component.literal(
                "§1§lWEREWORLD\n" +
                "§0§oChronicles of the Moon\n\n" +
                "§0Welcome to WereWorld.\n" +
                "In this grimoire\n" +
                "you shall uncover the\n" +
                "secrets of the lupine\n" +
                "curse, sacred metals,\n" +
                "alchemy and beasts\n" +
                "stalking the night."
        ));

        // Page 2: The Infection
        pages.add(Component.literal(
                "§4§lTHE INFECTION\n\n" +
                "§0A werewolf bite\n" +
                "transmits the deadly\n" +
                "§cBlood Infection§0.\n\n" +
                "§0During infection\n" +
                "you suffer weakness.\n" +
                "When night falls,\n" +
                "you will awaken\n" +
                "as a §4Werewolf§0."
        ));

        // Page 3: Curing Infection
        pages.add(Component.literal(
                "§2§lCURING INFECTION\n\n" +
                "§0To cleanse yourself\n" +
                "before transforming:\n\n" +
                "§2• Wolfsbane Stew\n" +
                "§b• Antiseptic Alcohol\n" +
                "§6• Purification Spirit\n\n" +
                "§8After first night,\n" +
                "the pact is forever."
        ));

        // Page 4: Lupine Forms
        pages.add(Component.literal(
                "§1§lLUPINE FORMS\n\n" +
                "§0Toggle forms by\n" +
                "pressing [§6V§0].\n\n" +
                "§2Human Form:§0\n" +
                "§0Preserve your humanity.\n" +
                "You can equip normal\n" +
                "armor and villagers\n" +
                "will not flee from\n" +
                "your presence."
        ));

        // Page 5: Beast Form
        pages.add(Component.literal(
                "§4§lBEAST FORM\n\n" +
                "§0Unleashing the beast\n" +
                "with [§6V§0] grants:\n\n" +
                "§c• +50% Speed\n" +
                "§c• +3 to +5 Reach\n" +
                "§c• Vicious Claw Attack\n" +
                "§c• Hunter Instincts\n\n" +
                "§8Equipped armors are\n" +
                "removed on mutating."
        ));

        // Page 6: Beast Menu
        pages.add(Component.literal(
                "§5§lBEAST MENU\n\n" +
                "§0Press [§6H§0] to open\n" +
                "your power interface.\n\n" +
                "§0From there you can:\n" +
                "§b• Level your Path\n" +
                "§6• Track your Karma\n" +
                "§c• Enhance Alpha Stats\n" +
                "§e• Check active buffs"
        ));

        // Page 7: Path of Control
        pages.add(Component.literal(
                "§2§lPATH OF CONTROL\n\n" +
                "§0Focused on mastering\n" +
                "your human side:\n\n" +
                "§a• Lv.5: +10% Max HP\n" +
                "§a• Lv.15: Soothe Hunger\n" +
                "§a• Lv.25: Magic Resist\n" +
                "§a• Lv.50: +2 Luck\n\n" +
                "§8Gain poise and calm."
        ));

        // Page 8: Savage Path
        pages.add(Component.literal(
                "§4§lSAVAGE PATH\n\n" +
                "§0The raw destructive\n" +
                "force of the beast:\n\n" +
                "§c• Lv.5: +8% Total Dmg\n" +
                "§c• Lv.10: +2 Base Dmg\n" +
                "§c• Lv.15: 5% Lifesteal\n" +
                "§c• Lv.50: Carnivore Diet\n\n" +
                "§8Brutal feral might."
        ));

        // Page 9: The Protector
        pages.add(Component.literal(
                "§6§lTHE PROTECTOR\n\n" +
                "§a[+200] Protector Karma:§0\n" +
                "§0Hunt night monsters\n" +
                "to defend villages\n" +
                "and innocent lives.\n\n" +
                "§2Benefits:§0\n" +
                "§0Villagers offer great\n" +
                "trade discounts and\n" +
                "iron golems defend you."
        ));

        // Page 10: The Predator
        pages.add(Component.literal(
                "§c§lTHE PREDATOR\n\n" +
                "§c[-200] Predator Karma:§0\n" +
                "§0Attacking villagers\n" +
                "or livestock turns you\n" +
                "into a feared threat.\n\n" +
                "§4Consequences:§0\n" +
                "§0Iron Golems will hunt\n" +
                "you on sight the moment\n" +
                "they catch your scent."
        ));

        // Page 11: Common Werewolf
        pages.add(Component.literal(
                "§4§lCOMMON WEREWOLF\n\n" +
                "§0Stalks in dark pine\n" +
                "forests and taigas.\n" +
                "Hunts in savage packs.\n\n" +
                "§cAt night doubles its\n" +
                "speed and defense.\n\n" +
                "§8Weak to fire and\n" +
                "pure silver weapons."
        ));

        // Page 12: Alpha Werewolf
        pages.add(Component.literal(
                "§6§lALPHA WEREWOLF\n\n" +
                "§0Apex predator standing\n" +
                "5 blocks in height.\n\n" +
                "§cInflicts deep bleed\n" +
                "and deafening howls.\n\n" +
                "§6Legendary Drops:§0\n" +
                "§0Alpha Heart and juicy\n" +
                "Tomahawk meat cuts."
        ));

        // Page 13: Dark Pine Forest
        pages.add(Component.literal(
                "§2§lDARK PINE FOREST\n\n" +
                "§0Continental biome with\n" +
                "massive trees over 40\n" +
                "blocks in height.\n\n" +
                "§0Features podzol soil,\n" +
                "thick fog, wolf packs,\n" +
                "and wild Wolfsbane\n" +
                "flowers blooming."
        ));

        // Page 14: Wolfsbane
        pages.add(Component.literal(
                "§5§lWOLFSBANE\n\n" +
                "§0Sacred violet blossom\n" +
                "that repels werewolves.\n\n" +
                "§2Habitat:§0\n" +
                "§0Grows naturally across\n" +
                "forests, taigas,\n" +
                "meadows and swamps.\n\n" +
                "§8Crucial for brews\n" +
                "and healing remedies."
        ));

        // Page 15: Sacred Silver
        pages.add(Component.literal(
                "§7§lSACRED SILVER\n\n" +
                "§0Holy metal forged\n" +
                "against the lupine plague:\n\n" +
                "§f• x2.5 Damage to beasts\n" +
                "§f• Cleanses weaknesses\n" +
                "§c• Burns and poisons\n" +
                "  werewolf players\n" +
                "  who wield it."
        ));

        // Page 16: Lead and Sulfur
        pages.add(Component.literal(
                "§8§lLEAD AND SULFUR\n\n" +
                "§8Lead:§0\n" +
                "§0Dense heavy metal\n" +
                "for ballistics and\n" +
                "thick glass jars.\n\n" +
                "§6Sulfur:§0\n" +
                "§0Reactive mineral used\n" +
                "for brewing gunpowder\n" +
                "and fermentation."
        ));

        // Page 17: Steel Forging
        pages.add(Component.literal(
                "§8§lSTEEL FORGING\n\n" +
                "§0Forged by alloying\n" +
                "iron and charcoal inside\n" +
                "the Foundry block.\n\n" +
                "§8Full Armor Set:§0\n" +
                "§0Absorbs §630% blast\n" +
                "damage§0 and provides\n" +
                "high durability."
        ));

        // Page 18: Sacred Wolfite
        pages.add(Component.literal(
                "§6§lSACRED WOLFITE\n\n" +
                "§0Lunar metal crafted\n" +
                "exclusively for wolves:\n\n" +
                "§e• Knockback immunity\n" +
                "§e• Passive regeneration\n" +
                "§e• Absorbs one fatal\n" +
                "  lethal blow per hour,\n" +
                "  saving your life."
        ));

        // Page 19: Feral Cuisine
        pages.add(Component.literal(
                "§e§lFERAL CUISINE\n\n" +
                "§6Sweet Bread Roll:§0\n" +
                "§0Triggers a §dSugar Rush§0\n" +
                "consuming all saturation\n" +
                "to heal you instantly.\n\n" +
                "§cAlpha Werewolf Meat:§0\n" +
                "§0Peak wolf nutrition."
        ));

        // Page 20: Lupine Alchemy
        pages.add(Component.literal(
                "§d§lLUPINE ALCHEMY\n\n" +
                "§0Mod Elixirs:\n\n" +
                "§b• Antiseptic Alcohol\n" +
                "§6• Purification Spirit\n" +
                "§d• Lunar Connection\n" +
                "§5• Channeling Elixir\n\n" +
                "§8Distilled power."
        ));

        // Page 21: Yeast Cultivation
        pages.add(Component.literal(
                "§6§lYEAST CULTURE\n\n" +
                "§01. §eLarge Glass Jar:§0\n" +
                "Water + fruit/wheat near\n" +
                "crops -> §aWild Yeast§0.\n\n" +
                "§02. §eFerment. Barrel:§0\n" +
                "Heat 3-5 blocks away:\n" +
                "• Oxygen.: -> §bCulture§0\n" +
                "• Ferment.: -> §6Fresh§0\n" +
                "  then §dBrewer Yeast§0."
        ));

        // Page 22: Beverage Barrel
        pages.add(Component.literal(
                "§5§lBEVERAGE BARREL\n\n" +
                "§0Add in order:\n" +
                "1. Water Bucket\n" +
                "2. Honey or Sugar\n" +
                "3. Brewer's Yeast\n\n" +
                "§0Wait 1 min, collect\n" +
                "with 3 glass bottles:\n" +
                "• Honey -> §6Mead§0\n" +
                "• Sugar -> §fPure Liquor§0"
        ));

        // Page 23: Hunting Instincts
        pages.add(Component.literal(
                "§c§lHUNTING INSTINCTS\n\n" +
                "§0In Beast Form:\n\n" +
                "§c• Feral Vignette:§0\n" +
                "  Tunnel vision focus.\n" +
                "§e• Feral Scent:§0\n" +
                "  Prey count (200m).\n" +
                "§a• Prey Glow:§0\n" +
                "  Glowing prey aura."
        ));

        // Page 24: The Red Moon
        pages.add(Component.literal(
                "§4§lTHE RED MOON\n\n" +
                "§0Occurs randomly every\n" +
                "§c10-15 nights§0, lasting\n" +
                "a full day+night cycle.\n\n" +
                "§c• Werewolves: 3x spawn\n" +
                "  and 2x stats\n" +
                "§c• Other hostiles: 2x\n" +
                "§6• Loot: +Looting III\n" +
                "  (stacks with gear)\n" +
                "§4• Damage taken: 2x"
        ));

        // Page 25: Hunters & Wolfsbane
        pages.add(Component.literal(
                "§8§lHUNTERS\n\n" +
                "§0Guard §6Hunter Cabins§0\n" +
                "wearing Steel Armor,\n" +
                "Silver Swords, and\n" +
                "Wolfsbane potions.\n\n" +
                "§cNegative Karma (<0):§0\n" +
                "Hunters & Iron Golems\n" +
                "attack you on sight.\n" +
                "§5Note:§0 Werewolves\n" +
                "flee from Wolfsbane."
        ));

        // Page 26: Werewolf Dungeon
        pages.add(Component.literal(
                "§4§lWEREWOLF DUNGEON\n\n" +
                "§0A §c5-level§0 underground\n" +
                "stronghold packed with\n" +
                "wild werewolves and\n" +
                "§64 to 8 Alphas§0.\n\n" +
                "§0On the 5th floor waits\n" +
                "the Final Boss:\n" +
                "§4Nyxar, Executioner of\n" +
                "Cursed Silver§0."
        ));

        // Page 27: Nyxar (4 Phases)
        pages.add(Component.literal(
                "§4§lNYXAR (4 PHASES)\n\n" +
                "§0Immune to Silver.\n" +
                "§6P1 (>70%):§0 Ranged &\n" +
                "summons 33% minions.\n" +
                "§cP2 (40-70%):§0 10s Bleed\n" +
                "(detonates, heals 10%).\n" +
                "§5P3 (10-40%):§0 Melee\n" +
                "only; annuls projectiles\n" +
                "& locks item cooldowns.\n" +
                "§4P4 (<10%):§0 10% gear\n" +
                "wear & cursed fire."
        ));

        // Page 28: True Wolfite
        pages.add(Component.literal(
                "§5§lTRUE WOLFITE\n\n" +
                "§0Nyxar drops the\n" +
                "§dArcane Fragment§0.\n" +
                "Combine with a Wolfite\n" +
                "Ingot to craft\n" +
                "§5True Wolfite§0.\n\n" +
                "§b• 3x Netherite\n" +
                "  durability.\n" +
                "§b• Immune to lava, fire,\n" +
                "  cactus & the void."
        ));

        // Page 29: Apex Predator
        pages.add(Component.literal(
                "§6§lAPEX PREDATOR\n\n" +
                "§0Full True Wolfite set.\n" +
                "On fatal damage:\n" +
                "§a• Heals 50% + nukes\n" +
                "  hostiles (50m, 300%)\n" +
                "  & excess becomes 10m\n" +
                "  Absorption (50%).\n" +
                "§dArcane Overflow (30m):§0\n" +
                "+150% wear; keeps gear\n" +
                "on 1st death (-60% on\n" +
                "2nd death, min 1 dur)."
        ));

        // Page 30: Controls
        pages.add(Component.literal(
                "§3§lCONTROLS\n\n" +
                "§0Mod Keybindings:\n\n" +
                "§6[V]§0 - Transformation\n" +
                "§6[H]§0 - Werewolf Menu\n\n" +
                "§8Rebind keys anytime in\n" +
                "Options > Controls >\n" +
                "Key Binds > WereWorld."
        ));
    }
}
