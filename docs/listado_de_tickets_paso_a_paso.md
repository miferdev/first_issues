# Listado de Tickets Paso a Paso

> **Estado: reemplazado.** Este documento es la primera versión del backlog y quedó desactualizado
> (el filtro por framework cambió de enfoque y se agregaron decisiones de seguridad, caché y Docker).
> El backlog vigente es [`docs/tickets.md`](tickets.md).
> Se conserva como registro de la planificación inicial.

Este backlog está ordenado secuencialmente para construir el proyecto de forma progresiva, validando cada capa antes de pasar a la siguiente.

---

## Fase 1: Cimientos y Conexión con GitHub

### [T-01] Configuración inicial de Spring Boot y PostgreSQL
* **Complejidad:** Baja
* **Objetivo:** Tener el proyecto backend arrancando y conectado correctamente a PostgreSQL.
* **Tareas:**
  * Crear proyecto Spring Boot (Web, Data JPA, PostgreSQL Driver, Validation, Flyway/Liquibase).
  * Configurar `application.yml` con variables de entorno para la base de datos.
  * Crear una primera migración SQL de prueba y un endpoint `GET /api/health` que verifique que la app y la BD responden.
* **Criterio de aceptación:** La aplicación arranca sin errores y `GET /api/health` devuelve `200 OK`.

---

### [T-02] Servicio de búsqueda de *issues* (`good first issue`) con filtros
* **Complejidad:** Media
* **Objetivo:** Consultar la API de GitHub y devolver un listado limpio de *issues* filtrados por lenguaje y framework.
* **Tareas:**
  * Implementar cliente HTTP (`RestClient` o `WebClient`) hacia `https://api.github.com/search/issues`.
  * Soportar parámetros opcionales: `language`, `framework`, `query` y `page`.
  * Mapear la respuesta de GitHub a un DTO propio (`IssueSummaryDTO`).
  * Gestionar errores de *rate limit* o disponibilidad de GitHub mediante `@RestControllerAdvice`.
* **Criterio de aceptación:** `GET /api/issues?language=java&framework=spring` devuelve una lista paginada y limpia de *issues* abiertos con etiqueta `good first issue`.

---

### [T-03] Obtención del `README` y guía de contribución del repositorio
* **Complejidad:** Media
* **Objetivo:** Enriquecer la vista de un *issue* con contexto del proyecto y ayuda sobre *commits* y PRs.
* **Tareas:**
  * Crear endpoint `GET /api/repositories/{owner}/{repo}/context` que obtenga el `README` desde la API de GitHub (decodificando Base64 o pidiendo formato raw/HTML limpio).
  * Comprobar si existe `CONTRIBUTING.md` en el repositorio para extraer enlace o pautas básicas.
  * Incluir una guía estándar de nomenclatura de *commits* y creación de PRs cuando el repo no tenga reglas explícitas.
* **Criterio de aceptación:** El endpoint devuelve el contenido del `README` legible junto con la guía de *commits*/PRs.

---

## Fase 2: Usuarios y Seguimiento en PostgreSQL

### [T-04] Registro y autenticación de usuarios
* **Complejidad:** Media
* **Objetivo:** Permitir que los usuarios creen cuenta e inicien sesión.
* **Tareas:**
  * Crear migración y entidad `User` (`id`, `username`, `email`, `password_hash`, `created_at`).
  * Configurar Spring Security con hashing de contraseñas (`BCrypt`) y generación/validación de JWT.
  * Implementar endpoints `POST /api/auth/register` y `POST /api/auth/login`.
* **Criterio de aceptación:** Un usuario puede registrarse, iniciar sesión y acceder a rutas protegidas usando su token.

---

### [T-05] Registro de *issue* "En progreso" al hacer clic hacia GitHub
* **Complejidad:** Media
* **Objetivo:** Guardar automáticamente en base de datos que el usuario ha empezado a mirar/trabajar un *issue*.
* **Tareas:**
  * Crear migración y entidad `TrackedIssue` (`id`, `user_id`, `github_issue_id`, `repo_full_name`, `issue_number`, `issue_title`, `issue_url`, `status` [`IN_PROGRESS`, `SOLVED`, `ABANDONED`], `github_state`, `started_at`, `last_checked_at`).
  * Crear endpoint `POST /api/tracking` que registre el *issue* en estado `IN_PROGRESS` para el usuario autenticado (evitando duplicados si ya lo tenía activo).
* **Criterio de aceptación:** Al invocar `POST /api/tracking` con los datos del *issue*, queda guardado en PostgreSQL asociado al usuario.

---

### [T-06] Comprobación de estado en GitHub y recordatorios al volver
* **Complejidad:** Media
* **Objetivo:** Verificar el estado real de los *issues* en curso del usuario y permitir actualizar su estado.
* **Tareas:**
  * Crear endpoint `GET /api/tracking/active` que recupere los *issues* `IN_PROGRESS` del usuario, consulte su estado actual en GitHub (`open` o `closed`) y actualice `github_state` y `last_checked_at`.
  * Crear endpoint `PATCH /api/tracking/{id}` para que el usuario responda al recordatorio cambiando el estado a `SOLVED`, `ABANDONED` o manteniendo `IN_PROGRESS`.
* **Criterio de aceptación:** Si un *issue* se cerró en GitHub, el endpoint lo refleja para que el frontend pregunte al usuario si lo resolvió.

---

## Fase 3: Interfaz en Angular

### [T-07] Estructura base en Angular, Login/Registro y Buscador con filtros
* **Complejidad:** Media
* **Objetivo:** Construir la interfaz principal para buscar *issues* y ver su contexto.
* **Tareas:**
  * Crear proyecto Angular con rutas (`login`, `register`, `issues`, `issue-detail`).
  * Implementar interceptor HTTP para adjuntar el token JWT.
  * Construir pantalla de exploración con selectores de **lenguaje** y **framework**, listado de resultados y vista de detalle con el `README` renderizado y la guía de *commits*/PRs.
  * Conectar el botón **"Ir al issue en GitHub"** para llamar a `POST /api/tracking` antes de abrir la pestaña externa.
* **Criterio de aceptación:** El usuario puede filtrar *issues*, leer el `README` y la guía, y al pulsar para ir a GitHub queda registrado su seguimiento.

---

### [T-08] Panel y avisos de recordatorio al regresar
* **Complejidad:** Baja-Media
* **Objetivo:** Mostrar recordatorios amables cuando el usuario vuelve a la aplicación.
* **Tareas:**
  * Al iniciar sesión o entrar en la vista principal, consultar `GET /api/tracking/active`.
  * Mostrar un banner o tarjeta destacada por cada *issue* en curso indicando si sigue abierto o si ya aparece cerrado en GitHub.
  * Añadir botones de respuesta rápida (*"Sigo trabajando en ello"*, *"¡Lo resolví!"*, *"Dejarlo por ahora"*) conectados a `PATCH /api/tracking/{id}`.
* **Criterio de aceptación:** Flujo completo funcional de principio a fin: buscar -> leer contexto -> ir a GitHub -> volver -> recibir recordatorio -> actualizar estado.