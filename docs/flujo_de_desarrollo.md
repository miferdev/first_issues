# Flujo de Desarrollo y Metodología de Trabajo

## 1. Enfoque General: Rebanadas Verticales (*Vertical Slicing*)
En lugar de construir todo el backend o todo el frontend por separado, el proyecto se desarrollará en bloques funcionales completos:
1. **Núcleo de integración con GitHub (sin usuarios aún):** Búsqueda de *issues*, filtros y obtención de `README`.
2. **Persistencia y usuarios:** Registro, login y guardado de *issues* en seguimiento en PostgreSQL.
3. **Sincronización y recordatorios:** Comprobación del estado del *issue* al volver el usuario.
4. **Interfaz en Angular:** Conexión de cada bloque con pantallas limpias y funcionales.

---

## 2. Flujo de Trabajo con Git y GitHub
Aunque sea un proyecto personal, se recomienda aplicar exactamente el mismo flujo profesional que la aplicación enseña a los usuarios:

### Convención de Ramas
* `main`: Código estable y funcional.
* `feat/<nombre-corto>`: Nuevas funcionalidades (ej. `feat/github-issue-search`, `feat/readme-viewer`).
* `fix/<nombre-corto>`: Corrección de errores (ej. `fix/github-rate-limit-handling`).
* `chore/<nombre-corto>`: Configuración, dependencias o migraciones (ej. `chore/postgres-flyway-setup`).

### Convención de *Commits* (*Conventional Commits*)
* `feat: ...` para nuevas características.
* `fix: ...` para correcciones de bugs.
* `docs: ...` para documentación.
* `refactor: ...` para mejoras internas sin cambiar comportamiento.
* `chore: ...` para tareas de configuración o mantenimiento.

### Ciclo por cada Ticket
1. Crear o tomar el ticket correspondiente de la lista.
2. Crear una rama nueva desde `main`.
3. Implementar los cambios en pasos pequeños y realizar *commits* atómicos.
4. Probar el endpoint (con Postman/curl/tests) y/o la vista en Angular.
5. Abrir una *Pull Request* hacia `main`, revisar los cambios y fusionar.

---

## 3. Estructura de Carpetas

Repositorio único (*monorepo*): backend y frontend viven en el mismo repo pero son proyectos independientes.

```text
first_issues/
├── backend/          # Proyecto Maven de Spring Boot
├── frontend/         # Proyecto npm de Angular
├── docs/             # Requisitos, tickets y convenciones
├── postman/          # Colección de peticiones versionada
└── docker-compose.yml
```

### Backend (Spring Boot)
```text
backend/src/main/java/com/tuusuario/firstissues/
├── config/          # Seguridad y cliente HTTP
├── controller/      # Controladores REST (Auth, Issues, Tracking)
├── dto/             # Objetos de petición y respuesta (API interna y GitHub)
├── entity/          # Entidades JPA (User, TrackedIssue)
├── exception/       # Manejo global de errores (@RestControllerAdvice)
├── repository/      # Repositorios Spring Data JPA
└── service/         # Lógica de negocio y cliente de GitHub API
```

### Frontend (Angular)
```text
frontend/src/app/
├── core/            # Servicios HTTP, interceptores de auth, guards
├── features/
│   ├── auth/        # Login y registro
│   ├── issues/      # Buscador, filtros y detalle con README + guía PR
│   └── tracking/    # Panel/banner de recordatorio de issues en curso
└── shared/          # Componentes reutilizables (navbar, badges, loaders)
```

**CORS no se configura en ningún entorno.** En desarrollo el dev server de Angular reenvía `/api`
mediante `proxy.conf.json`; en producción nginx sirve el frontend y hace *reverse proxy* de `/api`
hacia el backend. En ambos casos el navegador ve un solo origen.

---

## 4. Entornos y Contenedores

Tres servicios, cada uno en su propio contenedor, con redes separadas:

```text
front-net
  ├── frontend (nginx)   ← único puerto publicado al host
  └── backend  (8080)

back-net
  ├── backend
  └── db (postgres)      ← sin publicación al host, sin salida a internet
```

- `frontend` no puede alcanzar la base de datos: no existe en su red.
- `db` no tiene salida a internet.
- `backend` es el único puente entre las dos redes.

Kubernetes y OpenShift quedan fuera de alcance: agregan un clúster y mucho YAML para tres contenedores.
Docker Compose cubre desarrollo y un despliegue en un VPS pequeño.

---

## 5. Criterio de Terminado (*Definition of Done*)

Un ticket se considera completado cuando:
* El código compila sin errores ni advertencias críticas.
* La funcionalidad cumple los criterios descritos en el ticket.
* Los errores habituales (ej. usuario no encontrado, fallo en API de GitHub) devuelven respuestas controladas.
* Los tests del *slice* pasan. Se escriben al cerrar cada rebanada vertical, no al final del proyecto.
* Los cambios están integrados en `main`.