# Gestor de Tareas

Aplicación de consola para gestionar listas de tareas. Se ha evolucionado el código original
eliminando la *obsesión por los tipos primitivos* y añadiendo: plazos, tareas del día,
IDs personalizados, borrado y vistas.

## Cómo usarlo

- **Eclipse:** `File > Import > Maven > Existing Maven Projects`. Para ejecutar: clase `infrastructure.TaskList` (`Run As > Java Application`). Para los tests: clic derecho en `src/test/java` > `Run As > JUnit Test`.
- **Maven:** `mvn test` (tests) o `./run` (ejecutar).

| Comando | Qué hace |
| --- | --- |
| `add project <proyecto>` | Crea un proyecto |
| `add task <proyecto> <descripción>` | Crea una tarea con ID automático (1, 2, 3...) |
| `add task <proyecto> #<ID> <descripción>` | Crea una tarea con un ID elegido (solo letras y números) |
| `check <ID>` / `uncheck <ID>` | Marca / desmarca una tarea como hecha |
| `deadline <ID> <fecha>` | Asigna la fecha límite (formato `yyyy-MM-dd`) |
| `today` | Muestra las tareas pendientes con fecha límite de hoy |
| `delete <ID>` | Elimina la tarea |
| `view by project` / `view by date` / `view by deadline` | Lista las tareas agrupadas por proyecto / fecha de creación / fecha límite |
| `help`, `quit` | Ayuda y salir |

## Modelado del dominio

El código está dividido en dos paquetes:

| Paquete | Clase | Papel |
| --- | --- | --- |
| `domain` | `TaskId` | Objeto de valor. Valida el formato del ID (solo letras y números, sin espacios). |
| `domain` | `ProjectName` | Objeto de valor. Nombre de proyecto. |
| `domain` | `Description` | Objeto de valor. Descripción de tarea. |
| `domain` | `Day` | Objeto de valor. Un día; sabe interpretar `yyyy-MM-dd`, ordenarse y representar "sin fecha" (`Day.NONE`). |
| `domain` | `Task` | Entidad. Sabe marcarse como hecha, guardar su plazo y decidir si es "de hoy". |
| `domain` | `TaskManager` | Agregado. Guarda proyectos y tareas, aplica las reglas (proyecto existente, ID no repetido...). |
| `domain` | `Output` | Interfaz (puerto de salida) que define lo que el dominio necesita mostrar. |
| `domain` | `View`, `ProjectView`, `DayView` | Las formas de ver las tareas. |
| `infrastructure` | `TaskList` | Consola: lee comandos, crea los objetos del dominio y escribe por pantalla. |

## Aislamiento de la infraestructura

- Solo `TaskList` (paquete `infrastructure`) usa `String`, `BufferedReader`, `PrintWriter`... Convierte el texto del usuario en objetos del dominio (`new TaskId(texto)`, `new Day(texto)`...) antes de llamar al dominio.
- El dominio no conoce la consola: cuando tiene que mostrar algo, llama a la interfaz `Output`, que `TaskList` implementa. Cambiar la consola por otra salida no obliga a tocar el dominio (inversión de dependencias).
- `Output` solo recibe objetos del dominio (`TaskId`, `Description`, `Day`...), nunca `String` ni `boolean`. Por eso tiene métodos distintos para tarea `pending` y `done`, en vez de un parámetro booleano.
- Los errores de negocio (proyecto o tarea inexistente, ID o fecha inválidos, ID repetido) son excepciones estándar de Java con un mensaje; `TaskList` las captura y muestra el mensaje.

## Decisiones de diseño

- **Frontera de primitivos:** en el dominio ningún método público recibe ni devuelve tipos primitivos ni colecciones. Los `String`, `boolean`, `long` y los `Map`/`Set`/`List` solo aparecen en constructores, variables locales y campos privados. Las únicas excepciones son los métodos que Java obliga a tener: `equals`, `hashCode`, `compareTo` y `toString`. `toString` es la única puerta de salida de los objetos de valor hacia texto, y solo la usa la infraestructura.
- **Atracción de comportamiento:** la validación del ID está en `TaskId`, el formato y el orden de fechas en `Day`, y saber si una tarea es de hoy en `Task` (`deadline.equals(Day.today())`).
- **Sin DTO:** no hace falta ningún registro de datos, porque `Output` recibe los propios objetos de valor.
- **CQS:** los comandos (`addTask`, `check`, `setDeadline`, `delete`...) no devuelven nada. Las consultas (`view`, `today`) tampoco devuelven nada: escriben en `Output`, sin modificar el estado del dominio.
- **Abierto/Cerrado:** para añadir una vista nueva (por ejemplo, por estado) se crea una clase que implemente `View` y se añade un `case` en `TaskList.view`; `TaskManager` no cambia. `DayView` sirve para cualquier fecha de la tarea, porque recibe una función que dice cuál usar.
- **Responsabilidad única:** cada clase hace una cosa: validar un ID, representar un día, agrupar tareas, hablar con la consola...

## Decisiones donde el enunciado no concreta

- Sintaxis del ID personalizado: `add task <proyecto> #<ID> <descripción>`. El `#` no es válido en un ID, así que nunca se confunde con la descripción, y `add task <proyecto> <descripción>` sigue funcionando como antes.
- Los IDs automáticos saltan los que ya estén usados, y un ID no se puede repetir (así `check` y `delete` siempre identifican una sola tarea).
- Formato de fecha: `yyyy-MM-dd` (ISO).
- `view by date` y `view by deadline` agrupan las tareas bajo una cabecera con la fecha (de más antigua a más reciente), con el mismo estilo que `view by project`. Las tareas sin fecha límite salen al final bajo `No deadline`.
- `view by project` conserva el comportamiento del antiguo `show`, que deja de existir como comando.

## Pruebas

- `ApplicationTest`: pruebas de sistema (comandos de entrada y salida por pantalla). Se escribieron primero, sobre el código original, para blindar su comportamiento.
- `TaskIdTest`, `DayTest`, `TaskManagerTest`: pruebas unitarias rápidas del dominio, sin consola (usan un `Output` de prueba, `RecordingOutput`).
- Cada funcionalidad nueva se hizo con el ciclo pruebas (en rojo) → implementación → pruebas en verde.

## Historial

Los commits siguen el ciclo del enunciado: tests de sistema → refactor del dominio → `deadline` → `today` → IDs personalizados → `delete` → refactor de vistas → `view by project` → `view by date` → `view by deadline`.
