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
