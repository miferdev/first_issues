# Listado de Funcionalidades

## 1. Módulo de Autenticación y Usuario
* **Registro de cuenta:** Formulario y endpoint para crear usuario con validación de campos y contraseña segura.
* **Inicio de sesión:** Autenticación de usuario y generación de sesión/token para operar en la plataforma.
* **Perfil básico:** Identificación del usuario activo para asociar su historial de *issues* en curso.

## 2. Módulo de Exploración de *Issues*
* **Buscador de `good first issue`:** Consulta en tiempo real a GitHub filtrando por *issues* abiertos con etiqueta de iniciación.
* **Filtro por lenguaje de programación:** Selector para acotar resultados según el lenguaje principal del repositorio.
* **Filtro por framework:** Selector o filtro combinado para encontrar proyectos que utilicen frameworks específicos (Spring, Angular, React, etc.).
* **Paginación básica:** Navegación sencilla entre páginas de resultados.

## 3. Módulo de Contexto y Ayuda al Novato
* **Detalle del *issue*:** Visualización clara del enunciado del problema, autor, fecha y etiquetas.
* **Visor del `README` del proyecto:** Carga y renderizado limpio del `README` del repositorio para que el usuario entienda el contexto del proyecto antes de saltar a GitHub.
* **Guía de *commits* y Pull Requests:**
  * Detección básica de guías de contribución del repositorio (`CONTRIBUTING.md` si existe).
  * Chuleta o guía integrada con buenas prácticas: cómo nombrar ramas, convenciones de *commits* (`feat:`, `fix:`, `docs:`) y estructura recomendada de una PR (`Closes #numero`).

## 4. Módulo de Seguimiento y Recordatorios
* **Activación automática al visitar GitHub:** Al pulsar "Ir al issue en GitHub", se guarda el *issue* en estado `IN_PROGRESS` para ese usuario.
* **Sincronización con GitHub al regresar:** Consulta automática del estado (`open` / `closed`) de los *issues* activos del usuario cuando vuelve a entrar en la app.
* **Banner / Panel de recordatorio:**
  * Si sigue abierto: *"Tienes este issue en progreso. ¿Sigues trabajando en él?"* (opciones: *Sigo en ello*, *Ya lo resolví*, *Lo dejo por ahora*).
  * Si ya está cerrado en GitHub: *"Este issue ya figura como cerrado en GitHub. ¿Conseguiste resolverlo?"* (opciones: *¡Sí, lo resolví!*, *No, se cerró por otro motivo*).