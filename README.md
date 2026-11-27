# 🐺 WereWorld: A Minecraft Mod

![WereWorld](src/main/resources/assets/wereworld/textures/gui/lycanthrope_screen.png)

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
El archivo JAR generado se ubicará en `build/libs/wereworld-1.3.jar`.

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
