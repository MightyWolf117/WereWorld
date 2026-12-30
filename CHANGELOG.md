# Changelog - WereWorld

Todos los cambios notables en este proyecto serán documentados en este archivo.

El formato se basa en [Keep a Changelog](https://keepachangelog.com/es-ES/1.0.0/),
y este proyecto adhiere a [Semantic Versioning](https://semver.org/lang/es/).

## [3.2.0] - 2026-12-29

### Bestiario y Wiki Integrada (`WereWorldCodexScreen`)
- **Panel de detalles con scroll vertical ([CodexCanvasRenderer.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/CodexCanvasRenderer.java), [WereWorldCodexScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/WereWorldCodexScreen.java))**:
  - Añadida sobrecarga de `drawScaledWrappedLines` con desplazamiento por líneas, barra lateral automática y soporte de rueda del ratón (`mouseScrolled`) al situar el cursor sobre el panel derecho.
  - Reinicio automático del scroll al cambiar de pestaña o entrada, y etiqueta de versión actualizada a `v3.2.0 · Unlimited 3D`.
- **Expansión bilingüe (`es`/`en`) de la Wiki y Bestiario ([CodexData.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/CodexData.java))**:
  - **Habilidades (7 temas)**: nuevo tema **`Escalado y Topes`** (fórmula *base-first*, tope Crítico `75%` + conversión `1:0.1`, Absorción global `300% base + 20% máx`, aislamiento de licantropía/Resistencia y desborde Res/Perf), desglose completo de cada pasiva de **Control** / **Salvaje** (`x2` exclusivo por Karma), hitos `Nv.25/50/75/100`, activas `[X]`/`[G]`/`[B]` y detalle completo de las 4 ramas + 4 pasivas definitivas (`1 rama activa`, `2/2` o `1/1` con *Ōkami*).
  - **Equipamiento y Recetas (9 temas)**: separados **`Armaduras Material`** (Plata, Plata Bendita, Acero + peso/gravedad, Wolfita + Guerra Interna, Wolfita Verdadera + APEX/Desborde) y **`Armaduras Bestiales`** (Blindaje Ligero, Hielo Fase 0, Guardián Infernal, Samurái Lupino), más **`Armas Únicas I`** (Colmillo Primigenio, Espadón Lupino, Hoja Infernal, Garras Blindadas) y **`Armas Únicas II`** (Arco Plateado, Arco Ascendido, Hacha Maldita, Guadaña Cosechador).
  - Actualizados **Sets I/II** (Oro `+200%` base paralelo + mitigación `-45%`, Wolfita Verdadera `+8` / `+12/18/29%`), **Herrería/Heridas** (Manzana de Notch), **Encantos y Minerales** (los `12` engarces incl. Cobre e Infusión Dorada + los `9` encantamientos del mod) y **Estaciones y JEI** (Tolvas, panel XP, medidor de agua en barriles y Poción de Suerte Mejorada).

### Parche de Equilibrio (Escalado Base Vanilla, Tope Crítico 75% y Absorción Global)
- **Rebalanceo de la armadura de Wolfita Verdadera (`Depredador APEX`) ([BossAndTrueWolfiteHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/event/BossAndTrueWolfiteHandler.java), [CodexData.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/CodexData.java))**:
  - Sustituido el daño arbitrario de **`300%` de la vida máxima de cada enemigo** por un estallido escalado con el jugador: **`80%` del Ataque + `20%` de la Vida Máxima del jugador** a todas las entidades hostiles en `50` bloques.
  - Solo contabiliza y cura con los golpes efectivamente aplicados (`hurtServer(...) == true`), convirtiendo el exceso en **Absorción** al `50%` sujeta al tope global (`300% base + 20% máx`) tras asegurar `Attributes.MAX_ABSORPTION`.
  - Actualizada la descripción en el Códice (`es`/`en`) y el mensaje `message.wereworld.apex_predator_triggered` en los 8 archivos de idioma (con `%` escapados como `%%`).
- **Ajuste de Wolfita Verdadera y rediseño del Set de Oro (`7 de la Suerte`) ([RpgAccessoryItem.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/item/RpgAccessoryItem.java), [RpgGearManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgGearManager.java), [RpgStatsProfile.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgStatsProfile.java), [UnlimitedBridge.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/integration/UnlimitedBridge.java), [DifficultyScalingHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/difficulty/DifficultyScalingHandler.java), [RpgCombatHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgCombatHandler.java))**:
  - **Wolfita Verdadera**: stats por unidad reducidas de `+10` a **`+8`** (HP/Ataque/Defensa); bonificación de set *Unidad Perfecta* incrementada en `+4%` por nivel (`8/14/25%` → **`12/18/29%`**).
  - **Set de Oro — Drops base paralelos**: tope estricto de **`200%`** aplicado **únicamente al drop base** en paralelo a *Fortuna* / *Saqueo* (recalculando menas sin *Fortuna* y normalizando mobs frente a *Saqueo*, sin multiplicar la dificultad).
  - **Set de Oro — Mitigación defensiva por Suerte sobrante (`≥2` piezas)**: cada **`10` de Suerte sobrante** sobre el umbral de `200%` drops otorga **`+0.5%`** de probabilidad (tope **`50%`**) de reducir **`45%` del daño final** de explosiones y golpes que superen el **`30%`** de la vida máxima, ahora con mensaje en el chat (`message.wereworld.lucky_seven_mitigated`) mostrando daño antes y después.
  - Actualizados `WereWorldInventoryScreen`, `CodexData`, tooltips en los 8 archivos de idioma y la tabla de auditoría.
- **Fix del bloqueo silencioso de stats por `wereworld_creative_stats_active` ([UnlimitedBridge.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/integration/UnlimitedBridge.java), [RpgStatsManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgStatsManager.java), [SyncRpgStatsPayload.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/network/SyncRpgStatsPayload.java), [CreativeStatsScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/CreativeStatsScreen.java), [WereWorldInventoryScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/WereWorldInventoryScreen.java), [RpgGearMenu.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/menu/RpgGearMenu.java))**:
  - Detectado que el override creativo (`wereworld_creative_stats_active`) seguía activo fuera de Creativo, congelando Vida, Defensa, Ataque y accesorios aunque el jugador cambiara ramas o equipo.
  - Sincronizado el estado del override creativo al cliente (`SyncRpgStatsPayload`, bit `2048`), corregido el botón **Aplicar** en `CreativeStatsScreen` (`sendValues(this.creativeOverride)` y envío inmediato al alternar), añadido badge **`[Creativo]`** en las pestañas de stats del inventario, aviso en chat al pasar a Supervivencia con el override activo (se mantiene activo para pruebas en combate), límite de **Suerte** en el editor creativo ampliado a **`10000`** y recálculo al cerrar `RpgGearMenu`.
- **Rediseño del Árbol de Habilidades RPG ([SkillTreeData.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/SkillTreeData.java), [RpgStatsProfile.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgStatsProfile.java), [RpgSkillTreeMenu.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/menu/RpgSkillTreeMenu.java), [RpgSkillTreeScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/RpgSkillTreeScreen.java), [SyncRpgStatsPayload.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/network/SyncRpgStatsPayload.java), [ClientRpgStatsData.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/ClientRpgStatsData.java))**:
  - **Exclusividad de rama activa**: el jugador activa/desactiva manualmente qué rama está en vigor y **solo 1 rama** puede estar activa a la vez (el progreso de las 4 ramas se conserva).
  - **Porcentajes sobre base original**: `Depredación` (`+40%` Prob. Crít, `+50%` Daño Crít) y `Anochecer` (`+20%` Resistencia) dejan de sumarse como planos y pasan a `skillPctCritChance`, `skillPctCritDamage` y `skillPctResistance` calculados sobre el valor base.
  - **Rebalanceo de Ōkami no kami**: reducido de `+60%` todas las stats / `+250%` daño recibido a **`+25%` todas las stats (base) / `+60%` daño recibido**.
  - **Límite de Pasivas Definitivas activas**: máximo **2 definitivas activas** simultáneamente, o **1 sola** si *El Lobo que se volvió un Dios* (`Ōkami`) está activo, con botones manuales de activar/desactivar y limpieza automática de efectos al desactivar.
  - Actualizados `RpgCombatHandler`, `RpgStatsManager`, `UnlimitedBridge`, `MineralEnchantingHandler`, `WereWorldInventoryScreen`, `CodexData` y los archivos de idioma (`en_us.json` y `es_*.json`).
- **Rediseño de Progresión, Puntos de Habilidad y Reinicio de Build ([ProgressionManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/ProgressionManager.java), [RpgStatsProfile.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgStatsProfile.java), [UnlimitedBridge.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/integration/UnlimitedBridge.java), [ProgressionScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/ProgressionScreen.java), [LycanthropeScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/LycanthropeScreen.java), [CodexData.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/CodexData.java))**:
  - Eliminado el escalado pasivo de **`+5%`/nivel** de Progresión; sustituido por **4 hitos finales independientes** (no se mezclan con el multiplicador porcentual ni con el tope de Wolfita Verdadera): **Nv.25** (`×1.15` Vida Máxima final), **Nv.50** (`×1.15` Ataque final), **Nv.75** (`×1.15` Defensa final) y **Nv.100** (`+15%` Daño Infligido).
  - Reducido el valor de cada punto de habilidad invertido de **`+1.0%`** a **`+0.2%`** de los valores base (`SKILL_POINT_PCT = 0.2`), incluida la categoría Vida sobre `lifeMult`.
  - Reducido el costo de reinicio de build en un **80%** (`50 + 10×reinicios` → **`10 + 2×reinicios`**) con límite máximo de **`50` niveles de XP vanilla**.
  - Actualizados `ProgressionScreen` (indicador visual de hitos `Nv25/50/75/100` y decimales en categorías), `LycanthropeScreen` y `CodexData`.
- **Escalado porcentual exclusivo sobre la base original/vanilla ([RpgStatsProfile.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgStatsProfile.java), [RpgStatsManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgStatsManager.java))**:
  - `MaxHealth`, `Defense`, `Attack`, `CritChance` (`5%`) y `CritDamage` (`50%`) cambian de `(base + plano) * (1 + pct/100)` a **`base * (1 + pct/100) + plano (+ excedente)`**, evitando inflación descontrolada de builds.
  - Aislados los modificadores planos de Licantropía/Alfa (`lycanFlatMaxHealth`, `lycanFlatDefense`, `lycanFlatAttack`) fuera de la base vanilla (`rawDef - lycanDef`, `rawAtk - lycanAtk`) y ajustado el delta de `Attributes.MAX_HEALTH` a `finalHp - (rawHp + lycanHp)`.
  - Corregido `MobEffects.RESISTANCE` en [UnlimitedBridge.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/integration/UnlimitedBridge.java) moviéndolo de `gearPctResistance` a `gearFlatResistance` (`+20%`/nivel).
- **Tope de Probabilidad Crítica al `75%` + conversión `1 : 0.1` a Daño Crítico ([RpgStatsProfile.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgStatsProfile.java), [UnlimitedBridge.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/integration/UnlimitedBridge.java), [RpgCombatHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgCombatHandler.java), [EnchantmentEffectsHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/enchantment/EnchantmentEffectsHandler.java))**:
  - Limitado `CritChance` final a `MAX_CRIT_CHANCE = 75.0%` (incluyendo override creativo y `Tiro Certero`).
  - Cada `1%` por encima de `75%` se convierte en **`+0.1%` de Daño Crítico**.
  - Eliminada la duplicación del bono de **Depredador APEX** en `RpgCombatHandler.handleCriticalHitRule` y `EnchantmentEffectsHandler.onIncomingDamage` (ya aplicado una sola vez en `UnlimitedBridge.base_sources`).
- **Tope global de Absorción para TODAS las fuentes (`300% base + 20% máx`) ([RpgStatsProfile.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgStatsProfile.java), [RpgStatsManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgStatsManager.java), [BossAndTrueWolfiteHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/event/BossAndTrueWolfiteHandler.java), [WolfsbaneStewEffect.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/effect/WolfsbaneStewEffect.java))**:
  - Aplicado `enforceAbsorptionCap` en recálculo, cada tick si excede y en `MobEffectEvent.Added` para `MobEffects.ABSORPTION`, además de los escritores directos (Set Wolfita, Desbordamiento Arcano/APEX y Estofado de Acónito).
  - Actualizada la visualización en [ClientRpgStatsData.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/ClientRpgStatsData.java), [WereWorldInventoryScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/WereWorldInventoryScreen.java), [WereWorldHudOverlays.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/WereWorldHudOverlays.java) y [CodexData.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/CodexData.java).

### Correcciones Críticas (Apilamiento, XP Infinita en Hornos, Solapamiento JEI y Acumulación de Suerte Mejorada)
- **Fix de ítems idénticos no apilables (`14` vs `15` componentes) ([WeaponEffectsHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/item/weapons/WeaponEffectsHandler.java), [HuntingBagItem.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/item/HuntingBagItem.java))**:
  - `WeaponEffectsHandler.onLivingDrops` añadía `minecraft:custom_data = {wereworld_mob_drop: 1b}` a todos los drops de mobs (solo para la Bolsa de Caza), sumando `+1` componente e impidiendo apilarlos con copias crafteadas, fundidas, comerciadas o de cofres.
  - Sustituido por registro en memoria (`HuntingBagItem.registerObservedMobDrop`) y ampliación de `ALLOWED_MOB_DROPS` (drops de WereWorld y vanilla comunes), sin mutar los componentes del `ItemStack`.
  - Añadida limpieza automática (`HuntingBagItem.stripLegacyMobDropTag`) al iniciar sesión, abrir contenedores y recoger ítems del suelo para sanear stacks antiguos ya guardados en mundos existentes.
- **Fix de acumulación real en pociones de Suerte Mejorada ([LuckPotionHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/effect/LuckPotionHandler.java), [MobEffectInstanceAccessor.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/mixin/MobEffectInstanceAccessor.java), [wereworld.mixins.json](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/wereworld.mixins.json))**:
  - `MobEffectInstance.mapDuration(...)` en Minecraft `26.3` **no muta** la instancia (únicamente devuelve el `int` calculado), por lo que la suma de duración hasta `30:00` (`36000` ticks) y la limpieza de `old.duration` al subir de nivel no estaban surtiendo efecto.
  - Añadido `@Accessor("duration")` en `MobEffectInstanceAccessor` para mutar `incoming` y `old` directamente antes de `MobEffectInstance.update(...)`.
- **Fix de duplicación infinita de XP en Hornos vanilla y Tolvas ([ContainerXpHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/block/ContainerXpHandler.java))**:
  - Sustituida la llamada a `furnace.getRecipesToAwardAndPopExperience(sl, sp.position())` (que únicamente leía y generaba orbes sin limpiar `recipesUsed`) por `furnace.awardUsedRecipesAndPopExperience(sp)` + `furnace.setChanged()`.
  - Corrige el bug en *Ahumador*, *Horno*, *Alto Horno* y *Tolvas* vinculadas donde la XP acumulada nunca se borraba tras recolectarla.
- **Área de exclusión JEI para el panel lateral de XP ([WereWorldJeiPlugin.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/integration/jei/WereWorldJeiPlugin.java), [ContainerXpClientHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/ContainerXpClientHandler.java))**:
  - Registrado `IGuiContainerHandler` (`getGuiExtraAreas`) mediante `addGenericGuiContainerHandler` para `AbstractFurnaceScreen`, `HopperScreen`, `FoundryScreen` y `BreadOvenScreen`, reutilizando `ContainerXpClientHandler.getPanelBounds(...)` con margen de `2px`.
  - Evita que la lista de ítems de JEI se superponga al panel lateral de XP acumulada (responsabilidad del plugin JEI de WereWorld, no de Unlimited API).

## [3.1.0] - 2026-12-21

### Manzana Dorada Encantada (Crafteo de Manzana de Notch)
- **Nuevo ítem `energy_imbued_apple` ([ModItems.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModItems.java), [ModCreativeModeTabs.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModCreativeModeTabs.java), [ItemTooltipHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/ItemTooltipHandler.java))**:
  - Registrada **Manzana Imbuida en Energía** (rareza `EPIC`, brillo de encantamiento, textura propia `textures/item/energy_imbued_apple.png` y tooltip con receta/uso).
  - **Receta de crafteo** (`energy_imbued_apple.json`): `8` **Infusiones de Magia Dorada** (`wereworld:enchanted_golden_magic_infusion`) rodeando `1` **Manzana Dorada** normal (`minecraft:golden_apple`).
  - **Recetas de cocción/fundición**: al pasarla por cualquier horno (`smelting`, `smoking`, `blasting`, `campfire_cooking`, además de **Horno de Pan** y **Fundidora** automáticamente) produce `1` **Manzana Dorada Encantada** (`minecraft:enchanted_golden_apple`) con `5.0 XP`.
  - Añadidas traducciones en `en_us.json` y los 7 archivos `es_*.json`.

### Limpieza Pre-Lanzamiento, Separación de Tooltips y Notas Técnicas
- **Deduplicación de tooltips (`ItemTooltipEvent`)**:
  - [ItemTooltipHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/ItemTooltipHandler.java) conserva las descripciones de efectos/mecánicas de pociones, bebidas, elixires, nuevos materiales y comidas RPG, más el origen de crafteo únicamente para ítems no cubiertos por [LycanthropeHudOverlay.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/LycanthropeHudOverlay.java).
  - Eliminadas líneas duplicadas de origen para `mead_bottle`, `pure_liquor_bottle`, `distilled_spirit_bottle`, `antiseptic_alcohol`, `werewolf_blood_vial`, `satiating_bread` y la rama genérica de levaduras (`yeast_hint`), manteniendo intactos los tooltips detallados `tooltip.wereworld.acquire.*` (incluyendo los 4 específicos de levadura).
- **Código muerto eliminado (notas técnicas)**:
  - [RpgClientHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/RpgClientHandler.java): eliminada la antigua interfaz acoplada a `InventoryScreen` vanilla (`activeInvMode`, `statsCategoryTab`, `isStatsWindowOpen()`, `INV_UI_TEX`, `onScreenMousePre`, `onScreenRenderPost`, `renderStatsOverlay`, `renderRpgMenuSection`, `drawMenuCard`, `formatStatBonus`, `drawStatRow`, `drawSkillLine`), el listener vacío `onRenderGui` y el método no usado `findLookedAtEntity`. Se conservan intactos los hooks activos de `SmithingScreen` (recetas de Heridas Profundas) y `CreativeModeInventoryScreen` (botón al editor `CreativeStatsScreen`).
  - [LycanthropeHudOverlay.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/LycanthropeHudOverlay.java): eliminados `leftPosField`/`topPosField`, `lastPreyScanTick`/`cachedPreyCount`, `getHunterBannerBounds`, `renderHunterSenseBanner`, `renderSaturationHud` y `onScreenRenderPost` (sustituidos por `WereWorldHudOverlays` y `WereWorldInventoryScreen`). Se conservan `onRenderGui` (viñeta de visión feral y marco de hotbar) y `onItemTooltip`.
  - Eliminado `InventoryScreenMixin.java` y su entrada `"client.InventoryScreenMixin"` en [wereworld.mixins.json](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/wereworld.mixins.json) (reemplazado por `WereWorldInventoryScreen` vía `VisualUiHandler.registerScreenReplacement`).
  - Eliminados overrides redundantes (`super.extractBackground(...)`) en [CreativeStatsScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/CreativeStatsScreen.java), [ExplorationJournalScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/ExplorationJournalScreen.java) y [WereWorldCodexScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/WereWorldCodexScreen.java).
- **Texturas legacy eliminadas** (`src/main/resources/assets/wereworld/textures/gui/`):
  - `rpg_hud.png`, `inventory_rpg_ui.png` y `container/{bread_oven,extraction_table,fermentation_barrel,food_processing_table,foundry}.png` (todas sustituidas por renderizado procedural con Unlimited API). Se conservan `lycanthrope_screen.png` y `sprites/mob_effect/*.png`.
- **Compatibilidad conservada**:
  - `Config.java` mantiene sin cambios sus claves legacy (`HUD_STATS_*`, `*_ANCHOR`/`*_OFFSET_*`, `HUNTER_BANNER_*`, `WEREWOLF_SPAWN_*`, `ALPHA_WEREWOLF_SPAWN_WEIGHT`, `RETROGEN_VERSION`) para preservar compatibilidad con archivos `wereworld-common.toml` existentes.
  - Todas las claves de idioma de `en_us.json` y los 7 archivos `es_*.json` se mantienen intactas y validadas.

### Luna Roja Renovada (Textura Carmesí Variada y Escala 5x en el Cielo)
- **Reemplazo celestial durante el evento ([SkyRendererMixin.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/mixin/client/SkyRendererMixin.java), [wereworld.mixins.json](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/wereworld.mixins.json))**:
  - Durante `ClientRedMoonData.isRedMoonActive`, reemplaza la luna vanilla en `SkyRenderer.renderMoon` (sin importar la fase lunar) por `wereworld:textures/environment/red_moon.png` usando `RenderPipelines.END_SKY` (`BlendFunction.TRANSLUCENT`) para conservar los tonos rojos oscuros, burdeos, carmesí y escarlata sin lavado aditivo.
  - Precargada la textura y el `GpuBuffer` en `SkyRenderer.<init>` (fuera de cualquier `RenderPass`) para corregir el crash `IllegalStateException: Close the existing render pass before performing additional commands` en RenderPearl.
  - Escalada a **`5x`** el tamaño visible del disco lunar vanilla (`WEREWORLD_RED_MOON_SCALE = 36.0F` sobre disco de `71.9%` → `51.8` unidades a distancia `100.0F`), manteniéndose visible incluso con lluvia (`alpha >= 0.35F`).
- **Nueva textura `red_moon.png` (`128x128`)**:
  - Regenerada con mares lunares orgánicos en tonos vino/burdeos profundos, mesetas rojo sangre/carmín, relieves escarlata/bermellón, cráteres sutiles con rayos de eyección y corona carmesí difuminada sin bordes duros.

### Barriles: Tolvas para Agua/Botellas e Indicador de Agua Cargada
- **Inserción superior y lateral en barriles ([BeverageBarrelBlockEntity.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/block/entity/BeverageBarrelBlockEntity.java), [FermentationBarrelBlockEntity.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/block/entity/FermentationBarrelBlockEntity.java))**:
  - Corregido `SLOTS_UP` en ambos barriles: añadido `SLOT_WATER` en **Barril de Fermentación** y `SLOT_WATER` + `SLOT_BOTTLE` en **Barril de Bebidas** (también en `SLOTS_SIDE`) para que tolvas superiores y laterales inserten cubos de agua, botellas de agua y botellas de cristal vacías.
  - Añadido soporte completo para **Botellas de Agua** (`Potions.WATER`, `+1/3` por botella) y **Cubos de Agua** (`3/3 = 1000 mB`) en el **Barril de Bebidas** (`waterLevel` `0..3`, retrocompatible con `HasWater`), incluyendo extracción inferior de `Items.GLASS_BOTTLE` y `Items.BUCKET`, validación de `mayPlace` y `quickMoveStack` en [BeverageBarrelMenu.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/menu/BeverageBarrelMenu.java) y [FermentationBarrelMenu.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/menu/FermentationBarrelMenu.java).
  - Protegido el consumo de envases de agua en ambos barriles para operar solo con envases individuales (`count == 1`).
- **Indicador de agua cargada en interfaz ([BeverageBarrelScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/BeverageBarrelScreen.java), [FermentationBarrelScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/FermentationBarrelScreen.java))**:
  - Añadido medidor dedicado con barra cian inclinada mostrando cargas y volumen (`Agua: X/3 (YmB)`) en ambos barriles, además de un mini tanque vertical junto al slot de agua en el Barril de Fermentación (corrigiendo la baja visibilidad del texto azul anterior).
  - Añadida clave `gui.wereworld.barrel.water_tank` en `en_us.json` y los 7 archivos `es_*.json`.

### Fundidora, Poción de Suerte Mejorada, Pan Saciante, Nuevos Minerales Encantados y Tooltips
- **Corrección de cubeta de lava en la Fundidora ([FoundryBlockEntity.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/block/entity/FoundryBlockEntity.java), [FoundryMenu.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/menu/FoundryMenu.java))**:
  - Retirado `Items.LAVA_BUCKET` de `getFuelBurnDuration` y añadido `isSolidFuel(ItemStack)` para impedir que la cubeta de lava entre en el slot de combustible sólido (`0`), tanto por tolva (`canPlaceItem`) como de forma manual/Shift-clic.
  - Restringido `FLUID_IN_SLOT` (`1`) a cubetas de lava y enrutado prioritario de Shift-clic directo hacia el tanque de fluido.
- **Poción de Suerte Mejorada y acumulación inteligente ([ModPotions.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModPotions.java), [ExtractionTableBlockEntity.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/block/entity/ExtractionTableBlockEntity.java), [LuckPotionHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/effect/LuckPotionHandler.java))**:
  - Nueva receta en **Mesa de Extracción**: *Infusión Azucarada* + *Pan Dulce cocinado* (`sweet_bread_roll`) → **`enhanced_luck`** (`+3` Suerte, amplificador `2`, **`8:00`**).
  - Modificadores: *Redstone* → **`long_enhanced_luck`** (`+3` Suerte, **`16:00`**); *Polvo de piedra brillante* (**solo sobre la versión estándar**) → **`strong_enhanced_luck`** (`+6` Suerte, amplificador `5`, **`6:00`**). Compatible con tolvas, Splash y Lingering.
  - Acumulación en `LuckPotionHandler`: mismo nivel suma duración hasta un máximo de **`30:00`** (`36000` ticks); un nivel mayor reemplaza por completo nivel y duración (sin conservar `hiddenEffect` inferior); un nivel menor no degrada el activo.
- **Bollo de Pan Saciante Crudo (`raw_satiating_bread_roll`)**:
  - La receta en mesa de crafteo ahora produce **`wereworld:raw_satiating_bread_roll`**, que se cocina en **Horno de Pan (`x2`)**, *Horno*, *Ahumador* y *Fogata* para obtener `wereworld:satiating_bread`.
- **Cobre Encantado (`enchanted_copper`) y Oro Concentrado / Infusión de Magia Dorada (`concentrated_gold`, `enchanted_golden_magic_infusion`)**:
  - **Cobre Encantado**: encantado en la Mesa de Encantamientos usando `1` **Bloque de Cobre** (`-10 XP`); aporta **`+10%` Suerte** (`gearPctLuck`) al engarzarse, con su bloque de almacenamiento `3x3` (`enchanted_copper_block`).
  - **Oro Concentrado**: nueva aleación en **Fundidora** (`8` Bloques de Oro + `64` Manzanas Doradas + `64` Zanahorias Doradas → `1` `concentrated_gold`, permitidas también por tolva); al encantarse (`-10 XP`) produce **`enchanted_golden_magic_infusion`** (**`+1%` Robo de Vida**, `gearFlatLifesteal`) y su bloque `3x3`.
  - Añadidas texturas, modelos, blockstates, loot tables, recetas `3x3`, tag `mineable/pickaxe`, pestaña creativa e integración completa en JEI (`Foundry`, `Bread Oven`, `Extraction Table`, `World Infusion` y pociones extra).
- **Tooltips dinámicos de pociones, bebidas y objetos clave ([ItemTooltipHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/ItemTooltipHandler.java))**:
  - Nuevo manejador cliente (`ItemTooltipEvent`) que muestra efectos, duraciones, reglas de acumulación y estación/receta de crafteo en todas las pociones, licores, elixires, viales, nuevos materiales y panes/comidas RPG del mod.
  - Traducciones añadidas en `en_us.json` y los 7 archivos `es_*.json`.

### Compatibilidad Total con Tolvas y Panel de Recolección de XP (Unlimited API)
- **Compatibilidad direccional (`WorldlyContainer` + `Capabilities.Item.BLOCK`) en las 8 estaciones ([ModCapabilities.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModCapabilities.java), [FoundryBlock.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/block/FoundryBlock.java))**:
  - Implementados `WorldlyContainer` (`getSlotsForFace`, `canPlaceItemThroughFace`, `canTakeItemThroughFace`) y `canPlaceItem` respetando las reglas de cada `*Menu` en: `FoundryBlockEntity`, `BreadOvenBlockEntity`, `ExtractionTableBlockEntity`, `FoodProcessingTableBlockEntity`, `FermentationBarrelBlockEntity`, `BeverageBarrelBlockEntity`, `CookingPotBlockEntity` y `LargeGlassJarBlockEntity`.
  - Arriba (`UP`) acepta solo ingredientes principales; los lados (`NORTH/SOUTH/EAST/WEST`) aceptan combustible/azufre, agua y recipientes; abajo (`DOWN`) extrae únicamente salidas y envases vacíos retornables (`BUCKET`, `GLASS_BOTTLE`).
  - Ambas mitades (`LEFT` y `RIGHT`) de la **Fundidora** (`2x1`) ahora exponen el `WorldlyContainerWrapper` maestro para tolvas y tuberías de mods.
- **XP acumulada e interruptor de recolección sin retirar ítems ([ContainerXpHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/block/ContainerXpHandler.java), [ContainerXpClientHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/ContainerXpClientHandler.java), [SyncContainerXpPayload.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/network/SyncContainerXpPayload.java), [CollectContainerXpPayload.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/network/CollectContainerXpPayload.java))**:
  - Añadido panel lateral sobre **Unlimited API / `GothicUiHelper`** en **Hornos vanilla** (*Horno*, *Alto Horno*, *Ahumador*), **Tolvas**, **Fundidora** y **Horno de Pan** con indicador en vivo de XP acumulada, barra inclinada y botón **`Recolectar XP`**.
  - En tolvas, resuelve automáticamente la fuente de cocción arriba (atravesando hasta `6` tolvas apiladas) para recolectar la XP del horno/fundidora sin extraer los ítems cocinados.
  - Añadido almacenamiento/entrega persistente de XP en `BreadOvenBlockEntity` (`StoredExperience`), accesores mixin (`AbstractFurnaceAccessor`, `AbstractFurnaceMenuAccessor`, `HopperMenuAccessor`) y claves `gui.wereworld.xp_panel_title`, `gui.wereworld.xp_no_source`, `gui.wereworld.collect_xp` y `message.wereworld.xp_collected` en `en_us.json` y los 7 archivos `es_*.json`.

### Corrección Crítica de Reinicio de Licantropía en Dungeons
- **Protección idempotente en transformación ([LycanthropyManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/lycanthropy/LycanthropyManager.java))**:
  - `executeTransformation(ServerPlayer)` ahora comprueba si el jugador ya es licántropo (`isLycanthrope`); si lo es, limpia cualquier infección o transformación pendiente residual y recalcula atributos **sin** reiniciar `wereworld_karma`, `wereworld_control_level`, `wereworld_wild_level`, `wereworld_evolution_points` ni `wereworld_kill_count`, ni cegar/teletransportar al jugador.
  - En transformaciones iniciales, los valores por defecto solo se escriben si la clave no existe previamente.
- **Inmunidad a reinfección de licántropos existentes ([LycanthropyInfectionHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/effect/LycanthropyInfectionHandler.java), [LycanthropyInfectionEffect.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/effect/LycanthropyInfectionEffect.java), [WerewolfEntity.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/entity/WerewolfEntity.java))**:
  - Añadido `onEffectApplicable` (`MobEffectEvent.Applicable`) para bloquear `LYCANTHROPY_INFECTION` en jugadores que ya son licántropos (impidiendo reinfecciones por efectos aleatorios, pociones o terceros).
  - En `onPlayerTick` y `onPlayerDeath`, los licántropos existentes ya no disparan `executeTransformation` ni sufren la penalización de durabilidad por muerte de la infección; cualquier residuo de `LYCANTHROPY_INFECTION` o `wereworld_pending_transformation` se purga automáticamente.
  - Unificada la comprobación `!LycanthropyManager.isLycanthrope(player)` en `LycanthropyInfectionEffect` y `WerewolfEntity.doHurtTarget`.
- **Filtro de efectos aleatorios en el Foso de los Caídos ([PitOfTheFallenManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/dungeon/PitOfTheFallenManager.java))**:
  - La Pasiva `10` (efecto aleatorio cada `30`s) ahora excluye `LYCANTHROPY_INFECTION` y los efectos estructurales/definitivos (`OKAMI_NO_KAMI`, `FORTRESS`, `LYCANTHROPIC_MAGIC`, `APEX_PREDATOR`, `ARCANE_OVERFLOW`) para evitar aplicar la infección o alterar progresión RPG desde la ruleta de la dungeon.

## [3.0.0] - 2026-12-13

### Corrección de Solapamiento en Códice y Pasivas Exclusivas de Portal Lunar
- **Eliminación de solapamientos de etiquetas en el Códice ([CodexCanvasRenderer.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/CodexCanvasRenderer.java), [WereWorldCodexScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/WereWorldCodexScreen.java), [CodexData.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/CodexData.java))**:
  - Blindado `drawStatBarRow` con autoescalado dinámico (`0.74F → 0.56F`), separación mínima (`6px`) y truncamiento limpio (`…`) para impedir cualquier colisión entre etiquetas y valores.
  - Apiladas las barras de `ITEM_ROW_AND_BARS` y `KARMA_BALANCE` a ancho completo en `WereWorldCodexScreen` (con variante compacta cuando hay 3 barras como en *Sets Accesorios I/II*).
- **Pasivas de facción en Profundidades Lunares no acumulativas + interruptor ON/OFF ([LunarPortalManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/worldgen/LunarPortalManager.java), [CorruptionManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/worldgen/CorruptionManager.java), [LycanthropyManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/lycanthropy/LycanthropyManager.java), [KarmaHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/lycanthropy/KarmaHandler.java))**:
  - Sustituida la acumulación de flags independientes por una única pasiva exclusiva (`wereworld_lunar_portal_passive`) acorde a la facción con la que se abre el portal, con migración automática de partidas antiguas y limpieza de banderas previas.
  - Añadido estado activable/desactivable (`wereworld_lunar_passive_enabled`), sincronización en `SyncCorruptionPayload` / `ClientCorruptionData`, subcomando `/wereworld faction passive [on|off|toggle]` y botones reales `Activar / Desactivar` en [FactionScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/FactionScreen.java) y [AbilitiesScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/AbilitiesScreen.java).
  - Añadidas 13 claves `gui.wereworld.lunar_passive.*` y `message.wereworld.lunar_passive_*` en `en_us.json` y los 7 archivos `es_*.json`.

### Corrección de Receta de Herrería (`infernal_predator_blade`) y Bestiario 3D / Wiki v3.0.0 con Unlimited API
- **Mesa de Herrería para Espada Infernal ([infernal_predator_blade.json](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/data/wereworld/recipe/infernal_predator_blade.json))**:
  - Convertida la receta de `minecraft:crafting_shapeless` a `minecraft:smithing_transform` (`wereworld:lupine_greatsword` + `wereworld:wolfite_upgrade_template` / `wereworld:wolfite_upgrade_smithing_template` + `wereworld:cerberus_heart` → `wereworld:infernal_predator_blade`), reflejándose automáticamente en la categoría de Mesa de Herrería de JEI.
- **Nuevo Bestiario 3D y Wiki Oficial sobre Unlimited API ([WereWorldCodexScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/WereWorldCodexScreen.java), [CodexCanvasRenderer.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/CodexCanvasRenderer.java), [CodexData.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/CodexData.java), [GuideBookScreenOpener.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/GuideBookScreenOpener.java))**:
  - **Renders 3D en vivo**: vitrina octogonal con pedestal pulsante y rotación interactiva para las **10 entidades** del mod (`Licántropo Común`, `Alfa`, `Druida`, `Cazador`, `Cazador Arquero`, `Líder Cazador`, `Licántropo Verdadero`, `Okchan`, `Nyxar` y `Cerbero`), con autoescalado según altura de hitbox.
  - **Canvas complejos con `UiShapes` / `PolygonRenderState` / `UiAnimator`**: gráfico de radar pentagonal animado de 5 ejes (`HP/ATQ/DEF/VEL/PEL`), anillos radiales segmentados (incluyendo rueda de 6 etapas de Corrupción), balanza dual de *Karma Exclusivo x2*, medidores inclinados en paralelogramo, etiquetas biseladas y flujo visual de Mesa de Herrería e ítems.
  - **Contenido bilingüe completo v3.0.0 (`es_*` / `en_us`)**: actualizadas las 4 pestañas (`Bestiario`, `Habilidades`, `Recetario` y `Mundo y Wiki`) cubriendo Progresión 0–100, Agilidad, Karma x2, `[X]`/`[G]`, Árbol RPG, 6 Sets de Accesorios, Heridas Profundas, Reroll Híbrido, Estaciones/JEI `249/249`, 3 Facciones, Dimensión Lunar, Corrupción (6 etapas), Nutrición 50/50, Luna Roja y Foso. Redirigido `GuideBookScreenOpener.openGuideBook()` al nuevo Códice 3D.
  - Actualizadas las claves `gui.wereworld.codex_title` y `gui.wereworld.codex.tab_wiki` en `en_us.json` y los 7 archivos `es_*.json`.

### Integración Total con Just Enough Items (JEI 31.25.0.136 / MC 26.3)
- **Dependencia opcional aislada ([gradle.properties](file:///E:/Mods%20neoforge/WereWorld/gradle.properties), [build.gradle](file:///E:/Mods%20neoforge/WereWorld/build.gradle), [neoforge.mods.toml](file:///E:/Mods%20neoforge/WereWorld/src/main/templates/META-INF/neoforge.mods.toml))**:
  - Configurado `mezz.jei:jei-26.3-*` (`31.25.0.136`) desde BlameJared Maven como `compileOnly` (APIs), `localRuntime` (pruebas) y `type="optional"` (`ordering="AFTER"`) en `neoforge.mods.toml`.
- **Plugin completo, 9 categorías personalizadas y cobertura 100% ([WereWorldJeiPlugin.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/integration/jei/WereWorldJeiPlugin.java), [WereWorldJeiRecipes.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/integration/jei/WereWorldJeiRecipes.java), [DeepWoundsSmithingExtension.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/integration/jei/DeepWoundsSmithingExtension.java))**:
  - **9 categorías JEI**: *Fundidora* (aleaciones Acero/Galena, refinado de Azufre, bloques crudos, bono 1–3x en minerales brutos y combustibles), *Mesa de Extracción* (vial de sangre, pociones base, Prisa Minera e Infusión Azucarada, modificadores Glowstone/Redstone/Pólvora/Aliento de Dragón), *Procesado de Alimentos*, *Frasco de Cristal Grande* (levadura salvaje con todos los alimentos válidos), *Barril de Fermentación* (Oxigenación, Fermentación ciclos 1 y 2, Sobrecalentamiento → Biomasa Quemada), *Barril de Bebidas* (Hidromiel y Licor Puro), *Horno de Pan* (producción x2), *Olla de Cocción* (arroz sobre fogata encendida con extras opcionales) e *Infusión de Mundo y Minerales* (10 minerales encantados, Botella de XP con *Magia Espiritual* y condensación fría de Alcohol Antiséptico).
  - **Extensiones vanilla**: Herrería dinámica para `DeepWoundsSmithingRecipe` (*Heridas Profundas* con Cactus) y reparación en Yunque del *Colmillo Primordial* con *Vial de Sangre de Licántropo*.
  - **Catalizadores, áreas clicables, transferencia de recetas e ingredientes extra**: Registrados los 8 bloques estación, áreas clicables en las 8 GUIs, transferencia de recetas para los 7 menús con slots contiguos y variantes de pociones (`SUGAR_INFUSION`, `MINING_HASTE`, `SPLASH_POTION`, `LINGERING_POTION`).
  - **Páginas informativas (`addIngredientInfo`) y traducciones**: Añadidas fichas de obtención para todos los ítems no crafteables (menas, flora, madera Pino Oscuro, drops de mobs/jefes, Armadura de Plata Bendita, armas clavadas, Portal Lunar, huevos generadores) y 48 claves `jei.wereworld.*` en `en_us.json` y los 7 archivos `es_*.json`.
  - **Auditoría de cobertura**: `249 / 249` ítems y bloques registrados cubiertos (`0` sin receta o ficha en JEI).

### Correcciones de Modelos 3D, Navegación RPG, Karma x2 y Ventanas Modernas
- **Visión Nocturna continua para Licántropo/Alfa ([SpecialGearHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/event/SpecialGearHandler.java), [LycanthropyManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/lycanthropy/LycanthropyManager.java))**:
  - La purificación de plata ya no elimina `MobEffects.NIGHT_VISION` mientras el jugador está transformado, y `LycanthropyManager` renueva el efecto antes de bajar de `260` ticks para evitar el parpadeo vanilla.
- **Renderizado corregido en pantallas sobre `UnlimitedScreen` ([ExplorationJournalScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/ExplorationJournalScreen.java), [ProgressionScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/ProgressionScreen.java), [AbilitiesScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/AbilitiesScreen.java))**:
  - Movido el renderizado de contenido de `extractBackground` a `extractRenderState` (tras `super.extractRenderState`) para que textos, barras, tarjetas y estadísticas se dibujen nítidos sobre los paneles de Unlimited.
- **Karma exclusivo x2 y ventanas divididas ([DominationHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/lycanthropy/DominationHandler.java), [LycanthropyManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/lycanthropy/LycanthropyManager.java), [KarmaScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/KarmaScreen.java), [DominationScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/DominationScreen.java))**:
  - Con **Karma positivo**, solo se activan los beneficios de **Control** y se **duplican (`x2`)**. Con **Karma negativo**, solo se activan los de **Salvaje** y se **duplican (`x2`)**. Con Karma `0`, ambas ramas operan en `x1`.
  - Creadas ventanas dedicadas sin solapamiento para Karma (`KarmaScreen`) y Dominación (`DominationScreen`), con accesos desde `LycanthropeScreen`.
- **Habilidades de Alfa con costo real ([AlphaStatsScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/AlphaStatsScreen.java), [LycanthropeMenu.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/menu/LycanthropeMenu.java))**:
  - Nueva ventana amplia `AlphaStatsScreen` con barras alineadas sin invadir el texto ni el marco. Mejorar cada punto Alfa ahora cuesta `1` Punto de Evolución o `1` *Corazón de Cerbero*.
- **Árbol de Habilidades RPG modernizado ([RpgSkillTreeScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/RpgSkillTreeScreen.java))**:
  - Ventana ampliada (`340x244`) con requisitos completos, nombres exactos de cada ítem/bloque y conteo en tiempo real (`tengo / necesito`) para todas las pasivas definitivas.
- **Auditoría e Integración Total con Unlimited API (v3.0.0)**:
  - **Capa UI `UnlimitedScreen` ([WereWorldScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/WereWorldScreen.java), [WereWorldCodexScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/WereWorldCodexScreen.java), [AbilitiesScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/AbilitiesScreen.java), [FactionScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/FactionScreen.java))**: eliminado doble renderizado de paneles en `extractBackground`, migrado `WereWorldCodexScreen` a `extractRenderState` para evitar oclusión, y ampliados `AbilitiesScreen` (`352px`) y `FactionScreen` (`368px`) para eliminar recortes de texto y botones.
  - **Motor Unificado `UnlimitedBridge` / `EntityStatsHandler` y Karma Exclusivo `x2` ([UnlimitedBridge.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/integration/UnlimitedBridge.java), [RpgCombatHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgCombatHandler.java), [DominationHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/lycanthropy/DominationHandler.java), [LycanthropyManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/lycanthropy/LycanthropyManager.java))**: unificado el Robo de Vida (`STAT_LIFESTEAL`) post-mitigación en `RpgCombatHandler.handlePostDamageRule` (conservando `storedExcessHeal` para *Ōkami no kami*), eliminada la doble aplicación de `wildLevel >= 51` y `wildLevel >= 15` en `DominationHandler`, extendida la exclusividad y multiplicador `x2` de Karma a todos los beneficios de Control/Salvaje (`Regen`, `Curación`, `Carrera Brutal`, `Caída`, `Comida`, `Suerte`), e invocado `RpgStatsManager.recalculateAndApply` desde `LycanthropyManager.applyAttributes`.
  - **Integridad de Puntos de Evolución, Karma y GUI ([KarmaHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/lycanthropy/KarmaHandler.java), [ModCommands.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/command/ModCommands.java), [OkchanEntity.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/entity/OkchanEntity.java), [CorruptionManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/worldgen/CorruptionManager.java), [LycanthropeScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/LycanthropeScreen.java), [WereWorldInventoryScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/WereWorldInventoryScreen.java))**: corregida la sobrescritura de `wereworld_evolution_points` (`kills / 100` → incremento al cumplir `kills % 100 == 0`), centralizados los cambios de Karma mediante `LycanthropyManager.setKarma(...)`, añadida verificación de *Corazón de Cerbero* en los botones `+` de `LycanthropeScreen`, y alineados `extraAtk`/`extraHp` en `WereWorldInventoryScreen` con el multiplicador `x2`.
- **Modelos 3D de Armas Clavadas en el Suelo ([lodged_greatsword.json](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/models/block/lodged_greatsword.json), [lodged_greatsword_infernal.json](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/models/block/lodged_greatsword_infernal.json), [lodged_cursed_axe.json](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/models/block/lodged_cursed_axe.json))**:
  - Copiadas las texturas `lupine_greatsword.png`, `infernal_predator_blade.png` y `cursed_warrior_axe.png` a `textures/block/` y actualizados los JSON para usar el atlas `wereworld:block/...`, corrigiendo el rechazo de atlas (`minecraft:textures/atlas/blocks.png`) que mostraba cubos morado/negro.
- **Navegación e Interacción del Inventario RPG y Visor Licántropo ([WereWorldInventoryScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/WereWorldInventoryScreen.java))**:
  - Reemplazadas las áreas manuales de `mouseClicked` por widgets `Button` reales (invisibles sobre las tarjetas góticas y sincronizados con `refreshTabButtons()`) para todas las sub-pestañas (`Vida`, `Ataq.`, `Def.`, `Sets`, `Hab.`, `Best.`), botones de acción internos y las 11 tarjetas de *Centro RPG*.
  - Ajustada la escala y desplazamiento vertical positivo (`dollScale` y `dollYOffset`) del visor de entidad para formas *Licántropo*, *Alfa* y *Bestia Arcana*, evitando que el modelo quede desplazado hacia arriba.
  - Corregido el recorte interno de UV en las caras laterales (`+0.30` px hacia el interior del píxel opaco) en `lodged_greatsword.json`, `lodged_greatsword_infernal.json` y `lodged_cursed_axe.json` para eliminar los puntos negros de borde.
- **Retrato 3D en Medallón del HUD ([WereWorldHudOverlays.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/WereWorldHudOverlays.java))**:
  - Añadido el renderizado recortado (`32x32`) de la cabeza/hombros del jugador dentro del medallón octogonal izquierdo del HUD de vitales (`VitalsOverlay`), transformando las coordenadas locales de `HudLayoutHandler` al espacio real de pantalla (`g.pose()`) y aislando con matriz identidad para que el retrato y su `scissor` sigan fielmente al medallón aunque se mueva o escale el HUD.
- **Nuevas Interfaces de Subida de Nivel y Habilidades ([ProgressionScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/ProgressionScreen.java), [AbilitiesScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/AbilitiesScreen.java), [LycanthropeScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/LycanthropeScreen.java))**:
  - Creada la pantalla dedicada **Subida de Nivel y Puntos RPG** (`ProgressionScreen`) con barras de Progresión y Entrenamiento de Agilidad, y botones **`+1`**, **`+5`** y **`+10`** por categoría (`Ataque`, `Defensa`, `Vida`).
  - Creada la pantalla dedicada **Habilidades Licántropas y de Agilidad** (`AbilitiesScreen`) con tarjetas individuales para *Evasión de Explosiones*, *Impulso en Pared*, *Combo Mazo 3D*, *Tormenta de Colmillos* `[X]`, *Esencia Corrupta* `[G]` y medidor de Corrupción.
  - Despejada la pestaña `Progreso` en `LycanthropeScreen`, agregando botones **`+1`**, **`+5`** y **`+10`** y accesos directos a `Subida de Nivel` y `Habilidades`.

### Sistema Profundo de Facciones, Reputación y Consecuencias
- **Afiliación, Reputación (`0..1000`) y Rangos (`I..III`) ([FactionType.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/faction/FactionType.java), [FactionManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/faction/FactionManager.java), [SyncFactionPayload.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/network/SyncFactionPayload.java))**:
  - **Orden de los Cazadores (`HUNTERS`)**: Neutralidad y defensa en aldeas de cazadores, `+15%` daño a licántropos/jefes, `+12%` daño infligido, `+10%` resistencia, `+12%` heridas profundas, bonos extra con armas de plata y pasiva *Marca del Verdugo* (aplica *Veneno de Plata* y *Resplandor*). Transformarse en licántropo provoca **traición y expulsión**; la Nación de los Lobos y los Salvajes se vuelven hostiles.
  - **Manada Salvaje (`WILD_WEREWOLVES`)**: Pacto de manada (los Licántropos Salvajes dejan de atacarte), `+18%` ataque, `+8` robo de vida y `+18%` daño crítico transformado, más *Frenesí de Sangre* (cura `15%` PV por baja). Cazadores y Licántropos Verdaderos son hostiles.
  - **La Nación de los Lobos (`TRUE_WEREWOLVES`)**: Ciudadanía lunar con **50% de descuento** en comerciantes (`2` esmeraldas en lugar de `4`), `+18%` vida máxima, `+14%` defensa, `+10%` resistencia, `-30%` daño recibido de armas de plata (*Control Lunar*) y en Rango `III` *Despertar del Alfa Verdadero*. Caer por debajo de `-20` de Karma o aliarse con Cazadores provoca expulsión y hostilidad de los guardias.
- **Interfaz de Facciones y Comandos ([FactionScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/FactionScreen.java), [RpgClientHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/RpgClientHandler.java), [ModCommands.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/command/ModCommands.java))**:
  - Nueva pantalla **Facciones** en estilo Gótico Plateado accesible desde *Menú RPG* del inventario (con reputación de las 3 facciones y botón **Invocar Aliados**) y subcomandos `/wereworld faction <status|join|leave|summon|addrep>`.
- **Misiones Secundarias de Facción y Emboscada Forzada ([FactionQuestManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/faction/FactionQuestManager.java), [HunterAmbushScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/HunterAmbushScreen.java), [DifficultyScalingHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/difficulty/DifficultyScalingHandler.java))**:
  - **Cazadores**: Misiones secundarias de asalto a Aldeas de Lobos, caza de Alfas y No Muertos (incluyendo *Wither*) y fabricación/entrega de armamento y pociones.
  - **Licántropos Verdaderos**: Misión de entrega de recursos (Alimentos, Minerales y Drops) con **interacción forzada de Emboscada de Cazadores** al alejarse 50+ bloques:
    - *Entregar a Cazadores*: `x2` reputación Cazador, `-x2` reputación Lobo, aparición `2.5x` de licántropos salvajes, `-75%` de drops en mobs neutrales/pacíficos (incluso con dificultad dinámica) y anulación de *Saqueo* por `20000` ticks.
    - *Rechazar y llevar a los Lobos*: oleadas cada `5000` ticks (durante `20000` ticks) de Cazadores que arrojan *Veneno de Plata* máx. y atacan solo hasta `25%` PV antes de retirarse y despawnear en `<= 500` ticks (`-3x` reputación si el jugador o su mascota los elimina).
- **Invocación de Aliados Especiales (`>= 2.5x` Reputación sobre las demás facciones) ([FactionManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/faction/FactionManager.java), [HunterEntity.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/entity/HunterEntity.java), [DruidWerewolfEntity.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/entity/DruidWerewolfEntity.java))**:
  - **Cazadores**: Invoca 4 Cazadores (2 con espada y 2 con arco) mientras no haya ninguno activo; desaparecen si el jugador elimina a un cazador.
  - **Licántropos Verdaderos**: Invoca un **Licántropo Druida** aliado (`+50%` PV del jugador) que permanece mientras no se ayude a Cazadores o Salvajes, otorgando `+50%` de Defensa como daño por golpe, inmunidad a efectos negativos (trasladados al Druida), `+0.1%` robo de vida cada `10` de Ataque, `-20%` daño recibido final y `+80%` de Perforación como daño crítico.
- **Guarida de Licántropos Salvajes, Neutralidad y Bono Nocturno ([WereWorldStructureGenerator.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/worldgen/WereWorldStructureGenerator.java), [WerewolfEntity.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/entity/WerewolfEntity.java))**:
  - Nueva estructura `wild_den` estilo templo de la jungla con piedra musgosa, camas de paja y fogatas (`/wereworld locate wild_den`).
  - Subida automática de reputación con Salvajes al afectar a Cazadores o Lobos Verdaderos; si es la reputación más alta, los Licántropos Salvajes se vuelven neutrales y otorgan **+8% a todas las stats durante la noche**.
- **Tooltips Dinámicos de Encantamientos del Mod ([EnchantmentTooltipHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/EnchantmentTooltipHandler.java))**:
  - Todo objeto con encantamientos de WereWorld muestra en su tooltip la descripción exacta de sus efectos escalada según el nivel aplicado.

### Rework Completo de Equipamiento Especial (Builds RPG 2/4/6 Piezas) y Bloques de Almacenamiento
- **Rediseño de los 6 Sets de Accesorios RPG ([RpgAccessoryItem.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/item/RpgAccessoryItem.java), [RpgGearManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgGearManager.java), [RpgStatsProfile.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgStatsProfile.java), [RpgStatsManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgStatsManager.java), [RpgCombatHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgCombatHandler.java), [DiamondReachHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/DiamondReachHandler.java), [DifficultyScalingHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/difficulty/DifficultyScalingHandler.java))**:
  - **Hierro (*Golpe Blindado*)**: `+12` Defensa única por pieza; con `2/4/6` piezas otorga `+20%/+45%/+70%` Defensa adicional, reduce el Ataque a `0` y los golpes usan Defensa como valor ofensivo.
  - **Oro (*7 de la Suerte*)**: `+3` Suerte por pieza; con `2/4/6` piezas aumenta `+15%/+38%/+60%` drops de minerales y mobs (incluidos jefes) y suma `+3%` por cada `2` de Suerte sobre `30`, fijando la probabilidad de crítico en `0%`.
  - **Diamante (*Dureza Diamantina*)**: `+8` Ataque por pieza; con `2/4/6` piezas otorga `+50%` Perforación y `+2%` por cada `4` de Ataque sobre `80`. Al alcanzar `>= 100%` de Perforación, cada `0.5%` adicional da `+0.5` de rango de ataque directo y permite golpes múltiples sin apuntar exactamente al hitbox.
  - **Netherite (*Vitalidad Inagotable*)**: `+15` Vida Máxima por pieza; con `2/4/6` piezas fija el Ataque en `0`, reduce `80%` la Perforación máxima, escala los ataques con `30%` de la Vida Máxima (sumando `50%` de la vida restante previa en críticos) e ignora el `100%` de las defensas del objetivo.
  - **Wolfita (*Licantropía Desatada*)**: `+50%` Daño Crítico por pieza; con `2/4/6` piezas otorga `+20%` Daño Crítico por cada 2 piezas, fija Defensa en `0`, da `100%` prob. de crítico a todas las entidades contra el usuario, aumenta la Defensa Crítica `+30%` por cada `100%` de Daño Crítico sobre `300%` y otorga `5%` del daño infligido como Absorción si supera `400%` de Daño Crítico.
  - **Wolfita Verdadera (*Unidad Perfecta*)**: Único set comodín que conserva `+10` en Atq, Def y Vida por pieza; con `2/4/6` piezas aumenta `+8%/+14%/+25%` todas las estadísticas sin superar el `300%` de su valor original y garantizando que ninguna estadística caiga por debajo de su valor actual.
- **Bloques de Almacenamiento de Minerales Encantados y Recetas de Plata ([ModBlocks.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModBlocks.java), [ModCreativeModeTabs.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModCreativeModeTabs.java))**:
  - Añadidos bloques de almacenamiento `3x3` (y descompactado a `9` unidades) para todos los minerales encantados (`enchanted_iron_block`, `enchanted_gold_block`, `enchanted_steel_block`, `enchanted_diamond_block`, `enchanted_emerald_block`, `enchanted_wolfite_block`, `enchanted_true_wolfite_block`, `enchanted_lead_block`, `enchanted_netherite_block` y el ajuste de `enchanted_silver_block`).
  - Actualizado el crafteo de `silver_bow.json` para utilizar `wereworld:silver_block` normal en lugar de bloque de plata encantada.
- **Correcciones de Combate, Resistencia Crítica, HUD y Nueva Pestaña de Sets ([RpgCombatHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgCombatHandler.java), [RpgPlayerHudOverlay.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/RpgPlayerHudOverlay.java), [HudLayoutScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/HudLayoutScreen.java), [RpgClientHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/RpgClientHandler.java), [Config.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/Config.java))**:
  - Corregido el bloqueo vanilla al atacar con Ataque RPG en `0` para **Golpe Blindado (Hierro)** y **Vitalidad Inagotable (Netherite)** mediante un puente temporal en `AttackEntityEvent` que conserva los ataques escalando con Defensa / `30%` Vida Máxima mientras mantiene Ataque = `0` en la UI.
  - **Wolfita (*Licantropía Desatada*) y Resistencia Crítica**: las entidades se etiquetan con `100%` prob. de crítico una única vez al generarse si un jugador cercano lleva el set de Wolfita; añadida la estadística **Resistencia Crítica** (reduce únicamente el daño de golpes críticos recibidos, nunca golpes normales, tanto en jugadores como entidades).
  - **Indicador de Absorción en HUD y Atributo `MAX_ABSORPTION` ([RpgStatsManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgStatsManager.java), [RpgCombatHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgCombatHandler.java))**: añadido badge gótico dorado visible sobre el marco principal cuando el jugador posee Absorción, y habilitado dinámicamente `Attributes.MAX_ABSORPTION` para que la Absorción del `5%` del daño con el set de Wolfita (`>400%` Daño Crítico) no sea recortada a `0` por el motor vanilla; además, la absorción otorgada por equipamiento queda limitada a un máximo de `60.0` (`300%` de la vida máxima inicial vanilla de `20` puntos).
- **Corrección de Animación de Baile en Cinemática de Alfa ([WerewolfEntity.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/entity/WerewolfEntity.java), [AlphaCinematicManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/lycanthropy/AlphaCinematicManager.java))**: activado `triggerDance(PHASE1_TICKS)` y `stopDancing()` sobre los 5 licántropos de la cinemática de evolución a Alfa, y enlazado el controlador `movement` de GeckoLib 5 con `SyncDancePayload.isEntityDancingClient(...)` y el sprint sin IA para la huida posterior.
- **Línea de Comandos `/wereworld animations` ([ModCommands.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/command/ModCommands.java), [VisualAnimationManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/command/VisualAnimationManager.java), [NyxarBossEntity.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/entity/NyxarBossEntity.java), [CerberusBossEntity.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/entity/CerberusBossEntity.java), [WereWorldClient.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/WereWorldClient.java))**: añadido el subcomando `/wereworld animations` (`list`, `stop`, `play <id>` y `<id>` directo con autocompletado) para reproducir vistas previas **estrictamente visuales** (sin abrir portales reales, sin alterar tiempo, corrupción, barras de jefe, atributos ni causar daño o consumir recursos): `alpha_transformation`, `lunar_portal_ritual`, `faction_portal`, `fang_storm`, `nyxar_roar`, `cerberus_roar`, `mace_slam`, `arcane_beast` y `werewolf_dance`, con sus traducciones en todos los archivos `lang/*.json`.
- **Migración Completa de Interfaces y HUD RPG Moderno a Unlimited API ([GothicUiHelper.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/GothicUiHelper.java), [WereWorldHudOverlays.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/WereWorldHudOverlays.java), [WereWorldScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/WereWorldScreen.java), [HudLayoutScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/HudLayoutScreen.java), [RpgPlayerHudOverlay.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/RpgPlayerHudOverlay.java), [LycanthropeHudOverlay.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/LycanthropeHudOverlay.java), [RpgClientHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/RpgClientHandler.java))**:
  - **Núcleo Vectorial en Unlimited (`UiShapes`, `UiTheme`, `UiAnimator`, `UnlimitedPanel`)**: reescrito `GothicUiHelper` usando geometría vectorial biselada, paralelogramos inclinados, arcos radiales y remaches romboidales animados sin texturas estáticas pesadas.
  - **Nuevo HUD RPG Modular & Brújula (`HudLayoutHandler` + `VisualUiHandler`)**: migrados los overlays a `IConfigurableHudOverlay` arrastrables y escalables en tiempo real desde el `HudLayoutEditorScreen` de Unlimited (`hud_compass` con Brújula RPG de `360°`, marcador a la Mazmorra de Nyxar, fase lunar/Luna Roja y coordenadas/corrupción; `hud_vitals` con medallón octogonal, anillo radial de XP, medidores en paralelogramo y estela de daño animada; `hud_pinned_stats`, `hud_combat_status`, `hud_durability`, `hud_feral_sense` con sonar giratorio, `hud_target_plate` y `hud_alerts`).
  - **Ventanas y Contenedores Migrados**: migradas las `13` pantallas `Screen` a `UnlimitedScreen` (`WereWorldScreen` + `ChamferedRpgPanel`) y los `12` contenedores `AbstractContainerScreen` a `UnlimitedContainerScreen` (`LycanthropeScreen`, `RpgGearScreen`, `RpgSkillTreeScreen`, `CookingPotScreen`, `BeverageBarrelScreen`, `LargeGlassJarScreen`, `HuntingBagScreen`, `BreadOvenScreen`, `ExtractionTableScreen`, `FermentationBarrelScreen`, `FoodProcessingScreen`, `FoundryScreen`).
  - **Nuevo Inventario RPG Amplio y Marcos Exactos ([WereWorldInventoryScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/WereWorldInventoryScreen.java), [BreadOvenScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/BreadOvenScreen.java), [FermentationBarrelScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/FermentationBarrelScreen.java))**: reemplazada la interfaz vanilla de `176x166` mediante `VisualUiHandler.registerScreenReplacement` + `VisualUiHandler.setSlotPosition` por una ventana RPG de `352x214` con vitrina de personaje persistente a la izquierda, fabricación `2x2` + accesos rápidos (*Equipo*, *Skills*, *Códice*), inventario/hotbar reorganizados y pestañas integradas (*Inventario*, *Stats RPG*, *Menú RPG*); además, ajustados los marcos vectoriales de *Horno de pan* (`x+25, y+15, 206x211`) y *Barril de fermentación* (`x+20, y+15, 217x211`) para empatar al píxel con sus texturas.
  - **Validación y Alineación Integral de Mesas y Slots ([GothicUiHelper.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/GothicUiHelper.java), [FoodProcessingScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/FoodProcessingScreen.java), [BreadOvenScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/BreadOvenScreen.java), [FermentationBarrelScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/FermentationBarrelScreen.java), [ExtractionTableScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/ExtractionTableScreen.java), [FoundryScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/FoundryScreen.java), [CookingPotScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/CookingPotScreen.java), [BeverageBarrelScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/BeverageBarrelScreen.java), [LargeGlassJarScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/LargeGlassJarScreen.java), [HuntingBagScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/HuntingBagScreen.java), [RpgGearScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/RpgGearScreen.java), [RpgSkillTreeScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/RpgSkillTreeScreen.java))**: migrados todos los fondos de mesas de trabajo al sistema vectorial de Unlimited (`ChamferedRpgPanel` + `drawSlantedMeter`), añadido `GothicUiHelper.drawMenuSlots` leyendo coordenadas exactas desde `AbstractContainerMenu.slots` (`slot.x - 1, slot.y - 1`) para garantizar alineación `1:1` en todas las ranuras, e implementado `drawRpgContainerLabels` con títulos claros legibles y autoescalado horizontal para títulos largos como *"Mesa de procesamiento de alimentos"*.
  - **Recreación 3D en Blockbench MCP (`bbmodel`) y Renderizado Unlimited API (`ModernItemHandler`) ([WereWorldModernModels.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/model/WereWorldModernModels.java), [WereWorldClient.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/WereWorldClient.java), [silver_bow.json](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/items/silver_bow.json), [ascended_hunter_bow.json](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/items/ascended_hunter_bow.json))**:
    - **Mesas de trabajo libres de Z-fighting e iluminación 3D isométrica**: corregidas las colisiones de planos y cubos superpuestos en los `.bbmodel` de las `8` estaciones y sus `19` variantes (`fermentation_barrel`, `beverage_barrel`/`_working`, `food_processing_table`, `bread_oven`/`_on`, `foundry_left`/`foundry_right` y `_lit`, `cooking_pot`, `extraction_table`, `large_glass_jar`), preservando al `100%` sus texturas pintadas originales con relieve `3D` limpio, iluminación direccional activa y orientación frontal `[30°, 225°]` en inventario.
    - **Armas únicas y arcos con flechas plasmando sus texturas PNG originales en relieve 3D**: reconstruidos y validados los `19` modelos `.bbmodel` (`*_3d.json`) extruyendo directamente cada textura pixel-art (`textures/item/*.png`) en relieve biselado multi-capa sin bloques genéricos deformes ni solapamientos, con capas emisivas selectivas sobre runas, magma y cristales (`infernal_predator_blade`, `cursed_warrior_axe`, `harvester_scythe`, `druid_staff`, `primordial_wolf_fang`, `ascended_hunter_bow`); restaurado además el despacho `using_item` + `use_duration` hacia `unlimited:modern_item` para las `4` etapas 3D de `silver_bow` y `ascended_hunter_bow` con flechas y cuerda tensada visibles.
    - **Garras Blindadas (`*_armored_claws`) en ambas manos y empuñadura sobre nudillos**: modelado cada tier con brazalete envolvente + `3` hojas curvas paralelas proyectadas en la dirección natural del puño/antebrazo (`-Z_hand`), y añadido renderizado dual automático en la mano opuesta vacía tanto en tercera persona (formas humana, licántropa y Alfa en `RenderPlayerEvent.Pre`) como en primera persona (`RenderHandEvent`).
  - **Navegación Interactiva en Secciones del Inventario RPG y Persistencia Exacta de Vida ([WereWorldInventoryScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/WereWorldInventoryScreen.java), [WereWorldCodexScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/WereWorldCodexScreen.java), [ExplorationJournalScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/ExplorationJournalScreen.java), [RpgStatsManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgStatsManager.java), [RpgStatsProfile.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgStatsProfile.java))**:
    - Actualizados los modelos de armas clavadas al suelo ([lodged_greatsword.json](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/models/block/lodged_greatsword.json), [lodged_greatsword_infernal.json](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/models/block/lodged_greatsword_infernal.json), [lodged_cursed_axe.json](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/models/block/lodged_cursed_axe.json)) con sus nuevas geometrías `3D` con relieve multi-capa y texturas originales.
    - Añadidos botones de navegación e interacción directa dentro de cada sub-sección de *Stats RPG* (`Progreso / Pts` y `Fijar en HUD` en *Vida/Ataque/Defensa*; acceso directo a *Equipo*, *Árbol de Habilidades* y *Forma / Menú Bestia* en *Sets/Hab./Best.*) y acceso directo a *Licantropía y Progresión* en *Menú RPG*, manteniendo la pantalla padre al volver desde *Códice* y *Diario de Exploración*.
    - Corregido el reinicio de vida al cerrar y reabrir el mundo cuando `Vida Máxima > 20`: ahora `RPG_MAX_HEALTH_ID` se aplica de forma persistente y `RpgStatsProfile.lastSavedHealth` guarda y restaura exactamente la vida restante del jugador tras recargar sus atributos RPG.
  - **Refinamiento Gótico Oscuro de Licántropos en HUD e Inventario ([GothicUiHelper.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/GothicUiHelper.java), [WereWorldHudOverlays.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/WereWorldHudOverlays.java), [WereWorldInventoryScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/WereWorldInventoryScreen.java), [HudLayoutScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/HudLayoutScreen.java), [Config.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/Config.java))**: reajustada la paleta vectorial de Unlimited API desde tonos azul/cian hacia **obsidiana nocturna, hierro/plata lunar envejecida, carmesí sangre y ámbar lupino**, corregida la colisión de texto entre `Prog.` y `Agi` en nivel `100+` y añadido autoescalado dinámico del visor `3D` del inventario según la forma activa (Humano, Licántropo, Alfa y Bestia Arcana) para evitar recortes en la cabeza.
  - **Balance y Entrega de XP en la Fundidora ([FoundryBlockEntity.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/block/entity/FoundryBlockEntity.java), [FoundryMenu.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/menu/FoundryMenu.java), [FoundryBlock.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/block/FoundryBlock.java))**:
    - Igualada la eficiencia del combustible líquido de lava al horno vanilla (`1,000 mB = 20,000 ticks`, consumiendo bloques de `10 mB -> 200 ticks` sin desperdiciar milicubetas restantes).
    - Implementada acumulación persistente (`StoredExperience` en NBT) y entrega de orbes de experiencia al retirar resultados de `OUTPUT_1_SLOT` / `OUTPUT_2_SLOT` (tanto clic manual como Shift+clic) y al destruir la estructura, cubriendo recetas vanilla de fundición y aleaciones/minerales propios (*Acero*, *Galena*, *Azufre*, *Plata*, *Plomo* y bloques de mineral bruto).
  - **Unidad Perfecta (Wolfita Verdadera)**: corregido el tope del `+300%` de escalado de estadísticas considerando la suma total de pasivas, niveles de progresión y árbol de habilidades, reflejando el aumento exacto en `(+plano|+%)` sin caer por debajo del valor previo.
  - **Brillo de Rango en Diamante (`Dureza Diamantina`)**: al señalar una entidad, todas las entidades que serán alcanzadas en el área de golpe reciben efecto *Glowing* en tiempo real.
  - **Pestaña *Sets* en Stats RPG y Panel Configurable de 3 Stats en el HUD**: nueva pestaña `Sets` en el menú de Stats con desglose de piezas/bonos/escalados activos, y nuevo módulo arrastrable en el HUD (`Editor HUD`) donde el jugador elige libremente 3 estadísticas RPG para monitorearlas en pantalla.
  - **Parche de Duplicación de Bloques por Suerte (*Mano Benévola* y *7 de la Suerte*) ([EnchantmentEffectsHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/enchantment/EnchantmentEffectsHandler.java), [DifficultyScalingHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/difficulty/DifficultyScalingHandler.java))**: restringida la bonificación de drops de bloques estrictamente a minerales elegibles (`#c:ores` y sufijos/prefijos `_ore` sin *Toque de Seda* ni drops iguales al propio bloque colocado) y excluidos los drops de jugadores en muerte, evitando que bloques regulares o menas colocables se dupliquen infinitamente.
  - **Corrección de Atributos de Minado y Drops de Barriles y Estaciones ([ModBlocks.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModBlocks.java), [axe.json](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/data/minecraft/tags/block/mineable/axe.json), [pickaxe.json](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/data/minecraft/tags/block/mineable/pickaxe.json))**: eliminada la restricción `.requiresCorrectToolForDrops()` de `BEVERAGE_BARREL` y `FOOD_PROCESSING_TABLE` para impedir que se destruyan sin soltar su ítem al minarlos, añadidos `fermentation_barrel`, `beverage_barrel` y `food_processing_table` a `#minecraft:mineable/axe`, y añadidos `bread_oven`, `cooking_pot` y los `10` bloques de minerales encantados (`enchanted_*_block`) a `#minecraft:mineable/pickaxe`.
  - **Durabilidad en Equipamientos Especiales y Reglas de Encantamiento ([RpgAccessoryItem.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/item/RpgAccessoryItem.java), [RpgGearManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgGearManager.java), [EnchantmentEffectsHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/enchantment/EnchantmentEffectsHandler.java), [ModItems.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModItems.java))**: añadida durabilidad propia por tier (`240..1450`) y desgaste progresivo en combate y minería con set de Oro para sostener el ciclo de farmeo; bloqueados explícitamente `Unbreaking` y `Mending` (en mesa de encantamientos, reroll garantizado, tags y yunque) habilitando en su lugar encantamientos propios del mod (`Aguante`, `Mano Benévola` y `Venganza`) directamente sobre los accesorios equipados.
  - **Nueva Habilidad Activable *Esencia Corrupta* (`1:6` estilo Sandevistan) ([CorruptEssenceManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/lycanthropy/CorruptEssenceManager.java), [CorruptEssenceClientHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/CorruptEssenceClientHandler.java), [WereWorldClient.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/WereWorldClient.java))**: activable mediante tecla `[G]` (`key.wereworld.corrupt_essence`) o `/wereworld corrupt_essence` al ser Licántropo con `>=70%` de Corrupción y `>30` de Agilidad; desacelera las entidades/eventos locales a `1/6` de ticks reales en un radio de `64` bloques (reduciendo la carga de CPU del entorno), consume `1` punto por segundo en orden estricto **Saturación → Hambre → Vida** y prohíbe ingerir alimentos mientras permanezca activa.
  - **Restauración Íntegra de Traducciones 3.0.0 y Ajuste de Solapamientos UI ([RpgClientHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/RpgClientHandler.java), [en_us.json](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/lang/en_us.json))**: restauradas todas las claves de traducción faltantes de la versión `3.0.0` (`920` claves verificadas en los `8` idiomas: `blessed_silver_*`, `enchanted_*_block`, `lunar_portal`, facciones, emboscadas, portales, etapas/pensamientos de corrupción, tooltips de sets/encantamientos y `stat.wereworld.crit_resistance`); ajustado además el ajuste de línea del encabezado de Corrupción y el autoescalado de texto en los botones de *Menú RPG* para evitar solapamientos.
  - **Integración de Unlimited API (`1.0.0`) y Base para Blockbench MCP ([build.gradle](file:///E:/Mods%20neoforge/WereWorld/build.gradle), [gradle.properties](file:///E:/Mods%20neoforge/WereWorld/gradle.properties), [neoforge.mods.toml](file:///E:/Mods%20neoforge/WereWorld/src/main/templates/META-INF/neoforge.mods.toml), [UnlimitedBridge.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/integration/UnlimitedBridge.java), [RpgCombatHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgCombatHandler.java))**: actualizada la dependencia base a NeoForge `26.3.0.118` e integrada `com.unlimited:unlimited:1.0.0` desde el repositorio local `../Unlimited/repo`; delegados a Unlimited API el desbloqueo global de límites de atributos (`EnginePolicy` + `AttributeLimitHandler`, eliminando el mixin duplicado `RangedAttributeMixin` en [wereworld.mixins.json](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/wereworld.mixins.json)) y el soporte nativo de ataques con `Ataque Base = 0` (`Golpe Blindado` y `Vitalidad Inagotable`, eliminando el modificador transitorio temporal de `RpgCombatHandler`). Configurados además los servidores MCP de `MightyWolf117/blockbench-mcp-plugin` (`blockbench` HTTP y `bbmodel` stdio) en el IDE.
  - **Migración del Motor de Estadísticas y Combate RPG a Unlimited API ([UnlimitedBridge.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/integration/UnlimitedBridge.java), [RpgStatsManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgStatsManager.java), [RpgCombatHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgCombatHandler.java))**: migrado el recálculo completo de [RpgStatsManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgStatsManager.java) hacia `EntityStatsHandler` y `EntityStatSheet` con `4` reglas priorizadas (`base_sources`, `external_hooks`, `derived_sets_and_unity`, `publish_sheet`), aislamiento de snapshots base (`BASE_HP_SNAPSHOT`, `BASE_DEF_SNAPSHOT`, `BASE_ATK_SNAPSHOT`) y sanitización de límites/NaN mediante `VanillaSanitizer`; canalizados los cálculos de [RpgCombatHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgCombatHandler.java) (críticos, builds especiales, perforación/resistencia, absorción segura de Wolfita vía `EntityStatsHandler.setAbsorptionSafe` y desgaste post-daño) a través del pipeline de `CombatEngineHandler`, manteniendo *Ōkami no kami* y *Fortaleza* tras las evasiones/defensas tempranas.
- **Nueva Dimensión `wereworld:lunar_depths` — Identidad Completa, Portales y Sistema de Corrupción ([ModDimensions.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/worldgen/ModDimensions.java), [LunarPortalManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/worldgen/LunarPortalManager.java), [CorruptionManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/worldgen/CorruptionManager.java), [CorruptionClientHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/CorruptionClientHandler.java), [LunarPortalBlock.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/block/LunarPortalBlock.java))**:
  - **Corrección Animación de Baile ([werewolf.animation.json](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/geckolib/animations/entity/werewolf.animation.json))**: corregido el signo de rotación en X de `right_arm`/`left_arm` para que los brazos se eleven hacia adelante en lugar de apuntar hacia atrás.
  - **Bioma e Identidad de Dimensión**: dimensión abierta sin techo (`min_y: -64`, `height: 384`) basada en **Bosque de Pino Oscuro** (`wereworld:lunar_dark_pine_trees` y `wereworld:lunar_dark_pine_giant_trees` con troncos/hojas de pino oscuro, helechos, podzol y follaje frío de taiga oscura) con vegetación densa de *Wolfsbane* (`lunar_wolfsbane_patch`), aparición aumentada de licántropos, Alfas (`weight: 70`, `1-3`) y Jefes Licántropos (`NyxarBossEntity`), y santuario único permanente en `(0, 0)` con diseño de templo musgoso, cristales de amatista y pilares de cimentación (corregida la reentrancia en `ChunkEvent.Load` que duplicaba dos santuarios uno sobre otro).
  - **Faros Lunares de Luz Roja ([LunarBeaconAndBossManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/worldgen/LunarBeaconAndBossManager.java))**: faros aleatorios con base `3x3` y cristal teñido de rojo que proyectan un haz carmesí hacia el cielo, otorgan los `6` efectos del faro vanilla (`Velocidad II`, `Prisa Minera II`, `Resistencia II`, `Salto II`, `Fuerza II` y `Regeneración I`) a los licántropos salvajes en `50` bloques, explotan como Creeper eléctrico (`potencia 6.0F`) soltando `450` XP al ser minados y se regeneran tras un mínimo de `25,000` ticks.
  - **Portales Carmesí y Bloqueo Pasivo (`ModBlocks.LUNAR_PORTAL`)**:
    - *Puerta de Aldea (único uso ida/vuelta)*: accesible desde Facciones (`/wereworld faction portal` o botón en `FactionScreen`), posicionando a las entidades de la aldea en fila de escolta con IA congelada hasta entrar y bloqueando el paso pasivo de mobs que no sean acompañantes.
    - *Portal Propio del Jugador*: marco estilo End de bloques de Wolfita Verdadera rodeados de *Wolfsbane* al arrojar una Estrella del Wither dentro de cualquier casilla del hueco `3x3` (soporta vegetación reemplazable y flores en el borde exterior o esquinas); activa un ritual de `8`s con `5` licántropos bailando (`triggerDance`), rayos continuos y onda expansiva final (`99%` PV restante en `20` bloques) abriendo el portal rojo carmesí.
  - **Mecánicas por Facción y Armadura de Plata Bendita ([ModItems.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModItems.java), [ModArmorMaterials.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/item/ModArmorMaterials.java))**:
    - *Cazadores*: exige no usar forma licántropa, entrega la **Armadura de Plata Bendita** (`-80%` avance de corrupción) y acompaña con `4` Cazadores aleatorios que se corrompen a los `3` minutos haciendo `2.5x` daño.
    - *Licántropos Verdaderos*: **Control Mágico** (`-40%` avance de corrupción; `+20%` por cada cambio de forma).
    - *Licántropos Salvajes*: **Bestia Liberada** (`100%` resistencia sacrificando Karma; escalado `10:1` negativo y bloqueo de karma positivo en la dimensión; `1.5x` avance si el karma llega a `0`).
  - **6 Etapas de Corrupción y Estado *Bestia Arcano***: ruidos fantasma (`1`), alucinaciones 3D sin alterar hitboxes (`2`), drenado `40%` hambre/saturación + FOV `-40%` + bordes oscuros + contorno rojo + pensamientos en chat (`3`), ataques aleatorios que hacen huir mascotas `5` min sin matarlas (`4`), bloqueo humano + postura 4 patas + QTE de transformación máx `30` pulsaciones / ventana `5`s (`5`), pérdida de control `15` bloques / rugido tras `10`s (`6`) y forma **Bestia Arcano** (modelo Nyxar, `10%` efectos de Nyxar, `10%` HP verdadero + `-5%` vida usable máxima por uso hasta morir y bajar a `99%`). Reducible únicamente con Alcohol Destilado/Antiséptico/Ardiente. Incluye nombre y descripción de cada etapa en el HUD, la pestaña `Bestia` del inventario (con tooltip completo de las 6 etapas) y `/wereworld corruption info`.
- **Optimización de Persistencia, Hibernación y Alucinaciones ([WerewolfEntity.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/entity/WerewolfEntity.java), [NyxarBossEntity.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/entity/NyxarBossEntity.java), [DruidWerewolfEntity.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/entity/DruidWerewolfEntity.java), [MobPerformanceManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/performance/MobPerformanceManager.java), [WerewolfPassiveHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/WerewolfPassiveHandler.java), [FactionManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/faction/FactionManager.java), [CorruptionClientHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/CorruptionClientHandler.java))**:
  - **Despawn natural de licántropos**: eliminada la persistencia por defecto en [WerewolfEntity.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/entity/WerewolfEntity.java) para que licántropos, Alfas y Druidas salvajes puedan despawnear al alejarse, conservando la persistencia únicamente en jefes (`NyxarBossEntity`, `CerberusBossEntity`), NPC especiales de aldea (`OkchanEntity`, `TrueWerewolfEntity`, `HunterEntity`), mobs de estructura, acompañantes y Druidas aliados invocados.
  - **Cero cálculos en mobs hibernados e interacciones optimizadas**: añadida comprobación `MobPerformanceManager.isHibernated(...)` en `WerewolfEntity.aiStep`, `DruidWerewolfEntity.aiStep`, `WerewolfPassiveHandler.onEntityTick`, `AvoidAlphaPlayerGoal` y `AvoidWolfsbaneGoal`; los modificadores nocturnos solo se aplican/retiran cuando cambia el ciclo día/noche, y la detección de *Wolfsbane* solo se ejecuta cuando hay jugadores a `<= 40` bloques con corte temprano en `[-6..6, -1..1, -6..6]`.
  - **Alucinaciones acotadas a inmediaciones (`<= 14` bloques, máx. `8` mobs) y modelos bakeados sin entidades ficticias**: `CorruptionClientHandler` precalcula cada `4` ticks únicamente los `8` mobs más cercanos en `onClientTick` (eliminando la búsqueda $O(N^2)$ en `RenderLivingEvent.Pre`) y sustituye la extracción/envío de entidades falsas (`disp.extractEntity`/`disp.submit`, que provocaba desaparición de modelos tras el cancelado y caída de FPS/asignaciones) por `collector.submitModel(...)` directo sobre modelos bakeados (`CreeperModel`, `SkeletonModel`, `ZombieModel`, `WerewolfModel`) con un pool preasignado de `8` estados reutilizables (cero asignaciones por fotograma).

## [2.3.0] - 2026-12-12

### Facciones, Nuevas Estructuras, Okchan y Mecánica de Wolfsbane
- **3 Facciones y Reglas de Karma ([FactionMissionHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/faction/FactionMissionHandler.java))**:
  - **Cazadores (`HunterEntity`, `HunterArcherEntity`, `HunterLeaderEntity`)**: Neutrales ante humanos con Karma positivo; extremadamente hostiles si el jugador está transformado. El *Líder Cazador* asigna misiones contra Licántropos Salvajes, Licántropos Verdaderos y Jefes (*Nyxar*/*Cerbero*).
  - **Licántropos Salvajes (`WerewolfEntity`, `AlphaWerewolfEntity`, `DruidWerewolfEntity`)**: Nuevos audios violentos de lobo salvaje ([ModSounds.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModSounds.java), [sounds.json](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/sounds.json)).
  - **Licántropos Verdaderos — La Nación de los Lobos (`TrueWerewolfEntity`, `OkchanEntity`)**: Comerciantes neutrales que intercambian recursos con Karma positivo, Guardias que defienden la aldea contra jugadores con Karma negativo o saqueadores, y el líder **Okchan, el Alfa Verdadero** (vestido con esmoquin con adornos de armadura, textura `okchan.png`), que comparte lore inicial y asigna misiones de cacería, combate y recolección.
- **2 Nuevas Estructuras ([WereWorldStructureGenerator.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/worldgen/WereWorldStructureGenerator.java))**:
  - **Pueblo de Cazadores (`45x45` octagonal)**: Murallas octagonales con bloques de plata, `4` torres de vigilancia con Arqueros Cazadores (`silver_bow`), plaza central con fuente y farolas nocturnas, Salón del Líder Cazador, Cuartel/Armería con camas dobles válidas y `2` parcelas irrigadas de cultivo de *Wolfsbane*.
  - **La Nación de los Lobos (`49x49` octagonal)**: Murallas altas (`6` bloques), `4` mansiones altas con techos a dos aguas adaptadas al hitbox de licántropo equipadas siempre con **camas dobles válidas (`FOOT`+`HEAD`)**, puestos de mercado, corral con animales, mecanismos de *Redstone* con sensores de luz solar invertidos (`INVERTED=true`) para encenderse de noche y *Santuario Lunar* central con Okchan, comerciantes y `6` guardias.
- **Cultivo de Wolfsbane con Polvo de Hueso ([WolfsbaneBlock.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/block/WolfsbaneBlock.java), [WolfsbaneBonemealHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/event/WolfsbaneBonemealHandler.java))**:
  - Aplicar polvo de hueso sobre *Wolfsbane* la propaga, y aplicarlo sobre césped o tierra en biomas verdes puede hacer brotar *Wolfsbane*.

### Mecánica de Saturación y Migración Progresiva a GeckoLib 5
- **Comer con Hambre Llena para Rellenar Saturación ([PlayerCanEatMixin.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/mixin/PlayerCanEatMixin.java), [wereworld.mixins.json](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/wereworld.mixins.json))**:
  - Permite consumir alimentos aunque la barra de hambre ya esté al máximo (`50/50`) mientras la saturación sea menor a `50.0` (`MAX_SATURATION`), sincronizado tanto en cliente como en servidor.
- **Integración de GeckoLib 5 (`com.geckolib:geckolib-neoforge-26.3:5.5.7`) y Mob #1: `WerewolfEntity`**:
  - Añadida la dependencia de GeckoLib 5 en [build.gradle](file:///E:/Mods%20neoforge/WereWorld/build.gradle) y [neoforge.mods.toml](file:///E:/Mods%20neoforge/WereWorld/src/main/templates/META-INF/neoforge.mods.toml).
  - Migrado [WerewolfEntity.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/entity/WerewolfEntity.java), [WerewolfRenderer.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/renderer/WerewolfRenderer.java) y [WerewolfGeoModel.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/model/WerewolfGeoModel.java) con geometría [werewolf.geo.json](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/geckolib/models/entity/werewolf.geo.json) (`21` huesos) y animaciones suaves [werewolf.animation.json](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/geckolib/animations/entity/werewolf.animation.json) (`idle`, `walk`, `sprint`, `attack`, `dance`, `eat`, `eat_one_hand`, `sleep`, `swim`), manteniendo variantes de bioma y textura festiva.
  - Migrado **Mob #2 (`AlphaWerewolfEntity`)**: [AlphaWerewolfRenderer.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/renderer/AlphaWerewolfRenderer.java) ahora usa `GeoEntityRenderer` con escala `1.5F` y textura `alpha_werewolf.png`.
  - Migrado **Mob #3 (`DruidWerewolfEntity`)**: [DruidWerewolfEntity.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/entity/DruidWerewolfEntity.java) y [DruidWerewolfRenderer.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/renderer/DruidWerewolfRenderer.java) usan `GeoEntityRenderer` con `BlockAndItemGeoLayer` para sostener el `druid_staff` en `right_hand`, variantes de bioma y animación de lanzamiento `animation.werewolf.cast`.
  - Migrado **Mob #4 (`HunterEntity`)**: [HunterEntity.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/entity/HunterEntity.java) y [HunterRenderer.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/renderer/HunterRenderer.java) migrados a GeckoLib 5 con [hunter.geo.json](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/geckolib/models/entity/hunter.geo.json) y [hunter.animation.json](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/geckolib/animations/entity/hunter.animation.json) (`idle`, `walk`, `attack`, `swim`), conservando renderizado de armadura (`ItemArmorGeoLayer`) y armas/poción en ambas manos (`BlockAndItemGeoLayer`).
  - Migrado **Mob #5 (`NyxarBossEntity`)**: [NyxarBossEntity.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/entity/NyxarBossEntity.java) y [NyxarBossRenderer.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/renderer/NyxarBossRenderer.java) migrados a GeckoLib 5 con escala colosal `1.85F` y animaciones exclusivas de jefe en [nyxar_boss.animation.json](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/geckolib/animations/entity/nyxar_boss.animation.json) (`idle`, `walk`, `sprint`, `attack` doble zarpazo brutal, `roar` al rugir o cambiar de fase, y `summon` al invocar súbditos). Añadida la traducción faltante `message.wereworld.nyxar_phase_1`.
  - Migrado **Mob #6 (`CerberusBossEntity`)**: [CerberusBossEntity.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/entity/CerberusBossEntity.java) y [CerberusRenderer.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/renderer/CerberusRenderer.java) migrados a GeckoLib 5 con [cerberus_boss.geo.json](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/geckolib/models/entity/cerberus_boss.geo.json) (`17` huesos), [cerberus_boss.animation.json](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/geckolib/animations/entity/cerberus_boss.animation.json) (`idle`, `walk`, `attack`, `roar` de 3 cabezas y `fireball`) y escala `1.45F`.

### Rediseño Visual RPG, Retrato de Inventario y QoL de Interfaz
- **Inventario RPG Gótico y Visor Circular ([InventoryScreenMixin.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/mixin/client/InventoryScreenMixin.java), [RpgClientHandler.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/RpgClientHandler.java))**:
  - Reemplazado el fondo gris vanilla de `InventoryScreen` mediante `InventoryScreenMixin` por el lienzo Gótico Plateado con pedestal oscuro, `46` slots oscuros biselados en las coordenadas exactas de `InventoryMenu` y etiqueta de crafteo en plateado claro.
  - Sustituidos los `11` botones flotantes superiores por **3 pestañas limpias** sobre el inventario (`Inventario`, `Stats RPG`, `Menú RPG`). Al abrir `Menú RPG`, todas las utilidades del mod se muestran organizadas en **3 secciones** (*Personaje y Combate*, *Mundo y Progreso*, *Sistema e Interfaz*) dentro del propio panel `176x166`.
  - Corregido el desplazamiento vertical (`offsetY`: `+0.82F` humano, `+1.15F` licántropo, `+1.25F` alfa) y añadido `enableScissor`/`disableScissor` en el marco circular (`76x76`) para enfocar **cabeza y hombros** en lugar de los pies.
  - Añadida vista integrada de estadísticas RPG (`176x166`) dentro del inventario con `5` pestañas de categoría (*Vida*, *Ataq.*, *Def.*, *Habil.*, *Bestia*), trasladando la antigua ventana flotante de licantropía a la pestaña *Bestia* para liberar la esquina superior izquierda.
- **Unificación al Estilo Gótico Plateado y Eliminación de Solapamientos ([GothicUiHelper.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/GothicUiHelper.java), [LycanthropeHudOverlay.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/LycanthropeHudOverlay.java), [RpgPlayerHudOverlay.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/RpgPlayerHudOverlay.java))**:
  - Creado `GothicUiHelper` y unificadas **todas** las ventanas del mod (`AchievementsScreen`, `CreativeStatsScreen`, `ExplorationJournalScreen`, `FangStormFilterScreen`, `GuaranteedEnchantScreen`, `NutritionTableScreen`, `PitTimerScreen`, `PredatorVisionScreen`, `RpgGearScreen`, `RpgSkillTreeScreen`, `WereWorldCodexScreen`, `WorldDifficultyScreen`, `CookingPotScreen`, `BeverageBarrelScreen`, `LargeGlassJarScreen`, `HuntingBagScreen`, `EnchantRerollClientHandler` y marcos de `FoundryScreen`, `BreadOvenScreen`, `ExtractionTableScreen`, `FermentationBarrelScreen`, `FoodProcessingScreen`, `LycanthropeScreen`).
  - Reestilizados los *labels* de buffs de comida, chips de combate, alertas laterales, brújula de Nyxar, indicador de vida de objetivo, *Olfato Feral* y la insignia *Inventario Feral / Alfa* (reubicada debajo del retrato circular para no tapar botones).
  - Limitadas (`Math.clamp`) las etiquetas de buffs de comida, chips de combate y alertas laterales en `RpgPlayerHudOverlay` para evitar recortes en los bordes de la pantalla.
- **HUD Media Luna Personalizable, Reroll Híbrido y Motor de Stats ([HudLayoutScreen.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/gui/HudLayoutScreen.java), [EnchantRerollManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/enchantment/EnchantRerollManager.java), [RpgStatsManager.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/rpg/RpgStatsManager.java))**:
  - Editor visual *drag-and-drop* in-game (`HudLayoutScreen`) con selector de color de barras (`HP`, `MP`, `Resistencia`), escalado, acceso desde *Config Mod* y módulo movible/activable para **Olfato Feral** (`HUNTER_BANNER_X/Y`, modo `CUSTOM`).
  - Mesa de Encantamientos con *Reroll* híbrido (`XP` para mejorar niveles, `Minerales` para variar encantamientos mostrados) y barra de **Garantizado** (`100` XP / `1000` mineral) desplazada a la izquierda para no tapar tooltips.
  - Desbloqueo del límite `1024` de atributos (`RangedAttributeMixin`), aislamiento de vida base en `RpgStatsManager`, corrección de lectura de buffs de comida (`FoodStatBuffManager`) y misiones secundarias en el Foso (`PitQuestManager`).

## [2.2.0] - 2026-12-06

### Cinemática de Primera Evolución a Licántropo Alfa
- **Cinemática Especial (`AlphaCinematicManager`, `AlphaCinematicPayload`, `AlphaCinematicClientHandler`)**:
  - Al evolucionar a Licántropo Alfa por primera vez desde [LycanthropeMenu.java](file:///E:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/menu/LycanthropeMenu.java), el jugador se vuelve invulnerable, guarda el tiempo del mundo en ticks y cambia temporalmente a noche (`13000` ticks).
  - La cámara pasa a 3.ª persona alejada `20` bloques, caen rayos visuales periódicos y el jugador entra en forma licántropa básica cubierto por partículas prominentes y rayos de luz (`beaconBeam`) durante `8` segundos (`160` ticks) mientras `5` licántropos sin IA alrededor ejecutan la animación de `/dance`.
  - Al finalizar los `8` segundos, el jugador adopta el hitbox y modelo de **Alfa**, los `5` licántropos huyen corriendo hasta `50` bloques de distancia antes de desaparecer y se restaura la hora del día original.
- **Miedo a Jugadores Alfa y Modelo Único de Alfa con Gabardina**:
  - **IA de Miedo (`WerewolfEntity.AvoidAlphaPlayerGoal`)**: Los licántropos normales huyen y evitan atacar a los jugadores transformados en Alfa cuando hay menos de `3` licántropos normales cerca y no están acompañados por un `AlphaWerewolfEntity` salvaje.
  - **Modelo Único del Alfa del Jugador (`ModModelLayers.PLAYER_ALPHA_WEREWOLF`, `WerewolfModel.createPlayerAlphaBodyLayer`, `alpha_player_werewolf.png`)**: Cuerpo y torso más robustos, hombros ligeramente más anchos (`10.5F`) y gabardina 3D cubriendo espalda, costados, cuello alto y hombros manteniendo los brazos descubiertos.
- **Cinemáticas Especiales de Jefes (`NyxarBossEntity`, `CerberusBossEntity`, `BossRoarEffectPayload`)**:
  - **Nyxar**: Rugido periódico y en transiciones de fase que hace temblar toda la interfaz del jugador (`RpgPlayerHudOverlay`) y fuerza a cualquier licántropo transformado a volver a su forma humana.
  - **Cerbero**: Rugido triple donde cada una de sus `3` cabezas ruge y lanza una llamarada de fuego en abanico, limpia la poción de *Resistencia al Fuego* y aplica `ModMobEffects.HEAT_VULNERABILITY` (`-25%` resistencia y `x2` daño recibido de todas las fuentes de calor, con icono `18x18` `heat_vulnerability.png`).
- **Balance de Cerbero, Armor Trims y Heridas Profundas**:
  - **Balance de Cerbero (`CerberusBossEntity`, `DeepWoundsAndCerberusHandler`)**: Inmune a Espinas vanilla y Espinas Ígneas; límite máximo del `30%` de su vida máxima por golpe; al alcanzar el cap recupera el `50%` del daño recibido y acumula `+20%` de robo de vida sin límite.
  - **Plantillas de Decoración (`trimmable_armor.json`)**: Añadidas todas las armaduras restantes del mod (`werewolf_light_*`, `ice_phase0_*`, `infernal_guardian_*`, `lupine_samurai_*`) para aceptar plantillas de decoración vanilla.
  - **Heridas Profundas (`DeepWoundsSmithingRecipe`, `ModMobEffects.DEEP_WOUNDS`)**: Mejora en Mesa de Herrería usando `minecraft:cactus` con la plantilla estándar de Netherita o las plantillas de Wolfita; cada pieza reduce en `8%` (hasta `32%`) la curación final (robo de vida, regeneración, curación instantánea, etc.) de los enemigos que ataquen al portador.
  - **Nuevas Stats RPG y Buffs en Comidas (`RpgStatsProfile`, `RpgClientHandler`, `FoodStatBuffManager`)**: Añadidas **Daño Infligido (+%)** en *Attack Stats* y **Heridas Profundas (%)** en *Defense Stats*, integradas también en los buffs de comidas especiales, vanilla y de Farmer's Delight.
  - **Sincronización Completa de Idiomas en Español (`es_mx.json`, `es_ar.json`, `es_cl.json`, `es_ec.json`, `es_uy.json`, `es_ve.json`)**: Actualizado `es_mx.json` (que estaba desactualizado respecto a `es_es.json`) y las demás variantes regionales de español con el 100% de las claves de ítems, stats, efectos e interacciones.

### Optimización de Rendimiento en Servidor (Singleplayer / TPS)
- **Reducción de Escaneos de Licántropos (`WerewolfEntity`)**:
  - `AvoidWolfsbaneGoal.canUse()` reducido en factor `1:8` (de cada `10` ticks a cada `80` ticks).
  - `hasPlayingJukeboxNearby()` optimizado mediante `ACTIVE_JUKEBOXES` + `JukeboxTracker` (`RightClickBlock` y `NeighborNotifyEvent`), eliminando el escaneo `21x9x21` (`3,969` bloques) cuando no hay ningún tocadiscos activo.
- **Pasivas de Área Calculadas al Generarse (`WerewolfPassiveHandler`)**:
  - `PASSIVE_PACK` y `PASSIVE_FORCE_OF_NATURE` ahora calculan su porcentaje una sola vez en `EntityJoinLevelEvent` (persistiendo el porcentaje en `PersistentData` para recargas de chunk) y detienen su evaluación dinámica cada `40` ticks en `onEntityTick`.
- **Generación Diferida de Estructuras y Dungeons sin Escaneo Pasivo (`WereWorldStructureGenerator`, `PitOfTheFallenManager`, `CerberusBastionManager`)**:
  - `WereWorldStructureGenerator.onChunkLoad` encola cabañas y calabozos en `PENDING_STRUCTURES` para generarlos de forma diferida en `LevelTickEvent.Post` (1 estructura cada `10` ticks) en lugar de bloquear la carga del chunk.
  - `PitOfTheFallenManager.onServerTick` omite el escaneo por proximidad y partículas cuando el Foso no está activo (`!pit.runActive`), activándose únicamente al interactuar con el altar (`LODESTONE`).
  - `CerberusBastionManager.onServerTick` omite las consultas de entidades cuando no hay jugadores en el Nether o cerca del bastión (`<= 96` bloques).
- **Paridad de Traducciones (`es_es.json`, `es_mx.json`, `es_ar.json`, `es_cl.json`, `es_ec.json`, `es_uy.json`, `es_ve.json`)**: Añadida la clave faltante `message.wereworld.vengeance_unleashed`, logrando `747/747` claves sincronizadas con `en_us.json`.
- **Minerales Encantados en Mesa de Encantamientos (`EnchantmentMenuMixin`, `EnchantmentMenuFuelSlotMixin`, `wereworld.mixins.json`)**: Permitido usar cualquiera de los `10` minerales encantados propios del mod (`EnchantedMineralItem`) en el slot de combustible de la Mesa de Encantamientos en lugar de lapislázuli, aumentando en un `+20%` la probabilidad base de obtener encantamientos de `wereworld` en la tirada.
- **Ataque Único en Forma Licántropa — Tormenta de Colmillos (`FangStormManager`, `FangStormClientHandler`, `FangStormFilterScreen`, `KEY_FANG_STORM` [`X`])**:
  - Requiere forma licántropa activa, `>= 80%` de hambre y saturación (`40.0/50.0`) y armas pequeñas (cuchillos de cualquier mod, `primordial_wolf_fang`, azadas o guadañas; armas grandes muestran `"Demasiado Grande para maniobrar"`).
  - Congela la IA de los mobs en `20` bloques de radio y `±8` bloques de altura, los agrupa por tipo/etiqueta (`HOSTILE`, `VILLAGER`, `PET`, `NEUTRAL`, `PASSIVE`) y abre un filtro interactivo para elegir a quién atacar.
  - Ejecuta una cinemática con cámara a `90°` de la espalda elevada `~10` bloques mirando la cabeza del jugador mientras corre en círculo envuelto en partículas durante `10s` (o hasta eliminar los objetivos), atacando en área con escalado `300% -> 80%` del ataque de ambas manos, `40%` del daño crítico, sin *Saqueo* ni *Robo de Vida*, ignorando reducción de daño por pasivas, con desgaste `x1.3` de durabilidad y concentrando todo el botín y XP en el centro inicial.
  - Al finalizar regresa al centro con el botín, vacía hambre y saturación, revierte a forma humana, inhabilita la transformación `1` minuto y aplica *Debilidad*, *Fatiga Minera* y *Lentitud II* durante `30s`.
  - Duración mínima garantizada de `8` segundos (`160` ticks) para la cinemática de *Tormenta de colmillos*.
- **Sistema de Progresión (`0..100`), Puntos de Habilidad, Reinicio de Build y Agilidad (`ProgressionManager`, `AgilityManager`, `LycanthropeScreen`)**:
  - **Niveles de Progresión (`0..100`)**: Independientes de la XP vanilla; el nivel `1` requiere `1000` XP de progresión obtenida al eliminar mobs (hostiles dan más que neutrales/pacíficos) y al completar logros de cualquier mod (`~200` XP según rareza). Cada nivel aumenta un `+5%` las bonificaciones pasivas (excepto *Robo de Vida* y *Resistencia*) y otorga `3` Puntos de Habilidad.
  - **Puntos de Habilidad y Reinicio de Build**: Inversión de `+1%` por punto en las categorías generales de **Ataque**, **Defensa** o **Vida**, más botón **Reiniciar Build** (`50` niveles de XP vanilla iniciales, `+10` niveles adicionales por cada reinicio).
  - **Agilidad (`1+`)**: Gana XP de entrenamiento (`100` para el primer nivel) al sobrevivir caídas, explosiones, correr `1,000` bloques y saltar en carrera; reduce `0.1%` el daño de caídas y explosiones por punto y desbloquea en forma licántropa **Evasión de Explosiones (Nv.10)**, **Impulso de Pared (Nv.20)** y **Combo de Caída Cinemática con Mazo 3D (Nv.40)** con impacto garantizado en radio de `3` bloques.
  - **Atajos Rápidos en Modo Creativo (`CreativeProgressionBoostPayload`, `LycanthropeScreen`)**: Botones rápidos (`+1 Nv`, `+10 Nv`, `+5 Agi` e inversión rápida `+5%`) visibles únicamente en Modo Creativo para subir niveles, puntos y agilidad al instante.

### HUD RPG Moderno, Reroll Híbrido, Desbloqueo >1024 y Misiones del Foso
- **HUD RPG Moderno y Personalizable (`RpgPlayerHudOverlay`, `HudLayoutScreen`, `Config`)**: Tarjeta unit-frame estilo mundo abierto con Nivel de Progresión, barra de XP, forma actual, Agilidad, barras duales de Vida/Defensa/Hambre 50-50, escala global (`0.65x–1.50x`), anclajes independientes y pantalla de personalización desde el botón `HUD` del inventario.
- **Reroll Híbrido y Barra de Garantizado (`EnchantRerollManager`, `EnchantRerollClientHandler`, `GuaranteedEnchantScreen`)**:
  - **Reroll XP (`-1 Nv`)**: eleva el potencial de nivel de los encantamientos de la siguiente lista y suma a la barra de garantizado (`0/100`).
  - **Reroll Mineral (`-1` Lapislázuli o Mineral Encantado)**: maximiza la variedad respecto a las 3 pistas mostradas al jugador (`enchantClue`) y suma a la barra de mineral (`0/1000`).
  - **Encantamiento Garantizado**: al alcanzar `100` rerolls de XP o `1000` de mineral, permite elegir y aplicar directamente cualquier encantamiento de mesa (vanilla o de mods).
- **Límites >1024, Stats Base Aislados y Misiones Secundarias (`RangedAttributeMixin`, `RpgStatsManager`, `PitQuestManager`)**:
  - Elevados los topes vanilla (`1024`/`2048`/`30`) hasta `1,000,000` y aislado `baseMaxHealth` en nuestro motor propio (`hpAttr.getBaseValue()`).
  - Añadidas misiones secundarias por incursión en *El Foso de los Caídos* con recompensas de XP vanilla fija, restauración de durabilidad (`+35%`) o buffs temporales (`15–30` min) acumulables a cualquier stat RPG.

## [2.1.1] - 2026-12-05

### Hotfix: Rendimiento Masivo, Utilidades, Rama Salvaje 51–100 y Compatibilidad de Tumbas
- **Utilidades, Validación de Crafteos y Optimización de Tick**:
  - Nuevo **Fardo de Caña de Azúcar (`sugar_cane_block`)** con crafteo bidireccional (`9` cañas <-> `1` bloque) y textura `16x16` estilo vanilla; nuevo crafteo de **Grava (`gravel_from_flint`)** con `4` unidades de pedernal (`2x2`); y ajustada la receta de la **Armadura de Guardián Infernal** (`wolfite_ingot` + `1 cerberus_heart` por pieza).
  - Optimización por tick: congelación de agua de *Hielo Fase 0* limitada a movimiento/agua cada `2` ticks, modificadores de atributo de *Samurái Lupino* aplicados solo en cambios de estado, sincronización delta de indicadores (`SyncCombatIndicatorsPayload`) sin tráfico en reposo y renderizado de durabilidad sin alocaciones por frame.
- **Rama Salvaje/Dominación Nv. 51–100 y Diagnóstico Ōkami**:
  - **Niveles 51–99 (`DominationHandler`)**: Otorga `+1%` de daño infligido por nivel en forma licántropa (hasta `+49%` al Nv. 99).
  - **Nivel 100 — Carrera Brutal (`ToggleBrutalSprintPayload`, tecla `B`, `WerewolfModel`)**: Postura permanente a `4` patas que bloquea otras acciones (atacar, interactuar, picar, usar ítems), reduce un `15%` el daño por caída, triplica la altura de salto (`3x`), otorga `+50%` de velocidad de movimiento y reduce un `30%` el consumo de saturación y hambre por movimiento.
  - **Rama Ōkami (`LycanthropeMenu`, `RpgSkillTreeScreen`)**: Sincronización inmediata al evolucionar a Alfa en `LycanthropeMenu` y visualización explícita de los 4 requisitos (`Licántropo`, `Alfa`, `3x50`, `1+ Pasiva`) en la interfaz de Ōkami cuando falte alguno.
- **Mejoras de Rendimiento Masivas (`MobPerformanceManager`, `MobRenderPerformanceHandler`, `Config`)**:
  - **Hibernación Inteligente de IA y Colisiones (`MobPerformanceManager`)**: Mobs hostiles sin objetivo ni jugador a `<= 60` bloques (y neutrales/pacíficos sin jugador cercano `<= 60` bloques ni efectos activos/combate) suspenden su IA (`NoAI`), navegación y colisiones pesadas, despertando al instante si se acerca un jugador, adquieren objetivo, reciben daño o efectos (configurable vía `mobOptimizationEnabled` y `mobHibernationDistance`).
  - **Renderizado Mínimo en Cliente (`MobRenderPerformanceHandler`)**: Mobs más allá de `60` bloques eliminan sombras proyectadas (`shadowRadius = 0`), congelan animaciones (`walkAnimationSpeed = 0`, `ageInTicks = 0`) y desactivan contornos para renderizar a la mínima calidad posible.
- **Compatibilidad de Dungeons Protegidas con Mods de Tumbas (`DungeonProtectionManager`)**:
  - Excluidos de la indestructibilidad (`LeftClickBlock`, `BlockDropsEvent`, `RightClickBlock`) los bloques de tumbas de otros mods (`grave`, `tomb`, `corpse`, `yigd`, `death_chest`, `memorial`, `coffin`, etc.) y las armas clavadas dentro de dungeons protegidas para garantizar que los jugadores siempre puedan recuperar sus objetos.
- **Compatibilidad con Reparación (`Mending`) y Encantamientos (`tags/item/enchantable/`, `ModItems`)**:
  - Registradas todas las armas únicas (`primordial_wolf_fang`, `lupine_greatsword`, `infernal_predator_blade`, `cursed_warrior_axe`, `harvester_scythe`, `*_armored_claws`, `silver_bow`, `ascended_hunter_bow`), herramientas y armaduras únicas (`werewolf_light_*`, `ice_phase0_*`, `infernal_guardian_*`, `lupine_samurai_*`) en `#minecraft:enchantable/durability`, `#minecraft:enchantable/weapon`, `#minecraft:enchantable/bow`, `#minecraft:enchantable/armor` y tags de tipo; además añadido `.enchantable(...)` a los arcos en `ModItems`.
- **4 Encantamientos Únicos por Tipo de Arma (`ModEnchantments`, `data/wereworld/enchantment/`)**:
  - **Puñalada (`stab`, Espadas)**: Al lanzar el arma, aumenta el daño un `+10%` por bloque recorrido y repite un `150%` adicional del daño como daño de muerte justo en el siguiente tick válido (cuando expiran los i-frames), emitiendo partículas de barrido vanilla (`SWEEP_ATTACK`) (`ThrownGreatswordEntity`, `LupineGreatswordItem`, `EnchantmentEffectsHandler`).
  - **Cosecha Sangrienta (`blood_harvest`, Guadaña)**: Añade `+5s` (`+100` ticks) al giro máximo una sola vez por golpe válido a entidades y escala con el ataque, golpes críticos y efectos del jugador como *Batalla Sangrienta* (`ThrownHarvesterScytheEntity`).
  - **Sublimación (`sublimation`, Hachas)**: Al arrojar el hacha, escala `+25%` de daño final por cada bloque ascendido en vertical (máximo `+500%`) e inflige al chocar con el suelo daño de explosión adicional igual al `150%` del ataque actual del jugador (`ThrownCursedAxeEntity`).
  - **Tiro Certero (`true_shot`, Arcos)**: Los proyectiles aplican golpe crítico completo (`1 + critDamage%`) junto al aumento previo al cálculo final (`critDamage - 100%` o `20%` del daño crítico si es `< 100%`), sincronizado con `RpgCombatHandler` para mostrar el daño real post-mitigación (`EnchantmentEffectsHandler`).
- **Comidas Especiales y Buffs RPG de Comidas (`FoodStatBuffManager`, `NutritionManager`, `RpgStatsManager`)**:
  - 3 nuevas comidas especiales crafteables con texturas `16x16` estilo vanilla: **Estofado del Alfa** (`+Attack Stats` 3m), **Tarta de Raíz Lunar** (`+Life Stats` 3m) y **Caldo de Tuétano Blindado** (`+Defense Stats` 3m).
  - Integrados buffs temporales individuales y de grupo en comidas vanilla (carnes, pescados, estofados, manzanas/zanahorias doradas, pan, miel), comidas previas de WereWorld y platos de **Farmer's Delight**, mostrando alerta HUD al consumirlas.
- **Interfaz de Stats en Modo Creativo, Contador de Comida y Barra de Defensa Real**:
  - **Interfaz Exclusiva de Creativo (`CreativeStatsScreen`, `UpdateCreativeStatsPayload`, `RpgStatsManager`)**: Botón `Creativo` en el lateral izquierdo del inventario creativo (visible únicamente en Modo Creativo), permitiendo fijar valores personalizados a todas las stats RPG con explicación en pantalla y conservación opcional en Survival mientras `Override` esté activo.
  - **Contador de Duración de Buffs de Comida (`SyncCombatIndicatorsPayload`, `RpgPlayerHudOverlay`)**: Muestra en tiempo real en el HUD el nombre del buff de comida activo y su tiempo restante (`mm:ss` / `Xs`).
  - **Barra de Defensa sin Tope de 30 (`RpgPlayerHudOverlay`)**: La barra de Armadura/Defensa ahora lee `Math.max(Attributes.ARMOR, finalDefense)` con escala dinámica en múltiplos de `30`, reflejando el valor real por encima de `30`.
- **Auditoría de Traducciones y Actualización del Códice/Bestiario (`es_es.json`, `en_us.json`, `WereWorldCodexScreen`)**:
  - Paridad 100% entre `es_es.json` y `en_us.json` (`741` claves cada uno), añadiendo las `5` claves faltantes de mensajes de *Abrumar* y *Venganza*.
  - Añadidas al Códice/Bestiario (`WereWorldCodexScreen` ES/EN) las nuevas páginas con el contenido completo de WereWorld `2.1` y `2.1.1`.
- **Revisión de la Mazmorra de Nyxar (`WereWorldStructureGenerator`, `DungeonProtectionSavedData`, `RpgPlayerHudOverlay`)**:
  - **Entrada despejada y visible**: Despeje completo de `9x7x11` bloques alrededor de la entrada, cimiento sólido, pórtico de `6` bloques con balizas de `crying_obsidian` + `STEEL_LANTERN` y escalera de pozo con respaldo sólido.
  - **Indicador HUD direccional (`SyncNyxarCompassPayload`)**: Al acercarse (`<= 160` bloques), muestra en pantalla la distancia y flecha direccional en tiempo real (`⛩ Nyxar Xm ↗`) hacia la entrada de la mazmorra.
  - **Sello indestructible en la Cámara de Nyxar**: El piso 5 (`nyxar_chamber_*`) queda protegido como indestructible mientras sigan vivos licántropos en los pisos anteriores (1–4).
- **Auditoría Completa de Recetas (`data/wereworld/recipe/`, 248 recetas, 0 colisiones)**:
  - Corregida la colisión entre `lupine_samurai_*` y `true_wolfite_*` diferenciando la **Armadura de Samurái Lupino** con `true_wolfite_ingot` + `gold_ingot` + `werewolf_leather`.
  - Corregida la colisión entre `wolfite_belt.json` y `wolfite_block.json` cambiando el marco exterior de `wolfite_belt` a `werewolf_leather` con núcleo de `wolfite_ingot`.

## [2.1.0] - 2026-12-04

### Encantamientos Especiales, Arsenal de Caza y Armaduras de Bestia
- **5 Encantamientos Especiales (`ModEnchantments`, `EnchantmentEffectsHandler`, `data/wereworld/enchantment/`)**: Obtenibles en Mesa de Encantamientos y Aldeanos Libreros.
  - **Arrebatar I–III (`snatch`)**: Aplicable a armas; al golpear aplica robo de estadísticas durante `15s` reduciendo `8% / 15% / 24%` al enemigo y sumándolo al jugador mientras el mob siga vivo (se revierte al morir).
  - **Abrumar (`overwhelm`)**: Tras `10s` sin recibir ni infligir daño otorga *Preparación* (`100%` perforación en el siguiente golpe; si deja al objetivo `< 10%` vida máxima lo ejecuta por la vida faltante e inflige `200%` del daño de ejecución ignorando resistencias a mobs cercanos; si falla el umbral fija la perforación a `0` durante `1 minuto`).
  - **Venganza I–IV (`vengeance`)**: Encantamiento de armadura; convierte `2.5% / 3.0% / 3.5% / 4.5%` del daño recibido en puntos de contraataque hasta `500`, liberando `+500` de daño en el siguiente golpe (excluido de Robo de Vida).
  - **Mano Benévola (`benevolent_hand`)**: Otorga `+2` de Suerte (`+20%` Suerte final por pieza si se equipa set completo del mismo material con este encantamiento) y aumenta un `+15%` por cada `10` puntos de Suerte tanto los efectos como las probabilidades de *Saqueo*, *Fortuna* e *Irrompibilidad*.
  - **Aguante I–III (`endurance`)**: Aumenta la durabilidad máxima en `+30% / +60% / +90%`.
- **Bolsa de Caza, Guadaña de Cosechador y Garras Blindadas (`HuntingBagItem`, `HarvesterScytheItem`, `ArmoredClawsItem`)**:
  - **Bolsa de Caza (`hunting_bag`)**: Contenedor de `15` slots (`HuntingBagMenu`/`Screen`) que solo acepta drops de mobs.
  - **Guadaña de Cosechador (`harvester_scythe`)**: Guadaña enorme lanzable (`ThrownHarvesterScytheEntity`) que gira en el aire dañando por tick válido, vuela hasta `10` bloques, gira `3s` en el último punto y regresa al slot original de la hotbar (o al más cercano libre).
  - **Garras Blindadas (`*_armored_claws`, 5 tiers)**: Duplican el ataque en forma de licántropo, aplican *Sangrado* y permiten encadenar golpes continuos si no pasan más de `3s` entre cada impacto.
- **3 Armaduras de Bestia con Renderizado 3D en Forma Licántropa (`BeastArmorHandler`, `WereWorldClient`, `ModArmorMaterials`)**:
  - **Armadura de Hielo Fase 0 (`ice_phase0_*`)**: Fabricada con hielo azul; inmunidad a quemaduras/calor (`x10` desgaste por daño de calor) y congelación temporal de agua bajo los pies.
  - **Armadura de Guardián Infernal (`infernal_guardian_*`)**: Derrite nieve cercana y convierte al jugador en fuente de calor; el fuego/lava solo inflige un `10%` de vida máxima una única vez y recarga la durabilidad (mínimo `20`); fuera de calor drena durabilidad en el tiempo otorgando espinas ígneas (Espinas III + fuego + `5%` vida máxima al atacante) hasta llegar a `20`.
  - **Armadura de Samurái Lupino (`lupine_samurai_*`)**: `x2` alcance y velocidad de blandido, `x2` potencia de flechas, combate mixto con parábola de `3` bloques sobre el jugador + auto-cambio de slot + ataque giratorio al recuperar armas lanzadas, y combate con dos espadas combinando daño y efectos con cooldown `0` entre ataques cargados.
- **Pulido Pixel Art Vanilla e Indicadores Visuales (`RpgPlayerHudOverlay`, `StatusAlertPayload`)**:
  - Rehechas en pixel art estilo vanilla (`16x16` / `32x32` y capas humanoides `64x32` mapeadas al UV exacto de Minecraft) las texturas de las 3 Armaduras de Bestia, `hunting_bag`, `harvester_scythe` (orientación corregida en mano) y las 5 `*_armored_claws`, además de alinear los overlays `128x128` al UV exacto de `WerewolfModel`.
  - Añadidos indicadores visuales en HUD (`StatusAlertPayload`) y ráfagas de partículas al activar **Sangrado**, **Arrebatar (Robo de stats)**, **Abrumar (Preparación / Ejecución / Bloqueo)**, **Venganza (Carga / Liberación)**, **Combos de Garras**, **Hielo Fase 0**, **Guardián Infernal** y **Samurái Lupino**.
  - Restauradas las texturas originales estilo vanilla de las herramientas minerales (`silver`, `steel`, `galena`, `wolfite`, `true_wolfite` × `sword`, `pickaxe`, `axe`, `shovel`, `hoe`, `knife`) y corregida la orientación horizontal de las texturas frontales de la **Fundición (`foundry_left_front*` / `foundry_right_front*`)**.
  - Añadidos al HUD (`RpgPlayerHudOverlay`, `SyncCombatIndicatorsPayload`) los indicadores numéricos en tiempo real de **acumulación de daño de contraataque (Venganza `0..500`)**, **estados de Abrumar y Arrebatar**, y **durabilidad del equipamiento** (casco, pechera, grebas, botas y manos con ícono, barra y valores exactos).

## [2.0.1] - 2026-12-04

### Renovación de Modelos 3D, Corrección de Simetría UV y Texturas 64x64 HD
- **Modelos y Skins de Entidades (`WerewolfModel.java`, `CerberusModel.java`, `textures/entity/`)**:
  - `WerewolfModel`: Reubicado `santa_hat` al cuadrante libre `(76..126, 96..127)` eliminando el desbordamiento UV (`>128`) y las colisiones con `jaw`, `ears` y `chest_hunch`; unificada la simetría espejo `.mirror()` en muslos y orejas; añadidos **colmillos 3D**, **garras 3D** en manos/pies y **mechones en antebrazos**; y corregido `hipY` en reposo y galope.
  - `CerberusModel` y `cerberus.png`: Reemplazadas las dimensiones decimales por enteros exactos + `CubeDeformation` para mapeo UV 1:1; corregido `.mirror()` en garras y pies izquierdos; añadidos **faldón frontal acorazado**, **brazales**, **pinchos de rodillera** y **colmillos 3D**; y textura `128x128` pintada cara por cara con simetría bilateral exacta.
  - Simetrización bilateral en las 9 variantes de bioma de licántropo, base, festivo, Alfa, Nyxar, brazos en 1.ª persona y `hunter.png` (con hebilla y remaches de plata).
- **Mesas de Trabajo 3D y Texturas 64x64 (`models/block/`, `textures/block/`, `ModBlocks.java`)**:
  - Nuevos modelos 3D con relieve y `.noOcclusion()` para `extraction_table` (3 tubos condensadores simétricos + plinto), `food_processing_table` (tablero, tabla de corte elevada, estante y 4 patas), `beverage_barrel` y `fermentation_barrel` (duelas retranqueadas, aros 3D, espita frontal y esclusa superior) y `bread_oven` (arco/repisa frontal y chimenea superior).
  - Unificadas todas las texturas de estaciones (`beverage_barrel`, `fermentation_barrel`, `food_processing_table`, `bread_oven`, `cooking_pot`, `large_glass_jar`, `extraction_table`, `foundry`) a `64x64` simétrico.
- **Herramientas Minerales y Armas Temáticas 64x64 (`textures/item/`)**:
  - Generados en `64x64` con simetría axial diagonal exacta y biselado especular los 5 sets minerales completos (`silver`, `steel`, `galena`, `wolfite`, `true_wolfite` × `sword`, `pickaxe`, `axe`, `shovel`, `hoe`, `knife`), incluyendo tiras animadas `64x512` (8 frames interpolados + `.mcmeta`) para *Wolfita* y *Wolfita Verdadera*, además de las armas temáticas v2.0, arcos (`base` + `_pulling_0..2`) y `druid_staff`.

## [2.0.0] - 2026-12-01

### Grandes Sistemas de WereWorld 2.0
- **Corrección de Debilidad al Fuego**: La vulnerabilidad x2 al fuego ahora aplica exclusivamente en forma licántropa transformada (`isLycanthrope && isTransformed`) o en entidades `WerewolfEntity`, nunca en forma humana.
- **Visión de Depredador Configurable (`PredatorVisionScreen`, `Config`)**: Menú GUI accesible desde el inventario (`Visión`) con barra de distancia (`10-300`), filtro por tipo de mob (`Todos`, `Hostiles`, `Pasivos`, `Neutrales`) y cantidad máxima (`1-500` o `Sin Límites`).
- **Dificultad Modular por Mundo (`WorldDifficultyData`, `DifficultyScalingHandler`, `WorldDifficultyScreen`)**: Permite ajustar independientemente Vida (hasta `9999` HP efectivos incluso en Fácil), Ataque, Perforación de Mobs, Multiplicador de Drops y Frecuencia de Spawns.
- **Sistema de Alimentación 50/50 y Tabla de Alimentación (`NutritionManager`, `NutritionTableScreen`, `RpgPlayerHudOverlay`)**:
  - Hambre máxima `50.0` y Saturación máxima `50.0` con aplicación íntegra de la saturación indicada (p. ej. `28` en carne de licántropo sin recorte vanilla de `20`).
  - **Dieta Balanceada** (`>10` comidas mixtas animal+vegetal): `+10%` a todas las estadísticas.
  - **Carnívoro** (mayoría animal): `+15%` a estadísticas ofensivas.
  - **Vegetariano** (mayoría vegetal): `+15%` a estadísticas defensivas (conservando el llenado de hambre vegetal).
- **Agrupación Oficial de Estadísticas en 3 Bloques (`RpgClientHandler`)**:
  - **Stats de Vida**: Vida Máxima, Robo de Vida, Suerte.
  - **Stats de Ataque**: Ataque, Perforación, Probabilidad de Crítico, Daño Crítico.
  - **Stats de Defensa**: Defensa, Resistencia, Daño Recibido Reducido.
- **9 Variantes de Bioma, Animaciones Avanzadas, Baile de Manada y Licántropo Druida**:
  - 9 variantes visuales de licántropo según el bioma (`pale`, `woods`, `ashen`, `black`, `chestnut`, `rusty`, `spotted`, `striped`, `snowy`).
  - Animaciones de nadar, agacharse/caminar agachado, dormir, transformación envuelta en llamas rojas y baile de manada (por tocadiscos, aleatorio o comandos `/bailar` y `/dance`).
  - Nuevo mob **Licántropo Druida** (`DruidWerewolfEntity`): no ataca, aparece junto al Alfa, lo cura (`200%` de su ataque) y fortalece con Fuerza/Resistencia cada 30s, y otorga la pasiva **Refuerzos** (`+10%` vida máxima a licántropos salvajes).
- **Jefe Cerbero, Bastión del Nether y 5 Armas Temáticas**:
  - **Cerbero, el Guardián Caído** (`CerberusBossEntity`): modelo 3D de 3 cabezas, 4 fases (*Incineración*, *Ascua Infernal*, *Frenesí de Almas Azules*) y drop garantizado de `cerberus_heart`.
  - **Bastión de Cerbero** (`CerberusBastionManager`, `DungeonProtectionManager`): fortaleza horizontal indestructible en el Nether con compuertas por oleadas y puente colapsable.
  - **5 Armas Únicas**: *El Colmillo del Lobo Primigenio*, *Espada Larga del Espadachín Lupino* (lanzable y clavable como bloque sólido), *Hoja del Depredador Infernal* (quema vida en stats + *Cañón Incinerador* en lava), *Arco del Cazador Ascendido* (+90% daño, cohetes y Veneno de Plata) y *Hacha de Guerrero Maldito* (corte giratorio en 3ª persona y explosión con quema de 90% HP).
- **El Foso de los Caídos y Menú de Logros Retroactivos**:
  - Dungeon persistente e indestructible (`PitOfTheFallenManager`) con escalado dinámico `30% / 45% / 70%`, ruleta de 10 pasivas influenciada por Suerte, drops `x3`, temporizador elegido sin salida anticipada y penalización de muerte.
  - **Menú de Logros Retroactivos y Progresos Vanilla (`AchievementsScreen`, `AchievementsManager`, `data/wereworld/advancement/`)**: Pestaña dedicada en la ventana de Progresos vanilla y menú rápido desde el inventario, actualizados retroactivamente (incluyendo el logro de bailar con un licántropo salvaje).
- **Mejoras Visuales y de Interfaz**:
  - Cerbero reconstruido como **jefe bípedo musculoso** siguiendo el arte conceptual (cabeza central de fuego naranja, cabezas laterales de fuego azul alma, torso con grietas de magma y grebas con pinchos).
  - Las 9 variantes de bioma de licántropo rediseñadas con patrones biológicos reales por clima/bioma (lobo gris, bosque, cenizo, negro, castaño, cuón cobrizo, licaón moteado, rayado de cañón y lobo ártico).
  - Licántropo Druida usa la skin del bioma correspondiente, porta un báculo mágico (`druid_staff`) y realiza animación de brazos canalizando partículas mágicas.
  - Corregido el orden de renderizado del fondo en los menús GUI (`PredatorVisionScreen`, `WorldDifficultyScreen`, `NutritionTableScreen`, `AchievementsScreen`) para eliminar la opacidad oscura sobre botones y textos.
  - Texturas **64x64 HD** para todas las armas temáticas, ítems, bloque de plata encantada, báculo druida y huevos generadores específicos de **Licántropo Druida** (`druid_werewolf_spawn_egg`) y **Cerbero** (`cerberus_boss_spawn_egg`).
  - Altar interactivo (`PitTimerScreen` con descripción completa de la pasiva) en la entrada del Foso de los Caídos con HUD `MM:SS`, selector de duración y sacrificio de estadística (Pasiva 7), bloqueo de teletransporte durante la incursión, salida segura al finalizar, multiplicador x3 de XP en críticos (Pasiva 2), avisos de compuerta en el Bastión de Cerbero, generación natural en Nether/Overworld y actualización del Códice 2.0.
  - Animaciones de tensado 64x64 (`_pulling_0..2`) para `silver_bow` y `ascended_hunter_bow` con orientación idéntica al arco vanilla (`top-left` frontal), modelos 3D de 2 bloques y orientación direccional (`FACING` + `ThrownWeaponRenderer`) para `lodged_greatsword` y el nuevo bloque `lodged_cursed_axe`, lanzamiento natural al mantener clic derecho en `cursed_warrior_axe`, y escala visual de `>= 2` bloques en mano para espadas largas, hacha y arcos.
  - Configurado `build.gradle` (`tasks.named('jar')`) para guardar automáticamente todas las compilaciones en `Release/wereworld`.
  - Cálculo de estadísticas RPG actualizado para reflejar efectos de poción/estado activos (`Resistencia`, `Depredador APEX`) y mostrar la reducción real combinada de daño recibido (Armadura/Defensa + Resistencia + Dieta) en `RpgClientHandler`.
  - Corregida la inyección del bioma `wereworld:dark_pine_forest` en `ModBiomeInjector` reemplazando puntos climáticos reales en lugar de duplicarlos (permitiendo `/locate biome wereworld:dark_pine_forest`) y añadido `/wereworld locate <dark_pine_forest|nyxar_dungeon|hunter_cabin|cerberus_bastion|pit_of_fallen>` con coordenadas clicables.

## [1.5.1] - 2026-11-30

### Corrección de Recetas de Compatibilidad con Farmer's Delight (26.3)
- **Formato de Ingredientes en `data/wereworld/recipe/compat/fd_*.json`**:
  - Actualizadas las 7 recetas condicionales (`farmersdelight:cooking` y `farmersdelight:cutting`) al formato de `Ingredient` de Minecraft `26.3` (cadenas directas `"wereworld:..."` y tags `"#c:..."`) para evitar errores de `RegistryDataLoader` al cargar con Farmer's Delight instalado.

## [1.5] - 2026-11-30

### Integración Opcional Total con Farmer's Delight, Cuchillos y Renovación de Cocina
- **Compatibilidad Opcional Nativa (`neoforge.mods.toml`, `FarmersDelightCompat.java`)**:
  - `farmersdelight` declarado como dependencia `optional` con rango abierto `[0,)` para soportar ports modernos (26.x+) y múltiples variantes; WereWorld es 100% autosuficiente sin él.
  - Añadidas etiquetas comunes validadas contra el repositorio oficial `vectorwing/FarmersDelight` (`c:crops/rice`, `c:grains/rice`, `c:flours/wheat`, `c:foods/bread`, `c:foods/cooked_egg`, `c:foods/raw_meat`, `c:foods/cooked_meat`, `c:tools/knife`, `c:tools/knives`, `farmersdelight:tools/knives`, `farmersdelight:wolf_prey`).
  - Añadidas recetas condicionales (`neoforge:mod_loaded: "farmersdelight"`) para `farmersdelight:cooking` (arroz cocido, chocolate, carnes de licántropo) y `farmersdelight:cutting` (arroz cosechado, carnes de licántropo).
  - Integración de `farmersdelight:comfort` en `RpgStatsManager` con la regeneración forzada RPG.
- **5 Nuevos Cuchillos de Minerales y Huevos Generadores 26.3 (`ModItems.java`, `ModCreativeModeTabs.java`)**:
  - Añadidos `silver_knife`, `steel_knife`, `galena_knife`, `wolfite_knife` y `true_wolfite_knife` usando la silueta de Farmer's Delight con las paletas y contornos exactos de cada set de espadas, modelos `handheld`, recetas de crafteo y soporte en tablas de cortar (`c:tools/knife`, `c:tools/knives`).
  - Rediseñados los 4 huevos generadores (`werewolf`, `alpha_werewolf`, `nyxar_boss`, `hunter`) con aspecto temático estilo Minecraft `26.3`.
- **Renovación Visual y Funcional de Cocina (`CookingPot`, `FoodProcessingTable`, alimentos)**:
  - Texturas renovadas con paleta cálida estilo Farmer's Delight para alimentos clave (`fried_egg`, `cooked_rice_bowl`, `artisan_bread`, `satiating_bread`) —conservando las texturas originales de la carne de licántropo— y para las estaciones `CookingPot` y `FoodProcessingTable` (incluyendo sus interfaces rústicas `CookingPotScreen` y `food_processing_table.png`).
  - `CookingPotBlockEntity` y `FoodProcessingTableBlockEntity` ahora aceptan arroz equivalente vía tag `c:crops/rice`.
- **Grupos de Cazadores, Cabañas y Coto de Cazadores (`HunterSpawnHandler.java`, `WereWorldStructureGenerator.java`)**:
  - Patrullas aleatorias de **4 Cazadores** por el mundo.
  - Aparición periódica junto a **Cabañas de Cazadores** (máx. `10` por minuto y tope de `15` cazadores en un radio de `100` bloques).
  - Nueva estructura construible **Coto de Cazadores**: pilar de `1x3` rodeado por las 4 caras de su base con `Wolfsbane`, generando hasta `6` cazadores en un radio de `20` bloques para proteger hogares y aldeas.

## [1.4.2] - 2026-11-30

### Wiki Interna de Pasivas y Mejora en Mesa de Extracción
- **Wiki Interna del Jugador en el Códice (`WereWorldCodexScreen.java`)**:
  - Añadido el botón especial **`Wiki Pasivas` / `Passives Wiki`** en la barra superior del Códice con 4 páginas detalladas ES/EN cubriendo todas las pasivas del **Jugador** (Licantropía, Karma, Dieta/Regeneración Forzada, Blindaje Ligero), **Definitivas RPG** (APEX, Magia Licántropa, Fortaleza, Ōkami no kami), **Mobs** (Licántropo, Alfa, Cazadores y escalado por dificultad) y **Nyxar** (Plata Maldita, Damage Cap y 4 fases).
- **Mesa de Extracción — Poción de Prisa Minera V en 2 pasos (`ModPotions.java`, `ExtractionTableBlockEntity.java`)**:
  - Añadida la poción intermedia **Infusión Azucarada (`sugar_infusion`)** al procesar botellas de agua simples con **1 stack de Azúcar (`64`)**, permitiendo completar la **Poción de Prisa Minera V** (`5:00` min) al aplicar después **1 Bloque de Miel** (manteniendo también la opción directa).

## [1.4.1] - 2026-11-29

### Renovación Visual de Cazadores y Poción de Prisa Minera con Miel y Azúcar
- **Textura renovada de Cazadores (`hunter.png`)**:
  - Rediseñada por completo en `64x64` con estilo gótico moderno: abrigo oscuro con solapas, chaleco carmesí, bandolera cruzada con hebilla de plata y vial, guantes sin dedos, botas altas y capucha/rostro sombreado.
- **Nuevos usos para Miel y Azúcar (`ModPotions.java`, `ExtractionTableBlockEntity.java`, `ExtractionTableMenu.java`)**:
  - En la **Mesa de Extracción**, al combinar **Botellas de Agua simples**, **1 stack de Azúcar (`64`)**, **1 Bloque de Miel** y combustible cargado, se obtiene la **Poción de Prisa Minera V** (`5:00` min).
  - Admite **un único modificador**: **Redstone** suma `+3:00` min (`8:00` min en Nivel 5) o **Polvo de Piedra Brillante** sube a **Nivel 8** reduciendo la duración a `3:50` min.

## [1.4] - 2026-11-27

### Mejoras de Calidad de Vida, Recetario Completo y Blindaje Ligero de Licántropo
- **Ajuste de ventanas y ajuste de texto (`WereWorldCodexScreen.java`, `RpgSkillTreeScreen.java`, `RpgClientHandler.java`)**:
  - Ampliado el **Códice / Bestiario** de `310px` a ancho adaptable hasta `404px` con ajuste automático de línea (`font.split`) para evitar que cualquier texto sobresalga o flote fuera del panel.
  - Añadido ajuste de línea en el panel de Pasivas Definitivas de `RpgSkillTreeScreen` y ampliado el panel lateral de Stats RPG en el inventario (`166px -> 180px`).
- **Recetario completo en el Códice (`WereWorldCodexScreen.java`)**:
  - Ampliada la pestaña de Recetario a **7 páginas** (ES/EN) cubriendo todo el mod: equipamiento especial, blindaje ligero y Wolfita Verdadera, Fundidora/metales/carbón vegetal, alimentos/panadería/cocina, levaduras/bebidas/destilación, alquimia/pociones/elixires míticos y los 10 minerales encantados.
- **Cuero de Licántropo y Blindaje Ligero de Licántropo (`ModItems.java`, `ModArmorMaterials.java`, `SpecialGearHandler.java`, `RpgGearManager.java`, `WerewolfEntity.java`)**:
  - **`werewolf_leather`**: se craftea con **9 Restos de Licántropo** (`3x3` en Mesa de Crafteo).
  - **Blindaje Ligero de Licántropo** (`werewolf_light_helmet`, `chestplate`, `leggings`, `boots`): armadura plana equivalente a la armadura de Oro (`11` total, `15` durabilidad base), **equipable en forma licántropa**, otorga **`+10%` de Resistencia por pieza (`+40%` set completo)** y concede **tregua con licántropos** (normales y Alfas no atacan al portador del set completo salvo que el jugador los ataque primero).
- **Diario de Exploración (`ExplorationJournalData.java`, `ExplorationJournalScreen.java`, `SyncExplorationJournalPayload.java`, `RpgClientHandler.java`)**:
  - Botón `[Diario]` / `[Journal]` en el grid sobre el inventario junto a `[Bestiario]`.
  - Registra por jugador cada mob eliminado y muestra su vista previa 3D (`extractRenderState`), estadísticas escaladas a la dificultad actual (`HP`, `Atq`, `Def`, `Vel`), Perforación RPG y rasgos/pasivas relevantes con localización completa ES/EN.
- **Atributos reales de Nyxar (`WereWorld.java`, `WerewolfEntity.java`, `AlphaWerewolfEntity.java`, `NyxarBossEntity.java`, `ExplorationJournalScreen.java`)**:
  - Corregido el registro de atributos de `NYXAR_BOSS` para usar `NyxarBossEntity.createNyxarAttributes()` (`240` HP base, `22` Atq, `12` Armadura, `0.40` Vel, `1.0` Resistencia al empuje) en lugar de `createAttributes()`.
  - Aplicado `applyDifficultyScaling(difficulty)` en la vista previa del Diario de Exploración para que licántropos, Alfas y Nyxar muestren sus estadísticas exactas según la dificultad activa (`Easy`/`Normal`/`Hard`).
- **Slime Sintético (`ModBlocks.java`, recetas `slime_ball_synthetic.json`, `synthetic_slime_block.json`, `slime_balls_from_synthetic_slime_block.json`)**:
  - Crafteo de `minecraft:slime_ball`: Frasco de Miel + Alga/Alga Seca + Bola de Nieve/Polvo de Hueso.
  - Nuevo `wereworld:synthetic_slime_block` (comportamiento idéntico al bloque vanilla de slime) crafteado con Bloque de Miel + Bloque de Alga Seca + Bloque de Nieve/Hueso; al descraftearlo otorga **4 bolas de slime**.
- **Variante Navideña del Licántropo (`WerewolfEntity.java`, `WerewolfModel.java`, `WerewolfRenderer.java`, `werewolf_festive.png`)**:
  - Skin variante decembrina sin camisa, con pantalón rojo navideño, pelaje negro en los pies simulando botas de Santa y gorro navideño 3D.
- **Skin Renovada de Nyxar (`nyxar_boss.png`)**:
  - Rediseñada siguiendo el arte conceptual oficial manteniendo las proporciones base: pelaje oscuro, corona/yelmo dorado con gema arcana, peto y hombreras de acero oscuro con ribetes dorados, correas de cuero, grebas y runas violeta-azuladas brillantes.
- **Nuevo HUD Principal RPG, Números de Daño y Desglose de Stats (`RpgPlayerHudOverlay.java`, `DamageIndicatorPayload.java`, `RpgClientHandler.java`, `SyncRpgStatsPayload.java`)**:
  - Reemplazadas las barras vanilla de Vida, Armadura, Hambre y **Oxígeno** (`AIR_LEVEL`) por barras RPG numéricas exactas (`❤ HP / Max`, `🛡 Armadura | Resistencia%`, `Hambre/20 ⚡Saturación`, `O₂ %`), con separación central para el nivel de XP y opciones libres de posición en `wereworld-common.toml` (`vitalHudEnabled`, `vitalHudAnchor`, `vitalHudOffsetX`, `vitalHudOffsetY`).
  - **Regeneración forzada (`RpgStatsManager.java`)**: cuando el jugador está herido, cura `0.5` corazones (`1.0` HP) cada `0.5s` consumiendo `1` de saturación; al agotarse la saturación, cura `0.5` corazones cada `1s` consumiendo `2` de hambre (eficiencia `0.5x`).
  - Añadidos indicadores flotantes de daño al golpear: en **blanco** para daño normal y en **dorado brillante** (`✦ X!`) para golpes críticos.
  - Ampliada la ventana de Stats RPG en el inventario (`228px`) para mostrar en cada estadística: **Valor Total** junto con su **Aumento Plano (`+X`)** y **Aumento Porcentual (`+Y%`)**.
- **Evento Invernal Efímero de 1 Día (`WinterStormManager.java`)**:
  - Aleatoriamente en la superficie, cae nieve en un radio de `15` chunks (`240` bloques) alrededor del jugador, genera capa de nieve nivel `1` y congela fuentes de agua; tras **1 día de juego (`24,000` ticks)** se eliminan gradualmente la nieve y el hielo generados, restaurando el bioma normal.

## [1.3.3] - 2026-11-26

### Corrección de Fauna Silvestre y Compatibilidad con Farmer's Delight
- **Corrección de crash en `WildlifeSpawnHandler.java`**:
  - Solucionado el `NullPointerException` en `Ticking player` al entrar en biomas sin fauna pasiva definida: reemplazado `getMobsInCategory(MobCategory.CREATURE)` por `getMobsToSpawn(MobCategory.CREATURE)` con validaciones nulas/vacías y comprobación de altura válida.
- **Compatibilidad con Farmer's Delight y Tags Comunes (`c:` / `farmersdelight:`)**:
  - Añadidos tags de ítems (`replace: false`) para integración directa con recetas de Farmer's Delight y mods de cocina:
    - `c:foods/cooked_egg`, `c:foods/egg` (`fried_egg`)
    - `c:foods/bread` (`artisan_bread`, `satiating_bread`, `dense_bread_roll`, `milk_bread_roll`, `sweet_bread_roll`, `tasty_bread_roll`)
    - `c:foods/chocolate` (`chocolate`), `c:foods/rice` (`rice`), `c:flours/wheat` & `c:flours` (`wheat_flour`), `c:seeds` (`rice_seeds`), `c:crops` (`harvested_rice`, `rice`)
    - `farmersdelight:wolf_prey` y `farmersdelight:cabbage_roll_ingredients` (carnes de licántropo/alfa y arroz)
  - Ampliado [`AnimalFoodValidator.java`](src/main/java/com/wereworld/lycanthropy/AnimalFoodValidator.java) con los tags `c:foods/*` específicos de Farmer's Delight (`raw_bacon`, `cooked_bacon`, `raw_mutton`, `cooked_mutton`, `raw_chicken`, `cooked_chicken`, `raw_pork`, `cooked_pork`, `cooked_egg`, `raw_cod`, `cooked_cod`, `raw_salmon`, `cooked_salmon`, `farmersdelight:wolf_prey`) y tokens (`patty`, `minced`, `chops`, `meatball`, `meatballs`, `cutlet`, `cuts`).

## [1.3.2] - 2026-11-26

### Parche de Equilibrio de Plata y Fauna Silvestre (`WerewolfEntity.java`, `ModToolMaterials.java`, `ModArmorMaterials.java`, `SpecialGearHandler.java`, `SilverPoisonEffect.java`, `Config.java`, `WildlifeSpawnHandler.java`)
- **Armas de Plata contra Licántropos (`WerewolfEntity.java`, `ModToolMaterials.java`)**:
  - Eliminado el tope que fijaba el daño directo de armas de plata a `0.5` HP; ahora infligen **`2.5×` de daño** real contra licántropos (escalando con cada arma, encantamientos y estadísticas RPG).
  - Aumentado el bono base de daño del material Plata de `0.0` a `1.5` y su durabilidad de `32` a `64`.
- **Armadura de Plata (`ModArmorMaterials.java`, `SpecialGearHandler.java`)**:
  - Aumentada la defensa base de la armadura de Plata a `[2, 5, 6, 2]` (`15` total, `1.0` dureza, `12` durabilidad base).
  - Añadida reducción de daño recibido de **`10%` por pieza** (`40%` set completo) y **`+5%` adicional por pieza** contra licántropos (hasta **`60%`** con set completo).
- **Veneno de Plata (`SilverPoisonEffect.java`)**:
  - Aumentado el daño periódico contra licántropos y no-muertos a **`5.0 HP/s` (`2.5` corazones/s)** en Nivel 1 (`7.0 HP/s` en Nivel 2 y `10.0 HP/s` en Nivel 3).
- **Aumento de Fauna Silvestre Configurable (`Config.java`, `WildlifeSpawnHandler.java`)**:
  - Añadida generación adicional de animales pasivos nativos del bioma alrededor del jugador para compensar la depredación de licántropos salvajes (usando `getMobsToSpawn(MobCategory.CREATURE)` con validación nula para biomas sin fauna pasiva).
  - Nuevas opciones en `wereworld-common.toml` (`[wildlife]`): `wildlifeBoostEnabled` (`true`), `wildlifeDensityMultiplier` (`1.5`, rango `0.0 - 5.0`), `wildlifeMaxPerArea` (`16`, rango `4 - 64`) y `wildlifeSpawnRadius` (`48`, rango `16 - 96`).
- **Carne de Licántropo (Drop, Versión Cocinada y Equivalencia en Platos Compuestos)**:
  - **Drop natural (`WerewolfEntity.java`)**: los licántropos normales ahora sueltan `werewolf_meat` (`1-2` unidades), mientras los Alfa mantienen su drop exclusivo de `alpha_werewolf_meat`.
  - **Versiones cocinadas de alta saturación (`ModItems.java`, `WerewolfMeatItem.java`, `ModCreativeModeTabs.java`)**: añadidos `cooked_werewolf_meat` (`8` nutrición, `1.8` mod. saturación) y `cooked_alpha_werewolf_meat` (`10` nutrición, `2.0` mod. saturación), cocinables en Horno, Ahumador y Fogata.
  - **Tags de compatibilidad (`minecraft:meat`, `c:foods/raw_beef`, `c:foods/cooked_beef`, `c:foods/beef`, `c:foods/raw_meat`, `c:foods/cooked_meat`, `c:foods/meat`)**: permiten usar ambas variantes (crudas/cocinadas) como sustituto de carne de vaca en platos compuestos de mods de cocina y datapacks sin alterar la independencia entre la carne de vaca y la de licántropo/alfa.
- **Optimización de Rendimiento (FPS/TPS) y Multihilo Seguro**:
  - **Cliente / HUD (`LycanthropeHudOverlay.java`)**: cacheado el conteo de entidades del banner de Olfato Feral (`200` bloques) cada `20` ticks en lugar de escanear en cada frame de renderizado (reducción >98% en llamadas por segundo).
  - **IA y Pasivas (`WerewolfEntity.java`, `WerewolfPassiveHandler.java`)**: escalonada y reducida la frecuencia del escaneo de Wolfsbane en `FleeWolfsbaneGoal` (cada `10` ticks por entidad), la limpieza NBT de `Batalla Sangrienta` (cada `20` ticks) y los chequeos de pasivas (`Manada` / `Fuerza de la Naturaleza` escalonados por `getId()`).
  - **Bloques y Equipo (`FermentationBarrelBlockEntity.java`, `SpecialGearHandler.java`)**: escaneo térmico de `605` bloques reducido de cada tick a cada `20` ticks escalonados; purificación de plata solo recorre el inventario si el jugador tiene efectos activos (cada `5` ticks).
  - **Indexación Asíncrona (`AnimalFoodValidator.java`)**: pre-indexado del grafo de recetas en un hilo demonio secundario (`WereWorld-RecipeIndexer`) al iniciar servidor usando snapshot inmutable para evitar bloqueos en el hilo principal sin comprometer la seguridad de hilos de Minecraft.
- **Licencia, Metadatos y Repositorio (`LICENSE`, `neoforge.mods.toml`, `gradle.properties`, `build.gradle`)**:
  - Creado archivo [`LICENSE`](LICENSE) (`All Rights Reserved`, Copyright 2026 **MightyWolf**).
  - Configurado `mod_author=MightyWolf` en `gradle.properties`, `authors="${mod_author}"`, `displayURL` e `issueTrackerURL` en `neoforge.mods.toml`, y atributos `Implementation-Vendor` / `Built-By` / `License` en el `MANIFEST.MF` del JAR.
  - Creado repositorio público en GitHub: `https://github.com/MightyWolf117/WereWorld`.

## [1.3.1] - 2026-11-24

### Parche: Animaciones de Bloques y Validador Universal de Alimentos Animales (2026-11-24)
- **Animaciones de progreso en interfaces de bloques (`BreadOvenScreen.java`, `FermentationBarrelScreen.java`)**:
  - **Horno de Pan**: reemplazados los blits transparentes de la textura por indicadores visuales animados de llama (cuando tiene combustible activo) y barra de progreso de horneado con porcentaje (`0% - 100%`).
  - **Barril de Fermentación**: añadida flecha de progreso animada y barra inferior con porcentaje (`Fermentando: X%` / `Oxigenando: X%`) sincronizadas con el progreso real del bloque.
- **Validador universal de productos animales (`AnimalFoodValidator.java`, `DominationHandler.java`)**:
  - La dieta de carnívoro estricto del licántropo ahora valida dinámicamente si cualquier alimento es de origen animal o si **alguna receta cargada** (vanilla o de cualquier mod de comidas) utiliza ingredientes de origen animal (carnes, pescados, huevos, leche/lácteos, queso, mantequilla, miel, etc., incluyendo ingredientes dinámicos en `CookedRiceBowlItem`).
  - Cacheado automático por ítem con limpieza al iniciar servidor o recargar datapacks (`ServerStartedEvent`, `OnDatapackSyncEvent`).
- **Compostables (`ModItems.java`, `ModBlocks.java`)**:
  - Añadido soporte de compostaje (`DataComponents.COMPOSTABLE` vía `Item.Properties.compostable(...)`) a `wolfsbane`, `rice_seeds`, `harvested_rice`, `rice`, `wheat_flour`, `roasted_cocoa_beans`, `cocoa_paste`, levaduras (`wild_yeast`, `yeast_culture`, `fresh_yeast`, `brewer_yeast`), `burned_biomass`, panes/bollos (`artisan_bread`, `satiating_bread`, `dense_bread_roll`, `milk_bread_roll`, `sweet_bread_roll`, `tasty_bread_roll`), `dark_pine_leaves` y `dark_pine_sapling`.
- **Validación de recetas e indicadores de estación para JEI (`LycanthropeHudOverlay.java`, `es_es.json`, `en_us.json`)**:
  - Verificadas las 197 recetas JSON del mod (todos los `type`, `category`, `result` e ingredientes válidos para MC 26.3).
  - Añadidos tooltips de estación en Inventario y JEI para los 10 minerales encantados (**Mesa de Encantamientos**), panadería/horneado (**Horno de Pan - Rendimiento x2**) y masas crudas.

## [1.3] - 2026-11-23

### Códice / Bestiario y Recetario Integrado (`WereWorldCodexScreen.java`, `RpgClientHandler.java`)
- Se añadió la ventana interactiva **Códice de WereWorld** accesible desde el botón `[Bestiario]` / `[Codex]` en el Inventario, dividida en **3 pestañas**:
  1. **Bestiario**: detalla estadísticas por dificultad, Perforación de mobs, Luna Roja, las **4 pasivas de licántropos** (`[Hijo de la Luna]`, `[Colmillo Afilado]`, `[Manada]`, `[Fuerza de la Naturaleza]`), `Batalla Sangrienta`, `Cazador` y `Nyxar` (`[Plata Maldita]` + 4 fases).
  2. **Habilidades RPG**: describe todas las ramas de 50 pasos, costos y pasivas definitivas (`[Depredador APEX]`, `[Magia Espiritual]`, `[Mura Inamovible]`, `[El Lobo que se volvió un Dios]`).
  3. **Recetario**: guía completa de crafteos para los **6 slots de equipamiento especial**, **10 minerales encantados**, **Wolfita Verdadera**, **Fundidora**, **Barriles**, **Cocina** y **Bloque de Carbón Vegetal**.
- **Ajuste de Perforación de Mobs por Dificultad (`RpgStatsManager.java`, `WereWorldCodexScreen.java`)**: reducida la perforación automática de todos los mobs a **Pacífico `0%`**, **Fácil `10%`**, **Normal `25%`** y **Difícil/Hardcore `40%`**.
- Actualizado `mod_version=1.3` y generado el artefacto único [`E:\Mods neoforge\wereworld-1.3.jar`](file:///E:/Mods%20neoforge/wereworld-1.3.jar).

### Balance de Dificultad de Licántropos, Ajuste de Fuerza de la Naturaleza e Indicador de Pasiva (`WerewolfEntity.java`, `AlphaWerewolfEntity.java`, `RedMoonManager.java`, `WerewolfPassiveHandler.java`)
- **Rebalanceo por Dificultad y Luna Roja**: reducidas las estadísticas base de licántropos normales (`Fácil 16 HP / 3 Atq`, `Normal 26 HP / 5.5 Atq`, `Difícil 42 HP / 7.5 Atq`, armadura nocturna `+8`) y Alfas (`Fácil 30 HP / 5.5 Atq`, `Normal 50 HP / 9 Atq`, `Difícil 80 HP / 12 Atq`), además de moderar el multiplicador de Luna Roja a `+50%` para evitar insta-kills injustos.
- **Fuerza de la Naturaleza**: los licántropos con esta pasiva de aumento de vida ya **no infligen daño en base a su Ataque**; ahora su golpe depende únicamente de su Vida Máxima (`14%` de HP máx., tope `18` base y tope `+80%` HP adicional).
- **Indicador Visual de Pasiva**: cada licántropo muestra encima de su cabeza una etiqueta localizada con su pasiva asignada (`[Hijo de la Luna]`, `[Colmillo Afilado]`, `[Manada]`, `[Fuerza de la Naturaleza]` o `[Plata Maldita]`).

### Árbol de Habilidades RPG (4 Ramas de 50 Pasos), 3 Nuevos Efectos y Ventana de Stats Ampliada (`SkillTreeData.java`, `RpgSkillTreeMenu.java`, `RpgSkillTreeScreen.java`, `RpgCombatHandler.java`, `RpgStatsManager.java`, `RpgClientHandler.java`)
- **4 Ramas de Habilidades (50 pasos variados por rama a 10 XP/paso + Pasiva Definitiva)**:
  1. **Depredación**: hasta `+30` Ataque, `+40%` Prob. Crítico, `+50%` Daño Crítico. Definitiva **`[Depredador APEX]`**: `+1%` daño por cada `1%` de vida restante, `+2.5%` Prob. Crítico y `+3%` Daño Crítico por cada `1.5%` de vida faltante, y `+10%` Ataque por cada crítico consecutivo.
  2. **Misticismo**: hasta `+50` Vida Máxima, `+30%` Vida Máxima, `+250%` XP obtenida. Definitiva **`[Magia Espiritual]`**: permite crear Botellas de XP en Mesa de Encantamientos (`5 XP`), activa **`Magia Licántropa`** (`15s` en batalla, consume 1 Botella de XP cada `2s` acumulando `5×` XP en el enemigo cercano y otorga `+0.5%` Resistencia → hasta `50` Defensa → `1%` reparación cada `100 XP`).
  3. **Anochecer**: hasta `+40` Defensa, `+40%` Defensa, `+20%` Resistencia. Definitiva **`[Mura Inamovible]`**: otorga **`Fortaleza`** (limita el 1er golpe al `25%` de HP máx.; `10m` cooldown reducido `-1:30m` por comida metálica; `+0.8%` Defensa cada `3s` máx. `50x` mientras está en cooldown; golpe fatal en cooldown rompe 1 armadura o accesorio si no hay Tótem ni resurrección de Wolfita Verdadera).
  4. **Ōkami no kami** *(requiere Alfa + 50/50 en las 3 ramas + 1 definitiva)*: hasta `+60%` a todas las estadísticas y `+250%` daño recibido. Definitiva **`[El Lobo que se volvió un Dios]`**: `+30` Suerte y efecto **`Ōkami no kami`** con prioridad #1 sobre tótems/armaduras (resucita al `75%` HP, `+100%` Resistencia y daño por caída `= 1` durante `30s`, luego `+50%` Robo de Vida durante `1m` guardando excedentes y curando `10%` cada `15s`; `90m` cooldown).
- **Interfaz y Ventana de Stats (`RpgSkillTreeScreen.java`, `RpgClientHandler.java`)**:
  - Botón `[Habilidades]` / `[Skills]` en el Inventario (`/wereworld skills`), más nueva sección en la ventana de Stats mostrando **Suerte**, **Robo de Vida**, **Habilidades Adquiridas** y sus **Cooldowns** en tiempo real.

### Pasivas de Combate de Licántropos, Efecto Batalla Sangrienta y Pasiva de Nyxar "Plata Maldita" (`WerewolfPassiveHandler.java`, `BloodyBattleEffect.java`, `NyxarBossEntity.java`, `BossAndTrueWolfiteHandler.java`)
- **Nuevo Efecto — `Batalla Sangrienta` (`wereworld:bloody_battle`)**: dura `30s` (`600 ticks`), se aplica y renueva al recibir daño de cualquier entidad y se remueve al agotarse (con icono `18×18` dedicado).
- **4 Pasivas Aleatorias en Licántropos (Alfas siempre reciben `Manada`; normales reciben 1, 2 o 4 al azar)**:
  1. **Hijo de la Luna**: cura `2.5` de vida cada `3s` mientras `Batalla Sangrienta` esté activo y aumenta la **Resistencia un +20%** por cada renovación del efecto.
  2. **Colmillo Afilado**: bajo el 100% de vida aumenta **Prob. Crítico +8% cada 2s** (máx. `80%`); al alcanzar el máximo, cada golpe recibido suma **+30% de Daño Crítico** (máx. `300%`).
  3. **Manada** *(garantizada en Alfas)*: **+8% todas las estadísticas** por cada licántropo en un radio de `100` bloques (hasta `40%`) y **+0.2% de robo de vida** por cada licántropo adicional (sin límite).
  4. **Fuerza de la Naturaleza**: **+10% de Vida Máxima** por cada entidad viva en `30` bloques y **+35% de su Vida Máxima** como daño adicional por golpe.
- **Pasiva de Jefe — `Plata Maldita` (`NyxarBossEntity`)**:
  - **+1000% todas las estadísticas** y **+500% botín** si la **Luna Roja** está activa.
  - Por cada licántropo eliminado en el calabozo: **+30% Vida Máxima**, **-20% Defensa** y **+15% Ataque**.
  - Contra no-licántropos: **+40% daño** y se cura el **30%** del daño final y del Sangrado detonado. Contra licántropos o jugadores transformados: **+80% Prob. Crítico y Daño Crítico**.
  - Límite de daño recibido: Nyxar no puede recibir más del **25% de su Vida Máxima** en un único golpe, efecto mágico o daño ambiental (solo comandos).

### Equipamiento Especial RPG (6 Slots), Minerales Encantados (5 Engarces) y Reglas de Desbordamiento >100% (`RpgGearManager.java`, `RpgGearMenu.java`, `RpgGearScreen.java`, `RpgAccessoryItem.java`, `EnchantedMineralItem.java`, `MineralEnchantingHandler.java`, `ModDataComponents.java`)
- **Ampliación Horizontal de Ventanas e Interfaces (`RpgGearScreen.java`, `RpgClientHandler.java`, `CookingPotScreen.java`, `LargeGlassJarScreen.java`, `BeverageBarrelScreen.java`)**:
  - Se amplió `RpgGearScreen` a `256×186`, la ventana de `Estadísticas RPG` a `154px` y las interfaces de `Olla de Cocina`, `Frasco de Cristal Grande` y `Barril de Bebidas` a `220×176`, espaciando holgadamente ranuras y etiquetas para evitar cualquier solapamiento de texto.
  - **Guantes (`gloves`)**, **Collar (`necklace`)**, **Pendientes (`earrings`)**, **Cinturón (`belt`)**, **Hombreras (`pauldrons`)** y **Guardabrazos (`bracers`)** accesibles desde el botón `[Equipo]` en el inventario o `/wereworld gear`. No restringen la armadura ni la forma licántropa.
  - Fabricables con `wereworld:wolfite_ingot` + material base (y actualizables a Netherita en herrería): Hierro (`+2/+2/+2`), Oro (`+1/+4/+1`), Diamante (`+3/+3/+3`), Netherita (`+5/+5/+5`), Wolfita (`+7/+7/+7`) y Wolfita Verdadera (`+10/+10/+10`). Al infundirlos con **Wolfita Verdadera ("Wolfita Pura")** en la interfaz de equipo, suben **+2** a todos sus escalados base.
- **10 Minerales Encantados y 5 Engarces por Accesorio**:
  - Al hacer clic derecho en una Mesa de Encantamientos con un mineral compatible consumiendo **10 niveles de XP**, se obtiene su versión encantada (Hierro `+5% Perf.`, Oro `+5% Prob. Crít.`, Acero `+8% Def.`, Diamante `+5 Atq.`, Esmeralda `+2% Atq.`, Wolfita `+2.5 Vida Máx.`, Wolfita Verdadera `+10% Daño Crít.`, Plata `+15% Prob. Crít.`, Plomo `+8% Resist.`, Netherita `+15% Perf.`), engarzables hasta **5 ranuras** iguales o distintas por accesorio.
- **Desbordamiento >100% y Daño Crítico Lineal (`RpgStatsProfile.java`)**:
  - **Resistencia > 100%**: cada `1%` adicional otorga **`+1` Defensa**.
  - **Perforación > 100%**: cada `1%` adicional otorga **`+1` Ataque**.
  - **Prob. Crítico > 100%**: cada `1%` adicional otorga **`+1%` Daño Crítico**.
  - **Daño Crítico** sin límite superior y lineal (`100%` = `+1.0x` adicional, `256%` = `+2.56x` adicional).

### Sistema Base de Estadísticas RPG, Críticos por Probabilidad, Perforación por Dificultad y Ventana de Stats (`RpgStatsManager.java`, `RpgStatsProfile.java`, `RpgCombatHandler.java`, `RpgClientHandler.java`)
- **Perfil Externo de Estadísticas (`SavedData` `wereworld:rpg_stats_v1`)**:
  - Separa explícitamente los valores originales base del jugador de los bonos planos y porcentuales para las 7 estadísticas RPG (**Vida Máxima**, **Defensa**, **Ataque**, **Resistencia %**, **Perforación %**, **Probabilidad de Crítico %** y **Daño Crítico %**), evitando cualquier inflación acumulativa de porcentajes.
- **Reemplazo del Crítico Vanilla y Perforación en Combate (`RpgCombatHandler.java`)**:
  - Se eliminó el golpe crítico vanilla por caída; ahora los golpes críticos se activan según la **Probabilidad de Crítico** (`5%` base) y escalan con el **Daño Crítico** (`+50%` base).
  - La **Perforación** ignora proporcionalmente la armadura (`DamageContainer.Reduction.ARMOR`) y la **Resistencia %** del objetivo; todos los mobs reciben Perforación automática según la dificultad (**Pacífico 0%**, **Fácil 20%**, **Normal 45%**, **Difícil y Hardcore 70%**).
- **Ventana de Stats en Inventario y Cuadro de Vida en Forma Licántropa (`RpgClientHandler.java`, `SyncRpgStatsPayload.java`)**:
  - Añadida una ventana acoplable de **Estadísticas RPG** al inventario con botón `[Stats]`, sincronizada en tiempo real desde el servidor, además del comando `/wereworld stats`.
  - En forma licántropa, al mirar fijamente a una entidad viva (hasta 24 bloques), se muestra un cuadro flotante con su nombre, barra de vida y puntos de salud actuales.

### Fundidora Universal de Recursos (`FoundryBlockEntity.java`)
- Ahora la **Fundidora** acepta todas las recetas estándar de horno (`RecipeType.SMELTING`) que **no sean alimentos** (troncos → carbón vegetal, adoquín → piedra → piedra lisa, arena → cristal, arcilla → ladrillo, minerales, etc.) a **2.5× de velocidad** (`80 ticks` frente a `200` del horno estándar).
- Los **minerales brutos** (hierro, oro, cobre, plata, plomo y `#c:raw_materials`) fundidos en la Fundidora tienen probabilidad de producir **1 a 3 lingotes** por cada mineral bruto.
- Se habilitó también la fundición directa de **bloques de almacenamiento de minerales crudos** (`raw_iron_block`, `raw_gold_block`, `raw_copper_block`, `raw_silver_block`, `raw_lead_block`) para obtener directamente su bloque metálico a **2.5× de velocidad**.

### Bloque de Carbón Vegetal como Combustible Universal (`ModBlocks.java`)
- Se asignó el componente oficial `DataComponents.COOKING_FUEL` (`ContextIntProviders.COOKING_TIME_COAL_BLOCK`, 16,000 ticks / 80 objetos) al ítem de **Bloque de Carbón Vegetal (`wereworld:charcoal_block`)**, haciéndolo funcionar exactamente igual que el Bloque de Carbón vanilla tanto en hornos vanilla (Horno, Alto Horno, Ahumador, Vagoneta con Horno) y de otros mods como en la Fundidora y el Horno de Pan de WereWorld.

## [1.2.1] - 2026-11-20

### Bono de Nivel 25 en Árbol de Habilidades, Visión Nocturna Licántropa, Interfaces GUI para Estaciones y Corrección de Receta de Barriles
- **Árbol de Habilidades — Bono de Nivel 25 en Rama Control (`DominationHandler.java`, `LycanthropeScreen.java`, `GuideBookScreenOpener.java`)**:
  - Desbloquear el **Nivel 25 de la Rama Control** otorga la capacidad de **consumir cualquier alimento sin penalizaciones** (evita la penalización de Dieta Carnívora en alimentos no cárnicos y limpia efectos negativos alimenticios como Hambre, Veneno o Náusea), aportando exactamente la **mitad a la barra de hambre** mientras **conserva intacta la saturación**.
  - Registrado visualmente en la pestaña **Dominación** de `LycanthropeScreen` y documentado en el Grimorio Guía.
- **Visión Nocturna en Forma Licántropa (`LycanthropyManager.java`)**:
  - Mientras el jugador permanezca en forma licántropa (Común o Alfa), obtiene **Visión Nocturna** continua sin parpadeo (`400 ticks` renovados cada segundo), que se retira limpiamente al volver a forma humana.
- **Nuevas Interfaces / Menús (GUI) para Estaciones (`ModMenus.java`, `WereWorldClient.java`)**:
  - **Olla de Cocina (`CookingPotMenu.java`, `CookingPotScreen.java`, `CookingPotBlock.java`, `CookingPotBlockEntity.java`)**: 5 slots (Agua, Arroz, Ingredientes Extra, Cuencos y Salida), estado de fogata, indicador de agua, barra de progreso y contador de porciones/extras.
  - **Frasco de Cristal Grande (`LargeGlassJarMenu.java`, `LargeGlassJarScreen.java`, `LargeGlassJarBlock.java`, `LargeGlassJarBlockEntity.java`)**: 3 slots (Agua, Alimento de cultivo y Salida de Levadura Salvaje), etapa actual, probabilidad ambiental en tiempo real y barra de ciclo.
  - **Barril de Bebidas (`BeverageBarrelMenu.java`, `BeverageBarrelScreen.java`, `BeverageBarrelBlock.java`, `BeverageBarrelBlockEntity.java`)**: 5 slots (Agua, Base Miel/Azúcar, Levadura para Licor, Botellas y Salida), receta activa, barra de fermentación y botellas listas (complementando al Barril de Fermentación que ya poseía GUI).
  - En los 3 bloques, clic derecho normal abre su GUI y **Shift + clic derecho** conserva la interacción rápida directa; al romperse sueltan todo el contenido de sus slots.
- **Corrección de Colisión de Crafteo entre Barriles (`beverage_barrel.json`)**:
  - Se detectó que `beverage_barrel.json` y `fermentation_barrel.json` compartían exactamente el mismo patrón e ingredientes (`SWS / WBW / SWS`).
  - Se diferenció la receta de **Barril de Bebidas (`wereworld:beverage_barrel`)** a `PBP / SGS / PCP` (`P = #minecraft:planks`, `B = minecraft:barrel`, `S = wereworld:steel_ingot`, `G = minecraft:glass_bottle`, `C = minecraft:tripwire_hook`), permitiendo craftear ambos barriles sin conflicto en mesa de crafteo, JEI y Libro de Recetas.
- **Remake de Texturas de Alimentos, Cultivos, Plantas y Levaduras al Estilo Minecraft Vanilla (`16×16` JAPPA)**:
  - Convertidas y rediseñadas a pixel art `16×16` coherente con el estilo de plantas, cultivos y alimentos vanilla de Minecraft (eliminando las texturas `64×64` desentonadas):
    - **Cultivos y plantas**: `rice_stage0` a `rice_stage5` (estilo `wheat_stage` vanilla), `wolfsbane` (bloque e ítem, estilo flor silvestre vanilla), `rice_seeds`, `harvested_rice` (estilo `wheat`), `rice` y `wheat_flour` (estilo `sugar`).
    - **Panes y masas**: `artisan_bread`, `satiating_bread`, `dense_bread_roll`, `milk_bread_roll`, `sweet_bread_roll`, `tasty_bread_roll` y sus 4 versiones crudas (`raw_*`).
    - **Alimentos y carnes**: `cooked_rice_bowl` (sobre el `bowl.png` oficial de Minecraft 26.3), `fried_egg`, `roasted_cocoa_beans`, `cocoa_paste`, `raw_chocolate`, `chocolate`, `werewolf_meat` y `alpha_werewolf_meat`.
    - **Levaduras**: `wild_yeast`, `yeast_culture`, `fresh_yeast` y `brewer_yeast` en `16×16`.
- **Comportamiento del Mineral de Azufre (`data/wereworld/loot_table/blocks/sulfur_ore.json`)**:
  - Ajustada su loot table para comportarse igual que el mineral de Redstone vanilla de Minecraft 26.3: suelta **4 a 5 unidades de Polvo de Azufre (`wereworld:sulfur_dust`)** con bonificación uniforme de Fortuna (`uniform_bonus_count`, `bonusMultiplier: 1`), o el bloque `wereworld:sulfur_ore` únicamente al minar con Toque de Seda.
- **Actualización a Versión `1.2.1`**:
  - Actualizado `mod_version=1.2.1` en `gradle.properties`, traducciones bilingües (EN/ES) y generado el JAR único de producción [`E:\Mods neoforge\wereworld-1.2.1.jar`](file:///E:/Mods%20neoforge/wereworld-1.2.1.jar).

## [1.1] - 2026-11-20

### Evento Aleatorio: La Luna Roja (Red Moon), Estructuras (Cabaña de Cazadores y Calabozo de 5 Niveles), Jefe Final Nyxar, Wolfita Verdadera y Mejoras de QoL
- **Evento Aleatorio: La Luna Roja (`RedMoonManager.java`, `RedMoonClientHandler.java`, `SyncRedMoonPayload.java`, `ClientRedMoonData.java`)**:
  - Ocurre aleatoriamente cada **10 a 15 noches** en el Overworld, con una duración de un **ciclo completo de día y noche (`24,000 ticks`)** manteniendo la noche activa.
  - Visuales dedicados: textura de **Luna Llena Roja (`textures/environment/red_moon.png`)**, indicador HUD con temporizador restante, halo carmesí en pantalla y niebla nocturna teñida de rojo sangre.
  - Efectos jugables: **x3 aparición de licántropos salvajes** con **x2 estadísticas** (vida, ataque, armadura y velocidad), **x2 aparición de demás mobs hostiles**, **+3 niveles de Saqueo acumulables** con el Saqueo del arma equipada, y **x2 daño recibido por los jugadores** desde todas las fuentes.
  - Comandos administrativos añadidos: `/wereworld redmoon start` y `/wereworld redmoon stop`.
- **Mejora de QoL — Evasión de Wolfsbane (`WerewolfEntity.java`)**:
  - Los licántropos (normales y Alfas, excluyendo al Jefe Nyxar) ahora evitan activamente las flores `wereworld:wolfsbane` plantadas y huyen de jugadores que sostengan Wolfsbane en mano, imitando la huida de esqueletos ante lobos y creepers ante gatos/ocelotes.
- **Nuevo Mob y Estructura — Cazador y Cabaña de Cazadores (`HunterEntity.java`, `HunterRenderer.java`, `WereWorldStructureGenerator.java`)**:
  - Generación procedural de la **Cabaña de Cazadores** (Pino Oscuro, piedra, linternas de acero, mesa de extracción, cofre de suministros y 2 Cazadores).
  - El **Cazador (`wereworld:hunter`)** porta siempre **Armadura de Acero completa**, **Espada de Plata** y **Pociones de Resistencia Licántropa (Wolfsbane)** que bebe automáticamente en combate.
  - **Integración con Karma (`KarmaHandler.java`, `HunterEntity.java`)**: si el Karma del jugador es negativo (`< 0`), tanto los **Cazadores** como los **Golems de Hierro** son hostiles al jugador en todo momento hasta que su Karma vuelva a neutral (`>= 0`) o positivo.
- **Nueva Estructura y Jefe Final — Calabozo de Licántropos de 5 Niveles y "Nyxar, el Verdugo de Plata Maldita" (`NyxarBossEntity.java`, `NyxarBossRenderer.java`, `BossAndTrueWolfiteHandler.java`, `WereWorldStructureGenerator.java`)**:
  - Mazmorra subterránea procedural de **5 niveles** con licántropos normales, entre **4 y 8 Alfas** distribuidos en los niveles 1 a 4, cofres de botín y la gran arena carmesí en el 5º piso.
  - **Nyxar (`wereworld:nyxar_boss`)**: usa el modelo 3D multi-articulado `WerewolfModel` con una **skin carmesí dedicada (`nyxar_boss.png` 128x128)**, doble de vida de un Alfa, inmunidad total a la plata y **4 fases** (transición cada 30% de vida perdida):
    - **Fase 1 (`> 70%`)**: ataca a distancia e invoca licántropos con el **33%** de sus estadísticas originales.
    - **Fase 2 (`40%–70%`)**: aplica el nuevo efecto **Sangrado (`wereworld:bleeding`)** a todas las entidades en la arena excepto a sí mismo; acumula todo el daño recibido durante 10 segundos, lo detona al instante al finalizar y cura a Nyxar un **10%** del daño detonado.
    - **Fase 3 (`10%–40%`)**: inmune al daño a distancia (solo cuerpo a cuerpo), anula todos los proyectiles en vuelo y fija cooldown infinito en pociones arrojadizas, perlas del Ender y objetos lanzables/a distancia hasta terminar la fase.
    - **Fase 4 (`<= 10%`)**: elimina a todas las entidades salvo jugadores y Nyxar; las **mascotas (`TamableAnimal`) no mueren, pero su IA queda desactivada** hasta que muera el jugador o Nyxar; corroe un **10% de la durabilidad restante** de herramientas y armaduras equipadas (sin bajar de 1); llena la arena de fuego maldito que solo daña a jugadores y al Jefe.
  - Al morir, suelta el **Fragmento de Energía Arcana (`wereworld:arcane_energy_fragment`)**.
  - Comandos administrativos añadidos: `/wereworld structure cabin` y `/wereworld structure dungeon`.
- **Nuevo Mineral y Equipamiento Endgame — Wolfita Verdadera (`ModToolMaterials.java`, `ModArmorMaterials.java`, `ModBlocks.java`, `ModItems.java`, `BossAndTrueWolfiteHandler.java`, `SpecialGearHandler.java`)**:
  - Crafteable combinando `Lingote de Wolfita` + `Fragmento de Energía Arcana` -> **`Lingote de Wolfita Verdadera` (`wereworld:true_wolfite_ingot`)** y **`Bloque de Wolfita Verdadera` (`wereworld:true_wolfite_block`)**.
  - **Indestructibilidad Ambiental Total**: el Fragmento, Lingote, Bloque y todo el equipo de Wolfita Verdadera no pueden destruirse en lava, fuego, cactus, explosiones ni caer al vacío (se rescatan automáticamente).
  - **3x Durabilidad de Netherita** (`6093` en herramientas, multiplicador `111` en armadura), compatible con jugadores licántropos transformados y con texturas dedicadas de alta calidad tanto en inventario como en capas 3D equipadas (`equipment/true_wolfite.json`, `humanoid/true_wolfite.png`, `humanoid_leggings/true_wolfite.png`).
  - **Efecto de Set Completo — Depredador APEX (`wereworld:apex_predator`)**: dura indefinidamente mientras se vista el set completo y solo se remueve al recibir daño fatal: cancela la muerte, restaura **50% de vida máxima**, inflige **300% de su vida máxima** a todas las entidades hostiles en un radio de **50 bloques**, cura al jugador por el daño total aplicado, convierte el excedente sobre la vida máxima en **Absorción durante 10 minutos al 50% de efectividad** y aplica **Desbordamiento Arcano (`wereworld:arcane_overflow`)** durante **30 minutos**.
  - **Desbordamiento Arcano (Estado Global Persistente en `SavedData` `wereworld:arcane_overflow_state`)**: el temporizador de 30 minutos y el contador de muertes se almacenan a nivel de mundo (independientes de la entidad del jugador), impidiendo que morir, beber leche o reaparecer resetee el efecto o permita ciclar `Depredador APEX`; amplifica en un **+150%** cualquier pérdida real de durabilidad en herramientas y armaduras equipadas; en la 1ª muerte conserva el equipo de Wolfita Verdadera (1/1) y en la 2ª muerte (tanto en supervivencia normal como con `keepInventory`) aplica la reducción del **60% de la durabilidad total** sin caer jamás por debajo de 1 punto restante.
- **Corrección de Durabilidad y Compatibilidad Multi-Tag de Herramientas en Crafteo (`CraftingToolDurabilityHandler.java`, `minecraft:tags/item/`, `c:tags/item/`, `wereworld:processing_hoes`)**:
  - Se registraron todas las herramientas y armaduras de **Wolfita Verdadera** (`true_wolfite_sword/shovel/pickaxe/axe/hoe/helmet/chestplate/leggings/boots`) en los tags oficiales `minecraft:hoes`, `swords`, `pickaxes`, `axes`, `shovels`, `head_armor`, `chest_armor`, `leg_armor`, `foot_armor`, `trimmable_armor` y `c:tools/hoe` (asegurando compatibilidad total con encantamientos, recetas y otros mods).
  - Se creó el tag compuesto `#wereworld:processing_hoes` (que unifica `#minecraft:hoes`, `#c:tools/hoe`, `#c:tools/hoes` y `#forge:tools/hoes`) para [rice_manual_processing.json](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/data/wereworld/recipe/rice_manual_processing.json), garantizando compatibilidad con cualquier azada vanilla, de WereWorld o de mods externos.
  - Al procesar **Arroz (`wereworld:rice`)** u otros alimentos de WereWorld usando herramientas con durabilidad en la mesa de crafteo o el inventario 2×2, la herramienta ya **no se consume ni desaparece**: ahora descuenta **1 punto de durabilidad** por crafteo y permanece en la cuadrícula (compatible con clic normal, Shift+clic en lote, JEI y Libro de Crafteo Vanilla), rompiéndose únicamente cuando su durabilidad llega a 0.
- **Corrección de Loot Tables de Minerales en Formato Nativo 26.3 (`data/wereworld/loot_table/blocks/*_ore.json`)**:
  - Migradas las loot tables de `silver_ore`, `deepslate_silver_ore`, `lead_ore`, `deepslate_lead_ore` y `sulfur_ore` al esquema nativo de Minecraft 26.3 (`"condition": "minecraft:tool/can_silk_touch"` y `"modifier"` con `set_count` antes de `apply_bonus` Fortuna y `explosion_decay`).
  - Garantizado que al minar sin Toque de Seda suelten siempre su versión cruda (`raw_silver`, `raw_lead`, `sulfur_dust`) y únicamente con Toque de Seda suelten el bloque de mineral; añadido `true_wolfite_block` a `mineable/pickaxe` y `needs_diamond_tool`.
- **Corrección de Texturas Animadas de Wolfita Verdadera e Iconos de Efectos (`textures/item/true_wolfite_*.png.mcmeta`, `textures/block/true_wolfite_block.png.mcmeta`, `textures/mob_effect/`)**:
  - Se añadieron los metadatos de animación `.png.mcmeta` faltantes para los 10 ítems y el bloque de **Wolfita Verdadera** (`16x256` y `64x1024`), corrigiendo el estiramiento visual de frames en el inventario y dotándolos de una paleta obsidiana-violeta-arcana animada propia.
  - Se rediseñaron las capas 3D equipadas ([humanoid/true_wolfite.png](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/textures/entity/equipment/humanoid/true_wolfite.png) y [humanoid_leggings/true_wolfite.png](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/textures/entity/equipment/humanoid_leggings/true_wolfite.png)) con biseles metálicos de alto contraste nivel Netherita, ribetes dorados, núcleo pectoral arcano y runas brillantes en casco, hombreras, espalda, rodilleras y botas.
  - Se añadieron los iconos `18x18` faltantes en `textures/mob_effect/` para **Sangrado (`bleeding.png`)**, **Depredador APEX (`apex_predator.png`)** y **Desbordamiento Arcano (`arcane_overflow.png`)**.
- **Localización, Recetas, Libro Guía y Compilación `1.1`**:
  - Traducciones completas en `en_us.json`, `es_es.json` y `es_mx.json`, recetas de crafteo/herrería + avances de Libro de Recetas Vanilla + tooltips JEI, y 6 nuevas páginas en el Grimorio Guía oficial (ahora **30 páginas** en Español e Inglés).
  - Actualizado `mod_version=1.1` en `gradle.properties` y generado el JAR único de producción [`E:\Mods neoforge\wereworld-1.1.jar`](file:///E:/Mods%20neoforge/wereworld-1.1.jar).

## [1.02] - 2026-11-20

### Generación Natural Completa de Minerales, Plantas y Mobs, Compatibilidad JEI / Libro de Recetas Vanilla y Sistema de Retrogeneración (Retrogen)
- **Generación Natural de Minerales en Overworld y Nether (`worldgen/feature/`, `worldgen/placed_feature/`, `neoforge/biome_modifier/`)**:
  - Se implementaron las features y modificadores de bioma faltantes en formato nativo Minecraft 26.3 para todos los minerales del mod:
    - **Plata (`ore_silver`, `ore_silver_placed`)**: 9 vetas/chunk de tamaño 8 en piedra y pizarra profunda (`Y = -48` a `48`).
    - **Plomo (`ore_lead`, `ore_lead_placed`)**: 11 vetas/chunk de tamaño 9 en piedra y pizarra profunda (`Y = -56` a `56`).
    - **Azufre (`ore_sulfur`, `ore_sulfur_placed`, `ore_sulfur_nether_placed`)**: 8 vetas/chunk en profundidades del Overworld (`Y = -60` a `32`) y 10 vetas/chunk en el Nether (`Y = 10` a `117`).
  - Registrados mediante `add_overworld_ores.json` (`#minecraft:is_overworld`) y `add_nether_ores.json` (`#minecraft:is_nether`) en la fase `underground_ores`.
- **Generación Natural de Mobs y Reglas de Aparición (`WereWorld.java`, `add_werewolf_spawns.json`, `has_werewolves.json`)**:
  - Se registraron las reglas oficiales de spawn (`RegisterSpawnPlacementsEvent`) con `SpawnPlacementTypes.ON_GROUND` y `Monster::checkMonsterSpawnRules` para `wereworld:werewolf` y `wereworld:alpha_werewolf`.
  - Se creó el modificador de bioma `neoforge:add_spawns` (`add_werewolf_spawns.json`) con formato 26.3 (`type`, `weight`, `count`) para el tag `#wereworld:has_werewolves` (taigas, bosques, bosques oscuros, arboledas y Bosque de Pinos Oscuros).
- **Obtención Natural de Plantas (`wolfsbane` y `rice_seeds`)**:
  - Verificada la generación natural de **Wolfsbane** (`add_wolfsbane.json`) en bosques, taigas, prados, llanuras y pantanos.
  - Se añadió obtención natural de **Semillas de Arroz (`wereworld:rice_seeds`)** con un 8% de probabilidad al cortar hierba y helechos silvestres (`BlockEvent.BreakEvent`) sin tijeras, haciéndolas accesibles en supervivencia en mundos nuevos y existentes.
- **Compatibilidad Total con JEI y Libro de Crafteo Vanilla (`data/wereworld/recipe/`, `data/wereworld/advancement/recipes/`)**:
  - Se auditaron las **140 recetas** del mod, corrigiendo el campo `"category"` faltante en 14 recetas de madera de Pino Oscuro (`building` / `redstone` / `misc`) para clasificación exacta en JEI y Libro de Recetas.
  - Se generaron los **140 avances de desbloqueo de recetas** (`data/wereworld/advancement/recipes/...`) en el formato canónico de Minecraft 26.3 para que cada receta de WereWorld se desbloquee automáticamente en el Libro de Crafteo Vanilla al obtener sus ingredientes.
- **Sistema de Retrogeneración Automática y Manual para Zonas Ya Exploradas (`WereWorldRetrogenHandler.java`, `Config.java`, `ModCommands.java`)**:
  - Implementado un sistema de **Retrogen seguro y sin lag** basado en `SavedData` (`wereworld:retrogen_v1`) con procesamiento por cola (`2` chunks/tick en `LevelTickEvent.Post`):
    - Al cargar chunks ya explorados que carezcan de minerales del mod, inyecta automáticamente vetas naturales de Plata, Plomo y Azufre reemplazando únicamente roca natural (`STONE_ORE_REPLACEABLES`, `DEEPSLATE_ORE_REPLACEABLES`, `NETHERRACK`), sin afectar jamás construcciones de jugadores.
    - En superficie de biomas compatibles con `#wereworld:has_wolfsbane`, genera parches naturales de flores de Wolfsbane si no existían en el chunk.
  - Configurable mediante `retrogenEnabled` y `retrogenVersion` en `Config.java`, más el comando administrativo `/wereworld retrogen [radio]` (1 a 8 chunks) para regenerar manualmente un área al instante.
- **Reglas de Obtención y Recetas de Estaciones Personalizadas en Tooltips y Libro Guía (`LycanthropeHudOverlay.java`, `GuideBookScreenOpener.java`)**:
  - Se añadieron **24 tooltips informativos bilingües (EN/ES)** visibles tanto en el inventario vanilla como al pasar el cursor en **JEI**, explicando exactamente cómo obtener ítems que no se craftean en mesa normal: cadena completa de levaduras (Frasco Grande de Vidrio -> Barril de Fermentación en Oxigenación y Fermentación con calor a 3–5 bloques), licores del Barril de Bebidas (Hidromiel, Licor Puro, Destilación y Alcohol Antiséptico), Mesa de Procesamiento (harina, arroz, pasta de cacao), Fundidora (acero, galena, wolfita), Mesa de Extracción, Olla de Cocina, semillas de arroz, Wolfsbane y alturas de minería.
  - Se amplió el Grimorio Guía oficial a **24 páginas** (en Español e Inglés) añadiendo dos páginas dedicadas a **Cultivo de Levaduras** y **Barril de Bebidas**.
- **Actualización a Versión `1.02`**:
  - Actualizado `mod_version=1.02` en `gradle.properties` y generado el JAR único [`E:\Mods neoforge\wereworld-1.02.jar`](file:///E:/Mods%20neoforge/wereworld-1.02.jar).

## [1.01] - 2026-11-19

### Lanzamiento y Revisión Final Versión 1.01
- **Actualización de Versión a `1.01` (`gradle.properties`, `README.md`, `neoforge.mods.toml`)**:
  - Se incrementó el identificador de versión oficial del mod a **`1.01`**, generando el artefacto único de producción [`E:\Mods neoforge\wereworld-1.01.jar`](file:///E:/Mods%20neoforge/wereworld-1.01.jar) y eliminando el archivo anterior `wereworld-1.0.0.jar`.
  - Revisión integral de integridad de compilación (`clean build`), recursos, texturas (`128x128` y `64x64`), animaciones multi-articuladas (respiración 3D en reposo, carrera apoyada en 4 extremidades, alimentación y masticación a dos manos, zarpazo doble) y localización bilingüe completa (300 claves en Español e Inglés).

### Animación de Alimentación y Masticación a Dos Manos para Licántropos y Jugador Transformado
- **Cinemática de Comer a Dos Manos y Masticar (`WerewolfModel.java`, `WerewolfRenderState.java`)**:
  - Cuando un licántropo o jugador transformado consume alimentos (`state.isEating`), ejecuta una animación dedicada de alimentación feral:
    - **Sujeción a Dos Manos**: Ambos brazos (`rightArm`, `leftArm`), antebrazos (`rightForearm`, `leftForearm`) y manos con garras (`rightHand`, `leftHand`) convergen simétricamente hacia el centro del pecho y frente al hocico formando una cuna con ambas zarpas.
    - **Movimiento de Mordida y Masticación**: La cabeza se inclina sobre las manos y realiza un cabeceo rítmico de mordida con desgarre lateral (`tearSide`), mientras la mandíbula articulada (`jaw`) se abre y cierra vigorosamente (`0.05` a `0.57` rad) masticando el alimento y las orejas se relajan lateralmente.
- **Posicionamiento del Alimento entre Ambas Zarpas (`WereWorldClient.java`)**:
  - En `submitHeldItem`, al detectar `isEating`, el ítem de comida renderizado se desplaza hacia el eje central entre las dos palmas con garras justo frente a las fauces del licántropo.
- **Alimentación Salvaje en Licántropos y Alfas (`WerewolfEntity.java`, `WerewolfRenderer.java`, `AlphaWerewolfRenderer.java`)**:
  - Se añadió el dato sincronizado `DATA_EAT_TICKS` en `WerewolfEntity`: al abatir a una presa, el licántropo devora y mastica con ambas manos durante 3 segundos (60 ticks), reproduciendo sonidos de masticación y regenerando salud.

### Localización de Mensajes de Chat al Transformarse y Persistencia de Licántropos al Matar al Jugador
- **Localización Dinámica de Mensajes de Chat y Eventos (`LycanthropyManager.java`, `WerewolfEntity.java`, `LycanthropyInfectionEffect.java`, `LycanthropyInfectionHandler.java`, `ModCommands.java`, `LycanthropeMenu.java`, `SpecialGearHandler.java`, `KarmaHandler.java`, `DominationHandler.java`, `LycanthropeHudOverlay.java`)**:
  - Se reemplazaron todos los mensajes de sistema fijos (`Component.literal`) enviados al chat durante la infección, transformación, cambio de forma (`V`), evolución a Alfa, rechazos de armadura, efectos alquímicos y HUD por claves de traducción (`Component.translatable("message.wereworld.*")` y `hud.wereworld.*`).
  - Se añadieron las **49 nuevas claves de mensajes de chat y HUD** en [`en_us.json`](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/lang/en_us.json), [`es_es.json`](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/lang/es_es.json) y [`es_mx.json`](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/lang/es_mx.json) (alcanzando **300 claves sincronizadas**), de modo que si el juego está en inglés todos los mensajes de transformación y combate aparecen en inglés.
- **Corrección de Desaparición de Licántropos tras Matar al Jugador (`WerewolfEntity.java`, `WereWorldClient.java`)**:
  - **Causa raíz identificada**: Al transformarse por primera vez, el jugador es teletransportado a ~100–130 bloques del punto de aparición del mundo (`World Spawn`). Cuando un licántropo mataba al jugador en esa zona (>128 bloques del `World Spawn`) y el jugador moría/reaparecía en el spawn, el método vanilla `Mob.checkDespawn()` ejecutaba `this.discard()` inmediatamente al superar el radio estándar de 128 bloques porque `removeWhenFarAway` devolvía `true`.
  - **Solución**: Se activó `this.setPersistenceRequired()` y se sobrescribió `removeWhenFarAway(double)` devolviendo `false` en `WerewolfEntity` (y por herencia en `AlphaWerewolfEntity`), garantizando que los licántropos nunca desaparezcan cuando maten al jugador o cuando este reaparezca lejos. Además, se añadió la rotación de caída de muerte (`state.deathTime`) en el renderizado 3D del jugador licántropo.

### Animación de Respiración Torácica 3D, Galope Cuadrúpedo en Persecución y Modelo 3D Fiel en el Jugador
- **Respiración Física en 3D y Micro-Movimientos en Reposo (`WerewolfModel.java`)**:
  - **Expansión y Contracción Real del Pecho (`chest.xScale`, `yScale`, `zScale` y `body.xScale`, `zScale`)**: En estado de reposo, la caja torácica y el abdomen/diafragma se expanden y contraen físicamente en los tres ejes con cada inhalación y exhalación.
  - **Movimientos Sutiles en Reposo**: Los hombros y brazos se elevan y abren levemente al llenarse los pulmones, los antebrazos y garras flexionan suavemente, la cabeza y la mandíbula acompañan el jadeo respiratorio, las orejas tienen micro-rotaciones independientes de alerta y la cola articulada describe una ondulación continua en dos segmentos.
- **Carrera Cuadrúpeda en 4 Extremidades durante Persecución (`WerewolfModel.java`, `WerewolfRenderState.java`)**:
  - Al perseguir a una presa o esprintar (`isFeralSprint`), el licántropo deja de correr erguido como un bloque rígido y desciende dinámicamente para **apoyarse e impulsarse sobre sus cuatro extremidades**:
    - El abdomen y el pecho se inclinan hacia el suelo con flexión y extensión espinal por cada zancada de galope.
    - La cabeza compensa el ángulo hacia arriba manteniendo la mirada fija en la presa con las fauces entreabiertas.
    - Los brazos delanteros (`arm` -> `forearm` -> `hand`) se extienden hacia el suelo con un ciclo de galope rotatorio lupino, flexionando los codos al levantar la zarpa y apoyando las manos con garras en tierra al empujar en sincronía opuesta con las patas traseras digitígradas.
    - La cola se alinea horizontalmente hacia atrás actuando como timón y contrapeso dinámico.
- **Aplicación Fiel del Modelo 3D, Dimensiones y Texturas al Jugador Licántropo (`WereWorldClient.java`)**:
  - En `RenderPlayerEvent.Pre`, cuando el jugador está transformado en licántropo (común o Alfa), ahora se reemplaza el modelo cúbico básico de Steve por el **`WerewolfModel` 3D multi-articulado completo (128x128)** con las texturas `werewolf.png` / `alpha_werewolf.png`, respetando exactamente las dimensiones (`1.0x` común / `1.5x` Alfa), la respiración del pecho en reposo, el galope apoyado en las 4 extremidades al esprintar, el zarpazo doble al atacar y el renderizado de objetos/armas sujetados directamente en sus manos con garras (`translateToHand`).

### Rediseño Anatómico Multi-Articulado de Licántropos, Texturas HD Fieles a Arte Conceptual y Cinemática Avanzada
- **Nuevo Esqueleto Multi-Articulado para Animaciones Complejas (`WerewolfModel.java`)**:
  - Se rediseñó la geometría de los licántropos (15 huesos articulados y 20 volúmenes anatómicos en lienzo `128x128` sin solapamientos UV) siguiendo las proporciones del modelo conceptual:
    - **Torso en V y Joroba Lupina (`body` -> `chest`)**: Cintura muscular compacta conectada a un pecho pectoral masivo (`17x13x11`), coronado por una joroba de pelaje erizado (`15x12x10`) y collar de mechones puntiagudos bajo el cuello (`13x5x5`).
    - **Cabeza Adelantada con Mandíbula y Orejas Articuladas (`head` -> `jaw`, `right_ear`, `left_ear`)**: Cráneo posicionado hacia adelante respecto a la joroba, mechones laterales prominentes en las mejillas (`12x5x6`), hocico fruncido con colmillos superiores, mandíbula inferior independiente que se abre al gruñir/atacar y orejas puntiagudas inclinadas hacia atrás con movimiento reactivo.
    - **Brazos en 3 Segmentos (`right_arm`/`left_arm` -> `forearm` -> `hand`)**: Hombreras de pelaje erizado, bíceps musculosos con venas marcadas, articulación de codo hacia antebrazos pesados con grilletes metálicos rotos en las muñecas y manos con garras curvas.
    - **Piernas Digitígradas Reales en 3 Segmentos (`leg` -> `shin` -> `foot`)**: Muslos inclinados hacia adelante con vendas de tela desgastada, corvejón/canilla angulado hacia atrás con vendajes de tobillo y zarpas lupinas con garras sobre el suelo.
    - **Cola en 2 Segmentos (`tail` -> `tail_tip`)**: Cola tupida con movimiento secundario desfasado de contrapeso.
- **Sistema de Estado y Animación Procedural Multicapa (`WerewolfRenderState.java`, `WerewolfRenderer.java`, `AlphaWerewolfRenderer.java`)**:
  - Extracción en tiempo real de `attackTime`, `hurtProgress`, `isAggressive`, `isOnGround`, `verticalVelocity` y campos preparados para animaciones especiales (`specialAnimId`, `specialAnimProgress`).
  - Animaciones de respiración torácica, jadeo mandibular, rotación de orejas en combate, flexión realista de rodillas/corvejones y codos al caminar/correr, reacción de dolor al impacto y ataque de **zarpazo doble brutal** al golpear.
- **Nuevas Texturas Basadas en Arte Conceptual (`werewolf.png`, `alpha_werewolf.png`, `werewolf_player_skin.png`, `alpha_werewolf_player_skin.png`)**:
  - Pelaje azul pizarra oscuro (`#1A232D` a `#566C82`), mechones gris ceniza/plata en mejillas y collar del cuello, piel gris piedra musculosa expuesta en pectorales, abdominales y bíceps venosos, ojos ámbar brillantes, grilletes metálicos remachados en las muñecas y vendas de tela desgastada en muslo y canillas.

## [1.0.0] - 2026-11-18

### Limpieza de Compilaciones y Preparación de JAR de Producción
- **Depuración de Artefactos Redundantes**:
  - Se eliminaron las copias intermedias y duplicadas del JAR en el directorio de desarrollo (`WereWorld/wereworld-1.0.0.jar` y `WereWorld/run/mods/wereworld-1.0.0.jar`), así como archivos temporales de texturas.
  - Se ejecutó una compilación limpia desde cero (`./gradlew.bat clean build -x test`), reconstruyendo el empaquetado final sin rastros de caché obsoleto.
- **Distribución de JAR Único de Producción**:
  - Se dejó un único archivo JAR final fuera del entorno de desarrollo: [`E:\Mods neoforge\wereworld-1.0.0.jar`](file:///E:/Mods%20neoforge/wereworld-1.0.0.jar), listo para ser copiado directamente a la carpeta `mods` de cualquier instalación de Minecraft 26.3 con NeoForge.

### Validación Integral y Sincronización Bilingüe (Español e Inglés)
- **Localización Completa de Idiomas (`en_us.json`, `es_es.json`, `es_mx.json`)**:
  - Se verificaron y sincronizaron los **251 identificadores y claves del mod** asegurando cobertura total del 100% en español e inglés sin claves faltantes ni textos sin traducir.
  - **Bloques y Metales**: Traducción precisa de toda la gama de plata, plomo, azufre, acero, galena, wolfita, bloques decorativos, puertas, trampillas, faroles y minerales de pizarra profunda (`block.wereworld.*` e `item.wereworld.*`).
  - **Herramientas y Armaduras**: Traducción de sets completos de plata, acero, galena y wolfita (espadas, picos, hachas, palas, azadas, cascos, petos, grebas y botas).
  - **Alquimia y Pociones**: Cobertura exhaustiva de pociones normales, arrojadizas, persistentes y flechas con efecto (resistencia a la licantropía en grados normal, largo, fuerte y ultra; veneno de plata; camuflaje canino; infección de licantropía e infección rápida).
  - **Efectos de Estado**: Nombres localizados para inmunidad antiséptica, purificación ardiente, camuflaje canino, canalización canina, conexión lunar, saciado, embriaguez de hidromiel, aflicción de wolfsbane y agotamiento de purificación.
  - **Cocina y Gastronomía**: Arroz, levaduras (fresca, cervecera, salvaje, cultivo), harinas, bollos densos, dulces, de leche y sabrosos, panes artesanales, chocolates y cortes de carne (licántropo y alfa).
  - **Mobiliario y Contenedores**: Fundición, mesa de extracción, mesa de procesamiento de alimentos, horno de pan, barril de fermentación y barril de bebidas (`container.wereworld.*`).
  - **Entidades y Bestiario**: Hombre lobo, licántropo alfa y sus respectivos huevos generadores.
- **HUD y Tooltips Dinámicos Localizados (`LycanthropeHudOverlay.java`)**:
  - Reemplazo de cadenas literales fijas por `Component.translatable`:
    - `hud.wereworld.alpha`: "🐺 Licántropo Alfa [BESTIA]" / "🐺 Alpha Werewolf [BEAST]"
    - `hud.wereworld.savage`: "🐺 Licántropo Salvaje [BESTIA]" / "🐺 Feral Werewolf [BEAST]"
    - `hud.wereworld.human`: "◆ Forma Humana (Licántropo)" / "◆ Human Form (Werewolf)"
    - `hud.wereworld.feral_smell`: "🐺 OLFATO FERAL: %s presas [200m]" / "🐺 FERAL SCENT: %s prey [200m]"
    - `tooltip.wereworld.food_hunger`, `tooltip.wereworld.food_saturation` y desglose de curación del Pan Dulce (`tooltip.wereworld.sweet_bread_*`).
- **Soporte Bilingüe Nativo en el Libro Guía (`GuideBookScreenOpener.java`)**:
  - Se implementó detección automática de idioma del cliente de Minecraft (`Minecraft.getInstance().getLanguageManager().getSelected()`).
  - Si el cliente está configurado en español (`es_es`, `es_mx` o variantes), el grimorio despliega las 22 páginas en español con redacción literaria cuidada.
  - Si el cliente está configurado en inglés u otro idioma, despliega las 22 páginas adaptadas fielmente al inglés respetando las dimensiones y límites de líneas sin desbordamiento.

### Corrección de Textura y Paginación del Libro Guía, y Generación Natural de Wolfsbane en Todos los Biomas
- **Resolución de Ciclo de Ordenación de Features en Worldgen (`dark_pine_forest.json`, `FeatureSorter`)**:
  - Solucionada la excepción crítica `IllegalStateException: Feature order cycle found, involved sources: [wereworld:dark_pine_forest]` al generar chunks en el mundo.
  - La causa residía en que `wereworld:wolfsbane_border_patch` estaba declarado directamente en la posición intermedia del paso `vegetal_decoration` en `dark_pine_forest.json` y a su vez inyectado al final por el Biome Modifier `add_wolfsbane.json`, generando un conflicto de orden topológico circular frente a los biomas vanilla.
  - Se retiró la entrada redundante de `dark_pine_forest.json`, permitiendo que el modificador de NeoForge inyecte la feature de forma consistente y unificada al final de la decoración vegetal en todos los biomas seleccionados sin ciclos.
- **Corrección de Textura del Libro Guía (`assets/wereworld/items/guide_book.json`)**:
  - Creado el archivo de definición de ítem requerido por la arquitectura de renderizado de Minecraft 26.3 (`assets/wereworld/items/guide_book.json`), el cual apunta al modelo `wereworld:item/guide_book`.
  - Diseñada una textura detallada de 16x16 píxeles en arte pixelado para `guide_book.png` con encuadernación en cuero envejecido, cantoneras de oro reforzado, cinta marcapáginas carmesí y emblema de lobo argenta en relieve central.
  - Se eliminó por completo el cuadro de textura faltante violeta/negro en el inventario creativo y en la mano del jugador.
- **Eliminación de Anotación `@OnlyIn` y Ajuste de Invocación de Pantalla (`GuideBookScreenOpener.java`)**:
  - Se eliminó la anotación `@OnlyIn(Dist.CLIENT)` que activaba la pantalla de advertencia emergente de NeoForge (`OnlyInWarningsHandler: The mod wereworld uses the @OnlyIn annotation; the runtime member-stripping behaviour of this annotation is no longer present`).
  - Se sustituyó la invocación forzada de `Minecraft.getInstance().setScreenAndShow(...)` por la invocación canónica `Minecraft.getInstance().gui.setScreen(...)` con verificación de nulidad de cliente.
- **Rediseño Completo de Paginación del Libro Guía (`GuideBookScreenOpener.java`)**:
  - Reestructurado el grimorio oficial en **22 páginas dedicadas, limpias y sin cortes de texto**:
    - Se limitó cada página a un máximo estricto de 7 a 9 líneas de texto legible con espaciado óptimo, respetando el límite vertical de 14 líneas de `BookViewScreen` de Minecraft para evitar cualquier truncamiento.
    - Se eliminó la línea divisoria larga (`§8═══════════════`) que provocaba un salto de línea doble accidental al exceder el ancho de página (114 px).
    - Se formatearon las oraciones en saltos de línea de 14 a 18 caracteres de ancho, asegurando que cada página ocupe entre 8 y 10 líneas verticales totales (muy por debajo del límite de 14 líneas de `BookViewScreen`), garantizando un margen inferior limpio sin ningún texto cortado.
      - *Pág. 1*: Bienvenida y Crónicas de la Luna.
      - *Pág. 2*: La Infección de Sangre.
      - *Pág. 3*: Cura y Prevención.
      - *Pág. 4*: Forma Humana.
      - *Pág. 5*: Forma Bestia y Bonos Ferales.
      - *Pág. 6*: Menú de Licantropía (Tecla `H`).
      - *Pág. 7*: Senda de Control y Humanidad.
      - *Pág. 8*: Senda Salvaje y Robo de Vida.
      - *Pág. 9*: Karma: El Protector (+200).
      - *Pág. 10*: Karma: El Depredador (-200).
      - *Pág. 11*: Bestiario: Hombre Lobo Común.
      - *Pág. 12*: Bestiario: Hombre Lobo Alfa (Colosal).
      - *Pág. 13*: Bosque de Pinos Oscuros.
      - *Pág. 14*: Wolfsbane (Acónito) y Generación.
      - *Pág. 15*: La Plata Sagrada (Daño x2.5).
      - *Pág. 16*: Plomo y Azufre.
      - *Pág. 17*: Metalurgia del Acero (-30% explosiones).
      - *Pág. 18*: La Sagrada Wolfita (Anti-empuje).
      - *Pág. 19*: Gastronomía Feral y Pico de Azúcar.
      - *Pág. 20*: Alquimia y Destilería de Licores.
      - *Pág. 21*: Instintos de Caza (Viñeta, Olfato y Brillo 200m).
      - *Pág. 22*: Controles y Asignación de Teclas (`V`, `H`).
- **Generación Natural de Wolfsbane en Todos los Biomas Forestales y Templados**:
  - **Inyección por Biome Modifier de NeoForge (`data/wereworld/neoforge/biome_modifier/add_wolfsbane.json`)**:
    - Implementado el modificador oficial `neoforge:add_features` en el paso `vegetal_decoration` para inyectar `wereworld:wolfsbane_border_patch` dinámicamente en el generador de mundos.
  - **Tag de Biomas Habitables para Wolfsbane (`data/wereworld/tags/worldgen/biome/has_wolfsbane.json`)**:
    - Configurado para generar parches de Acónito en:
      - Bosques: `#minecraft:is_forest` (Bosque estándar, Bosque Oscuro, Bosque de Abedules, Bosque Floral).
      - Taigas: `#minecraft:is_taiga` (Taiga clásica, Taiga de Pinos Antiguos, Taiga Nevada).
      - Montañas y praderas: `minecraft:meadow`, `minecraft:grove`, `minecraft:cherry_grove`.
      - Zonas húmedas: `minecraft:swamp`, `minecraft:mangrove_swamp`.
      - Llanuras: `minecraft:plains`, `minecraft:sunflower_plains`.
      - Bioma mod: `wereworld:dark_pine_forest`.
  - **Corrección de Predicado en `wolfsbane_border_patch.json`**:
    - Sustituido el predicado incorrecto `minecraft:matching_block_tag` con tag `minecraft:air` (inexistente en vanilla) por el predicado canónico `minecraft:would_survive` para el bloque `wereworld:wolfsbane`.
    - Ahora el generador verifica correctamente que el suelo sea tierra, pasto o podzol y que el bloque esté libre, permitiendo la aparición prolífica de flores Wolfsbane en racimos naturales de 16 flores por parche con probabilidad de 1 en 4 chunks.
- **Ajuste de Metadatos y Logo (`neoforge.mods.toml`)**:
  - Declarado el atributo oficial `logoFile="wereworld_logo.png"` en `neoforge.mods.toml` para que el gestor de recursos y la lista de mods muestren el emblema oficial de WereWorld.

### Telemetría de Saturación, Tooltips Nutricionales, Pan Dulce y Libro Guía Oficial
- **Telemetría General de Saturación sobre la Barra de Hambre (`LycanthropeHudOverlay.java`)**:
  - Implementada una función universal disponible para todos los jugadores en modo Supervivencia/Aventura.
  - Muestra un **resaltado dorado brillante** sobre los muslos de hambre saturados (estilo AppleSkin).
  - Incluye un indicador numérico en tiempo real sobre la barra de hambre: `§6⚡ §eX.X` (mostrando el nivel exacto de saturación disponible en cada momento).
- **Tooltips Nutricionales de Alimentos (`LycanthropeHudOverlay.java`, `ItemTooltipEvent`)**:
  - Al pasar el cursor sobre cualquier alimento, se despliega información detallada:
    - Hambre restaurada: `§6🍖 Hambre: +X (Y.Y muslos)`.
    - Saturación restaurada: `§e⚡ Saturación: +Z.Z`.
  - **Especial para el Pan Dulce (`SweetBreadRollItem`)**:
    - Detalla la mecánica de *Pico de Azúcar*: calcula dinámicamente según la saturación actual del jugador y la del pan dulce cuántos corazones exactos curará de forma instantánea (`§c❤ Curación al consumir: +X.X corazones (Y.Y PV)`).
- **Libro Guía Oficial de WereWorld (`GuideBookItem.java`, `GuideBookScreenOpener.java`)**:
  - Añadido el ítem oficial `wereworld:guide_book` ("Guía de WereWorld").
  - Textura dedicada creada con encuadernación en cuero oscuro, hojas de oro y emblema de lobo argenta con ojos carmesí.
  - Abre una interfaz de libro nativa de Minecraft (`BookViewScreen`) con **13 páginas completas** de información interactiva:
    - *Pág. 1*: Prólogo y Bienvenida.
    - *Pág. 2*: La Maldición de la Sangre e Infección.
    - *Pág. 3*: Formas y Transformación (Humano vs Bestia, tecla `V`).
    - *Pág. 4*: Sendas de Poder (Control vs Salvaje, menú `H`).
    - *Pág. 5*: El Sistema de Karma (Protector vs Depredador).
    - *Pág. 6*: Bestiario de Hombres Lobo y Hombres Lobo Alfa.
    - *Pág. 7*: Bioma del Bosque de Pinos Oscuros.
    - *Pág. 8*: Botánica del Wolfsbane y Elaboración de Elixires.
    - *Pág. 9*: Metales Sagrados: Plata y Plomo.
    - *Pág. 10*: Metalurgia del Acero y Resistencia a Explosiones.
    - *Pág. 11*: Wolfita: El Metal Divino Exclusivo de Licántropos.
    - *Pág. 12*: Cocina Feral y Efecto Pico de Azúcar.
    - *Pág. 13*: Visión de Bestia, Olfato Feral (200m) y Telemetría.
  - Receta de crafteo sin forma: 1 Libro (`minecraft:book`) + 1 Wolfsbane (`wereworld:wolfsbane`).
  - **Corrección de Formato de Receta de Crafteo (`guide_book.json`)**: Adaptada la lista de ingredientes a la especificación estricta de códecs de recetas de Minecraft 26.3 (`["minecraft:book", "wereworld:wolfsbane"]`), solucionando la excepción `IllegalStateException: List is too short: 0, expected range [1-9]` al cargar el registro de recetas durante el arranque del mundo.
  - Añadido a la pestaña creativa oficial de WereWorld al principio de la lista.


### Skin de Primera Persona, Corrección de Hotbar, Ajustes Anti-Superposición e Inventario Temático
- **Skin Feral de Primera Persona (`WereWorldClient.java`, `RenderArmEvent`)**:
  - Implementada la suscripción a `RenderArmEvent` de NeoForge.
  - Al transformarse en licántropo o licántropo alfa, la mano y brazo en vista de primera persona cambian de inmediato a la skin oficial de bestia (`werewolf_player_skin.png` / `alpha_werewolf_player_skin.png`).
  - Se anula la renderización de la manga/ropa del jugador humano vanilla, mostrando garras y pelaje auténticos de licántropo al sostener objetos, interactuar o atacar con la mano vacía.
- **Prevención Inteligente de Superposición y Opciones de Ajuste de HUD (`Config.java`, `LycanthropeHudOverlay.java`)**:
  - Resuelto el solapamiento visual entre el panel de estadísticas y el banner de Olfato Feral en escalas de interfaz grandes o monitores compactos.
  - Modo `AUTO`: Calcula dinámicamente el ancho y posición central; si el banner colisionaría con el panel de estadísticas izquierdo, se acopla automáticamente debajo del mismo en perfecta alineación.
  - Nuevas opciones de configuración en `Config.java` (`hud`):
    - `hudStatsX` y `hudStatsY`: Coordenadas de posición del panel de estadísticas.
    - `hunterBannerMode`: Modos disponibles (`AUTO`, `TOP_CENTER`, `BELOW_STATS`, `TOP_RIGHT`, `OFF`).
    - `hunterBannerY`: Posición vertical del banner cuando no está acoplado bajo el panel.
- **Rediseño Estético de Hotbar Feral (`LycanthropeHudOverlay.java`)**:
  - Eliminado el recuadro amarillo plano tosco que envolvía la barra de acceso rápido.
  - Reemplazado por elegantes colmillos/garras talladas con sombras metálicas, bisel carmesí o dorado y punta de alto brillo a los costados de la hotbar.
  - Se añade un tinte oscuro de sangre-obsidiana sobre las casillas y un indicador luminoso sobre la casilla activa seleccionada.
- **Interfaz de Inventario Temática de Licántropo (`LycanthropeHudOverlay.java`, `ScreenEvent.Render.Post`)**:
  - Al abrir el inventario estándar del jugador (`InventoryScreen`) estando en forma de licántropo, la interfaz se adapta por completo a la estética de la bestia:
    - Tinte translúcido obsidiana/carmesí oscuro sobre la ventana del contenedor.
    - Molduras forjadas en rojo sangre o dorado Alfa con colmillos ornamentales en las 4 esquinas.
    - Pestaña superior esculpida: `🐺 INVENTARIO FERAL` (o `🐺 INVENTARIO ALFA`).
    - Pedestal enmarcado con aura mística bajo la silueta 3D del jugador.
    - Insignia inferior informativa de acceso directo: `[H] Árbol de Poderes de Licántropo`.


### Perspectiva de Bestia en HUD, Aura de Glowing de Cazador (200m) y Corrección de Armadura Humana
- **HUD Dinámico y Perspectiva Inmersiva Feral (`LycanthropeHudOverlay.java`)**:
  - **Viñeta Perimetral de Visión de Bestia**: Al entrar en modo licántropo, la pantalla del jugador adquiere un efecto de viñeta envolvente con sombreado degradado carmesí/dorado y un pulso orgánico de respiración, simulando la visión de túnel y enfoque depredador de una bestia.
  - **Banner Central de Olfato Feral**: Ubicado en el centro superior de la pantalla, muestra en tiempo real las presas y criaturas vivas detectadas dentro de un radio de 200 bloques (`🐺 OLFATO FERAL: X presas [200m]`).
  - **Marco de Garras Ferales en Hotbar**: Se renderizan garras y corchetes de acento a los extremos de la barra de acceso rápido vanilla para reforzar la perspectiva de garras letales del licántropo.
  - **Transición Dinámica del Panel de Estadísticas**:
    - *Forma Humana*: Fondo pizarra relajado (`#0D1117`), borde plateado y acento esmeralda (`#2A9D8F`), mostrando salud extra y pasivo de Humanidad.
    - *Forma Licántropo*: Fondo carmesí oscuro (`#180404`), borde sangriento (`#8B0000`) o dorado Alfa (`#DAA520`) con acento de fuego feral y bonificaciones ofensivas completas.
- **Instinto de Cazador con Efecto Glowing a 200 Bloques (`LycanthropyManager.java`, `Config.java`)**:
  - Implementado escaneo periódico en el servidor: los licántropos transformados otorgan el efecto `MobEffects.GLOWING` a todas las criaturas y mobs vivos dentro de 200 bloques a la redonda.
  - El efecto se aplica sin partículas ni iconos de poción invasivos (`ambient=false, visible=false, showIcon=false`), permitiendo rastrear presas y enemigos a través de muros y follaje.
  - Opciones añadidas a `Config.java`: `hunterSenseEnabled` (por defecto `true`) y `hunterSenseRadius` (por defecto `200.0`, configurable de 10 a 300 bloques).
- **Corrección de Equipamiento de Armaduras (`SpecialGearHandler.java`)**:
  - Ajustada la restricción de armaduras para que aplique **únicamente en forma licántropa** (`isLycanthrope && isTransformed`).
  - En su forma humana, los jugadores pueden usar y equipar cualquier tipo de armadura vanilla o del mod (Hierro, Diamante, Netherite, Plata, Acero, etc.) con normalidad.
  - Al transformarse en licántropo, la mecánica de rechazo de armadura se activa de inmediato, expulsando cualquier pieza equipada que no sea de Wolfita hacia el inventario.


### Corrección de Renderizado de HUD y Rediseño Integral de Texturas Modernas
- **Corrección de Visibilidad en el HUD de Licantropía (`LycanthropeHudOverlay.java`)**:
  - Solucionado el problema por el cual el cuadro superior izquierdo del HUD de licantropía aparecía completamente vacío/negro sin texto.
  - Causa raíz: Las llamadas de dibujo de texto utilizaban valores de color sin canal alfa explícito (`0x00FFFFFF` con alfa 0), haciendo que el texto fuera 100% transparente en el búfer de renderizado ARGB de 32 bits.
  - Solución: Corregido a `0xFFFFFFFF` en todas las cadenas de texto del HUD (Título de Forma, Karma numérico y alineación, niveles de Control/Salvaje, bonificaciones activas de ataque, velocidad, alcance, defensa y efectos alquímicos activos).
- **Modernización y Rediseño Completo de Texturas de Herramientas, Armas y Armaduras**:
  - Eliminado el aspecto "flaco" o deforme de herramientas anteriores. Rediseñadas siguiendo la geometría canónica moderna de Minecraft (estilo Jappa):
    - **Espadas**: Hojas robustas de 5 píxeles de grosor con filo biselado, guarda y cruceta metálica definida y pomo tridimensional.
    - **Hachas de Guerra**: Cabezas anchas con hojas curvas tipo barba nórdica y refuerzos metálicos en la cuña del mango.
    - **Picos**: Geometría maciza con puntas de doble bisel reforzadas y soporte central de sujeción.
    - **Palas y Azadas**: Hojas cóncavas y guadañas afiladas con sombreado de profundidad volumétrica.
  - Suites completas de herramientas y armaduras actualizadas para **Plata** (`silver_*`), **Acero** (`steel_*`), **Galena** (`galena_*`) y **Wolfita** (`wolfite_*`).
  - **Efectos Animados en Wolfita**: Conjunto de 11 herramientas y piezas de armadura de wolfita animadas con pulso de energía espectral cíclica de 16 fotogramas mediante archivos `.png.mcmeta`.
  - **Materiales y Lingotes**: Lingotes, pepitas y minerales en bruto de Plata, Plomo, Acero y Wolfita refinados con biseles 3D y paletas de color con alto contraste.
  - **Ítems Orgánicos**: Texturas de `werewolf_meat` y `alpha_werewolf_meat` rediseñadas como cortes tipo tomahawk con hueso expuesto y marmoleado cárnico, y `werewolf_blood_vial` con frasco de cristal biselado y sangre brillante.


### Correcciones Críticas de Formato de Packs, Generación de Pinos Gigantes, Siembra de Wolfsbane y Balance
- **Corrección Crítica de Metadatos de Pack (`pack.mcmeta`)**:
  - Reemplazado formato legacy con la especificación canónica moderna de Minecraft 26.3 (`min_format: 97`, `max_format: 150`).
  - Solucionado el fallo silencioso `JsonParseException` que provocaba que Minecraft omitiera el pack de recursos completo de WereWorld, causando que la pestaña creativa, los efectos de poción, el icono del mod y los bloques mostraran texturas faltantes negro/magenta (cuadros púrpuras).
- **Corrección de Límite de Follaje y Generación de Pinos Oscuros Gigantes (`dark_pine_tree.json`, `dark_pine_trees.json`)**:
  - Ajustado `crown_height` a `min_inclusive: 16`, `max_inclusive: 24` para respetar la restricción estricta del codec `IntProviders.codec(0, 24)` de `MegaPineFoliagePlacer`, eliminando el crash fatal al generar el mundo.
  - Aumentado el radio de la copa a `[3-5]` bloques (`min_inclusive: 3`, `max_inclusive: 5`), cuadruplicando el dosel de hojas respecto a su versión anterior para lograr un aspecto imponente y denso.
  - Aumentada la altura del tronco a `base_height: 32` con variabilidad de 6 a 14 bloques adicionales (38 a 52 bloques de altura total).
  - Cambiado el mapa de alturas a `OCEAN_FLOOR_WG` e integrado un predicado estricto `all_of` que valida las 4 esquinas de la base del tronco de 2x2 sobre `#minecraft:dirt`. Esto impide por completo que los árboles se generen flotando sobre hojas de otros árboles o en laderas abruptas.
- **Generación Continental del Bioma y Nuevas Opciones de Configuración (`ModBiomeInjector.java`, `Config.java`)**:
  - Ajustado el umbral de continentalidad por defecto a `0.30F` (`farInlandContinentalness`), evitando que el bosque de pinos oscuros se genere en medio de océanos o en islas marinas sin vegetación.
  - Añadidas opciones configurables en `Config.java`: `darkPineForestWeight` (peso de aparición) y `darkPineMinContinentalness` (umbral continental).
- **Corrección de Siembra de Wolfsbane (`WolfsbaneBlock.java`)**:
  - Sobrescrito `canSurvive` para verificar directamente `#minecraft:dirt` y `#minecraft:supports_vegetation`, permitiendo que la planta se siembre con normalidad en césped, tierra, podzol, lodo y musgo con clic derecho.
- **Balance de Vulnerabilidad al Fuego (`LycanthropyDamageHandler.java`, `Config.java`)**:
  - Multiplicador de daño por fuego incrementado a 2.0x por defecto en configuración para licántropos transformados.
  - Al arder en llamas, se remueve y suprime temporalmente el efecto de regeneración para mantener la coherencia y vulnerabilidad al fuego y lava.
- **Mejoras de Accesibilidad e Interfaz de Licantropía (`LycanthropeScreen.java`)**:
  - Permitido cerrar la interfaz pulsando la misma tecla con la que se abre (`H` o tecla reasignada) o la tecla de inventario vanilla (`E`).
  - Reajustado el padding y espaciado de textos en las pestañas de Karma y Dominación, eliminando solapamientos de líneas y caracteres desbordados.
- **Garantía de Registro de Huevos Generadores (`WereWorld.java`)**:
  - Reordenado el ciclo de registro para invocar `ModEntities.register(modEventBus)` antes de `ModItems.register(modEventBus)`, asegurando que los tipos de entidad estén completamente inicializados al registrar los componentes de `SpawnEggItem`.
- **Modelos Canónicos de Barrotes de Acero (`steel_bars_*.json`)**:
  - Modelos actualizados para heredar limpiamente de las plantillas vanilla `template_bars_*`, eliminando advertencias y corrigiendo la geometría visual al colocarse.

### HUD Vanilla de Licantropía, Sincronización de Red, Controles y Texturas de Bloques Modernas
- **Overlay HUD Vanilla (`LycanthropeHudOverlay.java`, `RenderGuiEvent.Post`)**:
  - Implementado widget HUD nativo integrado en la interfaz vanilla para jugadores licántropos o transformados.
  - Muestra en tiempo real:
    - Estado de forma: `🐺 Licántropo Alfa`, `🐺 Licántropo Salvaje` o `👤 Forma Humana (Licántropo)`.
    - Karma y senda: valor numérico con color dinámico y etiqueta (`[Protector]`, `[Depredador]` o `[Neutral]`).
    - Niveles de senda: `Control: Nv.X | Salvaje: Nv.Y`.
    - Bonificaciones activas calculadas: `⚔ +Daño`, `⚡ +% Velocidad`, `🖐 +Alcance`, `🛡 +Armadura` y `❤ +Salud`.
    - Efectos alquímicos activos de WereWorld con temporizadores restantes formateados en `MM:SS`.
- **Sincronización de Red Cliente-Servidor (`SyncLycanthropyPayload.java`, `ClientLycanthropyData.java`)**:
  - Implementado paquete de red `CustomPacketPayload` bidireccional (`wereworld:sync_lycanthropy`) registrado vía `RegisterPayloadHandlersEvent`.
  - El servidor sincroniza instantáneamente el estado completo de licantropía a los clientes en login, respawn, muerte, transformaciones y gastos de puntos en el árbol de habilidades.
- **Categoría Dedicada en Ajustes de Teclado (`WereWorldClient.java`)**:
  - Registrada la categoría propia de controles `WereWorld: Licantropía` (`key.category.wereworld.keys`) usando la API moderna de `KeyMapping.Category`.
  - Asignadas las teclas de Transformación Rápida (`V`) y Menú de Licantropía (`H`) dentro de su propia sección en el menú de Controles de Minecraft.
  - Actualizadas traducciones en `en_us.json`, `es_es.json` y `es_mx.json`.
- **Alineación del Resource Pack Oficial (`pack.mcmeta` y `pack.png`)**:
  - Creado `pack.mcmeta` con formato de pack 61 compatible con Minecraft 26.3 y descripción oficial del mod.
  - Integrado `pack.png` de 512x512 con el emblema de WereWorld para que no muestre el adoquín genérico en la pantalla de paquetes de recursos.
- **Corrección de Iconos de Efectos de Poción (Atlas de Sprites GUI)**:
  - Migrados los 13 iconos de efectos de poción a `assets/wereworld/textures/gui/sprites/mob_effect/` para cumplir con el sistema de atlas de sprites de GUI de Minecraft moderno, eliminando las texturas cuadradas negro/magenta en el HUD y en la pantalla de inventario.
- **Renovación y Corrección de Texturas y Modelos de Bloques**:
  - `steel_lantern`: Corregido mapeo UV de `template_lantern` (cuerpo, base, tapa y asa) y eliminada la propiedad `"render_type": "minecraft:cutout"` redundante en el modelo JSON, restaurando el renderizado de vidrio y llama.
  - `steel_bars`: Reestructurado el trazado de píxeles al formato canónico de postes, caras y tapas de barrotes vanilla en acero forjado con sombras y reflejos.
  - `large_glass_jar`: Normalizadas las coordenadas UV y el tamaño de las caras de cristal en los modelos JSON (`empty`, `water`, `culture`, `ready`), evitando fragmentaciones y desfases visuales en mano o al colocarse en el mundo.
  - `silver_block`, `steel_block`, `lead_block`, `galena_block`, `sulfur_block`, `charcoal_block`, `raw_silver_block`, `raw_lead_block`: Texturizados con estética Jappa moderna, biseles tridimensionales, reflejos metálicos y vetas orgánicas.
  - `dark_pine_planks`, `dark_pine_log`, `dark_pine_log_top`, `stripped_dark_pine_log`, `dark_pine_leaves`: Tablones de pino oscuro con vetas naturales, cortezas profundas y follaje con micro-recortes orgánicos.
- **Optimización de Bosque de Pinos Oscuros (`dark_pine_tree.json`, `dark_pine_trees.json`)**:
  - Aumentado el tamaño del dosel de hojas (`mega_pine_foliage_placer` con radio 1 y altura de copa de 20 a 28 bloques).
  - Reducida la densidad a 2 árboles gigantes por chunk para eliminar el solapamiento de troncos sobre sí mismos.
  - Compilación limpia con 0 errores y 0 advertencias.
- **Armaduras y Equipamiento Humanoide (`textures/item/` y `textures/entity/equipment/`)**:
  - **Plata Celestial (`silver`)**: Rediseño completo de casco, pechera, grebas y botas. Paleta luminosa de plata bruñida con reflejos celestes, relieves de cabeza de lobo, gemas rúnicas lunares y sombreado 3D detallado. Texturas de modelo humanoid y humanoid_leggings actualizadas con hombreras, visores y rodilleras definidas.
  - **Acero Forjado Nórdico (`steel`)**: Rediseño de la armadura completa en acero de cañón pavonado oscuro con biseles metálicos, remaches de bronce/latón, ranura de visión estilizada y capas de malla protectora.
  - **Wolfita Abisal (`wolfite`)**: Rediseño de armadura legendaria con aleación oscura de obsidiana y violeta profundo, crestas lupinas afiladas y núcleo animado de 16 fotogramas con pulso de sangre lunar en ojos, gemas y pechera.
- **Herramientas y Armas (`textures/item/`)**:
  - Espadas, picos, hachas de combate, palas y azadas para **Plata**, **Acero**, **Galena** y **Wolfita**.
  - Siluetas afiladas con hojas de doble filo acanaladas, empuñaduras de cuero trenzado, guardas protectoras y filos iluminados con specular highlights de estilo Minecraft moderno.
  - Herramientas de wolfita dotadas de canal de sangre rúnico pulsante en 16 fotogramas interpolados.
- **Lingotes, Pepitas y Minerales Crudos**:
  - `silver_ingot`, `steel_ingot`, `lead_ingot`, `galena_ingot` y `wolfite_ingot` con biselado tridimensional trapezoidal y reflejos metálicos definidos.
  - `raw_silver` y `raw_lead` con formación rocosa natural y vetas minerales cristalinas.
  - Pepitas (`nuggets`) rediseñadas como conglomerados de cristales pulidos.
  - `wolfite_upgrade_smithing_template` y `sulfur_dust` con relieve e iconografía rúnica lupina.
- **Alimentos, Panadería y Alquimia**:
  - Panes y panecillos (`artisan_bread`, `satiating_bread`, `sweet_bread_roll`, `milk_bread_roll`, `tasty_bread_roll`, masas crudas) con cortes de horneado, harina espolvoreada y corteza dorada.
  - Carnes de licántropo (`werewolf_meat`, `alpha_werewolf_meat`, `werewolf_remains`) con vetas grasas marmoladas y hueso expuesto.
  - Frasco de sangre lupina (`werewolf_blood_vial`), pociones, licores e hidromiel con destellos de cristal, tapón de corcho y fluidos con refracción luminosa.
  - `rice`, `rice_seeds`, `harvested_rice`, `cooked_rice_bowl` con granos nítidos y cuenco de madera al vapor.
  - Flor de acónito (`wolfsbane.png` en bloque e ítem) rediseñada como flor botánica de monje púrpura con tallos vivos y campanas de floración violeta en lugar de texturas planas borrosas.

## [1.0.0] - 2026-11-17

### Corrección de Error Silencioso en `placed_feature/dark_pine_trees.json`
- **Formato del Bloque Predicado en Minecraft 26.3**:
  - Se corrigió la sintaxis del predicado `minecraft:would_survive` en [dark_pine_trees.json](file:///E:/Mods%20neoforge/WereWorld/src/main/resources/data/wereworld/worldgen/placed_feature/dark_pine_trees.json).
  - En versiones anteriores se usaba un objeto `{"Name": "...", "Properties": {...}}`, lo cual fallaba al congelar el registro con `Failed to parse either. First: Not a string; Second: No key id in MapLike` y provocaba que el registro `minecraft:worldgen/placed_feature` fallara con valores no enlazados (`Unbound values: wereworld:dark_pine_trees`).
  - Actualizado al estándar canónico de Minecraft 26.3: `"state": "wereworld:dark_pine_sapling"`.

### Actualización de Metadatos de NeoForge 26.3 (`bannerFile` / `iconFile`)
- **Migración de Propiedades de Logotipo en `neoforge.mods.toml`**:
  - Reemplazada la clave obsoleta `logoFile` por `bannerFile = "wereworld_logo.png"` para el banner rectangular panorámico y `iconFile = "wereworld_icon.png"` para el icono cuadrado de la lista de mods.
  - Generado el icono cuadrado `wereworld_icon.png` (512x512) enfocado en el blasón lupino del logo oficial.
  - Eliminada la pantalla de advertencia `WARN [ClientModLoader]: Mod wereworld uses the deprecated logoFile property`.

### Skins de Licántropo para el Jugador, Rango de Interacción, Vulnerabilidad al Fuego y Optimización de Bioma
- **Skin de Licántropo en Jugadores Transformados (`WereWorldClient.java`, `RenderPlayerEvent.Pre`)**:
  - Implementado suscriptor de renderizado de avatar en el cliente `RenderPlayerEvent.Pre<?>`.
  - Cuando un jugador tiene activo el modificador de escala de licántropo (`LycanthropyManager.SCALE_MODIFIER_ID`), su skin humana es sustituida en tiempo real por la skin oficial de licántropo (`werewolf_player_skin.png`) o licántropo alfa (`alpha_werewolf_player_skin.png`) según corresponda.
  - Generadas skins de jugador de alta definición compatibles con el formato canónico 64x64 de Minecraft.
- **Rango de Alcance Mejorado en Forma de Bestia (`LycanthropyManager.java`)**:
  - Añadidos modificadores de atributos `Attributes.BLOCK_INTERACTION_RANGE` (+3.0 bloques común, +5.0 Alfa) y `Attributes.ENTITY_INTERACTION_RANGE` (+3.0 bloques común, +5.0 Alfa).
  - Permite a los licántropos romper y construir bloques a sus pies sin problemas y golpear entidades desde su altura de 3.5m a 5.25m.
- **Vulnerabilidad al Fuego en Forma de Bestia (`LycanthropyDamageHandler.java`)**:
  - Implementada debilidad al fuego en forma lupina (`DamageTypeTags.IS_FIRE`), aplicando un multiplicador de daño por fuego (por defecto 1.5x) a licántropos y jugadores en forma de bestia.
- **Generación de Árboles Gigantes y Corrección de Solapamiento (`dark_pine_tree.json`, `dark_pine_trees.json`)**:
  - Actualizado el feature a pino gigante cuádruple (`minecraft:giant_trunk_placer`) con tronco 2x2, altura base de 24 bloques (rango de 24 a 38 bloques de altura).
  - Copa foliada con `minecraft:mega_pine_foliage_placer` y decoración de suelo con podzol (`minecraft:alter_ground`).
  - Añadido filtro `minecraft:block_predicate_filter` con `minecraft:would_survive` sobre retoño de pino oscuro (`dark_pine_sapling`), evitando completamente que los árboles se generen encima de hojas o sobre otros árboles.
- **Prevención de Bioma en Océanos (`ModBiomeInjector.java`)**:
  - Añadido filtro de continentalidad y profundidad (`minContinentalness >= 0.05F` y `minDepth <= 0.0F`) para garantizar que el `dark_pine_forest` solo se genere en tierra firme sobre el nivel del mar y nunca en masas de agua oceánicas.
- **Configuraciones Extensivas del Mod (`Config.java`)**:
  - Añadidas opciones de configuración configurables para densidades de aparición de licántropos y alfas (`werewolfSpawnWeight`, `alphaWerewolfSpawnWeight`, tamaños de manada), densidades y tamaños de vetas de minerales (`silverOreVeinSize`, `leadOreVeinSize`, `sulfurOreVeinSize`, vetas por chunk), multiplicador de daño por fuego y rangos de interacción.
- **Accesibilidad y Padding en GUI de Licantropía (`LycanthropeScreen.java`)**:
  - Ajustado padding y espaciado de textos en pestañas de Dominación y Karma para evitar sobreposiciones y desbordes.
  - Implementado cierre de la pantalla al presionar la misma tecla con la que se abre (`H` o la tecla configurada por el usuario en controles).
- **Logotipo y Descripción del Mod (`neoforge.mods.toml`, `wereworld_logo.png`)**:
  - Añadido el logotipo oficial del mod `wereworld_logo.png` en el archivo jar y configurado en `logoFile`.
  - Añadida descripción inmersiva en `neoforge.mods.toml`.
- **Renderizado de Barras de Acero (`steel_bars_*.json`) y Frasco de Cristal (`large_glass_jar_glass.png`)**:
  - Añadido `render_type: "minecraft:cutout_mipped"` a todos los modelos de barras de acero.
  - Actualizada la textura del frasco de cristal grande con reflejos translúcidos y marco de vidrio visible.


- **Persistencia de Licantropía (`PlayerEvent.Clone`, `PlayerEvent.PlayerRespawnEvent`)**:
  - Implementado suscriptor de eventos en `LycanthropyManager.java` para interceptar la clonación del jugador al reaparecer.
  - Al morir, el estado de licántropo (`wereworld_lycanthrope = true`), el karma, los niveles de control/salvaje, puntos de evolución, estadísticas alfa y habilidades se conservan intactos en la nueva entidad del jugador.
  - El efecto de infección temporal y la transformación en espera (`wereworld_pending_transformation`) se purgan con la muerte tal como fue especificado.
  - Al reaparecer tras morir, el licántropo despierta estabilizado en forma humana (`wereworld_transformed = false`) pudiendo liberar nuevamente a la bestia en cualquier momento (`V` o `/wereworld form`).
  - Reaplicación automática de modificadores de atributos (vida máxima, escala, paso, etc.) en `PlayerEvent.Clone`, `PlayerEvent.PlayerRespawnEvent` y `PlayerEvent.PlayerLoggedInEvent`.
- **Poción de Infección de Licantropía para Pruebas e Inventario Creativo**:
  - Registrada la poción `lycanthropy_infection` (duración estándar de 2:00 minutos hacia la transformación) y la poción rápida `quick_lycanthropy_infection` (duración acelerada de 10 segundos para pruebas inmediatas de desarrollo) en `ModPotions.java`.
  - Integradas en la pestaña de creativo de WereWorld (`ModCreativeModeTabs.java`) en variantes normales y arrojadizas (Splash).
  - Añadida receta en la Mesa de Extracción (`ExtractionTableBlockEntity`): Carne de Licántropo (`werewolf_meat`) + Poción Rara = Poción de Infección de Licantropía.
  - Añadidas traducciones oficiales en `en_us.json` para poción normal, arrojadiza, persistente y flecha con efecto.


- **Iconos de Efectos de Estado (MobEffects)**:
  - Creados los 13 iconos 18x18 en `assets/wereworld/textures/mob_effect/` eliminando las texturas cuadradas magenta/negras en HUD e inventario:
    - `lycanthropy_resistance.png`: Escudo plateado con blasón lupino.
    - `silver_poison.png`: Cráneo tóxico y gota de plata líquida.
    - `canine_camouflage.png`: Ojo depredador camuflado en follaje boscoso.
    - `lycanthropy_infection.png`: Garras carmesí de infección feral.
    - `wolfsbane_stew_effect.png`: Pétalos púrpuras en cuenco alquímico.
    - `satiated.png`: Pierna de carne asada con destello dorado.
    - `mead_drunkenness.png`: Jarra de madera rebosante de hidromiel.
    - `antiseptic_protection.png`: Escudo curativo cian con cruz blanca.
    - `canine_channeling.png`: Relámpago atravesando garra lupina.
    - `burning_purification.png`: Llama sagrada purificadora de impurezas.
    - `purification_exhaustion.png`: Llama apagada gris ceniza con gotas de fatiga.
    - `lunar_goddess_connection.png`: Luna creciente celestial radiante.
    - `lunar_goddess_exhaustion.png`: Luna menguante opaca en bruma crepuscular.
- **Modelos y Texturas de Farol de Acero (`steel_lantern`)**:
  - Reestructurada la textura `steel_lantern.png` en `textures/block/` mapeada fielmente a la plantilla de UV de faroles de Minecraft (`minecraft:block/template_lantern` y `template_hanging_lantern`).
  - Añadido `steel_lantern.png.mcmeta` con animación de parpadeo a 8 ticks por frame.
  - Asignado `render_type: "minecraft:cutout"` en `steel_lantern.json` y `steel_lantern_hanging.json`, eliminando los postes fragmentados y restaurando el cuerpo completo de acero pulido y fuego dorado.
- **Modelos y Texturas del Frasco de Cristal Grande (`large_glass_jar`)**:
  - Reemplazado el modelo cúbico genérico (`cube_all`) por un modelo 3D detallado de frasco de cristal (`large_glass_jar_empty`, `large_glass_jar_water`, `large_glass_jar_culture`, `large_glass_jar_ready`):
    - Cuerpo de cristal cilíndrico de 10x12x10 (`[3, 0, 3]` a `[13, 12, 13]`).
    - Cuello de botella de 7x2x7 y tapón de corcho rústico de 6x2x6.
    - Bloque de fluido interno (agua, cultivo de levadura o tintura lista fermentada).
    - Asignado renderizado `render_type: "minecraft:translucent"` y texturas dedicadas de cristal, corcho y fluidos sin caras desprendidas flotantes.
    - Ícono 2D limpio de 16x16 para la mano e inventario en `textures/item/large_glass_jar.png`.
- **Siembra de Acónito (`wolfsbane`)**:
  - Corregido `WolfsbaneBlock.mayPlaceOn` actualizando la validación de `BlockTags.DIRT` a `BlockTags.SUPPORTS_VEGETATION || BlockTags.DIRT`, permitiendo plantar acónito directamente en pasto (`grass_block`), tierra, podzol, micelio, musgo, lodo y tierra de cultivo.
- **Corrección de Crash al Cargar Bosque de Pinos Oscuros (`dark_pine_forest`)**:
  - Solucionado el error fatal `NullPointerException: Cannot invoke AmbientLeavesBlockSoundPlayer.playAmbientLeavesSounds(...) because this.ambientLeavesBlockSoundPlayer is null` en `LeavesBlock.animateTick`.
  - Actualizado `ModBlocks.DARK_PINE_LEAVES` pasando `AmbientLeavesBlockSoundPlayer.noAmbientSound()` en vez de `null` al constructor de `LeavesBlock`.
- **Distribución de Bioma en Overworld (`ModBiomeInjector`)**:
  - Ampliados los puntos climáticos objetivo en `ModBiomeInjector.java` para inyectar en bosques templados además de taigas y bosques oscuros, garantizando que el comando `/locate biome wereworld:dark_pine_forest` localice el bioma de forma inmediata dentro del radio razonable.



### Inicialización y Reestructuración del Proyecto
- Reestructuración de directorios del proyecto moviendo los archivos de la plantilla oficial de NeoForge a la raíz `WereWorld/`.
- Configuración de identificadores base en `gradle.properties`:
  - `mod_id`: `wereworld`
  - `mod_name`: `WereWorld`
  - `mod_group_id`: `com.wereworld`
  - `mod_version`: `1.0.0`
- Configuración de `settings.gradle` con `rootProject.name = 'WereWorld'`.
- Refactorización del código fuente Java hacia el paquete `com.wereworld`:
  - Clase principal `WereWorld.java` anotada con `@Mod("wereworld")`.
  - Clase de configuración `Config.java`.
  - Clase cliente `WereWorldClient.java`.
- Actualización de recursos:
  - Renombrado del directorio de assets a `assets/wereworld/`.
  - Actualización de cadenas y traducciones en `en_us.json`.
  - Configuración de metadatos en `src/main/templates/META-INF/neoforge.mods.toml`.
- Diagnóstico y validación del entorno Java: Confirmada la instalación y detección de Oracle JDK 25 (versión 25.0.5.0.3) en el sistema.
- Compilación inicial y corrección de advertencias:
  - Ejecutada la compilación local con Gradle 9.2.1.
  - Corrección de advertencia de desaprobación (deprecation) en `build.gradle` (línea 169) actualizando la asignación `url` a la sintaxis moderna `url = ...` de Gradle.
  - Compilación final ejecutada exitosamente (`BUILD SUCCESSFUL`) generando el artefacto `wereworld-1.0.0.jar` sin errores ni advertencias.
- Creación de `CONCEPTOS.md`: Documento de arquitectura, seguimiento de mecánicas, conceptos de contenido (minerales, alimentos, equipamiento, HUD) y matriz de evaluación de dependencias y librerías externas.
- Especificación conceptual de Minerales y Materiales en `CONCEPTOS.md`:
  - Plata: Drops de 1-2 raw silver con Fortuna, vetas en subsuelo y cofres de aldeas.
  - Acero: Aleación (8 hierro + 1 bloque carbón en fundición), variantes y tolerancia a 1 explosión de TNT/Creeper para bloques de acero.
  - Plomo: Generación, drops de mineral crudo y fundición en hornos.
  - Azufre: Obtención en cuevas de azufre y procesamiento en mesa de trabajo dedicada.
  - Compatibilidad de automatización con Create mediante adopción integral de Common Tags `#c:`.
  - Reevaluación de dependencias: JEI/EMI identificado con alta prioridad para visibilidad de recetas in-game.
  - Mapeo completo del Ciclo de Vida (pipeline de 4 etapas: Extracción en el mundo $\rightarrow$ Almacenamiento crudo $\rightarrow$ Refinamiento/Fundición $\rightarrow$ Fraccionado y bloques de almacenamiento) con diagrama de flujo visual y tabla de compatibilidad de tags `#c:`.
- Expansión de Arquitectura Metalúrgica y Efectos Especiales en `CONCEPTOS.md`:
  - Bloque de Carbón Vegetal (`charcoal_block`): Crafteo $9 \leftrightarrow 1$ para mayor fidelidad en la fundición de acero.
  - La Fundidora / Horno de Fundición: Arquitectura modular de 4 áreas (Combustibles líquidos/sólidos, Tolva de 3 componentes, Selector de recetas y Salida de 128 unidades).
  - Efecto de Quemadura por calor: Aplicado al retirar aleaciones con manos desnudas (duración de 1 día de juego o curación instantánea al tocar agua).
  - Efecto de Sobrecarga de Acero: Reducción de velocidad (-0.1% por lingote, -1.0% por bloque) e inmovilización total a partir de 100 bloques o 1,000 lingotes.
  - Nuevo Ciclo del Plomo Fundido: Fusión en fundidora con carbón, recolección en cubetas de plomo fundido, solidificación en agua a bloque de plomo y extracción de 9 lingotes con pico de hierro+.
  - Procesamiento refinado de Azufre: Obtención en hornos desde bloques de bioma (1 polvo) y procesamiento directo de mineral en la fundidora.
  - Metal Fantástico - Galena y Wolfita: Síntesis de Galena (2 acero + 1 plomo + 5 azufre) en la fundidora y transmutación a Wolfita mediante infusión con vial de sangre de licántropo.
  - Reevaluación de APIs: Validación de NeoForge Fluid API y BlockEntity Container API nativas para soportar fluidos y la GUI de 4 áreas sin dependencias externas obligatorias.
- Reorganización de Arquitectura Modular e Implementación del Bloque de Carbón Vegetal:
  - Creación de clases de registro modular en `com.wereworld.registry`: `ModBlocks`, `ModItems` y `ModCreativeModeTabs`.
  - Creación de la pestaña creativa oficial del mod `itemGroup.wereworld` (`WereWorld`).
  - Registro del bloque `charcoal_block` y su item `charcoal_block`:
    - Propiedades: Dureza y resistencia (`5.0F, 6.0F`), sonido de piedra, drop con pico (`requiresCorrectToolForDrops`).
    - Recursos visuales: `blockstates/charcoal_block.json`, modelos de bloque e item, y textura procedimental de carbón vegetal `charcoal_block.png`.
    - Botín: Tabla de botín `loot_table/blocks/charcoal_block.json` (auto-drop protegido contra explosiones).
    - Recetas de crafteo bidireccionales: $9\times\text{minecraft:charcoal} \leftrightarrow 1\times\text{wereworld:charcoal\_block}$.
    - Compatibilidad de tags: `#c:storage_blocks/charcoal` (bloque e item) y `#minecraft:mineable/pickaxe`.
  - Compilación local y empaquetado del JAR completados con éxito (`BUILD SUCCESSFUL` en 5s, 0 errores, 0 warnings).
- Implementación Integral del Ecosistema de la Plata (Silver):
  - Registro de bloques: `silver_ore`, `deepslate_silver_ore`, `raw_silver_block`, `silver_block` con tiers de minería requeridos (`needs_iron_tool`).
  - Registro de items: `raw_silver`, `silver_ingot`, `silver_nugget` y sus respectivos `BlockItems`.
  - Integración en la pestaña creativa `WereWorld` y en pestañas vanilla (`Building Blocks`, `Natural Blocks`, `Ingredients`).
  - Texturas procedimentales generadas para los 7 elementos (bloques y items).
  - Tablas de botín (`loot_table`):
    - `silver_ore` y `deepslate_silver_ore`: drop de 1-2 `raw_silver` afectado por el encantamiento Fortuna, y soporte de Toque de Seda (Silk Touch).
    - `raw_silver_block` y `silver_block`: auto-drop de bloque protegido contra explosiones.
  - Recetas de crafteo bidireccionales:
    - $9\times\text{raw\_silver} \leftrightarrow 1\times\text{raw\_silver\_block}$.
    - $9\times\text{silver\_ingot} \leftrightarrow 1\times\text{silver\_block}$.
    - $9\times\text{silver\_nugget} \leftrightarrow 1\times\text{silver\_ingot}$.
  - Recetas de fundición y altos hornos (Smelting & Blasting):
    - `raw_silver`, `silver_ore` y `deepslate_silver_ore` $\rightarrow$ `silver_ingot` (con tiempos de 200 y 100 ticks y 0.7 XP).
  - Estandarización de tags comunes (`#c:`) y vanilla:
    - `#c:ores/silver`, `#c:ores_in_ground/stone`, `#c:ores_in_ground/deepslate`, `#c:raw_materials/silver`, `#c:ingots/silver`, `#c:nuggets/silver`, `#c:storage_blocks/silver`, `#c:storage_blocks/raw_silver`.
    - `#minecraft:mineable/pickaxe` y `#minecraft:needs_iron_tool`.
  - Compilación y validación local exitosa (`BUILD SUCCESSFUL` en 6s, 0 errores, 0 warnings).
- Registro de Directriz Artística en `CONCEPTOS.md`:
  - 16x16 pixel art para minerales, items base y bloques estándar.
  - 64x64 de resolución para estaciones/mesas de trabajo, armaduras y mobs/entidades.
- Implementación Integral del Ecosistema del Plomo (Lead):
  - Registro de bloques: `lead_ore`, `deepslate_lead_ore`, `raw_lead_block`, `lead_block` con tiers de minería asignados (`needs_stone_tool` para minerales/crudo; `needs_iron_tool` para bloque templado).
  - Registro de items: `raw_lead`, `lead_ingot`, `lead_nugget` y sus respectivos `BlockItems`.
  - Inclusión en pestaña creativa `WereWorld` y en pestañas vanilla (`Building Blocks`, `Natural Blocks`, `Ingredients`).
  - Texturas 16x16 generadas con paleta plomiza azulada mate para los 7 elementos.
  - Tablas de botín (`loot_table`):
    - `lead_ore` y `deepslate_lead_ore`: drop de 1 `raw_lead` escalable con Fortuna y soporte de Silk Touch.
    - `lead_block`: picado con pico de hierro+ entrega 9 `lead_ingot` (comportamiento de bloque enfriado), o el bloque con Silk Touch.
    - `raw_lead_block`: auto-drop de bloque protegido contra explosiones.
  - Recetas de crafteo bidireccionales:
    - $9\times\text{raw\_lead} \leftrightarrow 1\times\text{raw\_lead\_block}$.
    - $9\times\text{lead\_ingot} \leftrightarrow 1\times\text{lead\_block}$.
    - $9\times\text{lead\_nugget} \leftrightarrow 1\times\text{lead\_ingot}$.
  - Recetas de fundición y altos hornos (Smelting & Blasting):
    - `raw_lead`, `lead_ore` y `deepslate_lead_ore` $\rightarrow$ `lead_ingot` (200 y 100 ticks, 0.5 XP).
  - Estandarización de tags comunes (`#c:`) y vanilla:
    - `#c:ores/lead`, `#c:ores_in_ground/stone`, `#c:ores_in_ground/deepslate`, `#c:raw_materials/lead`, `#c:ingots/lead`, `#c:nuggets/lead`, `#c:storage_blocks/lead`, `#c:storage_blocks/raw_lead`.
    - `#minecraft:mineable/pickaxe`, `#minecraft:needs_stone_tool`, `#minecraft:needs_iron_tool`.
  - Compilación y validación local exitosa (`BUILD SUCCESSFUL` en 7s, 0 errores, 0 warnings).
- Implementación Integral del Ecosistema del Azufre (Sulfur):
  - Registro de bloques: `sulfur_ore` y `sulfur_block` con nivel de minería `needs_stone_tool`.
  - Registro de items: `sulfur_dust` (diseñado estrictamente como polvo mineral cristalino, sin forma de lingote) y sus correspondientes `BlockItems`.
  - Inclusión en pestaña creativa `WereWorld` y en pestañas vanilla (`Building Blocks`, `Natural Blocks`, `Ingredients`).
  - Texturas 16x16 creadas con paleta amarillo azufre cristalino:
    - `sulfur_dust.png`: montículo de polvo fino con motas y reflejos cristalinos.
    - `sulfur_ore.png`: incrustaciones cristalinas amarillas sobre matriz rocosa.
    - `sulfur_block.png`: bloque compacto pulido de azufre puro.
  - Tablas de botín (`loot_table`):
    - `sulfur_ore`: suelta 1-2 `sulfur_dust` afectado por Fortuna y soporte para Toque de Seda (Silk Touch).
    - `sulfur_block`: auto-drop de bloque protegido contra explosiones.
  - Recetas de crafteo bidireccionales:
    - $9\times\text{sulfur\_dust} \leftrightarrow 1\times\text{sulfur\_block}$.
  - Recetas de fundición y altos hornos (Smelting & Blasting):
    - `sulfur_ore` $\rightarrow$ `sulfur_dust` (200 y 100 ticks, 0.5 XP).
  - Estandarización de tags comunes (`#c:`) y vanilla:
    - `#c:ores/sulfur`, `#c:ores_in_ground/stone`, `#c:dusts/sulfur`, `#c:dusts`, `#c:storage_blocks/sulfur`.
    - `#minecraft:mineable/pickaxe`, `#minecraft:needs_stone_tool`.
  - Compilación y validación local exitosa (`BUILD SUCCESSFUL` en 7s, 0 errores, 0 warnings).
- Implementación Integral del Ecosistema del Acero (Steel) y Bloques de Construcción:
  - Registro de bloques en `ModBlocks`:
    - `steel_block`: Bloque de alta densidad y dureza (`5.0F`) con resistencia extrema a explosiones (`1200.0F`), inmune a detonaciones de Creeper y TNT.
    - `steel_bars`: Variante de barrotes de hierro pero de acero templado.
    - `steel_door`: Puerta blindada de acero de dos bloques (`DoubleHighBlockItem`).
    - `steel_trapdoor`: Trampilla de acero reforzada con apertura redstone.
    - `steel_pressure_plate`: Placa de presión pesada ponderada (`WeightedPressurePlateBlock` con peso de 150).
    - `steel_lantern`: Farol de acero con luminosidad 15 y variantes colgante/apoyada.
  - Registro de items en `ModItems`:
    - `steel_ingot`: Lingote de acero fundido.
    - `steel_nugget`: Pepita de acero.
  - Integración en la pestaña creativa `WereWorld` con icono destacado de `steel_ingot`.
  - Manejador de Eventos de Sobrecarga de Peso (`SteelOverburdenHandler`):
    - Suscripción al evento `PlayerTickEvent.Post` (evaluado de forma optimizada cada 10 ticks en el servidor).
    - Aplica modificador transitorio al atributo de velocidad `Attributes.MOVEMENT_SPEED` con operación `ADD_MULTIPLIED_TOTAL`.
    - Penalización escalonada: $-0.1\%$ de velocidad por lingote y $-1.0\%$ por bloque.
    - Inmovilización total ($-100\%$ de velocidad) si el inventario transporta $\ge 100$ bloques o $\ge 1,000$ lingotes de acero.
  - Generación de recursos visuales 16x16:
    - Texturas procedimentales metálicas oscuras gunmetal para `steel_block`, `steel_bars`, `steel_door_bottom`, `steel_door_top`, `steel_door` (item), `steel_trapdoor`, `steel_lantern` (bloque e item), `steel_ingot` y `steel_nugget`.
    - Blockstates y modelos JSON para todas las variantes (partes superior/inferior de puerta, variantes de trampilla, estados apoyado/colgante de farol y piezas multiparte de barrotes).
  - Tablas de botín (`loot_table`):
    - `steel_block`, `steel_bars`, `steel_trapdoor`, `steel_pressure_plate`, `steel_lantern` con auto-drop protegido contra explosiones.
    - `steel_door` condicionado a la mitad inferior (`half=lower`).
  - Recetas de crafteo bidireccionales y de construcción:
    - $9\times\text{steel\_ingot} \leftrightarrow 1\times\text{steel\_block}$.
    - $9\times\text{steel\_nugget} \leftrightarrow 1\times\text{steel\_ingot}$.
    - $6\times\text{steel\_ingot} \rightarrow 16\times\text{steel\_bars}$.
    - $6\times\text{steel\_ingot} \rightarrow 3\times\text{steel\_door}$.
    - $4\times\text{steel\_ingot} \rightarrow 1\times\text{steel\_trapdoor}$.
    - $2\times\text{steel\_ingot} \rightarrow 1\times\text{steel\_pressure_plate}$.
    - $8\times\text{steel\_nugget} + 1\times\text{torch} \rightarrow 1\times\text{steel\_lantern}$.
  - Estandarización de tags comunes (`#c:`) y vanilla:
    - `#c:ingots/steel`, `#c:nuggets/steel`, `#c:storage_blocks/steel`.
    - `#minecraft:doors`, `#minecraft:trapdoors`, `#minecraft:pressure_plates`.
    - `#minecraft:mineable/pickaxe` y `#minecraft:needs_iron_tool`.
  - Compilación y validación local de Gradle completada con éxito (`BUILD SUCCESSFUL` en 10s, 0 errores, 0 warnings).
- Implementación de la Estación de Trabajo "La Fundidora" (Foundry):
  - Creación del bloque `FoundryBlock` y su enum de partes `FoundryPart`:
    - Arquitectura de bloque doble: $2\text{ bloques de longitud} \times 1\text{ de altura}$ (volumen de cofre doble).
    - Lógica de colocación coordinada: verifica el espacio y coloca la mitad izquierda (`LEFT`) y derecha (`RIGHT`) orientadas horizontalmente según el jugador.
    - Lógica de destrucción coordinada: previene duplicación de items, destruye la contraparte de forma limpia y garantiza drop único en supervivencia.
    - Soporte de emisión de luz dinámica: nivel 13 cuando `LIT=true` (activa con combustible) y 0 en reposo.
    - Emisión constante de partículas (`animateTick`): humo continuo desde la chimenea superior (`ParticleTypes.SMOKE`), y al estar encendida genera humo denso (`CAMPFIRE_COSY_SMOKE`), llamas ardientes (`FLAME`) en la boca de fundición y sonido ambiental de crepitar de fuego (`SoundEvents.FURNACE_FIRE_CRACKLE`).
  - Generación de Texturas en Alta Resolución (64x64):
    - Textura base de hierro manchado por el calor industrial (*heat-stained iron*) con gradientes térmicos ámbar, azulados y remaches de alta fidelidad.
    - `foundry_left_front`: Boca de fundición en negro mate profundo (`Una boca de color negro cuando esta apagado`) y compuerta para cargar carbón.
    - `foundry_left_front_lit`: Boca encendida con núcleo incandescente, brasas vivas y resplandor naranja proyectado sobre el chasis.
    - `foundry_left_top`: Chimenea de escape con rejilla y manchas de hollín.
    - `foundry_left_side`: Pared lateral con rejillas de refrigeración y remaches.
    - `foundry_right_front`: Tanque de cristal reforzado para fluidos con graduaciones y diales/manómetros.
    - `foundry_right_front_lit`: Tanque de cristal con reflejo del calor de la cámara de fundición.
    - `foundry_right_top`: Válvula giratoria superior para carga de fluidos.
    - `foundry_right_side`: Tubo de nivel de fluido e indicadores de presión.
    - `foundry_left_back`, `foundry_right_back`: Refuerzos estructurales industriales.
    - `foundry_bottom` y `foundry_inner`: Patines de apoyo y junta de conexión estanca interna.
    - `foundry` (item): Icono 64x64 representativo de la fundidora completa.
  - Modelos y Blockstates:
    - `blockstates/foundry.json` con rotaciones 4-way para las dos mitades y estados `lit=false/true`.
    - `models/block/foundry_left.json`, `foundry_left_lit.json`, `foundry_right.json`, `foundry_right_lit.json`, `models/item/foundry.json`.
  - Receta de Crafteo Temática:
    - Matriz 3x3: Fila 1 (3 bloques de hierro), Fila 2 (cubo vacío, bloque de cobre, bloque de cristal), Fila 3 (horno, alto horno, catalizador mineral del mod).
    - Creación del tag `#wereworld:foundry_catalysts` (`silver_ingot`, `raw_silver`, `raw_lead`, `sulfur_dust`), asegurando que solo minerales propios no-aleaciones puedan ser usados.
  - Tabla de botín y Tags:
    - Auto-drop protegido contra explosiones condicionado a `part=left`.
    - Inclusión en `#minecraft:mineable/pickaxe` y `#minecraft:needs_iron_tool`.
    - Inclusión en la pestaña creativa `WereWorld`.
  - Validación y compilación local: `BUILD SUCCESSFUL` en 7s con 0 errores y 0 warnings.
- Implementación de la Interfaz Gráfica (GUI) y BlockEntity de la Fundidora:
  - Registro de `ModBlockEntities`:
    - Creación de `FoundryBlockEntity` asociada al bloque `wereworld:foundry`.
    - Persistencia de datos adaptada al pipeline moderno de Minecraft 26.3 (`ValueOutput` y `ValueInput`).
    - Lógica de servidor (`serverTick`): ciclo de fundición con recetas internas (Acero, Azufre refinado, minerales base), consumo de combustible líquido (tanque de 4,000 mB recargable con lava) y sólido (carbón mineral/vegetal y bloques de carbón), y sincronización automática del estado `LIT` en el mundo para ambas mitades.
    - Manejo seguro de rotura y caída de contenido mediante `Containers.dropContents`.
  - Registro de `ModMenus`:
    - Creación de `FoundryMenu` registrado vía `IMenuTypeExtension.create`.
    - Organización de 8 slots en 4 áreas temáticas:
      - Área 1: Ranura de combustible sólido (slot 0), entrada de cubeta (slot 1) y salida de cubeta vacía (slot 2).
      - Área 2: Tolva de 3 ranuras para minerales y reactivos base (slots 3, 4, 5).
      - Área 4: Dos ranuras de almacenamiento de salida para aleaciones fundidas con capacidad de 128 unidades (slots 6 y 7).
      - Inventario y hotbar del jugador perfectamente centrados (36 slots).
    - Lógica de traslado rápido (*shift-click*) implementada en `quickMoveStack`.
    - Sincronización de 6 valores enteros mediante `ContainerData`: tiempo de combustión, duración total, progreso de fundición, tiempo total, cantidad de fluido y capacidad del tanque.
  - Creación de Textura Temática para la GUI (`textures/gui/container/foundry.png`):
    - Dimensiones amplias de $214 \times 184\text{ px}$ en atlas de $256 \times 256\text{ px}$.
    - Estilo industrial de hierro manchado por calor (*heat-stained iron*) con remaches, marcos de cobre y acentos de latón.
    - Ranuras de salida reforzadas de mayor tamaño.
    - Sprites dedicados:
      - Indicador de llama encendida con animación de consumo vertical.
      - Indicador de progreso de fabricación con flecha incandescente animada de fundición.
      - Indicador de nivel de combustible fluido en el tanque de cristal con graduaciones y textura de magma/líquido caliente.
  - Implementación del Cliente (`FoundryScreen`):
    - Extiende `AbstractContainerScreen<FoundryMenu>` adaptado a la arquitectura de renderizado de Minecraft 26.3 (`GuiGraphicsExtractor` y `RenderPipelines.GUI_TEXTURED`).
    - Tooltip interactivo al pasar el cursor sobre el tanque de cristal indicando el nivel exacto de fluido en mB.
    - Registro de pantalla cliente conectado a través de `RegisterMenuScreensEvent` en `WereWorldClient`.
  - Interacción de Apertura en `FoundryBlock`:
    - `useWithoutItem` permite interactuar con cualquiera de las dos mitades del bloque doble, delegando la apertura hacia la mitad maestra (`LEFT`).
  - Validación y compilación local: `BUILD SUCCESSFUL` en 7s con 0 errores y 0 warnings.
- Correcciones Arquitectónicas y Comportamientos Físicos Avanzados de la Fundidora:
  - Revisión Integral y Correcciones en `FoundryBlock`:
    - Implementación de `updateShape` para destruir la mitad complementaria si la otra mitad es removida o destruida, previniendo bloques huérfanos en el mundo.
    - Prevención de duplicación de drops en `playerWillDestroy`: el inventario se suelta una sola vez desde la mitad maestra (`LEFT`) antes de limpiar el contenido.
    - Corrección de acceso a generadores aleatorios (`level.getRandom()`).
  - Comportamiento 1 (Termodinámica con Agua):
    - Detección y evaporación instantánea de corrientes de agua no-fuente que toquen cualquier cara de ambas mitades de la fundidora, reproduciendo el comportamiento del agua en el Nether con sonido `SoundEvents.FIRE_EXTINGUISH` y partículas de humo denso `ParticleTypes.LARGE_SMOKE`.
    - Detección de bloques fuente de agua que cubran cualquier cara de la fundidora y generación de columnas de burbujas descendentes hacia abajo (`BubbleColumnBlock.updateColumn(Blocks.MAGMA_BLOCK, ...)`), complementado con partículas de succión y burbujas `BUBBLE_POP` y `CURRENT_DOWN`.
  - Comportamiento 2 (Peligro de Quemadura por Calor Extremo):
    - Sistema de rastreo por tick de jugadores situados sobre la superficie superior de la fundidora (`topBox` abarcando ambas mitades).
    - Si un jugador permanece parado sobre el bloque por más de 15 segundos continuos (300 ticks), adquiere inmediatamente el estado de quemadura durante 8 segundos (`igniteForSeconds(8.0F)`), idéntico al contacto con lava o fuego, junto con daño de calor en el suelo (`hurtServer` con `damageSources().hotFloor()`).
    - Alerta visual periódica de partículas de humo ascendente bajo los pies del jugador antes de alcanzar el umbral de ignición.
  - Comportamiento 3 (Radiación Térmica y Combustión Inflamable):
    - Algoritmo de radiación de calor que evalúa periódicamente un radio de 3 bloques en cualquier dirección ($\Delta x, \Delta y, \Delta z \in [-3, 3]$) alrededor de ambas mitades.
    - Detección de bloques inflamables mediante tags de Minecraft (`LOGS`, `PLANKS`, `LEAVES`, `WOOL`, `WOOL_CARPETS`, puertas, escaleras, vallas) y la extensión `state.isFlammable(...)`.
    - Combustión activa prendiendo fuego (`Blocks.FIRE`) en caras adyacentes expuestas al aire o consumiendo directamente materiales frágiles como hojas o alfombras, con sonido `FIRECHARGE_USE` y partículas `FLAME`.
  - Limpieza de APIs Obsoletas y Validación Local:
    - Reemplazo del método obsoleto `player.hurt` por la API moderna de Minecraft 26.3 `player.hurtServer((ServerLevel) level, ...)`.
    - Verificación y compilación local limpia con Gradle: `BUILD SUCCESSFUL` con 0 errores y 0 warnings.
- Implementación de la Mesa de Extracción (`Extraction Table`) y Sistema Alquímico Nocturno:
  - Estación de Trabajo Temática Alquímica:
    - Registro de `ModBlocks.EXTRACTION_TABLE`: Bloque con VoxelShape de soporte alquímico estilizado, resistencia 3.5F, sonido de piedra y renderizado de partículas nocturnas (`WITCH` y `PORTAL`).
    - Registro de `ModBlockEntities.EXTRACTION_TABLE`: BlockEntity con 5 ranuras (combustible, ingrediente superior y 3 botellas) y persistencia NBT (`ValueOutput`/`ValueInput`).
    - Lógica de Combustible de Azufre: Capacidad total de 3 unidades, donde 1 polvo de azufre equivale a 1 unidad (3 polvos llenan la capacidad completa al 100%).
  - Recetas de Extracción Alquímica (sobre Pociones Raras / Awkward):
    - Vial de Sangre de Licántropo (`werewolf_blood_vial`): Utiliza Carne de Licántropo Alfa (`alpha_werewolf_meat`), consume la capacidad completa de combustible (3 unidades) y transmuta las 3 botellas en viales de sangre.
    - Poción de Resistencia a la Licantropía: Utiliza Acónito (`wolfsbane`), consume 1 unidad de combustible (el mínimo permitido) y otorga la poción base nivel 1 (2:00 min).
    - Veneno de Plata: Utiliza Lingote de Plata (`silver_ingot`), consume 1 unidad de combustible y otorga la poción base nivel 1 (10s, 6 daño).
    - Camuflaje Canino: Utiliza Restos de Licántropo (`werewolf_remains`), consume 1 unidad de combustible y otorga la poción base nivel 1 (3:00 min).
  - Modificadores Alquímicos Integrados:
    - Polvo de Piedra Brillante (`glowstone_dust`): Aumenta la potencia hasta Nivel 3 (Resistencia: +1:30 min y +10% de reducción por nivel; Veneno de Plata: +2s y +2 de daño por nivel; no aplicable a Camuflaje Canino).
    - Polvo de Redstone (`redstone_dust`): Incrementa la duración una sola vez sobre pociones base de Nivel 1 (Resistencia: +4:00 min = 6:00 min; Veneno de Plata: +10s = 20s; Camuflaje: +2:00 min = 5:00 min).
    - Pólvora (`gunpowder`): Transforma en Poción Arrojable (`Splash Potion`) aplicando una reducción del 40% del tiempo de duración en los componentes `PotionContents`.
    - Aliento de Dragón (`dragon_breath`): Transforma en Poción Persistente (`Lingering Potion`), restringida exclusivamente a pociones de Nivel 1 base no modificadas por Redstone.
  - Efectos de Estado (`MobEffect`) y Lógica de Combate:
    - `lycanthropy_resistance`: Reduce daño recibido por licántropos (30% Nv 1, 40% Nv 2, 50% Nv 3) e inmunidad a contagio, procesado mediante `LycanthropyDamageHandler`.
    - `silver_poison`: Inflige daño mágico por segundo a jugadores/mobs licántropos y entidades no-muertas (`isInvertedHealAndHarm()`), con partículas plateadas de impacto crítico.
    - `canine_camouflage`: El jugador adopta olor a lobo; provoca la huida activa de Creepers (desactivando su target), Zorros y Ovejas en radio de 12 bloques, y activa la hostilidad de Esqueletos.
  - Interfaz Gráfica (GUI) y Texturas de Alta Resolución:
    - Creación de `ExtractionTableMenu` y `ExtractionTableScreen` con atlas $256 \times 256\text{ px}$ y dimensiones $176 \times 166\text{ px}$.
    - Texturas 64x64 de la mesa de trabajo (`extraction_table_base`, `extraction_table_stand`, `extraction_table_top` e icono de item).
    - Texturas temáticas para `wolfsbane`, `alpha_werewolf_meat`, `werewolf_remains` y `werewolf_blood_vial`.
    - Receta de crafteo temática en mesa de crafteo (3 pizarra pulida + 1 lingote plata + 1 polvo azufre + 2 botellas de cristal).
    - Incorporación de todos los bloques, ingredientes y pociones en la pestaña creativa `WereWorld`.
  - Validación y Compilación Local:
    - `BUILD SUCCESSFUL` con 0 errores y 0 warnings.
- Implementación del Sistema de Entidades y Mobs: Licántropos e Infección:
  - Registro de Entidades (`ModEntities`):
    - `wereworld:werewolf`: Licántropo común de 3.5 bloques de altura ($1.4\text{ m} \times 3.5\text{ m}$).
    - `wereworld:alpha_werewolf`: Licántropo Alfa de más de 5 bloques de altura ($2.1\text{ m} \times 5.25\text{ m}$), con un 50% más de escala corporal.
  - Lógica de Comportamiento e Inteligencia Artificial (`WerewolfEntity`):
    - Velocidad base de $1.5\times$ la velocidad del jugador ($0.35\text{D}$).
    - Furia de la Noche: Durante la noche su velocidad se duplica ($2\times$) y adquiere $15\text{ puntos de armadura}$ (resistencia idéntica a armadura de hierro completa).
    - Escalado Dinámico por Dificultad:
      - Fácil: $20\text{ PV}$, $4\text{ de daño}$, $8\%$ de probabilidad de infección.
      - Normal: $35\text{ PV}$, $8\text{ de daño}$, $24\%$ de probabilidad de infección.
      - Difícil / Hardcore: $60\text{ PV}$, $10\text{ de daño}$, $35\%$ de probabilidad de infección.
    - Mecánicas de Combate Específicas:
      - Vulnerabilidad a la Plata: Las armas/herramientas de plata infligen únicamente $0.5\text{ de daño directo}$ pero detonan el efecto de Veneno de Plata ($6\text{ puntos de daño mágico}$).
      - Vulnerabilidad a la Wolfita: Las armas de Wolfita infligen un $2.5\times$ de daño y ralentizan al licántropo un $-25\%$.
      - Daño al Equipo del Jugador: Los golpes del licántropo reducen la durabilidad del escudo y armadura del jugador en $2\times$ si el material no es Wolfita.
    - Drops: 1 a 5 de cuero y restos de licántropo (`werewolf_remains`).
  - Licántropo Alfa (`AlphaWerewolfEntity`):
    - Escala corporal y hitbox $+50\%$.
    - Estadísticas duplicadas ($2\times$) respecto a la dificultad: Fácil ($40\text{ PV}$, $8\text{ daño}$, $30\%$ inf), Normal ($70\text{ PV}$, $16\text{ daño}$, $50\%$ inf), Difícil ($120\text{ PV}$, $20\text{ daño}$, $75\%$ inf).
    - Drops: Botín estándar + Carne de Licántropo Alfa (`alpha_werewolf_meat`).
  - Efecto de Infección y Handler (`LycanthropyInfectionEffect` & `LycanthropyInfectionHandler`):
    - Incurable con leche o miel.
    - Duración de 15 minutos ($18,000\text{ ticks}$): si el jugador sobrevive, se transmuta en Licántropo.
    - Muerte con infección: Las herramientas de la hotbar, mano secundaria y armadura pierden el $50\%$ de durabilidad. Cada pieza rota reduce $1\text{ PV máximo}$ durante 30 minutos (acumulable hasta $-19\text{ PV}$).
    - Curación Alquímica: Se cura consumiendo consecutivamente 2 Pociones de Resistencia a la Licantropía, aplicando Debilidad durante 30 minutos como efecto secundario.
  - Modelado y Renderizado Adaptado a Minecraft 26.3 (`WerewolfModel`, `WerewolfRenderState`, `WerewolfRenderer`, `AlphaWerewolfRenderer`):
    - Modelo jerárquico detallado con pecho musculoso, cabeza con hocico, colmillos y patas digitígradas.
    - Texturas de alta resolución $64 \times 64\text{ px}$ (`werewolf.png` y `alpha_werewolf.png`).
    - Huevos generadores (`werewolf_spawn_egg` y `alpha_werewolf_spawn_egg`) con texturas e iconos.
  - Validación y Compilación Local:
    - `BUILD SUCCESSFUL` con 0 errores y 0 warnings.
- Implementación del Ecosistema de la Wolfita (Metal Mítico) y Galena (Aleación Precursora):
  - Registro de Items y Bloques (`ModItems` y `ModBlocks`):
    - `wereworld:galena_ingot`: Lingote de Galena sintetizado en la Fundidora.
    - `wereworld:galena_block`: Bloque de almacenamiento de Galena.
    - `wereworld:wolfite_ingot`: Lingote de Wolfita mítica (Rareza Rara).
    - `wereworld:wolfite_nugget`: Pepita de Wolfita (Rareza Rara).
    - `wereworld:wolfite_block`: Bloque de Wolfita con resistencia extrema a explosiones (1200.0F) y dureza 6.0F.
  - Recetas de Crafteo y Fundición:
    - Fundidora: Síntesis de Galena mediante 2 Lingotes de Acero + 1 Lingote de Plomo + 5 Polvo de Azufre en cualquier disposición de las ranuras de tolva.
    - Mesa de Crafteo: Transmutación a Lingote de Wolfita combinando 1 Lingote de Galena + 1 Vial de Sangre de Licántropo (`werewolf_blood_vial`).
    - Recetas Bidireccionales: Bloques de Galena y Wolfita ($1\text{ Bloque} \leftrightarrow 9\text{ Lingotes}$) y Pepitas de Wolfita ($1\text{ Lingote} \leftrightarrow 9\text{ Pepitas}$).
  - Sistema de Texturas Animadas y .mcmeta (`interpolate: true`):
    - `wolfite_ingot.png` y `wolfite_nugget.png`: Tiras verticales de 16 fotogramas ($16 \times 256\text{ px}$) con animación de respiración y pulsación mágica interpolada, transitando suavemente entre aleación plateada reluciente y rojo vinotinto oscuro cargado de sangre de alfa.
    - `wolfite_block.png`: Tira vertical de 16 fotogramas en alta resolución ($64 \times 1024\text{ px}$) con placas metálicas reforzadas, remaches y venas arcanas que emanan pulsos de energía de sangre de licántropo alfa y luz plateada.
    - Metadatos `.mcmeta` con `frametime: 3` e `interpolate: true` para renderizado fluido a 60+ FPS sin saltos de animación.
    - `galena_ingot.png` y `galena_block.png`: Texturas de aleación densa de plomo-acero con destellos cristalinos de azufre.
  - Integración en Tags, Loot Tables y Traducciones:
    - Tags comunes `#c:ingots/galena`, `#c:ingots/wolfite`, `#c:nuggets/wolfite`, `#c:storage_blocks/galena`, `#c:storage_blocks/wolfite`.
    - Minería: Pico de hierro para Galena y pico de diamante para Wolfita.
    - Loot tables con drop de bloque propio.
    - Soporte completo de localización en `en_us.json` e inclusión en la pestaña creativa `WereWorld`.
  - Validación y Compilación Local:
    - Compilación con Gradle 9.2.1 exitosa (`BUILD SUCCESSFUL in 9s`) con 0 errores y 0 warnings.
- Implementación de Herramientas, Armas y Armaduras Especiales (Plata, Acero, Galena, Wolfita):
  - Definición de Materiales (`ModToolMaterials` y `ModArmorMaterials`):
    - Plata: Durabilidad y velocidad de extracción del oro (32 usos, 12.0 velocidad), armadura ligera refinada de realeza francesa con 7 de multiplicador de durabilidad y 25 de encantabilidad.
    - Acero: Dureza y daño de diamante con la mitad de su durabilidad (780 usos, 16 armadura), armadura de placas con 1 punto menos de protección por pieza respecto al diamante.
    - Galena: Dureza, velocidad y durabilidad equivalentes a la roca (131 usos, nivel piedra).
    - Wolfita: Estadísticas de Netherite + 20% de durabilidad extra (2437 usos, 44 armadura), suerte de encantabilidad del oro (22 herramientas, 25 armadura).
  - Registro de 33 nuevos items en `ModItems`:
    - 5 herramientas de Plata (`silver_sword`, `silver_shovel`, `silver_pickaxe`, `silver_axe`, `silver_hoe`).
    - 4 piezas de armadura de Plata (`silver_helmet`, `silver_chestplate`, `silver_leggings`, `silver_boots`).
    - 5 herramientas de Acero (`steel_sword`, `steel_shovel`, `steel_pickaxe`, `steel_axe`, `steel_hoe`).
    - 4 piezas de armadura de Acero (`steel_helmet`, `steel_chestplate`, `steel_leggings`, `steel_boots`).
    - 5 herramientas de Galena (`galena_sword`, `galena_shovel`, `galena_pickaxe`, `galena_axe`, `galena_hoe`).
    - 5 herramientas de Wolfita (`wolfite_sword`, `wolfite_shovel`, `wolfite_pickaxe`, `wolfite_axe`, `wolfite_hoe`).
    - 4 piezas de armadura de Wolfita (`wolfite_helmet`, `wolfite_chestplate`, `wolfite_leggings`, `wolfite_boots`).
    - Plantilla de mejora de herrería (`wolfite_upgrade_smithing_template`).
  - Lógica y Handlers de Efectos Especiales (`SpecialGearHandler` y `SteelOverburdenHandler`):
    - Purificación de Plata: Llevar herramientas en la hotbar (0..8), mano secundaria o armadura de plata purifica y remueve instantáneamente todos los efectos de estado (positivos y negativos).
    - Peso y Gravedad de Acero: Cada herramienta de acero equipada en hotbar o mano secundaria incrementa la gravedad del jugador en +5% (acumulable hasta +50% con 10 items).
    - Bono de Armadura de Acero: Reducción del 30% de daño ante explosiones al equipar el set completo.
    - Guerra Interna de Wolfita: Otorga +2 de ataque y Regeneración II durante 5s cada minuto (1200 ticks). Cada muerte de una entidad pacífica/neutral incrementa permanentemente la duración en +5 segundos (no aumenta con mobs hostiles ni licántropos).
    - Exclusividad Licántropa de Wolfita: La armadura de Wolfita es la única que pueden equipar jugadores en forma licántropa; cualquier otra armadura es despojada automáticamente.
    - Bonos de Set Completo de Wolfita: Resistencia a empuje al 100% (empuje 0) e Inmortalidad ante Explosión (1 vez cada 60 minutos absorbe una explosión mortal dejando al jugador a 2 PV / 1 corazón).
  - Recetas de Crafteo y Mesa de Herrería:
    - Crafteos clásicos para herramientas y armaduras de Plata, Acero y Galena.
    - Recetas de mesa de herrería (`minecraft:smithing_transform`) para transmutar herramientas y armaduras de Acero a Wolfita mediante lingote de Wolfita y plantilla, conservando nombres, encantamientos y restaurando durabilidad.
    - Receta de duplicación para `wolfite_upgrade_smithing_template`.
  - Texturas, Modelos e Integración:
    - Texturas temáticas para todas las herramientas y piezas de armadura.
    - Texturas animadas (.mcmeta `interpolate: true`) para todas las herramientas y armaduras de Wolfita (transición plateado / vinotinto).
    - Capas de entidad para armaduras (`equipment/humanoid` y `equipment/humanoid_leggings`) para plata, acero y wolfita.
    - Compatibilidad con plantillas de personalización de armadura de Minecraft (`#minecraft:trimmable_armor`).
    - Tags de herramientas y armas de Minecraft y NeoForge (`#minecraft:swords`, `#minecraft:pickaxes`, etc.).
    - Localización en `en_us.json` e inclusión en la pestaña creativa `WereWorld`.
  - Validación y Compilación Local:
    - Compilación final con Gradle 9.2.1 exitosa (`BUILD SUCCESSFUL in 9s`) con 0 errores y 0 warnings.
- Implementación de la Mecánica Principal de Licantropía para el Jugador:
  - Sistema de Transformación:
    - Despertar de la Bestia al culminar la infección en el Overworld: Ceguera máxima (255) durante 10 segundos, sonido de relámpago y rugido, teletransporte aleatorio seguro a ~100 bloques del punto de reaparición (cama vinculada o spawn mundial).
    - Encolamiento Dimensional: Si el efecto expira en el Nether o el End, se encola la transformación para ejecutarse inmediatamente al regresar al Overworld.
    - Escalado Nativo con Atributos de Minecraft 26.3:
      - `Attributes.SCALE`: 1.944 para licántropo común (3.5 bloques de altura) y 2.916 para licántropo alfa (5.25 bloques de altura). Ajusta hitbox, alcance, caja de colisión y vista en tercera persona de forma nativa.
      - `Attributes.STEP_HEIGHT`: 1.6 bloques en forma licántropa para sortear obstáculos naturales.
      - `Attributes.MOVEMENT_SPEED`: Velocidad x1.5 base en forma de lobo + escalado adicional por estadística Alfa de velocidad.
      - `Attributes.JUMP_STRENGTH`: Potencia de salto reforzada por estadística Alfa en forma de lobo.
  - Sistema Dinámico de Karma:
    - Registro de bajas en forma licántropa: +2 karma por monstruo hostil, -2 karma por criatura pacífica (animales o aldeanos).
    - Karma Negativo (< -100): Mobs pacíficos huyen, felinos (gatos/ocelotes) rehúsan domesticación, aldeanos se niegan a comerciar en lobo e inflan precios en forma humana, Golems de Hierro atacan al jugador licántropo, y 20% de probabilidad de drop de 1-3 esmeraldas al asesinar aldeanos.
    - Karma Neutral ([-100, 100]): Mobs pacíficos huyen al inicio pero permiten interacción si son alcanzados, Golems de Hierro vigilan y solo atacan ante agresiones a los aldeanos.
    - Karma Positivo (> 100): Mobs pacíficos no huyen, aldeanos lanzan regalos periódicos cada ~120s, 10% de descuento pasivo en aldeanos, lobos salvajes siguen al jugador en radio de 20m y se domestican al primer hueso, y el daño mortal a mascotas a menos de 100m es absorbido por el jugador.
  - Sistema de Dominación (Árbol de Habilidades con XP 1-100):
    - Rama Control: Nivel 5 (+10% salud en humano), Nivel 10 (-2% daño por hostil en 20m, máx 60%), Nivel 15 (Regeneración I si salud < 10%), Niveles 20-45 (Reducción de daño solar 1-12%), Nivel 50 (+20% suerte en botín), Niveles 51-100 (+0.5 PV de salud por nivel hasta +25 PV).
    - Rama Salvaje: Nivel 5 (+8% daño global), Nivel 10 (+2 daño base), Nivel 15 (5% robo de vida), Nivel 20 (Curación acelerada por hostiles en 10m), Niveles 25-45 (+1% daño por % de salud faltante), Niveles 50-100 (Dieta carnívora: carne aporta +(nivel-49) de saturación; alimentos no animales reducen hambre y saturación).
  - Evolución a Licántropo Alfa:
    - 1 punto de evolución por cada 100 bajas globales a entidades.
    - Desbloqueo de transformación Alfa al alcanzar 100 puntos.
    - 5 Estadísticas Alfa (Vida, Defensa, Velocidad, Salto, Ataque) hasta 20 niveles cada una (+1 punto por nivel; bonos de velocidad y salto activos exclusivamente en forma de lobo).
  - Interfaz Gráfica (`LycanthropeScreen` y `LycanthropeMenu`):
    - Sincronización continua de 12 variables de datos mediante `ContainerData`.
    - Pantalla temática de $240 \times 220\text{ px}$ con 3 pestañas dinámicas (Karma, Dominación, Evolución Alfa) y botón superior para alternar forma.
    - Barra gráfica de Karma con marcador deslizante, barra de evolución y barras de nivel.
  - Comandos y Teclas de Acceso Rápido:
    - Tecla `[H]`: Abre la interfaz de Licantropía.
    - Tecla `[V]`: Alterna entre forma Humana y Licántropo/Alfa.
    - Comandos: `/wereworld menu`, `/wereworld form`, `/wereworld karma [add/set] <amount>`, `/wereworld transform`.
  - Validación y Compilación Local:
    - Compilación completa con Gradle 9.2.1 exitosa (`BUILD SUCCESSFUL` en 7s) con 0 errores y 0 warnings.
- Corrección de Errores de Consola y Adaptaciones a Minecraft 26.3:
  - `KarmaHandler.java`:
    - Actualización de paquetes de entidades al estándar de Minecraft 26.3: `net.minecraft.world.entity.animal.feline.Cat`, `feline.Ocelot`, `wolf.Wolf`, `golem.IronGolem`, y `npc.villager.Villager`.
    - Corrección del Holder de sonido `SoundEvents.SHIELD_BLOCK.value()`.
  - `DominationHandler.java`:
    - Reemplazo del método obsoleto `getDayTime()` por `player.level().getOverworldClockTime() % 24000L`.
    - Corrección de la lectura de identificadores de alimentos mediante `food.getItem().getDescriptionId()`.
  - `LycanthropyManager.java`:
    - Corrección en la obtención del punto de reaparición mediante `player.getRespawnConfig()` y `LevelData.RespawnData.globalPos().pos()` con fallback seguro a la posición del jugador.
    - Normalización de llamadas a `level.playSound` y `level.sendParticles`.
  - Verificación final de compilación: `gradlew.bat build --warning-mode=all` exitosa (`BUILD SUCCESSFUL in 12s`) con 0 errores y 0 warnings.
- Creación de Documentación Oficial del Mod (`DESCRIPTION.md` y `README.md`):
  - Creación del archivo `DESCRIPTION.md` en formato Markdown profesional preparado para CurseForge, Modrinth y GitHub, con especificación completa de metales, estaciones de trabajo, bestiario, mecánicas de licantropía, karma, dominación, ascensión alfa, atajos de teclado y comandos.
  - Actualización de `README.md` con banner, introducción al mod, instrucciones de compilación local con Java 25 y enlaces a la documentación.

### Agricultura Especializada y Estación de Procesado Culinario
- **Cultivo de Arroz Acuático (`RiceCropBlock`)**:
  - Mecánica de plantación sumergida estricta: Solo puede sembrarse y sobrevivir en un bloque de **Lodo** (`minecraft:mud`) cubierto completamente por un bloque de **Agua Fuente** (`minecraft:water`).
  - Implementa `SimpleWaterloggedBlock`: Conserva el estado de agua fuente durante todo el ciclo biológico. Si el lodo o el agua son retirados, el bloque colapsa de forma segura revirtiendo a agua fuente.
  - 6 etapas de maduración (`AGE` de 0 a 5).
  - Cosecha asistida con azada: Al interactuar con cualquier azada (`#minecraft:hoes`) en la etapa 5, desgrana el cultivo directamente a 1 unidad de arroz limpio (`rice`) + 1-2 semillas (`rice_seeds`), desgastando 1 punto de durabilidad de la azada.
  - Cosecha estándar (mano u otros objetos): Otorga la planta cosechada entera (`harvested_rice`) + 1-2 semillas (`rice_seeds`) y restablece la edad a 0.
- **Nuevos Ítems Culinarios y Agrícolas**:
  - `rice_seeds`: Semillas para plantar el cultivo de arroz sobre lodo inundado.
  - `harvested_rice`: Espiga de arroz cosechada en planta lista para trillado/procesado.
  - `rice`: Grano de arroz limpio y pulido para recetas e ingredientes gastronómicos.
  - Receta de procesamiento manual: 1 `harvested_rice` + 1 azada (`#minecraft:hoes`) en la mesa de crafteo $\rightarrow$ 1 `rice` (dañando 1 uso la azada y devolviéndola al jugador).
- **Mesa de Procesado de Alimentos (`FoodProcessingTableBlock`)**:
  - Estación de trabajo de cocina industrial elaborada en acero inoxidable.
  - Crafteo 3x3 balanceado: Horno en slot 5, Mesa de Crafteo en slot 8, rodeados por 7 lingotes de acero (`wereworld:steel_ingot` en slots 1, 2, 3, 4, 6, 7, 9).
  - Bloque entidad y contenedor (`FoodProcessingTableBlockEntity` y `FoodProcessingMenu`):
    - Trilla y procesa automáticamente 1 `harvested_rice` cada 40 ticks (2 segundos) otorgando **3 unidades de `rice`** (rendimiento $\times 3$ respecto al trillado manual con azada) sin gastar durabilidad de herramientas.
    - Dropeo seguro del inventario al romper la mesa mediante `playerWillDestroy`.
  - Pantalla GUI personalizada (`FoodProcessingScreen`) estilo cocina de acero inoxidable con indicador de progreso culinario.
- **Assets y Texturas**:
  - Generación de texturas HD procedimentales para `rice_stage0.png` a `rice_stage5.png`, `rice_seeds.png`, `harvested_rice.png`, `rice.png`, `food_processing_table_*.png` y `food_processing_table.png` (GUI).
  - Modelos y Blockstates asociados para el bloque de cultivo y la mesa culinaria.
  - Etiquetas estándar `#c:crops/rice`, `#c:seeds/rice`, `#c:grains/rice`, `#minecraft:crops`, `#minecraft:mineable/pickaxe`.
- **Validación de Compilación Local**:
  - Compilación local con Gradle 9.2.1 exitosa (`gradlew.bat build` completado sin errores ni advertencias).

### Procesamiento de Cacao y Línea de Chocolatería
- **Nuevos Ítems del Sistema de Cacao**:
  - `roasted_cocoa_beans` (Cacao Tostado): Granos de cacao con tostado artesanal para desbloquear sus aromas y mantecas.
  - `cocoa_paste` (Pasta de Cacao): Licor/pasta pura de cacao obtenida mediante molienda intensiva en la mesa procesadora.
- **Recetas de Tostado Multiestación**:
  - Horno convencional (`smelting`): 1 `minecraft:cocoa_beans` $\rightarrow$ 1 `wereworld:roasted_cocoa_beans` (200 ticks, 0.1 XP).
  - Ahumador (`smoking`): 1 `minecraft:cocoa_beans` $\rightarrow$ 1 `wereworld:roasted_cocoa_beans` (100 ticks, 0.1 XP, tostado rápido).
  - Fogata (`campfire_cooking`): 1 `minecraft:cocoa_beans` $\rightarrow$ 1 `wereworld:roasted_cocoa_beans` (600 ticks, 0.1 XP, tostado rústico).
- **Integración en Mesa de Procesado de Alimentos (`FoodProcessingTableBlockEntity`)**:
  - Modularización del sistema de molienda y procesado mediante `getProcessingResult`.
  - Molienda de 1 `roasted_cocoa_beans` $\rightarrow$ 1 `cocoa_paste` en 40 ticks con sonido de triturado de muela de afilar (`SoundEvents.GRINDSTONE_USE`).
- **Assets y Texturas**:
  - Modelos y texturas de $64 \times 64$ en alta definición para `roasted_cocoa_beans.png` y `cocoa_paste.png`.
  - Registro en pestaña creativa (`ModCreativeModeTabs`) y localización en `en_us.json`.
- **Validación y Compilación**:
  - Compilación local con Gradle 9.2.1 exitosa (`BUILD SUCCESSFUL in 7s`) con 0 errores y 0 warnings.

### Acónito (Wolfsbane) y Estofado Sospechoso Alquímico
- **Bloque de Flor `WolfsbaneBlock`**:
  - Planta silvestre botánica (`FlowerBlock`): Puede plantarse libremente sobre cualquier bloque de tierra o pasto (`#minecraft:dirt`) sin necesidad de azadón ni tierra de cultivo (`farmland`).
  - Implementa `SuspiciousEffectHolder`: Se integra nativamente en el sistema vanilla de recetas y efectos para el estofado sospechoso (`suspicious_stew`).
- **Ítem Consumible `WolfsbaneItem`**:
  - Comestible directamente (`FoodProperties.alwaysEdible()`):
    - **Jugador Normal**: Provoca el efecto de Náuseas (`MobEffects.NAUSEA`) durante 30 segundos (600 ticks).
    - **Jugador Licántropo** (en forma humana o licántropo/alfa): Provoca el efecto de Veneno II (`MobEffects.POISON`, amplificador 1) durante 15 segundos (300 ticks) debido a la toxicidad mística de la planta sobre la sangre de lobo.
  - Al colocarse sobre tierra o pasto se planta como flor en el mundo.
  - Sigue funcionando como el ingrediente central en la Mesa de Extracción para elaborar la Poción de Resistencia a la Licantropía.
- **Efecto de Estofado Sospechoso `WolfsbaneStewEffect`**:
  - Al elaborar un Estofado Sospechoso usando Wolfsbane en la mesa de crafteo y consumirlo, el efecto se resuelve en el servidor de forma aleatoria con las probabilidades exactas especificadas:
    - **1% de probabilidad**: Absorción masiva equivalente al **200% de la vida total del jugador** (ej. 40 puntos de absorción en 20 PV base) con efecto de partículas de tótem de inmortalidad.
    - **33% de probabilidad**: Náuseas durante 30 segundos.
    - **33% de probabilidad**: Veneno II durante 15 segundos.
    - **33% de probabilidad**: Daño instantáneo que deja al jugador a **1 punto de vida (0.5 corazón)** independiente de su salud máxima.
- **Tags, Assets y Texturas**:
  - Textura botánica en alta definición $64 \times 64$ (`wolfsbane.png`) para bloque e ítem, con flores violáceas acampanadas y esporas místicas.
  - Modelos y Blockstates (`block/cross` con render type `cutout`).
  - Etiquetas vanilla: `#minecraft:small_flowers` y `#minecraft:flowers` tanto para bloques como para ítems.
  - Localización en `en_us.json` y tabla de drops con `survives_explosion`.
- **Validación y Compilación**:
  - Compilación local validada con Gradle 9.2.1 exitosa (`BUILD SUCCESSFUL in 7s`) sin errores ni advertencias.

### Sistema de Captura de Levadura y Barril de Fermentación
- **Frasco de Cristal Grande y Cultivo Ambiental (`LargeGlassJarBlock` y `LargeGlassJarItem`)**:
  - Crafteo con 3 botellas de cristal (`minecraft:glass_bottle`).
  - Hitbox volumétrica de jarrón grande (`Block.box(3.0, 0.0, 3.0, 13.0, 16.0, 13.0)`).
  - 4 Estados biológicos interactivos (`STAGE`):
    - `EMPTY`: Frasco transparente vacío.
    - `WATER`: Frasco lleno de agua (llenado al interactuar en mano con agua fuente o en el suelo con cubetas o botellas de agua).
    - `CULTURE`: Frasco inoculado con alimentos vegetales o carbohidratos (frutas, trigo, arroz, etc.) adoptando textura interna de masa madre cruda.
    - `READY`: Colonización exitosa de levadura salvaje viva.
  - Ticker de colonización biológica ambiental (`LargeGlassJarBlockEntity`):
    - Cada 1200 ticks (1 minuto exacto) ejecuta un cálculo probabilístico:
      - Tirada base aleatoria del 1 al 1000.
      - **Bonificación de Bioma de Alta Vegetación**: +50 (bosques, junglas — cuenta 1 sola vez).
      - **Bonificación de Cultivos Cercanos** (radio 5): +50 por cada bloque de cultivo (`#minecraft:crops`, arroz).
      - **Bonificación de Colmenas/Panales Cercanos** (radio 5): +50 por cada colmena/nido de abejas.
      - Bonificación acumulada acotada a un máximo de +500.
      - Si el total alcanza o supera 1000 $\rightarrow$ maduración a `READY` con partículas de colonización y sonido alquímico.
    - Extracción de Levadura Salvaje (`wereworld:wild_yeast`) con clic derecho directo o rotura del bloque.
- **Barril de Fermentación Industrial (`FermentationBarrelBlock` y `FermentationBarrelBlockEntity`)**:
  - Estación de trabajo de roble y zunchos de acero para fermentación microbiológica.
  - Crafteo 3x3: Barril vanilla central rodeado por 4 lingotes de acero y 4 duelas de madera.
  - Inventario de 4 ranuras: Ranura de Agua (0), Ranura de Carbohidratos (1), Ranura de Inóculo (2) y Casilla de Fermentación/Salida (3).
  - **Filtro Estricto de Nutrientes**: Admite exclusivamente carbohidratos, granos, azúcares y frutas vegetales. Rechaza tajantemente carnes, pescados, huevos y derivados animales.
  - **Dinámica Térmica Ambiental**:
    - Detección continua en radio de 5 bloques de fuentes de calor (antorchas, fogatas, fuego, lava, fundidora, hornos encendidos).
    - **Sobrecalentamiento (< 3 bloques)**: Si el calor está demasiado cerca, la levadura se quema instantáneamente, arruinando el cultivo y convirtiéndolo en **Biomasa Quemada** (`wereworld:burned_biomass`) con sonido de extinción y humo.
    - **Temperatura Óptima (3 a 5 bloques)**: Calor suave indirecto que permite la fermentación activa.
    - **Frío (> 5 bloques)**: Pausa la fermentación por falta de calor biológico.
  - **Modos de Operación Conmutables**:
    - **Modo Oxigenación**: Apertura de escotilla superior. Multiplica el inóculo consumiendo agua y carbohidratos para generar **Cultivo de Levadura** (`wereworld:yeast_culture`).
    - **Modo Fermentación**: Sellado hermético anaeróbico con desprendimiento de gas y alcohol.
      - Ciclo 1: Con Levadura Salvaje o Cultivo produce **Levadura Fresca** (`wereworld:fresh_yeast`) para panadería artesanal.
      - Ciclo 2: Al reintroducir Levadura Fresca en el inóculo, completa un segundo ciclo intensivo produciendo **Levadura para Licor** (`wereworld:brewer_yeast`) para destilería y bebidas.
- **Biomasa Quemada (`burned_biomass`)**:
  - Subproducto de sobrecalentamiento utilizable como combustible universal con 1600 ticks de quemado (8 operaciones de fundición) en hornos de Minecraft y en la Fundidora (`ModBlocks.FOUNDRY`). Integrado en el tag `#minecraft:coals`.
- **Interfaz Gráfica de Usuario (`FermentationBarrelScreen` y `FermentationBarrelMenu`)**:
  - Panel visual de madera y acero de $240 \times 220\text{ px}$.
  - Botón interactivo para alternar entre Modo Oxigenación y Modo Fermentación.
  - Monitores de estado térmico en tiempo real (Frío / Óptimo / ¡Quemado!) y medidor de nivel de agua.
- **Assets y Texturas**:
  - Texturas HD $64 \times 64$ para frasco vacío, con agua, con cultivo y listo.
  - Texturas para `wild_yeast.png`, `yeast_culture.png`, `fresh_yeast.png`, `brewer_yeast.png`, `burned_biomass.png` y bloques de barril.
  - Textura GUI de contenedor $256 \times 256$ en `textures/gui/container/fermentation_barrel.png`.
- **Validación y Compilación**:
  - Compilación local validada con Gradle 9.2.1 exitosa (`BUILD SUCCESSFUL in 7s`) con 0 errores y 0 warnings.

### Horno para Pan de Ladrillos Tradicional (`BreadOvenBlock`)
- **Estación de Horneado Especializada de Terracota y Ladrillos**:
  - Crafteo con patrón 3x3: Carbón vegetal o mineral en slot 8, slot 5 vacío y el resto (slots 1, 2, 3, 4, 6, 7, 9) cubiertos con Bloques de Ladrillo (`minecraft:bricks`).
  - Emite luz nivel 13 cuando está encendido (`LIT = true`) con partículas vivas de fuego y humo de leña (`ParticleTypes.FLAME`, `ParticleTypes.SMOKE`).
- **Mecánica Térmica y Radiación Ambiental**:
  - **Eliminación de Congelación**: Al estar encendido, emite calor radiante continuo en un radio de 4.0 bloques que elimina de raíz el efecto de congelación (`setTicksFrozen(0)`) sobre el jugador y cualquier entidad viva.
  - **Calefacción para Fermentación**: Actúa como fuente de calor reconocida para el **Barril de Fermentación** (`FermentationBarrelBlockEntity`), permitiendo colocarlo a una distancia óptima de 3 a 5 bloques para fermentar sin peligro de quemado.
- **Rendimiento Duplicado de Panadería ($\times 2$)**:
  - Otorga el **doble de unidades ($\times 2$)** en comparación con hornos convencionales para todas las recetas de panadería, masas, panes, galletas y horneados de cereal.
  - Permite hornear directamente Trigo (`Items.WHEAT`) produciendo **2 Panes (`minecraft:bread`)** por unidad de trigo.
- **Interfaz y Contenedor (`BreadOvenScreen` y `BreadOvenMenu`)**:
  - Interfaz gráfica temática de arcilla refractaria y terracota de $240 \times 220\text{ px}$.
  - Indicador de llama de combustible, barra de progreso y etiqueta destacada de *Rendimiento x2*.
  - Ranura de entrada, ranura de combustible (admite carbón, carbón vegetal, biomasa quemada, madera) y ranura de salida ampliada.
- **Assets y Texturas**:
  - Texturas HD $64 \times 64$ para caras laterales de ladrillo rústico, base, cúpula con chimenea refractaria y boca abovedada en estados apagado y encendido con fuego vivo (`bread_oven_front_on.png`).
  - Textura GUI de $256 \times 256$ en `textures/gui/container/bread_oven.png`.
- **Validación y Compilación**:
  - Compilación local completa con Gradle 9.2.1 exitosa (`BUILD SUCCESSFUL in 9s`) con 0 errores y 0 warnings.

### Sistema Culinario: La Olla Tradicional, Cocción de Arroz y Efecto de Saciedad
- **La Olla de Cocina (`CookingPotBlock` y `CookingPotBlockEntity`)**:
  - Estación de cocción suspendida sobre fuego de campamento.
  - Crafteo horizontal `"LBL"`: 1 Cubeta de Hierro (`minecraft:bucket`) en el centro flanqueada por 2 Ladrillos (`minecraft:brick`).
  - **Soporte Metálico y Colocación**:
    - Al colocarse sobre una fogata encendida (`minecraft:campfire` o `minecraft:soul_campfire`), despliega automáticamente una estructura de soporte con 4 patas metálicas de hierro forjado (`support = true`).
    - Propiedad dinámica `cooking = true` activa al estar sobre fuego encendido, conteniendo agua y 6 unidades de arroz, emitiendo vapor de cocción y burbujas (`ParticleTypes.CLOUD`, `ParticleTypes.BUBBLE_POP`) junto con sonidos ambientales de hervor (`SoundEvents.WATER_AMBIENT`).
- **Ciclo de Cocción y Enriquecimiento de Arroz**:
  - Requiere 1 Cubeta de Agua (`Items.WATER_BUCKET`) y 6 unidades de Arroz (`wereworld:rice`).
  - Tiempo de cocción: 1 minuto exacto (1200 ticks de juego).
  - Rendimiento: 6 porciones completas que se sirven usando un Cuenco vacío (`minecraft:bowl`).
  - **Ingredientes Adicionales Durante la Cocción (hasta 3 ingredientes)**:
    - Permite arrojar cualquier alimento comestible (`DataComponents.FOOD`) a la olla mientras hierve.
    - Acumula los puntos de nutrición y saturación de los ingredientes y los reparte proporcionalmente entre las 6 porciones ($+ \text{nutrición}/6$, $+ \text{saturación}/6$).
    - Nomenclatura dinámica personalizada para el ítem: *"Arroz con {ingrediente 1}, {ingrediente 2} y {ingrediente 3}"*.
- **Cuenco de Arroz Cocinado (`CookedRiceBowlItem`) y Estado de Saciedad (`SatiatedEffect`)**:
  - **Arroz Simple**: Restaura 4 puntos de hambre (2 muslos) y 4.0 puntos de saturación. Al consumirse devuelve el cuenco vacío.
  - **Arroz Enriquecido**: Suma los nutrientes adicionales acumulados y otorga el nuevo efecto benéfico **Saciedad** (`wereworld:satiated`) durante 3 minutos:
    - **Inmunidad Total al Hambre**: Cancela y remueve de inmediato cualquier efecto de hambre (`MobEffects.HUNGER`) recibido.
    - **Reducción de Debuffs al 50%**: Todos los efectos negativos aplicados al jugador reducen su duración a la mitad ($50\%$), a excepción de la infección licántropa (`wereworld:lycanthropy_infection`).
- **Recursos, Modelos 3D y Texturas**:
  - Modelos 3D con variantes de soporte y ebullición: `cooking_pot.json`, `cooking_pot_supported.json`, `cooking_pot_cooking.json`, `cooking_pot_supported_cooking.json`.
  - Blockstate exhaustivo mapeando `facing`, `support` y `cooking`.
  - Texturas pixel art de hierro forjado (`cooking_pot_side.png`, `cooking_pot_top.png`, `cooking_pot_bottom.png`, `cooking_pot_inside.png`, `cooking_pot_support.png`, `cooking_pot_water.png`).
  - Textura e ícono de ítem `cooked_rice_bowl.png` representando cuenco de madera con arroz esponjoso humeante.
  - Receta de crafteo y tabla de botín con resistencia a explosiones.
  - Registro en la pestaña creativa oficial (`ModCreativeModeTabs.java`) y traducciones en `en_us.json`.
- **Validación y Compilación**:
  - Compilación local completa con Gradle 9.2.1 exitosa (`BUILD SUCCESSFUL in 10s`) con 0 errores y 0 warnings.

### Bioma de Licántropos: Bosque Oscuro (`dark_pine_forest`) y Familia de Madera Pino Oscuro
- **Bioma Bosque Oscuro (`wereworld:dark_pine_forest`)**:
  - Nuevo bioma de atmósfera tenebrosa, niebla espesa y dosel cerrado de coníferas oscuras.
  - Clima frío de coníferas (temperatura 0.25, caída de lluvia 0.8), niebla atmosférica oscura (`#1a2524`), cielo encapotado nocturno (`#77999c`), aguas profundas azul oscuro (`#233442`) y follaje verde pino profundo (`#27492b`).
  - Tags de bioma: `#minecraft:is_overworld`, `#minecraft:is_forest`, `#minecraft:is_taiga`.
- **Reglas de Aparición de Mobs en el Bosque Oscuro**:
  - **Nocturno**: Alta tasa de aparición de licántropos (`wereworld:werewolf`, peso 100 en grupos de 2-4) y licántropos alfa (`wereworld:alpha_werewolf`, peso 15 en solitario).
  - **Exclusión Hostil Total**: En este bioma NO se generan de forma natural otros monstruos hostiles vanilla (zombies, esqueletos, creepers, arañas, etc.).
    - Implementado mediante la exclusión de spawners en la configuración del bioma y reforzado activamente a través de `DarkForestMobHandler` cancelando los eventos `MobSpawnEvent.PositionCheck` y `EntityJoinLevelEvent` para cualquier entidad clasificada como `Enemy` fuera de los licántropos.
  - **Diurno / Criaturas**: Generación abundante de lobos (`minecraft:wolf`, peso 60 en manadas de 4-8), zorros y conejos.
  - **Variantes Climáticas Aleatorias de Lobos**:
    - Al spawnear lobos dentro del bioma `dark_pine_forest`, el handler intercepta su generación y les asigna aleatoriamente una de las 9 variantes climáticas registradas (`WolfVariants.PALE`, `WOODS`, `ASHEN`, `BLACK`, `CHESTNUT`, `RUSTY`, `SPOTTED`, `STRIPED`, `SNOWY`).
- **Generación de Acónito (`wereworld:wolfsbane`) en Bordes**:
  - Configurado en `worldgen/configured_feature/wolfsbane_patch.json` y `worldgen/placed_feature/wolfsbane_border_patch.json`.
  - Aparece con una probabilidad y densidad significativamente mayor en las zonas de transición y bordes hacia otros biomas contiguos.
- **Familia Completa de Madera de Pino Oscuro (`dark_pine`)**:
  - **Tronco (`dark_pine_log`)** y **Leño (`dark_pine_wood`)**: Madera de conífera con corteza de surcos profundos y anillos de crecimiento oscuro.
  - **Tronco sin corteza (`stripped_dark_pine_log`)** y **Leño sin corteza (`stripped_dark_pine_wood`)**: Duramen pulido de tono ámbar oscuro / cedro ahumado.
  - **Descortezado con Hacha (`DarkPineAxeStripHandler`)**:
    - El jugador puede hacer click derecho con cualquier hacha (`#minecraft:axes`) para descortezar troncos y leños, reproduciendo el sonido `SoundEvents.AXE_STRIP`, consumiendo durabilidad de la herramienta y manteniendo la orientación original del eje (`AXIS`).
  - **Hojas (`dark_pine_leaves`)**: Agujas densas de pino oscuro con transparencia y soporte para corte con tijeras / toques de seda o drops de sapling con fortuna.
  - **Brote de Pino Oscuro (`dark_pine_sapling`)**: Plantón que crece en árboles de pino oscuro mediante harina de hueso o crecimiento natural.
  - **Tablones (`dark_pine_planks`)**: Tablones de color marrón oscuro cálido con compatibilidad para crafteo manual y de aserradero.
  - **Variantes de Construcción**:
    - Escaleras (`dark_pine_stairs`)
    - Losas (`dark_pine_slab`)
    - Vallas (`dark_pine_fence`)
    - Puertas de valla (`dark_pine_fence_gate`)
    - Puertas (`dark_pine_door`)
    - Trampillas (`dark_pine_trapdoor`)
    - Placas de presión (`dark_pine_pressure_plate`)
    - Botones (`dark_pine_button`)
- **Compatibilidad Total de Tags y Crafteos**:
  - Tags de bloques e ítems integrados en `#minecraft:logs`, `#minecraft:logs_that_burn`, `#wereworld:dark_pine_logs`, `#minecraft:planks`, `#minecraft:leaves`, `#minecraft:saplings`, `#minecraft:wooden_stairs`, `#minecraft:wooden_slabs`, `#minecraft:wooden_fences`, `#minecraft:fence_gates`, `#minecraft:wooden_doors`, `#minecraft:wooden_trapdoors`, `#minecraft:wooden_pressure_plates`, `#minecraft:wooden_buttons`, `#minecraft:mineable/axe` y `#minecraft:mineable/hoe`.
  - Recetas completas de tablones (x4 desde troncos/leños normales o descortezados), leños (x3 con 4 troncos), y todas las recetas canónicas de carpintería y construcción.
  - Tablas de saqueo (loot tables) para todos los bloques.
  - Texturas pixel art 16x16 personalizadas para cada bloque, componente y modelo de item.
- **Registro y Localización**:
  - Bloques e ítems incorporados en `ModBlocks`, `ModItems`, pestañas de Construcción/Natural en `WereWorld` y en la pestaña del mod `ModCreativeModeTabs`.
  - Traducciones completas en `en_us.json` incluyendo nombre del bioma y bloques.
- **Validación y Compilación**:
  - Compilación local completa con Gradle 9.2.1 exitosa (`BUILD SUCCESSFUL in 8s`) con 0 errores y 0 warnings.

### Corrección de Inicialización en Tiempo de Ejecución (Minecraft 26.3 / NeoForge)
- **Corrección de `Block id not set` en `BlockBehaviour.Properties`**:
  - En Minecraft 26.3, `BlockBehaviour` requiere obligatoriamente que `BlockBehaviour.Properties.setId(ResourceKey<Block>)` sea invocado antes de instanciar cualquier bloque, debido a que el sistema de loot tables y drops dinámicos (`effectiveDrops()`) consulta el ID del bloque en su constructor.
  - Se refactorizó [ModBlocks.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModBlocks.java) para utilizar el método oficial y recomendado de NeoForge `BLOCKS.registerBlock(name, blockFactory, propertiesModifier)`.
  - Esta corrección elimina la excepción `NullPointerException: Block id not set` y resuelve en cascada los errores de valores no enlazados (`unbound value: wereworld:wolfsbane` y `wereworld:foundry`) al inicializar ítems y entidades de bloque.
- **Corrección de `Item id not set` en `BlockItem` y `DoubleHighBlockItem`**:
  - De forma idéntica a los bloques, en Minecraft 26.3 `Item.Properties` requiere que `setId(ResourceKey<Item>)` esté asignado antes de instanciar cualquier `Item` o `BlockItem` (requerido en `Item$Properties.itemIdOrThrow()`).
  - Se corrigieron los métodos `registerBlockWithItem` y `registerDoorBlock` en [ModBlocks.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModBlocks.java) para usar `ModItems.ITEMS.registerItem(name, props -> new BlockItem(block.get(), props))` y `registerItem(name, props -> new DoubleHighBlockItem(block.get(), props))` en lugar de instanciar manualmente un `new Item.Properties()` sin ID preconfigurado.
- **Alineación de Data Pack Worldgen con Minecraft 26.3 (Solución al bloqueo en "Preparing for world creation...")**:
  - En Minecraft 26.3, el formato y deserialización de features de worldgen cambió con respecto a versiones previas:
    1. El directorio de configured features se simplificó de `worldgen/configured_feature/` a `worldgen/feature/`.
    2. El esquema de `TreeConfiguration` en `dark_pine_tree.json` eliminó el objeto envoltorio `"config": { ... }` aplanando las claves al nivel raíz, y requiere obligatoriamente `below_trunk_provider` (`"minecraft:soil_beneath_tree"`), además de cambiar `simple_state_provider` con `state: { Name: ... }` por la sintaxis moderna `{ id: ... }`.
    3. En `wolfsbane_patch.json`, el tipo de feature `minecraft:flower` ya no existe en el registro de tipos (`feature_type`), siendo sustituido por `minecraft:simple_block` con `to_place: { id: "wereworld:wolfsbane" }`. En `wolfsbane_border_patch.json` se configuró el patrón canónico con generador de dispersión trapezoidal.
  - Estas correcciones eliminan las excepciones de `RegistryDataLoader` que bloqueaban la congelación de registros al entrar a la pantalla de un jugador o creación de mundo.
- **Alineación de Recetas Data Pack a Minecraft 26.3 (Solución al fallo de RegistryDataLoader)**:
  - En Minecraft 26.3, el sistema de recetas de vanilla y NeoForge modernizó los codecs de `Ingredient`:
    1. Las claves de recetas con forma (`key`), listas de ingredientes sin forma (`ingredients`), entradas de herrería (`template`, `base`, `addition`) e ingredientes de cocción (`ingredient`) ya no aceptan mapas tipo objeto `{"item": "..."}` ni `{"tag": "..."}`. Deben especificarse como cadenas de texto directamente (`"wereworld:ingot"` o `"#c:ingots/..."`) o arrays planos de cadenas.
    2. Las categorías de recetas de la mesa de trabajo (`crafting_shaped` y `crafting_shapeless`) están limitadas a `building`, `redstone`, `equipment` y `misc`. Categorías obsoletas como `tools` o `combat` fueron migradas a `equipment`, y `decorations` a `building`.
    3. Se migraron 95 archivos de recetas en `data/wereworld/recipe/` a esta sintaxis canónica, resolviendo completamente las excepciones de `RegistryDataLoader` (`No key type in MapLike`, `List is too short: 0`, `Unknown element name:tools`).
- **Sistema de Diagnóstico Temporal de Carga (`ModDiagnostics`)**:
  - Se implementó la clase [ModDiagnostics.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/event/ModDiagnostics.java) con `@EventBusSubscriber` suscrita a los eventos de ciclo de vida del servidor y del mundo (`ServerAboutToStartEvent`, `ServerStartingEvent`, `ServerStartedEvent`, `LevelEvent.Load`, `TagsUpdatedEvent`, `ServerStoppingEvent`).
  - Imprime trazas informativas con el prefijo `[WereWorld-Diagnostics]` en la consola y `latest.log` para monitorear en tiempo real la transición de pantallas y preparación del mundo.
- **Alineación de Modelos y Blockstates**:
  - Actualizado el blockstate de `steel_pressure_plate.json` para mapear las variantes del enum `WeightedPressurePlateBlock` (`power=0` para arriba y `power=1..15` para presionado).
  - Actualizados los modelos de puertas (`steel_door_*` y `dark_pine_door_*`) para heredar de los modelos parentales canónicos de Minecraft 26.3 (`door_bottom_left`, `door_bottom_right`, `door_top_left`, `door_top_right`).
- **Verificación Completa de Ejecución y Corrección de Pestaña Creativa**:
  - Se probó el ciclo de arranque de cliente completo mediante `runClient` en NeoForge 26.3.0.103 / Java 25, comprobando que se inicia el servidor integrado, se generan los chunks y el jugador entra al mundo sin bloqueos.
  - **Corrección de Duplicado en Pestaña Creativa (`ModCreativeModeTabs`)**:
    - Al abrir el inventario creativo en NeoForge 26.3, `CreativeModeTab$ItemDisplayParameters.accept(ItemStack)` lanza una excepción estricta `IllegalArgumentException` si se registra dos veces el mismo ítem.
    - Se eliminó la llamada duplicada de `ModBlocks.LARGE_GLASS_JAR.get()` en la línea 109 de [ModCreativeModeTabs.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModCreativeModeTabs.java), conservando únicamente su entrada en la sección de fermentación y levaduras (`ModItems.LARGE_GLASS_JAR.get()`).
  - Artefacto JAR re-empaquetado y actualizado en `E:\Mods neoforge\WereWorld\wereworld-1.0.0.jar` y `build/libs/wereworld-1.0.0.jar`.

### Corrección Integral de Modelos de Ítems, Texturas de Licántropos, Armaduras, Huevos Generadores y Generación de Bioma (Minecraft 26.3)
- **Migración Integral al Sistema de Modelos de Ítems de Minecraft 26.3 (`assets/wereworld/items/*.json`)**:
  - En Minecraft 1.21.4+ / 26.3, el motor de renderizado de ítems `ItemModelManager` dejó de resolver directamente los archivos de `models/item/`, requiriendo un archivo de definición en `assets/<namespace>/items/<id>.json` para cada ítem registrado.
  - La ausencia de este directorio producía advertencias continuas de `Missing item model for location wereworld:...` y hacía que todos los ítems mostraran la textura faltante (cuadro negro y morado) en la pestaña del mod, en la mano del jugador y en el suelo.
  - Se generaron los 127 archivos de definición en [assets/wereworld/items/](file:///e:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/items) enlazando limpiamente cada ítem a su modelo en `wereworld:item/*`, restaurando el renderizado completo de todos los bloques, herramientas, armaduras y consumibles.
- **Corrección de Huevos Generadores (`SpawnEggItem`)**:
  - En [ModItems.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModItems.java), `WEREWOLF_SPAWN_EGG` y `ALPHA_WEREWOLF_SPAWN_EGG` estaban registrados como instancias de la clase genérica `Item` sin interacción al hacer clic derecho.
  - Se actualizaron sus fábricas para instanciar `net.minecraft.world.item.SpawnEggItem` e invocar el método nativo de Minecraft 26.3 `props.spawnEgg(ModEntities.WEREWOLF.get())` y `props.spawnEgg(ModEntities.ALPHA_WEREWOLF.get())`, permitiendo generar licántropos y licántropos alfa al hacer clic derecho en bloques.
- **Rediseño y Desacoplamiento de UVs del Modelo y Texturas de Licántropos**:
  - En [WerewolfModel.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/model/WerewolfModel.java), la escala anterior de 64x64 producía severos solapamientos entre partes (la textura del hocico y mandíbula sobrepasaba el ancho de la textura a 72px, las orejas solapaban el cráneo, el torso solapaba los brazos y las piernas colisionaban con el abdomen y la cola), y los ojos estaban dibujados en la parte superior del cráneo en lugar de la cara frontal.
  - Se rediseñó el mapa UV a escala **128x128 sin solapamientos**:
    - Cráneo (`9x8x8` en `0, 0`), Hocico (`5x4x6` en `36, 0`), Mandíbula (`5x2x5` en `60, 0`), Oreja derecha (`2x3x1` en `82, 0`), Oreja izquierda (`2x3x1` en `90, 0`), Pecho (`16x20x10` en `0, 20`), Abdomen (`13x10x7` en `0, 54`), Brazo derecho (`6x24x6` en `56, 20`), Brazo izquierdo (`6x24x6` en `82, 20`), Pierna derecha (`6x14x6` en `44, 54`), Pierna izquierda (`6x14x6` en `70, 54`) y Cola (`4x12x4` en `96, 54`).
  - Se regeneraron las texturas de 128x128 para `werewolf.png` y `alpha_werewolf.png` con ojos lupinos en la cara frontal (ámbar para común, carmesí demoníaco para alfa), colmillos superiores e inferiores en el hocico y mandíbula, pelaje pectoral diferenciado, garras oscuras en manos y patas, e interior de orejas afelpado.
- **Corrección de Texturas de Armadura Humanoide (Casco y Rostro)**:
  - Las capas de armadura en `textures/entity/equipment/humanoid/` para plata, acero y wolfita tenían la región frontal de la cabeza (`x: 8..16, y: 8..16`) totalmente opaca con un patrón cuadriculado, tapando la cara del jugador como una reja cerrada.
  - Se regeneraron las texturas de casco/pechera/botas (`humanoid`) y pantalones (`humanoid_leggings`) para Plata, Acero y Wolfita adaptadas a las plantillas canónicas de armadura de Minecraft (dejando despejada la apertura frontal del visor/rostro del jugador) y aplicando paletas metálicas de alto contraste (plateado brillante, acero templado oscuro y wolfita mística púrpura con bordes carmesí).
- **Corrección de Prefijo de Traducción en Bloques (`useBlockDescriptionPrefix`)**:
  - En [ModBlocks.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModBlocks.java), se agregó `props.useBlockDescriptionPrefix()` a la creación de `BlockItem` y `DoubleHighBlockItem`.
  - Se sincronizó [en_us.json](file:///e:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/lang/en_us.json) para incluir tanto las claves `block.wereworld.*` como `item.wereworld.*`, resolviendo nombres no traducidos como `item.wereworld.raw_lead_block`.
- **Inyección Dinámica del Bioma Dark Pine Forest en el Overworld y Corrección de Ciclo de Características (`FeatureSorter`)**:
  - Se implementó la clase [ModBiomeInjector.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/worldgen/ModBiomeInjector.java) suscrita a `ServerAboutToStartEvent`.
  - Inyecta dinámicamente `wereworld:dark_pine_forest` en la lista de parámetros climáticos `MultiNoiseBiomeSourceParameterLists.OVERWORLD`, asociándolo a las regiones de taigas, taigas antiguas y bosques oscuros.
  - **Corrección de `Feature order cycle found [old_growth_pine_taiga, dark_pine_forest]`**:
    - El algoritmo de ordenación topológica de Minecraft `FeatureSorter.buildFeaturesPerStep()` detectó un ciclo cerrado de dependencias entre `minecraft:old_growth_pine_taiga` y `wereworld:dark_pine_forest` debido a que en el paso de decoración vegetal (`features[9]`) `patch_dead_bush` estaba listado antes de `patch_large_fern`, mientras que en los biomas vanilla el orden estricto es `patch_large_fern` $\rightarrow$ `patch_dead_bush`. Además, los minerales estaban ubicados en el índice 7 en vez del índice canónico 6.
    - Se reestructuró [dark_pine_forest.json](file:///e:/Mods%20neoforge/WereWorld/src/main/resources/data/wereworld/worldgen/biome/dark_pine_forest.json) adoptando la secuencia de 11 pasos y el orden canónico de features vegetales vanilla (`patch_large_fern`, árboles y acónito personalizados, `patch_grass_taiga`, `patch_dead_bush` y setas), eliminando el ciclo por completo.
  - Esto permite que el comando `/locate biome wereworld:dark_pine_forest` encuentre el bioma exitosamente y que el motor de generación mundial cree naturalmente bosques oscuros de pinos en el mundo sin crashes.
- **Compilación y Empaquetado**:
  - Compilación local completa ejecutada con Gradle 9.2.1 / Java 25 exitosa (`BUILD SUCCESSFUL in 2s`) con 0 errores y 0 warnings.
  - Artefactos actualizados en `E:\Mods neoforge\WereWorld\wereworld-1.0.0.jar` y `E:\Mods neoforge\wereworld-1.0.0.jar`.

### Línea de Licores, Bebidas Alcohólicas y Elixires Míticos
- **Barril de Bebidas (`BeverageBarrelBlock` y `BeverageBarrelBlockEntity`)**:
  - Estación de maceración y fermentación de bebidas alcohólicas con espita de metal y zunchos de acero.
  - Crafteo: Barril vanilla central rodeado por lingotes de acero y tablones de madera.
  - Admite agua, ingrediente base y levadura para licor (`wereworld:brewer_yeast`). Ciclo de 1 minuto (1200 ticks) que rinde 3 botellas servibles con botellas de cristal vacías.
- **Hidromiel (`mead_bottle` y `MeadDrunkennessEffect`)**:
  - Fermentado en el barril con agua, botella de miel y levadura para licor (rinde 3 botellas).
  - Otorga **Fuerza III** durante 5 minutos (6000 ticks).
  - **Efecto de Embriaguez en Proyectiles**: Todos los proyectiles disparados o lanzados por el jugador (flechas, tridentes, perlas de ender, bolas de nieve) sufren desviaciones angulares aleatorias en su trayectoria por la falta de puntería ebria.
- **Licor Puro (`pure_liquor_bottle`)**:
  - Fermentado con agua, azúcar y levadura para licor (rinde 3 botellas).
  - Confiere **Náuseas I** durante 15 segundos y **Fuerza IV** durante 1 minuto y 15 segundos (1500 ticks).
- **Botella de Destilado (`distilled_spirit_bottle`)**:
  - Obtenida al cocer Licor Puro en cualquier horno, ahumador, fogata u horno para pan.
- **Alcohol Antiséptico (`antiseptic_alcohol` y `AntisepticProtectionEffect`)**:
  - Obtenido al enfriar la botella de destilado en un bioma helado, en agua con hielo o interactuando con bloques de hielo/nieve.
  - Al beberse, elimina inmediatamente todos los efectos perjudiciales, vacía por completo la barra de saturación metabólica del jugador y otorga **inmunidad total a Hambre, Wither y Debilidad durante 60 minutos (72000 ticks)**.
- **Licor de Frutas (`fruit_liquor_bottle`)**:
  - Crafteo: Licor puro + cualquier fruta (`#wereworld:fruits`).
  - Confiere los efectos del licor puro (Náuseas I por 15s y Fuerza IV por 75s) más **Velocidad II** y **Prisa Minera II** durante 2 minutos (2400 ticks).
- **Elixir de Canalización Canina (`canine_channeling_elixir` y `CanineChannelingEffect`)**:
  - Crafteo: Licor puro + vial de sangre de licántropo + levadura para licor.
  - Activo durante la noche en jugadores licántropos: Confiere **Regeneración IV** durante 3 minutos y **aumenta en +1 todos los atributos alfa de licántropo cada 15 segundos (acumulable)**.
- **Alcohol Ardiente de la Purificación (`burning_purification_alcohol`, `BurningPurificationEffect` y `PurificationExhaustionEffect`)**:
  - Crafteo: Lingote de plata + alcohol antiséptico.
  - Durante 1 minuto y 30 segundos (1800 ticks): El jugador recibe 1 punto de daño por segundo de fuego sagrado interno, pero es totalmente inmune a la infección licántropa y recibe **-80% de daño de no-muertos, licántropos salvajes y jugadores licántropos**.
  - Al finalizar los 90 segundos: Sufre la Resaca de Purificación durante 3 minutos (+80% daño recibido de no-muertos y licántropos, y eficacia de armadura reducida a la mitad).
- **Conexión con la Diosa Lunar (`lunar_goddess_connection`, `LunarGoddessConnectionEffect` y `LunarGoddessExhaustionEffect`)**:
  - Crafteo supremo: Elixir de canalización canina + lingote de Wolfita + manzana dorada encantada.
  - Exclusivo para licántropos durante 1 Hora (72000 ticks):
    - Eleva todos los stats de licantropía al máximo (20) o +50% adicional (30) si ya estaban maximizados.
    - **Inmortalidad residual**: La salud no puede bajar de 1 punto de vida (0.5 corazón). Si cae a 1 punto, se suspende el incremento adicional de stats.
    - **Poder devastador**: Inflige **+50% de daño adicional** y **todos los ataques son críticos garantizados**.
  - Al expirar: Sufre la Resaca de la Diosa Lunar durante 30 minutos (vida máxima reducida a 2 PV / 1 corazón, daño reducido a 1 punto e imposibilidad total de conectar golpes críticos).
- **Recursos, Modelos y Texturas**:
  - 8 texturas pixel art de botellas de licor y texturas de bloque de barril con frontal de grifo activo y en reposo.
  - Modelos y blockstates para `beverage_barrel`.
  - Recetas de crafteo, tags de frutas `#wereworld:fruits`, recetas de destilación y loot table.
  - Registro en `ModCreativeModeTabs` y traducciones en `en_us.json`.
- **Validación y Compilación**:
  - Compilación local completa con Gradle 9.2.1 exitosa (`BUILD SUCCESSFUL in 10s`) con 0 errores y 0 warnings.

### Bioma de Licántropos: Bosque Oscuro (`dark_pine_forest`) y Familia de Madera Pino Oscuro
- **Bioma Bosque Oscuro (`wereworld:dark_pine_forest`)**:
  - Nuevo bioma de atmósfera tenebrosa, niebla espesa y dosel cerrado de coníferas oscuras.
  - Clima frío de coníferas (temperatura 0.25, caída de lluvia 0.8), niebla atmosférica oscura (`#1a2524`), cielo encapotado nocturno (`#77999c`), aguas profundas azul oscuro (`#233442`) y follaje verde pino profundo (`#27492b`).
  - Tags de bioma: `#minecraft:is_overworld`, `#minecraft:is_forest`, `#minecraft:is_taiga`.
- **Reglas de Aparición de Mobs en el Bosque Oscuro**:
  - **Nocturno**: Alta tasa de aparición de licántropos (`wereworld:werewolf`, peso 100 en grupos de 2-4) y licántropos alfa (`wereworld:alpha_werewolf`, peso 15 en solitario).
  - **Exclusión Hostil Total**: En este bioma NO se generan de forma natural otros monstruos hostiles vanilla (zombies, esqueletos, creepers, arañas, etc.).
    - Implementado mediante la exclusión de spawners en la configuración del bioma y reforzado activamente a través de `DarkForestMobHandler` cancelando los eventos `MobSpawnEvent.PositionCheck` y `EntityJoinLevelEvent` para cualquier entidad clasificada como `Enemy` fuera de los licántropos.
  - **Diurno / Criaturas**: Generación abundante de lobos (`minecraft:wolf`, peso 60 en manadas de 4-8), zorros y conejos.
  - **Variantes Climáticas Aleatorias de Lobos**:
    - Al spawnear lobos dentro del bioma `dark_pine_forest`, el handler intercepta su generación y les asigna aleatoriamente una de las 9 variantes climáticas registradas (`WolfVariants.PALE`, `WOODS`, `ASHEN`, `BLACK`, `CHESTNUT`, `RUSTY`, `SPOTTED`, `STRIPED`, `SNOWY`).
- **Generación de Acónito (`wereworld:wolfsbane`) en Bordes**:
  - Configurado en `worldgen/configured_feature/wolfsbane_patch.json` y `worldgen/placed_feature/wolfsbane_border_patch.json`.
  - Aparece con una probabilidad y densidad significativamente mayor en las zonas de transición y bordes hacia otros biomas contiguos.
- **Familia Completa de Madera de Pino Oscuro (`dark_pine`)**:
  - **Tronco (`dark_pine_log`)** y **Leño (`dark_pine_wood`)**: Madera de conífera con corteza de surcos profundos y anillos de crecimiento oscuro.
  - **Tronco sin corteza (`stripped_dark_pine_log`)** y **Leño sin corteza (`stripped_dark_pine_wood`)**: Duramen pulido de tono ámbar oscuro / cedro ahumado.
  - **Descortezado con Hacha (`DarkPineAxeStripHandler`)**:
    - El jugador puede hacer click derecho con cualquier hacha (`#minecraft:axes`) para descortezar troncos y leños, reproduciendo el sonido `SoundEvents.AXE_STRIP`, consumiendo durabilidad de la herramienta y manteniendo la orientación original del eje (`AXIS`).
  - **Hojas (`dark_pine_leaves`)**: Agujas densas de pino oscuro con transparencia y soporte para corte con tijeras / toques de seda o drops de sapling con fortuna.
  - **Brote de Pino Oscuro (`dark_pine_sapling`)**: Plantón que crece en árboles de pino oscuro mediante harina de hueso o crecimiento natural.
  - **Tablones (`dark_pine_planks`)**: Tablones de color marrón oscuro cálido con compatibilidad para crafteo manual y de aserradero.
  - **Variantes de Construcción**:
    - Escaleras (`dark_pine_stairs`)
    - Losas (`dark_pine_slab`)
    - Vallas (`dark_pine_fence`)
    - Puertas de valla (`dark_pine_fence_gate`)
    - Puertas (`dark_pine_door`)
    - Trampillas (`dark_pine_trapdoor`)
    - Placas de presión (`dark_pine_pressure_plate`)
    - Botones (`dark_pine_button`)
- **Compatibilidad Total de Tags y Crafteos**:
  - Tags de bloques e ítems integrados en `#minecraft:logs`, `#minecraft:logs_that_burn`, `#wereworld:dark_pine_logs`, `#minecraft:planks`, `#minecraft:leaves`, `#minecraft:saplings`, `#minecraft:wooden_stairs`, `#minecraft:wooden_slabs`, `#minecraft:wooden_fences`, `#minecraft:fence_gates`, `#minecraft:wooden_doors`, `#minecraft:wooden_trapdoors`, `#minecraft:wooden_pressure_plates`, `#minecraft:wooden_buttons`, `#minecraft:mineable/axe` y `#minecraft:mineable/hoe`.
  - Recetas completas de tablones (x4 desde troncos/leños normales o descortezados), leños (x3 con 4 troncos), y todas las recetas canónicas de carpintería y construcción.
  - Tablas de saqueo (loot tables) para todos los bloques.
  - Texturas pixel art 16x16 personalizadas para cada bloque, componente y modelo de item.
- **Registro y Localización**:
  - Bloques e ítems incorporados en `ModBlocks`, `ModItems`, pestañas de Construcción/Natural en `WereWorld` y en la pestaña del mod `ModCreativeModeTabs`.
  - Traducciones completas en `en_us.json` incluyendo nombre del bioma y bloques.
- **Validación y Compilación**:
  - Compilación local completa con Gradle 9.2.1 exitosa (`BUILD SUCCESSFUL in 8s`) con 0 errores y 0 warnings.

### Corrección de Inicialización en Tiempo de Ejecución (Minecraft 26.3 / NeoForge)
- **Corrección de `Block id not set` en `BlockBehaviour.Properties`**:
  - En Minecraft 26.3, `BlockBehaviour` requiere obligatoriamente que `BlockBehaviour.Properties.setId(ResourceKey<Block>)` sea invocado antes de instanciar cualquier bloque, debido a que el sistema de loot tables y drops dinámicos (`effectiveDrops()`) consulta el ID del bloque en su constructor.
  - Se refactorizó [ModBlocks.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModBlocks.java) para utilizar el método oficial y recomendado de NeoForge `BLOCKS.registerBlock(name, blockFactory, propertiesModifier)`.
  - Esta corrección elimina la excepción `NullPointerException: Block id not set` y resuelve en cascada los errores de valores no enlazados (`unbound value: wereworld:wolfsbane` y `wereworld:foundry`) al inicializar ítems y entidades de bloque.
- **Corrección de `Item id not set` en `BlockItem` y `DoubleHighBlockItem`**:
  - De forma idéntica a los bloques, en Minecraft 26.3 `Item.Properties` requiere que `setId(ResourceKey<Item>)` esté asignado antes de instanciar cualquier `Item` o `BlockItem` (requerido en `Item$Properties.itemIdOrThrow()`).
  - Se corrigieron los métodos `registerBlockWithItem` y `registerDoorBlock` en [ModBlocks.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModBlocks.java) para usar `ModItems.ITEMS.registerItem(name, props -> new BlockItem(block.get(), props))` y `registerItem(name, props -> new DoubleHighBlockItem(block.get(), props))` en lugar de instanciar manualmente un `new Item.Properties()` sin ID preconfigurado.
- **Alineación de Data Pack Worldgen con Minecraft 26.3 (Solución al bloqueo en "Preparing for world creation...")**:
  - En Minecraft 26.3, el formato y deserialización de features de worldgen cambió con respecto a versiones previas:
    1. El directorio de configured features se simplificó de `worldgen/configured_feature/` a `worldgen/feature/`.
    2. El esquema de `TreeConfiguration` en `dark_pine_tree.json` eliminó el objeto envoltorio `"config": { ... }` aplanando las claves al nivel raíz, y requiere obligatoriamente `below_trunk_provider` (`"minecraft:soil_beneath_tree"`), además de cambiar `simple_state_provider` con `state: { Name: ... }` por la sintaxis moderna `{ id: ... }`.
    3. En `wolfsbane_patch.json`, el tipo de feature `minecraft:flower` ya no existe en el registro de tipos (`feature_type`), siendo sustituido por `minecraft:simple_block` con `to_place: { id: "wereworld:wolfsbane" }`. En `wolfsbane_border_patch.json` se configuró el patrón canónico con generador de dispersión trapezoidal.
  - Estas correcciones eliminan las excepciones de `RegistryDataLoader` que bloqueaban la congelación de registros al entrar a la pantalla de un jugador o creación de mundo.
- **Alineación de Recetas Data Pack a Minecraft 26.3 (Solución al fallo de RegistryDataLoader)**:
  - En Minecraft 26.3, el sistema de recetas de vanilla y NeoForge modernizó los codecs de `Ingredient`:
    1. Las claves de recetas con forma (`key`), listas de ingredientes sin forma (`ingredients`), entradas de herrería (`template`, `base`, `addition`) e ingredientes de cocción (`ingredient`) ya no aceptan mapas tipo objeto `{"item": "..."}` ni `{"tag": "..."}`. Deben especificarse como cadenas de texto directamente (`"wereworld:ingot"` o `"#c:ingots/..."`) o arrays planos de cadenas.
    2. Las categorías de recetas de la mesa de trabajo (`crafting_shaped` y `crafting_shapeless`) están limitadas a `building`, `redstone`, `equipment` y `misc`. Categorías obsoletas como `tools` o `combat` fueron migradas a `equipment`, y `decorations` a `building`.
    3. Se migraron 95 archivos de recetas en `data/wereworld/recipe/` a esta sintaxis canónica, resolviendo completamente las excepciones de `RegistryDataLoader` (`No key type in MapLike`, `List is too short: 0`, `Unknown element name:tools`).
- **Sistema de Diagnóstico Temporal de Carga (`ModDiagnostics`)**:
  - Se implementó la clase [ModDiagnostics.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/event/ModDiagnostics.java) con `@EventBusSubscriber` suscrita a los eventos de ciclo de vida del servidor y del mundo (`ServerAboutToStartEvent`, `ServerStartingEvent`, `ServerStartedEvent`, `LevelEvent.Load`, `TagsUpdatedEvent`, `ServerStoppingEvent`).
  - Imprime trazas informativas con el prefijo `[WereWorld-Diagnostics]` en la consola y `latest.log` para monitorear en tiempo real la transición de pantallas y preparación del mundo.
- **Alineación de Modelos y Blockstates**:
  - Actualizado el blockstate de `steel_pressure_plate.json` para mapear las variantes del enum `WeightedPressurePlateBlock` (`power=0` para arriba y `power=1..15` para presionado).
  - Actualizados los modelos de puertas (`steel_door_*` y `dark_pine_door_*`) para heredar de los modelos parentales canónicos de Minecraft 26.3 (`door_bottom_left`, `door_bottom_right`, `door_top_left`, `door_top_right`).
- **Verificación Completa de Ejecución y Corrección de Pestaña Creativa**:
  - Se probó el ciclo de arranque de cliente completo mediante `runClient` en NeoForge 26.3.0.103 / Java 25, comprobando que se inicia el servidor integrado, se generan los chunks y el jugador entra al mundo sin bloqueos.
  - **Corrección de Duplicado en Pestaña Creativa (`ModCreativeModeTabs`)**:
    - Al abrir el inventario creativo en NeoForge 26.3, `CreativeModeTab$ItemDisplayParameters.accept(ItemStack)` lanza una excepción estricta `IllegalArgumentException` si se registra dos veces el mismo ítem.
    - Se eliminó la llamada duplicada de `ModBlocks.LARGE_GLASS_JAR.get()` en la línea 109 de [ModCreativeModeTabs.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModCreativeModeTabs.java), conservando únicamente su entrada en la sección de fermentación y levaduras (`ModItems.LARGE_GLASS_JAR.get()`).
  - Artefacto JAR re-empaquetado y actualizado en `E:\Mods neoforge\WereWorld\wereworld-1.0.0.jar` y `build/libs/wereworld-1.0.0.jar`.

### Corrección Integral de Modelos de Ítems, Texturas de Licántropos, Armaduras, Huevos Generadores y Generación de Bioma (Minecraft 26.3)
- **Migración Integral al Sistema de Modelos de Ítems de Minecraft 26.3 (`assets/wereworld/items/*.json`)**:
  - En Minecraft 1.21.4+ / 26.3, el motor de renderizado de ítems `ItemModelManager` dejó de resolver directamente los archivos de `models/item/`, requiriendo un archivo de definición en `assets/<namespace>/items/<id>.json` para cada ítem registrado.
  - La ausencia de este directorio producía advertencias continuas de `Missing item model for location wereworld:...` y hacía que todos los ítems mostraran la textura faltante (cuadro negro y morado) en la pestaña del mod, en la mano del jugador y en el suelo.
  - Se generaron los 127 archivos de definición en [assets/wereworld/items/](file:///e:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/items) enlazando limpiamente cada ítem a su modelo en `wereworld:item/*`, restaurando el renderizado completo de todos los bloques, herramientas, armaduras y consumibles.
- **Corrección de Huevos Generadores (`SpawnEggItem`)**:
  - En [ModItems.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModItems.java), `WEREWOLF_SPAWN_EGG` y `ALPHA_WEREWOLF_SPAWN_EGG` estaban registrados como instancias de la clase genérica `Item` sin interacción al hacer clic derecho.
  - Se actualizaron sus fábricas para instanciar `net.minecraft.world.item.SpawnEggItem` e invocar el método nativo de Minecraft 26.3 `props.spawnEgg(ModEntities.WEREWOLF.get())` y `props.spawnEgg(ModEntities.ALPHA_WEREWOLF.get())`, permitiendo generar licántropos y licántropos alfa al hacer clic derecho en bloques.
- **Rediseño y Desacoplamiento de UVs del Modelo y Texturas de Licántropos**:
  - En [WerewolfModel.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/model/WerewolfModel.java), la escala anterior de 64x64 producía severos solapamientos entre partes (la textura del hocico y mandíbula sobrepasaba el ancho de la textura a 72px, las orejas solapaban el cráneo, el torso solapaba los brazos y las piernas colisionaban con el abdomen y la cola), y los ojos estaban dibujados en la parte superior del cráneo en lugar de la cara frontal.
  - Se rediseñó el mapa UV a escala **128x128 sin solapamientos**:
    - Cráneo (`9x8x8` en `0, 0`), Hocico (`5x4x6` en `36, 0`), Mandíbula (`5x2x5` en `60, 0`), Oreja derecha (`2x3x1` en `82, 0`), Oreja izquierda (`2x3x1` en `90, 0`), Pecho (`16x20x10` en `0, 20`), Abdomen (`13x10x7` en `0, 54`), Brazo derecho (`6x24x6` en `56, 20`), Brazo izquierdo (`6x24x6` en `82, 20`), Pierna derecha (`6x14x6` en `44, 54`), Pierna izquierda (`6x14x6` en `70, 54`) y Cola (`4x12x4` en `96, 54`).
  - Se regeneraron las texturas de 128x128 para `werewolf.png` y `alpha_werewolf.png` con ojos lupinos en la cara frontal (ámbar para común, carmesí demoníaco para alfa), colmillos superiores e inferiores en el hocico y mandíbula, pelaje pectoral diferenciado, garras oscuras en manos y patas, e interior de orejas afelpado.
- **Corrección de Texturas de Armadura Humanoide (Casco y Rostro)**:
  - Las capas de armadura en `textures/entity/equipment/humanoid/` para plata, acero y wolfita tenían la región frontal de la cabeza (`x: 8..16, y: 8..16`) totalmente opaca con un patrón cuadriculado, tapando la cara del jugador como una reja cerrada.
  - Se regeneraron las texturas de casco/pechera/botas (`humanoid`) y pantalones (`humanoid_leggings`) para Plata, Acero y Wolfita adaptadas a las plantillas canónicas de armadura de Minecraft (dejando despejada la apertura frontal del visor/rostro del jugador) y aplicando paletas metálicas de alto contraste (plateado brillante, acero templado oscuro y wolfita mística púrpura con bordes carmesí).
- **Corrección de Prefijo de Traducción en Bloques (`useBlockDescriptionPrefix`)**:
  - En [ModBlocks.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModBlocks.java), se agregó `props.useBlockDescriptionPrefix()` a la creación de `BlockItem` y `DoubleHighBlockItem`.
  - Se sincronizó [en_us.json](file:///e:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/lang/en_us.json) para incluir tanto las claves `block.wereworld.*` como `item.wereworld.*`, resolviendo nombres no traducidos como `item.wereworld.raw_lead_block`.
- **Inyección Dinámica del Bioma Dark Pine Forest en el Overworld y Corrección de Ciclo de Características (`FeatureSorter`)**:
  - Se implementó la clase [ModBiomeInjector.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/worldgen/ModBiomeInjector.java) suscrita a `ServerAboutToStartEvent`.
  - Inyecta dinámicamente `wereworld:dark_pine_forest` en la lista de parámetros climáticos `MultiNoiseBiomeSourceParameterLists.OVERWORLD`, asociándolo a las regiones de taigas, taigas antiguas y bosques oscuros.
  - **Corrección de `Feature order cycle found [old_growth_pine_taiga, dark_pine_forest]`**:
    - El algoritmo de ordenación topológica de Minecraft `FeatureSorter.buildFeaturesPerStep()` detectó un ciclo cerrado de dependencias entre `minecraft:old_growth_pine_taiga` y `wereworld:dark_pine_forest` debido a que en el paso de decoración vegetal (`features[9]`) `patch_dead_bush` estaba listado antes de `patch_large_fern`, mientras que en los biomas vanilla el orden estricto es `patch_large_fern` $\rightarrow$ `patch_dead_bush`. Además, los minerales estaban ubicados en el índice 7 en vez del índice canónico 6.
    - Se reestructuró [dark_pine_forest.json](file:///e:/Mods%20neoforge/WereWorld/src/main/resources/data/wereworld/worldgen/biome/dark_pine_forest.json) adoptando la secuencia de 11 pasos y el orden canónico de features vegetales vanilla (`patch_large_fern`, árboles y acónito personalizados, `patch_grass_taiga`, `patch_dead_bush` y setas), eliminando el ciclo por completo.
  - Esto permite que el comando `/locate biome wereworld:dark_pine_forest` encuentre el bioma exitosamente y que el motor de generación mundial cree naturalmente bosques oscuros de pinos en el mundo sin crashes.
- **Compilación y Empaquetado**:
  - Compilación local completa ejecutada con Gradle 9.2.1 / Java 25 exitosa (`BUILD SUCCESSFUL in 2s`) con 0 errores y 0 warnings.
  - Artefactos actualizados en `E:\Mods neoforge\WereWorld\wereworld-1.0.0.jar` y `E:\Mods neoforge\wereworld-1.0.0.jar`.

### Recetas Culinarias Individuales, Panadería Especializada y Chocolatería
- **Carne de Licántropo Comestible (`WerewolfMeatItem`, `werewolf_meat` y `alpha_werewolf_meat`)**:
  - Alimento carnívoro de alto valor nutritivo (restaura 6 unidades de hambre y 6.0 de saturación).
  - Al consumirse, confiere al jugador **Fuerza I (`MobEffects.STRENGTH`)** y **Resistencia I (`MobEffects.RESISTANCE`)** durante 5 minutos (6000 ticks).
- **Huevo Frito (`fried_egg`)**:
  - Obtenido al cocinar huevos (`minecraft:egg`) en horno convencional, horno para pan, ahumador o fogata.
  - Restaura el equivalente exacto a un pan vanilla de Minecraft (5 unidades de hambre y 6.0 de saturación).
- **Harina de Trigo (`wheat_flour`)**:
  - Molida en la **Mesa de Procesamiento de Alimentos** (1 trigo $\rightarrow$ 2 harinas de trigo) o crafteada manualmente en la mesa de crafteo (1 trigo $\rightarrow$ 1 harina).
- **Línea de Panadería Artesanal y Masas**:
  - **Bollo de Pan Denso Crudo (`raw_dense_bread_roll`) y Horneado (`dense_bread_roll`)**:
    - Crafteo: Harina de trigo + huevo + agua (cubeta).
    - Cocción en el Horno para Pan (`BreadOvenBlock`) obteniendo duplicador ($\times 2$).
    - Restaura 5 de hambre y 6.0 de saturación, pero posee un tiempo de consumo prolongado (64 ticks / 3.2s) debido a su miga húmeda y densa.
  - **Bollo de Pan de Leche Crudo (`raw_milk_bread_roll`) y Horneado (`milk_bread_roll`)**:
    - Crafteo: Harina de trigo + huevo + cubeta de leche + levadura fresca (`wereworld:fresh_yeast`).
    - Horneado: Restaura 7 unidades de hambre y 7.0 de saturación; limpia instantáneamente 1 efecto negativo aleatorio (`MobEffectCategory.HARMFUL`) activo en el organismo.
  - **Bollo Sabroso Crudo (`raw_tasty_bread_roll`), Sabroso Horneado (`tasty_bread_roll`) y Pan Artesanal (`artisan_bread`)**:
    - Crafteo del bollo sabroso: Harina de trigo + huevo + leche + levadura fresca + azúcar.
    - Horneado: Bollo de pan sabroso que restaura 9 unidades de hambre y 9.0 de saturación.
    - **Pan Artesanal Tradicional**: Se elabora combinando el bollo sabroso horneado con una unidad adicional de harina de trigo.
    - **Atracción de Aldeanos (`VillagerFollowHandler`)**: Al interactuar con un aldeano entregándole un Pan Artesanal, el aldeano emite partículas de felicidad y sigue al jugador de manera devota durante 10 segundos (200 ticks).
  - **Pan Saciante (`satiating_bread`)**:
    - Pan masivo y completo obtenido al mezclar: Harina de trigo + alimento no cárnico (`#wereworld:non_meat_foods`) + huevo + cubeta de leche + levadura fresca + azúcar + arroz (`wereworld:rice`).
    - Restaura 18 unidades de hambre y 18.0 unidades de saturación.
  - **Bollo Dulce Crudo (`raw_sweet_bread_roll`) y Horneado (`sweet_bread_roll`)**:
    - Crafteo: Harina de trigo + leche + levadura fresca + huevo + azúcar + chocolate (`wereworld:chocolate`) + bayas (`#wereworld:berries`).
    - Restaura 4 de hambre y 6.0 de saturación y desencadena el efecto **Pico de Azúcar**: Consume de golpe toda la saturación acumulada del jugador y la transforma instantáneamente en curación de corazones equivalentes.
- **Línea de Chocolatería (`raw_chocolate` y `chocolate`)**:
  - Mezcla cruda obtenida con Pasta de Cacao (`wereworld:cocoa_paste`) + Azúcar + Cubeta de Leche.
  - Cocción en cualquier horno convencional, ahumador, fogata u horno para pan, obteniendo tabletas de **Chocolate** (`wereworld:chocolate`).
  - Restaura 4 de hambre y 1.0 de saturación.
  - **Toxicidad Canina**: Si un jugador con la condición de licántropo (en forma humana o transformada) consume chocolate, sufre inmediatamente el efecto de **Náuseas (`MobEffects.NAUSEA`) en nivel máximo (255) durante 5 segundos**.
- **Tags, Recetas y Modelos**:
  - Tags `#wereworld:non_meat_foods` y `#wereworld:berries`.
  - 15 recetas de crafteo y 12 recetas de fundición/ahumado/fogata con devolución de cubetas vacías.
  - 15 texturas pixel art y modelos de items generados en `textures/item/` y `models/item/`.
  - Registro en `ModCreativeModeTabs` y traducciones en `en_us.json`.
- **Validación y Compilación**:
  - Compilación local completa con Gradle 9.2.1 exitosa (`BUILD SUCCESSFUL in 10s`) con 0 errores y 0 warnings.

### Bioma de Licántropos: Bosque Oscuro (`dark_pine_forest`) y Familia de Madera Pino Oscuro
- **Bioma Bosque Oscuro (`wereworld:dark_pine_forest`)**:
  - Nuevo bioma de atmósfera tenebrosa, niebla espesa y dosel cerrado de coníferas oscuras.
  - Clima frío de coníferas (temperatura 0.25, caída de lluvia 0.8), niebla atmosférica oscura (`#1a2524`), cielo encapotado nocturno (`#77999c`), aguas profundas azul oscuro (`#233442`) y follaje verde pino profundo (`#27492b`).
  - Tags de bioma: `#minecraft:is_overworld`, `#minecraft:is_forest`, `#minecraft:is_taiga`.
- **Reglas de Aparición de Mobs en el Bosque Oscuro**:
  - **Nocturno**: Alta tasa de aparición de licántropos (`wereworld:werewolf`, peso 100 en grupos de 2-4) y licántropos alfa (`wereworld:alpha_werewolf`, peso 15 en solitario).
  - **Exclusión Hostil Total**: En este bioma NO se generan de forma natural otros monstruos hostiles vanilla (zombies, esqueletos, creepers, arañas, etc.).
    - Implementado mediante la exclusión de spawners en la configuración del bioma y reforzado activamente a través de `DarkForestMobHandler` cancelando los eventos `MobSpawnEvent.PositionCheck` y `EntityJoinLevelEvent` para cualquier entidad clasificada como `Enemy` fuera de los licántropos.
  - **Diurno / Criaturas**: Generación abundante de lobos (`minecraft:wolf`, peso 60 en manadas de 4-8), zorros y conejos.
  - **Variantes Climáticas Aleatorias de Lobos**:
    - Al spawnear lobos dentro del bioma `dark_pine_forest`, el handler intercepta su generación y les asigna aleatoriamente una de las 9 variantes climáticas registradas (`WolfVariants.PALE`, `WOODS`, `ASHEN`, `BLACK`, `CHESTNUT`, `RUSTY`, `SPOTTED`, `STRIPED`, `SNOWY`).
- **Generación de Acónito (`wereworld:wolfsbane`) en Bordes**:
  - Configurado en `worldgen/configured_feature/wolfsbane_patch.json` y `worldgen/placed_feature/wolfsbane_border_patch.json`.
  - Aparece con una probabilidad y densidad significativamente mayor en las zonas de transición y bordes hacia otros biomas contiguos.
- **Familia Completa de Madera de Pino Oscuro (`dark_pine`)**:
  - **Tronco (`dark_pine_log`)** y **Leño (`dark_pine_wood`)**: Madera de conífera con corteza de surcos profundos y anillos de crecimiento oscuro.
  - **Tronco sin corteza (`stripped_dark_pine_log`)** y **Leño sin corteza (`stripped_dark_pine_wood`)**: Duramen pulido de tono ámbar oscuro / cedro ahumado.
  - **Descortezado con Hacha (`DarkPineAxeStripHandler`)**:
    - El jugador puede hacer click derecho con cualquier hacha (`#minecraft:axes`) para descortezar troncos y leños, reproduciendo el sonido `SoundEvents.AXE_STRIP`, consumiendo durabilidad de la herramienta y manteniendo la orientación original del eje (`AXIS`).
  - **Hojas (`dark_pine_leaves`)**: Agujas densas de pino oscuro con transparencia y soporte para corte con tijeras / toques de seda o drops de sapling con fortuna.
  - **Brote de Pino Oscuro (`dark_pine_sapling`)**: Plantón que crece en árboles de pino oscuro mediante harina de hueso o crecimiento natural.
  - **Tablones (`dark_pine_planks`)**: Tablones de color marrón oscuro cálido con compatibilidad para crafteo manual y de aserradero.
  - **Variantes de Construcción**:
    - Escaleras (`dark_pine_stairs`)
    - Losas (`dark_pine_slab`)
    - Vallas (`dark_pine_fence`)
    - Puertas de valla (`dark_pine_fence_gate`)
    - Puertas (`dark_pine_door`)
    - Trampillas (`dark_pine_trapdoor`)
    - Placas de presión (`dark_pine_pressure_plate`)
    - Botones (`dark_pine_button`)
- **Compatibilidad Total de Tags y Crafteos**:
  - Tags de bloques e ítems integrados en `#minecraft:logs`, `#minecraft:logs_that_burn`, `#wereworld:dark_pine_logs`, `#minecraft:planks`, `#minecraft:leaves`, `#minecraft:saplings`, `#minecraft:wooden_stairs`, `#minecraft:wooden_slabs`, `#minecraft:wooden_fences`, `#minecraft:fence_gates`, `#minecraft:wooden_doors`, `#minecraft:wooden_trapdoors`, `#minecraft:wooden_pressure_plates`, `#minecraft:wooden_buttons`, `#minecraft:mineable/axe` y `#minecraft:mineable/hoe`.
  - Recetas completas de tablones (x4 desde troncos/leños normales o descortezados), leños (x3 con 4 troncos), y todas las recetas canónicas de carpintería y construcción.
  - Tablas de saqueo (loot tables) para todos los bloques.
  - Texturas pixel art 16x16 personalizadas para cada bloque, componente y modelo de item.
- **Registro y Localización**:
  - Bloques e ítems incorporados en `ModBlocks`, `ModItems`, pestañas de Construcción/Natural en `WereWorld` y en la pestaña del mod `ModCreativeModeTabs`.
  - Traducciones completas en `en_us.json` incluyendo nombre del bioma y bloques.
- **Validación y Compilación**:
  - Compilación local completa con Gradle 9.2.1 exitosa (`BUILD SUCCESSFUL in 8s`) con 0 errores y 0 warnings.

### Corrección de Inicialización en Tiempo de Ejecución (Minecraft 26.3 / NeoForge)
- **Corrección de `Block id not set` en `BlockBehaviour.Properties`**:
  - En Minecraft 26.3, `BlockBehaviour` requiere obligatoriamente que `BlockBehaviour.Properties.setId(ResourceKey<Block>)` sea invocado antes de instanciar cualquier bloque, debido a que el sistema de loot tables y drops dinámicos (`effectiveDrops()`) consulta el ID del bloque en su constructor.
  - Se refactorizó [ModBlocks.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModBlocks.java) para utilizar el método oficial y recomendado de NeoForge `BLOCKS.registerBlock(name, blockFactory, propertiesModifier)`.
  - Esta corrección elimina la excepción `NullPointerException: Block id not set` y resuelve en cascada los errores de valores no enlazados (`unbound value: wereworld:wolfsbane` y `wereworld:foundry`) al inicializar ítems y entidades de bloque.
- **Corrección de `Item id not set` en `BlockItem` y `DoubleHighBlockItem`**:
  - De forma idéntica a los bloques, en Minecraft 26.3 `Item.Properties` requiere que `setId(ResourceKey<Item>)` esté asignado antes de instanciar cualquier `Item` o `BlockItem` (requerido en `Item$Properties.itemIdOrThrow()`).
  - Se corrigieron los métodos `registerBlockWithItem` y `registerDoorBlock` en [ModBlocks.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModBlocks.java) para usar `ModItems.ITEMS.registerItem(name, props -> new BlockItem(block.get(), props))` y `registerItem(name, props -> new DoubleHighBlockItem(block.get(), props))` en lugar de instanciar manualmente un `new Item.Properties()` sin ID preconfigurado.
- **Alineación de Data Pack Worldgen con Minecraft 26.3 (Solución al bloqueo en "Preparing for world creation...")**:
  - En Minecraft 26.3, el formato y deserialización de features de worldgen cambió con respecto a versiones previas:
    1. El directorio de configured features se simplificó de `worldgen/configured_feature/` a `worldgen/feature/`.
    2. El esquema de `TreeConfiguration` en `dark_pine_tree.json` eliminó el objeto envoltorio `"config": { ... }` aplanando las claves al nivel raíz, y requiere obligatoriamente `below_trunk_provider` (`"minecraft:soil_beneath_tree"`), además de cambiar `simple_state_provider` con `state: { Name: ... }` por la sintaxis moderna `{ id: ... }`.
    3. En `wolfsbane_patch.json`, el tipo de feature `minecraft:flower` ya no existe en el registro de tipos (`feature_type`), siendo sustituido por `minecraft:simple_block` con `to_place: { id: "wereworld:wolfsbane" }`. En `wolfsbane_border_patch.json` se configuró el patrón canónico con generador de dispersión trapezoidal.
  - Estas correcciones eliminan las excepciones de `RegistryDataLoader` que bloqueaban la congelación de registros al entrar a la pantalla de un jugador o creación de mundo.
- **Alineación de Recetas Data Pack a Minecraft 26.3 (Solución al fallo de RegistryDataLoader)**:
  - En Minecraft 26.3, el sistema de recetas de vanilla y NeoForge modernizó los codecs de `Ingredient`:
    1. Las claves de recetas con forma (`key`), listas de ingredientes sin forma (`ingredients`), entradas de herrería (`template`, `base`, `addition`) e ingredientes de cocción (`ingredient`) ya no aceptan mapas tipo objeto `{"item": "..."}` ni `{"tag": "..."}`. Deben especificarse como cadenas de texto directamente (`"wereworld:ingot"` o `"#c:ingots/..."`) o arrays planos de cadenas.
    2. Las categorías de recetas de la mesa de trabajo (`crafting_shaped` y `crafting_shapeless`) están limitadas a `building`, `redstone`, `equipment` y `misc`. Categorías obsoletas como `tools` o `combat` fueron migradas a `equipment`, y `decorations` a `building`.
    3. Se migraron 95 archivos de recetas en `data/wereworld/recipe/` a esta sintaxis canónica, resolviendo completamente las excepciones de `RegistryDataLoader` (`No key type in MapLike`, `List is too short: 0`, `Unknown element name:tools`).
- **Sistema de Diagnóstico Temporal de Carga (`ModDiagnostics`)**:
  - Se implementó la clase [ModDiagnostics.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/event/ModDiagnostics.java) con `@EventBusSubscriber` suscrita a los eventos de ciclo de vida del servidor y del mundo (`ServerAboutToStartEvent`, `ServerStartingEvent`, `ServerStartedEvent`, `LevelEvent.Load`, `TagsUpdatedEvent`, `ServerStoppingEvent`).
  - Imprime trazas informativas con el prefijo `[WereWorld-Diagnostics]` en la consola y `latest.log` para monitorear en tiempo real la transición de pantallas y preparación del mundo.
- **Alineación de Modelos y Blockstates**:
  - Actualizado el blockstate de `steel_pressure_plate.json` para mapear las variantes del enum `WeightedPressurePlateBlock` (`power=0` para arriba y `power=1..15` para presionado).
  - Actualizados los modelos de puertas (`steel_door_*` y `dark_pine_door_*`) para heredar de los modelos parentales canónicos de Minecraft 26.3 (`door_bottom_left`, `door_bottom_right`, `door_top_left`, `door_top_right`).
- **Verificación Completa de Ejecución y Corrección de Pestaña Creativa**:
  - Se probó el ciclo de arranque de cliente completo mediante `runClient` en NeoForge 26.3.0.103 / Java 25, comprobando que se inicia el servidor integrado, se generan los chunks y el jugador entra al mundo sin bloqueos.
  - **Corrección de Duplicado en Pestaña Creativa (`ModCreativeModeTabs`)**:
    - Al abrir el inventario creativo en NeoForge 26.3, `CreativeModeTab$ItemDisplayParameters.accept(ItemStack)` lanza una excepción estricta `IllegalArgumentException` si se registra dos veces el mismo ítem.
    - Se eliminó la llamada duplicada de `ModBlocks.LARGE_GLASS_JAR.get()` en la línea 109 de [ModCreativeModeTabs.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModCreativeModeTabs.java), conservando únicamente su entrada en la sección de fermentación y levaduras (`ModItems.LARGE_GLASS_JAR.get()`).
  - Artefacto JAR re-empaquetado y actualizado en `E:\Mods neoforge\WereWorld\wereworld-1.0.0.jar` y `build/libs/wereworld-1.0.0.jar`.

### Corrección Integral de Modelos de Ítems, Texturas de Licántropos, Armaduras, Huevos Generadores y Generación de Bioma (Minecraft 26.3)
- **Migración Integral al Sistema de Modelos de Ítems de Minecraft 26.3 (`assets/wereworld/items/*.json`)**:
  - En Minecraft 1.21.4+ / 26.3, el motor de renderizado de ítems `ItemModelManager` dejó de resolver directamente los archivos de `models/item/`, requiriendo un archivo de definición en `assets/<namespace>/items/<id>.json` para cada ítem registrado.
  - La ausencia de este directorio producía advertencias continuas de `Missing item model for location wereworld:...` y hacía que todos los ítems mostraran la textura faltante (cuadro negro y morado) en la pestaña del mod, en la mano del jugador y en el suelo.
  - Se generaron los 127 archivos de definición en [assets/wereworld/items/](file:///e:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/items) enlazando limpiamente cada ítem a su modelo en `wereworld:item/*`, restaurando el renderizado completo de todos los bloques, herramientas, armaduras y consumibles.
- **Corrección de Huevos Generadores (`SpawnEggItem`)**:
  - En [ModItems.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModItems.java), `WEREWOLF_SPAWN_EGG` y `ALPHA_WEREWOLF_SPAWN_EGG` estaban registrados como instancias de la clase genérica `Item` sin interacción al hacer clic derecho.
  - Se actualizaron sus fábricas para instanciar `net.minecraft.world.item.SpawnEggItem` e invocar el método nativo de Minecraft 26.3 `props.spawnEgg(ModEntities.WEREWOLF.get())` y `props.spawnEgg(ModEntities.ALPHA_WEREWOLF.get())`, permitiendo generar licántropos y licántropos alfa al hacer clic derecho en bloques.
- **Rediseño y Desacoplamiento de UVs del Modelo y Texturas de Licántropos**:
  - En [WerewolfModel.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/model/WerewolfModel.java), la escala anterior de 64x64 producía severos solapamientos entre partes (la textura del hocico y mandíbula sobrepasaba el ancho de la textura a 72px, las orejas solapaban el cráneo, el torso solapaba los brazos y las piernas colisionaban con el abdomen y la cola), y los ojos estaban dibujados en la parte superior del cráneo en lugar de la cara frontal.
  - Se rediseñó el mapa UV a escala **128x128 sin solapamientos**:
    - Cráneo (`9x8x8` en `0, 0`), Hocico (`5x4x6` en `36, 0`), Mandíbula (`5x2x5` en `60, 0`), Oreja derecha (`2x3x1` en `82, 0`), Oreja izquierda (`2x3x1` en `90, 0`), Pecho (`16x20x10` en `0, 20`), Abdomen (`13x10x7` en `0, 54`), Brazo derecho (`6x24x6` en `56, 20`), Brazo izquierdo (`6x24x6` en `82, 20`), Pierna derecha (`6x14x6` en `44, 54`), Pierna izquierda (`6x14x6` en `70, 54`) y Cola (`4x12x4` en `96, 54`).
  - Se regeneraron las texturas de 128x128 para `werewolf.png` y `alpha_werewolf.png` con ojos lupinos en la cara frontal (ámbar para común, carmesí demoníaco para alfa), colmillos superiores e inferiores en el hocico y mandíbula, pelaje pectoral diferenciado, garras oscuras en manos y patas, e interior de orejas afelpado.
- **Corrección de Texturas de Armadura Humanoide (Casco y Rostro)**:
  - Las capas de armadura en `textures/entity/equipment/humanoid/` para plata, acero y wolfita tenían la región frontal de la cabeza (`x: 8..16, y: 8..16`) totalmente opaca con un patrón cuadriculado, tapando la cara del jugador como una reja cerrada.
  - Se regeneraron las texturas de casco/pechera/botas (`humanoid`) y pantalones (`humanoid_leggings`) para Plata, Acero y Wolfita adaptadas a las plantillas canónicas de armadura de Minecraft (dejando despejada la apertura frontal del visor/rostro del jugador) y aplicando paletas metálicas de alto contraste (plateado brillante, acero templado oscuro y wolfita mística púrpura con bordes carmesí).
- **Corrección de Prefijo de Traducción en Bloques (`useBlockDescriptionPrefix`)**:
  - En [ModBlocks.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModBlocks.java), se agregó `props.useBlockDescriptionPrefix()` a la creación de `BlockItem` y `DoubleHighBlockItem`.
  - Se sincronizó [en_us.json](file:///e:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/lang/en_us.json) para incluir tanto las claves `block.wereworld.*` como `item.wereworld.*`, resolviendo nombres no traducidos como `item.wereworld.raw_lead_block`.
- **Inyección Dinámica del Bioma Dark Pine Forest en el Overworld y Corrección de Ciclo de Características (`FeatureSorter`)**:
  - Se implementó la clase [ModBiomeInjector.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/worldgen/ModBiomeInjector.java) suscrita a `ServerAboutToStartEvent`.
  - Inyecta dinámicamente `wereworld:dark_pine_forest` en la lista de parámetros climáticos `MultiNoiseBiomeSourceParameterLists.OVERWORLD`, asociándolo a las regiones de taigas, taigas antiguas y bosques oscuros.
  - **Corrección de `Feature order cycle found [old_growth_pine_taiga, dark_pine_forest]`**:
    - El algoritmo de ordenación topológica de Minecraft `FeatureSorter.buildFeaturesPerStep()` detectó un ciclo cerrado de dependencias entre `minecraft:old_growth_pine_taiga` y `wereworld:dark_pine_forest` debido a que en el paso de decoración vegetal (`features[9]`) `patch_dead_bush` estaba listado antes de `patch_large_fern`, mientras que en los biomas vanilla el orden estricto es `patch_large_fern` $\rightarrow$ `patch_dead_bush`. Además, los minerales estaban ubicados en el índice 7 en vez del índice canónico 6.
    - Se reestructuró [dark_pine_forest.json](file:///e:/Mods%20neoforge/WereWorld/src/main/resources/data/wereworld/worldgen/biome/dark_pine_forest.json) adoptando la secuencia de 11 pasos y el orden canónico de features vegetales vanilla (`patch_large_fern`, árboles y acónito personalizados, `patch_grass_taiga`, `patch_dead_bush` y setas), eliminando el ciclo por completo.
  - Esto permite que el comando `/locate biome wereworld:dark_pine_forest` encuentre el bioma exitosamente y que el motor de generación mundial cree naturalmente bosques oscuros de pinos en el mundo sin crashes.
- **Compilación y Empaquetado**:
  - Compilación local completa ejecutada con Gradle 9.2.1 / Java 25 exitosa (`BUILD SUCCESSFUL in 2s`) con 0 errores y 0 warnings.
  - Artefactos actualizados en `E:\Mods neoforge\WereWorld\wereworld-1.0.0.jar` y `E:\Mods neoforge\wereworld-1.0.0.jar`.

### Línea de Licores, Bebidas Alcohólicas y Elixires Míticos
- **Barril de Bebidas (`BeverageBarrelBlock` y `BeverageBarrelBlockEntity`)**:
  - Estación de maceración y fermentación de bebidas alcohólicas con espita de metal y zunchos de acero.
  - Crafteo: Barril vanilla central rodeado por lingotes de acero y tablones de madera.
  - Admite agua, ingrediente base y levadura para licor (`wereworld:brewer_yeast`). Ciclo de 1 minuto (1200 ticks) que rinde 3 botellas servibles con botellas de cristal vacías.
- **Hidromiel (`mead_bottle` y `MeadDrunkennessEffect`)**:
  - Fermentado en el barril con agua, botella de miel y levadura para licor (rinde 3 botellas).
  - Otorga **Fuerza III** durante 5 minutos (6000 ticks).
  - **Efecto de Embriaguez en Proyectiles**: Todos los proyectiles disparados o lanzados por el jugador (flechas, tridentes, perlas de ender, bolas de nieve) sufren desviaciones angulares aleatorias en su trayectoria por la falta de puntería ebria.
- **Licor Puro (`pure_liquor_bottle`)**:
  - Fermentado con agua, azúcar y levadura para licor (rinde 3 botellas).
  - Confiere **Náuseas I** durante 15 segundos y **Fuerza IV** durante 1 minuto y 15 segundos (1500 ticks).
- **Botella de Destilado (`distilled_spirit_bottle`)**:
  - Obtenida al cocer Licor Puro en cualquier horno, ahumador, fogata u horno para pan.
- **Alcohol Antiséptico (`antiseptic_alcohol` y `AntisepticProtectionEffect`)**:
  - Obtenido al enfriar la botella de destilado en un bioma helado, en agua con hielo o interactuando con bloques de hielo/nieve.
  - Al beberse, elimina inmediatamente todos los efectos perjudiciales, vacía por completo la barra de saturación metabólica del jugador y otorga **inmunidad total a Hambre, Wither y Debilidad durante 60 minutos (72000 ticks)**.
- **Licor de Frutas (`fruit_liquor_bottle`)**:
  - Crafteo: Licor puro + cualquier fruta (`#wereworld:fruits`).
  - Confiere los efectos del licor puro (Náuseas I por 15s y Fuerza IV por 75s) más **Velocidad II** y **Prisa Minera II** durante 2 minutos (2400 ticks).
- **Elixir de Canalización Canina (`canine_channeling_elixir` y `CanineChannelingEffect`)**:
  - Crafteo: Licor puro + vial de sangre de licántropo + levadura para licor.
  - Activo durante la noche en jugadores licántropos: Confiere **Regeneración IV** durante 3 minutos y **aumenta en +1 todos los atributos alfa de licántropo cada 15 segundos (acumulable)**.
- **Alcohol Ardiente de la Purificación (`burning_purification_alcohol`, `BurningPurificationEffect` y `PurificationExhaustionEffect`)**:
  - Crafteo: Lingote de plata + alcohol antiséptico.
  - Durante 1 minuto y 30 segundos (1800 ticks): El jugador recibe 1 punto de daño por segundo de fuego sagrado interno, pero es totalmente inmune a la infección licántropa y recibe **-80% de daño de no-muertos, licántropos salvajes y jugadores licántropos**.
  - Al finalizar los 90 segundos: Sufre la Resaca de Purificación durante 3 minutos (+80% daño recibido de no-muertos y licántropos, y eficacia de armadura reducida a la mitad).
- **Conexión con la Diosa Lunar (`lunar_goddess_connection`, `LunarGoddessConnectionEffect` y `LunarGoddessExhaustionEffect`)**:
  - Crafteo supremo: Elixir de canalización canina + lingote de Wolfita + manzana dorada encantada.
  - Exclusivo para licántropos durante 1 Hora (72000 ticks):
    - Eleva todos los stats de licantropía al máximo (20) o +50% adicional (30) si ya estaban maximizados.
    - **Inmortalidad residual**: La salud no puede bajar de 1 punto de vida (0.5 corazón). Si cae a 1 punto, se suspende el incremento adicional de stats.
    - **Poder devastador**: Inflige **+50% de daño adicional** y **todos los ataques son críticos garantizados**.
  - Al expirar: Sufre la Resaca de la Diosa Lunar durante 30 minutos (vida máxima reducida a 2 PV / 1 corazón, daño reducido a 1 punto e imposibilidad total de conectar golpes críticos).
- **Recursos, Modelos y Texturas**:
  - 8 texturas pixel art de botellas de licor y texturas de bloque de barril con frontal de grifo activo y en reposo.
  - Modelos y blockstates para `beverage_barrel`.
  - Recetas de crafteo, tags de frutas `#wereworld:fruits`, recetas de destilación y loot table.
  - Registro en `ModCreativeModeTabs` y traducciones en `en_us.json`.
- **Validación y Compilación**:
  - Compilación local completa con Gradle 9.2.1 exitosa (`BUILD SUCCESSFUL in 10s`) con 0 errores y 0 warnings.

### Bioma de Licántropos: Bosque Oscuro (`dark_pine_forest`) y Familia de Madera Pino Oscuro
- **Bioma Bosque Oscuro (`wereworld:dark_pine_forest`)**:
  - Nuevo bioma de atmósfera tenebrosa, niebla espesa y dosel cerrado de coníferas oscuras.
  - Clima frío de coníferas (temperatura 0.25, caída de lluvia 0.8), niebla atmosférica oscura (`#1a2524`), cielo encapotado nocturno (`#77999c`), aguas profundas azul oscuro (`#233442`) y follaje verde pino profundo (`#27492b`).
  - Tags de bioma: `#minecraft:is_overworld`, `#minecraft:is_forest`, `#minecraft:is_taiga`.
- **Reglas de Aparición de Mobs en el Bosque Oscuro**:
  - **Nocturno**: Alta tasa de aparición de licántropos (`wereworld:werewolf`, peso 100 en grupos de 2-4) y licántropos alfa (`wereworld:alpha_werewolf`, peso 15 en solitario).
  - **Exclusión Hostil Total**: En este bioma NO se generan de forma natural otros monstruos hostiles vanilla (zombies, esqueletos, creepers, arañas, etc.).
    - Implementado mediante la exclusión de spawners en la configuración del bioma y reforzado activamente a través de `DarkForestMobHandler` cancelando los eventos `MobSpawnEvent.PositionCheck` y `EntityJoinLevelEvent` para cualquier entidad clasificada como `Enemy` fuera de los licántropos.
  - **Diurno / Criaturas**: Generación abundante de lobos (`minecraft:wolf`, peso 60 en manadas de 4-8), zorros y conejos.
  - **Variantes Climáticas Aleatorias de Lobos**:
    - Al spawnear lobos dentro del bioma `dark_pine_forest`, el handler intercepta su generación y les asigna aleatoriamente una de las 9 variantes climáticas registradas (`WolfVariants.PALE`, `WOODS`, `ASHEN`, `BLACK`, `CHESTNUT`, `RUSTY`, `SPOTTED`, `STRIPED`, `SNOWY`).
- **Generación de Acónito (`wereworld:wolfsbane`) en Bordes**:
  - Configurado en `worldgen/configured_feature/wolfsbane_patch.json` y `worldgen/placed_feature/wolfsbane_border_patch.json`.
  - Aparece con una probabilidad y densidad significativamente mayor en las zonas de transición y bordes hacia otros biomas contiguos.
- **Familia Completa de Madera de Pino Oscuro (`dark_pine`)**:
  - **Tronco (`dark_pine_log`)** y **Leño (`dark_pine_wood`)**: Madera de conífera con corteza de surcos profundos y anillos de crecimiento oscuro.
  - **Tronco sin corteza (`stripped_dark_pine_log`)** y **Leño sin corteza (`stripped_dark_pine_wood`)**: Duramen pulido de tono ámbar oscuro / cedro ahumado.
  - **Descortezado con Hacha (`DarkPineAxeStripHandler`)**:
    - El jugador puede hacer click derecho con cualquier hacha (`#minecraft:axes`) para descortezar troncos y leños, reproduciendo el sonido `SoundEvents.AXE_STRIP`, consumiendo durabilidad de la herramienta y manteniendo la orientación original del eje (`AXIS`).
  - **Hojas (`dark_pine_leaves`)**: Agujas densas de pino oscuro con transparencia y soporte para corte con tijeras / toques de seda o drops de sapling con fortuna.
  - **Brote de Pino Oscuro (`dark_pine_sapling`)**: Plantón que crece en árboles de pino oscuro mediante harina de hueso o crecimiento natural.
  - **Tablones (`dark_pine_planks`)**: Tablones de color marrón oscuro cálido con compatibilidad para crafteo manual y de aserradero.
  - **Variantes de Construcción**:
    - Escaleras (`dark_pine_stairs`)
    - Losas (`dark_pine_slab`)
    - Vallas (`dark_pine_fence`)
    - Puertas de valla (`dark_pine_fence_gate`)
    - Puertas (`dark_pine_door`)
    - Trampillas (`dark_pine_trapdoor`)
    - Placas de presión (`dark_pine_pressure_plate`)
    - Botones (`dark_pine_button`)
- **Compatibilidad Total de Tags y Crafteos**:
  - Tags de bloques e ítems integrados en `#minecraft:logs`, `#minecraft:logs_that_burn`, `#wereworld:dark_pine_logs`, `#minecraft:planks`, `#minecraft:leaves`, `#minecraft:saplings`, `#minecraft:wooden_stairs`, `#minecraft:wooden_slabs`, `#minecraft:wooden_fences`, `#minecraft:fence_gates`, `#minecraft:wooden_doors`, `#minecraft:wooden_trapdoors`, `#minecraft:wooden_pressure_plates`, `#minecraft:wooden_buttons`, `#minecraft:mineable/axe` y `#minecraft:mineable/hoe`.
  - Recetas completas de tablones (x4 desde troncos/leños normales o descortezados), leños (x3 con 4 troncos), y todas las recetas canónicas de carpintería y construcción.
  - Tablas de saqueo (loot tables) para todos los bloques.
  - Texturas pixel art 16x16 personalizadas para cada bloque, componente y modelo de item.
- **Registro y Localización**:
  - Bloques e ítems incorporados en `ModBlocks`, `ModItems`, pestañas de Construcción/Natural en `WereWorld` y en la pestaña del mod `ModCreativeModeTabs`.
  - Traducciones completas en `en_us.json` incluyendo nombre del bioma y bloques.
- **Validación y Compilación**:
  - Compilación local completa con Gradle 9.2.1 exitosa (`BUILD SUCCESSFUL in 8s`) con 0 errores y 0 warnings.

### Corrección de Inicialización en Tiempo de Ejecución (Minecraft 26.3 / NeoForge)
- **Corrección de `Block id not set` en `BlockBehaviour.Properties`**:
  - En Minecraft 26.3, `BlockBehaviour` requiere obligatoriamente que `BlockBehaviour.Properties.setId(ResourceKey<Block>)` sea invocado antes de instanciar cualquier bloque, debido a que el sistema de loot tables y drops dinámicos (`effectiveDrops()`) consulta el ID del bloque en su constructor.
  - Se refactorizó [ModBlocks.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModBlocks.java) para utilizar el método oficial y recomendado de NeoForge `BLOCKS.registerBlock(name, blockFactory, propertiesModifier)`.
  - Esta corrección elimina la excepción `NullPointerException: Block id not set` y resuelve en cascada los errores de valores no enlazados (`unbound value: wereworld:wolfsbane` y `wereworld:foundry`) al inicializar ítems y entidades de bloque.
- **Corrección de `Item id not set` en `BlockItem` y `DoubleHighBlockItem`**:
  - De forma idéntica a los bloques, en Minecraft 26.3 `Item.Properties` requiere que `setId(ResourceKey<Item>)` esté asignado antes de instanciar cualquier `Item` o `BlockItem` (requerido en `Item$Properties.itemIdOrThrow()`).
  - Se corrigieron los métodos `registerBlockWithItem` y `registerDoorBlock` en [ModBlocks.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModBlocks.java) para usar `ModItems.ITEMS.registerItem(name, props -> new BlockItem(block.get(), props))` y `registerItem(name, props -> new DoubleHighBlockItem(block.get(), props))` en lugar de instanciar manualmente un `new Item.Properties()` sin ID preconfigurado.
- **Alineación de Data Pack Worldgen con Minecraft 26.3 (Solución al bloqueo en "Preparing for world creation...")**:
  - En Minecraft 26.3, el formato y deserialización de features de worldgen cambió con respecto a versiones previas:
    1. El directorio de configured features se simplificó de `worldgen/configured_feature/` a `worldgen/feature/`.
    2. El esquema de `TreeConfiguration` en `dark_pine_tree.json` eliminó el objeto envoltorio `"config": { ... }` aplanando las claves al nivel raíz, y requiere obligatoriamente `below_trunk_provider` (`"minecraft:soil_beneath_tree"`), además de cambiar `simple_state_provider` con `state: { Name: ... }` por la sintaxis moderna `{ id: ... }`.
    3. En `wolfsbane_patch.json`, el tipo de feature `minecraft:flower` ya no existe en el registro de tipos (`feature_type`), siendo sustituido por `minecraft:simple_block` con `to_place: { id: "wereworld:wolfsbane" }`. En `wolfsbane_border_patch.json` se configuró el patrón canónico con generador de dispersión trapezoidal.
  - Estas correcciones eliminan las excepciones de `RegistryDataLoader` que bloqueaban la congelación de registros al entrar a la pantalla de un jugador o creación de mundo.
- **Alineación de Recetas Data Pack a Minecraft 26.3 (Solución al fallo de RegistryDataLoader)**:
  - En Minecraft 26.3, el sistema de recetas de vanilla y NeoForge modernizó los codecs de `Ingredient`:
    1. Las claves de recetas con forma (`key`), listas de ingredientes sin forma (`ingredients`), entradas de herrería (`template`, `base`, `addition`) e ingredientes de cocción (`ingredient`) ya no aceptan mapas tipo objeto `{"item": "..."}` ni `{"tag": "..."}`. Deben especificarse como cadenas de texto directamente (`"wereworld:ingot"` o `"#c:ingots/..."`) o arrays planos de cadenas.
    2. Las categorías de recetas de la mesa de trabajo (`crafting_shaped` y `crafting_shapeless`) están limitadas a `building`, `redstone`, `equipment` y `misc`. Categorías obsoletas como `tools` o `combat` fueron migradas a `equipment`, y `decorations` a `building`.
    3. Se migraron 95 archivos de recetas en `data/wereworld/recipe/` a esta sintaxis canónica, resolviendo completamente las excepciones de `RegistryDataLoader` (`No key type in MapLike`, `List is too short: 0`, `Unknown element name:tools`).
- **Sistema de Diagnóstico Temporal de Carga (`ModDiagnostics`)**:
  - Se implementó la clase [ModDiagnostics.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/event/ModDiagnostics.java) con `@EventBusSubscriber` suscrita a los eventos de ciclo de vida del servidor y del mundo (`ServerAboutToStartEvent`, `ServerStartingEvent`, `ServerStartedEvent`, `LevelEvent.Load`, `TagsUpdatedEvent`, `ServerStoppingEvent`).
  - Imprime trazas informativas con el prefijo `[WereWorld-Diagnostics]` en la consola y `latest.log` para monitorear en tiempo real la transición de pantallas y preparación del mundo.
- **Alineación de Modelos y Blockstates**:
  - Actualizado el blockstate de `steel_pressure_plate.json` para mapear las variantes del enum `WeightedPressurePlateBlock` (`power=0` para arriba y `power=1..15` para presionado).
  - Actualizados los modelos de puertas (`steel_door_*` y `dark_pine_door_*`) para heredar de los modelos parentales canónicos de Minecraft 26.3 (`door_bottom_left`, `door_bottom_right`, `door_top_left`, `door_top_right`).
- **Verificación Completa de Ejecución y Corrección de Pestaña Creativa**:
  - Se probó el ciclo de arranque de cliente completo mediante `runClient` en NeoForge 26.3.0.103 / Java 25, comprobando que se inicia el servidor integrado, se generan los chunks y el jugador entra al mundo sin bloqueos.
  - **Corrección de Duplicado en Pestaña Creativa (`ModCreativeModeTabs`)**:
    - Al abrir el inventario creativo en NeoForge 26.3, `CreativeModeTab$ItemDisplayParameters.accept(ItemStack)` lanza una excepción estricta `IllegalArgumentException` si se registra dos veces el mismo ítem.
    - Se eliminó la llamada duplicada de `ModBlocks.LARGE_GLASS_JAR.get()` en la línea 109 de [ModCreativeModeTabs.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModCreativeModeTabs.java), conservando únicamente su entrada en la sección de fermentación y levaduras (`ModItems.LARGE_GLASS_JAR.get()`).
  - Artefacto JAR re-empaquetado y actualizado en `E:\Mods neoforge\WereWorld\wereworld-1.0.0.jar` y `build/libs/wereworld-1.0.0.jar`.

### Corrección Integral de Modelos de Ítems, Texturas de Licántropos, Armaduras, Huevos Generadores y Generación de Bioma (Minecraft 26.3)
- **Migración Integral al Sistema de Modelos de Ítems de Minecraft 26.3 (`assets/wereworld/items/*.json`)**:
  - En Minecraft 1.21.4+ / 26.3, el motor de renderizado de ítems `ItemModelManager` dejó de resolver directamente los archivos de `models/item/`, requiriendo un archivo de definición en `assets/<namespace>/items/<id>.json` para cada ítem registrado.
  - La ausencia de este directorio producía advertencias continuas de `Missing item model for location wereworld:...` y hacía que todos los ítems mostraran la textura faltante (cuadro negro y morado) en la pestaña del mod, en la mano del jugador y en el suelo.
  - Se generaron los 127 archivos de definición en [assets/wereworld/items/](file:///e:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/items) enlazando limpiamente cada ítem a su modelo en `wereworld:item/*`, restaurando el renderizado completo de todos los bloques, herramientas, armaduras y consumibles.
- **Corrección de Huevos Generadores (`SpawnEggItem`)**:
  - En [ModItems.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModItems.java), `WEREWOLF_SPAWN_EGG` y `ALPHA_WEREWOLF_SPAWN_EGG` estaban registrados como instancias de la clase genérica `Item` sin interacción al hacer clic derecho.
  - Se actualizaron sus fábricas para instanciar `net.minecraft.world.item.SpawnEggItem` e invocar el método nativo de Minecraft 26.3 `props.spawnEgg(ModEntities.WEREWOLF.get())` y `props.spawnEgg(ModEntities.ALPHA_WEREWOLF.get())`, permitiendo generar licántropos y licántropos alfa al hacer clic derecho en bloques.
- **Rediseño y Desacoplamiento de UVs del Modelo y Texturas de Licántropos**:
  - En [WerewolfModel.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/client/model/WerewolfModel.java), la escala anterior de 64x64 producía severos solapamientos entre partes (la textura del hocico y mandíbula sobrepasaba el ancho de la textura a 72px, las orejas solapaban el cráneo, el torso solapaba los brazos y las piernas colisionaban con el abdomen y la cola), y los ojos estaban dibujados en la parte superior del cráneo en lugar de la cara frontal.
  - Se rediseñó el mapa UV a escala **128x128 sin solapamientos**:
    - Cráneo (`9x8x8` en `0, 0`), Hocico (`5x4x6` en `36, 0`), Mandíbula (`5x2x5` en `60, 0`), Oreja derecha (`2x3x1` en `82, 0`), Oreja izquierda (`2x3x1` en `90, 0`), Pecho (`16x20x10` en `0, 20`), Abdomen (`13x10x7` en `0, 54`), Brazo derecho (`6x24x6` en `56, 20`), Brazo izquierdo (`6x24x6` en `82, 20`), Pierna derecha (`6x14x6` en `44, 54`), Pierna izquierda (`6x14x6` en `70, 54`) y Cola (`4x12x4` en `96, 54`).
  - Se regeneraron las texturas de 128x128 para `werewolf.png` y `alpha_werewolf.png` con ojos lupinos en la cara frontal (ámbar para común, carmesí demoníaco para alfa), colmillos superiores e inferiores en el hocico y mandíbula, pelaje pectoral diferenciado, garras oscuras en manos y patas, e interior de orejas afelpado.
- **Corrección de Texturas de Armadura Humanoide (Casco y Rostro)**:
  - Las capas de armadura en `textures/entity/equipment/humanoid/` para plata, acero y wolfita tenían la región frontal de la cabeza (`x: 8..16, y: 8..16`) totalmente opaca con un patrón cuadriculado, tapando la cara del jugador como una reja cerrada.
  - Se regeneraron las texturas de casco/pechera/botas (`humanoid`) y pantalones (`humanoid_leggings`) para Plata, Acero y Wolfita adaptadas a las plantillas canónicas de armadura de Minecraft (dejando despejada la apertura frontal del visor/rostro del jugador) y aplicando paletas metálicas de alto contraste (plateado brillante, acero templado oscuro y wolfita mística púrpura con bordes carmesí).
- **Corrección de Prefijo de Traducción en Bloques (`useBlockDescriptionPrefix`)**:
  - En [ModBlocks.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/registry/ModBlocks.java), se agregó `props.useBlockDescriptionPrefix()` a la creación de `BlockItem` y `DoubleHighBlockItem`.
  - Se sincronizó [en_us.json](file:///e:/Mods%20neoforge/WereWorld/src/main/resources/assets/wereworld/lang/en_us.json) para incluir tanto las claves `block.wereworld.*` como `item.wereworld.*`, resolviendo nombres no traducidos como `item.wereworld.raw_lead_block`.
- **Inyección Dinámica del Bioma Dark Pine Forest en el Overworld y Corrección de Ciclo de Características (`FeatureSorter`)**:
  - Se implementó la clase [ModBiomeInjector.java](file:///e:/Mods%20neoforge/WereWorld/src/main/java/com/wereworld/worldgen/ModBiomeInjector.java) suscrita a `ServerAboutToStartEvent`.
  - Inyecta dinámicamente `wereworld:dark_pine_forest` en la lista de parámetros climáticos `MultiNoiseBiomeSourceParameterLists.OVERWORLD`, asociándolo a las regiones de taigas, taigas antiguas y bosques oscuros.
  - **Corrección de `Feature order cycle found [old_growth_pine_taiga, dark_pine_forest]`**:
    - El algoritmo de ordenación topológica de Minecraft `FeatureSorter.buildFeaturesPerStep()` detectó un ciclo cerrado de dependencias entre `minecraft:old_growth_pine_taiga` y `wereworld:dark_pine_forest` debido a que en el paso de decoración vegetal (`features[9]`) `patch_dead_bush` estaba listado antes de `patch_large_fern`, mientras que en los biomas vanilla el orden estricto es `patch_large_fern` $\rightarrow$ `patch_dead_bush`. Además, los minerales estaban ubicados en el índice 7 en vez del índice canónico 6.
    - Se reestructuró [dark_pine_forest.json](file:///e:/Mods%20neoforge/WereWorld/src/main/resources/data/wereworld/worldgen/biome/dark_pine_forest.json) adoptando la secuencia de 11 pasos y el orden canónico de features vegetales vanilla (`patch_large_fern`, árboles y acónito personalizados, `patch_grass_taiga`, `patch_dead_bush` y setas), eliminando el ciclo por completo.
  - Esto permite que el comando `/locate biome wereworld:dark_pine_forest` encuentre el bioma exitosamente y que el motor de generación mundial cree naturalmente bosques oscuros de pinos en el mundo sin crashes.
- **Compilación y Empaquetado**:
  - Compilación local completa ejecutada con Gradle 9.2.1 / Java 25 exitosa (`BUILD SUCCESSFUL in 2s`) con 0 errores y 0 warnings.
  - Artefactos actualizados en `E:\Mods neoforge\WereWorld\wereworld-1.0.0.jar` y `E:\Mods neoforge\wereworld-1.0.0.jar`.
