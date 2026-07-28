# 🚀 Sistema de Reservas con Spring Boot 3 & Java 21

![Java 21](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=java)
![Spring Boot 3](https://img.shields.io/badge/Spring_Boot-3.2.5-brightgreen?style=for-the-badge&logo=springboot)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue?style=for-the-badge&logo=postgresql)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-3.13-orange?style=for-the-badge&logo=rabbitmq)
![Docker](https://img.shields.io/badge/Docker_Compose-Hardened-blue?style=for-the-badge&logo=docker)
![Swagger UI](https://img.shields.io/badge/OpenAPI-Swagger_3.0-green?style=for-the-badge&logo=openapiinitiative)

> **Proyecto Backend de Nivel Profesional para el Mercado Técnico Español.**  
> Arquitectura Limpia (SOLID), Control de Concurrencia Optimista (`@Version`), Mensajería Asíncrona con RabbitMQ, Seguridad JWT y Docker Hardening.

---

## 📌 1. Descripción del Problema Técnico y de Negocio

En aplicaciones críticas del mundo real (reserva de salas de reuniones, mesas de restaurantes, plazas en eventos o citas médicas), nos enfrentamos al desafío clásico de la **concurrencia masiva y condiciones de carrera (Race Conditions)**:

> **El escenario:** Dos o más usuarios intentan reservar el mismo recurso (ejemplo: *Sala Olympus*) en el mismo rango de horario (*10:00 - 12:00*) exactamente al mismo milisegundo.

Si el backend no implementa un diseño de concurrencia riguroso:
- Ambos usuarios podrían recibir una confirmación positiva (**Doble Reserva / Overbooking**).
- La base de datos podría incurrir en inconsistencias o arrojar excepciones no controladas de clave duplicada (`SQLState 23505`).

### 💡 Solución Desarrollada en este Proyecto
1. **Atomicidad y Control Optimista:** Se garantiza que **solo una** de las solicitudes concurrentes prevalezca y confirme la reserva.
2. **Tratamiento Uniforme de Excepciones:** Las solicitudes concurrentes derrotadas son capturadas mediante `@RestControllerAdvice` y responden con un `HTTP 409 Conflict` estructurado y comprensible.
3. **Event-Driven Async Processing:** Al confirmarse la reserva, se publica un evento hacia **RabbitMQ** que es procesado de forma asíncrona por un consumidor idempotente para notificaciones por email, manteniendo el hilo HTTP libre y de baja latencia.

---

## 🏗️ 2. Arquitectura del Sistema (Mermaid Diagram)

```mermaid
graph TD
    Client["Cliente / Frontend / Swagger UI"] -->|HTTP REST / Bearer JWT| Api["Spring Boot 3 API - Java 21"]

    subgraph CoreApp["Core App Container (Non-Root User)"]
        Api --> Auth["JwtAuthenticationFilter & Spring Security"]
        Auth --> Controller["ReservationController & ResourceController"]
        Controller --> Service["ReservationService"]

        Service -->|1. Overlap Validation| Avail["AvailabilityChecker"]
        Service -->|2. Optimistic @Version Touch| DB[("PostgreSQL 16")]
        Service -->|3. Publish Event| RabbitPublisher["RabbitMQNotificationPublisher"]
    end

    subgraph Networks["Redes Aisladas Docker"]
        Api ---|backend-net| DB
        Api ---|messaging-net| RabbitMQ{{"RabbitMQ Broker"}}
    end

    subgraph Messaging["Async Messaging Queue"]
        RabbitMQ -->|Queue: reservation.confirmation.queue| Consumer["EmailNotificationConsumer"]
        Consumer -->|Simulated Email Dispatch| EmailSystem["Sistema de Notificaciones"]
    end
```

---

## ⚡ 3. Estrategia de Concurrencia: Optimista vs Pesimista

### 🟢 Concurrencia Optimista (`@Version`) — Selección para este Dominio
En la gestión de salas de reuniones o recursos corporativos, el volumen de consultas de disponibilidad supera con frecuencia al volumen de intentos de reserva simultáneos al mismo milisegundo.

- **Funcionamiento:**
  1. La entidad JPA `Resource` cuenta con la anotación `@Version Long version`.
  2. Durante la transacción de reserva, se invalida de forma optimista la versión actual del recurso.
  3. Si dos transacciones intentan confirmar sobre la misma versión inicial, la primera transacción incrementa la versión de `N` a `N+1`.
  4. La segunda transacción detecta un desajuste de versión y Hibernate arroja `OptimisticLockingFailureException`.
  5. El manejador global traduce la excepción en una respuesta clara `HTTP 409 Conflict`.

### 🔴 Alternativa Pesimista (`PESSIMISTIC_WRITE`)
Para escenarios de altísima contención (ej. venta masiva de entradas donde miles de hilos compiten por 1 asiento en 1 segundo), se implementó la variante pesimista en `ReservationRepository.java`:
```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT r FROM Resource r WHERE r.id = :id")
Optional<Resource> findByIdWithPessimisticLock(@Param("id") Long id);
```
*(Se incluye la implementación en el repositorio como demostración de ambos patrones de concurrencia).*

---

## 🛠️ 4. Principios Clean Code y SOLID Aplicados

| Principio | Aplicación en la Arquitectura |
|---|---|
| **Single Responsibility (SRP)** | Separación estricta entre validaciones de horario (`ReservationValidator`), comprobación de disponibilidad (`AvailabilityChecker`) y lógica de negocio (`ReservationService`). |
| **Open/Closed (OCP)** | Publicación de eventos abstraída en `NotificationPublisher`. Permite incorporar nuevos canales (SMS, Push) sin modificar la lógica principal. |
| **Liskov Substitution (LSP)** | Las clases concretas (`RabbitMQNotificationPublisher`, `CustomUserDetailsService`) implementan sus contratos respetando la sustituibilidad de componentes. |
| **Interface Segregation (ISP)** | Interfaces pequeñas y enfocadas en lugar de componentes monolíticos. |
| **Dependency Inversion (DIP)** | Inyección de dependencias por **constructor** (`private final`). Alto desacoplamiento respecto a la infraestructura subyacente. |

---

## 🐳 5. Infraestructura Docker & Security Hardening

- **Usuario Non-Root:** El contenedor de producción corre bajo `appuser` (UID 1001), eliminando riesgos de ejecución como usuario root.
- **Seguridad en Compose:** Opción `security_opt: ["no-new-privileges:true"]`.
- **Aislamiento de Redes:** Red `backend-net` (Base de Datos) y red `messaging-net` (Broker RabbitMQ).
- **Healthcheck Nativo:** Monitorización constante del estado mediante `/actuator/health`.
- **Flyway Migrations:** Esquerma e inserción de datos semilla automatizados.

### Arranque Rápido con Docker Compose:
```bash
docker-compose up --build -d
```

---

## 🔗 6. Enlaces y Servicios Disponibles

Una vez levantado el stack:

- 🚀 **Swagger UI (Documentación Interactiva REST):**  
  [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- 🏥 **Healthcheck Endpoint (Spring Boot Actuator):**  
  [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health)
- 🐰 **RabbitMQ Management Dashboard:**  
  [http://localhost:15672](http://localhost:15672) *(guest / guest)*

---

## 📖 7. Guía de Uso Paso a Paso

Para una explicación super detallada con ejemplos de peticiones cURL, JSONs de prueba, obtención de tokens JWT y flujo completo en Swagger UI, consulta nuestro documento dedicado:

👉 **[GUÍA DE USO PASO A PASO (GUIA_DE_USO.md)](file:///c:/Users/jesus/Desktop/Proyecto%20en%20java/GUIA_DE_USO.md)**

---

## 🧪 8. Pruebas Automatizadas

El proyecto cuenta con una suite completa de pruebas unitarias, de integración y un **Test de Concurrencia Automatizado** (`ReservationConcurrencyTest.java`):

```bash
# En Windows:
mvnw.cmd test

# En Linux / macOS:
./mvnw test
```

### Demostración del Test de Concurrencia
Se lanzan **10 hilos paralelos simultáneos** solicitando la misma sala en el mismo horario exacto:
- **1 solicitud** se confirma correctamente (`HTTP 201 Created`).
- **9 solicitudes** son rechazadas de forma controlada (`HTTP 409 Conflict`).

---

## 📋 9. Resumen de Endpoints Principales

| Método | Endpoint | Permiso | Descripción |
|---|---|---|---|
| `POST` | `/api/v1/auth/login` | Público | Autenticación y generación de Token JWT |
| `POST` | `/api/v1/auth/register` | Público | Registro de nuevo usuario (`ROLE_USER`) |
| `GET` | `/api/v1/resources` | Autenticado | Consulta de recursos paginados con filtros |
| `GET` | `/api/v1/resources/{id}/availability` | Autenticado | Rango de horarios ocupados en una sala |
| `POST` | `/api/v1/resources` | **ROLE_ADMIN** | Alta de nuevas salas o recursos |
| `POST` | `/api/v1/reservations` | Autenticado | Creación de reserva con control de concurrencia |
| `GET` | `/api/v1/reservations/me` | Autenticado | Histórico de reservas del usuario |
| `PATCH` | `/api/v1/reservations/{id}/cancel` | Autenticado | Cancelación con política de 2h de antelación |

---

*Desarrollado con Java 21 + Spring Boot 3 para presentar calidad de código profesional en el mercado de software.*
