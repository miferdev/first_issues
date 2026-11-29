# Chuleta de Commits — Conventional Commits

Convención base: [conventionalcommits.org](https://www.conventionalcommits.org/).
Aplicada en este repositorio desde el primer commit.

## Formato

```text
<tipo>(<alcance>): <descripción>

[cuerpo opcional]

[footer opcional]
```

- `tipo`: obligatorio, minúscula.
- `(alcance)`: opcional. Módulo o carpeta afectada, minúscula.
- `descripción`: obligatoria. Imperativo, minúscula, sin punto final, ~72 caracteres en la primera línea.
- `cuerpo`: opcional. Explica **por qué**, no qué.
- `footer`: opcional. `BREAKING CHANGE:`, `Closes #12`, `Refs: T-05`.

## Tipos

| Tipo | Cuándo usarlo | Ejemplo |
|---|---|---|
| `feat` | Funcionalidad nueva o nueva capacidad de la API | `feat(issues): add keyword search to issue listing` |
| `fix` | Corrige un bug | `fix(tracking): prevent duplicate tracked issue on double click` |
| `docs` | Solo documentación | `docs(tickets): move framework filter to T-12` |
| `refactor` | Cambio interno sin cambiar comportamiento | `refactor(issues): extract query builder from service` |
| `test` | Agrega o corrige tests | `test(auth): cover expired jwt rejection` |
| `chore` | Config, dependencias, tooling | `chore(docker): add postgres service with healthcheck` |
| `style` | Formato, espacios, comas. Sin cambio de lógica | `style(backend): apply google-java-format` |
| `perf` | Mejora de rendimiento | `perf(issues): cache search queries for 10 minutes` |
| `build` | Sistema de build o gestión de dependencias | `build(backend): add flyway dependency` |
| `ci` | Configuración de CI/CD | `ci: add maven test workflow` |
| `revert` | Revierte un commit anterior | `revert: feat(issues): add semantic search` |

Regla mental: `feat` y `fix` son los dos que importan para leer un historial. El resto es orden.

## Alcances de este proyecto

`backend`, `frontend`, `issues`, `repositories`, `tracking`, `auth`, `docker`, `db`, `docs`, `tickets`

Un alcance por commit. Si necesitás dos, probablemente sean dos commits.

## Reglas que no se rompen

1. **Imperativo, no pasado.** `add`, no `added` ni `adds`. Se lee: "este commit *va a* agregar".
2. **Minúscula inicial** en la descripción. Después de los dos puntos no va mayúscula.
3. **Sin punto final.**
4. **Un commit = un cambio con sentido propio.** Si podés revertirlo sin arrastrar otra cosa, está bien.
5. **No mezclar `refactor` con `feat`.** Si renombraste medio archivo y además agregaste una feature, son dos commits.
6. **Nunca** `changes`, `wip`, `fix`, `update`, `final`, `final2`, `asdf`.
7. El mensaje describe **qué cambió el repo**, no qué hiciste vos esa tarde.

## Ejemplos

Bien:

```text
feat(issues): add language filter to search endpoint
fix(tracking): return existing issue instead of creating a duplicate
chore(db): add unique index on tracked issue identity
docs(commits): add commit convention cheatsheet
```

Mal:

```text
cambio de la puta pantalla de mierda version final definitva 2.0
Updated stuff
fix
WIP
feat: Added the new search thing for issues and also fixed the docker file and updated readme
```

## Breaking changes

Si el cambio rompe el contrato para quien consume la API:

```text
feat(api)!: rename /api/issues query param q to keyword

BREAKING CHANGE: clients sending ?q= must migrate to ?keyword=.
```

El `!` después del tipo o del alcance es el atajo. El footer `BREAKING CHANGE:` es obligatorio.

## Referencias a tickets

Si el commit pertenece a una tarjeta del tablero, agregá el footer:

```text
feat(issues): add pagination to search results

Refs: T-02
```

GitHub cierra issues con `Closes #N` / `Fixes #N`. Trello no se cierra desde el commit: usá `Refs:` como referencia manual.

## Cuándo commitear

- Cuando el cambio **funciona** (compila y el endpoint responde). No commitees roto en `main`.
- Antes de cambiar de tarea.
- Al cerrar cada bloque del checklist de una tarjeta, si el cambio tiene sentido por sí solo.

## Chuleta de una línea

```text
tipo(alcance): verbo en imperativo, minúscula, sin punto
```
