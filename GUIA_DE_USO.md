# 📖 Guía de Uso Paso a Paso - Sistema de Reservas

Esta guía está diseñada para que cualquier persona (reclutador, desarrollador, evaluador técnico o usuario final) pueda ejecutar, probar y comprender al 100% el funcionamiento del **Sistema de Reservas con Spring Boot 3 & Java 21**.

---

## 📋 Índice
1. [Requisitos Previos](#1-requisitos-previos)
2. [Paso 1: Arrancar la Aplicación](#paso-1-arrancar-la-aplicación)
3. [Paso 2: Acceder a Swagger UI e Interfaces](#paso-2-acceder-a-swagger-ui-e-interfaces)
4. [Paso 3: Credenciales de Prueba](#paso-3-credenciales-de-prueba)
5. [Paso 4: Autenticación y Obtención del Token JWT](#paso-4-autenticación-y-obtención-del-token-jwt)
6. [Paso 5: Autorizar Swagger UI con el Token JWT](#paso-5-autorizar-swagger-ui-con-el-token-jwt)
7. [Paso 6: Consultar Salas y Recursos Reservables](#paso-6-consultar-salas-y-recursos-reservables)
8. [Paso 7: Consultar la Disponibilidad de una Sala](#paso-7-consultar-la-disponibilidad-de-una-sala)
9. [Paso 8: Crear una Nueva Reserva (Validación de Concurrencia y Mensajería)](#paso-8-crear-una-nueva-reserva)
10. [Paso 9: Consultar Reservas del Usuario y Reservas Globales (ADMIN)](#paso-9-consultar-reservas-del-usuario-y-reservas-globales)
11. [Paso 10: Cancelar una Reserva (Regla de Negocio de 2 Horas)](#paso-10-cancelar-una-reserva)
12. [Paso 11: Monitorear Mensajería Asíncrona en RabbitMQ Dashboard](#paso-11-monitorear-mensajería-asíncrona-en-rabbitmq)
13. [Paso 12: Ejecutar la Prueba Automatizada de Concurrencia](#paso-12-ejecutar-la-prueba-automatizada-de-concurrencia)
14. [Tabla Resumen de Endpoints REST](#tabla-resumen-de-endpoints-rest)
15. [Preguntas Frecuentes y Solución de Problemas (Troubleshooting)](#preguntas-frecuentes-y-solución-de-problemas)

---

## 1. Requisitos Previos

Asegúrate de contar con alguno de estos componentes en tu equipo:
- **Docker Desktop** (Recomendado para la experiencia completa con PostgreSQL y RabbitMQ).
- **Java 21 JDK** (Si prefieres ejecutar el proyecto localmente sin Docker).

---

## Paso 1: Arrancar la Aplicación

### Opción A: Despliegue Completo con Docker (Recomendado)
Abre la consola de comandos en la carpeta raíz del proyecto y ejecuta:

```bash
docker-compose up --build -d
```

Este comando levantará 3 contenedores aislados:
1. `booking_postgres`: Base de datos PostgreSQL 16.
2. `booking_rabbitmq`: Servidor de mensajería asíncrona RabbitMQ 3.13 con Dashboard.
3. `booking_app`: Aplicación Spring Boot 3 ejecutándose bajo un usuario sin privilegios root.

Para verificar que todos los servicios están encendidos y saludables:
```bash
docker compose ps
```

---

### Opción B: Ejecución Local Standalone (Perfil Test / H2)
Si deseas probar la aplicación sin levantar Docker:

```bash
# En Windows (PowerShell / CMD):
mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=test"

# En Linux / macOS:
./mvnw spring-boot:run -Dspring-boot.run.profiles=test
```

---

## Paso 2: Acceder a Swagger UI e Interfaces

Una vez levantada la aplicación, abre tu navegador web en las siguientes URLs:

- 🚀 **Swagger UI (Documentación Interactiva REST):**  
  [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- 🏥 **Healthcheck Endpoint (Spring Boot Actuator):**  
  [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health)
- 🐰 **RabbitMQ Management Dashboard:**  
  [http://localhost:15672](http://localhost:15672) *(Usuario: `guest` | Contraseña: `guest`)*

---

## Paso 3: Credenciales de Prueba

Al iniciar, la base de datos se migra e inicializa automáticamente con **Flyway** incluyendo datos semilla:

| Rol | Email | Contraseña | Descripción |
|---|---|---|---|
| 👑 **ADMIN** | `admin@booking.com` | `password123` | Control total: Crear salas, ver todas las reservas, modificar recursos |
| 👤 **USER** | `user@booking.com` | `password123` | Usuario estándar: Reservar salas, ver y cancelar sus propias reservas |

---

## Paso 4: Autenticación y Obtención del Token JWT

Para interactuar con la API REST protegida, primero debemos obtener un token **JWT Bearer**.

### 📱 Desde Swagger UI:
1. Despliega el grupo **Authentication** y selecciona `POST /api/v1/auth/login`.
2. Haz clic en **Try it out**.
3. En el campo **Request body**, escribe:
   ```json
   {
     "email": "user@booking.com",
     "password": "password123"
   }
   ```
4. Presiona el botón azul **Execute**.
5. Recibirás una respuesta `HTTP 200 OK` similar a esta:
   ```json
   {
     "token": "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJ1c2VyQGJvb2tpbmcuY29tIiwicm9sZXMiOiJST0xFX1VTRVIiLCJpYXQiOjE3ODUyNTY2OTEsImV4cCI6MTc4NTM0MzA5MX0...",
     "user": {
       "id": 2,
       "email": "user@booking.com",
       "fullName": "John Doe User",
       "role": "ROLE_USER"
     }
   }
   ```
6. **Copia todo el texto del campo `"token"`** (sin las comillas).

---

### 💻 Desde la Consola de Comandos (cURL / PowerShell):

**cURL:**
```bash
curl -X POST "http://localhost:8080/api/v1/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email":"user@booking.com","password":"password123"}'
```

**PowerShell:**
```powershell
$body = @{ email = 'user@booking.com'; password = 'password123' } | ConvertTo-Json
$res = Invoke-RestMethod -Uri 'http://localhost:8080/api/v1/auth/login' -Method Post -ContentType 'application/json' -Body $body
$res.token
```

---

## Paso 5: Autorizar Swagger UI con el Token JWT

1. En la parte superior derecha de la página de Swagger UI, haz clic en el botón verde **Authorize** (icono de candado).
2. En la ventana emergente, en el cuadro de texto bajo `Value:`, escribe:
   ```text
   Bearer PEGA_AQUI_TU_TOKEN_JWT
   ```
   *(Ejemplo: `Bearer eyJhbGciOiJIUzUx...`)*
3. Haz clic en **Authorize** y luego en **Close**.
4. ¡Listo! Ahora el icono del candado se mostrará cerrado y todas las peticiones incluirán la cabecera `Authorization: Bearer <token>`.

---

## Paso 6: Consultar Salas y Recursos Reservables

### Petición HTTP:
`GET /api/v1/resources?active=true&minCapacity=5&page=0&size=10`

### En Swagger UI:
1. Despliega la sección **Resources** -> `GET /api/v1/resources`.
2. Haz clic en **Try it out**.
3. Deja los parámetros opcionales o ajusta `active=true` y `minCapacity=5`.
4. En el campo `sort`, déjalo vacío o usa `id,asc`.
5. Ejecuta la petición.

### Respuesta esperada (`HTTP 200 OK`):
```json
{
  "content": [
    {
      "id": 1,
      "name": "Sala Olympus",
      "description": "Sala de reuniones ejecutiva equipada con videoconferencia y proyector 4K",
      "capacity": 12,
      "location": "Planta 3 - Modulo A",
      "active": true,
      "version": 0
    },
    {
      "id": 2,
      "name": "Sala Nexus",
      "description": "Espacio colaborativo con pizarra interactiva y capacidad flexible",
      "capacity": 8,
      "location": "Planta 2 - Modulo B",
      "active": true,
      "version": 0
    },
    {
      "id": 3,
      "name": "Auditorio Central",
      "description": "Espacio para conferencias y presentaciones globales de la compañía",
      "capacity": 50,
      "location": "Planta 1 - Hall Principal",
      "active": true,
      "version": 0
    }
  ],
  "totalElements": 3,
  "totalPages": 1
}
```

---

## Paso 7: Consultar la Disponibilidad de una Sala

Antes de realizar una reserva, puedes consultar los rangos ocupados o si una sala está libre en un intervalo específico.

### Petición HTTP:
`GET /api/v1/resources/1/availability?start=2026-08-10T08:00:00&end=2026-08-10T18:00:00`

### Parámetros:
- `id` (path): `1` *(ID de la Sala Olympus)*
- `start` (query): `2026-08-10T08:00:00`
- `end` (query): `2026-08-10T18:00:00`

### Respuesta esperada (`HTTP 200 OK`):
Retorna la lista de intervalos actualmente reservados en esa ventana temporal. Si la sala está totalmente libre, retornará una lista vacía `[]`.

---

## Paso 8: Crear una Nueva Reserva

### Petición HTTP:
`POST /api/v1/reservations`

### Cuerpo JSON de la petición:
```json
{
  "resourceId": 1,
  "startTime": "2026-08-10T10:00:00",
  "endTime": "2026-08-10T12:00:00"
}
```

### Reglas de Validación Aplicadas:
1. **Solapamiento:** La API verifica en base de datos que no exista otra reserva `CONFIRMED` en la misma sala para ese intervalo.
2. **Fecha Futura:** `startTime` debe ser una fecha posterior al momento actual.
3. **Duración Coherente:** `endTime` debe ser estrictamente posterior a `startTime`.
4. **Control de Concurrencia:** La versión del recurso se incrementa de forma optimista. Si dos usuarios envían esta petición exactamente al mismo milisegundo, la base de datos aborta la transacción duplicada.
5. **Mensajería Asíncrona:** Tras persistir la reserva, la aplicación publica un mensaje a RabbitMQ (`reservation.confirmation.queue`), el cual es consumido de forma asíncrona para simular la confirmación por correo electrónico.

### Respuesta esperada (`HTTP 201 Created`):
```json
{
  "id": 1,
  "resourceId": 1,
  "resourceName": "Sala Olympus",
  "userId": 2,
  "userEmail": "user@booking.com",
  "startTime": "2026-08-10T10:00:00",
  "endTime": "2026-08-10T12:00:00",
  "status": "CONFIRMED",
  "createdAt": "2026-07-28T18:30:00"
}
```

---

## Paso 9: Consultar Reservas del Usuario y Reservas Globales

### Ver Mis Reservas (Usuario Autenticado)
`GET /api/v1/reservations/me`
- Muestra las reservas asociadas únicamente al usuario con el token JWT actual.

### Ver Todas las Reservas (Solo Rol ADMIN)
`GET /api/v1/reservations?resourceId=1&status=CONFIRMED`
- Requiere token JWT de un usuario con rol `ROLE_ADMIN` (`admin@booking.com`).
- Permite filtrar por sala (`resourceId`), usuario (`userId`) o estado (`CONFIRMED`, `CANCELLED`).

---

## Paso 10: Cancelar una Reserva

### Petición HTTP:
`PATCH /api/v1/reservations/1/cancel`

### Regla de Negocio de Cancelación:
- **Usuarios Estándar:** Deben cancelar con al menos **2 horas de antelación** al inicio de la reserva (`startTime`).
- **Administradores:** Pueden cancelar en cualquier momento.

### Si se cumple la regla (`HTTP 200 OK`):
```json
{
  "id": 1,
  "resourceId": 1,
  "resourceName": "Sala Olympus",
  "userId": 2,
  "userEmail": "user@booking.com",
  "startTime": "2026-08-10T10:00:00",
  "endTime": "2026-08-10T12:00:00",
  "status": "CANCELLED",
  "updatedAt": "2026-07-28T18:35:00"
}
```

### Si se viola la regla de antelación (`HTTP 400 Bad Request`):
```json
{
  "timestamp": "2026-07-28T18:35:00",
  "status": 400,
  "error": "Invalid Cancellation Policy",
  "message": "Reservations can only be cancelled at least 2 hours prior to the start time",
  "path": "/api/v1/reservations/1/cancel"
}
```

---

## Paso 11: Monitorear Mensajería Asíncrona en RabbitMQ

1. Abre en tu navegador [http://localhost:15672](http://localhost:15672).
2. Inicia sesión con:
   - **Username:** `guest`
   - **Password:** `guest`
3. Ve a la pestaña **Exchanges** -> Verás creado `booking.exchange`.
4. Ve a la pestaña **Queues** -> Verás la cola `reservation.confirmation.queue`.
5. Al crear una nueva reserva en la API, verás un pico en la gráfica de mensajes entrantes (*Publish*) y cómo el consumidor `EmailNotificationConsumer` procesa el mensaje inmediatamente (*Deliver/Acknowledge*).

---

## Paso 12: Ejecutar la Prueba Automatizada de Concurrencia

El proyecto incluye un test automatizado que simula colisiones de 10 usuarios simultáneos en el mismo milisegundo mediante hilos paralelos (`ExecutorService` + `CountDownLatch`).

Para ejecutar los tests:

```bash
# En Windows:
mvnw.cmd test

# En Linux / macOS:
./mvnw test
```

### Resultado Esperado del Test de Concurrencia (`ReservationConcurrencyTest`):
```text
[INFO] Running com.booking.resourcebooking.reservation.service.ReservationConcurrencyTest
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 2.145 s
[INFO] BUILD SUCCESS
```
- **1 reserva exitosa** (`HTTP 201`).
- **9 reservas rechazadas controladamente** (`HTTP 409 Conflict`).

---

## Tabla Resumen de Endpoints REST

| Método | Endpoint | Permiso Requerido | Descripción |
|---|---|---|---|
| `POST` | `/api/v1/auth/login` | Público | Autentica usuario y retorna Token JWT |
| `POST` | `/api/v1/auth/register` | Público | Registra un nuevo usuario con rol `ROLE_USER` |
| `GET` | `/api/v1/resources` | Autenticado | Lista salas/recursos con paginación y filtros |
| `GET` | `/api/v1/resources/{id}` | Autenticado | Obtiene detalle completo de un recurso |
| `GET` | `/api/v1/resources/{id}/availability` | Autenticado | Consulta intervalos ocupados en una sala |
| `POST` | `/api/v1/resources` | **ROLE_ADMIN** | Crea un nuevo recurso/sala reservable |
| `PUT` | `/api/v1/resources/{id}` | **ROLE_ADMIN** | Modifica los datos de un recurso |
| `DELETE` | `/api/v1/resources/{id}` | **ROLE_ADMIN** | Desactiva (soft-delete) un recurso |
| `POST` | `/api/v1/reservations` | Autenticado | Crea una reserva con validaciones y concurrencia |
| `GET` | `/api/v1/reservations/me` | Autenticado | Lista las reservas del usuario autenticado |
| `GET` | `/api/v1/reservations` | **ROLE_ADMIN** | Lista todas las reservas del sistema con filtros |
| `GET` | `/api/v1/reservations/{id}` | Autenticado | Muestra detalle de una reserva (propietario o admin) |
| `PATCH` | `/api/v1/reservations/{id}/cancel` | Autenticado | Cancela una reserva aplicando la política de 2h |

---

## Preguntas Frecuentes y Solución de Problemas

### ❓ ¿Por qué obtengo un error `HTTP 401 Unauthorized`?
- **Causa:** No has incluido el encabezado `Authorization` o el token ha expurado.
- **Solución:** Ejecuta el login en `POST /api/v1/auth/login`, copia el token y agrégalo con el prefijo `Bearer ` en Swagger UI o cURL.

### ❓ ¿Por qué recibo un error `HTTP 409 Conflict` al crear una reserva?
- **Causa 1:** El horario seleccionado se solapa con una reserva existente en esa sala.
- **Causa 2:** Otro usuario confirmó la reserva exactamente al mismo tiempo y ganó el bloqueo optimista de versión.
- **Solución:** Selecciona un rango de horas libre o consulta primero la disponibilidad con `GET /api/v1/resources/{id}/availability`.

### ❓ ¿Por qué recibo un error `HTTP 400 Bad Request` en el parámetro `sort`?
- **Causa:** Pasaste una propiedad no existente en la entidad (ejemplo: `sort=string`).
- **Solución:** Utiliza propiedades válidas de la entidad como `id`, `name`, `capacity`, `location` o `createdAt`, o deja el campo vacío.

---
*Desarrollado con Java 21 & Spring Boot 3 para pruebas backend de nivel profesional.*
