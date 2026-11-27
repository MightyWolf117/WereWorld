# 🐺 WereWorld: A Minecraft Mod

![WereWorld Banner](src/main/resources/assets/wereworld/textures/gui/lycanthrope_screen.png)

> **"Cuando la luna llena reclama el firmamento, la frontera entre el hombre y la bestia se desvanece en sangre y metal."**

**WereWorld** es una expansión profunda de supervivencia y fantasía oscura para **Minecraft (NeoForge)**. Introduce un ecosistema completo de metalurgia medieval y mística, estaciones de trabajo artesanales, criaturas titánicas y una mecánica integral de **Licantropía para el Jugador** con dilemas morales de Karma, árboles de habilidades de dominación mediante niveles de experiencia y evolución a Licántropo Alfa.

---

## 🌟 Características Principales

### ⚔️ 1. Metalurgia Avanzada y Metales Míticos

| Material | Tipo | Dureza / Velocidad | Efectos y Mecánicas Especiales |
| :--- | :--- | :--- | :--- |
| **Plata (Silver)** | Mineral Natural | Nivel Oro (32 usos, 12.0 vel) | **Efecto de Purificación**: Llevar herramientas en la hotbar, mano secundaria o armadura elimina instantáneamente cualquier efecto de estado (bueno o malo). Inflige daño letal y veneno a no-muertos y licántropos. |
| **Acero (Steel)** | Aleación Industrial | Nivel Diamante (780 usos, mitad durabilidad) | **Sobrecarga de Peso**: Cada herramienta equipada aumenta la gravedad un +5% (hasta +50%). El set completo de armadura otorga un **-30% de reducción de daño por explosiones**. |
| **Plomo (Lead)** | Mineral Natural | Pesado / Denso | Utilizado para blindajes y aleaciones complejas. Puede fundirse en estado líquido y solidificarse al contacto con agua. |
| **Azufre (Sulfur)** | Mineral de Fuego | Reactivo Alquímico | Combustible vital para la extracción mágica y reactivo de síntesis. |
| **Galena** | Aleación de Fusión | Nivel Piedra (131 usos) | Densa aleación sintetizada en la fundidora combinando acero, plomo y azufre. Base para la transmutación mítica. |
| **Wolfita (Wolfite)** | Metal Mítico | Superior a Netherite (+20% durabilidad, 2437 usos) | **Guerra Interna**: +2 daño de ataque y Regeneración II periódica (cada víctima pacífica aumenta la duración permanentemente en +5s). **Exclusividad Licántropa**: La única armadura que puede vestir la bestia. **Set Completo**: Empuje recibido reducido a 0 e **Inmortalidad ante Explosión** (sobrevive con 1 corazón cada 60 min). Texturas animadas de respiración entre plata y sangre vinotinto. |

---

### 🔨 2. Estaciones de Trabajo Especializadas

#### 🌋 La Fundidora (Foundry)
Estructura de fundición avanzada de $2 \times 1$ bloques (tamaño cofre doble) diseñada para forjar aleaciones de alta temperatura:
- **Cámara de Combustión**: Funciona con combustibles sólidos y líquidos en su tanque de cristal.
- **Termodinámica Ambiental**:
  - Evapora corrientes de agua al contacto imitando el calor del Nether.
  - Al ser sumergida en fuentes de agua, genera columnas de burbujas como el bloque de magma.
  - Provoca ignición en bloques inflamables a 3 bloques a la redonda (madera, lana, hojas).
  - Jugadores que permanezcan más de 15 segundos sobre ella reciben quemaduras severas por 8 segundos.

#### 🧪 Mesa de Extracción Alquímica (Extraction Table)
Mesa de alquimia y magia de la noche inspirada en el soporte de pociones tradicional:
- **Combustible de Azufre**: Alimentada por polvo de azufre (capacidad para 3 unidades).
- **Destilaciones Místicas (sobre base de Pociones Raras)**:
  - *Vial de Sangre de Licántropo*: Creado a partir de carne de licántropo alfa (consume todo el azufre).
  - *Poción de Resistencia Licántropa*: Confeccionada con Wolfsbane (Acónito). Reduce el daño de licántropos y otorga inmunidad temporal al contagio.
  - *Veneno de Plata*: Infusión de plata que abrasa y envenena a licántropos y criaturas no-muertas.
  - *Camuflaje Canino*: Otorga el aroma de un lobo; ahuyenta creepers, zorros y ovejas.

---

### 🐺 3. Criaturas de la Noche

* **Licántropo Común (Werewolf)**:
  - Altura imponente de 3.5 bloques.
  - Velocidad base $\times 1.5$ de la del jugador; durante la noche su velocidad se duplica ($\times 2$) y adquiere resistencia equivalente a una armadura de hierro completa.
  - Estadísticas dinámicas según la dificultad del mundo (Fácil, Normal, Difícil/Hardcore).
  - Capaz de transmitir la **Infección de Licantropía** con sus garras.
* **Licántropo Alfa (Alpha Werewolf)**:
  - Titán territorial con un $+50\%$ de tamaño adicional (más de 5 bloques de altura).
  - Estadísticas de combate y vida duplicadas respecto al licántropo común.
  - Fuente del codiciado drop: **Carne de Licántropo Alfa**.

---

### 🌕 4. El Camino del Licántropo (Mecánica del Jugador)

Al sucumbir a la infección durante 15 minutos en el Overworld, el jugador despierta desorientado a ~100 bloques de su cama con ceguera y un nuevo cuerpo bestial a escala real:

```
                                  ┌────────────────────────┐
                                  │   INFECCIÓN DE LUNA    │
                                  │       (15 minutos)     │
                                  └───────────┬────────────┘
                                              │
                                              ▼
                                ┌───────────────────────────┐
                                │    TRANSFORMACIÓN BESTIAL │
                                │ (Ceguera + Teletransporte)│
                                └─────────────┬─────────────┘
                                              │
                      ┌───────────────────────┼───────────────────────┐
                      ▼                       ▼                       ▼
            ┌──────────────────┐    ┌──────────────────┐    ┌──────────────────┐
            │ SISTEMA DE KARMA │    │    DOMINACIÓN    │    │  EVOLUCIÓN ALFA  │
            │  (-200 a +200)   │    │  (Inversión XP)  │    │ (100 Pts Bajas)  │
            └──────────────────┘    └──────────────────┘    └──────────────────┘
```

#### ⚖️ Sistema de Karma Dinámico
Las acciones cometidas en forma de bestia moldean cómo el mundo reacciona ante ti:
- **Karma Positivo ($> +100$) — Guardián de la Noche**:
  - Mobs pacíficos no huyen del jugador.
  - Aldeanos entregan regalos periódicos en agradecimiento.
  - Descuento pasivo del 10% en aldeanos.
  - Lobos salvajes siguen al jugador en radio de 20 m y se domestican al primer hueso.
  - **Protección de Manada**: El daño letal a tus mascotas en un radio de 100 m se redirige a tu salud.
- **Karma Neutral ($[-100, +100]$) — Acechador Solitario**:
  - Los animales huyen inicialmente pero toleran la interacción cercana.
  - Los Golems vigilan de cerca y solo atacarán si dañas aldeanos.
- **Karma Negativo ($< -100$) — Bestia Sanguinaria**:
  - Animales pacíficos huyen aterrorizados.
  - Gatos y ocelotes rechazan la domesticación.
  - Aldeanos se niegan a comerciar en forma bestial e inflan los precios al máximo en forma humana.
  - Los Golems de Hierro atacan al jugador licántropo al verlo.
  - 20% de probabilidad de obtener esmeraldas al asesinar aldeanos.

#### 🧠 Sistema de Dominación (Árbol de Habilidades con XP)
Gasta tus niveles de experiencia para domar a la bestia o abrazar el frenesí:
* **Rama Control**:
  - *Nivel 5*: $+10\%$ de salud máxima en forma humana.
  - *Nivel 10*: $-2\%$ de daño recibido por cada mob hostil cercano a 20 m (hasta $-60\%$).
  - *Nivel 15*: Regeneración I automática cuando tu salud es menor al $10\%$.
  - *Nivel 20-45*: Reducción de daño según la hora solar ($1\%$ a mediodía/medianoche, hasta $12\%$ en amanecer/atardecer).
  - *Nivel 50*: $+20\%$ de suerte pasiva en botín (`Attributes.LUCK`).
  - *Nivel 51-100*: $+0.5$ PV de salud permanente por nivel (hasta $+25$ PV extra).
* **Rama Salvaje**:
  - *Nivel 5*: $+8\%$ de daño global a todas las entidades.
  - *Nivel 10*: $+2$ puntos de daño de ataque base.
  - *Nivel 15*: $5\%$ de robo de vida al atacar.
  - *Nivel 20*: Curación acelerada por proximidad de enemigos (hasta 1 PV cada 2 ticks).
  - *Nivel 25-45*: $+1\%$ de daño adicional por cada porcentaje de salud faltante.
  - *Nivel 50-100*: **Dieta Carnívora Estricta**: Alimentos de origen animal otorgan saturación extra; el alimento vegetal produce rechazo estomacal restando hambre y saturación.

#### 👑 Ascensión a Licántropo Alfa
- Acumula **1 Punto de Evolución** por cada 100 bajas a cualquier entidad.
- Al reunir **100 Puntos de Evolución**, desbloquea la capacidad de ascender a **Licántropo Alfa**.
- Accede a 5 estadísticas mejorables (Vida, Defensa, Velocidad, Salto y Ataque) de hasta 20 niveles cada una (las bonificaciones de velocidad y salto se aplican exclusivamente en forma bestial para conservar la comodidad del movimiento humano).

---

### 🎮 5. Interfaz y Controles

* **Tecla `[H]`**: Abre la **Interfaz de Licantropía** (visualiza Karma, gasta XP en Dominación y mejora Stats Alfa).
* **Tecla `[V]`**: Alterna libremente entre forma **Humana** y **Licántropo / Alfa**.
* **Comandos Disponibles**:
  - `/wereworld menu`: Abre la interfaz del jugador.
  - `/wereworld form`: Alterna entre forma humana y bestial.
  - `/wereworld karma [add/set] <cantidad>`: *(Admin)* Modifica el puntaje de Karma.
  - `/wereworld transform`: *(Admin)* Fuerza la transformación inmediata en licántropo.

---

## 📦 Especificaciones Técnicas y Compatibilidad

- **Plataforma**: NeoForge 26.3+
- **Minecraft**: 26.3
- **Java**: Java 25 (OpenJDK / Oracle JDK)
- **Common Tags**: Soporte nativo para `#c:ingots/*`, `#c:storage_blocks/*`, `#c:nuggets/*` garantizando compatibilidad con mods de automatización industrial y magia (Create, JEI, etc.).

---

## 📜 Licencia y Créditos

Desarrollado con pasión para la comunidad de Minecraft. Todas las texturas, modelos, mecánicas e implementaciones de código son de autoría original para el ecosistema **WereWorld**.
