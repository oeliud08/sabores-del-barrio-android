# Guía de Kotlin para Sabores del Barrio

Esta guía explica **archivo por archivo** cómo funcionan las dos apps Android de este repo, comparando cada concepto con tu proyecto web (`frontend-client` y `frontend-restaurante` en React).

---

## 1. Dos apps separadas en un mismo proyecto

Tal como definiste en tu prototipo UI/UX:
- **`:app` (Sabores del Barrio)** — App **Cliente**, sin login. El vecino ve el catálogo, filtra, arma su pedido y lo envía por WhatsApp.
- **`:negocios` (Sabores Negocios)** — App **Negocios**, con login. El dueño abre/cierra su tienda, edita su menú, marca agotados y ve estadísticas reales de su negocio.

En Android Studio puedes elegir cuál instalar en tu celular desde el selector de configuración (`app` o `negocios`).

---

## 2. Diccionario rápido: React/JS → Kotlin/Compose

| React / JavaScript | Kotlin / Jetpack Compose | Ejemplo en este repo |
| --- | --- | --- |
| `const x = 1` / `let x = 1` | `val x = 1` / `var x = 1` | Casi todo es `val` (inmutable) |
| `function Card({ title }) {}` | `@Composable fun RestaurantCard(...)` | `Components.kt` |
| `<div>`, Flexbox | `Column`, `Row`, `Box`, `LazyColumn` | Todas las pantallas |
| CSS (`padding`, `border-radius`) | `Modifier.padding(...).clip(...)` | `HomeScreen.kt` |
| `useState` | `StateFlow<UiState>` dentro de un `ViewModel` | `SaboresViewModel.kt` |
| `useEffect(() => ..., [dep])` | `LaunchedEffect(dep) { ... }` | `SaboresApp.kt` (toast) |
| `async/await` + `fetch()` | `suspend fun` + `withContext(Dispatchers.IO)` | `ApiService.kt` |
| `localStorage` | `SharedPreferences` | `LocalStorage.kt`, `SessionStorage.kt` |
| `obj?.prop` | `obj?.prop` (¡igual!) + `String?` si acepta `null` | `Models.kt` |
| `if / else if / switch` | `when (state.screen) { ... }` | `SaboresApp.kt`, `NegociosApp.kt` |

---

## 3. Mapa archivo por archivo — App Cliente (`:app`)

| Archivo | Qué hace |
| --- | --- |
| `app/src/main/AndroidManifest.xml` | Declara permisos (`INTERNET`, `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`) y `<queries>` para abrir WhatsApp en Android 11+. |
| `app/src/main/java/.../MainActivity.kt` | Punto de entrada (como `main.jsx`). Activa edge-to-edge y llama a `SaboresApp()`. |
| `.../data/Models.kt` | `data class` para `Restaurant`, `MenuItem`, `CartItem` y `OrderRecord`. Incluye propiedades calculadas como `coverPhoto`, `priceRangeText` y `unavailable`. |
| `.../data/ApiService.kt` | Consume `GET /api/restaurants/` y envía eventos anónimos (`detail_view`, `whatsapp_click`, `order_intent`) con `POST /api/restaurants/{id}/events/`. |
| `.../data/LocalStorage.kt` | Guarda en el celular los IDs de favoritos y los últimos 30 pedidos enviados por WhatsApp sin pedir cuenta. |
| `.../util/FormatUtils.kt` | Formatea precios MXN (`$55`, `$1,250`), horarios (`15:30:00` → `3:30 PM`), emojis de categoría, teléfono mexicano (`52...`), mensajes de WhatsApp y lanza el `Intent`. |
| `.../util/LocationHelper.kt` | Pide la última ubicación real del teléfono (`LocationManager`), calcula distancia con la **fórmula de Haversine** (igual que `location.js` en React) y obtiene el nombre de la colonia con `Geocoder`. |
| `.../ui/theme/Color.kt`, `Type.kt`, `Theme.kt` | Paleta exacta de tu prototipo (`#073B2A`, `#0A5C3F`, `#FF5A1F`, `#22C55E`, `#FFFDF9`). Desactiva *dynamicColor* para que tu marca se vea igual en cualquier celular. |
| `.../ui/AppIcons.kt` | Íconos vectoriales ligeros copiados de los SVG de tu prototipo (evita incluir la librería gigante `material-icons-extended`). |
| `.../ui/SaboresViewModel.kt` | Cerebro de la app: filtros, búsqueda, orden por abiertos + distancia GPS, carrito (de un solo negocio a la vez), favoritos, historial y llamadas a Django. |
| `.../ui/SaboresApp.kt` | Enruta las pantallas (`C1`–`C6`), pide permiso de GPS en tiempo de ejecución, maneja el botón *Atrás* de Android, muestra el toast y abre las hojas de vista previa de WhatsApp. |
| `.../ui/components/Components.kt` | Componentes reutilizables: `SaboresLogo`, `OpenStatusChip`, `RestaurantCard`, `QuantityStepper`, `CartSummaryBar`, `BottomNavBar`, `EmptyStateCard`, `LoadingSkeletonCard`, `WhatsAppPreviewSheet`. |
| `.../ui/screens/HomeScreen.kt` | **C1 · Inicio:** encabezado verde, botón de GPS, buscador, pills de categorías + *Abiertos*, skeletons, error con reintento y tarjetas. |
| `.../ui/screens/RestaurantDetailScreen.kt` | **C2 · Menú del negocio:** carrusel de fotos (`HorizontalPager`), hoja crema, grid de 3 infos, platillos con `AGOTADO` / `HOY`, **vista grande de foto (lightbox)** al tocar la miniatura y barra flotante oscura de carrito. |
| `.../ui/screens/CartScreen.kt` | **C3 · Tu pedido + Éxito:** revisión de cantidades, nota y nombre opcionales, total estimado y confirmación tras abrir WhatsApp. |
| `.../ui/screens/ExploreScreen.kt` | **C4 · Explorar:** cuadrícula de 3 columnas con categorías grandes y lista de negocios abiertos. |
| `.../ui/screens/FavoritesScreen.kt` | **C5 · Favoritos:** negocios guardados en `LocalStorage`. |
| `.../ui/screens/OrdersScreen.kt` | **C6 · Mis pedidos:** historial local con botón *Repetir pedido*. |
| `app/src/test/.../FormatUtilsTest.kt` | Pruebas unitarias de horarios, teléfonos, formato de dinero, mensajes de WhatsApp y cálculo de distancia GPS. |

---

## 4. Mapa archivo por archivo — App Negocios (`:negocios`)

| Archivo | Qué hace |
| --- | --- |
| `negocios/src/main/java/.../MainActivity.kt` | Punto de entrada de la app de dueños. |
| `.../data/Models.kt` | `AuthSession`, `OwnerRestaurant`, `OwnerMenuItem`, `OwnerStats`, `TopDish` y `ApiException`. |
| `.../data/SessionStorage.kt` | Guarda el token de Django (`sabores_token`) en `SharedPreferences`. |
| `.../data/OwnerApiService.kt` | Endpoints privados con `Authorization: Token <token>`: login, registro, reenviar verificación, obtener/crear/editar negocio, `PATCH` rápido de `is_open`, estadísticas reales (últimos 7 días) y CRUD de platillos (`POST`/`PATCH`/`PUT`/`DELETE`). |
| `.../ui/NegociosViewModel.kt` | Estado de sesión, validación, actualización optimista del interruptor *Tienda abierta*, alta de negocio si el backend responde `404` y administración del menú. |
| `.../ui/NegociosApp.kt` | Si no hay sesión muestra `N1`/`N2`; si hay sesión muestra barra inferior con `N3`–`N6`. |
| `.../ui/screens/AuthScreens.kt` | **N1 · Login** (incluye botón *Reenviar enlace* si el correo aún no está confirmado) y **N2 · Registro**. |
| `.../ui/screens/DashboardScreen.kt` | **N3 · Panel:** interruptor *Tienda abierta/cerrada*, 3 métricas reales, platillo estrella y accesos rápidos. Si el dueño aún no crea su negocio (`404`), muestra el formulario de alta. |
| `.../ui/screens/MenuScreen.kt` | **N4 · Mi menú:** switch rápido `HAY / AGOTADO`, diálogo para editar/eliminar platillo y formulario *Agregar platillo*. |
| `.../ui/screens/ActivityAndAccountScreens.kt` | **N5 · Pedidos:** contadores reales anónimos de los últimos 7 días (sin datos falsos, explicando que los pedidos llegan directo a WhatsApp). **N6 · Mi negocio:** edición de ficha y botón *Cerrar sesión*. |

---

## 5. Cómo compilar y probar desde terminal

```bash
# Compilar ambas apps (genera APK debug para cada una)
./gradlew :app:assembleDebug :negocios:assembleDebug

# Correr pruebas unitarias
./gradlew :app:testDebugUnitTest
```

### Ideas para seguir aprendiendo sobre este código
1. **Agrega subida de fotos en App Negocios:** usando `ActivityResultContracts.PickVisualMedia()` + `multipart/form-data` hacia `POST /api/restaurants/my/photos/` y `/api/restaurants/my/menu/<id>/photo/`.
2. **Sondeo automático cada 30 s en App Cliente:** en `SaboresViewModel`, usa un `LaunchedEffect` o loop con `delay(30_000)` para refrescar negocios abiertos (igual que `Catalog.jsx`).
3. **Crea vistas `@Preview` en Android Studio:** agrega `@Preview(showBackground = true)` sobre cualquier `@Composable` para ver cambios al instante sin abrir el emulador.
