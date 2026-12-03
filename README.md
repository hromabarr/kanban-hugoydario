 # Proyecto Kanban · DAM2-AD

 Ejercicio de la UD3 que modela un gestor colaborativo de tareas Kanban con Java y anotaciones Jakarta Persistence (JPA). La estructura sigue la del repositorio de clase: fuentes en `src`, dependencias en `lib` y clases compiladas en `bin`.

 ## Estructura

 ```text
 kanban/
├── lib/jpa/                         API Jakarta Persistence del modelo
├── lib/bd/                          Driver JDBC H2
 ├── src/
 │   └── ud3/modelos/
 │       ├── 12-kanban/               Documentación y diagrama del modelo
 │       │   ├── README.md
 │       │   ├── Bitacora_Kanban.md
 │       │   └── kanban.puml
 │       └── kanban/                  Código Java del paquete
 ├── .vscode/settings.json            Configuración Java de VS Code
 └── bin/                             Salida compilada (generada, no versionada)
 ```

 El directorio `12-kanban` identifica el ejercicio como en los materiales del profesor. Las clases Java están en el paquete `ud3.modelos.kanban`: Java no permite que un segmento de paquete empiece por un número ni que contenga un guion.

 ## Qué hace

 El modelo representa usuarios que pertenecen a tableros con distintos roles. Cada tablero contiene columnas ordenadas; las columnas contienen tarjetas que se pueden mover respetando un límite WIP opcional. Las tarjetas admiten prioridad, creador, usuarios asignados, etiquetas, comentarios, checklist y campos personalizados.

`KanbanDemo` abre una aplicación Swing conectada a H2. Permite crear, consultar, editar y eliminar tableros, columnas y tarjetas; también permite mover tarjetas entre columnas y respeta su límite WIP. Al iniciarse por primera vez, prepara un tablero de ejemplo.

La base de datos se guarda en `BD/kanban` y conserva los cambios al cerrar la aplicación. La capa JDBC crea las tablas relacionadas, las claves foráneas y las tablas para miembros, etiquetas, asignaciones, checklist, campos personalizados y comentarios. El ejercicio de modelo JPA se conserva en las entidades como parte de UD3; la aplicación operativa usa JDBC, siguiendo los ejemplos de conexión y CRUD del repositorio de clase.

 ## Ejecutar

Con la extensión Java de VS Code, abre `KanbanDemo.java` y usa **Run Java**. La configuración del workspace toma el código de `src`, los JAR de `lib` y genera la salida en `bin`.

 También se puede compilar y ejecutar desde PowerShell:

 ```powershell
$sources = Get-ChildItem src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -cp "lib/jpa/*;lib/bd/*" -d bin $sources
java -cp "bin;lib/jpa/*;lib/bd/*" ud3.modelos.kanban.KanbanDemo
 ```

 La explicación de entidades y relaciones está en [src/ud3/modelos/12-kanban/README.md](src/ud3/modelos/12-kanban/README.md); el diagrama está en [kanban.puml](src/ud3/modelos/12-kanban/kanban.puml).