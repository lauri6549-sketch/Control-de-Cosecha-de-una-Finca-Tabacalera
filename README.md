# Control de cosecha de una finca tabacalera

**Universidad de Pinar del Río "Hermanos Saíz Montes de Oca"**
Facultad de Ciencias Técnicas — Departamento de Informática
Proyecto integrador — Curso 2026-2027
Ejercicio 14 — **Equipo 5**

**Integrantes:**
- Lauren Rosa Barrios Bosque
- Liz Anel López Vives
- Osmany Manuel Ungo Seara
- Jorge Luis Hernández Avila
- José Javier Fernández Bravo

---

## Índice

1. [¿De qué trata el proyecto?](#1-de-qué-trata-el-proyecto)
2. [La problemática](#2-la-problemática)
3. [Las asignaturas que forman el proyecto](#3-las-asignaturas-que-forman-el-proyecto)
4. [Cómo lo resolvimos](#4-cómo-lo-resolvimos)
5. [Las reglas del sistema](#5-las-reglas-del-sistema)
6. [Lo que se puede hacer en el programa](#6-lo-que-se-puede-hacer-en-el-programa)
7. [Organización del proyecto](#7-organización-del-proyecto)
8. [Cómo ejecutar el programa](#8-cómo-ejecutar-el-programa)
9. [Pruebas](#9-pruebas)
10. [Documentación del análisis y diseño](#10-documentación-del-análisis-y-diseño)
11. [Declaración de uso de inteligencia artificial](#11-declaración-de-uso-de-inteligencia-artificial)

---

## 1. ¿De qué trata el proyecto?

Es una aplicación de escritorio, con ventanas, hecha en **Java** y con base de datos **PostgreSQL**. Sirve para llevar el control de la cosecha de tabaco en una finca de Vueltabajo, Pinar del Río.

**El objetivo** es que la finca deje de apuntar los cortes en papel y tenga un sistema que:

- Registre cada **corte** de tabaco: quién lo hizo, de qué lote, de qué piso de la planta, cuántas hojas y a qué casa de cura se llevaron.
- Compruebe que se cosecha **en el orden correcto** y que las casas de cura **no se llenen** más de la cuenta.
- Calcule **cuánto se le debe pagar** a cada recolector.
- Muestre **qué lotes rinden más**, para planificar la próxima campaña.

Con el programa se puede:

- Anotar los cortes del día, corregirlos, anularlos o deshacer el último cambio.
- Ver los totales de hojas por lote y por piso, y el pago de cada recolector.
- Cerrar la jornada, y así guardar todo de forma permanente en la base de datos.
- Administrar los lotes, las casas de cura, las campañas y los recolectores.
- Aprobar los pagos y consultar los rendimientos.

### Algunas palabras del tabaco que se usan en el proyecto

| Palabra | Qué significa |
|---|---|
| **Veguero** | El dueño de la producción. Es quien paga y decide. |
| **Capataz** | La persona que dirige el trabajo en el campo y anota los cortes. |
| **Recolector** | El trabajador que corta las hojas. |
| **Lote** | Una parcela de la finca donde se siembra tabaco. |
| **Piso foliar** | La altura de las hojas en la planta. Se cortan por pisos, de abajo hacia arriba. |
| **Corte** | Una recolección de un piso en un lote. |
| **Casa de cura** | El local donde las hojas se cuelgan a secar. Tiene una capacidad limitada. |
| **Cuje** | La vara donde se ensartan las hojas. Cada cuje lleva unas 100 hojas. |
| **Campaña** | El período de cosecha de un año, con un precio fijo por cuje. |

---

## 2. La problemática

En la finca el tabaco se cosecha **por pisos**, siempre en este orden:

**libra de pie → uno y medio → centro ligero → centro fino → centro gordo → corona**

El veguero necesita resolver tres cosas:

1. **Pagar a los recolectores** según los cujes que ensartan (cujes × precio por cuje de la campaña).
2. **Conocer el rendimiento de cada lote**, es decir, cuántas hojas produce en relación con su tamaño.
3. **No sobrepasar la capacidad** de las casas de cura.

El ejercicio pide automatizar esto aplicando lo aprendido en varias asignaturas:

| Lo que pide el ejercicio | Lo que hicimos en nuestro caso |
|---|---|
| Analizar y diseñar el sistema antes de programarlo | Casos de uso, diagramas y casos de prueba del caso de uso *Gestionar corte* |
| Una **lista enlazada** para los datos de la jornada en curso | Lista de los cortes del día |
| Una **cola** (el primero en llegar es el primero en salir) | Pagos pendientes de aprobación |
| Una **pila** (el último en entrar es el primero en salir) | Historial para deshacer cambios |
| **Recursividad** | Totales de hojas por lote y cujes de un recolector |
| Una **base de datos** que guarde todo de forma permanente | PostgreSQL con 7 tablas, restricciones y consultas |

---

## 3. Las asignaturas que forman el proyecto

Este proyecto reúne tres asignaturas. No son tres trabajos pegados: cada una resuelve una parte distinta del mismo problema, y si faltara cualquiera de ellas el sistema no funcionaría completo.

| Asignatura | Qué aporta al proyecto | Dónde está |
|---|---|---|
| **Ingeniería de Software II** | Define **qué** debe hacer el sistema y **cómo** se organiza: casos de uso, descripción de cada paso, diagramas de clases y de secuencia, y casos de prueba. | `documentacion/` y `test/` |
| **Estructura de Datos** | Maneja la información **mientras se trabaja** (la jornada en curso): lista enlazada, cola, pila y recursividad, programadas a mano. | `src/estructuras/` |
| **Base de Datos** | Guarda la información **de forma permanente** (el historial de campañas): modelo entidad-relación, tablas, restricciones, datos de prueba y consultas. | `sql/` y `src/datos/` |

Una forma sencilla de verlo: **Ingeniería de Software II es el plano**, **Estructura de Datos es la mesa de trabajo del día** y **Base de Datos es el archivo de la finca**.

### 3.1 Ingeniería de Software II: pensar antes de programar

**Qué pide la asignatura.** Analizar y diseñar el sistema con el proceso **RUP** y el lenguaje **UML**, antes de escribir el código, y después comprobar con pruebas que lo programado hace lo que se diseñó.

**Qué hicimos.**

- **Casos de uso del sistema completo.** Identificamos quién usa el programa (los actores **Capataz** y **Veguero**, que heredan de un actor general **Usuario**) y qué quiere lograr cada uno. En total son 13 casos de uso: 2 comunes (iniciar y cerrar sesión), 6 del capataz y 5 del veguero.
- **Una funcionalidad principal: *Gestionar corte*.** Es el corazón del sistema, porque ahí se aplican las reglas más importantes (orden de los pisos, capacidad de las casas) y se usan la lista y la pila. Incluye cuatro operaciones: **registrar, corregir, anular y deshacer**. Su descripción paso a paso, con el flujo normal y los flujos alternos, está en `CU Gestionar Corte.Descripcion Textual.docx`.
- **Diagrama de clases.** Muestra las clases que participan en *Gestionar corte*, organizadas en las cinco capas del programa. Cada clase lleva un **estereotipo** que dice su papel: `boundary` (lo que ve el usuario), `control` (la lógica) y `entity` (los datos del modelo y los DAO). Las estructuras propias van sin estereotipo. Se hizo a partir del código, así que el diseño y el programa coinciden.
- **Cinco diagramas de secuencia:** el curso normal y uno por cada operación. Muestran, mensaje a mensaje, cómo viaja una acción desde la pantalla hasta los datos y de vuelta. Cada validación se dibuja como un fragmento `break`: si la condición se cumple, se lanza un error con su mensaje y la operación se detiene. Así se ve claramente qué se comprueba y en qué orden.
- **Pruebas.** Diseñamos casos de **caja blanca** (mirando el código: un caso por cada camino posible de cinco métodos, 21 en total) y de **caja negra** (sin mirar el código: valores válidos, inválidos y en los límites para las cuatro operaciones, 20 en total), y los implementamos con **JUnit 5**.

**Por qué importa.** Sin este trabajo previo, las reglas habrían quedado repartidas y repetidas por las ventanas. Gracias al diseño, todas las validaciones están en un solo lugar (el servicio), cada clase tiene una sola responsabilidad y las pruebas confirman que el programa se comporta como se diseñó.

### 3.2 Estructura de Datos: la jornada en memoria

**Qué pide la asignatura.** Implementar a mano, con nodos, las estructuras de datos lineales (lista enlazada, cola y pila) y usar la recursividad, sin recurrir a las colecciones que ya trae Java.

**Qué hicimos.** Durante el día, los cortes **no se guardan directamente en la base de datos**: viven en la memoria del programa, en estructuras que programamos nosotros.

- La **lista enlazada** `ListaCortes` guarda los cortes del día en el orden en que se registran.
- La **pila** `PilaCambios` recuerda cada registro, corrección y anulación, para poder deshacer el último.
- La **cola** `ColaPagos` ordena los pagos pendientes para que el veguero los apruebe del más antiguo al más reciente.
- La **recursividad** calcula el total de hojas de un lote y los cujes de un recolector recorriendo la lista.

**Por qué en memoria.** Mientras la jornada está abierta, los cortes todavía no son definitivos: el capataz puede equivocarse, corregir o arrepentirse. Trabajar en memoria hace esos cambios inmediatos y seguros, y solo al **cerrar la jornada** lo que quedó en la lista pasa a la base de datos. En la sección [4.3](#43-las-estructuras-de-datos) hay un resumen de para qué sirve cada una.

### 3.3 Base de Datos: lo que debe durar

**Qué pide la asignatura.** Diseñar la base de datos (modelo entidad-relación, normalización y modelo físico), crearla con un script, cargar datos de prueba, escribir consultas y acceder a ella desde Java con **JDBC**.

**Qué hicimos.**

- **Modelo entidad-relación** con siete entidades: Lote, Casa de cura, Campaña, Recolector, Usuario, Corte y Pago. **Corte** es la entidad central: cada corte es de un lote, va a una casa de cura, pertenece a una campaña, lo hace un recolector y lo registra un usuario.
- **Normalización hasta la tercera forma normal (3FN)**, para que ningún dato se repita ni pueda quedar contradictorio.
- **Modelo físico para PostgreSQL**, hecho en Enterprise Architect, del que sale el script de creación con sus claves y **27 restricciones `CHECK`**.
- **Datos de prueba** que reproducen el ejemplo del enunciado y **10 consultas** para los reportes.
- **Acceso desde Java con JDBC**, con una clase DAO por tabla y una **transacción** al cerrar la jornada para que se guarde todo o nada.

**Por qué importa.** La base de datos guarda el historial de todas las campañas, que es lo que permite comparar rendimientos y pagar bien. Además es **la última barrera**: aunque el programa tuviera un error, la base no aceptaría datos incorrectos, porque sus restricciones repiten las reglas del negocio.

### Cómo se relacionan

```
 Ingeniería de Software II  ──►  diseña el sistema y comprueba que funciona
          │
          ├──►  Estructura de Datos   guarda lo del día  (memoria)
          │                                │
          │                         "Cerrar jornada"
          │                                ▼
          └──►  Base de Datos         guarda lo definitivo  (PostgreSQL)
```

El punto donde se encuentran las tres es el botón **Cerrar jornada y guardar**:

1. La lista enlazada se recorre para calcular los totales y los pagos del día (**Estructura de Datos**).
2. Los cortes pasan a PostgreSQL, todos juntos en una sola operación, y la lista se vacía (**Base de Datos**).
3. Los pagos aparecen en la cola del veguero para que los apruebe (**Estructura de Datos**).
4. Todo este recorrido está descrito en los diagramas y comprobado con las pruebas (**Ingeniería de Software II**).

---

## 4. Cómo lo resolvimos

### 4.1 Quién usa el sistema

El programa lo usan dos personas, y cada una ve solo las pestañas que le corresponden al iniciar sesión:

| Usuario | Contraseña | Qué puede hacer |
|---|---|---|
| `capataz` | `capataz123` | Anotar los cortes del día y administrar los recolectores |
| `veguero` | `veguero123` | Administrar lotes, casas de cura y campañas, consultar rendimientos y aprobar pagos |

Los recolectores no usan el programa: solo quedan registrados. Las contraseñas se guardan cifradas, nunca en texto plano.

### 4.2 Un día de trabajo

1. **Durante el día**, el capataz anota cada corte. El programa calcula los cujes, comprueba que se respete el orden de los pisos y que la casa de cura tenga espacio, y guarda el corte en una **lista** en memoria.
2. Si se equivoca, puede **corregir**, **anular** o **deshacer** el último cambio. Para deshacer, el programa recuerda los cambios en una **pila**.
3. En cualquier momento puede ver los totales de hojas por lote y por piso, y cuánto se le debe a cada recolector. Estos totales se calculan con **recursividad**, recorriendo la lista.
4. **Al terminar el día**, el capataz cierra la jornada: todos los cortes pasan juntos a la **base de datos** y se generan los pagos.
5. **Después**, el veguero aprueba los pagos en orden de llegada, gracias a una **cola**, y consulta qué lotes rinden más.

### 4.3 Las estructuras de datos

Las cuatro estructuras están programadas por el equipo con nodos, sin usar las colecciones que ya trae Java:

| Estructura | Para qué se usa | Por qué esa estructura |
|---|---|---|
| **Lista enlazada** | Los cortes del día | Los cortes llegan uno detrás de otro y a veces hay que quitar uno del medio |
| **Pila** | Deshacer el último cambio | Deshacer siempre actúa sobre lo más reciente |
| **Cola** | Los pagos pendientes | Se aprueban en orden de llegada, sin saltarse a nadie |
| **Recursividad** | Totales de un lote y de un recolector | Se suma un corte y se repite con el resto de la lista hasta que se acaba |

### 4.4 La base de datos

La información definitiva se guarda en **PostgreSQL**, en siete tablas: lotes, casas de cura, campañas, recolectores, cortes, pagos y usuarios. La base de datos también hace cumplir las reglas del negocio (orden de los pisos, capacidad de las casas, formato de los códigos, fechas válidas), así que no acepta datos incorrectos aunque el programa fallara. Los scripts para crearla, cargar los datos de prueba y hacer las consultas están en la carpeta `sql/`.

### 4.5 Un ejemplo completo

1. Entre como `capataz` y registre: lote **La Ceiba**, piso **centro ligero**, recolector **R-07**, **1250** hojas, **Casa de cura Dos**. El sistema calcula **13 cujes** y agrega el corte a la lista.
2. Intente registrar **corona** en La Ceiba. El sistema lo rechaza porque falta el **centro gordo**.
3. Pulse **Cerrar jornada y guardar**. El programa muestra los totales y los pagos, guarda los cortes en PostgreSQL y vuelve al inicio de sesión.
4. Entre como `veguero`, vaya a **Pagos** y pulse **Aprobar siguiente pago**. Siempre se aprueba el más antiguo.

---

## 5. Las reglas del sistema

- **Orden de los pisos:** no se puede registrar un piso si el anterior de ese lote no se ha cortado, ni hoy ni en la base de datos. Repetir el mismo piso sí se permite, porque un lote grande se cosecha en varias entregas.
- **Capacidad:** no se envían cujes a una casa de cura sin espacio. La capacidad de una casa se puede modificar (por ejemplo, si la casa se amplía), pero nunca por debajo de los cujes que se están curando.
- **Cujes:** se calculan como las hojas entre 100, redondeado hacia arriba. 1250 hojas son 13 cujes.
- **Campaña activa:** solo se registran cortes si la fecha de hoy cae dentro de una campaña. Las campañas no pueden solaparse y duran como máximo un año.
- **Anular y deshacer:** solo se anulan cortes del día en curso. **Deshacer** revierte el último registro, corrección o anulación.
- **No se borra el historial:** los lotes, casas, campañas y recolectores que ya tienen cortes registrados no se pueden eliminar.
- **Pagos:** uno por recolector y por día. Un pago ya aprobado no se modifica.
- **Recolectores:** el carné debe tener 11 dígitos con una fecha de nacimiento real, y una edad de 18 a 75 años. El teléfono, si se escribe, tiene 8 dígitos.
- **Formato de los códigos:** `L-01` para lotes, `CC-01` para casas de cura y `R-01` para recolectores.
- **El programa no se cierra por errores del usuario.** Toda entrada se valida antes de guardarla, y si algo está mal se muestra un mensaje claro y se puede corregir.

---

## 6. Lo que se puede hacer en el programa

### Capataz

| Pestaña | Qué hace |
|---|---|
| **Cortes del día** | Registrar, corregir, anular y deshacer cortes. Ver la lista dibujada y las barras por piso y por casa de cura. Ver el total de hojas por lote, el total por piso y el pago de cada recolector. **Cerrar jornada y guardar.** |
| **Recolectores** | Agregar, modificar y eliminar recolectores |

### Veguero

| Pestaña | Qué hace |
|---|---|
| **Lotes** | Administrar los lotes: nombre, área, variedad, fecha de trasplante y tipo de cultivo (sol o tapado) |
| **Casas de cura** | Registrar, modificar (nombre y capacidad), eliminar y **liberar cujes curados** para dejar espacio libre |
| **Campañas** | Crear campañas con sus fechas y su precio por cuje |
| **Rendimientos** | Ver cuántas hojas produjo cada lote, en total y por hectárea, en una campaña y comparando campañas |
| **Pagos** | Ver la cola de pagos pendientes y aprobar el siguiente |

En las pestañas de administración, **Registrar** y **Modificar** abren un formulario aparte. El código (la clave primaria) no se puede cambiar, y si se pulsa Guardar sin haber cambiado nada, el programa lo avisa.

---

## 7. Organización del proyecto

### Carpetas

```
FincaTabacalera/
├─ src/               código fuente
├─ test/              pruebas automáticas (JUnit 5)
├─ sql/               scripts de la base de datos
├─ config/bd.config   datos de conexión a PostgreSQL
├─ lib/               driver de PostgreSQL y JUnit
├─ documentacion/     caso de uso, casos de prueba, diagramas y capturas del programa
└─ .vscode/           configuración de VS Code
```

### Capas del código

El código está separado en **capas**. Cada capa solo conoce a la de abajo:

```
 interfaz     →  ventanas y paneles (lo que ve el usuario)
    │
 servicio     →  reglas del negocio y validaciones
    │      └──→  estructuras   (lista, cola y pila en memoria)
    │
 datos        →  acceso a PostgreSQL (un DAO por tabla)
    │
 modelo       →  las entidades del problema; las usan todas las capas
```

### Paquetes y clases

| Paquete | Para qué sirve | Clases principales |
|---|---|---|
| *(raíz)* | Arranque | `Main`: abre la ventana de inicio de sesión |
| `modelo` | Las entidades, sin SQL ni ventanas | `Corte`, `Lote`, `CasaCura`, `Campana`, `Recolector`, `Usuario`, `Pago`, `PisoFoliar`, `TipoCultivo`, `Rol`, `Cambio` |
| `estructuras` | Las estructuras de datos propias | `NodoCorte` y `ListaCortes`, `NodoPago` y `ColaPagos`, `NodoCambio` y `PilaCambios` |
| `datos` | Acceso a la base de datos | `ConexionBD`, `Consultas`, un DAO por tabla (`CorteDAO`, `LoteDAO`, `CasaCuraDAO`, `CampanaDAO`, `RecolectorDAO`, `PagoDAO`, `UsuarioDAO`) y `ReporteDAO` |
| `servicio` | La lógica del negocio | `CosechaService` (cortes del día), `GestionService` (sesión y administración), `Validador`, `Seguridad`, `ServicioException`, `SinCambiosException` |
| `interfaz` | Las ventanas | `VentanaLogin`, `VentanaPrincipal`, un panel por pestaña, `PanelLista`, `PanelCola` y `PanelBarras` (dibujan las estructuras), y `DialogoFormulario`, `Componentes` y `Tema` |

### Qué pasa cuando se registra un corte

```
PanelCortes            el capataz llena el formulario y pulsa "Registrar"
   ▼
CosechaService.registrarCorte
   1. Validador               ¿las hojas son válidas? ¿hay campaña activa?
   2. Corte                   cujes = 1250 / 100, hacia arriba = 13
   3. ListaCortes + CorteDAO  ¿ya se cortó el piso anterior de ese lote?
   4. CasaCuraDAO             ¿la casa tiene espacio para esos cujes?
   5. ListaCortes.agregar     nuevo nodo al final de la lista
      PilaCambios.apilar      queda guardado para poder deshacerlo
   ▼
La pantalla redibuja la lista y las barras de totales
```

Si alguna comprobación falla, el servicio avisa con un mensaje claro y la lista no cambia.

---

## 8. Cómo ejecutar el programa

### Qué se necesita

| Qué | Para qué |
|---|---|
| **JDK 17 o superior** | Compilar y ejecutar |
| **PostgreSQL 11 o superior** y pgAdmin | La base de datos |
| **VS Code** con *Extension Pack for Java* (opcional) | Editar y ejecutar |

El driver de PostgreSQL y JUnit ya vienen en la carpeta `lib/`.

### Paso 1: crear la base de datos

1. En pgAdmin, haga clic derecho en *Databases* → *Create* → *Database...* y llámela exactamente **`finca`**.
2. Abra el *Query Tool* de `finca` y ejecute, en este orden:
   1. `sql/01_crear_tablas_finca.sql`
   2. `sql/02_datos_prueba_finca.sql`

No vuelva a ejecutar el 01 después del 02, porque borra las tablas y se pierden los datos de prueba.

### Paso 2: configurar la conexión

Abra `config/bd.config` y cambie `CAMBIAR_AQUI` por la contraseña de su usuario de PostgreSQL:

```
url=jdbc:postgresql://localhost:5432/finca
usuario=postgres
clave=CAMBIAR_AQUI
```

Si su PostgreSQL usa otro puerto u otro usuario, cámbielos aquí. El puerto habitual es 5432. Antes de entregar o compartir el proyecto, vuelva a dejar `CAMBIAR_AQUI`.

### Paso 3: ejecutar

**Con VS Code:** abra la carpeta raíz `FincaTabacalera` (no la carpeta `src`), abra `src/Main.java` y pulse **Run**.

**Con la terminal,** desde la carpeta raíz:

```
javac -encoding UTF-8 -cp "lib/*" -d out src/*.java src/modelo/*.java src/estructuras/*.java src/datos/*.java src/servicio/*.java src/interfaz/*.java
java -cp "out;lib/postgresql-42.7.4.jar" Main
```

En Linux o macOS se cambia `;` por `:` en el classpath.

Entre con `capataz` / `capataz123` o con `veguero` / `veguero123`.

### Errores frecuentes

| Mensaje | Causa |
|---|---|
| No se encontró el archivo de configuración | El programa se ejecutó desde otra carpeta. Debe ejecutarse desde la raíz del proyecto, porque la ruta `config/bd.config` es relativa. |
| No suitable driver | El `.jar` de `lib/` no está en el classpath |
| password authentication failed | La clave de `bd.config` no coincide con la de PostgreSQL |
| database "finca" does not exist | La base no se creó con ese nombre exacto |
| Connection refused | PostgreSQL no está iniciado, o el puerto es otro |
| relation "lote" does not exist | Falta ejecutar el script 01 en la base `finca` |

---

## 9. Pruebas

Las pruebas están en la carpeta `test/` y usan **JUnit 5**.

**Con VS Code:** pestaña *Testing* → *Run Tests*. **Con la terminal,** desde la carpeta raíz:

```
javac -encoding UTF-8 -cp "lib/*" -d out src/*.java src/modelo/*.java src/estructuras/*.java src/datos/*.java src/servicio/*.java src/interfaz/*.java test/estructuras/*.java test/modelo/*.java test/servicio/*.java
java -jar lib/junit-platform-console-standalone-1.10.3.jar execute -cp "out;lib/postgresql-42.7.4.jar" --scan-classpath
```

| Tipo de prueba | Qué comprueba | Clases | ¿Necesita la BD? |
|---|---|---|:---:|
| **Unitarias de las estructuras** | Lista, cola y pila vacías, con un elemento y con varios, y la recursividad | `ListaCortesTest`, `ColaPagosTest`, `PilaCambiosTest` | No |
| **Unitarias del modelo y las validaciones** | El cálculo de cujes y cada regla de validación | `CorteTest`, `ValidadorTest` | No |
| **Caja blanca** | Cada camino posible dentro de los métodos del caso de uso *Gestionar corte* | `BuscarCajaBlancaTest`, `EliminarCajaBlancaTest`, `DesapilarCajaBlancaTest`, `HojasCajaBlancaTest`, `DeshacerCajaBlancaTest` | No |
| **Caja negra** | Registrar, corregir, anular y deshacer, con valores válidos, inválidos y en los límites | `CasosPruebaRegistrarCorteTest`, `CasosPruebaCorregirCorteTest`, `CasosPruebaAnularCorteTest`, `CasosPruebaDeshacerCambioTest` | Solo algunos |
| **De integración** | El día completo contra PostgreSQL, y la administración de lotes, casas, campañas y recolectores | `FlujoCosechaBDTest`, `GestionBDTest` | Sí |

Las pruebas que necesitan la base de datos **se omiten sin fallar** si no hay conexión, por ejemplo con `clave=CAMBIAR_AQUI`. Usan códigos reservados (`L-99x`, `CC-99x`, `R-99x` y las campañas 2098 y 2099) y los borran al terminar, así que no tocan los datos de prueba.

**Caja blanca y caja negra, en pocas palabras:** en la de **caja blanca** se mira el código por dentro y se prueba cada camino. En la de **caja negra** no importa cómo está hecho el código, solo se prueba que, dados unos datos, el resultado sea el esperado.

---

## 10. Documentación del análisis y diseño

En la carpeta `documentacion/`:

| Archivo | Contenido |
|---|---|
| `CU Gestionar Corte.Descripcion Textual.docx` | Descripción paso a paso del caso de uso *Gestionar corte* |
| `Casos de prueba Gestionar Corte.docx` | Casos de prueba de caja blanca y de caja negra |
| `diagramas/Diagramas(Sist_Control_Cosecha_Finca_Tabacalera).eapx` | Modelo de Enterprise Architect con todos los diagramas (se abre con Enterprise Architect) |
| `diagramas/capturas/` | Las 9 imágenes de esos diagramas |
| `capturas/` | Capturas de pantalla del programa en funcionamiento (`pantalla1.png` a `pantalla7.png`) |

### Diagramas (carpeta `documentacion/diagramas/capturas/`)

| Imagen | Diagrama |
|---|---|
| `diagrama_01_casos_de_uso.png` | Casos de uso del sistema: actores `Capataz`, `Veguero` y `Usuario` |
| `diagrama_02_entidad_relacion.png` | Modelo entidad-relación |
| `diagrama_03_modelo_fisico_postgresql.png` | Modelo de datos físico para PostgreSQL, del que sale el script de creación |
| `diagrama_04_clases_gestionar_corte.png` | Diagrama de clases del caso de uso *Gestionar corte*, por capas |
| `diagrama_05_secuencia_curso_normal.png` | Secuencia del curso normal: abrir la pestaña y elegir una acción |
| `diagrama_06_secuencia_registrar_corte.png` | Secuencia de *Registrar corte*, con sus validaciones y mensajes de error |
| `diagrama_07_secuencia_corregir_corte.png` | Secuencia de *Corregir corte* |
| `diagrama_08_secuencia_anular_corte.png` | Secuencia de *Anular corte* |
| `diagrama_09_secuencia_deshacer_ultimo_cambio.png` | Secuencia de *Deshacer último cambio* |

---

## 11. Declaración de uso de inteligencia artificial

En este proyecto se utilizó Inteligencia Artificial (Claude, de Anthropic) como herramienta de apoyo en las siguientes partes:

- **Revisión del código y corrección de errores**: se utilizó la IA para comprobar que el código compilara y para buscar situaciones en las que el programa pudiera fallar. 

- **Diseño de la presentación**: se utilizó la IA para apoyar en la organización del contenido de la presentación oral y en la estructura de las diapositivas.

