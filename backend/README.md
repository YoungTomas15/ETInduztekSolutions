# Backend Induztek (Spring Boot + MySQL)

API REST que recibe los protocolos de visita de la app Android **Induztek Protocolos** (vía Retrofit).
Basado en el backend de ejemplo del curso (`BackendSpringbootAndroid`): misma estructura
`model` → `repository` → `service` → `controller` (+ `exception` con el manejador global de errores).

## Ejecutar
1. Tener MySQL corriendo en `localhost:3306` (la BD `induztek_database` se crea sola).
2. Usuario/clave por defecto: `root` / vacía. Cambiar con variables de entorno `DB_USER` y `DB_PASSWORD`
   o editando `src/main/resources/application.properties`.
3. `mvnw.cmd spring-boot:run` (Windows) o `./mvnw spring-boot:run`.
4. Probar en el navegador: http://localhost:8080/api/tecnicos

Desde el emulador Android la URL base es `http://10.0.2.2:8080/` (10.0.2.2 = el PC visto desde el emulador).
Desde un teléfono real, usar la IP del PC en la red Wi-Fi (ej. `http://192.168.1.50:8080/`).

## Endpoints
| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/tecnicos/login` | `{ "email": "tecnico@induztek.cl", "clave": "tecnico123" }` → técnico o 401 |
| GET | `/api/tecnicos` | Listar técnicos |
| GET | `/api/tecnicos/{id}` | Ver un técnico (404 si no existe) |
| POST | `/api/tecnicos` | `{ "nombre", "email", "clave" }` → 201 + `Location`; 409 si el email ya existe |
| PUT | `/api/tecnicos/{id}` | Mismo cuerpo; `clave` opcional (si no viene, se mantiene la actual) |
| DELETE | `/api/tecnicos/{id}` | Eliminar → 204 |
| GET | `/api/visitas` | Listar protocolos sincronizados |
| GET | `/api/visitas/{id}` | Ver un protocolo |
| POST | `/api/visitas` | La app envía un protocolo finalizado (si ya existía, devuelve el mismo: no duplica) |
| PUT | `/api/visitas/{id}` | Editar un protocolo (mismo cuerpo que el POST; reemplaza las revisiones) |
| DELETE | `/api/visitas/{id}` | Eliminar → 204 |

Las respuestas de técnicos nunca incluyen la `clave`. Errores: 400 datos inválidos, 401 login fallido,
404 no encontrado, 409 duplicado; siempre como `{ timestamp, status, message, errors? }`.

## Tests
`mvnw.cmd test` (no necesita MySQL): pruebas unitarias de los servicios con Mockito
y pruebas de los controladores con `@WebMvcTest` + `MockMvc`.

## Tablas (las crea Hibernate)
- `tecnicos` (id, nombre, email único, clave)
- `visitas` (id, id_local, tecnico, fecha_hora, cliente, instalacion, observaciones) — único (id_local, tecnico)
- `revisiones` (id, visita_id FK, codigo_equipo, tipo_equipo, estado, justificacion, mediciones)
