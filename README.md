# Huellario

Software educativo para la iniciación en el monitoreo de biodiversidad y el registro de datos
ecológicos en niños.

El niño recorre ocho senderos de hábitats peruanos, encuentra rastros de fauna y flora, describe
lo que observó (tamaño, color, dónde está, qué está haciendo) y esa descripción real reduce en
vivo la lista de especies posibles, antes de confirmar cuál vio de verdad. Cada especie confirmada
queda registrada con fecha y sendero en su Huellario personal.

## Compilar

Requiere JDK 17 y Android SDK (`compileSdk`/`targetSdk` 37, `minSdk` 24).

```bash
./gradlew assembleDebug
```

El APK de depuración queda en `app/build/outputs/apk/debug/`.

## Correr los tests

```bash
./gradlew testDebugUnitTest
```

## Estructura

```
app/src/main/java/pe/appmobile/huellario/
  domain/   modelos y motores de dominio (probables sin Android)
  data/     entidades Room, DAOs, repositorio, datos semilla
  ui/       tema, componentes, pantallas, arte, navegación
```

`database/schema.sql` y `database/sample_data.sql` contienen el esquema real de Room y los datos
semilla (8 senderos, 40 especies, 11 insignias), exportados desde el código fuente.
