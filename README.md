# Induztek Protocolos

App Android para **digitalizar el protocolo de pruebas eléctricas en terreno** de Induztek Ingeniería SpA
(caso DSY1105), con un **backend propio en Spring Boot + MySQL**.

- La app funciona **con o sin señal**: todo se guarda primero en el teléfono (Room).
- Cuando hay conexión, el técnico inicia sesión contra el servidor, sincroniza los protocolos finalizados
  (crear, editar y eliminar) y administra los técnicos.

## Integrantes

| Nombre | Sección |
|---|---|
| Tomas Blanchard | DSY1105 – 09V |
| Pia Pereira | DSY1105 – 09V |

## Arquitectura

```
App Android (Kotlin + Jetpack Compose, MVVM)
  Pantalla (Compose) → ViewModel → Repositorio ─┬─ Room (DAO)                    datos locales, sin señal
                                                ├─ Retrofit → ApiService         backend propio
                                                └─ Retrofit → ClimaApiService    Open-Meteo (API externa)

Backend (carpeta backend/, Spring Boot 4 + Java 21)
  controller → service → repository (JPA) → MySQL 8
```

- **Repositorios** (`repository/*Repository.kt`): son la única capa que conoce Room y Retrofit.
  Los ViewModels reciben sus repositorios por constructor.
- **Inyección de dependencias manual:**
  - `InduztekApplication` crea un `ContenedorDependencias` con la base de datos, Retrofit, los repositorios y el notificador.
  - `AppViewModelProvider` entrega a cada pantalla su ViewModel.
- **Resultados con tipo:**
  - `ResultadoApi` (`Exito`, `ErrorServidor`, `SinConexion`) para la red.
  - `ResultadoOperacion` (`Exito`, `Error`) para Room. Traduce las reglas de la base de datos a mensajes, por ejemplo "no se puede eliminar un cliente con instalaciones".

```
app/src/main/java/duoc/induzteksolutions/
├── InduztekApplication.kt, ContenedorDependencias.kt, MainActivity.kt
├── repository/
│   ├── ClienteRepository, EquipoRepository, VisitaRepository, TecnicoRepository, ClimaRepository
│   ├── ResultadoOperacion.kt
│   ├── data/      BaseDatos (Room v4), ClienteDao, InstalacionDao, EquipoDao, VisitaDao, TecnicoDao
│   ├── models/    entidades Room, Catalogo (tipos de equipo), Consultas, ResumenVisita
│   └── network/   ApiService, ClimaApiService, RetrofitClient, ModelosApi, ResultadoApi, MapeoVisita
├── dispositivo/   NotificadorSincronizacion, PermisoNotificaciones
├── viewmodels/    un ViewModel por pantalla + Validaciones + AppViewModelProvider
├── navegations/   Rutas, AppNavigation (menú lateral + NavHost)
└── view/          ui/ (pantallas), utils/ (componentes, animaciones, cámara), theme/
```

## Funcionalidades (CRUD)

| Entidad | Crear | Ver | Editar | Eliminar | Dónde vive |
|---|---|---|---|---|---|
| Cliente | ✔ | ✔ | ✔ | ✔ (si no tiene instalaciones) | Room |
| Instalación | ✔ | ✔ | ✔ | ✔ (si no tiene equipos ni visitas) | Room |
| Equipo | ✔ | ✔ + historial | ✔ (el tipo se bloquea si ya tiene pruebas) | ✔ (si no tiene pruebas) | Room |
| Visita (protocolo) | ✔ | ✔ | ✔ | ✔ | Room y **servidor** (POST, PUT y DELETE) |
| Revisión de un equipo + mediciones | ✔ | ✔ | ✔ (mientras la visita no esté finalizada) | ✔ | Room, viaja dentro de la visita |
| Técnico | ✔ | ✔ | ✔ | ✔ | **Servidor**, con copia en Room para iniciar sesión sin señal |

**Flujo principal:**

1. Login.
2. **Nueva visita**: se eligen cliente e instalación.
3. **Revisar equipo**: estado Bueno/Malo, justificación si es Malo, mediciones del catálogo comparadas con la prueba anterior y foto opcional.
4. **Finalizar visita**.
5. **Sincronizar con el servidor**.
   - Si después se editan los datos de la visita, aparece **Sincronizar cambios**, que hace un PUT.
   - Eliminar una visita sincronizada también la elimina del servidor.

## Recursos del dispositivo

| Recurso | Uso | Acceso seguro |
|---|---|---|
| **Cámara** (CameraX) | Foto de evidencia de cada equipo revisado | Permiso `CAMERA` pedido al abrir la cámara. La foto queda en el almacenamiento interno privado y excluida del respaldo. |
| **Notificaciones** | Avisan si el protocolo se envió al servidor o si falló | Permiso `POST_NOTIFICATIONS` (Android 13+), pedido **en contexto** la primera vez que se toca "Sincronizar". Se revisa otra vez antes de cada aviso. Si se rechaza, la sincronización funciona igual y el resultado se ve en pantalla. |
| Vibración | El formulario vibra y se sacude si tiene errores | Retroalimentación háptica de Compose, sin permiso |
| Internet | Retrofit (backend y Open-Meteo) | Permiso `INTERNET` |

## Endpoints del backend

URL base desde el emulador: `http://10.0.2.2:8080/`

| Método | Ruta | Respuesta | Uso en la app |
|---|---|---|---|
| POST | `/api/tecnicos/login` | 200 técnico / 401 | Login |
| GET | `/api/tecnicos` | 200 lista | Pantalla Técnicos |
| GET | `/api/tecnicos/{id}` | 200 / 404 | – |
| POST | `/api/tecnicos` | 201 + `Location` / 400 / 409 email repetido | Nuevo técnico |
| PUT | `/api/tecnicos/{id}` | 200 / 404 / 409 (clave opcional: vacía mantiene la actual) | Editar técnico |
| DELETE | `/api/tecnicos/{id}` | 204 / 404 | Eliminar técnico |
| GET | `/api/visitas` | 200 lista | Protocolos en el servidor |
| GET | `/api/visitas/{id}` | 200 / 404 | – |
| POST | `/api/visitas` | 201 (si ya existía, devuelve el mismo, sin duplicar) | Sincronizar protocolo |
| PUT | `/api/visitas/{id}` | 200 / 404 (reemplaza las revisiones) | Sincronizar cambios |
| DELETE | `/api/visitas/{id}` | 204 / 404 | Eliminar visita sincronizada |

- La clave de un técnico nunca viaja en las respuestas.
- Los errores llegan como `{ timestamp, status, message, errors? }`.

## Cómo ejecutar

La guía paso a paso está en **[docs/GUIA_EJECUCION.md](docs/GUIA_EJECUCION.md)**. En resumen:

1. **MySQL 8** encendido en `localhost:3306`. La base `induztek_database` y sus tablas se crean solas.
2. **Backend:**
   ```powershell
   cd backend
   .\mvnw.cmd spring-boot:run
   ```
3. **App:** abrir la carpeta `induzteksolutions` en Android Studio y ejecutar ▶ en un emulador (minSdk 26).
4. **Login de prueba:** `tecnico@induztek.cl` / `tecnico123` (también `ana@induztek.cl` / `ana123`).

Sin backend, la app igual funciona: el login usa la copia local y las visitas quedan pendientes de envío.

## Pruebas

| Proyecto | Comando | Qué cubren |
|---|---|---|
| App | `.\gradlew.bat testDebugUnitTest` | Validaciones (RUT, coordenadas, códigos, mediciones), `ResultadoApi` (200/204/401/404/409, sin conexión), `TecnicoRepository` con API y DAO falsos (login en línea o sin señal, CRUD replicado en Room), historial de equipos y permiso de notificaciones |
| Backend | `cd backend; .\mvnw.cmd test` (no necesita MySQL) | Servicios con Mockito; controladores con `@WebMvcTest` + `MockMvc` (códigos HTTP, validación y que la clave no salga en el JSON) |

## APK firmado

- Firmar: `.\gradlew.bat assembleRelease` con `keystore/induztek-release.jks` y `keystore.properties`.
  - Ninguno de los dos se sube a Git; el formato está en `keystore.properties.example`.
  - Resultado: `app/build/outputs/apk/release/app-release.apk`.
- El detalle de Retrofit, las pruebas y la firma está en
  [docs/ENTREGA_RETROFIT_PRUEBAS_APK.md](docs/ENTREGA_RETROFIT_PRUEBAS_APK.md).

## Notas

- **Datos de prueba ficticios** (`BaseDatos`, se cargan al crear la base local):
  - 2 técnicos, 2 clientes, 3 instalaciones y 9 equipos.
  - Una visita de hace 6 meses, para ver la comparación con la prueba anterior en el equipo `TR-0001`.
- **Room versión 4** con migración destructiva: al actualizar desde una versión anterior se recrea la base local con los datos de prueba.
- **Contraseñas sin cifrar**, solo con fines académicos.
