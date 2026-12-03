# Bitácora de uso de IA

**Uso de la IA:** Darío Quintillán y Hugo Romay utilizamos GitHub Copilot para reformatear títulos, tablas y formatos de los textos escritos para esta bitácora y para ayudarnos a crear una pequeña documentación del ejercicio. No utilizamos la IA para resolver por nosotros el modelo ni para sustituir las pruebas y comprobaciones realizadas sobre el proyecto.

**Integrantes:** Darío Quintillán y Hugo Romay
**Opción del proyecto:** C
**Herramientas utilizadas:** GitHub Copilot

## Entrada 1

| | |
|---|---|
| **Fecha** | 27/11/2026 |
| **Herramienta** | GitHub Copilot |
| **Forma de uso** | Pareja de programación |
| **Para qué** | Crear una clase principal para probar el modelo Kanban |

**Qué nos respondió:**

Propuso una clase `KanbanDemo` con la creación de usuarios, miembros, tablero, columnas, etiquetas y tarjetas. También incluyó comentarios, checklist, campos personalizados y varios movimientos entre columnas.

**Qué hicimos con la respuesta:**

☑ La modificamos

Analizamos el modelo disponible y comprobamos que existían las clases necesarias. Al revisar el código principal, decidimos simplificarlo para que mostrase únicamente el funcionamiento básico y no incluyese demasiadas pruebas distintas.

**Cómo comprobamos que era correcto:**

- Revisamos los constructores y métodos de las clases del paquete `kanban`.
- Comprobamos que `KanbanDemo` utilizase únicamente métodos existentes.
- Ejecutamos el programa con VS Code.

**¿La IA se equivocó o utilizó información que no estaba disponible?**

☑ Sí

La propuesta inicial contenía más datos y operaciones de las necesarias para una demostración sencilla. No era incorrecta, pero resultaba demasiado extensa para explicar el funcionamiento básico del modelo.

**Código afectado:**

- `KanbanDemo.java`
- `Usuario.java`
- `Tablero.java`
- `Columna.java`
- `Tarjeta.java`

## Entrada 2

| | |
|---|---|
| **Fecha** | 27/11/2026 |
| **Herramienta** | GitHub Copilot |
| **Forma de uso** | Revisor |
| **Para qué** | Reducir el programa principal y conservar un ejemplo claro |

**Qué nos respondió:**

La clase quedó reducida a un tablero con dos usuarios, dos columnas, una etiqueta y una tarjeta. Se mantuvo el movimiento de la tarjeta entre columnas y se añadió un resumen básico por consola.

**Qué hicimos con la respuesta:**

☑ La modificamos

Aceptamos la estructura simplificada, pero eliminamos comentarios y textos de prueba que no eran necesarios en el código principal.

**Cómo comprobamos que era correcto:**

- Comprobamos el movimiento de la tarjeta desde «Por hacer» hasta «En curso».
- Verificamos que la salida mostrase las dos columnas y el número de tarjetas.
- Comprobamos que los datos de la tarjeta aparecieran en el resumen.

**¿La IA se equivocó o utilizó información que no estaba disponible?**

☑ Sí

La propuesta inicial seguía siendo demasiado larga para el objetivo del ejercicio. La simplificamos eliminando tarjetas, usuarios y pruebas adicionales que no contribuían a entender las relaciones principales.

**Código afectado:**

- `KanbanDemo.java`

## Entrada 3

| | |
|---|---|
| **Fecha** | 28/11/2026 |
| **Herramienta** | GitHub Copilot |
| **Forma de uso** | Documentación |
| **Para qué** | Explicar detalladamente el modelo sin añadir comentarios al código |

**Qué nos respondió:**

Se creó un documento Markdown con la explicación de las clases, sus relaciones, el funcionamiento del programa principal y los conceptos JPA utilizados.

**Qué hicimos con la respuesta:**

☑ La aceptamos parcialmente

Eliminamos los comentarios de `KanbanDemo.java`. Después revisamos el documento para asegurar nuestras explicaciones de que describía las clases y los métodos existentes en el proyecto.

**Cómo comprobamos que era correcto:**

- Contrastamos cada nombre de clase con su archivo Java correspondiente.
- Comprobamos que los métodos mencionados estuvieran implementados.
- Revisamos que las relaciones descritas coincidieran con las anotaciones JPA del modelo.

**¿La IA se equivocó o usó algo no permitido?**

☑ No

El documento no utilizó clases ni métodos que no existieran en el proyecto.

**Código afectado:**

- `KanbanDemo.java`
- `EXPLICACION_KANBAN.md`

## Entrada 4

| | |
|---|---|
| **Fecha** | 28/11/2026 |
| **Herramienta** | GitHub Copilot |
| **Forma de uso** | Depurador |
| **Para qué** | Resolver los errores de resolución de las clases JPA |

**Qué nos respondió:**

Indicó que el proyecto no resolvía las importaciones `jakarta.persistence` y explicó que faltaba la API JPA entre las dependencias disponibles.

**Qué hicimos con la respuesta:**

☑ La modificamos

Comprobamos primero los errores de VS Code y buscamos si existía algún JAR relacionado con JPA en el workspace. Como no había ninguno, añadimos la API de Jakarta Persistence al directorio `lib/jpa`.

**Cómo comprobamos que era correcto:**

- Volvimos a comprobar los errores del paquete `kanban`.
- Confirmamos que las importaciones `jakarta.persistence.*` ya se resolvían.
- Ejecutamos `KanbanDemo` con el depurador.
- La ejecución terminó con código de salida 0.

**¿La IA se equivocó o utilizó información que no estaba disponible?**

☑ Sí

No fue necesario cambiar las clases JPA; el problema procedía de la ausencia de la dependencia. Esta causa no quedó clara hasta comprobar las dependencias reales del proyecto.

**Código afectado:**

- Todas las clases del paquete `kanban` que utilizan anotaciones JPA.
- `lib/jpa/jakarta.persistence-api-3.2.0.jar`

## Entrada 5

| | |
|---|---|
| **Fecha** | 28/11/2026 |
| **Herramienta** | GitHub Copilot |
| **Forma de uso** | Probador |
| **Para qué** | Ejecutar el programa principal y comprobar su salida |

**Qué nos respondió:**

Intentó iniciar `ud3.modelos.kanban.KanbanDemo` mediante el depurador y comprobó primero las clases del proyecto. Después de configurar la dependencia JPA, el programa pudo ejecutarse correctamente.

**Qué hicimos con la respuesta:**

☑ La aceptamos parcialmente

Revisamos el resultado final y comprobamos el terminal antes de considerar terminada la prueba.

**Cómo comprobamos que era correcto:**

- Comprobamos que VS Code no mostrase errores en el paquete `kanban`.
- Ejecutamos `ud3.modelos.kanban.KanbanDemo`.
- Verificamos que el terminal terminase con código de salida 0.

**¿La IA se equivocó o usó algo no permitido?**

☑ No

La ejecución confirmó que el programa principal compilaba y funcionaba con los datos incluidos en el ejemplo.

**Código afectado:**

- `KanbanDemo.java`
- Configuración local de las dependencias Java

## Reflexión final

El uso de esta herramienta nos fue útil para organizar una demostración grande y para reducirla hasta un ejemplo sencillo. También nos sirvió para localizar que el problema de compilación estaba relacionado con una biblioteca JPA ausente y no con el contenido de las entidades.

La propuesta inicial menos útil fue la primera versión del programa, porque contenía más datos y pruebas de las necesarias para entender las relaciones. Comprender el modelo nos permitió decidir qué conservar y qué eliminar.

El error que más nos costó identificar fue la falta de `jakarta.persistence`. Las clases parecían correctas, pero VS Code no reconocía las anotaciones porque la dependencia no estaba disponible. Sospechamos del problema al observar errores repetidos en distintas entidades relacionadas con JPA.

Sin ayuda habríamos podido construir parte del modelo y el programa principal, pero habríamos tardado más en revisar los métodos disponibles y organizar la documentación.

Preferimos comprobar personalmente los movimientos de tarjetas, el límite WIP y la salida por consola. También revisamos los nombres de los métodos y las relaciones descritas en el Markdown.

Si repitiésemos el ejercicio, pediríamos primero un programa mínimo y comprobaríamos las dependencias antes de ampliar el ejemplo. También dejaríamos cada prueba en una entrada separada para explicar mejor qué decisión produjo cada cambio.

Antes de entregar comprobaremos que el modelo compile, ejecutaremos `KanbanDemo` y podremos explicar qué representa cada entidad y cómo se establece cada relación.
