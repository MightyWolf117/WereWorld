# WereWorld - Documento de Conceptos, Contenido y Requerimientos

Este documento sirve como registro vivo de las mecánicas, contenido planificado e implementado, y el seguimiento de dependencias/librerías externas necesarias para el desarrollo del mod **WereWorld** en **NeoForge (Minecraft 26.3)**.

---

## 1. Visión General del Proyecto
* **Mod ID**: `wereworld`
* **Nombre**: WereWorld
* **Plataforma**: NeoForge `26.3.0.103`
* **Versión de Minecraft**: `26.3`
* **Entorno de Ejecución**: Java 25 (Oracle JDK 25)
* **Objetivo**: Expandir la experiencia de juego con mecánicas profundas y temáticas (licantropía, metalurgia realista y fantástica, aleaciones avanzadas, efectos de estado por peso y temperatura, alimentos, equipamiento y una interfaz dedicada para el jugador), manteniendo compatibilidad con mods de automatización técnica (ej. Create).
* **Directrices de Arte y Resolución de Texturas**:
  * **Minerales, Items y Bloques Base**: Resolución estándar de **16x16** pixel art fiel al estilo clásico de Minecraft.
  * **Mesas de Trabajo / Estaciones (ej. Fundidora), Armaduras y Mobs / Entidades**: Resolución de **64x64** o superior para garantizar alto nivel de detalle visual e inmersión.

---

## 2. La Fundidora / Horno de Fundición (Foundry)

Estación central de metalurgia y creación de aleaciones del mod. No es un horno convencional; cuenta con una interfaz modular de 4 áreas de trabajo:

```
+------------------------------------------------------------------------+
|                      HORNO DE FUNDICIÓN / FUNDIDORA                     |
+---------------------+-------------------+------------------+-----------+
| ÁREA 1: COMBUSTIBLE | ÁREA 2: TOLVA DE  | ÁREA 3: GUÍA DE  | ÁREA 4:   |
|                     | COMPONENTES       | RECETAS          | SALIDA    |
| - Tanque Fluidos    | - Ranura 1 (max64)| - Selector de    | - Ranura 1|
|   (Lava, fuel mods) | - Ranura 2 (max64)|   aleación       |   (max 64)|
| - Ranura Sólidos    | - Ranura 3 (max64)| - Ajuste de      | - Ranura 2|
|   (Carbón, Bloque   |                   |   proporción por |   (max 64)|
|   Carbón Vegetal)   |                   |   fundición      | Total: 128|
+---------------------+-------------------+------------------+-----------+
```

### Especificación de las 4 Áreas:
1. **Área 1: Combustible Dual (Sólido y Líquido)**:
   * **Combustibles líquidos**: Tanque interno con soporte para cubetas de Lava o combustibles fluidos de otros mods técnicos vía NeoForge Fluid API.
   * **Combustibles sólidos**: Ranura para carbón mineral, carbón vegetal, madera y el nuevo **Bloque de Carbón Vegetal**.
2. **Área 2: Tolva de Componentes (Input)**:
   * **3 ranuras independientes** donde se asignan hasta 3 minerales base simultáneos (capacidad máxima de 64 items por ranura).
3. **Área 3: Guía y Selector de Recetas**:
   * Panel interactivo que permite marcar y fijar la aleación que se desea sintetizar, calibrando el consumo exacto de cada mineral por ciclo de fundición.
4. **Área 4: Almacenamiento de Salida (Output)**:
   * Depósito de producto terminado con capacidad para **2 stacks completos (hasta 128 unidades)** de aleación fundida o subproductos.

### Estructura en el Mundo, Texturas y Crafteo:
* **Dimensiones**: Bloque doble de $2\text{ bloques de largo} \times 1\text{ de alto}$ (similar al volumen de un cofre doble).
  * Mitad Izquierda (`LEFT`): Cámara de combustión, tolva de carbón, boca de fundición y chimenea de escape superior.
  * Mitad Derecha (`RIGHT`): Tanque de cristal reforzado para fluidos, válvulas y diales de medición.
* **Estados y Texturas (Resolución 64x64)**:
  * Color base: Hierro templado y manchado por el calor industrial (*heat-stained iron*) con gradientes térmicos ámbar, azulados y remaches reforzados.
  * **Boca de Fundición**: Color negro mate profundo en estado apagado (`lit=false`); al contener combustible se enciende con fuego incandescente y brasas vivas (`lit=true`), emitiendo luz (nivel 13) y sonido de crepitar de fuego.
  * **Emisión de Humo Constante**: La chimenea superior expulsa partículas de humo continuo (`SMOKE`) y columnas densas (`CAMPFIRE_COSY_SMOKE`) al operar.
* **Receta de Crafteo (3x3 en Mesa de Trabajo)**:
  $$\begin{pmatrix} \text{Bloque de Hierro} & \text{Bloque de Hierro} & \text{Bloque de Hierro} \\ \text{Cubo Vacío} & \text{Bloque de Cobre} & \text{Bloque de Cristal} \\ \text{Horno} & \text{Alto Horno} & \text{Catalizador Mineral del Mod} \end{pmatrix}$$
  * El espacio 9 acepta cualquier mineral base propio del mod (`#wereworld:foundry_catalysts`: plata, plomo o azufre; excluyendo aleaciones).

---

## 3. Mecánicas Especiales y Efectos de Estado

### A. Efecto de Quemadura por Aleación Caliente
* **Detonante**: Retirar manualmente cualquier lingote o producto de aleación recién salido de la Fundidora usando las **manos desnudas** (sin guantes/tenazas de protección).
* **Duración**: **1 día completo en el juego** (24,000 ticks / 20 minutos reales).
* **Alivio / Curación Inmediata**: El efecto de quemadura se disipa instantáneamente si el jugador entra en contacto con **agua** (bloque fuente o corriente de agua).

### B. Efecto de Sobrecarga por Peso de Acero (Heavy Overburden)
El acero es sumamente denso y pesado. Llevarlo en el inventario genera fatiga y reduce la velocidad de movimiento:
* **Fórmula de penalización**:
  * **$-0.1\%$ de velocidad** por cada Lingote de Acero en el inventario.
  * **$-1.0\%$ de velocidad** por cada Bloque de Acero en el inventario.
* **Límite máximo**: Hasta un **$100\%$ de reducción de velocidad**.
* **Condición de Inmovilización**: Si el jugador acumula en su inventario **$\ge 100$ bloques de acero** o **$\ge 1,000$ lingotes de acero**, su velocidad se reduce a 0, quedando **completamente inmovilizado** hasta que retire el exceso de peso de su inventario.

---

## 4. Ciclo de Vida y Pipeline de los Minerales y Metales

### 1. Bloque de Carbón Vegetal (Charcoal Block)
* **Origen**: Crafteo natural en mesa de trabajo: $9\text{ Carbón Vegetal (Charcoal)} \leftrightarrow 1\text{ Bloque de Carbón Vegetal}$ (`charcoal_block`).
* **Propósito**: Combustible ultra eficiente para la Fundidora y fuente de carbono puro para síntesis realista de acero.

---

### 2. Plata (Silver)
* **Extracción**: Vetas en piedra ($Y=32$ a $-16$) y pizarra profunda ($Y=0$ a $-64$). Requiere **Pico de Hierro o superior**. Botín en cofres de aldeas.
* **Drops**: **1 a 2 unidades de Plata Cruda** (`raw_silver`) + escalado con Fortuna. Silk Touch entrega el bloque.
* **Compactado Crudo**: $9\text{ Plata Cruda} \leftrightarrow 1\text{ Bloque de Plata Cruda}$ (`raw_silver_block`).
* **Refinamiento**: Horno (10s) o Alto Horno (5s) $\rightarrow$ **Lingote de Plata** (`silver_ingot`).
* **Fraccionado**: $1\text{ Lingote} \leftrightarrow 9\text{ Pepitas}$ (`silver_nugget`) y $9\text{ Lingotes} \leftrightarrow 1\text{ Bloque de Plata}$ (`silver_block`).
* **Propiedades Místicas**: Mineral sagrado, dañino para licántropos y base para armas y talismanes futuros.

---

### 3. Plomo (Lead) y Plomo Fundido
* **Extracción**: Vetas en piedra y pizarra profunda. Requiere **Pico de Piedra o superior**. Dropea Plomo Crudo (`raw_lead`).
* **Procesamiento Exclusivo en Fundidora**:
  * No se funde en horno convencional en forma de lingote directo.
  * Se procesa en la Fundidora: **5 unidades de Plomo Crudo** + **Carbón** (mineral o vegetal).
  * **Recolección líquida**: El plomo derretido se recolecta exclusivamente con una **Cubeta vacía** $\rightarrow$ **Cubo de Plomo Fundido** (`molten_lead_bucket`).
* **Solidificación por Enfriamiento en Agua**:
  * El jugador vierte el `molten_lead_bucket` en agua (o lo sumerge) para templarlo $\rightarrow$ se convierte en un **Bloque de Plomo** (`lead_block`).
* **Extracción de Lingotes**:
  * El `lead_block` templado se pica con **Pico de Hierro o superior** $\rightarrow$ entrega **9 Lingotes de Plomo** (`lead_ingot`).
* **Fraccionado**: $1\text{ Lingote de Plomo} \leftrightarrow 9\text{ Pepitas de Plomo}$ (`lead_nugget`).

---

### 4. Acero (Steel) - *Aleación Industrial*
* **Naturaleza**: Aleación artificial.
* **Proceso de Síntesis en la Fundidora**:
  * Insumos: $8\text{ Lingotes de Hierro} + 1\text{ Bloque de Carbón}$ (o Bloque de Carbón Vegetal).
  * Salida: **1 Lingote de Acero** (`steel_ingot`).
* **Fraccionado**: $1\text{ Lingote} \leftrightarrow 9\text{ Pepitas de Acero}$ (`steel_nugget`) y $9\text{ Lingotes} \leftrightarrow 1\text{ Bloque de Acero}$ (`steel_block`).
* **Propiedad Estructural Anti-Explosión**:
  * El `steel_block` resiste íntegramente al menos **1 explosión directa de TNT o Creeper** sin destruirse ni fragmentarse (resistencia a explosiones: `1200.0F`).
* **Bloques de Construcción de Acero**:
  * Equivalentes a las variantes del hierro:
    * **Barrotes de Acero (`steel_bars`)**: Reja metálica industrial reforzada.
    * **Puerta de Acero (`steel_door`)**: Puerta blindada de dos bloques de altura.
    * **Trampilla de Acero (`steel_trapdoor`)**: Escotilla de acero reforzada.
    * **Placa de Presión de Acero (`steel_pressure_plate`)**: Placa pesada ponderada (hasta 150 entidades).
    * **Lámpara de Acero (`steel_lantern`)**: Farol de alta resistencia y luminosidad 15.
* **Efecto de Peso**: Afectado por la mecánica de sobrecarga de movimiento (`SteelOverburdenHandler`).

---

### 5. Azufre (Sulfur)
* **Origen y Extracción**:
  * Proviene de bloques de cuevas/biomas de azufre (tanto vanilla como de otros mods) y de vetas de `sulfur_ore`. Requiere Pico de Piedra+.
* **Doble Vía de Procesamiento**:
  * **Bloques del bioma de azufre**: Se procesan en hornos normales y altos hornos $\rightarrow$ otorgan **1 unidad fija de Polvo de Azufre** (`sulfur_dust`).
  * **Mineral de Azufre (`sulfur_ore`)**: La Fundidora lo refina directamente a `sulfur_dust` sin necesidad de reactivos adicionales.
* **Almacenamiento**: $9\text{ Polvos de Azufre} \leftrightarrow 1\text{ Bloque de Azufre}$ (`sulfur_block`).

---

### 6. Metales Fantásticos: Galena y Wolfita (Wolfite)
Los metales de mayor jerarquía mágica y mística del mod:

```
[2x Lingotes de Acero] + [1x Lingote de Plomo] + [5x Polvo de Azufre]
                           │
                           ▼ (Procesado en Fundidora)
                  [Lingote de Galena]
                           │
                           ▼ + [Vial de Sangre de Licántropo] (Mesa de Crafteo)
                  [Lingote de Wolfita]
```

1. **Lingote de Galena (`galena_ingot`)**:
   * Aleación precursora creada en la Fundidora.
   * **Fórmula**: 2 Lingotes de Acero + 1 Lingote de Plomo + 5 unidades de Polvo de Azufre.
2. **Lingote de Wolfita (`wolfite_ingot`)**:
   * Metal mítico activado por sangre mágica.
   * **Crafteo**: 1 Lingote de Galena + 1 **Vial de Sangre de Licántropo** (`werewolf_blood_vial`) en mesa de crafteo.
   * **Propiedades**: Metal supremo para armas, blindajes sagrados y conductividad lunar (a detallar en el módulo de licantropía).

---

## 5. Matriz de Compatibilidad con Automatización (Create y Ecosistema Técnico)

| Elemento | Tag de Mineral (`#c:ores/...`) | Tag de Materia Cruda (`#c:raw_materials/...`) | Tag de Lingote / Polvo | Tag de Bloque de Almacenamiento |
| :--- | :--- | :--- | :--- | :--- |
| **Carbón Vegetal** | *N/A* | *N/A* | `minecraft:charcoal` | `#c:storage_blocks/charcoal` |
| **Plata** | `#c:ores/silver` | `#c:raw_materials/silver` | `#c:ingots/silver`, `#c:nuggets/silver` | `#c:storage_blocks/silver`, `#c:storage_blocks/raw_silver` |
| **Plomo** | `#c:ores/lead` | `#c:raw_materials/lead` | `#c:ingots/lead`, `#c:nuggets/lead` | `#c:storage_blocks/lead`, `#c:storage_blocks/raw_lead` |
| **Acero** | *N/A (Aleación)* | *N/A (Aleación)* | `#c:ingots/steel`, `#c:nuggets/steel` | `#c:storage_blocks/steel` |
| **Azufre** | `#c:ores/sulfur` | `#c:raw_materials/sulfur` | `#c:dusts/sulfur` | `#c:storage_blocks/sulfur` |
| **Galena** | *N/A (Aleación)* | *N/A (Aleación)* | `#c:ingots/galena` | `#c:storage_blocks/galena` |
| **Wolfita** | *N/A (Mítico)* | *N/A (Mítico)* | `#c:ingots/wolfite` | `#c:storage_blocks/wolfite` |

---

## 6. Matriz de Dependencias y Reevaluación de Librerías

| Librería / API | Propósito | Estado | Reevaluación Técnica |
| :--- | :--- | :--- | :--- |
| **NeoForge Fluid API** | Tanque de combustible líquido y Cubo de Plomo Fundido | **Nativa** | Soporta almacenamiento de fluidos (`IFluidHandler`), tanques y cubos sin librerías externas. |
| **NeoForge Container & BlockEntity API** | GUI de 4 áreas de la Fundidora y Mesa de Extracción | **Nativa** | Maneja la sincronización de las 4 áreas, tolvas, barra de combustible y destilación sin dependencias. |
| **Mojang Native Entity Animation & HierarchicalModel** | Modelos 3D complejos, animaciones por fotogramas clave y hitboxes gigantes | **Nativa (Recomendada)** | Sistema oficial de Mojang (usado en Warden, Sniffer, Breeze, Camel). Permite hitbox y geometría no-humanoide, animaciones fluidas y texturas 64x64/128x128 exportables desde Blockbench como Java Class con **cero dependencias externas y 100% de compatibilidad en 26.3 / Java 25**. |
| **GeckoLib / AzureLib** | Modelos y animaciones `.geo.json` | *No recomendada en 26.3* | Dependencia externa que suele presentar incompatibilidades con classloaders y el pipeline gráfico moderno en snapshots y versiones preliminares (26.3) con Java 25. Se opta por el pipeline nativo de Mojang. |
| **JEI (Just Enough Items) / EMI** | Visor de recetas en pantalla | **Alta Prioridad (Dev)** | Esencial para visualizar las recetas de aleación en la Fundidora y la Mesa de Extracción. |
| **Curios API** | Slots de accesorios y talismanes | *Bajo evaluación* | Para equipar talismanes de plata y wolfita en fases de equipamiento. |

---

## 7. Mobs y Entidades: Licántropos y Licántropo Alfa

### A. Licántropo Común (`werewolf`)
* **Aspecto y Hitbox**:
  * Altura de **3 a 4 bloques** ($1.4\text{ m de ancho} \times 3.5\text{ m de alto}$), anatomía corpulenta, garras, fauces prominentes y patas digitígradas.
  * Textura en alta resolución ($64 \times 64$ o superior) con pelaje oscuro y ojos brillantes.
* **Velocidad y Agilidad**:
  * Velocidad diurna: **$1.5\times$ la velocidad base del jugador**.
  * **Modificador Nocturno (Furia de la Noche)**: Durante la noche, su velocidad y resistencia aumentan a **$2\times$**:
    * Resistencia equivalente a un jugador con **armadura de hierro completa** (15 puntos de armadura / $\approx 60\%$ de mitigación de daño físico).
* **Escalado por Dificultad del Mundo**:
  * **Fácil**: $20\text{ PV}$ (10 corazones), $4\text{ de daño por golpe}$ (2 corazones), **$8\%$ de probabilidad de infección**.
  * **Normal**: $35\text{ PV}$ (17.5 corazones), $8\text{ de daño por golpe}$ (4 corazones), **$24\%$ de probabilidad de infección**.
  * **Difícil / Hardcore**: $60\text{ PV}$ (30 corazones), $10\text{ de daño por golpe}$ (5 corazones), **$35\%$ de probabilidad de infección**.
* **Interacciones de Combate y Vulnerabilidades**:
  * **Herramientas y Armas de Plata**: Al ser la plata un metal blando, causan un daño directo mínimo de **$0.5\text{ puntos}$**, pero aplican inmediatamente **Veneno de Plata** con **$6\text{ puntos de daño mágico continuo}$**.
  * **Herramientas y Armas de Wolfita**: Infligen **$2.5\times$ de daño adicional** y provocan una **reducción de velocidad del $25\%$** en el licántropo.
  * **Ataque al Jugador**: Cada golpe reduce la durabilidad de la armadura y el escudo del jugador en **$2\times$**, a menos que el equipo esté fabricado en **Wolfita**.
* **Drops / Botín**:
  * $1\text{ a }5\text{ de Cuero}$ (`minecraft:leather`) y **Restos de Licántropo** (`wereworld:werewolf_remains`), escalados con Saqueo (*Looting*).

---

### B. Licántropo Alfa (`alpha_werewolf`)
* **Aspecto y Hitbox**:
  * **$+50\%$ de tamaño corporal** en comparación con el licántropo común ($2.1\text{ m de ancho} \times 5.25\text{ m de alto}$).
* **Estadísticas Duplicadas ($2\times$)**:
  * Doble de vida y daño respecto a la dificultad, manteniendo la misma resistencia (armadura de hierro full):
    * **Fácil**: $40\text{ PV}$, $8\text{ de daño}$, **$30\%$ de probabilidad de infección**.
    * **Normal**: $70\text{ PV}$, $16\text{ de daño}$, **$50\%$ de probabilidad de infección**.
    * **Difícil / Hardcore**: $120\text{ PV}$, $20\text{ de daño}$, **$75\%$ de probabilidad de infección**.
* **Drops / Botín**:
  * Botín del licántropo normal + **Carne de Licántropo Alfa** (`wereworld:alpha_werewolf_meat`).

---

### C. Efecto de Estado: Infección de Licantropía (`lycanthropy_infection`)
* **Naturaleza del Efecto**: Incurable por métodos convencionales (inmune a Leche y Miel).
* **Duración**: **$15\text{ minutos}$** ($18,000\text{ ticks}$).
* **Transmutación**: Si el jugador sobrevive los 15 minutos sin morir, **se convierte en Licántropo**.
* **Consecuencias en Caso de Muerte**:
  * Si el jugador muere mientras padece la infección:
    * Todas las herramientas en la barra rápida (*hotbar*), mano secundaria y armadura equipada **pierden el $50\%$ de su durabilidad restante**.
    * Si alguna de estas piezas se destruye debido a esta penalización, el jugador sufre una reducción de **$-1\text{ punto de vida máxima}$ durante $30\text{ minutos}$** ($36,000\text{ ticks}$), acumulable hasta un máximo de **$-19\text{ puntos}$** (dejando siempre al menos $1\text{ PV}$ disponible).
* **Método de Cura / Remoción**:
  * Solo puede removerse por comandos de administrador o **consumiendo consecutivamente 2 Pociones de Resistencia a la Licantropía**.
  * Al curarse mediante las pociones, el organismo del jugador sufre un shock inmunológico que le aplica el efecto de **Debilidad durante $30\text{ minutos}$**.

---

## 8. Registro de Estado de Implementación

- [ ] **Fase 1: Materiales Base y Bloques Auxiliares**
  - [x] **Carbón Vegetal**: `charcoal_block` con receta $9 \leftrightarrow 1$.
  - [x] **Plata**: `silver_ore`, `deepslate_silver_ore`, `raw_silver`, `raw_silver_block`, `silver_ingot`, `silver_nugget`, `silver_block` (con drops de Fortuna, recetas de horno, alto horno y crafteos bidireccionales).
  - [x] **Plomo**: `lead_ore`, `deepslate_lead_ore`, `raw_lead`, `raw_lead_block`, `lead_ingot`, `lead_nugget`, `lead_block` (drops de Fortuna con pico de piedra, picado de bloque de plomo a 9 lingotes con pico de hierro, recetas de horno, alto horno y crafteos bidireccionales).
  - [ ] **Plomo Fundido (Fase 2)**: `molten_lead_bucket` y mecánica de enfriamiento en agua.
  - [x] **Acero**: `steel_ingot`, `steel_nugget`, `steel_block` (anti-explosión + mecánica de sobrecarga de peso con inmovilización total a 100 bloques / 1,000 lingotes), más los bloques de construcción equivalentes al hierro (`steel_bars`, `steel_door`, `steel_trapdoor`, `steel_pressure_plate`, `steel_lantern`).
  - [x] **Azufre**: `sulfur_ore`, `sulfur_block`, `sulfur_dust` (textura de polvo cristalino, drops de Fortuna con pico de piedra, recetas de horno, alto horno y crafteos bidireccionales).
  - [x] **Galena y Wolfita**: `galena_ingot`, `werewolf_blood_vial`, `wolfite_ingot`, `wolfite_nugget`, `wolfite_block`.
- [ ] **Fase 2: Estaciones de Trabajo, Alquimia y Efectos de Estado**
  - [x] Bloque de la Fundidora (`FoundryBlock`): Estructura 2x1 con orientación horizontal, mitades izquierda/derecha, estados de combustión (`LIT`), partículas constantes de humo y fuego, resistencia industrial y texturas 64x64.
  - [x] Comportamientos Físicos y Termodinámicos de la Fundidora:
    - [x] Evaporación de corrientes de agua circundantes estilo Nether (sonido de siseo y partículas de humo denso) y generación de columnas de burbujas en fuentes de agua como bloque de magma.
    - [x] Peligro de superficie: quemadura de 8 segundos si el jugador permanece parado encima por más de 15 segundos (300 ticks).
    - [x] Radiación térmica activa: combustión espontánea de bloques inflamables (madera, tablones, hojas, lana, etc.) a 3 bloques a la redonda en cualquier dirección.
  - [x] Crafteo temático de la Fundidora con receta 3x3 y tag `#wereworld:foundry_catalysts`.
  - [x] BlockEntity y GUI de la Fundidora: Interfaz temática industrial ($214 \times 184\text{ px}$), sincronización de 4 áreas, tolva de 3 inputs, 2 outputs (128 unidades), tanque de fluido (4,000 mB), indicador animado de llama de combustible e indicador de progreso de fabricación (flecha incandescente).
  - [x] Manejo de fluidos y combustibles sólidos (soporte de cubetas de lava en tanque y consumo de carbón/bloque de carbón vegetal).
  - [x] Mesa de Extracción Alquímica (`ExtractionTableBlock`):
    - [x] Estilo soporte de pociones nocturno, texturas 64x64 y GUI temática de Magia de la Noche ($176 \times 166\text{ px}$).
    - [x] Combustible: 3 polvo de azufre para capacidad completa.
    - [x] Recetas sobre pociones raras: Vial de Sangre de Licántropo (carne alfa, consume 3 de combustible), Poción de Resistencia a la Licantropía (wolfsbane), Veneno de Plata (lingote de plata), Camuflaje Canino (restos de licántropo).
    - [x] Modificadores: Glowstone (hasta nivel 3), Redstone (extensión de nivel 1 base), Pólvora (pociones arrojables con -40% de duración), Aliento de Dragón (persistente solo en nivel 1 base).
    - [x] Efectos de Estado: `lycanthropy_resistance` (reducción de daño de licántropos e inmunidad a contagio), `silver_poison` (daño mágico a no-muertos y licántropos), `canine_camouflage` (miedo en creepers/zorros/ovejas y hostilidad de esqueletos).
  - [ ] Efecto de Quemadura por manipulación de aleaciones calientes y alivio con agua.
  - [ ] Mecánica de enfriamiento de Plomo Fundido en agua.
- [x] **Fase 3: Mobs y Entidades (Licántropos)**
  - [x] Licántropo Común (`werewolf`): Hitbox 3-4 bloques (1.4 x 3.5), velocidad x1.5 base, bonus nocturno x2 velocidad y 15 armadura, escalado por dificultad (Fácil 20 PV/4 daño/8% inf, Normal 35 PV/8 daño/24% inf, Difícil 60 PV/10 daño/35% inf), daño de plata 0.5 + veneno, daño de wolfita x2.5 + lentitud, degradación x2 de escudos/armaduras no-wolfita, drops de cuero y restos.
  - [x] Licántropo Alfa (`alpha_werewolf`): +50% tamaño (2.1 x 5.25), estadísticas x2 (Fácil 40 PV/8 daño/30% inf, Normal 70 PV/16 daño/50% inf, Difícil 120 PV/20 daño/75% inf), drop de carne alfa.
  - [x] Efecto Infección (`lycanthropy_infection`): 15 min de duración, transmutación si sobrevive, muerte destruye 50% de durabilidad de equipo y reduce vida máxima en 1 punto por 30 min (máx 19 puntos), cura con 2 pociones de resistencia con debilidad por 30 min.
- [x] **Fase 4: El Ecosistema de la Wolfita (Metal Mítico)**
  - [x] Síntesis de Galena (`galena_ingot`) en la Fundidora (2 acero + 1 plomo + 5 azufre).
  - [x] Transmutación a Wolfita (`wolfite_ingot`) mediante infusión de Galena con Vial de Sangre de Licántropo Alfa (`wereworld_blood_vial`).
  - [x] Pepita de Wolfita (`wolfite_nugget`) y Bloque de Wolfita (`wolfite_block`) con resistencia a explosiones de 1200.0F.
  - [x] Texturas con animación de respiración y pulsación mágica con `.mcmeta` (`interpolate: true`): transición fluida entre aleación plateada y rojo vinotinto por la sangre de licántropo alfa para lingote, pepita y bloque en alta definición (64x64 por cuadro).
- [ ] **Fase 5: Alimentos y Consumibles Temáticos**
- [x] **Fase 6: Equipamiento y Armamento (Plata, Acero, Galena, Wolfita)**
  - [x] **Herramientas y Armadura de Plata**:
    - Estilo de realeza francesa refinada con detalles en zafiro / flor de lis.
    - Durabilidad (32) y velocidad (12.0) de oro con nivel de extracción de oro.
    - **Efecto de Purificación**: Portar cualquier herramienta en hotbar/mano secundaria o pieza de armadura purifica y remueve instantáneamente todos los efectos de estado (positivos o negativos).
    - Daño especial a licántropos: 0.5 de daño directo + 6 puntos de veneno de plata.
  - [x] **Herramientas y Armadura de Acero**:
    - Herramientas pesadas y poderosas; armadura pesada de placas con remaches.
    - Dureza y daño de diamante, mitad de durabilidad (780).
    - **Efecto de Gravedad y Peso**: Cada herramienta equipada en hotbar (0..8) o mano secundaria incrementa la gravedad del jugador en +5% (hasta un máximo de +50% con 10 items).
    - Armadura: 1 punto menos de defensa por pieza que el diamante; bono de set completo de **-30% de daño por explosiones**.
  - [x] **Herramientas de Galena**:
    - Dureza, velocidad y durabilidad equivalente a la piedra (131 usos, nivel de extracción piedra), aspecto pesado de roca y plomo con incrustaciones de azufre.
  - [x] **Herramientas y Armadura de Wolfita**:
    - Poder de Netherite + 20% de durabilidad adicional (2437 usos en herramientas, 44 multiplicador en armadura), encantabilidad y suerte del oro (22 en herramientas, 25 en armadura).
    - **Mesa de Herrería (Smithing Transform)**: Se forjan aplicando lingote de Wolfita y plantilla `wolfite_upgrade_smithing_template` sobre equipo de acero (restaura durabilidad, conserva nombres y encantamientos).
    - Texturas animadas (.mcmeta interpolate: true) con respiración entre plata y vinotinto.
    - **Efecto Guerra Interna**: Otorga +2 de ataque y Regeneración II durante 5 segundos cada 60 segundos; asesinar entidades pacíficas o neutrales suma +5 segundos adicionales permanentes al contador de duración (no aumenta con mobs hostiles ni licántropos).
    - **Armadura de Licántropo**: Es la única armadura que pueden portar los jugadores en estado de licantropía (rechaza y expulsa cualquier otra armadura).
    - **Bono de Set Completo de Wolfita**:
      - Empuje recibido reducido a 0 (resistencia total a empuje).
      - **Inmortalidad ante Explosión**: 1 vez cada 60 minutos, sobrevive a una explosión letal quedando a 2 PV (1 corazón).
  - [x] Compatibilidad total con personalización de plantillas de armadura de Minecraft base (`#minecraft:trimmable_armor`).
- [x] **Fase 7: HUD e Interfaz del Jugador y Mecánica Principal de Licantropía**
  - [x] **Mecánica de Transformación**:
    - Al culminar la infección de 15 minutos en el Overworld: Ceguera máxima (nivel 255 por 10s), trueno y rugido de ravager, teletransporte aleatorio seguro a ~100 bloques del punto de reaparición (cama o spawn mundial).
    - Encolamiento en otras dimensiones: Si el jugador se encuentra en el Nether o el End al expirar el efecto, la transformación entra en cola y se dispara automáticamente tan pronto regrese al Overworld.
    - Escalado nativo en Minecraft 26.3 (`Attributes.SCALE` a 1.944 para licántropo común de 3.5m y 2.916 para licántropo alfa de 5.25m), altura de paso (`STEP_HEIGHT` a 1.6m), velocidad x1.5 y salto reforzado (`Attributes.JUMP_STRENGTH`).
  - [x] **Sistema de Karma Dinámico**:
    - Rango numérico con umbrales: Positivo (> 100), Neutral [-100, 100], Negativo (< -100).
    - Kills en forma de lobo: +2 por hostil, -2 por inocente (animal/aldeano).
    - **Karma Negativo**: Huida permanente de pacíficos, ocelotes y gatos rechazan domesticación, aldeanos rehúsan intercambios en lobo e inflan precios al máximo en humano, Golems de Hierro atacan a la vista, 20% de drop de 1-3 esmeraldas al asesinar aldeanos.
    - **Karma Neutral**: Mobs pacíficos huyen al inicio pero permiten interacción si son alcanzados, Golems vigilan y solo atacan si se daña a aldeanos.
    - **Karma Positivo**: Confianza plena de pacíficos, regalos periódicos de aldeanos cada ~120s (doble intervalo que raid), 10% descuento pasivo en trades, lobos salvajes siguen al jugador en radio de 20m y se domestican al 1er hueso, redirección total de daño letal a mascotas a 100m hacia el jugador.
  - [x] **Sistema de Dominación (Inversión de Niveles de XP 1-100)**:
    - **Rama Control**:
      - Nv. 5: +10% de salud máxima en forma humana (+2 PV).
      - Nv. 10: -2% de daño recibido por cada mob hostil en radio de 20m (tope 60%).
      - Nv. 15: Regeneración I cuando la salud cae por debajo del 10%.
      - Nv. 20-45: Reducción de daño según hora solar (1% en mediodía/medianoche escalando a 12% en amanecer/atardecer).
      - Nv. 50: +20% de suerte pasiva en botín (`Attributes.LUCK` +2.0).
      - Nv. 51-100: +0.5 PV de salud máxima adicional por nivel (hasta +25 PV extra).
    - **Rama Salvaje**:
      - Nv. 5: +8% de daño infligido a cualquier entidad.
      - Nv. 10: +2 puntos de daño de ataque base.
      - Nv. 15: 5% de robo de vida sobre el daño infligido.
      - Nv. 20: Curación acelerada según enemigos a 10m (hasta 1 PV cada 2 ticks).
      - Nv. 25-45: +1% de daño adicional por cada porcentaje de salud faltante.
      - Nv. 50-100: Dieta de Carnívoro Estricto (alimentos de origen animal aportan +(nivel-49) de saturación; alimentos no animales restan saturación y hambre con rechazo estomacal).
  - [x] **Evolución y Estadísticas Alfa**:
    - +1 Punto de evolución por cada 100 bajas totales a entidades.
    - Ascensión a Licántropo Alfa disponible al alcanzar 100 puntos de evolución.
    - 5 Estadísticas Alfa (Vida, Defensa, Velocidad, Salto, Ataque) hasta 20 niveles cada una (+1 punto directo a la estadística; velocidad y salto aplican exclusivamente en forma de lobo para no alterar la comodidad del movimiento humano).
  - [x] **Interfaz Gráfica de Licantropía (`LycanthropeScreen` y `LycanthropeMenu`)**:
    - Contenedor con 12 slots de `ContainerData` sincronizados cliente-servidor sin paquetes custom redundantes.
    - Pantalla de $240 \times 220\text{ px}$ con fondo oscuro de piedra y hierro, barra de karma con marcador deslizante, barras de progreso y 3 pestañas temáticas (Karma, Dominación, Evolución Alfa).
    - Botón superior para alternar forma (`[Humano]` $\leftrightarrow$ `[Lobo / Alfa]`).
  - [x] **Comandos y Teclas de Acceso Rápido**:
    - Tecla `[H]`: Abre instantáneamente la Interfaz de Licantropía.
    - Tecla `[V]`: Alterna entre forma Humana y Licántropo/Alfa con efectos de sonido y partículas.
    - Comandos integrados: `/wereworld menu`, `/wereworld form`, `/wereworld karma [set/add] <amount>`, `/wereworld transform`.

---

## 8. Sistema de Agricultura Avanzada y Gastronomía
- **Filosofía**: Expandir la experiencia de supervivencia con cultivos que respetan condiciones agronómicas realistas y estaciones culinarias industriales.
- **Cultivo de Arroz (`RiceCropBlock`)**:
  - Requiere estar sumergido en agua fuente (`minecraft:water`) sobre un bloque base de Lodo (`minecraft:mud`).
  - 6 etapas biológicas (`AGE` 0..5).
  - Cosecha manual asistida por azada: Desgrana a 1 `rice` + semillas gastando 1 uso de durabilidad.
  - Cosecha con mano vacía: Entrega la planta cosechada entera (`harvested_rice`) + semillas.
  - Crafteo en mesa 3x3: 1 `harvested_rice` + azada $\rightarrow$ 1 `rice`.
- **Mesa de Procesado de Alimentos (`FoodProcessingTableBlock`)**:
  - Estación de trabajo de cocina industrial de acero inoxidable.
  - Crafteo: Horno (slot 5) + Mesa de crafteo (slot 8) rodeados por 7 lingotes de acero.
  - Procesamiento optimizado: Cada unidad de `harvested_rice` rinde **3 unidades de `rice`** sin desgaste de herramientas.
  - Base para las siguientes recetas y preparaciones culinarias de WereWorld.
- **Cadena de Producción del Chocolate**:
  - **Grano Crudo**: `minecraft:cocoa_beans` recolectado de árboles de la jungla.
  - **Tostado**: Cocción en Horno (200t), Ahumador (100t) o Fogata (600t) para obtener Cacao Tostado (`wereworld:roasted_cocoa_beans`).
  - **Molienda/Extracción**: Procesamiento de `roasted_cocoa_beans` en la Mesa Procesadora de Alimentos para obtener Pasta de Cacao pura (`wereworld:cocoa_paste`).
  - **Siguiente etapa**: Mesa de preparación gastronómica para la confección de chocolates y alimentos consumibles.
- **Acónito / Wolfsbane (`wereworld:wolfsbane`)**:
  - Flor mística silvestre plantable en tierra y pasto sin arar (`#minecraft:dirt`).
  - Consumo directo: Náuseas durante 30s en humanos normales; Veneno II durante 15s en licántropos (humano o lobo).
  - Uso Alquímico: Ingrediente clave para la Poción de Resistencia a la Licantropía en la Mesa de Extracción.
  - Estofado Sospechoso (Suspicious Stew):
    - 33%: Náuseas (30s)
    - 33%: Veneno II (15s)
    - 33%: Daño que reduce la vida a 1 PV (0.5 corazón)
    - 1%: Absorción al 200% de la vida total del jugador.
- **Sistema de Captura de Levadura y Fermentación**:
  - **Frasco de Cristal Grande (`LargeGlassJarBlock`)**:
    - Hitbox de jarrón grande, crafteo con 3 botellas.
    - Se llena con agua (en mano con agua fuente o en suelo con balde/botella).
    - Se alimenta con frutas/vegetales/granos $\rightarrow$ Masa cruda/cultivo (`CULTURE`).
    - Cada minuto genera roll 1..1000 con bonos ambientales (+50 bioma vegetal, +50 por cultivo en r:5, +50 por colmena en r:5, máx +500).
    - Al llegar a 1000 $\rightarrow$ produce **Levadura Salvaje** (`wild_yeast`).
  - **Barril de Fermentación (`FermentationBarrelBlock`)**:
    - Requiere Agua, Carbohidratos (sin carnes ni huevos) e Inóculo de Levadura.
    - **Control Térmico**:
      - $< 3$ bloques de calor: Sobrecalentamiento $\rightarrow$ arruina el inóculo y produce **Biomasa Quemada** (`burned_biomass` combustible como carbón vegetal).
      - $3$ a $5$ bloques de calor: Temperatura Óptima (fermentación activa).
      - $> 5$ bloques: Frío (proceso en pausa).
    - **Modos de Operación**:
      - **Oxigenación**: Escotilla abierta, consume agua y carbohidratos para generar **Cultivo de Levadura** (`yeast_culture`).
      - **Fermentación**: Sellado hermético, produce alcohol/gas.
        - Ciclo 1: Genera **Levadura Fresca** (`fresh_yeast` para panadería).
        - Ciclo 2: Al reintroducir Levadura Fresca en el inóculo genera **Levadura para Licor** (`brewer_yeast` para bebidas alcohólicas).
- **Horno para Pan de Ladrillos (`BreadOvenBlock`)**:
  - Horno rústico tradicional de terracota y ladrillos (`minecraft:bricks`).
  - Crafteo 3x3: Carbón en slot 8, slot 5 vacío, resto con bloques de ladrillo.
  - **Calor Ambiental**:
    - Elimina de inmediato la congelación sobre el jugador y entidades en un radio de 4.0 bloques.
    - Provee calor para el Barril de Fermentación (distancia óptima: 3 a 5 bloques).
  - **Rendimiento Duplicado x2**:
    - Otorga el doble de producto para todas las recetas de panadería, masas, panes y pastelería en comparación con hornos normales.
    - Permite hornear Trigo directo produciendo 2 Panes por unidad.
- **La Olla de Cocina Tradicional (`CookingPotBlock`)**:
  - Estación de ebullición y cocción sobre fuego de campamento (`minecraft:campfire` o `minecraft:soul_campfire`).
  - Crafteo horizontal: 1 Cubeta de hierro en el centro con 1 ladrillo a cada lado (`"LBL"`).
  - **Soporte y Funcionamiento**:
    - Despliega patas metálicas de soporte al asentarse sobre fogatas.
    - Requiere 1 Cubeta de Agua y 6 unidades de Arroz (`wereworld:rice`).
    - Ciclo de ebullición de 1 minuto (1200 ticks) sobre fogata encendida con partículas de vapor y ebullición.
    - Rendimiento: 6 porciones completas que se extraen con Cuencos vacíos (`minecraft:bowl`).
  - **Enriquecimiento con Ingredientes Adicionales**:
    - Permite añadir hasta 3 ingredientes comestibles adicionales durante el proceso de cocción.
    - Suma sus valores de nutrición y saturación proporcionalmente a cada una de las 6 raciones.
    - Formatea el nombre dinámico del plato según los ingredientes introducidos (*"Arroz con {ingrediente 1}, {ingrediente 2} y {ingrediente 3}"*).
- **Cuenco de Arroz Cocinado (`CookedRiceBowlItem`) y Efecto de Saciedad (`SatiatedEffect`)**:
  - **Arroz Simple**: 4 puntos de nutrición, 4.0 de saturación; reintegra el cuenco de madera al finalizar.
  - **Arroz Enriquecido**: Nutrición y saturación aumentadas, confiere el efecto **Saciedad** (`wereworld:satiated`) durante 3 minutos:
    - Inmunidad total al efecto negativo de Hambre (`MobEffects.HUNGER`).
    - Reducción del 50% en la duración de todos los efectos de estado negativos (a excepción de la infección de licantropía).
- **Línea de Alimentos y Panadería Especializada**:
  - **Carne de Licántropo (`WerewolfMeatItem`)**: Otorga 6 unidades de hambre y 6.0 de saturación. Brinda Fuerza I y Resistencia I durante 5 minutos.
  - **Huevo Frito (`fried_egg`)**: Cocido en hornos o fogatas, restaura 5 de hambre y 6.0 de saturación (equivalente al pan vainilla).
  - **Harina de Trigo (`wheat_flour`)**: Procesada en mesa de procesado (1 trigo $\rightarrow$ 2 harinas) o crafteo manual.
  - **Bollo Denso (`dense_bread_roll`)**: Harina + agua + huevo. Miga húmeda y densa con tiempo de consumo prolongado (3.2s). Restaura 5 de hambre y 6.0 de saturación.
  - **Bollo de Leche (`milk_bread_roll`)**: Harina + leche + huevo + levadura fresca. Restaura 7 de hambre y 7.0 de saturación; cura 1 efecto perjudicial activo al azar.
  - **Bollo Sabroso (`tasty_bread_roll`) y Pan Artesanal (`artisan_bread`)**:
    - Sabroso: Harina + leche + huevo + levadura + azúcar (restaura 9 hambre y 9.0 saturación).
    - Artesanal: Sabroso horneado + harina. Al entregarlo a un aldeano, este sigue al jugador durante 10 segundos.
  - **Pan Saciante (`satiating_bread`)**: Harina + alimento no cárnico + huevo + leche + levadura fresca + azúcar + arroz. Gran alimento que restaura 18 unidades de hambre y 18.0 de saturación.
  - **Bollo Dulce (`sweet_bread_roll`) y Pico de Azúcar**: Harina + leche + levadura fresca + huevo + azúcar + chocolate + bayas. Restaura 4 de hambre y 6.0 de saturación, consumiendo toda la saturación para convertirla en curación inmediata de corazones.
  - **Chocolate (`chocolate`)**: Pasta de cacao + azúcar + leche cocida. Restaura 4 hambre y 1.0 saturación; inflige Náuseas nivel máximo por 5 segundos si el consumidor es licántropo.
- **Línea de Licores, Bebidas Alcohólicas y Elixires Míticos**:
  - **Barril de Bebidas (`BeverageBarrelBlock`)**: Macerador de bebidas con grifo de metal. Requiere agua, ingrediente base y levadura para licor (`brewer_yeast`). Ciclo de 1 minuto que produce 3 botellas.
  - **Hidromiel (`mead_bottle`)**: Agua + miel + levadura para licor. Confiere Fuerza III durante 5 minutos, pero los proyectiles del jugador adquieren trayectorias erráticas y desorientadas.
  - **Licor Puro (`pure_liquor_bottle`)**: Agua + azúcar + levadura para licor. Otorga Náuseas I (15s) y Fuerza IV (75s).
  - **Botella de Destilado (`distilled_spirit_bottle`)**: Obtenida al cocer Licor Puro en cualquier horno o fogata.
  - **Alcohol Antiséptico (`antiseptic_alcohol`)**: Condensado al enfriar la botella de destilado en biomas helados, hielo o nieve. Al beberlo purga todos los efectos negativos, vacía la saturación y otorga inmunidad a Hambre, Wither y Debilidad durante 60 minutos.
  - **Licor de Frutas (`fruit_liquor_bottle`)**: Licor puro + fruta. Otorga los efectos de licor puro más Velocidad II y Prisa Minera II durante 2 minutos.
  - **Elixir de Canalización Canina (`canine_channeling_elixir`)**: Licor puro + sangre de licántropo + levadura para licor. Durante la noche en licántropos: Regeneración IV (3 min) y +1 a todos los atributos de licántropo cada 15 segundos (acumulable).
  - **Alcohol Ardiente de la Purificación (`burning_purification_alcohol`)**: Lingote de plata + alcohol antiséptico. Durante 90s: 1 daño por segundo, inmune a infección, -80% daño de no-muertos y licántropos. Al terminar: 3 minutos de resaca (+80% daño recibido y -50% eficacia de armadura).
  - **Conexión con la Diosa Lunar (`lunar_goddess_connection`)**: Canalización canina + lingote de Wolfita + manzana dorada encantada. Durante 1 hora: Estadísticas al máximo (+50%), vida mínima fijada en 1 punto (inmortalidad residual), +50% daño infligido y críticos garantizados. Al expirar: 30 minutos de resaca divina (vida máxima a 2 PV, daño a 1 punto, sin críticos).

---

## 13. Bioma de Licántropos: Bosque Oscuro y Familia de Madera de Pino Oscuro

### 13.1 Ecología y Atmósfera del Bosque Oscuro (`wereworld:dark_pine_forest`)
- **Atmósfera y Clima**:
  - Bioma frío de coníferas densas, cielo neblinoso encapotado (`#77999c`), aguas sombrías azuladas (`#233442`) y un dosel arbóreo que bloquea la luz natural, creando un hábitat ideal para la fauna licántropa.
  - Temperatura base de 0.25 y precipitación de 0.8 (lluvia frecuente que ambienta el bosque).
- **Reglas de Población y Spawning**:
  - **Noche Dominada por Licántropos**: Durante la noche, la tasa de aparición de licántropos (`wereworld:werewolf`) y licántropos alfa (`wereworld:alpha_werewolf`) es sumamente elevada.
  - **Exclusión Hostil Total**: Ningún otro monstruo hostil vanilla (zombies, esqueletos, creepers, arañas) puede generarse de forma natural en este bioma; la presencia territorial de las manadas erradica a cualquier otra criatura hostil.
  - **Día Canino y Variantes Climáticas**: Durante las horas de luz se generan abundantes manadas de lobos salvajes (`minecraft:wolf`), los cuales adquieren aleatoriamente cualquiera de las 9 variantes climáticas (`pale`, `woods`, `ashen`, `black`, `chestnut`, `rusty`, `spotted`, `striped`, `snowy`).
- **Generación de Acónito en Bordes**:
  - El acónito (`wereworld:wolfsbane`) aparece con especial abundancia en los bordes y zonas de transición entre el Bosque Oscuro y los biomas contiguos, delimitando naturalmente la frontera del territorio licántropo.

### 13.2 Familia de Madera: Pino Oscuro (`dark_pine`)
- **Árboles y Vegetación**:
  - Coníferas de tronco esbelto y follaje en cono (`dark_pine_leaves` y `dark_pine_log`).
  - Capacidad de crecimiento a partir del brote (`dark_pine_sapling`).
- **Mecánica de Descortezado**:
  - Uso de cualquier hacha sobre troncos y leños (`dark_pine_log` y `dark_pine_wood`) para obtener sus versiones descortezadas (`stripped_dark_pine_log` y `stripped_dark_pine_wood`) conservando la orientación del eje.
- **Variantes de Carpintería y Construcción**:
  - Tablones (`dark_pine_planks`), Escaleras (`dark_pine_stairs`), Losas (`dark_pine_slab`), Vallas (`dark_pine_fence`), Puertas de Valla (`dark_pine_fence_gate`), Puertas (`dark_pine_door`), Trampillas (`dark_pine_trapdoor`), Placas de Presión (`dark_pine_pressure_plate`) y Botones (`dark_pine_button`).
  - Total integración con tags vanilla `#minecraft:logs`, `#minecraft:planks`, `#minecraft:wooden_stairs`, etc., y `#c:woods`.
