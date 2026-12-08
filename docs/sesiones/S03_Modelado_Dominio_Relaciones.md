# S3 - Modelado del dominio y relaciones entre objetos

*Por: David Mamani Pari - 2027*

!!! quote "Para empezar"
    «Hágase todo decentemente y con orden» (1 Corintios 14:40, RVR1960). Un buen modelo pone orden antes de escribir código.

[🧩 Abrir la explicación interactiva de S3](../interactivo/s03/index.html){ .md-button .md-button--primary target=_blank }

## 1. Introducción

Tiempo: 20 min.

### 1.1 Presentación de la sesión

Ya sabes crear una clase. Pero un sistema de ventas no tiene una clase: tiene **decenas**, y lo difícil es decidir **cuáles**, **qué hace cada una** y **cómo se relacionan**. Hoy modelas MiMarket con tarjetas CRC y un diagrama de clases UML, y luego lo implementas usando `enum`, `record` y **Lombok**, que escribe por ti el código repetitivo de S2.

### 1.2 Índice

1. Análisis orientado a objetos con tarjetas CRC; responsabilidades, cohesión y acoplamiento.
2. Diagrama de clases UML: asociación, agregación, composición y dependencia; colecciones dentro del modelo.
3. Enumeraciones (`enum`) con atributos y métodos; `record`.
4. Identidad e igualdad (`equals` y `hashCode`) y representación textual (`toString`).
5. Lombok para reducir código repetitivo.

### 1.3 Propósito de aprendizaje

Al concluir la clase, estarás en condiciones de:

- **Identificar** las entidades del dominio con tarjetas CRC y **elaborar** su diagrama de clases UML.
- **Implementar** las relaciones entre entidades, los `enum` y los `record` del proyecto, y **comparar** `equals`/`hashCode`/`toString` escritos a mano con los generados por Lombok.

### 1.4 Producto de sesión

En `MiMarketConsola`: el modelo del dominio con Lombok (`Categoria`, `Marca`, `UnidMedida`, `Producto`, `Cliente`, `Proveedor`, `Perfil`, `Acceso`, `Usuario`), los `enum` `TipoProducto`, `TipoDocumento`, `Menus` y `TipoTab`, el `record` `ProductoResumen` y la nueva versión de `consola.DemoObjetos`. Además, el diagrama UML del dominio en el `README` del repositorio (Mermaid).

### 1.5 Metodología

**Tabla 1. Metodología de la sesión**

| Actividades a Realizar en el Periodo | Orientaciones generales (Orientaciones Metodológicas) | Material de estudio recomendado |
|---|---|---|
| Revisión previa individual | Lee el caso 1.6 y anota los sustantivos y verbos que encuentres. | Explicación interactiva de S3. |
| Clase presencial | Taller CRC en equipo, diagrama UML y refactorización con Lombok. | Pasos 3.1 a 3.7 de esta guía. |
| Evaluación formativa | Revisión cruzada de diagramas entre equipos. | Indicaciones de entrega (4.3), rúbrica de evaluación (4.6). |

### 1.6 Motivación de la sesión

#### 1.6.1 Caso: lo que cuenta doña Rosa

> "Vendo **productos** de varias **categorías** (abarrotes, lácteos, bebidas) y **marcas**. Unos se venden por **unidad** y otros por **kilo**. Algunos no son productos sino **servicios** (recargas). Cuando alguien compra, le doy **boleta** si tiene **DNI** o **factura** si tiene **RUC**. Mi sobrino me ayuda en caja: quiero que él solo pueda **vender** y yo pueda ver **reportes**. A mis **proveedores** les compro con factura."

**Preguntas de análisis**

**Activación de conocimientos previos**

1. Subraya los sustantivos del caso: ¿cuáles son candidatos a clase y cuáles a atributo?

**Comprensión**

1. "Unidad" y "kilo", ¿son clases distintas o valores de una misma clase?
2. "Producto o servicio" y "DNI o RUC": ¿qué tipo de dato representa mejor una lista cerrada de opciones?

### 1.7 Ubicación en el curso

- Unidad: U1 - Fundamentos de la Programación Orientada a Objetos.
- Producto del curso: SysVentas, sistema de ventas para un minimarket.
- Producto de unidad: aplicación de consola orientada a objetos con gestión de datos en memoria (`MiMarketConsola`).
- Avance del producto en esta sesión: modelo del dominio completo (las mismas clases que usará SysVentas hasta S16).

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
    class A,B done;
    class C today;
```

## 2. Explica

Tiempo: 25 min.

### 2.1 Arquitectura de la sesión

**Figura 2. Diagrama de clases del dominio de MiMarket (U1)**

```mermaid
classDiagram
    direction LR
    class TipoProducto {
        <<enumeration>>
        PRODUCTO
        PREPARADO
        SERVICIO
        -String descripcion
    }
    class TipoDocumento {
        <<enumeration>>
        DNI
        CE
        RUC
        PASAPORTE
    }
    class Producto {
        -Long idProducto
        -String nombre
        -Double pu
        -Double stock
    }
    class Categoria {
        -Long idCategoria
        -String nombre
    }
    class Marca {
        -Long idMarca
        -String nombre
    }
    class UnidMedida {
        -Long idUnidad
        -String nombreMedida
    }
    class Cliente {
        -String dniruc
        -String nombres
    }
    class Usuario {
        -Long idUsuario
        -String usuario
        -String clave
    }
    class Perfil {
        -Long idPerfil
        -String nombre
    }
    class Acceso {
        -String idAcceso
        -String urlAcceso
    }
    class ProductoResumen {
        <<record>>
        Long id
        String nombre
        double pu
        double stock
        +valorInventario() double
    }
    Producto --> "1" Categoria : asociación
    Producto --> "1" Marca
    Producto --> "1" UnidMedida
    Producto --> TipoProducto
    Cliente --> TipoDocumento
    Usuario --> "1" Perfil
    Perfil o-- "*" Acceso : agregación
    ProductoResumen ..> Producto : se construye desde
```

Lectura del diagrama: las flechas sólidas son **asociaciones** (un producto conoce su categoría, marca y unidad). El rombo vacío entre `Perfil` y `Acceso` es **agregación**: un perfil agrupa accesos que existen por sí mismos. La línea punteada es **dependencia**. En S4 aparecerá la **composición** (rombo lleno): una venta y su detalle.

### 2.2 Tarjetas CRC: clase, responsabilidad, colaboradores

Una tarjeta **CRC** (*Class-Responsibility-Collaborator*) tiene tres partes: el nombre de la clase, lo que **sabe y hace** (responsabilidades) y con quién **colabora**.

**Tabla 2. Tarjetas CRC de MiMarket**

| Clase | Responsabilidades | Colaboradores |
|---|---|---|
| `Producto` | Conocer su nombre, precio, stock y tipo. | `Categoria`, `Marca`, `UnidMedida` |
| `Categoria` | Conocer su nombre. | — |
| `Cliente` | Conocer su documento, nombres y dirección. | `TipoDocumento` |
| `Usuario` | Conocer su usuario, clave y estado. | `Perfil` |
| `Perfil` | Agrupar los accesos permitidos. | `Acceso` |
| `Venta` (S4) | Conocer su cliente, fecha y detalle; calcular su total. | `Cliente`, `VentaDetalle`, `Usuario` |

- **Cohesión alta**: cada clase hace **una** cosa bien (`Categoria` no calcula totales).
- **Acoplamiento bajo**: cada clase conoce a **pocas** otras. `Categoria` no conoce a `Producto`; solo al revés.

### 2.3 Tipos de relación y colecciones en el modelo

| Relación | UML | En Java | Ejemplo MiMarket |
|---|---|---|---|
| Asociación | `A --> B` | atributo de tipo `B` | `Producto.idCategoria` |
| Agregación | `A o-- B` | `List<B>` cuyos elementos viven solos | `Perfil.accesos` |
| Composición | `A *-- B` | `List<B>` que nace y muere con `A` | `Venta.detalleVenta` (S4) |
| Dependencia | `A ..> B` | `B` aparece como parámetro o variable local | `DemoObjetos` usa `Producto` |

!!! note "¿Por qué los atributos se llaman `idCategoria` si guardan un objeto?"
    Es una convención heredada de la base de datos (columna `id_categoria`, S9). En Java el atributo `idCategoria` guarda el **objeto** `Categoria` completo, no solo su número. Lo mantenemos así porque es el nombre que usa SysVentas en todas las capas.

### 2.4 `enum` y `record`

- Un **`enum`** es una lista **cerrada** de constantes que además pueden tener atributos y métodos: `TipoProducto.SERVICIO.getDescripcion()` devuelve `"Servicio"`. Usar `enum` en lugar de `String` evita errores como `"servisio"`.
- Un **`record`** es una clase **inmutable** para transportar datos: `record ProductoResumen(Long id, String nombre, double pu, double stock)` genera constructor, *getters* (`nombre()`), `equals`, `hashCode` y `toString`. Su **constructor compacto** valida sin repetir asignaciones.

### 2.5 Igualdad, `toString` y Lombok

- `==` compara **referencias** (¿es el mismo objeto?). `equals` compara **contenido** (¿representan lo mismo?).
- Si sobrescribes `equals` debes sobrescribir `hashCode` (contrato de Java): dos objetos iguales deben tener el mismo `hashCode`; si no, un `HashSet` o `HashMap` fallará.
- **Lombok** genera ese código al compilar mediante anotaciones:

| Anotación | Genera |
|---|---|
| `@Getter` / `@Setter` | *getters* / *setters* |
| `@ToString` | `toString()` |
| `@EqualsAndHashCode` | `equals()` y `hashCode()` |
| `@Data` | todo lo anterior + constructor de atributos `final` |
| `@NoArgsConstructor` / `@AllArgsConstructor` | constructor vacío / con todos los atributos |
| `@Builder` | patrón Builder: `Producto.builder().nombre("...").build()` |

!!! warning "Decisión de diseño"
    Al pasar a Lombok, `Producto` deja de validar en sus *setters* (los genera Lombok). Las reglas no desaparecen: en **S5** las verificará el servicio y en **S10** las anotaciones de validación (`@Positive`, `@NotBlank`). Es un compromiso habitual en aplicaciones por capas.

## 3. Aplica: actividad práctica guiada

Tiempo: 2h.

**Actividad:** modelar el dominio con CRC y UML e implementarlo con `enum`, `record` y Lombok (Producto de la sesión en 1.4).

**Propósito de la actividad:** dejar listo el modelo que usarás en las tres unidades.

**Orientaciones metodológicas:** los pasos 3.2 y 3.3 se hacen en equipo con papel o pizarra; el resto, cada uno en su computadora.

**Actividades para realizar:**

- **3.1** Verificar el punto de partida.
- **3.2** Taller CRC.
- **3.3** Diagrama de clases UML en el README.
- **3.4** Crear los `enum`.
- **3.5** Refactorizar el modelo con Lombok.
- **3.6** Crear el `record` `ProductoResumen`.
- **3.7** Comparar a mano vs. Lombok con `DemoObjetos`.

### 3.1 Verificar el punto de partida

- [ ] `main` tiene S2 integrado. Crea la rama `s03-modelo`.
- [ ] En IntelliJ instala el plugin **Lombok** si no aparece (*Settings → Plugins*) y activa *Settings → Build → Compiler → Annotation Processors → Enable annotation processing*.
- [ ] Confirma que tu `pom.xml` tiene la dependencia y el `annotationProcessorPaths` de Lombok (lo dejaste en S1).

**Producto del paso:** rama creada y Lombok habilitado.

### 3.2 Taller CRC

- [ ] En equipo, escriban una tarjeta por cada sustantivo importante del caso 1.6 (usen la Tabla 2 como guía).
- [ ] Jueguen un escenario: "Doña Rosa vende 2 leches a un cliente con DNI". Cada integrante "es" una tarjeta y dice qué sabe o hace. Si nadie puede responder algo, falta una responsabilidad o una clase.

**Producto del paso:** foto de las tarjetas CRC.

### 3.3 Diagrama de clases UML en el README

- [ ] En el `README.md` del repositorio pega el diagrama de la Figura 2 (GitHub dibuja Mermaid automáticamente) y ajústalo a lo que decidieron en el taller:

````markdown
## Modelo del dominio

```mermaid
classDiagram
    Producto --> "1" Categoria
    Producto --> "1" Marca
    Perfil o-- "*" Acceso
```
````

**Producto del paso:** el diagrama se ve en la página del repositorio en GitHub.

### 3.4 Crear los `enum`

- [ ] Crea el paquete `pe.edu.upeu.sysventas.enums` con estos cuatro archivos:

```java title="src/main/java/pe/edu/upeu/sysventas/enums/TipoProducto.java"
package pe.edu.upeu.sysventas.enums;

import lombok.Getter;

@Getter
public enum TipoProducto {
    PRODUCTO("Producto"),
    PREPARADO("Preparado"),
    SERVICIO("Servicio");

    String descripcion;

    TipoProducto(String descripcion){
        this.descripcion=descripcion;
    }

}
```
```java title="src/main/java/pe/edu/upeu/sysventas/enums/TipoDocumento.java"
package pe.edu.upeu.sysventas.enums;

public enum TipoDocumento {
    DNI,
    CE,
    RUC,
    PASAPORTE
}
```
```java title="src/main/java/pe/edu/upeu/sysventas/enums/Menus.java"
package pe.edu.upeu.sysventas.enums;

public enum Menus {
    PRINCIPAL,
    VENTAS,
    COMPRAS,
    CLIENTES,
    PRODUCTOS,
    USUARIOS
}
```
```java title="src/main/java/pe/edu/upeu/sysventas/enums/TipoTab.java"
package pe.edu.upeu.sysventas.enums;

public enum TipoTab {
    INTERNO,
    EXTERNO
}
```

`TipoProducto` tiene un atributo (`descripcion`), un constructor (siempre privado en un `enum`) y `@Getter` de Lombok genera `getDescripcion()`.

**Producto del paso:** paquete `enums` compilando.

### 3.5 Refactorizar el modelo con Lombok

- [ ] **Reemplaza** `Categoria` y `Producto` de S2 por estas versiones y crea las demás clases en `model`:

```java title="src/main/java/pe/edu/upeu/sysventas/model/Categoria.java"
package pe.edu.upeu.sysventas.model;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Categoria {
    private Long idCategoria;
    private String nombre;
}
```
```java title="src/main/java/pe/edu/upeu/sysventas/model/Marca.java"
package pe.edu.upeu.sysventas.model;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Marca {
    private Long idMarca;

    private String nombre;
}
```
```java title="src/main/java/pe/edu/upeu/sysventas/model/UnidMedida.java"
package pe.edu.upeu.sysventas.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UnidMedida {

    private Long idUnidad;
    private String nombreMedida;
}
```
```java title="src/main/java/pe/edu/upeu/sysventas/model/Producto.java"
package pe.edu.upeu.sysventas.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.edu.upeu.sysventas.enums.TipoProducto;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Producto {
    private Long idProducto;
    private String nombre;
    private TipoProducto tipoProducto;
    private Double pu;          // precio unitario actual
    private Double puold;       // precio unitario anterior
    private Double utilidad;
    private Double stock;
    private Double stockold;
    private Categoria idCategoria;   // asociación: el producto "conoce" su categoría
    private Marca idMarca;
    private UnidMedida idUnidad;
}
```
```java title="src/main/java/pe/edu/upeu/sysventas/model/Cliente.java"
package pe.edu.upeu.sysventas.model;

import lombok.Builder;
import lombok.Data;
import pe.edu.upeu.sysventas.enums.TipoDocumento;


@Builder
@Data
public class Cliente {
    String dniruc;
    String nombres;
    String repLegal;
    String direccion;
    TipoDocumento tipoDocumento;
}
```
```java title="src/main/java/pe/edu/upeu/sysventas/model/Proveedor.java"
package pe.edu.upeu.sysventas.model;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Proveedor {
    private Long idProveedor;
    private String dniruc;
    private String nombresRaso;
    private String tipoDoc;
    private String celular;
    private String email;
    private String direccion;
}
```
```java title="src/main/java/pe/edu/upeu/sysventas/model/Acceso.java"
package pe.edu.upeu.sysventas.model;

import lombok.Getter;
import lombok.Setter;
import pe.edu.upeu.sysventas.enums.Menus;
import pe.edu.upeu.sysventas.enums.TipoTab;

@Getter
@Setter
public class Acceso {
    String idAcceso;
    String urlAcceso;
    String menuItemNombre;
    Menus menuNombre;
    TipoTab nombreTab;
}
```
```java title="src/main/java/pe/edu/upeu/sysventas/model/Perfil.java"
package pe.edu.upeu.sysventas.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Builder
@Getter
@Setter
public class Perfil {
    Long idPerfil;
    String nombre;
    String codigo;
    List<Acceso> accesos; //Agregacion
}
```
```java title="src/main/java/pe/edu/upeu/sysventas/model/Usuario.java"
package pe.edu.upeu.sysventas.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {
    private Long idUsuario;
    private String usuario;
    private String clave;
    private Perfil idPerfil;
    private String estado;
}
```

Compara `Producto`: de unas 80 líneas en S2 pasa a 25. Lo que "desapareció" sigue existiendo en el `.class`: compruébalo con *Navigate → File Structure* (Ctrl+F12) en IntelliJ.

**Producto del paso:** `mvn -q compile` sin errores.

**Error frecuente:** `cannot find symbol: method builder()` o `getNombre()`: el procesamiento de anotaciones está desactivado o falta `annotationProcessorPaths` en el `pom.xml` (paso 3.1).

### 3.6 Crear el `record` `ProductoResumen`

- [ ] Crea el paquete `pe.edu.upeu.sysventas.consola.dto` y el record:

```java title="src/main/java/pe/edu/upeu/sysventas/consola/dto/ProductoResumen.java"
package pe.edu.upeu.sysventas.consola.dto;

/**
 * Record: clase inmutable para transportar datos. El compilador genera el constructor,
 * los "getters" (nombre(), pu()...), equals, hashCode y toString.
 */
public record ProductoResumen(Long id, String nombre, double pu, double stock)
        implements Comparable<ProductoResumen> {

    /** Constructor compacto: valida sin escribir las asignaciones (las agrega el compilador). */
    public ProductoResumen {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (pu < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo");
        }
    }

    /** Método propio del record. */
    public double valorInventario() {
        return pu * stock;
    }

    /** Orden natural: alfabético por nombre. */
    @Override
    public int compareTo(ProductoResumen otro) {
        return this.nombre.compareToIgnoreCase(otro.nombre);
    }
}
```

El constructor compacto `public ProductoResumen { ... }` valida y el compilador agrega las asignaciones. Implementa `Comparable` para tener un **orden natural** (alfabético): lo usarás en S5.

**Producto del paso:** el record compila.

### 3.7 Comparar a mano vs. Lombok con `DemoObjetos`

- [ ] **Reemplaza** `consola/DemoObjetos.java` por esta versión:

```java title="src/main/java/pe/edu/upeu/sysventas/consola/DemoObjetos.java"
package pe.edu.upeu.sysventas.consola;

import pe.edu.upeu.sysventas.enums.TipoProducto;
import pe.edu.upeu.sysventas.model.Categoria;
import pe.edu.upeu.sysventas.model.Producto;

/** S3: el mismo experimento de S2, ahora con las clases generadas por Lombok. */
public class DemoObjetos {
    public static void main(String[] args) {
        Categoria lacteos = new Categoria(3L, "Lácteos");

        Producto leche = Producto.builder()          // patrón Builder generado por @Builder
                .idProducto(1L)
                .nombre("Leche Gloria 1 L")
                .tipoProducto(TipoProducto.PRODUCTO)
                .pu(4.50).stock(24.0)
                .idCategoria(lacteos)
                .build();

        Producto otraReferencia = leche;             // alias: dos variables, UN objeto en el heap
        otraReferencia.setPu(4.80);
        System.out.println("Precio visto desde 'leche': " + leche.getPu());

        Producto copia = Producto.builder().idProducto(1L).nombre("Leche Gloria 1 L")
                .tipoProducto(TipoProducto.PRODUCTO).pu(4.80).stock(24.0).idCategoria(lacteos).build();
        System.out.println("leche == copia      -> " + (leche == copia));      // false: distintos objetos
        System.out.println("leche.equals(copia) -> " + leche.equals(copia));  // true: @Data compara campos

        System.out.println(leche);                   // toString() generado
        System.out.println("Categoría: " + leche.getIdCategoria().getNombre()); // navegación entre objetos

        for (TipoProducto tp : TipoProducto.values()) {   // enum con atributo
            System.out.println(tp.name() + " -> " + tp.getDescripcion());
        }
    }
}
```

- [ ] Ejecútalo. Salida esperada:

```text
Precio visto desde 'leche': 4.8
leche == copia      -> false
leche.equals(copia) -> true
Producto(idProducto=1, nombre=Leche Gloria 1 L, tipoProducto=PRODUCTO, pu=4.8, puold=null, utilidad=null, stock=24.0, stockold=null, idCategoria=Categoria(idCategoria=3, nombre=Lácteos), idMarca=null, idUnidad=null)
Categoría: Lácteos
PRODUCTO -> Producto
PREPARADO -> Preparado
SERVICIO -> Servicio
```

- [ ] Agrega estas líneas al final de `main` y explica el resultado en tu informe:

```java
java.util.Set<Producto> conjunto = new java.util.HashSet<>();
conjunto.add(leche);
conjunto.add(copia);
System.out.println("Elementos en el Set: " + conjunto.size());   // 1: equals/hashCode dicen que son iguales

ProductoResumen r = new ProductoResumen(1L, "Leche", 4.8, 24);
System.out.println(r + " · valor = " + r.valorInventario());
// new ProductoResumen(2L, "", 1, 1);   // descomenta: IllegalArgumentException del constructor compacto
```

**Producto del paso:** salida correcta y explicación de por qué el `Set` tiene un solo elemento.

**Evidencia de aprendizaje:** modelo con Lombok, `enum` y `record` compilando, diagrama UML en el README coherente con el código (refleja el 1.4).

### 🆘 ¿Te atascaste?

| Síntoma | Causa probable | Solución |
|---|---|---|
| IntelliJ subraya en rojo `getNombre()` pero Maven compila | Falta el plugin Lombok en el IDE. | Instálalo y reinicia. |
| `variable idProducto not initialized in the default constructor` | Mezclaste `final` con `@NoArgsConstructor`. | No uses `final` en entidades con constructor vacío. |
| `StackOverflowError` en `toString()` | Dos clases se referencian mutuamente y ambas imprimen a la otra. | `@ToString.Exclude` en uno de los lados (lo verás en S4 con `VentaDetalle`). |
| El diagrama Mermaid no se dibuja en GitHub | Falta la cerca ```` ```mermaid ```` o hay un error de sintaxis. | Pruébalo en [mermaid.live](https://mermaid.live). |

### 🏆 Retos por niveles

=== "🥉 Básico"
    Agrega al `enum TipoDocumento` un atributo `longitud` (8 para DNI, 11 para RUC...) y un método `boolean esValido(String numero)`.

    ??? success "Solución"
        ```java
        public enum TipoDocumento {
            DNI(8), CE(9), RUC(11), PASAPORTE(12);
            private final int longitud;
            TipoDocumento(int longitud) { this.longitud = longitud; }
            public boolean esValido(String numero) {
                return numero != null && numero.length() == longitud && numero.chars().allMatch(Character::isDigit);
            }
        }
        ```
        Ojo: si lo integras al proyecto, todo el código que usa `TipoDocumento` sigue funcionando.

=== "🥈 Intermedio"
    Escribe a mano `equals` y `hashCode` de la `Categoria` de S2 (usa `Objects.equals` y `Objects.hash`) y compáralos con los de Lombok usando *Delombok* (*Refactor → Delombok*).

    ??? tip "Pista"
        ```java
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Categoria c)) return false;
            return Objects.equals(idCategoria, c.idCategoria) && Objects.equals(nombre, c.nombre);
        }
        @Override public int hashCode() { return Objects.hash(idCategoria, nombre); }
        ```

=== "🥇 Avanzado"
    `@Data` compara **todos** los campos. Para entidades con identificador suele preferirse comparar solo el `id`. Cambia `Producto` para que dos productos sean iguales si tienen el mismo `idProducto`, y justifica cuándo es mejor cada enfoque.

    ??? success "Solución"
        ```java
        @Data
        @EqualsAndHashCode(onlyExplicitlyIncluded = true)
        public class Producto {
            @EqualsAndHashCode.Include
            private Long idProducto;
            // ...
        }
        ```
        Por identidad (id): dos versiones del mismo producto con distinto precio son "el mismo". Por valor (todos los campos): útil para objetos que **son** su valor, como un `record`.

### ✅ Autoevaluación

??? question "1. ¿Qué diferencia a la agregación de la composición?"
    En la composición la parte **no existe sin el todo** (el detalle de una venta); en la agregación las partes existen por sí mismas (un acceso puede pertenecer a varios perfiles).

??? question "2. ¿Por qué `TipoProducto` es `enum` y `Categoria` es clase?"
    Los tipos de producto son una lista cerrada que define el programador; las categorías las crea el usuario y cambian con el tiempo (se guardarán en la base de datos).

??? question "3. Si sobrescribes `equals` y no `hashCode`, ¿qué falla?"
    Las colecciones con *hash* (`HashSet`, `HashMap`): dos objetos "iguales" caerían en posiciones distintas y se duplicarían.

??? question "4. ¿Qué genera `@Data`?"
    *Getters*, *setters*, `toString`, `equals`, `hashCode` y un constructor para los atributos `final`.

??? question "5. ¿Se puede cambiar el `nombre` de un `ProductoResumen` después de crearlo?"
    No. Los componentes de un `record` son `final` y no tiene *setters*.

## 4. Crea: actividad autónoma

Tiempo: 3h fuera del aula.

### 4.1 Actividad

1. Completa las tarjetas CRC y el diagrama UML de tu dominio (mínimo 6 clases, un `enum`, una agregación y una asociación con multiplicidad).
2. Implementa en tu proyecto las clases del diagrama con Lombok, un `enum` con atributo y un `record` con constructor compacto.
3. Escribe una tabla comparando, para una clase, `equals`/`hashCode`/`toString` a mano vs. Lombok (líneas de código, riesgos, cuándo usar cada uno).
4. Verifica que el diagrama del README coincide con el código.

### 4.2 Propósito

Que el modelo de tu dominio sea explícito, coherente con el código y justificado.

Esta actividad autónoma se desarrolla sobre el proyecto de fin de curso del equipo. El producto de la unidad se construye por acumulación de los avances de cada sesión; por eso, la evidencia de esta sesión debe incorporarse a la documentación del proyecto.

### 4.3 Indicaciones

Entrega un PDF con el siguiente nombre:

```text
S03_Equipo##_ApellidoNombre.pdf
```

Cada captura de pantalla del informe debe mostrar, sin recortar, el reloj del sistema (fecha y hora) y tu usuario o foto de perfil (Windows, IntelliJ o navegador) visibles en pantalla.

#### 4.3.1 Estructura del informe

**Datos del estudiante:** nombre, equipo, sesión, rol o aporte realizado, link de GitHub.

**Evidencia técnica:** capturas con una breve explicación, organizadas en los mismos bloques de la rúbrica (4.6).

**Error o hallazgo:** un error real diagnosticado.

**Reflexión técnica breve** (5 a 8 líneas):

```text
¿Qué relación de tu modelo te costó clasificar (asociación, agregación o composición) y por qué elegiste la que elegiste?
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
- Hay tarjetas CRC y un diagrama UML con al menos 6 clases, un `enum`, una agregación y multiplicidades.
- El código implementa el diagrama con Lombok, un `enum` con atributo y un `record`.
- Cada captura muestra reloj y usuario o perfil; las fechas son coherentes con los commits de GitHub.
- Incluye un error o hallazgo, la reflexión y el Anexo de feedback.

### 4.5 Preguntas de defensa

1. Señala en el diagrama una composición o agregación y muéstrala en el código.
2. ¿Qué imprime `a.equals(b)` y `a == b` para dos objetos tuyos con los mismos datos? ¿Por qué?
3. ¿Qué responsabilidad le quitarías a tu clase con menor cohesión?

### 4.6 Rúbrica de evaluación

**Tabla 3. Rúbrica de evaluación**

| Criterio | Peso (%) | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Nivel obtenido |
|---|---:|---|---|---|---|---:|
| 1. Identificación de entidades con tarjetas CRC | 25 | Tarjetas completas, cohesivas y validadas con un escenario. | Tarjetas completas sin escenario. | Tarjetas incompletas. | Sin tarjetas. | |
| 2. Diagrama de clases UML coherente con el código | 25 | Diagrama completo, con multiplicidades y 100 % coherente. | Coherente con omisiones menores. | Diferencias importantes con el código. | Sin diagrama. | |
| 3. Implementación de relaciones, `enum` y `record` | 25 | Relaciones, `enum` con atributos y `record` validado, compilando. | Falta un elemento. | Faltan dos elementos. | No compila. | |
| 4. Comparación de `equals`, `hashCode` y `toString` a mano vs. Lombok | 25 | Comparación argumentada con evidencia (Set/Map). | Comparación sin evidencia. | Comparación superficial. | No compara. | |

Nota final = suma de (`Peso` / 100 × `Puntos del nivel obtenido`) = ____ / 20.

Para usar la rúbrica con IA, solicita:

```text
Evalúa el PDF usando la rúbrica de la sesión (A=20, B=15, C=10, D=5).
Justifica cada nivel, verifica reloj y usuario visibles y coherencia con los commits.
Calcula la nota: suma de (Peso/100 × Puntos). Indica 2 fortalezas y 2 recomendaciones.
```

## 5. Cierre

Tiempo: 5 min.

**Resumen breve:** las tarjetas CRC te ayudan a descubrir clases y responsabilidades; UML las comunica. Las relaciones (asociación, agregación, composición, dependencia) se traducen en atributos y colecciones. `enum` modela listas cerradas, `record` datos inmutables y Lombok genera el código repetitivo, incluidos `equals`/`hashCode`, que deben ir siempre juntos.

**Dinámica participativa:** "Relación relámpago": el docente nombra dos clases y cada equipo levanta una tarjeta: asociación, agregación, composición o dependencia.

**Metacognición:** ¿en qué se parece tu diagrama inicial al final del taller? ¿Qué cambió?

**Proyección:** en **S4** construirás jerarquías: `Venta` y `Compra` heredarán de `DocumentoComercial`, y las formas de pago serán una jerarquía **sellada** con polimorfismo.

## Bibliografía

- Beck, K., & Cunningham, W. (1989). A laboratory for teaching object-oriented thinking. *ACM SIGPLAN Notices, 24*(10), 1–6.
- Bloch, J. (2018). *Effective Java* (3.ª ed.). Addison-Wesley. (Ítems 10 y 11: `equals` y `hashCode`).
- Fowler, M. (2003). *UML distilled* (3.ª ed.). Addison-Wesley.
- Project Lombok. (2025). *Features*. https://projectlombok.org/features/
