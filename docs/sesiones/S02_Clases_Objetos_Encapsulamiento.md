# S2 - Clases, objetos y encapsulamiento

*Por: David Mamani Pari - 2027*

!!! quote "Para empezar"
    «El que es fiel en lo muy poco, también en lo más es fiel» (Lucas 16:10, RVR1960). Un objeto confiable protege hasta su dato más pequeño.

[🧩 Abrir la explicación interactiva de S2](../interactivo/s02/index.html){ .md-button .md-button--primary target=_blank }

## 1. Introducción

Tiempo: 20 min.

### 1.1 Presentación de la sesión

En S1 viste que los datos de un producto, guardados en arreglos separados, se desordenan. Hoy los juntas en **un objeto**: un `Producto` que guarda su nombre, precio y stock, y que además **se niega** a quedar en un estado absurdo (precio negativo, stock menor que cero). Ese "negarse" se llama **encapsulamiento**, y es la primera gran idea de la programación orientada a objetos.

### 1.2 Índice

1. Clase y objeto: atributos, métodos, estado y comportamiento; abstracción.
2. Constructores y sobrecarga; `this` y miembros `static`.
3. Referencias y memoria (stack y heap), recolector de basura, `null` y `String`.
4. Modificadores de acceso; métodos de consulta y de modificación.
5. Invariantes, precondiciones y postcondiciones (diseño por contrato) e inmutabilidad; comunicación entre objetos.

### 1.3 Propósito de aprendizaje

Al concluir la clase, estarás en condiciones de:

- **Crear** las primeras clases del dominio con atributos privados, constructores y validaciones de invariantes.
- **Instanciar** objetos que colaboran entre sí y **explicar** el comportamiento de las referencias en memoria.

### 1.4 Producto de sesión

En `MiMarketConsola`, el paquete `pe.edu.upeu.sysventas.model` con las clases `Categoria` y `Producto` escritas **a mano** (atributos `private`, constructores, *getters/setters* con validación, métodos de negocio `aumentarStock`, `disminuirStock`, `valorInventario` y un contador `static`), más el programa `consola.DemoObjetos` que demuestra invariantes, alias de referencias y comunicación entre objetos.

### 1.5 Metodología

**Tabla 1. Metodología de la sesión**

| Actividades a Realizar en el Periodo | Orientaciones generales (Orientaciones Metodológicas) | Material de estudio recomendado |
|---|---|---|
| Revisión previa individual | Recorre la explicación interactiva (stack y heap) y responde su quiz. | Explicación interactiva de S2; Horstmann (2024), cap. 4. |
| Clase presencial | Diseño de la clase en pizarra, codificación guiada y experimentos con referencias. | Pasos 3.1 a 3.6 de esta guía. |
| Evaluación formativa | Defensa oral: "¿qué pasa en memoria con esta línea?". | Indicaciones de entrega (4.3), rúbrica de evaluación (4.6). |

### 1.6 Motivación de la sesión

#### 1.6.1 Caso: el stock negativo

Un cajero, apurado, registra la venta de 30 leches cuando solo hay 24. Con variables sueltas, `stock = stock - 30` deja **-6** y nadie se entera hasta el inventario de fin de mes. Si el stock solo pudiera cambiarse mediante un método que **verifica antes de restar**, el error se detectaría en el mismo instante en que ocurre.

**Preguntas de análisis**

**Activación de conocimientos previos**

1. En S1, ¿quién impedía que alguien escribiera `stock[0] = -100`?

**Comprensión**

1. ¿Qué ventaja tiene que el único camino para cambiar el stock sea un método?
2. Si dos variables apuntan al mismo producto y cambias el precio con una, ¿qué ve la otra?

### 1.7 Ubicación en el curso

- Unidad: U1 - Fundamentos de la Programación Orientada a Objetos.
- Producto del curso: SysVentas, sistema de ventas para un minimarket.
- Producto de unidad: aplicación de consola orientada a objetos con gestión de datos en memoria (`MiMarketConsola`).
- Avance del producto en esta sesión: primeras clases del dominio (`Categoria`, `Producto`) con estado protegido.

**Figura 1. Roadmap del producto de la unidad**

```mermaid
flowchart TB
    A["S1 · Entorno y repaso<br/>(listas paralelas)"] --> B["S2 · Clases y objetos<br/>(Producto, Categoria)"]
    B --> C["S3 · Modelo del dominio<br/>(UML, enum, record, Lombok)"]
    C --> D["S4 · Herencia e interfaces<br/>(DocumentoComercial, FormaPago)"]
    D --> E["S5 · Genéricos y CRUD en memoria<br/>(Repositorio + Servicio + Menú)"]
    E --> F["S6 · Evaluación U1"]
    classDef done fill:#e8f5e9,stroke:#2e7d32,color:#111;
    classDef today fill:#ffe08a,stroke:#9a6b00,stroke-width:2px,color:#111;
    class A done;
    class B today;
```

## 2. Explica

Tiempo: 25 min.

### 2.1 Arquitectura de la sesión

**Figura 2. Clases de la sesión**

```mermaid
classDiagram
    class Categoria {
        -Long idCategoria
        -String nombre
        +Categoria()
        +Categoria(Long, String)
        +getNombre() String
        +setNombre(String) void
    }
    class Producto {
        -int contadorCreados$
        -Long idProducto
        -String nombre
        -Double pu
        -Double stock
        -Categoria idCategoria
        +aumentarStock(double) void
        +disminuirStock(double) void
        +valorInventario() double
        +getContadorCreados()$ int
    }
    class DemoObjetos {
        +main(String[])$
    }
    Producto --> "1" Categoria : pertenece a
    DemoObjetos ..> Producto : crea y usa
```

Lectura del diagrama: `-` significa privado y `+` público; lo subrayado (`$`) es `static`. La flecha de `Producto` a `Categoria` indica que cada producto **conoce** su categoría (asociación). `DemoObjetos` solo **usa** las clases (dependencia, línea punteada).

### 2.2 Clase, objeto, estado y comportamiento

Una **clase** es un molde: describe qué datos (**atributos**) y qué acciones (**métodos**) tendrá cada objeto. Un **objeto** es una instancia concreta creada con `new`. El **estado** de un objeto es el valor actual de sus atributos; su **comportamiento** son sus métodos. **Abstraer** es elegir solo lo que importa al problema: a MiMarket le importan nombre, precio y stock de la leche, no su color.

```java
Producto leche = new Producto(1L, "Leche Gloria 1 L", 4.50, 24.0, lacteos);  // objeto
leche.disminuirStock(4);   // comportamiento que cambia el estado (stock: 24 -> 20)
```

### 2.3 Constructores, sobrecarga, `this` y `static`

- El **constructor** inicializa el objeto. Si escribes varios con distintos parámetros, hay **sobrecarga**.
- `this` es "este objeto": distingue el atributo (`this.nombre`) del parámetro (`nombre`). `this(...)` llama a otro constructor de la misma clase.
- Un miembro **`static`** pertenece a la **clase**, no a cada objeto: `contadorCreados` es uno solo para todos los productos.

### 2.4 Referencias y memoria: stack, heap, `null` y `String`

**Figura 3. Dos variables, un solo objeto**

```mermaid
flowchart LR
    subgraph Stack["Stack (variables locales de main)"]
        L["leche"]
        A["alias"]
        C["lacteos"]
    end
    subgraph Heap["Heap (objetos)"]
        P["Producto<br/>nombre='Leche Gloria 1 L'<br/>pu=4.5 · stock=20"]
        K["Categoria<br/>nombre='Lácteos'"]
    end
    L --> P
    A --> P
    C --> K
    P -->|idCategoria| K
```

- Las variables de tipo objeto guardan una **referencia** (una "flecha"), no el objeto. `Producto alias = leche;` copia la flecha: hay **dos variables y un objeto**.
- Cuando ningún objeto es referenciado, el **recolector de basura** (*garbage collector*) libera su memoria automáticamente.
- `null` significa "sin objeto": llamar un método sobre `null` produce `NullPointerException`.
- `String` es **inmutable**: `nombre.toUpperCase()` no cambia `nombre`, devuelve otro `String`.

```java
String s = "leche";
s.toUpperCase();          // se pierde: no cambia s
s = s.toUpperCase();      // ahora s apunta al nuevo String "LECHE"
```

### 2.5 Encapsulamiento y diseño por contrato

| Modificador | Visible desde |
|---|---|
| `private` | solo la misma clase |
| *(sin modificador)* | el mismo paquete |
| `protected` | el paquete y las subclases (S4) |
| `public` | cualquier clase |

Regla de oro: **atributos `private`, métodos `public`**. Los métodos de **consulta** (`getPu()`) no cambian el estado; los de **modificación** (`setPu`, `disminuirStock`) sí, y por eso validan.

- **Invariante**: regla que el objeto cumple siempre (`stock >= 0`).
- **Precondición**: lo que debe ser cierto antes de llamar un método (`cantidad > 0` y `cantidad <= stock`).
- **Postcondición**: lo que el método garantiza al terminar (el stock bajó exactamente `cantidad`).

Si la precondición no se cumple, el método **lanza una excepción** en lugar de dejar el objeto en un estado inválido. Un objeto **inmutable** (como `String`) es todavía más seguro: no tiene métodos de modificación (en S3 verás los `record`).

## 3. Aplica: actividad práctica guiada

Tiempo: 2h.

**Actividad:** escribir a mano `Categoria` y `Producto` con invariantes y comprobar su comportamiento con `DemoObjetos` (Producto de la sesión en 1.4).

**Propósito de la actividad:** entender qué hay "debajo" de cada clase antes de que Lombok (S3) lo genere por ti.

**Orientaciones metodológicas:** escribe el código; no lo pegues. Después de cada paso ejecuta y compara con la salida esperada.

**Actividades para realizar:**

- **3.1** Verificar el punto de partida.
- **3.2** Crear la clase `Categoria`.
- **3.3** Crear la clase `Producto` con invariantes.
- **3.4** Probar los objetos con `DemoObjetos`.
- **3.5** Experimentar con referencias en el depurador.
- **3.6** Commit y *pull request*.

### 3.1 Verificar el punto de partida

- [ ] `main` tiene el proyecto `MiMarketConsola` de S1 y compila.
- [ ] Crea la rama: `git switch main && git pull && git switch -c s02-clases`.
- [ ] Crea los paquetes `pe.edu.upeu.sysventas.model` y `pe.edu.upeu.sysventas.consola`.

**Producto del paso:** rama `s02-clases` con los dos paquetes vacíos.

### 3.2 Crear la clase `Categoria`

- [ ] En `model`, crea `Categoria`:

```java title="src/main/java/pe/edu/upeu/sysventas/model/Categoria.java"
package pe.edu.upeu.sysventas.model;

/** S2: clase escrita "a mano" para entender qué hace cada pieza. */
public class Categoria {
    private Long idCategoria;      // atributos privados: encapsulamiento
    private String nombre;

    public Categoria() {           // constructor vacío
    }

    public Categoria(Long idCategoria, String nombre) {   // constructor con parámetros
        this.idCategoria = idCategoria;
        setNombre(nombre);         // reutilizamos la validación del setter
    }

    public Long getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(Long idCategoria) {
        this.idCategoria = idCategoria;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("La categoría necesita un nombre");
        }
        this.nombre = nombre.trim();
    }

    @Override
    public String toString() {
        return "Categoria{id=" + idCategoria + ", nombre='" + nombre + "'}";
    }
}
```

Observa que el constructor con parámetros **reutiliza** `setNombre(...)`: así la validación vive en un solo lugar. `toString()` lleva `@Override` porque reemplaza el método heredado de `Object` (lo profundizarás en S4).

**Producto del paso:** `Categoria` compila.

### 3.3 Crear la clase `Producto` con invariantes

- [ ] En `model`, crea `Producto`:

```java title="src/main/java/pe/edu/upeu/sysventas/model/Producto.java"
package pe.edu.upeu.sysventas.model;

/**
 * S2: Producto con INVARIANTES. Un invariante es una regla que siempre debe cumplirse:
 *  - el precio nunca es negativo
 *  - el stock nunca es negativo
 * Como los atributos son privados, la única forma de cambiarlos es por métodos que validan.
 */
public class Producto {
    private static int contadorCreados = 0;   // atributo de CLASE: compartido por todos los objetos

    private Long idProducto;
    private String nombre;
    private Double pu;
    private Double stock;
    private Categoria idCategoria;            // asociación: un producto pertenece a una categoría

    public Producto() {
        contadorCreados++;
    }

    public Producto(Long idProducto, String nombre, Double pu, Double stock, Categoria idCategoria) {
        this();                               // encadena con el constructor vacío
        this.idProducto = idProducto;
        this.nombre = nombre;
        setPu(pu);
        setStock(stock);
        this.idCategoria = idCategoria;
    }

    // ----- comportamiento (no solo datos) -----
    public void aumentarStock(double cantidad) {
        if (cantidad <= 0) throw new IllegalArgumentException("Cantidad inválida");
        stock += cantidad;
    }

    public void disminuirStock(double cantidad) {
        if (cantidad <= 0) throw new IllegalArgumentException("Cantidad inválida");
        if (cantidad > stock) throw new IllegalStateException("No hay stock suficiente de " + nombre);
        stock -= cantidad;
    }

    public double valorInventario() {
        return pu * stock;
    }

    public static int getContadorCreados() {
        return contadorCreados;
    }

    // ----- getters y setters -----
    public Long getIdProducto() { return idProducto; }
    public void setIdProducto(Long idProducto) { this.idProducto = idProducto; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Double getPu() { return pu; }
    public void setPu(Double pu) {
        if (pu == null || pu < 0) throw new IllegalArgumentException("Precio inválido: " + pu);
        this.pu = pu;
    }

    public Double getStock() { return stock; }
    public void setStock(Double stock) {
        if (stock == null || stock < 0) throw new IllegalArgumentException("Stock inválido: " + stock);
        this.stock = stock;
    }

    public Categoria getIdCategoria() { return idCategoria; }
    public void setIdCategoria(Categoria idCategoria) { this.idCategoria = idCategoria; }

    @Override
    public String toString() {
        return "Producto{id=" + idProducto + ", nombre='" + nombre + "', pu=" + pu
                + ", stock=" + stock + ", categoria=" + (idCategoria == null ? "-" : idCategoria.getNombre()) + "}";
    }
}
```

- `setPu` y `setStock` **protegen el invariante**: rechazan `null` y negativos.
- `disminuirStock` verifica su **precondición** (`cantidad <= stock`) y lanza `IllegalStateException` si no se cumple.
- `contadorCreados` es `static`: cuenta cuántos productos se han creado en total.
- `this()` en el segundo constructor reutiliza el primero (que incrementa el contador).

**Producto del paso:** `Producto` compila.

**Error frecuente:** `non-static variable cannot be referenced from a static context`: intentaste usar un atributo de objeto (por ejemplo `nombre`) dentro de un método `static`. Un método `static` no tiene `this`.

### 3.4 Probar los objetos con `DemoObjetos`

- [ ] En `consola`, crea `DemoObjetos`:

```java title="src/main/java/pe/edu/upeu/sysventas/consola/DemoObjetos.java"
package pe.edu.upeu.sysventas.consola;

import pe.edu.upeu.sysventas.model.Categoria;
import pe.edu.upeu.sysventas.model.Producto;

/** S2: creamos objetos, los relacionamos y comprobamos que las reglas se cumplen. */
public class DemoObjetos {
    public static void main(String[] args) {
        Categoria lacteos = new Categoria(3L, "Lácteos");
        Producto leche = new Producto(1L, "Leche Gloria 1 L", 4.50, 24.0, lacteos);
        Producto arroz = new Producto(2L, "Arroz Costeño 1 kg", 4.20, 50.0, new Categoria(1L, "Abarrotes"));

        System.out.println(leche);
        System.out.println(arroz);

        leche.disminuirStock(4);
        System.out.println("Stock de leche tras vender 4: " + leche.getStock());
        System.out.printf("Valor inventario arroz: S/ %.2f%n", arroz.valorInventario());

        try {
            leche.setPu(-1.0);                       // viola el invariante
        } catch (IllegalArgumentException e) {
            System.out.println("Rechazado: " + e.getMessage());
        }
        try {
            arroz.disminuirStock(999);
        } catch (IllegalStateException e) {
            System.out.println("Rechazado: " + e.getMessage());
        }

        Producto alias = leche;                      // NO crea otro objeto
        alias.setNombre("Leche Gloria 1 L (promo)");
        System.out.println("leche ahora se llama: " + leche.getNombre());
        System.out.println("Productos creados: " + Producto.getContadorCreados());
    }
}
```

- [ ] Ejecútalo. Salida esperada:

```text
Producto{id=1, nombre='Leche Gloria 1 L', pu=4.5, stock=24.0, categoria=Lácteos}
Producto{id=2, nombre='Arroz Costeño 1 kg', pu=4.2, stock=50.0, categoria=Abarrotes}
Stock de leche tras vender 4: 20.0
Valor inventario arroz: S/ 210.00
Rechazado: Precio inválido: -1.0
Rechazado: No hay stock suficiente de Arroz Costeño 1 kg
leche ahora se llama: Leche Gloria 1 L (promo)
Productos creados: 2
```

**Producto del paso:** salida igual a la esperada. Fíjate en la línea "leche ahora se llama...": cambiaste el nombre usando `alias`, y `leche` lo ve, porque **son el mismo objeto**.

!!! tip "Punto de control"
    Intenta escribir `leche.stock = -5;` en `DemoObjetos`. El compilador lo impide: `stock has private access in Producto`. ¡Eso es encapsulamiento!

### 3.5 Experimentar con referencias en el depurador

- [ ] Pon un *breakpoint* en `Producto alias = leche;` y ejecuta en **Debug**.
- [ ] En *Variables*, despliega `leche` y anota el número que aparece junto a la clase (`Producto@1234`: identificador del objeto).
- [ ] Avanza con F8 y despliega `alias`: tiene **el mismo** identificador.
- [ ] Agrega al final de `main` y ejecuta:

```java
Producto copia = new Producto(1L, "Leche Gloria 1 L (promo)", 4.50, 20.0, lacteos);
System.out.println("leche == copia -> " + (leche == copia));   // false: son dos objetos distintos
leche = null;                     // la variable ya no apunta a nada
// leche.getNombre();             // descomenta: NullPointerException
System.out.println("alias sigue vivo: " + alias.getNombre());   // el objeto sigue existiendo
```

**Producto del paso:** captura del depurador mostrando `leche` y `alias` con el mismo identificador.

**Error frecuente:** `NullPointerException: Cannot invoke "Producto.getNombre()" because "leche" is null`: el mensaje dice exactamente qué variable era `null`; léelo completo.

### 3.6 Commit y *pull request*

```powershell
git add .
git commit -m "S2: clases Categoria y Producto con invariantes"
git push -u origin s02-clases
```

- [ ] Abre el *pull request* `S2 - Clases y objetos`; tu compañero lo revisa e integra.

**Evidencia de aprendizaje:** `Producto` rechaza estados inválidos y `DemoObjetos` demuestra invariantes, alias y comunicación entre `Producto` y `Categoria` (refleja el 1.4).

### 🆘 ¿Te atascaste?

| Síntoma | Causa probable | Solución |
|---|---|---|
| `constructor Producto in class Producto cannot be applied to given types` | Los argumentos no coinciden en número o tipo con ningún constructor. | Revisa el orden: `(Long, String, Double, Double, Categoria)`; usa `1L` y `4.50`. |
| `incompatible types: int cannot be converted to Long` | Escribiste `1` en vez de `1L`. | Los literales `long` llevan `L`. |
| `toString()` imprime `Producto@6d06d69c` | No sobrescribiste `toString()` o le falta `public`. | Copia el método con `@Override public String toString()`. |
| El contador muestra un número mayor al esperado | Creaste más objetos (por ejemplo `copia`). | Es correcto: `static` cuenta **todos**. |

### 🏆 Retos por niveles

=== "🥉 Básico"
    Agrega a `Producto` el método `aplicarDescuento(double porcentaje)` que baje el precio. Precondición: `0 < porcentaje <= 50`.

    ??? success "Solución"
        ```java
        public void aplicarDescuento(double porcentaje) {
            if (porcentaje <= 0 || porcentaje > 50) {
                throw new IllegalArgumentException("Descuento fuera de rango: " + porcentaje);
            }
            setPu(pu * (1 - porcentaje / 100));   // reutiliza la validación de setPu
        }
        ```

=== "🥈 Intermedio"
    Crea la clase `Marca` (id, nombre) y relaciona `Producto` con `Marca` igual que con `Categoria`. Muestra la marca en `toString()`.

    ??? tip "Pista"
        Atributo `private Marca idMarca;`, su *getter/setter* y un nuevo parámetro en el constructor (o un *setter* después de crear el objeto).

=== "🥇 Avanzado"
    Haz que `Categoria` sea **inmutable**: atributos `final`, sin *setters*, y un método `conNombre(String nuevo)` que devuelva **otra** categoría.

    ??? success "Solución"
        ```java
        public final class CategoriaInmutable {
            private final Long idCategoria;
            private final String nombre;

            public CategoriaInmutable(Long idCategoria, String nombre) {
                if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("Nombre requerido");
                this.idCategoria = idCategoria;
                this.nombre = nombre.trim();
            }
            public Long getIdCategoria() { return idCategoria; }
            public String getNombre() { return nombre; }
            public CategoriaInmutable conNombre(String nuevo) {
                return new CategoriaInmutable(idCategoria, nuevo);   // no modifica: crea otra
            }
        }
        ```
        En S3 verás que un `record` hace esto en una línea.

### ✅ Autoevaluación

??? question "1. ¿Cuántos objetos `Producto` hay después de `Producto alias = leche;`?"
    Uno. `alias` y `leche` son dos referencias al mismo objeto.

??? question "2. ¿Por qué `stock` es `private` si igual tiene `getStock()` y `setStock()`?"
    Porque `setStock` **valida**. Con el atributo `public` cualquiera podría asignar `-5` sin control.

??? question "3. ¿Qué diferencia hay entre una precondición y un invariante?"
    La precondición se exige **antes** de un método concreto; el invariante se cumple **siempre**, antes y después de cualquier método.

??? question "4. ¿Qué imprime `Producto.getContadorCreados()` si creas 3 productos y luego asignas `null` a uno?"
    3. El contador cuenta creaciones; asignar `null` no ejecuta ningún código de la clase.

??? question "5. ¿Por qué `s.toUpperCase();` (sin asignar) no cambia `s`?"
    Porque `String` es inmutable: el método devuelve un `String` nuevo que se pierde si no lo asignas.

## 4. Crea: actividad autónoma

Tiempo: 3h fuera del aula.

### 4.1 Actividad

Aplica lo aprendido a tu dominio (o amplía MiMarket):

1. Crea dos clases nuevas del dominio que colaboren entre sí (por ejemplo, `Cliente` y `Direccion`), con atributos `private`, dos constructores y al menos un invariante validado.
2. Agrega un método de negocio que cambie el estado respetando una precondición.
3. Escribe una demo que muestre: un caso válido, un caso rechazado, un alias y una comparación con `==`.
4. Dibuja (a mano o en draw.io) el stack y el heap de tu demo en un momento concreto.

### 4.2 Propósito

Que tus clases del dominio **se defiendan solas** y que puedas explicar qué pasa en memoria cuando las usas.

Esta actividad autónoma se desarrolla sobre el proyecto de fin de curso del equipo. El producto de la unidad se construye por acumulación de los avances de cada sesión; por eso, la evidencia de esta sesión debe incorporarse a la documentación del proyecto.

### 4.3 Indicaciones

Entrega un PDF con el siguiente nombre:

```text
S02_Equipo##_ApellidoNombre.pdf
```

Cada captura de pantalla del informe debe mostrar, sin recortar, el reloj del sistema (fecha y hora) y tu usuario o foto de perfil (Windows, IntelliJ o navegador) visibles en pantalla.

#### 4.3.1 Estructura del informe

**Datos del estudiante:** nombre, equipo, sesión, rol o aporte realizado, link de GitHub.

**Evidencia técnica:** capturas con una breve explicación, organizadas en los mismos bloques de la rúbrica (4.6).

**Error o hallazgo:** un error real diagnosticado.

**Reflexión técnica breve** (5 a 8 líneas):

```text
¿Qué regla de tu dominio protegiste con encapsulamiento y qué habría pasado sin ella?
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
- Las clases del dominio tienen atributos `private`, constructores sobrecargados y al menos un invariante validado con excepción.
- La demo evidencia caso válido, caso rechazado, alias y comparación con `==`.
- Cada captura muestra reloj y usuario o perfil; las fechas son coherentes con los commits de GitHub.
- Incluye un error o hallazgo, la reflexión y el Anexo de feedback.

### 4.5 Preguntas de defensa

1. Señala en tu código el invariante y muestra qué línea lo protege.
2. Dibuja el stack y el heap después de la línea donde creas el alias.
3. ¿Por qué tu atributo `static` (si lo tienes) no debería ser de instancia, o viceversa?

### 4.6 Rúbrica de evaluación

**Tabla 2. Rúbrica de evaluación**

| Criterio | Peso (%) | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Nivel obtenido |
|---|---:|---|---|---|---|---:|
| 1. Clases propias del dominio que colaboran entre sí | 25 | Dos o más clases relacionadas, cohesivas y bien nombradas. | Clases correctas sin colaboración. | Una sola clase. | Sin clases del dominio. | |
| 2. Encapsulamiento e invariantes | 25 | Todos los atributos privados; invariantes y precondiciones validados con excepciones. | Atributos privados con validación parcial. | Atributos privados sin validación. | Atributos públicos. | |
| 3. Programa principal que evidencia el comportamiento | 25 | Demo con caso válido, inválido, alias y `==`. | Falta un caso. | Faltan dos casos. | No hay demo. | |
| 4. Comprensión de las referencias en memoria* | 25 | Explica y dibuja stack/heap correctamente, incluido `null`. | Explica con errores menores. | Explica de forma confusa. | No explica. | |

\* Agregado manual (el criterio no es cita literal del sílabo).

Nota final = suma de (`Peso` / 100 × `Puntos del nivel obtenido`) = ____ / 20.

Para usar la rúbrica con IA, solicita:

```text
Evalúa el PDF usando la rúbrica de la sesión (A=20, B=15, C=10, D=5).
Justifica cada nivel, verifica reloj y usuario visibles y coherencia con los commits.
Calcula la nota: suma de (Peso/100 × Puntos). Indica 2 fortalezas y 2 recomendaciones.
```

!!! note "Profundización (opcional, no evaluable)"
    **Autoboxing:** `Double pu = 4.5;` convierte automáticamente el `double` en un objeto `Double`. Compara `Integer a = 127, b = 127; a == b` (true, por caché) con `Integer c = 1000, d = 1000; c == d` (false): con objetos usa siempre `equals`. **Clases internas y anónimas:** prueba `Comparator<Producto> porPrecio = new Comparator<>() { public int compare(Producto x, Producto y) { return Double.compare(x.getPu(), y.getPu()); } };`; en S5 la reemplazarás por una lambda.

## 5. Cierre

Tiempo: 5 min.

**Resumen breve:** una clase describe atributos y métodos; un objeto es una instancia en el heap a la que llegas por referencias. El encapsulamiento (atributos privados + métodos que validan) garantiza invariantes; `static` pertenece a la clase y `String` es inmutable.

**Dinámica participativa:** "Verdadero o falso en memoria": el docente muestra líneas (`alias = leche`, `leche = null`) y la clase dibuja el heap en la pizarra.

**Metacognición:** ¿qué te sorprendió más del experimento con `alias`?

**Proyección:** en **S3** modelarás todo el dominio de MiMarket con tarjetas CRC y UML, y dejarás que **Lombok** escriba los *getters*, *setters*, `equals`, `hashCode` y `toString` que hoy escribiste a mano.

## Bibliografía

- Bloch, J. (2018). *Effective Java* (3.ª ed.). Addison-Wesley.
- Horstmann, C. S. (2024). *Core Java, Volume I: Fundamentals* (13.ª ed.). Oracle Press.
- Meyer, B. (1997). *Object-oriented software construction* (2.ª ed.). Prentice Hall.
- Oracle. (2023). *The Java Tutorials: Classes and objects*. https://docs.oracle.com/javase/tutorial/java/javaOO/
