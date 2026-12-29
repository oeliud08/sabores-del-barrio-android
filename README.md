# Sabores del Barrio — Apps Android

Apps nativas en **Kotlin + Jetpack Compose** conectadas al backend Django en producción (`https://saboresdelbarrio.pythonanywhere.com/api`).

## Módulos

- **`:app` — Sabores del Barrio (Cliente):** catálogo sin login, buscador, filtros por categoría y *Abiertos*, ubicación GPS real con orden por cercanía, vista grande de foto de platillo, carrito, vista previa de pedido en WhatsApp, favoritos e historial local.
- **`:negocios` — Sabores Negocios (Dueños):** login y registro con verificación de correo, alta de negocio, interruptor *Tienda abierta/cerrada*, estadísticas reales de 7 días, editor de menú con *AGOTADO* en un toque y edición de datos del negocio.

## Si estás aprendiendo Kotlin

Lee [GUIA_KOTLIN.md](GUIA_KOTLIN.md): explica archivo por archivo qué hace cada clase y la compara con el código React de `sabores-del-barrio`.

## Compilar y probar

```bash
./gradlew :app:assembleDebug :negocios:assembleDebug
./gradlew :app:testDebugUnitTest
```
