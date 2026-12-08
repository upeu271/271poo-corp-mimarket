# S6 - Evaluación de la Unidad I

*Por: David Mamani Pari - 2027*

!!! quote "Para empezar"
    «Examinadlo todo; retened lo bueno» (1 Tesalonicenses 5:21, RVR1960).

[🧩 Repasar con las explicaciones interactivas S1–S5](../interactivo/s06/index.html){ .md-button .md-button--primary target=_blank }

## 1. Propósito de la evaluación

Esta sesión no enseña contenido nuevo: cierra la **Unidad I - Fundamentos de la Programación Orientada a Objetos**. El sílabo (sesión 6, del 19/04 al 24/04/2027) define dos actividades:

1. Resolver el examen teórico-práctico de los temas de la Unidad I (S1–S5).
2. Presentar y sustentar la **Aplicación de consola orientada a objetos con gestión de datos en memoria**.

## 2. Producto evaluado

Del sílabo, el producto de la Unidad I es:

> Aplicación de consola funcional, desarrollada bajo el paradigma de programación orientada a objetos, que modela las entidades de un dominio definido y sus relaciones. La solución distribuye las responsabilidades entre clases cohesionadas, gestiona la información en memoria mediante colecciones dinámicas y ofrece un flujo de interacción por consola que permite ejecutar las operaciones principales del dominio con validación de datos.

La referencia es `MiMarketConsola` (rama `main` tras S5); el producto de tu equipo es la **misma arquitectura aplicada a tu dominio**. La ficha completa está en [`u1-producto.md`](../proyecto-sello/u1-producto.md).

### Lo que acumulaste sesión por sesión

**Tabla 1. De la sesión al producto evaluado**

| Sesión | Qué produjiste en tu proyecto | Dónde queda en el producto |
|---|---|---|
| S1 | Proyecto Maven, Git/GitHub, repaso con listas paralelas | Repositorio y `pom.xml` |
| S2 | Clases con encapsulamiento e invariantes | `model/` (versión manual) |
| S3 | Modelo del dominio con UML, `enum`, `record` y Lombok | `model/`, `enums/`, `consola/dto/` |
| S4 | Jerarquías: clase abstracta, interfaz sellada, polimorfismo | `model/DocumentoComercial`, `consola/pago/` |
| S5 | CRUD genérico por capas, Streams y excepciones | `repository/`, `service/`, `consola/App` |

### Lista de verificación antes de presentarte

- [ ] `git clone` de tu repositorio en una carpeta nueva **compila y ejecuta** sin pasos ocultos.
- [ ] El `README` dice cómo ejecutar y qué hace cada opción del menú.
- [ ] Tienes el diagrama de clases (Mermaid o imagen) actualizado.
- [ ] Preparaste un caso de **éxito** y uno de **error** (dato inválido, id inexistente, regla de negocio).
- [ ] Cada integrante sabe explicar **cualquier** clase, no solo la suya.

## 3. Evaluación teórico-práctica (S1–S5)

El docente puede tomarla escrita, oral o mixta.

**Tabla 2. Temario**

| Sesión | Tema | Qué puede evaluar el docente |
|---|---|---|
| S1 | Entorno y fundamentos | Tipos primitivos vs. envoltorios, `==` vs. `equals`, arreglos y `ArrayList`, métodos estáticos. |
| S2 | Clases y objetos | Constructores, `this`, `static`, encapsulamiento e invariantes, referencias y `null`. |
| S3 | Modelo del dominio | Lectura y dibujo de UML, asociación/agregación/composición, `enum`, `record`, anotaciones Lombok. |
| S4 | Herencia e interfaces | `abstract`, `@Override`, `super`, `default`/`static`, enlace dinámico, Liskov, `sealed` + `switch`. |
| S5 | Genéricos y CRUD | `<T, ID>`, `Optional`, Template Method, lambdas, Streams, *checked* vs. *unchecked*. |

Preguntas de referencia (cada una se ancla en un paso real de las guías):

1. (S1, 3.4) ¿Por qué `Integer a = 1000, b = 1000; a == b` puede ser `false`? ¿Cómo se compara correctamente?
2. (S2, 3.3) Escribe un método `disminuirStock(double cant)` que nunca deje el stock negativo. ¿Qué invariante protege?
3. (S3, 3.2) Dibuja la relación entre `Venta`, `VentaDetalle` y `Producto` e indica cuál es composición y cuál asociación.
4. (S4, 3.6) Dado `DocumentoComercial d = new Compra(...)`, ¿qué método se ejecuta en `d.calcularTotal()` y por qué?
5. (S4, 3.5) ¿Qué ocurre al compilar si agregas `PagoPlin` a `permits` sin tocar el `switch` de `describir`?
6. (S5, 3.3) Completa los tres métodos abstractos de `AbstractJpaRepository` para una entidad nueva `Proveedor`.
7. (S5, 3.7) Escribe con Streams: los nombres de productos con stock menor a 10, en mayúsculas y ordenados.
8. (S5, 3.6) ¿Por qué `StockInsuficienteException` extiende `Exception` y `ModelNotFoundException` extiende `RuntimeException`?

??? example "Ejercicio de práctica (con solución)"
    Implementa `ProveedorRepository` en memoria y lista los proveedores cuyo RUC empiece con `20`, ordenados por razón social.

    ```java
    public class ProveedorRepository extends AbstractJpaRepository<Proveedor, Long> {
        private long sequence = 1;
        @Override protected Long getId(Proveedor p) { return p.getIdProveedor(); }
        @Override protected void setId(Proveedor p, Long id) { p.setIdProveedor(id); }
        @Override protected Long generateId() { return sequence++; }
    }

    repo.findAll().stream()
        .filter(p -> p.getDniruc().startsWith("20"))
        .sorted(Comparator.comparing(Proveedor::getNombresRaso))
        .forEach(p -> System.out.println(p.getNombresRaso()));
    ```

## 4. Sustentación

**Tabla 3. Distribución de tiempo por integrante**

| Momento | Tiempo | Propósito |
|---|---:|---|
| Presentación técnica | 8 min | Explicar el dominio, el diagrama de clases, las decisiones y su evolución. |
| Demo técnica | 5 min | Ejecutar en vivo, con un caso de éxito y uno de error. |
| Preguntas individuales | 5 min | Verificar dominio y aporte propio (Tabla 2). |

**Tabla 4. Entregables obligatorios**

| Entregable | Evidencia mínima | Criterio de aceptación |
|---|---|---|
| Producto de unidad | `u1-producto.md` adaptado al dominio del equipo | Coherente con el sílabo y con lo ejecutable. |
| Repositorio y documentación | README, diagrama de clases y commits por sesión | Reproducible por otra persona. |
| Sustentación individual | Video pitch (1-3 min) y defensa | Autoría demostrada. |

Criterios mínimos de aceptación:

- La aplicación compila y ejecuta desde un `git clone` limpio.
- Hay al menos 4 entidades relacionadas, una jerarquía justificada y un CRUD completo con validación.
- Cada integrante tiene commits propios y responde individualmente al menos una pregunta de la Tabla 2.

## 5. Rúbrica de evaluación

La rúbrica (criterios cita literal del sílabo) vive en [`u1-producto.md`](../proyecto-sello/u1-producto.md); no se duplica aquí.

## 6. Reflexión posterior (actividad autónoma)

Escribe de 8 a 12 líneas: ¿qué logré?, ¿qué me costó y por qué?, ¿qué haré distinto en la Unidad II? Inclúyela en el `README` de tu repositorio, en la sección *Bitácora*.

**Proyección:** en **S7** el mismo modelo pasa de la consola a una ventana JavaFX.
