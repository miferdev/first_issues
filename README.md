# first-issues

Aplicación web para encontrar tu primer `good first issue` en proyectos open source de GitHub,
entender el repositorio antes de saltar a él, y no olvidarte de los issues que tenés en curso.

## Estado

En desarrollo. Fase 0: cimientos.

## Stack

| Capa | Tecnología |
|---|---|
| Backend | Java + Spring Boot (REST) |
| Base de datos | PostgreSQL + Flyway |
| Frontend | Angular |
| Entorno | Docker Compose |

## Estructura

```text
first_issues/
├── backend/     # Spring Boot (Maven)
├── frontend/    # Angular (npm)
├── docs/        # Requisitos, backlog y convenciones
├── postman/     # Colección de peticiones versionada
└── docker-compose.yml
```

## Documentación

- [Requisitos del proyecto](docs/requisitos_del_proyecto.md)
- [Listado de funcionalidades](docs/listado_de_funcionalidades.md)
- [Backlog vigente](docs/tickets.md)
- [Flujo de desarrollo](docs/flujo_de_desarrollo.md)
- [Convención de commits](docs/commit-cheatsheet.md)

## Cómo levantar el proyecto

> Pendiente hasta completar la tarjeta T-01 del backlog.

## Variables de entorno

Las credenciales de la base de datos y el *Personal Access Token* de GitHub viven en un archivo
`.env` que **no** se versiona. El `.env.example` con los nombres de las variables se crea en la tarjeta T-01.
