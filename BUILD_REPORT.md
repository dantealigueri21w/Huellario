# Bitácora de compilación — Huellario

## Parte 1: scaffolding y dominio

- `./gradlew clean testDebugUnitTest`: BUILD SUCCESSFUL, **29 tests, 0 fallos**.
- `./gradlew lintDebug`: BUILD SUCCESSFUL, sin errores.
- Motores (`domain/engine/`, 29 tests): `MotorObservacion` (8, reduce candidatos por
  coincidencia parcial de rasgos, garantiza que la especie real siempre esté en la lista final),
  `MotorRegistro` (5), `MotorEstadisticasHuellario` (6), `MotorEpocaSimulada` (4),
  `MotorProgreso` (6).
- Correcciones aplicadas desde el inicio, ya conocidas por la construcción de Base de Campo: el
  tema del manifiesto usa `Theme.Huellario` (`parent="android:Theme.Material.Light.NoActionBar"`)
  en vez de `Theme.Material3.DayNight.NoActionBar` (ese estilo no existe sin la librería
  Material Components, que este proyecto no usa al ser 100% Compose).
- Sin UI todavía, sin Room todavía.

## Parte 2: Room y datos semilla

- `./gradlew clean testDebugUnitTest`: BUILD SUCCESSFUL, **53 tests, 0 fallos**.
- `./gradlew lintDebug`: BUILD SUCCESSFUL, sin errores.
- Persistencia real con Room 2.8.4, probada con Robolectric 4.16.1 (`@Config(sdk = [34])`).
- 8 tablas (las 7 de la ficha + `repaso_pendiente`).
- Datos semilla reales: 8 senderos, **40 especies verificadas contra fuentes reales** (ver
  `fichas/52-BIODIVERSIDAD.md`), 11 insignias.
- `MotorRepaso` (6 tests, nuevo, no toca la Parte 1).
- `HuellarioRepository` (8 tests): compone Room con `MotorObservacion`, `MotorRegistro`,
  `MotorEstadisticasHuellario` y `MotorProgreso` ya construidos en la Parte 1.
- Bug real encontrado al ejecutar (no estaba en los planes): 3 tests de `AppDatabaseTest`
  insertaban `EspecieEntity` sin insertar primero el `SenderoEntity` correspondiente, violando
  la clave foránea `especie.senderoId → sendero.id`. Corregido insertando el sendero antes en
  cada uno de esos tres tests — el esquema de la base de datos es correcto tal como estaba.
- Sin UI todavía — eso es la Parte 3.

## Parte 3: tema, pantallas, arte y navegación

- `./gradlew clean testDebugUnitTest`: BUILD SUCCESSFUL, **80 tests, 0 fallos**.
- `./gradlew lintDebug`: BUILD SUCCESSFUL, sin errores.
- `./gradlew assembleDebug`: BUILD SUCCESSFUL, APK real generado (~12,9 MB).
- Tema con contraste WCAG verificado por cálculo — ningún color de la ficha necesitó variante
  oscurecida.
- Los 8 senderos comparten `SenderoScreen`, una sola pantalla parametrizada por `senderoId`.
- Mecánica real de descripción con `SelectorChips` (estado elegido con borde grueso + marca de
  verificación, nunca solo color) + `MotorObservacion.reducirCandidatos` en vivo.
- Arte: `rastro_generico` + 8 iconos de sendero + 11 insignias + 5 siluetas de revelación por
  grupo biológico, diseñados en SVG y entregados como VectorDrawable (sección 4.1.5 del maestro,
  script `documentos-fuente/_scripts-generadores/gen_huellario_vector.py`); 8 fondos de sendero
  en Canvas (`ui/art/FondoSendero.kt`); Wayra en 7 poses reales (WebP, ~204 KB total).
- Revisión de jugabilidad propia de Huellario (sección 2.1 del handoff), las 4 verificadas:
  1. Los chips arrancan en estado neutro; la lista de candidatos arranca vacía hasta que el niño
     describe algo — nunca resuelto de entrada.
  2. Confirmar un candidato equivocado no es gratis: `MotorObservacion.primerRasgoNoCoincidente`
     identifica cuál de los 4 rasgos descritos no coincide con la especie real y Wayra lo explica
     con una frase específica, no un mensaje genérico.
  3. Acertar muestra `IlustracionRevelacion` (silueta propia del grupo biológico) + nombre común +
     nombre científico + un dato real (dónde/conducta) — nunca la misma huella genérica.
  4. `SelectorChips` diferencia elegido/no elegido con borde de 4dp + marca de verificación, no
     solo con el color de fondo.
- **Ciclo real jugado en el emulador `fabrica34` (APK instalado, datos limpios con `pm clear`),
  no solo tests automatizados:**
  - Onboarding (4 pantallas) → Home (mapa de 8 senderos, arte real visible) → Sendero
    (Bosque de Niebla) → describir los 4 rasgos reales del Gallito de las rocas → la lista de
    candidatos se redujo en vivo (4 → 3 → 1) → confirmar → revelación con nombre científico real
    (*Rupicola peruvianus*) → volver al mapa → progreso actualizado a 1/40 y el sendero pasó a
    "iniciado" (confirma que `LifecycleResumeEffect` refresca el Home al volver).
  - Camino de fallo probado a propósito: describir tamaño incorrecto + color correcto y confirmar
    un candidato equivocado (Quetzal en vez de Tangara) → Wayra explicó correctamente "el tamaño
    que describiste no coincide", no un mensaje genérico → "Volver a describir" permitió
    reintentar sin penalización, con la descripción conservada.
  - El Huellario (colección) y la Zona para quien acompaña (parental gate, mantener 3s) se
    probaron también con datos reales.
  - **3 bugs reales encontrados jugando, invisibles a los 80 tests automatizados** (ninguno mide
    contenido de texto en pantalla contra datos reales de Room):
    1. `HuellarioScreen` mostraba el id crudo de la especie/sendero más registrado
       (`gallito_rocas`, `bosque_niebla`) en vez del nombre real. Corregido resolviendo el nombre
       en `HuellarioRepository.obtenerEstadisticas()`.
    2. La fecha de cada ficha del Huellario salía en inglés ("28 de August") porque
       `DateTimeFormatter` usaba el locale por defecto del dispositivo. Corregido fijando
       `Locale("es","PE")` explícito.
    3. (Ya corregido antes de este ciclo) `IlustracionRevelacion` ignoraba el tamaño que le
       pasaba el llamador porque el `.size(180.dp)` estaba después del modifier del caller en la
       cadena — corregido moviendo el tamaño por defecto al valor por defecto del parámetro.
  - Emulador cerrado limpio al terminar (`adb emu kill`); `-list-avds` sigue devolviendo solo
    `fabrica34`, ningún AVD nuevo creado.
- Hash local de verificación (no es el entregable — ver sección 15 del maestro): el entregable
  sale del artifact de GitHub Actions, se registra en esta bitácora cuando exista.
