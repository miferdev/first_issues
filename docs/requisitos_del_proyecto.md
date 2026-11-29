# Requisitos del Proyecto

## 1. Descripción General
Aplicación web *full stack* orientada a ayudar a desarrolladores principiantes a encontrar su primer *issue* en proyectos *open source* de GitHub (`good first issue`), comprender rápidamente el contexto del repositorio y las convenciones de contribución, y realizar un seguimiento sencillo de los *issues* en los que deciden trabajar.

---

## 2. Requisitos Funcionales

### RF-01: Gestión de Usuarios (Registro y Autenticación)
* El sistema debe permitir el registro de nuevos usuarios mediante correo electrónico/nombre de usuario y contraseña.
* El sistema debe permitir el inicio y cierre de sesión de forma segura.
* Solo los usuarios autenticados podrán registrar *issues* en seguimiento y recibir recordatorios al regresar.

### RF-02: Búsqueda y Filtrado de *Issues* (`good first issue`)
* El sistema debe consultar la API de GitHub para obtener *issues* abiertos etiquetados como `good first issue` (y variantes habituales si aplica).
* El usuario debe poder filtrar los resultados por:
  * **Lenguaje de programación** (ej. Java, TypeScript, Python, JavaScript, Go).
  * **Framework o tecnología** (ej. Spring Boot, Angular, React, Vue, Django).
  * **Palabra clave opcional** en título o descripción.
* El listado debe mostrar información clave y clara de cada *issue* (título, repositorio, lenguaje, etiquetas y enlace).

> **Nota de implementación:** la API de búsqueda de GitHub no expone el *framework* de un repositorio, solo su lenguaje principal. El filtro por framework se implementa como término de búsqueda libre sobre título y cuerpo del *issue* (ver [`docs/tickets.md`](tickets.md), T-02). Un filtro real basado en *topics* del repositorio queda como mejora opcional en T-12.

### RF-03: Vista de Contexto del *Issue*, `README` y Guía de Contribución
* Al seleccionar un *issue*, el sistema debe mostrar:
  * La **descripción completa o resumida del *issue***.
  * Una vista o extracto legible del archivo **`README`** del repositorio para entender qué hace el proyecto sin salir de la app.
  * Una **guía práctica de contribución**, que incluya:
    * Recomendaciones de nomenclatura de *commits* (por ejemplo, *Conventional Commits* o reglas detectadas en el repositorio como `CONTRIBUTING.md`).
    * Pasos básicos para crear rama, realizar cambios y abrir una *Pull Request* (PR) vinculando el *issue*.

### RF-04: Registro de Seguimiento al Ir a GitHub
* Cuando un usuario autenticado haga clic en el enlace para abrir el *issue* en GitHub, el sistema debe almacenar automáticamente ese *issue* asociado al usuario con estado **En progreso**.
* Se debe guardar la referencia necesaria del *issue* (ID/número en GitHub, repositorio, título, URL, estado interno y estado observado en GitHub).

> **Nota de implementación:** el registro se dispara desde un botón explícito (*"Asignar"*), no desde cualquier clic en el listado. El frontend envía solo `repoFullName` e `issueNumber`; el backend consulta GitHub y persiste los datos canónicos, para no confiar en datos enviados por el cliente (ver [`docs/tickets.md`](tickets.md), T-05).

### RF-05: Comprobación de Estado y Recordatorio al Volver
* Cuando el usuario vuelva a iniciar sesión o acceda a la aplicación, el sistema debe verificar el estado actual en GitHub de los *issues* que tiene **En progreso**.
* Si el *issue* sigue abierto en GitHub, la aplicación debe recordárselo y preguntarle si continúa trabajando en él o desea marcarlo como abandonado/resuelto.
* Si el *issue* aparece como cerrado en GitHub, la aplicación debe notificárselo y preguntarle si consiguió resolverlo para actualizar su estado.

---

## 3. Requisitos No Funcionales

### RNF-01: Arquitectura y Stack Tecnológico
* **Backend:** Java con **Spring Boot** (arquitectura RESTful por capas).
* **Base de datos:** **PostgreSQL** con gestión de esquemas mediante migraciones (Flyway o Liquibase).
* **Frontend:** **Angular** con interfaz limpia, responsiva y minimalista centrada en la usabilidad.

### RNF-02: Seguridad
* Las contraseñas deben almacenarse cifradas (BCrypt) en PostgreSQL.
* La comunicación entre frontend y backend debe proteger los endpoints privados mediante autenticación basada en tokens (JWT) o sesión segura.

> **Nota de implementación:** JWT enviado en el header `Authorization: Bearer`, no en cookie. La API es *stateless* y no usa cookies, por lo que CSRF no aplica y `csrf.disable()` es correcto (ver [`docs/tickets.md`](tickets.md), T-04).

### RNF-03: Integración y Resiliencia con GitHub API
* El backend actuará como intermediario frente a la API REST de GitHub.
* Debe manejar de forma controlada los límites de peticiones (*rate limits*), tiempos de espera y errores de red, devolviendo respuestas claras al frontend.
* Debe soportar la configuración de un *Personal Access Token* de GitHub mediante variables de entorno para ampliar el límite de consultas.

> **Nota de implementación:** el límite real de la API de búsqueda es de 30 peticiones por minuto por token, y el token es compartido por todos los usuarios de la instancia. Se mitiga con caché de 10 minutos por consulta, *debounce* de 400 ms en el buscador y re-chequeo de estado limitado a una vez cada 6 horas por issue. El PAT debe ser *fine-grained* y sin scopes (solo lectura de repositorios públicos).

### RNF-04: Mantenibilidad y Simplicidad
* El modelo de datos debe mantenerse ligero (enfocado exclusivamente en usuarios y seguimiento de *issues*, sin funcionalidades accesorias como favoritos o colecciones complejas).
* Separación clara entre entidades de persistencia y DTOs de exposición en la API.