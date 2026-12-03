# Modelo Kanban

## Objetivo

El ejercicio representa el funcionamiento básico de una herramienta de gestión de tareas. Permite organizar trabajo mediante tableros, columnas y tarjetas.

## Relaciones principales

```mermaid
erDiagram
    USUARIO ||--o{ MIEMBRO_TABLERO : tiene
    TABLERO ||--o{ MIEMBRO_TABLERO : contiene
    TABLERO ||--o{ COLUMNA : contiene
    COLUMNA ||--o{ TARJETAS : contiene
    TABLERO ||--o{ ETIQUETA : define
    TARJETA }o--o{ ETIQUETA : utiliza
    USUARIO ||--o{ TARJETA : crea
    USUARIO }o--o{ TARJETA : asignado_a
    TARJETA ||--o{ COMENTARIO : contiene
    USUARIO ||--o{ COMENTARIO : escribe
```

## Explicación de las clases

### Usuario

Representa una persona que utiliza el sistema.

Sus datos principales son:

- Identificador único.
- Nombre de usuario único.
- Correo electrónico único.
- Nombre completo.
- Membresías en tableros.

El constructor disponible recibe el nombre de usuario, el correo y el nombre completo.

La clase mantiene una lista de objetos `MiembroTablero`. Cada objeto representa la participación de ese usuario en un tablero concreto.

### Tablero

Representa un proyecto o una organización visual del trabajo.

Contiene:

- Nombre.
- Descripción.
- Fecha de creación.
- Estado de archivado.
- Lista de columnas.
- Lista de etiquetas.
- Lista de miembros.

La clase proporciona métodos para:

- Añadir columnas.
- Añadir etiquetas.
- Añadir miembros.
- Invitar usuarios con un rol determinado.

El método `invitar` crea un `MiembroTablero` y establece simultáneamente las relaciones con el usuario y el tablero.

### MiembroTablero

Representa la relación entre un usuario y un tablero.

Contiene:

- Usuario.
- Tablero.
- Rol.
- Fecha de unión.

Esta relación utiliza una clave primaria compuesta formada por el identificador del usuario y el identificador del tablero.

Los roles posibles son:

- `PROPIETARIO`: administra el tablero.
- `EDITOR`: puede modificar tarjetas.
- `LECTOR`: solamente puede consultar el tablero.

### MiembroTableroId

Es la clase utilizada por JPA como clave compuesta de `MiembroTablero`.

Contiene:

- Identificador del usuario.
- Identificador del tablero.

Implementa `Serializable`, `equals` y `hashCode`, porque JPA necesita compararla y utilizarla correctamente como clave.

### Columna

Representa una etapa dentro del tablero, por ejemplo Por hacer, En curso o Hecho.

Contiene:

- Nombre.
- Límite WIP.
- Lista ordenada de tarjetas.

El límite WIP indica el número máximo de tarjetas permitido en la columna. Un valor `null` significa que no existe límite.

El método `agregarTarjeta` incorpora una tarjeta al final de la columna.

El método `moverTarjeta` realiza un movimiento controlado:

- Comprueba que la tarjeta pertenece a la columna de origen.
- Comprueba que la columna destino existe.
- Comprueba que la posición es válida.
- Comprueba el límite WIP.
- Elimina la tarjeta de la columna original.
- Añade la tarjeta a la posición indicada en la columna destino.

No utiliza `orphanRemoval`, por lo que mover una tarjeta no elimina la entidad.

### Tarjeta

Es la unidad principal de trabajo del modelo.

Contiene:

- Título.
- Descripción.
- Prioridad.
- Fecha de creación.
- Fecha de vencimiento.
- Lista de elementos checklist.
- Mapa de campos personalizados.
- Etiquetas.
- Usuario creador.
- Usuarios asignados.
- Comentarios.

Las prioridades disponibles son:

- `BAJA`
- `NORMAL`
- `ALTA`
- `URGENTE`

Una tarjeta puede tener un creador y varios usuarios asignados. Esas asociaciones utilizan distintos roles dentro de la misma relación entre tarjeta y usuario.

### Etiqueta

Permite clasificar las tarjetas.

Contiene:

- Nombre.
- Color hexadecimal.
- Tablero al que pertenece.

Una etiqueta pertenece a un único tablero, pero puede asignarse a varias tarjetas.

### Comentario

Representa una intervención realizada sobre una tarjeta.

Contiene:

- Texto.
- Fecha de creación.
- Tarjeta asociada.
- Usuario autor.

Una tarjeta puede tener varios comentarios. Los comentarios se ordenan por fecha.

### ItemChecklist

Representa una subtarea dentro de una tarjeta.

Contiene:

- Texto.
- Estado de completado.

Es una clase embebible. No tiene tabla propia; JPA almacena sus datos como una colección dentro de la tarjeta.

## Enumeraciones

### Prioridad

La enumeración `Prioridad` define el nivel de importancia de una tarjeta.

Sus valores son:

- `BAJA`
- `NORMAL`
- `ALTA`
- `URGENTE`

### RolTablero

La enumeración `RolTablero` define el nivel de permisos de un usuario dentro de un tablero.

Sus valores son:

- `PROPIETARIO`
- `EDITOR`
- `LECTOR`

## Funcionamiento de la aplicación

`KanbanDemo` abre `KanbanFrame`, la ventana de gestión del Kanban. `KanbanRepository` conecta con H2 mediante JDBC y crea el esquema la primera vez. La base local se guarda en `BD/kanban`; no se vacía al cerrar el programa.

### Creación de usuarios

Se crean dos usuarios:

- Ana García.
- Luis Pérez.

Ana actuará como propietaria del tablero. Luis actuará como editor.

### Creación del tablero

Se crea un tablero llamado `Proyecto DAM`.

Mediante `invitar`, se crean las relaciones entre el tablero y ambos usuarios:

- Ana tiene el rol `PROPIETARIO`.
- Luis tiene el rol `EDITOR`.

Internamente se crean dos objetos `MiembroTablero`. Cada uno se agrega tanto a la lista de miembros del tablero como a la lista de membresías del usuario.

### Creación de columnas

Se crean dos columnas:

- `Por hacer`, sin límite WIP.
- `En curso`, con límite WIP igual a 2.

Ambas columnas se agregan al tablero mediante `tablero.agregarColumna`.

El límite WIP se comprobará si se intenta superar el número máximo de tarjetas permitidas en `En curso`.

### Creación de la etiqueta

Se crea una etiqueta llamada `Frontend` con color azul.

Se agrega al tablero y después se añade a la tarjeta.

### Creación de la tarjeta

Se crea una tarjeta llamada `Crear la pantalla de inicio`.

Sus propiedades iniciales son:

- Descripción sobre el diseño e prueba de la interfaz.
- Prioridad `ALTA`.
- Ana como creadora.

Después se completa la tarjeta:

- Fecha de vencimiento dentro de siete días.
- Luis como usuario asignado.
- Etiqueta `Frontend`.
- Elementos de checklist: `Diseñar` y `Probar`.
- Campo personalizado `Cliente = ACME`.
- Comentario escrito por Luis.

### Incorporación y movimiento

Primero se agrega la tarjeta a la columna `Por hacer`.

Después se llama a:

```java
porHacer.moverTarjeta(tarjeta, enCurso, 0);
```

Este método:

1. Localiza la tarjeta dentro de `Por hacer`.
2. Comprueba que `En curso` puede recibirla.
3. La elimina de `Por hacer`.
4. La inserta en la posición cero de `En curso`.

### Operaciones disponibles

Desde la ventana se pueden crear, seleccionar, editar y eliminar tableros. Dentro de cada tablero se pueden crear, editar y eliminar columnas y tarjetas. Las tarjetas se mueven entre columnas; el repositorio rechaza el movimiento si se alcanzaría el límite WIP de destino. Las operaciones escriben directamente en la base de datos y la interfaz vuelve a consultar los datos después de cada cambio.

La primera inicialización crea usuarios de ejemplo, membresías, columnas, una tarjeta, una etiqueta y datos de checklist, campos personalizados y comentarios. Si se borran todos los tableros, no se vuelven a insertar automáticamente al reiniciar.

El proyecto conserva las entidades anotadas con JPA para practicar el modelo relacional, pero la interfaz CRUD utiliza JDBC directamente, siguiendo los ejemplos de acceso a H2 del repositorio de clase. No se usa un proveedor ORM como Hibernate.

## Ejecución esperada

El resultado incluye un tablero llamado `Proyecto DAM`, dos miembros y dos columnas.

La tarjeta se encuentra finalmente en la columna `En curso`.

La salida tendrá una estructura equivalente a:

```text
Tablero: Proyecto DAM
Miembros: 2
- Por hacer: 0 tarjeta(s)
- En curso: 1 tarjeta(s)
Tarjeta: Crear la pantalla de inicio
Prioridad: ALTA
Asignada a: 1 usuario(s)
Checklist: 2 elemento(s)
Comentarios: 1
Campos: {Cliente=ACME}
```

## Tipos de relación utilizados

### Uno a muchos

- Tablero a columnas.
- Columna a tarjetas.
- Tarjeta a comentarios.
- Usuario a comentarios.

### Muchos a muchos

- Tarjeta a etiqueta.
- Tarjeta a usuarios asignados.

### Uno a muchos con clave compuesta

- Usuario a miembros del tablero.
- Tablero a miembros del tablero.

### Colección de elementos

- Tarjeta a elementos `ItemChecklist`.
- Tarjeta a campos personalizados representados mediante `Map<String, String>`.

## Conceptos JPA practicados

- Entidades JPA.
- Claves generadas.
- Enumeraciones persistidas como texto.
- Relaciones uno a muchos.
- Relaciones muchos a muchos.
- Clave compuesta mediante `@IdClass`.
- Colección ordenada mediante `@OrderColumn`.
- Colección de objetos embebibles mediante `@ElementCollection`.
- Mapa persistente mediante `@MapKeyColumn`.
- Cascadas y eliminación huérfana.
- Relaciones con distintos papeles entre usuarios y tarjetas.

## Posibles ampliaciones

Para ampliar el ejercicio pueden añadirse:

- Una tercera columna llamada `Hecho`.
- Una segunda tarjeta.
- Una etiqueta de tipo `Bug`.
- Dos o más usuarios asignados a una tarjeta.
- Comentarios adicionales.
- Elementos completados y pendientes en el checklist.
- Campos personalizados como `Estimación` o `Cliente`.
- Prueba del límite WIP al superar el máximo de la columna.
- Intercambio de posiciones entre tarjetas.
- Cambio del rol de un miembro.
