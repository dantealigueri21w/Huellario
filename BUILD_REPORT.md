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
