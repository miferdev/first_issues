# Tablero — first-issues

Aplicación web para encontrar `good first issue` y darles seguimiento.
Stack: Spring Boot + PostgreSQL + Angular. Flujo: rebanadas verticales.

Una tarjeta se cierra **solo cuando se verifica funcionando**, no cuando compila.

---

## Lista 0 · Fundaciones

### T-00 — Inicializar repositorio

**Objetivo:** repo git listo con estructura y documentación en su lugar, antes de escribir código.

**Checklist:**
- [ ] `git init` y rama `main`
- [x] `.gitignore` para Maven, Node/Angular, IDE y `.env`
- [x] `README.md` con descripción del proyecto y stack
- [x] Documentación centralizada en `docs/`
- [ ] Colección Postman vacía en `postman/`
- [ ] Primer commit: `chore: bootstrap repository`

> `backend/` y `frontend/` no se crean acá: git no versiona carpetas vacías.
> Nacen con el proyecto real en T-01 y T-07.

**DoD:** `git status` limpio y el primer commit en `main`.

---

### T-01 — Backend con PostgreSQL y Flyway

**Objetivo:** backend arrancando, conectado a Postgres, con migraciones funcionando.

**Checklist:**
- [ ] Spring Boot: Web, Data JPA, Validation, PostgreSQL Driver, Flyway, Actuator, Cache
- [ ] `application.yml` con variables de entorno para la DB
- [ ] `application-dev.yml`: Actuator expone todos los endpoints
- [ ] `V1__baseline.sql`
- [ ] `SecurityFilterChain` con `anyRequest().permitAll()` y `// TODO T-04: cerrar`
- [ ] `docker-compose.yml`: servicios `db` y `backend`, redes `front-net` / `back-net`
- [ ] `db` con healthcheck y volumen nombrado
- [ ] `.env.example` con las variables necesarias

**DoD:** `GET /actuator/health` devuelve `UP` con `db: UP`. `docker compose up` levanta ambos y Flyway aplica `V1`.

---

### T-02 — Búsqueda de good first issues

**Objetivo:** endpoint paginado que devuelve issues `good first issue` filtrados por lenguaje y keyword.

**Checklist:**
- [ ] `RestClient` contra `https://api.github.com/search/issues` con PAT desde variable de entorno
- [ ] Query builder: variantes de label, `language:`, `is:issue is:open`, keyword libre
- [ ] El parámetro `framework` se traduce a término de búsqueda (decisión C)
- [ ] `IssueSummaryDTO` y mapeo desde la respuesta de GitHub
- [ ] Paginación: `page`, `per_page`, `total_count`, `hasNext`, `incompleteResults`
- [ ] Caché Caffeine con TTL 10 min sobre la query normalizada
- [ ] Errores 403 / 422 / 503 / timeout como Problem Details (RFC 7807) vía `@RestControllerAdvice`
- [ ] Colección Postman con un caso feliz y un caso de error

**DoD:** `GET /api/issues?language=java&q=spring&page=1` devuelve lista limpia y paginada. Una segunda llamada idéntica no toca GitHub (sale de caché).

---

## Lista 1 · Contexto

### T-03 — README, CONTRIBUTING y guía de PR

**Objetivo:** enriquecer la vista de un issue con contexto del repositorio y ayuda para contribuir.

**Checklist:**
- [ ] `GET /api/repositories/{owner}/{repo}/context`
- [ ] README vía `/repos/{owner}/{repo}/readme` (base64) con límite de tamaño
- [ ] Detección de `CONTRIBUTING.md`
- [ ] Guía estándar (Conventional Commits y estructura de PR con `Closes #N`) cuando el repo no tiene reglas propias
- [ ] Caché por repositorio

**DoD:** devuelve markdown legible más la guía. Un repo sin `CONTRIBUTING.md` recibe la guía estándar.

---

## Lista 2 · Usuarios y seguimiento

### T-04 — Registro, login y reglas de seguridad

**Objetivo:** usuarios pueden crear cuenta e iniciar sesión; el resto de la API queda explícitamente pública.

**Checklist:**
- [ ] Migración `users` (`id`, `username`, `email` único, `password_hash`, `created_at`)
- [ ] BCrypt para el hash de contraseñas
- [ ] Generación y validación de JWT
- [ ] `POST /api/auth/register` y `POST /api/auth/login`
- [ ] `SecurityFilterChain` final: público todo excepto `/api/tracking/**`
- [ ] Filtro JWT que autentica **si hay token**, sin rechazar cuando falta
- [ ] 3 tests de seguridad: token válido, token inválido, sin token en ruta protegida

**DoD:** registro, login y `/api/tracking/active` con token responde. Sin token devuelve 401.

**Bloqueada por:** decisión JWT en header `Authorization` vs cookie `httpOnly` (recomendado: header).

---

### T-05 — Registrar issue en seguimiento

**Objetivo:** guardar que el usuario empezó a trabajar un issue, sin confiar en datos del cliente.

**Checklist:**
- [ ] Migración `tracked_issues` con índice único `(user_id, repo_full_name, issue_number)`
- [ ] `POST /api/tracking` recibe solo `repoFullName` e `issueNumber`
- [ ] El backend re-consulta GitHub y persiste los datos canónicos
- [ ] Idempotente: si ya existe uno activo, devuelve el existente
- [ ] Los estados se guardan como `IN_PROGRESS`, `SOLVED`, `ABANDONED`

**DoD:** dos POST idénticos dejan un solo registro en la base.

---

### T-06 — Estado en GitHub y recordatorios

**Objetivo:** al volver, el usuario ve si sus issues siguen abiertos o se cerraron, sin quemar el rate limit.

**Checklist:**
- [ ] `GET /api/tracking/active` consulta GitHub solo si `last_checked_at` es nulo o tiene más de 6 horas
- [ ] Tras consultar, actualiza `github_state` y `last_checked_at`
- [ ] `PATCH /api/tracking/{id}` con transiciones `IN_PROGRESS` / `SOLVED` / `ABANDONED`
- [ ] La respuesta incluye `lastCheckedAt` para que el front muestre la antigüedad

**DoD:** un issue cerrado en GitHub queda con `github_state = closed` y el front puede preguntar si lo resolvió.

---

## Lista 3 · Interfaz

### T-07 — Angular: base, auth y buscador

**Objetivo:** primera pantalla usable: registrarse, entrar y buscar issues.

**Checklist:**
- [ ] Proyecto Angular 21 con rutas `login`, `register`, `issues`
- [ ] `proxy.conf.json` que reenvía `/api` a `localhost:8080` (cero CORS en desarrollo)
- [ ] Interceptor HTTP que adjunta el JWT
- [ ] Guard de rutas protegidas
- [ ] Buscador con `debounceTime(400)` y selectores de lenguaje y framework
- [ ] Estados de carga, vacío y error

**DoD:** login funciona y el buscador devuelve resultados filtrados sin configurar CORS.

---

### T-08 — Detalle, README y botón asignar

**Objetivo:** el usuario entiende el issue y el proyecto antes de saltar a GitHub.

**Checklist:**
- [ ] Vista de detalle con descripción, autor, fecha y labels
- [ ] README renderizado con sanitización y límite de tamaño
- [ ] Guía de commits y PR visible
- [ ] Botón "Asignar" como `<a target="_blank" rel="noopener">` con el POST disparado en el click

**DoD:** se lee el contexto completo y el click registra el seguimiento y abre GitHub.

---

### T-09 — Panel de recordatorios

**Objetivo:** recordar al usuario qué tiene en curso cuando vuelve a entrar.

**Checklist:**
- [ ] Consultar `/api/tracking/active` al entrar
- [ ] Banner por issue con estado abierto o cerrado y antigüedad del chequeo
- [ ] Botones "Sigo en ello", "Ya lo resolví", "Lo dejo por ahora" conectados a `PATCH`

**DoD:** flujo completo: buscar, asignar, volver, recibir recordatorio y actualizar estado.

---

## Lista 4 · Pulido y futuro

### T-10 — Landing / About

**Objetivo:** explicar qué es la aplicación a quien entra por primera vez.

**Checklist:**
- [ ] Ruta `/about` con la descripción del proyecto
- [ ] Enlace en la navbar

**DoD:** accesible y sin dependencias del backend.

---

### T-11 — Docker completo

**Objetivo:** los tres servicios en contenedores separados, funcionando en un solo origen.

**Checklist:**
- [ ] Dockerfile multi-stage del backend
- [ ] Dockerfile multi-stage del frontend más nginx
- [ ] nginx con `location /api/ { proxy_pass http://backend:8080; }`
- [ ] Redes separadas: `db` solo en `back-net`, `frontend` solo en `front-net`
- [ ] Solo se publica el puerto de nginx al host

**DoD:** `docker compose up` levanta los tres servicios y la aplicación funciona desde un único origen.

---

### T-12 — Filtro real por framework con repo_cache (opcional)

**Objetivo:** reemplazar la keyword libre por un filtro contra los topics reales del repositorio.

**Checklist:**
- [ ] `V2__repo_cache.sql`, entidad y repositorio
- [ ] `frameworks.yml` con el catálogo curado de framework a topics
- [ ] Clasificación on-miss vía `/repos/{owner}/{repo}/topics`, persistida 7 días
- [ ] `framework` deja de ser keyword y pasa a ser filtro real

**DoD:** `GET /api/issues?language=java&framework=spring` devuelve solo repos con topic de Spring.

**Depende de:** T-02.
