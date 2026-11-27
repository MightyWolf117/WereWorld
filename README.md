[ENG VERSION]

# 🐺 WereWorld: A Minecraft Mod


> **"When the full moon claims the sky, the border between man and beast fades into blood and metal."**

**WereWorld** is a deep survival, medieval/mystical metallurgy, and dark fantasy expansion for **Minecraft (NeoForge)**. For an exhaustive breakdown of all mechanics, recipes, creatures, and progression systems, check out [DESCRIPTION.md](DESCRIPTION.md) and the design documentation in [CONCEPTOS.md](CONCEPTOS.md).

---

## 🚀 Environment and Build Requirements


- **Minecraft**: 26.3
- **Platform**: NeoForge 26.3+ (`net.neoforged.moddev: 2.0.148`)
- **Java Toolchain**: Java 25 (Oracle JDK / OpenJDK 25)
- **Gradle**: 9.2.1

### Local Build
To compile and package the mod locally:
```bash
./gradlew build --warning-mode=all
```
The generated JAR file will be located at `build/libs/wereworld-x.x.jar`.

---

## 📖 Feature Summary


1. **Metals and Alloys**: Silver (Purification), Steel (Gravity overload and blast protection), Lead, Sulfur, Galena, and Wolfite (Mythical metal with Inner War, animated textures, and explosion immunity set).
2. **Workstations**:
- **The Foundry**: Modular $2\times 1$ block furnace with reactive thermodynamics (evaporates water, generates bubble columns, ignites flammable blocks within 3 blocks, and burns players).
  - **Alchemical Extraction Table**: Nighttime distillation station powered by sulfur dust for alpha blood vials, lycanthrope resistance, silver poison, and canine camouflage.
1. **Bestiary**: Common Lycanthrope (3.5 m) and Alpha Lycanthrope (5.25 m) with territorial AI and difficulty scaling.
2. **Player Lycanthropy Mechanics**:
- Infection and mystical awakening ~100 blocks from spawn with dynamic hitbox (`Attributes.SCALE`).
  - **Dynamic Karma** system (-200 to +200): Guardian of the Night, Neutral, and Bloodthirsty Beast.
  - **Domination** tree (levels 1-100 with XP) split into *Control* and *Savage* branches.
  - **Alpha Lycanthrope Evolution**: Accumulate kill points to ascend to Alpha and upgrade 5 exclusive attributes.
1. **Interface and Controls**:
- **`[H]`** key: Opens the runic lycanthropy interface.
  - **`[V]`** key: Freely toggles between human and lycanthrope/alpha form.
  - Commands: `/wereworld menu`, `/wereworld form`, `/wereworld karma`, `/wereworld transform`.

For more technical information and version history, check out [CHANGELOG.md](CHANGELOG.md).

Download It Officially on CurseForge: https://www.curseforge.com/minecraft/mc-mods/wereworld

[ESP VERSION]

# 🐺 WereWorld: A Minecraft Mod

> **"Cuando la luna llena reclama el firmamento, la frontera entre el hombre y la bestia se desvanece en sangre y metal."**

**WereWorld** es una expansión profunda de supervivencia, metalurgia medieval/mística y fantasía oscura para **Minecraft (NeoForge)**. Para consultar la descripción exhaustiva de todas las mecánicas, recetas, criaturas y sistemas de progresión, revisa el archivo [DESCRIPTION.md](DESCRIPTION.md) y la documentación de diseño en [CONCEPTOS.md](CONCEPTOS.md).

---

## 🚀 Requisitos de Entorno y Compilación

* **Minecraft**: 26.3
* **Plataforma**: NeoForge 26.3+ (`net.neoforged.moddev: 2.0.148`)
* **Java Toolchain**: Java 25 (Oracle JDK / OpenJDK 25)
* **Gradle**: 9.2.1

### Compilación Local
Para compilar y empaquetar el mod localmente:
```bash
./gradlew build --warning-mode=all
```
El archivo JAR generado se ubicará en `build/libs/wereworld-x.x.x.jar`.

---

## 📖 Resumen de Características

1. **Metales y Aleaciones**: Plata (Purificación), Acero (Sobrecarga de gravedad y protección explosiva), Plomo, Azufre, Galena y Wolfita (Metal mítico con Guerra Interna, texturas animadas y set de inmortalidad ante explosiones).
2. **Estaciones de Trabajo**:
   - **La Fundidora (Foundry)**: Horno modular de $2\times 1$ bloques con termodinámica reactiva (evapora agua, genera columnas de burbujas, incendia bloques inflamables en 3 bloques y quema a jugadores).
   - **Mesa de Extracción Alquímica (Extraction Table)**: Estación de destilación nocturna impulsada por polvo de azufre para viales de sangre alfa, resistencia licántropa, veneno de plata y camuflaje canino.
3. **Bestiario**: Licántropo Común (3.5 m) y Licántropo Alfa (5.25 m) con IA territorial y escalado por dificultad.
4. **Mecánica de Licantropía para el Jugador**:
   - Infección y despertar místico a ~100 bloques del spawn con hitbox dinámica (`Attributes.SCALE`).
   - Sistema de **Karma Dinámico** (-200 a +200): Guardián de la Noche, Neutral y Bestia Sanguinaria.
   - Árbol de **Dominación** (niveles 1-100 con XP) dividido en ramas de *Control* y *Salvaje*.
   - **Evolución a Licántropo Alfa**: Acumulación de puntos por bajas para ascender a Alfa y mejorar 5 atributos exclusivos.
5. **Interfaz y Controles**:
   - Tecla **`[H]`**: Abre la interfaz rúnica de licantropía.
   - Tecla **`[V]`**: Alterna libremente entre forma humana y licántropo/alfa.
   - Comandos: `/wereworld menu`, `/wereworld form`, `/wereworld karma`, `/wereworld transform`.

Para más información técnica y registro de versiones, consulta el [CHANGELOG.md](CHANGELOG.md).

Descargalo Oficialmente en CurseForge: https://www.curseforge.com/minecraft/mc-mods/wereworld
