Universidad Peruana Unión

# Sílabo: Programación Orientada a Objetos

## I. Información General de Asignatura

| N. | Campo | Información | N. | Campo | Información |
|---|---|---|---|---|---|
| 01 | Facultad/EGP | Facultad de Ingeniería y Arquitectura | 09 | Año de plan de estudio | 2027-1 |
|  |  |  | 10 | Ciclo de estudio | 2 |
| 02 | Programa de estudio | EP Ingeniería de Sistemas | 11 | Código de asignatura |  |
| 03 | Tipo de estudio | Especialidad | 12 | Número de créditos | 5 |
| 04 | Nombre de asignatura | Programación Orientada a Objetos | 13 | Nota mínima probatoria | 13 |
| 05 | Duración | 15/03/2027 al 03/07/2027 | 14 | Año y semestre académico | 2027-1 |
| 06 | Horas de la asignatura | H. Te. Pract 3 H. Prc. Pres 4 H. Te. On. Sin H. Te. On. Asin H. Pr. On. Sin H. Pr. On. Asin |  |  |  |
| 07 | Docente | Mamani Pari David |  |  |  |
| 08 | Pre-requisito | Fundamentos de Programación |  |  |  |

## II. Sumilla

La asignatura de Programación Orientada a Objetos es de carácter teórico/práctico, aporta al perfil de egreso en la competencia pensamiento de orden superior de nivel 1 y de la competencia específica ciencias de ingeniería de nivel 1, investigación formativa de nivel 1 y gestión y desarrollo de software de nivel 1, cuyo propósito es que el estudiante desarrolle soluciones de escritorio utilizando el paradigma de Programación Orientada a Objetos en base a requerimientos. Los temas por tratar son: Fundamentos de la Programación Orientada a Objetos (POO), Conexión a Base de Datos y Desarrollo de un Proyecto Integrador.

## III. Competencia del perfil de egreso en relación a la asignatura

| Tipo | Competencia | Nivel / dimensiones |
|---|---|---|
| Específica | Desarrolla aplicaciones de tipo escritorio utilizando el paradigma de la programación orientada a objetos para la búsqueda de soluciones innovadoras y eficientes, desenvolviéndose con creatividad y actitud proactiva. | 1.1 Programación |
| General | CARÁCTER Y APRENDIZAJE AUTÓNOMO Cultiva un carácter íntegro y autónomo, guiado por principios bíblicos y adventistas, integrando un enfoque espiritual con la proactividad en el aprendizaje y el desarrollo personal. | 1.1 Firmeza de Propósito. Ejecución. Dominio Propio. Mantener el Esfuerzo |

## IV. Resultado de aprendizaje de la asignatura

| Resultado de aprendizaje | Producto académico |
|---|---|
| Al finalizar el curso, el estudiante diseña, implementa y sustenta una aplicación de escritorio basada en objetos. La solución integra modelado del dominio, encapsulamiento, herencia, polimorfismo, colecciones, persistencia, componentes de acceso a datos, interfaz gráfica, control de acceso, sesión, consultas y organización modular del código. | **Aplicación de escritorio funcional con arquitectura en capas, persistencia de datos y gestión de un proceso de negocio.** <br>Aplicación de escritorio orientada a un proceso de negocio, que aplica el paradigma de programación orientada a objetos; con modelo de dominio, objetos principales y relaciones, flujo cabecera-detalle, arquitectura por capas, persistencia, interfaz gráfica, control de acceso, sesión, consultas; manual de usuario y sustentación técnica. |

## V. Unidades de aprendizaje

## Unidad 1: Fundamentos de la Programación Orientada a Objetos

| Resultado de aprendizaje | Producto |
|---|---|
| Al finalizar la unidad, el estudiante modela e implementa una aplicación de consola basada en objetos, aplicando clases, objetos, encapsulamiento, relaciones entre entidades, herencia o interfaces cuando correspondan, polimorfismo, colecciones y gestión de datos en memoria. | Nombre: Aplicación de consola orientada a objetos con gestión de datos en memoria. |

**Criterios de evaluación del producto**

1. Modela las entidades del dominio mediante clases con atributos, constructores y métodos coherentes con sus responsabilidades.
2. Aplica el encapsulamiento y una separación clara de responsabilidades entre las clases que componen la solución.
3. Representa las relaciones entre entidades (asociación, agregación o composición) y emplea herencia, interfaces o polimorfismo cuando el diseño del dominio lo justifica.
4. Implementa las operaciones principales de gestión de datos en memoria (registro, consulta, actualización y eliminación) usando estructuras de datos dinámicas y validaciones de entrada.
5. Ejecuta y demuestra el funcionamiento de la aplicación desde la consola, y presenta evidencias verificables del producto.

**Descripción del producto.** Aplicación de consola funcional, desarrollada bajo el paradigma de programación orientada a objetos, que modela las entidades de un dominio definido y sus relaciones. La solución distribuye las responsabilidades entre clases cohesionadas, gestiona la información en memoria mediante colecciones dinámicas y ofrece un flujo de interacción por consola que permite ejecutar las operaciones principales del dominio con validación de datos.

### Sesiones de aprendizaje

| N° | Fecha | Contenido | HT | HP | Actividad práctica | Actividad autónoma |
|---|---|---|---|---|---|---|
| 1 | 15/03/2027 - 20/03/2027 | **Entorno de desarrollo Java y repaso de fundamentos:** Paradigmas de programación; ecosistema Java (JDK 21 LTS, JVM, bytecode), IDE, Maven y Git/GitHub; estructuras de control, métodos y varargs; arreglos, matrices y colecciones dinámicas; limitaciones de manejar datos en listas paralelas; depuración con el IDE; convenciones de código Java y documentación con Javadoc. | 3 | 4 | Configurar el JDK, el IDE, Maven y el repositorio en GitHub con ramas y pull requests; desarrollar programas de consola con menú, métodos, arreglos, matrices y colecciones dinámicas, usando el depurador del IDE. | Verificar el entorno de desarrollo, completar ejercicios de consola con menú y colecciones, publicar el código en GitHub y explicar por qué las listas paralelas motivan el uso de objetos. |
| 2 | 22/03/2027 - 27/03/2027 | **Clases, objetos y encapsulamiento:** Clase y objeto, atributos, métodos, estado y comportamiento; abstracción; constructores y sobrecarga; this y miembros static; referencias y memoria (stack y heap), recolector de basura y null; String; modificadores de acceso; métodos de consulta y modificación; invariantes, precondiciones y postcondiciones (diseño por contrato) e inmutabilidad; comunicación entre objetos. | 3 | 4 | Crear las primeras clases del dominio del proyecto con atributos privados, constructores y validaciones de invariantes; instanciarlas y verificar su comunicación desde un programa principal. | Crear clases propias del dominio que colaboren entre sí, proteger su estado mediante encapsulamiento y explicar el comportamiento de las referencias en memoria. Profundización (opcional, no evaluable): autoboxing y clases envoltorio (Integer, Double), comparación con == vs. equals en wrappers; experimentar con clases internas y anónimas. |
| 3 | 29/03/2027 - 03/04/2027 | **Modelado del dominio y relaciones entre objetos:** Análisis orientado a objetos con tarjetas CRC; responsabilidades, cohesión y acoplamiento; diagrama de clases UML; asociación, agregación, composición y dependencia; colecciones dentro del modelo; enumeraciones (enum) con atributos y métodos; records; identidad e igualdad de objetos (equals y hashCode) y representación textual (toString); Lombok para reducir código repetitivo. | 3 | 4 | Identificar las entidades del dominio con tarjetas CRC, elaborar el diagrama de clases UML e implementar las relaciones entre entidades, los enum y los record del proyecto. | Ampliar el modelo del dominio, mantener el diagrama UML coherente con el código, comparar equals, hashCode y toString escritos a mano con los generados por Lombok y justificar el tipo de relación implementada. |
| 4 | 05/04/2027 - 10/04/2027 | **Herencia, interfaces y polimorfismo:** Generalización y especialización; extends, super, sobrescritura (@Override); clases abstractas; interfaces con métodos default y static (realización); polimorfismo y enlace dinámico; principio de sustitución de Liskov; composición frente a herencia. | 3 | 4 | Identificar relaciones es-un del dominio, implementar una jerarquía con clase abstracta, definir contratos mediante interfaces y una jerarquía sellada, y probar el comportamiento polimórfico. | Aplicar herencia o interfaces donde el dominio lo justifique, refactorizar a composición un caso de herencia inadecuada y explicar la decisión técnica aplicada. Profundización (opcional, no evaluable): experimentar con clases selladas (sealed) y pattern matching con switch e instanceof; implementar clases internas y anónimas en un caso del proyecto. |
| 5 | 12/04/2027 - 17/04/2027 | **Genéricos, colecciones, excepciones y CRUD en memoria:** Genéricos, tipos acotados y comodines; Collections Framework (List, Set, Map); Comparable y Comparator; introducción a expresiones lambda y referencias a métodos; excepciones checked y unchecked, excepciones personalizadas y try-with-resources; repositorio genérico en memoria; registro, listado, búsqueda, actualización y eliminación; principio de responsabilidad única. | 3 | 4 | Definir el contrato genérico de gestión de datos, implementarlo en memoria con colecciones, conectar el menú de consola e incorporar validaciones con excepciones de dominio. | Completar el CRUD en memoria de una entidad del dominio, ordenar y buscar con Comparator y lambdas, fortalecer las validaciones y registrar evidencias de ejecución del flujo. |
| 6 | 19/04/2027 - 24/04/2027 | **Integración de los fundamentos de la POO:** Clases y objetos, encapsulamiento, enum y record, relaciones entre objetos, diagrama UML, herencia, interfaces, polimorfismo, colecciones genéricas, excepciones y CRUD en memoria. | 3 | 4 | Evaluación de la Unidad I: / 1. Resolver el examen teórico-práctico de los temas de la Unidad I. / 2. Presentar y sustentar la Aplicación de consola orientada a objetos con gestión de datos en memoria. | Reflexionar sobre los logros y dificultades identificados en la evaluación y sustentación. |

## Unidad 2: Aplicaciones de escritorio con interfaz gráfica y persistencia de datos

| Resultado de aprendizaje | Producto |
|---|---|
| Al finalizar la unidad, el estudiante construye una aplicación de escritorio organizada por capas, integrando interfaz gráfica, acceso a datos, primer listado persistente, CRUD, objetos relacionados y gestión de un flujo de negocio mediante cabecera y detalle. | Nombre: Aplicación de escritorio por capas con interfaz gráfica y persistencia de datos. |

**Criterios de evaluación del producto**

1. Diseña e implementa una arquitectura por capas separando vista, controlador, servicio, entidades y acceso a datos.
2. Demuestra el flujo completo de persistencia mediante un primer listado presentado en la interfaz gráfica.
3. Implementa un CRUD persistente con formularios, tablas, eventos, validaciones y manejo de errores.
4. Gestiona objetos relacionados y sus reglas de asociación.
5. Desarrolla un flujo de negocio mediante cabecera y detalle, incorporando cálculos, validaciones, actualización de estado y consistencia.

**Descripción del producto.** Aplicación de escritorio funcional que integra interfaz gráfica, arquitectura por capas, primer listado persistente, CRUD, objetos relacionados y un flujo de negocio mediante cabecera y detalle.

### Sesiones de aprendizaje

| N° | Fecha | Contenido | HT | HP | Actividad práctica | Actividad autónoma |
|---|---|---|---|---|---|---|
| 1 | 26/04/2027 - 01/05/2027 | **Interfaz gráfica con JavaFX y patrón MVC:** Proyecto JavaFX con Maven y sistema de módulos de Java (module-info); arquitectura de JavaFX (Application, Stage, Scene); layouts y controles; FXML y Scene Builder; patrón MVC y controladores; eventos con clases anónimas y su reemplazo por expresiones lambda; ObservableList y TableView; estilos con CSS; gestión en memoria de una entidad reutilizando el repositorio de la Unidad I. | 3 | 4 | Crear el proyecto JavaFX con Maven y construir la vista FXML, el controlador, el formulario, los eventos y la tabla para gestionar en memoria una entidad del dominio. | Diseñar una vista con identificadores de controles, conectar los botones al controlador, convertir manejadores de eventos con clases anónimas en expresiones lambda, aplicar una hoja de estilos y explicar la responsabilidad de la vista y del controlador. |
| 2 | 03/05/2027 - 08/05/2027 | **Arquitectura por capas, inyección de dependencias y componentes reutilizables:** Organización en capas (vista, controlador, servicio, repositorio y entidad); principios abierto/cerrado e inversión de dependencias (SOLID); refactorización y malos olores del código; inyección de dependencias manual por constructor y contenedor de objetos (patrones Singleton y Factory Method con setControllerFactory); interfaces funcionales (Consumer, Function) en componentes genéricos; menú principal y navegación entre vistas. | 3 | 4 | Separar el proyecto en capas con servicios e interfaces, registrar los objetos en un contenedor de dependencias, construir un componente genérico de tabla y el menú principal con navegación entre vistas. | Evidenciar la estructura por capas, explicar cómo el contenedor crea e inyecta los objetos y reutilizar el componente de tabla en una segunda vista. |
| 3 | 10/05/2027 - 15/05/2027 | **Persistencia con JDBC y CRUD persistente:** Modelo relacional y script DDL; JDBC con SQLite/H2: conexión, pool de conexiones, configuración externa (I/O de archivos y .properties), PreparedStatement, ResultSet y prevención de inyección SQL; patrón DAO/Repository con repositorio genérico abstracto (Template Method) y búsquedas con Optional; reemplazo del repositorio en memoria por el persistente sin modificar servicios ni controladores (inversión de dependencias); manejo de SQLException y registro de eventos (logging). | 3 | 4 | Configurar SQLite/H2, el controlador JDBC y el pool de conexiones; implementar el repositorio persistente y completar el registro, listado, actualización y eliminación desde la interfaz gráfica. | Explicar el flujo base de datos–repositorio–servicio–controlador–vista y evidenciar los casos de lista vacía, error de conexión y registro duplicado. |
| 4 | 17/05/2027 - 22/05/2027 | **Validación, objetos relacionados y búsqueda:** Validación declarativa con anotaciones y regex, diálogos (Alert) y manejo de errores; objetos de clasificación asociados a la entidad principal, llaves foráneas y navegación entre objetos; selección con ComboBox y autocompletado; fábricas de celdas y notificaciones; properties, binding y listeners; búsqueda y filtrado con Stream API y FilteredList; patrones Observer, Strategy, Decorator y DTO aplicados al proyecto. | 3 | 4 | Incorporar validaciones por anotaciones, registrar y presentar objetos relacionados desde formularios con selección y autocompletado, e implementar la búsqueda filtrada. | Probar asociaciones y datos válidos e inválidos, documentar los mensajes de validación y justificar los patrones de diseño aplicados. |
| 5 | 24/05/2027 - 29/05/2027 | **Modelado y procesamiento de un flujo cabecera–detalle:** Objeto cabecera compuesto por una colección de detalles y una entidad relacionada; composición; estados con enum; fechas con java.time; cálculo de subtotales y totales con BigDecimal; consumo de un servicio externo (consulta de DNI) y tratamiento responsable de datos personales (Ley 29733); patrón Builder; transacciones JDBC (commit y rollback); validaciones, consistencia y persistencia del flujo. | 3 | 4 | Implementar un flujo cabecera–detalle: agregar y retirar detalles, calcular totales, validar reglas, actualizar estados y guardar la operación dentro de una transacción. | Probar detalle vacío, cantidades inválidas, restricciones del dominio, cálculos, cambios de estado, recuperación de información y anulación. |
| 6 | 31/05/2027 - 05/06/2027 | **Integración de aplicaciones de escritorio por capas:** Arquitectura por capas, JavaFX, acceso a datos con JDBC, CRUD persistente, objetos relacionados, patrones de diseño y flujo de negocio mediante cabecera y detalle. | 3 | 4 | Evaluación de la Unidad II: / 1. Resolver el examen teórico-práctico de los temas de la Unidad II. / 2. Presentar y sustentar la Aplicación de escritorio por capas con interfaz gráfica y persistencia de datos. | Reflexionar sobre los logros y dificultades identificados en la evaluación y sustentación. |

## Unidad 3: Proyecto Integrador de Aplicación de Escritorio

| Resultado de aprendizaje | Producto |
|---|---|
| Al finalizar la unidad, el estudiante integra, protege, consulta, valida y sustenta una aplicación de escritorio orientada a objetos, articulando control de acceso, sesión, consultas, modelo de dominio, interfaz gráfica, persistencia, flujo de negocio y arquitectura por capas. | Nombre:  Sistema funcional orientado a objetos integrado para un proceso de negocio. /  / Curso articulado de Misión, Extensión Cultural Y Proyección Social 10% |

**Criterios de evaluación del producto**

1. Implementa control de acceso, sesión activa y asociación del usuario con las operaciones realizadas.
2. Construye consultas y filtros sobre el flujo principal y presenta resultados consistentes.
3. Desarrolla un sistema funcional para un caso de negocio.
4. Sustenta técnicamente la arquitectura, decisiones de diseño, aporte individual y funcionamiento del producto final.

**Descripción del producto.** Sistema de escritorio funcional que aplica programación orientada a objetos a un proceso de negocio, incorporando control de acceso, sesión, consultas, modelo de dominio, arquitectura por capas, persistencia, interfaz gráfica, evidencias y sustentación técnica.

### Sesiones de aprendizaje

| N° | Fecha | Contenido | HT | HP | Actividad práctica | Actividad autónoma |
|---|---|---|---|---|---|---|
| 1 | 07/06/2027 - 12/06/2027 | **Control de acceso, sesión y personalización:** Objeto usuario y roles (enum); verificación de credenciales con contraseñas protegidas mediante hash; sesión activa (patrón Singleton); menús dinámicos según el perfil; asociación del usuario con las operaciones realizadas; manejo de errores de acceso; internacionalización, temas visuales y preferencias del usuario. | 3 | 4 | Implementar el inicio de sesión con contraseñas protegidas, la sesión activa y los menús según el perfil, asociar las operaciones con el usuario autenticado y permitir el cambio de idioma y tema según las preferencias del usuario. | Crear usuarios de prueba y evidenciar acceso válido e inválido, cierre de sesión, operaciones asociadas al usuario, cambio de idioma y bloqueo de acciones sin sesión. |
| 2 | 14/06/2027 - 19/06/2027 | **Comprobantes, reportes y distribución de la aplicación:** Búsquedas y filtros por fecha, usuario o estado; consultas cabecera–detalle y totales con Stream API (groupingBy); generación de comprobantes y reportes en PDF e impresión; tareas en segundo plano (Task y Platform.runLater); generación del instalador nativo con jpackage o GraalVM. | 3 | 4 | Generar el comprobante del flujo principal y reportes con filtros en PDF ejecutados en segundo plano; corregir fallos del flujo principal y generar el instalador nativo. | Preparar consultas, reportes y correcciones, verificar el instalador en otro equipo y preparar la explicación de la arquitectura. |
| 3 | 21/06/2027 - 26/06/2027 | **Integración de aplicaciones de escritorio orientadas a objetos:** Modelo de dominio, CRUD, objetos relacionados, flujo cabecera–detalle, control de acceso, sesión, consultas, arquitectura por capas, patrones de diseño, persistencia e interfaz gráfica. | 3 | 4 | Evaluación de la Unidad III: / 1. Resolver la evaluación teórico-práctica de los temas tratados en la materia. / 2. Presentar y sustentar el Sistema funcional orientado a objetos integrado para un proceso de negocio. | Registrar las observaciones del docente y actualizar las evidencias, el manual de usuario y la entrega final del producto. |
| 4 | 28/06/2027 - 03/07/2027 | **Integración de programación orientada a objetos y aplicaciones de escritorio funcionales:** Modelado de dominio, relaciones entre objetos, colecciones, arquitectura por capas, persistencia, interfaz gráfica, seguridad y consultas. | 3 | 4 | Continuación de la evaluación de la Unidad III: / Realizar, según corresponda, la evaluación final individual o las sustentaciones pendientes mediante demostración, preguntas técnicas y revisión de evidencias. | Actualizar la entrega final con el instalador, el manual de usuario, el aporte individual, las correcciones solicitadas por el docente y una reflexión técnica final. |

## VI. Estrategias metodológicas

- **1.1** Aprendizaje Cooperativo: Fomenta habilidades colaborativas y de trabajo en equipo, cruciales en la mayoría de los entornos laborales modernos.
- **1.2** Estudios de caso: Desarrolla el pensamiento crítico y la toma de decisiones al analizar situaciones complejas, preparando a los estudiantes para enfrentar problemas similares en sus futuras carreras profesional.
- **1.3** Proyectos: Fomentan habilidades de investigación, gestión del tiempo y trabajo en equipo, todas cruciales en el mundo profesional

## VII. Evaluación

### Programación de evaluaciones

| Fecha | Unidad | Producto | Evaluación | Peso |
|---|---|---|---|---:|
| 23/04/2027 | Unidad 1: Fundamentos de la Programación Orientada a Objetos | Aplicación de consola orientada a objetos con gestión de datos en memoria. | Evaluación del producto | 20% |
| 23/04/2027 | Unidad 1: Fundamentos de la Programación Orientada a Objetos | Aplicación de consola orientada a objetos con gestión de datos en memoria. | Evaluación de sesiones | 5% |
| 04/06/2027 | Unidad 2: Aplicaciones de escritorio con interfaz gráfica y persistencia de datos | Aplicación de escritorio por capas con interfaz gráfica y persistencia de datos. | Evaluación del producto | 20% |
| 04/06/2027 | Unidad 2: Aplicaciones de escritorio con interfaz gráfica y persistencia de datos | Aplicación de escritorio por capas con interfaz gráfica y persistencia de datos. | Evaluación de sesiones | 5% |
| 02/07/2027 | Unidad 3: Proyecto Integrador de Aplicación de Escritorio | Sistema funcional orientado a objetos integrado para un proceso de negocio. Curso articulado de Misión, Extensión Cultural Y Proyección Social 10% | Evaluación del producto | 30% |
| 02/07/2027 | Unidad 3: Proyecto Integrador de Aplicación de Escritorio | Sistema funcional orientado a objetos integrado para un proceso de negocio. Curso articulado de Misión, Extensión Cultural Y Proyección Social 10% | Evaluación de sesiones | 10% |
| 02/07/2027 | Competencia General | CARÁCTER Y APRENDIZAJE AUTÓNOMO Cultiva un carácter íntegro y autónomo, guiado por principios bíblicos y adventistas, integrando un enfoque espiritual con la proactividad en el aprendizaje y el desarrollo personal. | Competencia General | 10% |

## VIII. Recursos, medios y materiales

- Guías y/o tutoriales
- Laboratorios
- Internet - Wifi

## IX. Referencias

### Básica (Fuentes primarias)

1. Reina Valera (1960). La Santa Biblia.
2. Levano, D. y Cerdán, F. (2023). Manual de Programación Orientada a Objetos. Lima, Perú.
3. Horstmann, C. S. (2024). Core Java, Volume I: Fundamentals (13th ed.). Pearson.
4. Sierra, K., Bates, B. y Gee, T. (2022). Head First Java (3rd ed.). O'Reilly Media.
5. Bloch, J. (2018). Effective Java (3rd ed.). Addison-Wesley.
6. Freeman, E. y Robson, E. (2020). Head First Design Patterns (2nd ed.). O'Reilly Media.
7. Chin, S., Vos, J., Weaver, J., Gao, G. y Ladd, B. (2021). The Definitive Guide to Modern Java Clients with JavaFX 17. Apress.
8. Khononov, V. (2021). Learning Domain-Driven Design: Aligning Software Architecture and Business Strategy. O'Reilly Media.
9. Machacuay, M. (2021). Tesis: SCRUM y KANBAN para la implementación de un Sistema de Información Transaccional en la mejora del monitoreo del proceso de Investigación Formativa en la Facultad de Ingeniería y Arquitectura de la Universidad Peruana Unión.

### Complementaria (Fuentes secundarias)

- Martín, A. (2018). JAVA: Curso práctico de formación. Colombia: Alfaomega. 277 p.
- Martin, R. C. (2008). Clean Code: A Handbook of Agile Software Craftsmanship. Prentice Hall.
- Larman, C. (2004). Applying UML and Patterns (3rd ed.). Prentice Hall.
- Urma, R.-G., Fusco, M. y Mycroft, A. (2018). Modern Java in Action. Manning.

### Enlaces de internet

1. https://dev.java/learn/
2. https://docs.oracle.com/en/java/javase/21/
3. https://openjfx.io/openjfx-docs/
4. https://docs.oracle.com/javase/tutorial/jdbc/basics/
5. https://www.sqlite.org/docs.html
6. https://git-scm.com/book/es/v2
7. https://java-programming.mooc.fi/
8. https://github.com/dmamanipar/POO2026-2-G1
9. https://www.youtube.com/playlist?list=PLQxX2eiEaqbwNP20GMMCjRslRq2lOLWlg
10. https://www.graalvm.org/
11. https://www.h2database.com/
