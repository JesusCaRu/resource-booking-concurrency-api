# Prompt Inicial — Sistema de Reservas con Spring Boot 3 & Java 21

## PROMPT

Quiero que construyas conmigo, paso a paso, un proyecto backend completo en **Java 21 + Spring Boot 3** que sirva como pieza central de mi portfolio de desarrollador para el mercado español. El objetivo no es un CRUD genérico: quiero un sistema que resuelva un problema técnico real de **concurrencia** y esté construido con calidad de nivel profesional (tests, documentación, arquitectura limpia).

### Contexto del dominio
Sistema de **reservas de recursos limitados en el tiempo** (reserva de salas de reuniones). Dos usuarios pueden intentar reservar el mismo recurso en el mismo slot horario al mismo tiempo, y el sistema debe garantizar que solo uno gane la reserva, sin condiciones de carrera.

### Requisitos funcionales
1. Roles: **ADMIN** (crea/gestiona recursos reservables) y **USER** (busca disponibilidad y reserva).
2. CRUD de recursos (nombre, capacidad, ubicación, estado activo/inactivo) — solo ADMIN.
3. Consulta de disponibilidad por recurso y rango de fechas/horas.
4. Creación de reservas con validación de:
   - No solapamiento de horarios para el mismo recurso.
   - No reservas en el pasado.
   - Política de cancelación: no se puede cancelar con menos de 2 horas de antelación.
5. Cancelación de reservas (propio usuario o ADMIN).
6. Al confirmarse una reserva, se publica un evento asíncrono que dispara el envío de un email de confirmación (simulado o real, tu decisión, pero debe pasar por una cola de mensajes, no ser síncrono).

### Requisitos técnicos (no negociables)
- **Spring Boot 3** + **Spring Data JPA** + **PostgreSQL**.
- **Spring Security** con autenticación **JWT** (registro y login).
- **Control de concurrencia real**: implementa locking optimista con `@Version` para el caso general, y documenta en el README en qué escenario usarías locking pesimista (`PESSIMISTIC_WRITE`) en su lugar y por qué.
- **Mensajería asíncrona**: usa **RabbitMQ** (o Kafka si lo prefieres, justifícalo) para el evento de confirmación de reserva y su consumidor.
- **Manejo global de excepciones** con respuestas de error consistentes (`@ControllerAdvice`).
- **Documentación de la API** con OpenAPI/Swagger.
- **Tests**:
  - Unitarios de la lógica de negocio (JUnit 5 + Mockito).
  - Test de integración de los endpoints críticos.
  - **Test de concurrencia obligatorio**: lanza N hilos concurrentes (`ExecutorService` + `CountDownLatch`) intentando reservar el mismo slot exacto, y verifica que solo uno tiene éxito y el resto recibe un error controlado.
- **Docker**: `docker-compose.yml` que levante la app, PostgreSQL y RabbitMQ con un solo comando (`docker-compose up`).
- **Migraciones de base de datos** con Flyway o Liquibase.
