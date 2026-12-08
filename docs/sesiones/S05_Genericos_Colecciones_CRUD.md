# S5 - Genéricos, colecciones y CRUD en memoria

*Por: David Mamani Pari - 2027*

!!! quote "Para empezar"
    «Hágase todo decentemente y con orden» (1 Corintios 14:40, RVR1960).

[🧩 Abrir la explicación interactiva de S5](../interactivo/s05/index.html){ .md-button .md-button--primary target=_blank }

## 1. Introducción

Tiempo: 20 min.

### 1.1 Presentación de la sesión

Ya tienes un modelo del dominio rico (S3) y jerarquías bien diseñadas (S4). Pero los objetos todavía viven en `main` y desaparecen al terminar. Hoy construimos la **arquitectura por capas** que acompañará al sistema hasta el final del curso: **repositorio** (guarda), **servicio** (aplica reglas) y **presentación** (conversa con el usuario). Y lo hacemos una sola vez gracias a los **genéricos**: un único CRUD que sirve para productos, categorías, marcas o lo que venga.

### 1.2 Índice

1. Genéricos: clases e interfaces `<T, ID>`.
2. Colecciones: `List`, `Map`, `Optional`; copia defensiva.
3. Patrón Template Method en un repositorio abstracto.
4. Lambdas, *method references*, `Comparator` y Stream API.
5. Excepciones: *checked* vs. *unchecked*, multi-catch, try-with-resources y excepciones propias.

### 1.3 Propósito de aprendizaje

Al concluir la clase, estarás en condiciones de:

- **Implementar** un CRUD en memoria con repositorios y servicios **genéricos** y una aplicación de consola por capas.
- **Procesar** colecciones con lambdas y Streams, y **manejar** errores con excepciones propias.

### 1.4 Producto de sesión

**Producto de la Unidad I**: `MiMarketConsola`, aplicación de consola con menú CRUD de productos (listar, registrar, actualizar, eliminar, buscar, reportes y vender), organizada en capas `repository → service → consola`, con datos semilla en memoria y manejo robusto de errores.

### 1.5 Metodología

**Tabla 1. Metodología de la sesión**

| Actividades a Realizar en el Periodo | Orientaciones generales (Orientaciones Metodológicas) | Material de estudio recomendado |
|---|---|---|
| Revisión previa individual | Recorre la explicación interactiva y ordena el bloque Parsons del repositorio genérico. | Explicación interactiva de S5. |
| Clase presencial | Construcción incremental: primero el contrato, luego la plantilla, luego las piezas concretas. | Pasos 3.1 a 3.7 de esta guía. |
| Evaluación formativa | Prueba en vivo: el docente ingresa datos inválidos y el programa no debe caerse. | Indicaciones de entrega (4.3), rúbrica de evaluación (4.6). |

### 1.6 Motivación de la sesión

#### 1.6.1 Caso: cuatro copias del mismo error

Un equipo escribió `ProductoRepository`, `CategoriaRepository`, `MarcaRepository` y `UnidadRepository`, cada uno con su propio `save`, `findById`, `update` y `delete`: cuatro copias casi idénticas. Encontraron un error en `update` (no avisaba cuando el id no existía) y lo corrigieron... en tres de las cuatro.

**Preguntas de análisis**

**Activación de conocimientos previos**

1. En S4, ¿qué mecanismo usamos para no repetir los atributos de `Venta` y `Compra`?

**Comprensión**

1. ¿Qué cambia realmente entre un repositorio de productos y uno de categorías?
2. Si el CRUD se escribe una sola vez, ¿cuántas veces hay que corregir un error?

### 1.7 Ubicación en el curso

- Unidad: U1 - Fundamentos de la Programación Orientada a Objetos.
- Producto del curso: SysVentas, sistema de ventas para un minimarket.
- Producto de unidad: aplicación de consola orientada a objetos con gestión de datos en memoria (`MiMarketConsola`).
- Avance del producto en esta sesión: **cierre del producto de la unidad**.

**Figura 1. Roadmap del producto de la unidad**

```mermaid
flowchart TB
    A["S1 · Entorno y repaso"] --> B["S2 · Clases y objetos"]
    B --> C["S3 · Modelo del dominio"]
    C --> D["S4 · Herencia e interfaces"]
    D --> E["S5 · Genéricos y CRUD en memoria<br/>(Repositorio + Servicio + Menú)"]
    E --> F["S6 · Evaluación U1"]
    classDef done fill:#e8f5e9,stroke:#2e7d32,color:#111;
    classDef today fill:#ffe08a,stroke:#9a6b00,stroke-width:2px,color:#111;
    class A,B,C,D done;
    class E today;
```

## 2. Explica

Tiempo: 25 min.

### 2.1 Arquitectura de la sesión

**Figura 2. Capas de MiMarketConsola**

```mermaid
flowchart LR
    U(["Usuario"]) --> APP["consola.App<br/>(menú, lectura de datos)"]
    APP --> S["service<br/>IProductoService · ProductoServiceImp<br/>(reglas, excepciones)"]
    S --> R["repository<br/>ProductoRepository<br/>(List en memoria)"]
    R --> M["model<br/>Producto, Categoria..."]
```

Regla de oro: **cada capa solo conoce a la de abajo**. El menú nunca toca la lista; el repositorio nunca imprime nada.

**Figura 3. Genéricos y Template Method**

```mermaid
classDiagram
    class ICrudGenericoRepository~T,ID~ {
        <<interface>>
        +save(T) T
        +update(T) T
        +findById(ID) Optional~T~
        +findAll() List~T~
        +deleteById(ID)
        +existsById(ID) boolean
    }
    class AbstractJpaRepository~T,ID~ {
        <<abstract>>
        #List~T~ data
        #getId(T)* ID
        #setId(T, ID)*
        #generateId()* ID
    }
    class ProductoRepository
    class CategoriaRepository
    class CrudGenericoServiceImp~T,ID~ {
        <<abstract>>
        #getRepo()* ICrudGenericoRepository
        +findById(ID) T
    }
    class ProductoServiceImp
    ICrudGenericoRepository <|.. AbstractJpaRepository
    AbstractJpaRepository <|-- ProductoRepository : T=Producto, ID=Long
    AbstractJpaRepository <|-- CategoriaRepository : T=Categoria, ID=Long
    CrudGenericoServiceImp <|-- ProductoServiceImp
    ProductoServiceImp --> ProductoRepository : usa
```

!!! info "¿Por qué se llama `AbstractJpaRepository` si no usa JPA?"
    Es el nombre que tendrá en todo el proyecto. En **S9** cambiaremos su interior (de `List` a JDBC con base de datos H2) **sin cambiar su contrato**: los servicios y el menú no se enterarán. Ese es el poder de programar contra interfaces.

### 2.2 Genéricos

`class Caja<T>` declara un **parámetro de tipo**. Al usarla escribes el tipo real: `Caja<Producto>`. Ventajas: el compilador verifica los tipos (no más *casts*) y el código se escribe una vez. Convención: `T` (tipo), `ID` (identificador), `E` (elemento), `K`/`V` (clave/valor).

### 2.3 Colecciones y `Optional`

| Necesito... | Uso |
|---|---|
| Una secuencia ordenada con duplicados | `List<T>` → `ArrayList` |
| Buscar rápido por clave | `Map<K,V>` → `HashMap` |
| Elementos sin repetir | `Set<T>` → `HashSet` |
| Un resultado que **puede no existir** | `Optional<T>` (en vez de devolver `null`) |

**Copia defensiva:** `findAll()` devuelve `new ArrayList<>(data)`: quien la reciba puede modificar su copia sin dañar los datos internos (encapsulamiento, S2).

### 2.4 Template Method

La clase abstracta escribe el **algoritmo** completo (`save`, `update`, `findById`...) y deja **huecos** abstractos (`getId`, `setId`, `generateId`) que cada subclase rellena en 3 líneas. Es la herencia de S4 usada con propósito.

### 2.5 Lambdas, `Comparator` y Streams

```java
productos.stream()
    .filter(p -> p.getStock() < 10)                       // lambda: Predicate<Producto>
    .sorted(Comparator.comparing(Producto::getNombre))    // method reference
    .map(p -> p.getNombre().toUpperCase())                // transforma
    .toList();                                            // operación terminal
```

Un *stream* no modifica la lista original: describe un **flujo** de transformaciones que se ejecuta al llegar a la operación terminal (`toList`, `forEach`, `sum`, `max`...).

### 2.6 Excepciones

| | *Checked* (`extends Exception`) | *Unchecked* (`extends RuntimeException`) |
|---|---|---|
| ¿El compilador obliga a manejarla? | Sí (`try/catch` o `throws`) | No |
| Úsala para | Situaciones **esperables** del negocio que el llamador debe decidir cómo atender | Errores de **programación** o datos inexistentes |
| En el proyecto | `StockInsuficienteException` | `ModelNotFoundException`, `IllegalArgumentException` |

También usaremos **multi-catch** (`catch (A | B e)`) y **try-with-resources** (`try (Scanner sc = ...)`), que cierra el recurso automáticamente.

## 3. Aplica: actividad práctica guiada

Tiempo: 2h.

**Actividad:** construir el CRUD en memoria por capas y el menú de consola (Producto de la sesión en 1.4).

**Propósito de la actividad:** escribir el CRUD una sola vez con genéricos y reutilizarlo para cuatro entidades.

**Orientaciones metodológicas:** escribe los archivos **en el orden de esta guía** (de abajo hacia arriba en las capas); compila (`Ctrl+F9`) después de cada paso.

**Actividades para realizar:**

- **3.1** Verificar el punto de partida.
- **3.2** Crear la excepción `ModelNotFoundException`.
- **3.3** Crear el contrato y la plantilla genérica del repositorio.
- **3.4** Crear los cuatro repositorios concretos con datos semilla.
- **3.5** Crear los servicios genéricos y concretos.
- **3.6** Crear la excepción de negocio `StockInsuficienteException`.
- **3.7** Crear el menú `App` y probar.

### 3.1 Verificar el punto de partida

- [ ] S4 integrado en `main`. Crea la rama `s05-crud-memoria`.
- [ ] Estructura de paquetes que tendrás al final:

```text
pe.edu.upeu.sysventas
├── consola/        App, StockInsuficienteException, DemoObjetos, DemoVenta, dto/, pago/
├── enums/
├── exception/      ModelNotFoundException
├── model/
├── repository/     ICrudGenericoRepository, AbstractJpaRepository, *Repository
└── service/        ICrudGenericoService, I*Service
    └── impl/       CrudGenericoServiceImp, *ServiceImp
```

**Producto del paso:** rama creada; paquetes `exception`, `repository`, `service` y `service.impl` creados.

### 3.2 Crear la excepción `ModelNotFoundException`

```java title="src/main/java/pe/edu/upeu/sysventas/exception/ModelNotFoundException.java"
package pe.edu.upeu.sysventas.exception;

public class ModelNotFoundException extends RuntimeException{
    public ModelNotFoundException(String message) {
        super(message);
    }
}
```

**Producto del paso:** compila.

### 3.3 Crear el contrato y la plantilla genérica del repositorio

```java title="src/main/java/pe/edu/upeu/sysventas/repository/ICrudGenericoRepository.java"
package pe.edu.upeu.sysventas.repository;

import java.util.List;
import java.util.Optional;

public interface ICrudGenericoRepository<T,ID> {
    T save(T entity);
    T update(T entity);
    Optional<T> findById(ID id);
    List<T> findAll();
    void deleteById(ID id);
    boolean existsById(ID id);
}
```

```java title="src/main/java/pe/edu/upeu/sysventas/repository/AbstractJpaRepository.java"
package pe.edu.upeu.sysventas.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio genérico EN MEMORIA (patrón Template Method).
 * El algoritmo CRUD vive aquí; cada subclase solo completa los "huecos":
 * cómo leer el id, cómo asignarlo y cómo generar el siguiente.
 *
 * @param <T>  tipo de la entidad (Producto, Categoria...)
 * @param <ID> tipo de su identificador (Long, String...)
 */
public abstract class AbstractJpaRepository<T, ID> implements ICrudGenericoRepository<T, ID> {

    protected final List<T> data = new ArrayList<>();

    protected abstract ID getId(T entity);
    protected abstract void setId(T entity, ID id);
    protected abstract ID generateId();

    @Override
    public T save(T entity) {
        if (getId(entity) == null) {
            setId(entity, generateId());
        }
        data.add(entity);
        return entity;
    }

    @Override
    public T update(T entity) {
        ID id = getId(entity);
        for (int i = 0; i < data.size(); i++) {
            T current = data.get(i);
            if (getId(current).equals(id)) {
                data.set(i, entity);
                return entity;
            }
        }
        throw new RuntimeException("No se encontró la entidad con ID: " + id);
    }

    @Override
    public Optional<T> findById(ID id) {
        return data.stream()
                .filter(entity -> getId(entity).equals(id))
                .findFirst();
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(data);   // copia defensiva: nadie modifica "data" desde fuera
    }

    @Override
    public void deleteById(ID id) {
        data.removeIf(entity -> getId(entity).equals(id));
    }

    @Override
    public boolean existsById(ID id) {
        return data.stream().anyMatch(entity -> getId(entity).equals(id));
    }
}
```

- `getId(entity).equals(id)` compara con `equals`, no con `==`: `Long` es un objeto (recuerda el *autoboxing* de S1).
- `removeIf` y `anyMatch` reciben **lambdas**: "quita los que cumplan esta condición".

**Producto del paso:** compila. Aún no hay ninguna clase concreta.

### 3.4 Crear los cuatro repositorios concretos con datos semilla

```java title="src/main/java/pe/edu/upeu/sysventas/repository/CategoriaRepository.java"
package pe.edu.upeu.sysventas.repository;

import pe.edu.upeu.sysventas.model.Categoria;

public class CategoriaRepository extends AbstractJpaRepository<Categoria, Long> {
    private long sequence = 1;

    public CategoriaRepository() {
        seedData();   // datos de ejemplo para no empezar con la lista vacía
    }

    @Override
    protected Long getId(Categoria entity) {
        return entity.getIdCategoria();
    }

    @Override
    protected void setId(Categoria entity, Long id) {
        entity.setIdCategoria(id);
    }

    @Override
    protected Long generateId() {
        return sequence++;
    }

    public void seedData() {
        if (findAll().isEmpty()) {
            save(new Categoria(generateId(), "Abarrotes"));
            save(new Categoria(generateId(), "Bebidas"));
            save(new Categoria(generateId(), "Lácteos"));
            save(new Categoria(generateId(), "Limpieza"));
        }
    }
}
```

Los otros tres siguen exactamente el mismo molde:

??? example "Código completo de `MarcaRepository.java` (35 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/repository/MarcaRepository.java"
    package pe.edu.upeu.sysventas.repository;

    import pe.edu.upeu.sysventas.model.Marca;

    public class MarcaRepository extends AbstractJpaRepository<Marca, Long> {
        private long sequence = 1;

        public MarcaRepository() {
            seedData();
        }

        @Override
        protected Long getId(Marca entity) {
            return entity.getIdMarca();
        }

        @Override
        protected void setId(Marca entity, Long id) {
            entity.setIdMarca(id);
        }

        @Override
        protected Long generateId() {
            return sequence++;
        }

        public void seedData() {
            if (findAll().isEmpty()) {
                save(new Marca(generateId(), "Gloria"));
                save(new Marca(generateId(), "Costeño"));
                save(new Marca(generateId(), "Coca-Cola"));
                save(new Marca(generateId(), "Sapolio"));
            }
        }
    }
    ```

??? example "Código completo de `UnidadMedidaRepository.java` (34 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/repository/UnidadMedidaRepository.java"
    package pe.edu.upeu.sysventas.repository;

    import pe.edu.upeu.sysventas.model.UnidMedida;

    public class UnidadMedidaRepository extends AbstractJpaRepository<UnidMedida, Long> {
        private long sequence = 1;

        public UnidadMedidaRepository() {
            seedData();
        }

        @Override
        protected Long getId(UnidMedida entity) {
            return entity.getIdUnidad();
        }

        @Override
        protected void setId(UnidMedida entity, Long id) {
            entity.setIdUnidad(id);
        }

        @Override
        protected Long generateId() {
            return sequence++;
        }

        public void seedData() {
            if (findAll().isEmpty()) {
                save(new UnidMedida(generateId(), "Unidad"));
                save(new UnidMedida(generateId(), "Litro"));
                save(new UnidMedida(generateId(), "Kilogramo"));
            }
        }
    }
    ```

```java title="src/main/java/pe/edu/upeu/sysventas/repository/ProductoRepository.java"
package pe.edu.upeu.sysventas.repository;

import pe.edu.upeu.sysventas.enums.TipoProducto;
import pe.edu.upeu.sysventas.model.Categoria;
import pe.edu.upeu.sysventas.model.Marca;
import pe.edu.upeu.sysventas.model.Producto;
import pe.edu.upeu.sysventas.model.UnidMedida;

public class ProductoRepository extends AbstractJpaRepository<Producto, Long> {
    private long sequence = 1;

    public ProductoRepository() {
        seedData();
    }

    @Override
    protected Long getId(Producto entity) {
        return entity.getIdProducto();
    }

    @Override
    protected void setId(Producto entity, Long id) {
        entity.setIdProducto(id);
    }

    @Override
    protected Long generateId() {
        return sequence++;
    }

    public void seedData() {
        if (findAll().isEmpty()) {
            Categoria lacteos = new Categoria(3L, "Lácteos");
            Categoria abarrotes = new Categoria(1L, "Abarrotes");
            Marca gloria = new Marca(1L, "Gloria");
            Marca costenho = new Marca(2L, "Costeño");
            UnidMedida unidad = new UnidMedida(1L, "Unidad");
            UnidMedida kilo = new UnidMedida(3L, "Kilogramo");

            save(new Producto(generateId(), "Leche Gloria 1 L", TipoProducto.PRODUCTO,
                    4.50, 4.30, 0.60, 24.0, 24.0, lacteos, gloria, unidad));
            save(new Producto(generateId(), "Arroz Costeño 1 kg", TipoProducto.PRODUCTO,
                    4.20, 4.00, 0.50, 50.0, 50.0, abarrotes, costenho, kilo));
        }
    }
}
```

**Producto del paso:** los cuatro repositorios compilan. Cada uno tiene ~30 líneas en vez de ~100.

**Error frecuente:** `ProductoRepository is not abstract and does not override abstract method generateId()`: te faltó uno de los tres "huecos" de la plantilla.

### 3.5 Crear los servicios genéricos y concretos

```java title="src/main/java/pe/edu/upeu/sysventas/service/ICrudGenericoService.java"
package pe.edu.upeu.sysventas.service;

import java.util.List;

public interface ICrudGenericoService<T, ID> {
    T save(T t);
    T update(ID id, T t);
    List<T> findAll();
    T findById(ID id);
    void delete(ID id);
}
```

```java title="src/main/java/pe/edu/upeu/sysventas/service/impl/CrudGenericoServiceImp.java"
package pe.edu.upeu.sysventas.service.impl;

import pe.edu.upeu.sysventas.exception.ModelNotFoundException;
import pe.edu.upeu.sysventas.repository.ICrudGenericoRepository;
import pe.edu.upeu.sysventas.service.ICrudGenericoService;

import java.util.List;

public abstract class CrudGenericoServiceImp<T, ID> implements ICrudGenericoService<T, ID> {
    protected abstract ICrudGenericoRepository<T,ID> getRepo();

    @Override
    public T save(T t) {
        return getRepo().save(t);
    }

    @Override
    public T update(ID id, T t) {
        if(!getRepo().existsById(id)){
            throw new ModelNotFoundException("ID no existe: "+id);
        }
        return getRepo().update(t);
    }

    @Override
    public List<T> findAll() {
        return getRepo().findAll();
    }

    @Override
    public T findById(ID id) {
        return getRepo().findById(id).orElseThrow(()->new ModelNotFoundException("El Id no existe:"+id));
    }

    @Override
    public void delete(ID id) {
        if(!getRepo().existsById(id)){
            throw new ModelNotFoundException("ID no existe: "+id);
        }
        getRepo().deleteById(id);
    }
}
```

- `orElseThrow(() -> new ModelNotFoundException(...))`: si el `Optional` está vacío, lanza la excepción. El servicio **traduce** "no hay dato" en un error con significado.

Ahora un servicio concreto. La interfaz no agrega métodos (por ahora) y la implementación solo dice cuál es su repositorio:

```java title="src/main/java/pe/edu/upeu/sysventas/service/IProductoService.java"
package pe.edu.upeu.sysventas.service;

import pe.edu.upeu.sysventas.model.Producto;

public interface IProductoService extends ICrudGenericoService<Producto, Long> {
}
```

```java title="src/main/java/pe/edu/upeu/sysventas/service/impl/ProductoServiceImp.java"
package pe.edu.upeu.sysventas.service.impl;

import lombok.RequiredArgsConstructor;
import pe.edu.upeu.sysventas.model.Producto;
import pe.edu.upeu.sysventas.repository.ICrudGenericoRepository;
import pe.edu.upeu.sysventas.repository.ProductoRepository;
import pe.edu.upeu.sysventas.service.IProductoService;

@RequiredArgsConstructor
public class ProductoServiceImp extends CrudGenericoServiceImp<Producto, Long> implements IProductoService {
    private final ProductoRepository productoRepository;

    @Override
    protected ICrudGenericoRepository<Producto, Long> getRepo() {
        return productoRepository;
    }
}
```

`@RequiredArgsConstructor` (Lombok) genera el constructor con los campos `final`: así el repositorio **se inyecta** desde fuera. Es la semilla de la inyección de dependencias de S8.

- [ ] Crea igual los de categoría, marca y unidad de medida:

??? example "Código completo de `ICategoriaService.java` (6 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/service/ICategoriaService.java"
    package pe.edu.upeu.sysventas.service;

    import pe.edu.upeu.sysventas.model.Categoria;

    public interface ICategoriaService extends ICrudGenericoService<Categoria, Long> {
    }
    ```

??? example "Código completo de `CategoriaServiceImp.java` (20 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/service/impl/CategoriaServiceImp.java"
    package pe.edu.upeu.sysventas.service.impl;

    import pe.edu.upeu.sysventas.model.Categoria;
    import pe.edu.upeu.sysventas.repository.CategoriaRepository;
    import pe.edu.upeu.sysventas.repository.ICrudGenericoRepository;
    import pe.edu.upeu.sysventas.service.ICategoriaService;

    public class CategoriaServiceImp extends CrudGenericoServiceImp<Categoria, Long> implements ICategoriaService {

        private final CategoriaRepository categoriaRepository;

        public CategoriaServiceImp(CategoriaRepository categoriaRepository) {
            this.categoriaRepository = categoriaRepository;
        }

        @Override
        protected ICrudGenericoRepository<Categoria, Long> getRepo() {
            return categoriaRepository;
        }
    }
    ```

??? example "Código completo de `IMarcaService.java` (6 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/service/IMarcaService.java"
    package pe.edu.upeu.sysventas.service;

    import pe.edu.upeu.sysventas.model.Marca;

    public interface IMarcaService extends ICrudGenericoService<Marca, Long> {
    }
    ```

??? example "Código completo de `MarcaServiceImp.java` (17 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/service/impl/MarcaServiceImp.java"
    package pe.edu.upeu.sysventas.service.impl;

    import lombok.RequiredArgsConstructor;
    import pe.edu.upeu.sysventas.model.Marca;
    import pe.edu.upeu.sysventas.repository.ICrudGenericoRepository;
    import pe.edu.upeu.sysventas.repository.MarcaRepository;
    import pe.edu.upeu.sysventas.service.IMarcaService;

    @RequiredArgsConstructor   // Lombok genera el constructor con los campos final
    public class MarcaServiceImp extends CrudGenericoServiceImp<Marca, Long> implements IMarcaService {
        private final MarcaRepository marcaRepository;

        @Override
        protected ICrudGenericoRepository<Marca, Long> getRepo() {
            return marcaRepository;
        }
    }
    ```

??? example "Código completo de `IUnidadMedidaService.java` (6 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/service/IUnidadMedidaService.java"
    package pe.edu.upeu.sysventas.service;

    import pe.edu.upeu.sysventas.model.UnidMedida;

    public interface IUnidadMedidaService extends ICrudGenericoService<UnidMedida, Long> {
    }
    ```

??? example "Código completo de `UnidadMedidaServiceImp.java` (17 líneas): clic para desplegar"
    ```java title="src/main/java/pe/edu/upeu/sysventas/service/impl/UnidadMedidaServiceImp.java"
    package pe.edu.upeu.sysventas.service.impl;

    import lombok.RequiredArgsConstructor;
    import pe.edu.upeu.sysventas.model.UnidMedida;
    import pe.edu.upeu.sysventas.repository.ICrudGenericoRepository;
    import pe.edu.upeu.sysventas.repository.UnidadMedidaRepository;
    import pe.edu.upeu.sysventas.service.IUnidadMedidaService;

    @RequiredArgsConstructor
    public class UnidadMedidaServiceImp extends CrudGenericoServiceImp<UnidMedida, Long> implements IUnidadMedidaService {
        private final UnidadMedidaRepository unidadMedidaRepository;

        @Override
        protected ICrudGenericoRepository<UnidMedida, Long> getRepo() {
            return unidadMedidaRepository;
        }
    }
    ```

**Producto del paso:** las capas `repository` y `service` compilan.

### 3.6 Crear la excepción de negocio `StockInsuficienteException`

```java title="src/main/java/pe/edu/upeu/sysventas/consola/StockInsuficienteException.java"
package pe.edu.upeu.sysventas.consola;

/**
 * Excepción CHECKED (extiende Exception): el compilador obliga a capturarla o declararla.
 * Representa una regla del negocio: no se vende más de lo que hay en stock.
 */
public class StockInsuficienteException extends Exception {
    public StockInsuficienteException(String producto, double stock, double pedido) {
        super("Stock insuficiente de " + producto + ": hay " + stock + " y se pidió " + pedido);
    }
}
```

**Producto del paso:** compila. Es *checked*: quien venda deberá declararla o capturarla.

### 3.7 Crear el menú `App` y probar

```java title="src/main/java/pe/edu/upeu/sysventas/consola/App.java"
package pe.edu.upeu.sysventas.consola;

import pe.edu.upeu.sysventas.consola.dto.ProductoResumen;
import pe.edu.upeu.sysventas.enums.TipoProducto;
import pe.edu.upeu.sysventas.exception.ModelNotFoundException;
import pe.edu.upeu.sysventas.model.Categoria;
import pe.edu.upeu.sysventas.model.Marca;
import pe.edu.upeu.sysventas.model.Producto;
import pe.edu.upeu.sysventas.model.UnidMedida;
import pe.edu.upeu.sysventas.repository.CategoriaRepository;
import pe.edu.upeu.sysventas.repository.MarcaRepository;
import pe.edu.upeu.sysventas.repository.ProductoRepository;
import pe.edu.upeu.sysventas.repository.UnidadMedidaRepository;
import pe.edu.upeu.sysventas.service.ICategoriaService;
import pe.edu.upeu.sysventas.service.IMarcaService;
import pe.edu.upeu.sysventas.service.IProductoService;
import pe.edu.upeu.sysventas.service.IUnidadMedidaService;
import pe.edu.upeu.sysventas.service.impl.CategoriaServiceImp;
import pe.edu.upeu.sysventas.service.impl.MarcaServiceImp;
import pe.edu.upeu.sysventas.service.impl.ProductoServiceImp;
import pe.edu.upeu.sysventas.service.impl.UnidadMedidaServiceImp;

import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

/**
 * S5 · Producto de la Unidad 1: aplicación de consola con CRUD en memoria.
 * El menú solo conversa con los SERVICIOS; nunca toca las listas directamente.
 */
public class App {

    // "Cableado" manual de dependencias: repositorio -> servicio.
    private final ICategoriaService categoriaService = new CategoriaServiceImp(new CategoriaRepository());
    private final IMarcaService marcaService = new MarcaServiceImp(new MarcaRepository());
    private final IUnidadMedidaService unidadService = new UnidadMedidaServiceImp(new UnidadMedidaRepository());
    private final IProductoService productoService = new ProductoServiceImp(new ProductoRepository());

    private final Scanner sc;

    public App(Scanner sc) {
        this.sc = sc;
    }

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {       // try-with-resources: cierra el Scanner
            new App(sc).ejecutar();
        }
    }

    void ejecutar() {
        int opcion;
        do {
            System.out.println("""
                    
                    ===== MiMarket · Consola =====
                    1. Listar productos (por nombre)
                    2. Registrar producto
                    3. Actualizar precio/stock
                    4. Eliminar producto
                    5. Buscar por texto
                    6. Reportes rápidos
                    7. Vender (descuenta stock)
                    0. Salir""");
            opcion = leerEntero("Opción: ");
            try {
                switch (opcion) {
                    case 1 -> listar(productoService.findAll());
                    case 2 -> registrar();
                    case 3 -> actualizar();
                    case 4 -> eliminar();
                    case 5 -> buscar();
                    case 6 -> reportes();
                    case 7 -> vender();
                    case 0 -> System.out.println("¡Hasta pronto!");
                    default -> System.out.println("Opción no válida");
                }
            } catch (ModelNotFoundException | IllegalArgumentException e) {   // multi-catch
                System.out.println("⚠ " + e.getMessage());
            } catch (StockInsuficienteException e) {
                System.out.println("⛔ " + e.getMessage());
            }
        } while (opcion != 0);
    }

    // ---------- CRUD ----------
    private void listar(List<Producto> productos) {
        productos.stream()
                .sorted(Comparator.comparing(Producto::getNombre))      // Comparator con method reference
                .forEach(p -> System.out.printf("%3d | %-22s | %-10s | S/ %6.2f | stock %6.1f%n",
                        p.getIdProducto(), p.getNombre(), p.getIdCategoria().getNombre(),
                        p.getPu(), p.getStock()));
    }

    private void registrar() {
        String nombre = leerTexto("Nombre: ");
        double pu = leerDecimal("Precio unitario: ");
        double stock = leerDecimal("Stock inicial: ");

        System.out.println("Categorías:");
        categoriaService.findAll().forEach(c -> System.out.println("  " + c.getIdCategoria() + ". " + c.getNombre()));
        Categoria cat = categoriaService.findById((long) leerEntero("Id categoría: "));
        System.out.println("Marcas:");
        marcaService.findAll().forEach(m -> System.out.println("  " + m.getIdMarca() + ". " + m.getNombre()));
        Marca marca = marcaService.findById((long) leerEntero("Id marca: "));
        UnidMedida unidad = unidadService.findById(1L);  // "Unidad" por defecto

        Producto p = Producto.builder()
                .nombre(nombre).tipoProducto(TipoProducto.PRODUCTO)
                .pu(pu).puold(pu).utilidad(0.0)
                .stock(stock).stockold(stock)
                .idCategoria(cat).idMarca(marca).idUnidad(unidad)
                .build();
        productoService.save(p);
        System.out.println("✔ Registrado con id " + p.getIdProducto());
    }

    private void actualizar() {
        Long id = (long) leerEntero("Id del producto: ");
        Producto p = productoService.findById(id);         // lanza ModelNotFoundException si no existe
        System.out.println("Actual: " + p.getNombre() + " S/ " + p.getPu() + " stock " + p.getStock());
        double nuevoPu = leerDecimal("Nuevo precio: ");
        p.setPuold(p.getPu());
        p.setPu(nuevoPu);
        p.setStock(leerDecimal("Nuevo stock: "));
        productoService.update(id, p);
        System.out.println("✔ Actualizado");
    }

    private void eliminar() {
        Long id = (long) leerEntero("Id a eliminar: ");
        productoService.delete(id);
        System.out.println("✔ Eliminado");
    }

    // ---------- Búsquedas y reportes con Stream ----------
    private void buscar() {
        String texto = leerTexto("Texto a buscar: ").toLowerCase();
        List<Producto> encontrados = productoService.findAll().stream()
                .filter(p -> p.getNombre().toLowerCase().contains(texto))   // lambda como predicado
                .toList();
        if (encontrados.isEmpty()) {
            System.out.println("Sin resultados");
        } else {
            listar(encontrados);
        }
    }

    private void reportes() {
        List<Producto> productos = productoService.findAll();
        double valorTotal = productos.stream().mapToDouble(p -> p.getPu() * p.getStock()).sum();
        System.out.printf("Valor del inventario: S/ %.2f%n", valorTotal);

        productos.stream()
                .max(Comparator.comparingDouble(Producto::getPu))
                .ifPresent(p -> System.out.println("Más caro: " + p.getNombre()));   // Optional

        System.out.println("Stock bajo (< 10):");
        productos.stream().filter(p -> p.getStock() < 10)
                .forEach(p -> System.out.println("  - " + p.getNombre()));

        System.out.println("Resumen ordenado por valor de inventario (record):");
        productos.stream()
                .map(p -> new ProductoResumen(p.getIdProducto(), p.getNombre(), p.getPu(), p.getStock()))
                .sorted(Comparator.comparingDouble(ProductoResumen::valorInventario).reversed())
                .forEach(r -> System.out.printf("  %-22s S/ %8.2f%n", r.nombre(), r.valorInventario()));
    }

    private void vender() throws StockInsuficienteException {
        Long id = (long) leerEntero("Id del producto: ");
        Producto p = productoService.findById(id);
        double cantidad = leerDecimal("Cantidad: ");
        if (cantidad > p.getStock()) {
            throw new StockInsuficienteException(p.getNombre(), p.getStock(), cantidad);
        }
        p.setStock(p.getStock() - cantidad);
        productoService.update(id, p);
        System.out.printf("✔ Vendido: %.1f x %s = S/ %.2f%n", cantidad, p.getNombre(), cantidad * p.getPu());
    }

    // ---------- Lectura robusta ----------
    private int leerEntero(String msg) {
        while (true) {
            System.out.print(msg);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Ingresa un número entero.");
            }
        }
    }

    private double leerDecimal(String msg) {
        while (true) {
            System.out.print(msg);
            try {
                double v = Double.parseDouble(sc.nextLine().trim().replace(',', '.'));
                if (v < 0) throw new IllegalArgumentException("No se permiten negativos");
                return v;
            } catch (NumberFormatException e) {
                System.out.println("Ingresa un número válido (ej. 4.50).");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private String leerTexto(String msg) {
        String t;
        do {
            System.out.print(msg);
            t = sc.nextLine().trim();
        } while (t.isEmpty());
        return t;
    }
}
```

Puntos para leer con calma:

- Las cuatro primeras líneas de la clase **cablean** manualmente repositorio → servicio.
- `ejecutar()` captura las excepciones **una sola vez**, alrededor del `switch`: cada opción puede lanzar y el menú sigue vivo.
- `vender()` declara `throws StockInsuficienteException`: el compilador obliga a `ejecutar()` a capturarla.
- `reportes()` usa `mapToDouble(...).sum()`, `max(...)` con `Optional`, `filter` y el record `ProductoResumen` de S3.
- `leerEntero` y `leerDecimal` **nunca** dejan caer el programa por un dato mal escrito.

- [ ] Ejecuta `App` y prueba este guion:

```text
1                      -> lista Arroz y Leche ordenados por nombre
2  Yogurt Gloria 1 L  6.90  12  3  1   -> ✔ Registrado con id 3
5  gloria              -> muestra Leche y Yogurt
6                      -> valor del inventario, más caro y resumen
7  1  30               -> ⛔ Stock insuficiente de Leche Gloria 1 L: hay 24.0 y se pidió 30.0
7  1  2                -> ✔ Vendido: 2.0 x Leche Gloria 1 L = S/ 9.00
3  99                  -> ⚠ El Id no existe:99
abc                    -> Ingresa un número entero.
0                      -> ¡Hasta pronto!
```

**Producto del paso:** el guion completo se ejecuta sin que el programa se detenga por un error.

**Evidencia de aprendizaje:** CRUD genérico en memoria por capas, con Streams, lambdas y excepciones propias (refleja el 1.4).

### 🆘 ¿Te atascaste?

| Síntoma | Causa probable | Solución |
|---|---|---|
| `NullPointerException` en `listar` | Un producto sin categoría (`getIdCategoria()` es `null`). | Asigna categoría al registrar o usa `Optional.ofNullable(...)`. |
| `incompatible types: Optional<Producto> cannot be converted to Producto` | Llamaste al repositorio en lugar del servicio. | El servicio desempaqueta el `Optional`; el menú usa el servicio. |
| `unreported exception StockInsuficienteException` | Excepción *checked* sin manejar. | `throws` en el método o `catch` en quien lo llama. |
| Los ids se repiten | Asignaste ids a mano en `save` y también los generó la secuencia. | Deja el id en `null` al registrar; la plantilla lo genera. |
| Tras registrar con `2`, el menú salta una lectura | Mezclaste `nextInt()` con `nextLine()`. | Lee siempre con `nextLine()` y convierte (como `leerEntero`). |

### 🏆 Retos por niveles

=== "🥉 Básico"
    Agrega la opción **8. Listar por categoría**: pide el id de categoría y muestra solo sus productos.

    ??? success "Solución"
        ```java
        case 8 -> {
            Long idCat = (long) leerEntero("Id categoría: ");
            listar(productoService.findAll().stream()
                    .filter(p -> p.getIdCategoria() != null
                            && idCat.equals(p.getIdCategoria().getIdCategoria()))
                    .toList());
        }
        ```

=== "🥈 Intermedio"
    Agrega la opción **9. Totales por categoría** usando `Collectors.groupingBy` que muestre la categoría y el valor de su inventario.

    ??? tip "Pista"
        `Map<String, Double> m = productos.stream().collect(Collectors.groupingBy(p -> p.getIdCategoria().getNombre(), Collectors.summingDouble(p -> p.getPu() * p.getStock())));`

=== "🥇 Avanzado"
    Crea `ClienteRepository` y `IClienteService` **genéricos** cuyo id sea `String` (el DNI/RUC) y no `Long`. ¿Qué método de la plantilla cambia de significado?

    ??? success "Discusión"
        `AbstractJpaRepository<Cliente, String>`. `generateId()` ya no tiene sentido (el DNI lo trae el cliente): puede lanzar `UnsupportedOperationException` y `save` debe exigir que el id venga informado. Fíjate que esto tensiona a Liskov (S4); en S9 lo resolveremos.

### ✅ Autoevaluación

??? question "1. ¿Qué gana el proyecto con `AbstractJpaRepository<T, ID>`?"
    El CRUD se escribe y se corrige una sola vez; cada entidad aporta solo 3 métodos.

??? question "2. ¿Por qué `findById` del repositorio devuelve `Optional` y el del servicio devuelve `T`?"
    El repositorio informa honestamente que puede no haber dato; el servicio aplica la regla del negocio ("si no existe, es un error") y lanza `ModelNotFoundException`.

??? question "3. ¿`StockInsuficienteException` es checked o unchecked? ¿Por qué?"
    Checked: es una situación esperable del negocio y queremos que el compilador obligue a atenderla.

??? question "4. ¿Qué hace `Comparator.comparing(Producto::getNombre)`?"
    Crea un comparador que ordena por el valor que devuelve `getNombre()` de cada producto.

??? question "5. ¿Por qué el menú no debe acceder a `ProductoRepository`?"
    Porque se saltaría las reglas del servicio y acoplaría la presentación al almacenamiento; en S9 el almacenamiento cambia.

## 4. Crea: actividad autónoma

Tiempo: 3h fuera del aula.

### 4.1 Actividad

1. Implementa en el proyecto de tu equipo el CRUD genérico en memoria para **al menos dos entidades** propias.
2. Construye el menú de consola con validación de entradas y al menos **un reporte con Streams** (`filter`, `map`, `sorted`, `Collectors`).
3. Crea **una excepción propia** *checked* que represente una regla de tu negocio y úsala.
4. Publica el **Producto de la Unidad I** en GitHub con un `README` que explique cómo ejecutarlo.

### 4.2 Propósito

Consolidar el producto de la unidad, que se defenderá en la evaluación de S6.

Esta actividad autónoma se desarrolla sobre el proyecto de fin de curso del equipo. El producto de la unidad se construye por acumulación de los avances de cada sesión; por eso, la evidencia de esta sesión debe incorporarse a la documentación del proyecto.

### 4.3 Indicaciones

Entrega un PDF con el siguiente nombre:

```text
S05_Equipo##_ApellidoNombre.pdf
```

Cada captura de pantalla del informe debe mostrar, sin recortar, el reloj del sistema (fecha y hora) y tu usuario o foto de perfil (Windows, IntelliJ o navegador) visibles en pantalla.

#### 4.3.1 Estructura del informe

**Datos del estudiante:** nombre, equipo, sesión, rol o aporte realizado, link de GitHub.

**Evidencia técnica:** capturas con una breve explicación, organizadas en los mismos bloques de la rúbrica (4.6).

**Error o hallazgo:** un error real diagnosticado.

**Reflexión técnica breve** (5 a 8 líneas):

```text
¿Qué ventaja concreta te dieron los genéricos al agregar tu segunda entidad?
```

**Anexo: Feedback de la sesión** (última hoja del PDF)

1. ¿Cuál es el aprendizaje más importante que te llevas de la clase de hoy?
2. ¿Qué punto de la clase te resultó más confuso o te dejó con dudas?
3. ¿Tienes alguna pregunta que te gustaría que sea respondida la siguiente clase?
4. Sobre tu nivel de comprensión: ¡Entendido! / Más o menos / Necesito ayuda.
5. ¿Cómo puedo ayudarte a comprender mejor el tema?
6. ¿Cómo te autoevaluarías? Muy comprometido/a / Comprometido/a / Poco comprometido/a.
7. Mi satisfacción con la clase fue... (del 1 al 10).

### 4.4 Criterios mínimos de aceptación

- El archivo respeta el nombre solicitado.
- Existen repositorio y servicio genéricos reutilizados por al menos dos entidades.
- El menú no se detiene ante datos inválidos; hay un reporte con Streams y una excepción propia.
- Cada captura muestra reloj y usuario o perfil; las fechas son coherentes con los commits de GitHub.
- Incluye un error o hallazgo, la reflexión y el Anexo de feedback.

### 4.5 Preguntas de defensa

1. Agrega en vivo una tercera entidad: ¿cuántas líneas necesitas?
2. ¿Dónde se convierte un `Optional` vacío en un error y por qué ahí?
3. Explica tu reporte con Streams operación por operación.

### 4.6 Rúbrica de evaluación

**Tabla 2. Rúbrica de evaluación**

| Criterio | Peso (%) | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Nivel obtenido |
|---|---:|---|---|---|---|---:|
| 1. CRUD genérico por capas | 30 | Repositorio y servicio genéricos reutilizados; capas respetadas. | Genéricos en una sola capa. | CRUD sin genéricos. | CRUD incompleto. | |
| 2. Colecciones, lambdas y Streams | 25 | Reporte con varias operaciones y `Comparator`. | Streams simples. | Bucles clásicos. | Sin reportes. | |
| 3. Manejo de excepciones | 25 | Excepción propia checked, multi-catch, entradas robustas. | Excepción propia sin uso real. | Solo `try/catch` genérico. | El programa se cae. | |
| 4. Producto publicado y documentado* | 20 | Repositorio con README claro y commits por sesión. | README mínimo. | Sin README. | Sin publicar. | |

\* Agregado manual (el criterio no es cita literal del sílabo).

Nota final = suma de (`Peso` / 100 × `Puntos del nivel obtenido`) = ____ / 20.

Para usar la rúbrica con IA, solicita:

```text
Evalúa el PDF usando la rúbrica de la sesión (A=20, B=15, C=10, D=5).
Justifica cada nivel, verifica reloj y usuario visibles y coherencia con los commits.
Calcula la nota: suma de (Peso/100 × Puntos). Indica 2 fortalezas y 2 recomendaciones.
```

!!! note "Profundización (opcional, no evaluable)"
    Investiga los **comodines** de genéricos: `List<? extends DocumentoComercial>` (puedo leer documentos) frente a `List<? super Venta>` (puedo agregar ventas). Regla PECS: *Producer Extends, Consumer Super*.

## 5. Cierre

Tiempo: 5 min.

**Resumen breve:** los genéricos y el Template Method permiten escribir el CRUD una vez; las capas separan responsabilidades; Streams y lambdas expresan consultas en pocas líneas; las excepciones propias comunican reglas del negocio.

**Dinámica participativa:** "La capa equivocada": el docente muestra fragmentos (un `System.out` en un repositorio, un `data.add` en el menú) y la clase dice en qué capa deberían estar.

**Metacognición:** ¿qué parte de la arquitectura te costó más entender y cómo la resolviste?

**Proyección:** **S6** es la evaluación de la Unidad I. Luego, en **S7**, cambiamos la consola por una interfaz gráfica JavaFX... reutilizando el modelo y las capas que ya construiste.

## Bibliografía

- Gamma, E., Helm, R., Johnson, R., & Vlissides, J. (1994). *Design patterns: Elements of reusable object-oriented software*. Addison-Wesley. (Template Method).
- Bloch, J. (2018). *Effective Java* (3.ª ed.). Addison-Wesley. (Cap. 5: Genéricos; Cap. 7: Lambdas y streams; Cap. 10: Excepciones).
- Oracle. (2024). *The Java Tutorials: Generics, Collections, Aggregate Operations*. https://docs.oracle.com/javase/tutorial/
- Urma, R.-G., Fusco, M., & Mycroft, A. (2018). *Modern Java in action*. Manning.
