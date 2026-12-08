# S1 - Entorno de desarrollo Java y repaso de fundamentos

*Por: David Mamani Pari - 2027*

!!! quote "Para empezar"
    «Todo lo que te viniere a la mano para hacer, hazlo según tus fuerzas» (Eclesiastés 9:10, RVR1960). Hoy preparas tus herramientas; un buen comienzo ahorra semanas de problemas.

[🧩 Abrir la explicación interactiva de S1](../interactivo/s01/index.html){ .md-button .md-button--primary target=_blank } [📦 Recursos del proyecto](../recursos/sysventas-recursos.zip){ .md-button }

## 1. Introducción

Tiempo: 20 min.

### 1.1 Presentación de la sesión

Doña Rosa tiene un minimarket en el barrio: **MiMarket**. Anota sus productos en un cuaderno con columnas (código, nombre, precio, stock) y cada noche suma a mano lo vendido. Cuando borra un producto se le "corren" las filas y el precio de la leche termina al lado del arroz. Durante este curso vas a construir, paso a paso, el sistema que la ayudará: **SysVentas**. Hoy preparas el taller (las herramientas) y repasas lo que ya sabes de programación con un primer programa de consola que, a propósito, sufre el mismo problema que el cuaderno de doña Rosa.

### 1.2 Índice

1. Paradigmas de programación y ecosistema Java (JDK 21 LTS, JVM, bytecode).
2. Herramientas: IDE, Maven y Git/GitHub con ramas y pull requests.
3. Estructuras de control, métodos y varargs.
4. Arreglos, matrices y colecciones dinámicas; limitaciones de las listas paralelas.
5. Depuración con el IDE, convenciones de código y Javadoc.

### 1.3 Propósito de aprendizaje

Al concluir la clase, estarás en condiciones de:

- **Configurar y verificar** el JDK 21, el IDE, Maven y un repositorio en GitHub con ramas y *pull requests*.
- **Desarrollar y depurar** un programa de consola con menú, métodos, arreglos, matrices y colecciones dinámicas, y **explicar** por qué las listas paralelas motivan el uso de objetos.

### 1.4 Producto de sesión

Proyecto Maven `MiMarketConsola` publicado en GitHub (rama `s01-repaso` integrada a `main` mediante *pull request*) con la clase `repaso.RepasoFundamentos`: menú de consola con `do-while` + `switch`, arreglos paralelos, una matriz de ventas semanales, un método *varargs*, una colección `ArrayList` y documentación Javadoc.

### 1.5 Metodología

**Tabla 1. Metodología de la sesión**

| Actividades a Realizar en el Periodo | Orientaciones generales (Orientaciones Metodológicas) | Material de estudio recomendado |
|---|---|---|
| Revisión previa individual | Instala JDK 21, IntelliJ IDEA y Git siguiendo el paso 3.1 antes de clase; crea tu cuenta de GitHub. | Paso 3.1 de esta guía; explicación interactiva de S1. |
| Clase presencial | Verificación del entorno, creación del proyecto, repaso guiado y depuración. | Pasos 3.1 a 3.7 de esta guía. |
| Evaluación formativa | Quiz de la explicación interactiva y revisión de tu *pull request*. | Indicaciones de entrega (4.3), rúbrica de evaluación (4.6). |

### 1.6 Motivación de la sesión

#### 1.6.1 Caso: el cuaderno que se desalinea

Doña Rosa lleva cuatro columnas en su cuaderno. Un día el proveedor deja de traer "Arroz Costeño" y ella tacha esa fila en la columna de nombres y en la de precios... pero se olvida de la columna de stock. Desde ese día el sistema "dice" que hay 50 litros de aceite cuando en realidad hay 12. Nadie se equivocó al sumar: el problema es **cómo están organizados los datos**.

**Preguntas de análisis**

**Activación de conocimientos previos**

1. ¿Qué estructura de datos usarías para guardar 100 precios? ¿Y si mañana son 101?

**Comprensión**

1. ¿Por qué cuatro arreglos "paralelos" son frágiles cuando eliminas un elemento?
2. Si un producto fuera **una sola cosa** que guarda su código, nombre, precio y stock juntos, ¿podría desalinearse?

### 1.7 Ubicación en el curso

- Unidad: U1 - Fundamentos de la Programación Orientada a Objetos.
- Producto del curso: SysVentas, sistema funcional orientado a objetos para el proceso de ventas de un minimarket.
- Producto de unidad: aplicación de consola orientada a objetos con gestión de datos en memoria (`MiMarketConsola`).
- Avance del producto en esta sesión: entorno listo, repositorio creado y primer programa de consola (sin objetos todavía).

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
    class A today;
```

## 2. Explica

Tiempo: 25 min.

### 2.1 Arquitectura de la sesión

**Figura 2. Del código fuente a la ejecución, y del equipo a GitHub**

```mermaid
flowchart LR
    subgraph Equipo["Tu computadora"]
        SRC["RepasoFundamentos.java<br/>(código fuente)"] -->|javac / Maven| BC["RepasoFundamentos.class<br/>(bytecode)"]
        BC -->|java| JVM["JVM<br/>(ejecuta en Windows, Linux o macOS)"]
        IDE["IntelliJ IDEA<br/>editor + depurador"] -.-> SRC
        GIT["Git local<br/>commits y ramas"] -.-> SRC
    end
    GIT -->|git push| GH["GitHub<br/>repositorio remoto + pull requests"]
```

Lectura del diagrama: escribes `.java` en el IDE; el compilador (`javac`, invocado por Maven) lo traduce a **bytecode** (`.class`), que la **JVM** ejecuta en cualquier sistema operativo ("escribe una vez, ejecuta en todas partes"). Git guarda la historia de tus cambios y GitHub la comparte con tu equipo.

### 2.2 Paradigmas y ecosistema Java

Un **paradigma** es una forma de organizar un programa. En el **imperativo/estructurado** piensas en pasos y datos sueltos (variables, arreglos). En el **orientado a objetos** piensas en *cosas* del problema (producto, venta, cliente) que **guardan sus datos y saben hacer cosas**. Java es un lenguaje orientado a objetos que también permite estilo funcional (lambdas, S5).

| Pieza | Qué es | Comando para verificarla |
|---|---|---|
| **JDK 21 LTS** | Kit de desarrollo: compilador `javac`, JVM y librerías. LTS = soporte de largo plazo. | `java -version` |
| **JVM** | Máquina virtual que ejecuta bytecode. | (viene con el JDK) |
| **Maven** | Construye el proyecto y descarga librerías (dependencias) según `pom.xml`. | `mvn -v` (o el Maven integrado del IDE) |
| **Git** | Control de versiones local: commits, ramas. | `git --version` |
| **GitHub** | Repositorio remoto, *pull requests* y revisión de código. | Navegador |

### 2.3 Estructuras de control, métodos y varargs

- **Selección**: `if/else` y `switch`. Desde Java 14 el `switch` con flechas (`case 1 -> ...`) no necesita `break`.
- **Repetición**: `for`, `while` y `do-while` (este último ejecuta al menos una vez: ideal para menús).
- **Métodos**: agrupan pasos con un nombre (`listarProductos()`). La **sobrecarga** permite varios métodos con el mismo nombre y distintos parámetros (`quitar(String[] ...)` y `quitar(double[] ...)`).
- **Varargs**: `sumar(double... montos)` acepta 0, 1 o muchos argumentos; dentro del método `montos` es un `double[]`.

### 2.4 Arreglos, matrices y colecciones dinámicas

- Un **arreglo** (`double[] precios`) tiene tamaño fijo: para "eliminar" hay que crear otro más pequeño y copiar.
- Una **matriz** (`int[][] ventasSemana`) es un arreglo de arreglos: filas = productos, columnas = días.
- Una **colección dinámica** (`ArrayList<String>`) crece y decrece sola (`add`, `remove`).
- **Listas paralelas**: varios arreglos donde la posición `i` describe la misma entidad. Son frágiles: cada operación debe repetirse en todos los arreglos. **Esta fragilidad es la motivación de la POO**: en S2 un `Producto` guardará juntos su nombre, precio y stock.

### 2.5 Depuración, convenciones y Javadoc

- **Depurar** = ejecutar paso a paso: *breakpoint* (punto de parada), *Step Over* (F8), *Step Into* (F7), *Resume* (F9) y la ventana *Variables*.
- **Convenciones**: clases en `PascalCase` (`RepasoFundamentos`), métodos y variables en `camelCase` (`listarProductos`), constantes en `MAYUSCULAS`, paquetes en minúsculas (`pe.edu.upeu.sysventas`).
- **Javadoc**: comentarios `/** ... */` con etiquetas `@param`, `@return`, `@author`; el IDE los muestra al pasar el mouse.

## 3. Aplica: actividad práctica guiada

Tiempo: 2h.

**Actividad:** preparar el entorno y construir el programa de repaso `RepasoFundamentos` (Producto de la sesión en 1.4).

**Propósito de la actividad:** que tu entorno quede listo para todo el curso y que veas, con tus propios ojos, por qué los datos sueltos se desordenan.

**Orientaciones metodológicas:** trabaja en tu computadora; tu compañero de equipo revisa tu *pull request*. Marca cada casilla al terminar.

**Actividades para realizar:**

- **3.1** Verificar el punto de partida (instalaciones).
- **3.2** Crear el repositorio y la rama de la sesión.
- **3.3** Crear el proyecto Maven `MiMarketConsola`.
- **3.4** Escribir el repaso con listas paralelas.
- **3.5** Ejecutar el menú y provocar el error de alineación.
- **3.6** Depurar con *breakpoints*.
- **3.7** Generar Javadoc, hacer commit y abrir el *pull request*.

### 3.1 Verificar el punto de partida

- [ ] Instala **JDK 21** (Eclipse Temurin 21 LTS: [adoptium.net](https://adoptium.net/)). En Windows marca "Set JAVA_HOME".
- [ ] Instala **IntelliJ IDEA Community** ([jetbrains.com/idea](https://www.jetbrains.com/idea/download/)). Trae Maven integrado.
- [ ] Instala **Git** ([git-scm.com](https://git-scm.com/)) y configura tu identidad.
- [ ] Crea (o usa) tu cuenta de **GitHub**.

Abre una terminal (PowerShell, Terminal o la terminal del IDE) y verifica:

```powershell
java -version
git --version
git config --global user.name "Tu Nombre Apellido"
git config --global user.email "tu-correo@upeu.edu.pe"
```

**Producto del paso:** `java -version` muestra `21.x` y `git --version` responde.

!!! tip "Punto de control"
    Si `java -version` muestra 1.8 u otra versión, tienes otro JDK primero en el `PATH`. En IntelliJ, de todas formas, el JDK del proyecto se elige en *File → Project Structure → SDK*.

**Error frecuente:** `'java' no se reconoce como un comando interno`: el JDK no está en el `PATH`; reinstala marcando "Add to PATH" o reinicia la terminal.

### 3.2 Crear el repositorio y la rama de la sesión

- [ ] En GitHub crea el repositorio **`mimarket-equipoNN`** (público o privado, con `README`).
- [ ] Agrega a tu compañero como colaborador (*Settings → Collaborators*).
- [ ] Clónalo y crea la rama de la sesión:

```powershell
git clone https://github.com/TU_USUARIO/mimarket-equipoNN.git
cd mimarket-equipoNN
git switch -c s01-repaso
```

!!! info "Flujo de trabajo de todo el curso"
    Cada sesión trabajas en una rama `sNN-tema`, haces commits pequeños y al final abres un *pull request* hacia `main`. Tu compañero lo revisa y lo aprueba. Así `main` siempre compila.

**Producto del paso:** repositorio clonado y rama `s01-repaso` activa (`git branch` la marca con `*`).

### 3.3 Crear el proyecto Maven `MiMarketConsola`

- [ ] En IntelliJ: *File → New → Project → Java*, **Build system: Maven**, JDK 21.
    - Name: `MiMarketConsola`, Location: dentro de la carpeta del repositorio.
    - GroupId: `pe.edu.upeu`, ArtifactId: `MiMarketConsola`.
- [ ] Reemplaza el `pom.xml` generado por este (Lombok lo usaremos desde S3; dejarlo listo no estorba):

```xml title="pom.xml"
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>pe.edu.upeu</groupId>
    <artifactId>MiMarketConsola</artifactId>
    <version>1.0-SNAPSHOT</version>
    <name>MiMarketConsola</name>

    <properties>
        <maven.compiler.release>21</maven.compiler.release>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <lombok.version>1.18.46</lombok.version>
    </properties>

    <dependencies>
        <!-- Lombok: genera getters, setters, constructores, equals, hashCode y toString al compilar (S3) -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <version>${lombok.version}</version>
            <scope>provided</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.13.0</version>
                <configuration>
                    <release>21</release>
                    <annotationProcessorPaths>
                        <path>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                            <version>${lombok.version}</version>
                        </path>
                    </annotationProcessorPaths>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

- [ ] Haz clic en el ícono de Maven "Load Maven Changes" (la "m" con flechas) para que descargue lo necesario.
- [ ] Crea el paquete `pe.edu.upeu.sysventas.repaso` dentro de `src/main/java`.

**Figura 3. Estructura esperada del proyecto**

```text
mimarket-equipoNN/
└── MiMarketConsola/
    ├── pom.xml
    └── src/main/java/
        └── pe/edu/upeu/sysventas/
            └── repaso/
                └── RepasoFundamentos.java
```

**Producto del paso:** proyecto que compila (`mvn -q compile` sin errores o *Build → Build Project* en verde).

### 3.4 Escribir el repaso con listas paralelas

- [ ] Crea la clase `RepasoFundamentos` y escribe el siguiente código. **Escríbelo, no lo pegues**: cada línea es un repaso.

```java title="src/main/java/pe/edu/upeu/sysventas/repaso/RepasoFundamentos.java"
package pe.edu.upeu.sysventas.repaso;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Repaso de fundamentos de programación aplicado a la bodega MiMarket.
 * <p>Estructuras de control, métodos, varargs, arreglos, matrices y colecciones dinámicas.</p>
 *
 * @author Tu nombre
 * @version 1.0
 */
public class RepasoFundamentos {

    // ---------- Listas paralelas: tres arreglos que deben "moverse juntos" ----------
    static String[] codigos = {"P001", "P002", "P003", "P004"};
    static String[] nombres = {"Leche Gloria 1 L", "Arroz Costeño 1 kg", "Aceite Primor 1 L", "Azúcar Rubia 1 kg"};
    static double[] precios = {4.50, 4.20, 9.90, 3.80};
    static int[] stock = {24, 50, 12, 40};

    /** Ventas (unidades) de 4 productos (filas) durante 7 días (columnas). */
    static int[][] ventasSemana = {
            {3, 5, 2, 6, 4, 8, 9},
            {7, 6, 5, 8, 9, 10, 12},
            {1, 0, 2, 1, 3, 2, 4},
            {4, 4, 5, 3, 6, 7, 5}
    };

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            int opcion;
            do {
                System.out.println("""
                        
                        ===== MiMarket · Repaso =====
                        1. Listar productos (listas paralelas)
                        2. Total vendido por producto (matriz)
                        3. Sumar montos (varargs)
                        4. Productos con stock bajo (ArrayList)
                        5. Eliminar un producto (¿qué pasa con las listas paralelas?)
                        0. Salir""");
                System.out.print("Opción: ");
                opcion = leerEntero(sc);
                switch (opcion) {
                    case 1 -> listarProductos();
                    case 2 -> totalVendidoPorProducto();
                    case 3 -> System.out.printf("Total: S/ %.2f%n", sumar(4.50, 4.20, 9.90));
                    case 4 -> System.out.println("Stock bajo: " + productosStockBajo(20));
                    case 5 -> eliminarProducto(1);
                    case 0 -> System.out.println("¡Hasta pronto!");
                    default -> System.out.println("Opción no válida");
                }
            } while (opcion != 0);
        }
    }

    /** Lee un entero; si el usuario escribe texto devuelve -1 en lugar de romper el programa. */
    static int leerEntero(Scanner sc) {
        String linea = sc.nextLine().trim();
        try {
            return Integer.parseInt(linea);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    static void listarProductos() {
        System.out.printf("%-6s %-22s %8s %6s%n", "Código", "Nombre", "Precio", "Stock");
        for (int i = 0; i < codigos.length; i++) {
            System.out.printf("%-6s %-22s %8.2f %6d%n", codigos[i], nombres[i], precios[i], stock[i]);
        }
    }

    /** Recorre la matriz: una fila por producto, una columna por día. */
    static void totalVendidoPorProducto() {
        for (int f = 0; f < nombres.length; f++) {
            int total = 0;
            for (int c = 0; c < ventasSemana[f].length; c++) {
                total += ventasSemana[f][c];
            }
            System.out.printf("%-22s vendió %3d unidades (S/ %.2f)%n", nombres[f], total, total * precios[f]);
        }
    }

    /**
     * Suma una cantidad variable de montos.
     *
     * @param montos cero o más montos (varargs: dentro del método es un double[])
     * @return la suma de los montos
     */
    static double sumar(double... montos) {
        double suma = 0;
        for (double m : montos) {
            suma += m;
        }
        return suma;
    }

    /** Colección dinámica: crece sola, a diferencia del arreglo. */
    static List<String> productosStockBajo(int minimo) {
        List<String> resultado = new ArrayList<>();
        for (int i = 0; i < nombres.length; i++) {
            if (stock[i] < minimo) {
                resultado.add(nombres[i]);
            }
        }
        return resultado;
    }

    /**
     * Elimina un producto de las listas paralelas. Hay que "correr" CUATRO arreglos a la vez;
     * si olvidas uno, los datos quedan desalineados. Esta es la motivación para usar objetos.
     */
    static void eliminarProducto(int indice) {
        codigos = quitar(codigos, indice);
        nombres = quitar(nombres, indice);
        precios = quitar(precios, indice);
        // stock = quitar(stock, indice);  // <- ¡olvido intencional! Ejecuta la opción 1 y observa.
        System.out.println("Producto eliminado. Revisa la opción 1: ¿coinciden nombres y stock?");
    }

    static String[] quitar(String[] arr, int indice) {
        String[] nuevo = new String[arr.length - 1];
        for (int i = 0, j = 0; i < arr.length; i++) {
            if (i != indice) nuevo[j++] = arr[i];
        }
        return nuevo;
    }

    static double[] quitar(double[] arr, int indice) {
        double[] nuevo = new double[arr.length - 1];
        for (int i = 0, j = 0; i < arr.length; i++) {
            if (i != indice) nuevo[j++] = arr[i];
        }
        return nuevo;
    }
}
```

Fíjate en cinco cosas:

1. **Bloque de texto** (`"""`): menú de varias líneas sin concatenar.
2. **`do-while` + `switch` con flechas**: el menú se muestra al menos una vez y repite hasta elegir `0`.
3. **`try-with-resources`** (`try (Scanner sc = ...)`): cierra el `Scanner` solo. Lo estudiarás a fondo en S5.
4. **Varargs**: `sumar(4.50, 4.20, 9.90)` funciona igual con 1 o con 10 montos.
5. **Sobrecarga**: dos métodos `quitar` con el mismo nombre y distinto tipo de arreglo.

**Producto del paso:** la clase compila.

### 3.5 Ejecutar el menú y provocar el error de alineación

- [ ] Ejecuta con el botón ▶ junto a `main` (o `mvn -q compile exec:java` si configuras el plugin; con el IDE basta).
- [ ] Prueba las opciones 1, 2, 3 y 4.
- [ ] Elige **5** (eliminar el producto de la posición 1) y luego **1** otra vez.

Resultado esperado (fíjate en el stock):

```text
Código Nombre                   Precio  Stock
P001   Leche Gloria 1 L           4.50     24
P003   Aceite Primor 1 L          9.90     50   <- ¡el aceite "heredó" el stock del arroz!
P004   Azúcar Rubia 1 kg          3.80     12
```

Ahora elige **2**: el aceite aparece con **57 unidades vendidas** (las del arroz), porque la matriz `ventasSemana` tampoco se actualizó. Ningún error rojo te avisa: el programa "funciona", pero miente. Ese es el peor tipo de error.

- [ ] Escribe en tu informe, con tus palabras, **por qué** pasó.

**Producto del paso:** captura del menú mostrando datos desalineados.

**Error frecuente:** las tildes se ven como `�` en la consola de Windows. En IntelliJ: *Help → Edit Custom VM Options* y agrega `-Dfile.encoding=UTF-8` y `-Dstdout.encoding=UTF-8`; reinicia el IDE.

### 3.6 Depurar con *breakpoints*

- [ ] Haz clic en el margen izquierdo de la línea `total += ventasSemana[f][c];` (aparece un punto rojo).
- [ ] Ejecuta con **Debug** (ícono del insecto) y elige la opción 2.
- [ ] Usa **F8** (*Step Over*) y observa en *Variables* cómo cambian `f`, `c` y `total`.
- [ ] Haz clic derecho en el punto rojo → *Condition*: `f == 1 && c == 6`. Ahora solo se detiene en el último día del arroz.

**Producto del paso:** captura del depurador detenido con la ventana *Variables* visible.

!!! tip "Punto de control"
    Responde: ¿cuántas veces se ejecuta la línea `total += ...` en total? (filas × columnas = 4 × 7 = 28).

### 3.7 Generar Javadoc, hacer commit y abrir el *pull request*

- [ ] Pasa el mouse sobre `sumar(...)` en `main`: el IDE muestra tu Javadoc.
- [ ] Genera la documentación: *Tools → Generate JavaDoc...* (carpeta de salida `MiMarketConsola/docs-api`, que **no** subirás). Abre `index.html`.
- [ ] Crea `.gitignore` en la raíz del repositorio:

```text
target/
docs-api/
.idea/
*.iml
data/
```

- [ ] Commit y push:

```powershell
git add .
git commit -m "S1: proyecto MiMarketConsola y repaso de fundamentos"
git push -u origin s01-repaso
```

- [ ] En GitHub: **Compare & pull request** → título `S1 - Repaso de fundamentos` → asigna a tu compañero como *reviewer*. Tu compañero revisa, comenta una línea y aprueba; luego **Merge**.

**Producto del paso:** *pull request* aprobado e integrado en `main`.

**Evidencia de aprendizaje:** repositorio con `MiMarketConsola`, el menú funcionando y la explicación escrita del desalineamiento (refleja el 1.4).

### 🆘 ¿Te atascaste?

| Síntoma | Causa probable | Solución |
|---|---|---|
| `Cannot resolve symbol 'Scanner'` | Falta el `import java.util.Scanner;` | *Alt+Enter* sobre la palabra en rojo → *Import class*. |
| `release version 21 not supported` | Maven usa otro JDK. | *File → Project Structure → SDK = 21* y en *Settings → Build Tools → Maven → Runner → JRE = 21*. |
| El programa no espera que escriba | Mezclaste `nextInt()` con `nextLine()`. | Usa siempre `nextLine()` y convierte con `Integer.parseInt`, como en `leerEntero`. |
| `git push` pide usuario y contraseña | GitHub ya no acepta contraseña. | Inicia sesión con el navegador cuando Git lo pida (Git Credential Manager) o usa un *token*. |
| `ArrayIndexOutOfBoundsException` | Recorres hasta `length` incluido (`<=`). | El último índice válido es `length - 1`: usa `<`. |

### 🏆 Retos por niveles

=== "🥉 Básico"
    Agrega la opción **6. Producto más vendido de la semana**, usando la matriz `ventasSemana`.

    ??? tip "Pista"
        Calcula el total de cada fila (como en la opción 2) y guarda el índice del mayor.

    ??? success "Solución"
        ```java
        static void productoMasVendido() {
            int mejor = 0, maxTotal = -1;
            for (int f = 0; f < nombres.length; f++) {
                int total = 0;
                for (int v : ventasSemana[f]) total += v;      // for-each sobre la fila
                if (total > maxTotal) { maxTotal = total; mejor = f; }
            }
            System.out.println("Más vendido: " + nombres[mejor] + " (" + maxTotal + " u.)");
        }
        ```

=== "🥈 Intermedio"
    Corrige `eliminarProducto` para que **no** desalinee los datos (agrega `quitar(int[] ...)`) y valida que el índice exista.

    ??? success "Solución"
        ```java
        static int[] quitar(int[] arr, int indice) {
            int[] nuevo = new int[arr.length - 1];
            for (int i = 0, j = 0; i < arr.length; i++) {
                if (i != indice) nuevo[j++] = arr[i];
            }
            return nuevo;
        }
        // en eliminarProducto:
        if (indice < 0 || indice >= codigos.length) { System.out.println("Índice inválido"); return; }
        stock = quitar(stock, indice);
        ```
        Nota que necesitaste **un método más por cada tipo de arreglo**. Los objetos eliminan ese problema.

=== "🥇 Avanzado"
    Reemplaza los cuatro arreglos por **un solo** `ArrayList<String[]>` donde cada elemento es `{codigo, nombre, precio, stock}`. ¿Se resolvió el desalineamiento? ¿Qué problema nuevo aparece al sumar precios?

    ??? tip "Pista"
        Se resuelve la alineación (una fila = un producto) pero todo es `String`: debes convertir con `Double.parseDouble` cada vez. Necesitas un tipo propio con campos de distinto tipo: **una clase** (S2).

### ✅ Autoevaluación

??? question "1. ¿Qué ejecuta realmente la JVM: el `.java` o el `.class`?"
    El `.class` (bytecode). El `.java` es para personas; `javac` lo traduce.

??? question "2. ¿Por qué un menú suele usar `do-while` y no `while`?"
    Porque el menú debe mostrarse **al menos una vez** antes de evaluar la condición de salida.

??? question "3. ¿Qué tipo tiene `montos` dentro de `sumar(double... montos)`?"
    `double[]`. Varargs es azúcar sintáctica sobre un arreglo.

??? question "4. ¿Por qué las listas paralelas motivan la POO?"
    Porque los datos de una misma entidad están separados y cada operación debe repetirse en todos los arreglos; un olvido los desalinea. Un objeto mantiene juntos los datos de la entidad.

??? question "5. ¿Para qué sirve un *pull request*?"
    Para proponer integrar una rama a `main`, permitir que otro revise el código y dejar registro de la decisión.

## 4. Crea: actividad autónoma

Tiempo: 3h fuera del aula.

### 4.1 Actividad

Lleva el repaso al **dominio de tu equipo** (si tu equipo eligió otro negocio para el proyecto sello, usa ese; si no, sigue con MiMarket):

1. Crea `repaso/RepasoDominio.java` con al menos 3 listas paralelas de tu dominio, una matriz (por ejemplo, ventas por día u horas por semana) y un menú con 5 opciones.
2. Incluye un método varargs, un método sobrecargado y una `ArrayList` con un filtro.
3. Documenta con Javadoc cada método público.
4. Provoca y documenta un desalineamiento al eliminar.
5. Integra todo mediante un *pull request* revisado por tu compañero.

### 4.2 Propósito

Consolidar el entorno y los fundamentos y argumentar, con evidencia propia, por qué necesitas objetos.

Esta actividad autónoma se desarrolla sobre el proyecto de fin de curso del equipo. El producto de la unidad se construye por acumulación de los avances de cada sesión; por eso, la evidencia de esta sesión debe incorporarse a la documentación del proyecto.

### 4.3 Indicaciones

Entrega un PDF con el siguiente nombre:

```text
S01_Equipo##_ApellidoNombre.pdf
```

Cada captura de pantalla del informe debe mostrar, sin recortar, el reloj del sistema (fecha y hora) y tu usuario o foto de perfil (Windows, IntelliJ o navegador) visibles en pantalla.

#### 4.3.1 Estructura del informe

**Datos del estudiante:** nombre, equipo, sesión, rol o aporte realizado, link de GitHub.

**Evidencia técnica:** capturas con una breve explicación, organizadas en los mismos bloques de la rúbrica (4.6): versiones del entorno, menú en ejecución, depurador, *pull request* aprobado.

**Error o hallazgo:** un error real diagnosticado.

**Reflexión técnica breve** (5 a 8 líneas):

```text
¿Qué problema concreto de las listas paralelas viviste hoy y cómo crees que lo resolvería un objeto?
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
- El repositorio tiene un proyecto Maven que compila con JDK 21 y al menos un *pull request* revisado por otra persona.
- El programa de consola usa menú, métodos (uno varargs y uno sobrecargado), arreglos, una matriz y una colección dinámica.
- Cada captura muestra reloj y usuario o perfil; las fechas son coherentes con los commits de GitHub.
- Incluye un error o hallazgo, la reflexión y el Anexo de feedback.

### 4.5 Preguntas de defensa

1. Muestra en el depurador el valor de una variable dentro del ciclo de la matriz y explica qué representa.
2. ¿Qué cambiarías en tu código si mañana tu dominio tiene 1 000 registros en lugar de 4?
3. ¿Qué diferencia hay entre `git commit` y `git push`?

### 4.6 Rúbrica de evaluación

**Tabla 2. Rúbrica de evaluación**

| Criterio | Peso (%) | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Nivel obtenido |
|---|---:|---|---|---|---|---:|
| 1. Entorno y repositorio con ramas y *pull requests* | 25 | JDK 21, IDE y Maven verificados; rama por sesión y PR revisado e integrado. | Entorno correcto y PR sin revisión. | Entorno correcto; todo directo en `main`. | Entorno incompleto o sin repositorio. | |
| 2. Programa de consola con estructuras y colecciones | 25 | Menú completo con varargs, sobrecarga, matriz y `ArrayList`, sin errores. | Falta un elemento. | Faltan dos o más elementos. | No compila o no ejecuta. | |
| 3. Depuración y documentación | 25 | Usa breakpoints condicionales y Javadoc completo. | Breakpoints y Javadoc parcial. | Solo uno de los dos. | Ninguno. | |
| 4. Comprensión de por qué las listas paralelas motivan los objetos* | 25 | Explica con evidencia propia y propone la solución con objetos. | Explica con evidencia. | Explica sin evidencia. | No explica. | |

\* Agregado manual (el criterio no es cita literal del sílabo).

Nota final = suma de (`Peso` / 100 × `Puntos del nivel obtenido`) = ____ / 20.

Para usar la rúbrica con IA, solicita:

```text
Evalúa el PDF usando la rúbrica de la sesión (A=20, B=15, C=10, D=5).
Justifica cada nivel, verifica reloj y usuario visibles y coherencia con los commits.
Calcula la nota: suma de (Peso/100 × Puntos). Indica 2 fortalezas y 2 recomendaciones.
```

## 5. Cierre

Tiempo: 5 min.

**Resumen breve:** el JDK compila tu código a bytecode que la JVM ejecuta; Maven construye el proyecto y Git/GitHub guardan y comparten su historia. Repasaste control de flujo, métodos, varargs, arreglos, matrices y `ArrayList`, y comprobaste que las listas paralelas se desalinean con facilidad.

**Dinámica participativa:** "¿Dónde está el bug?": el docente proyecta `eliminarProducto` y la clase vota qué línea falta.

**Metacognición:** ¿qué parte del entorno te costó más configurar y cómo lo resolviste?

**Proyección:** en **S2** crearás tus primeras clases, `Categoria` y `Producto`: un producto guardará juntos su nombre, precio y stock, y protegerá sus reglas (por ejemplo, "el stock nunca es negativo").

## Bibliografía

- Horstmann, C. S. (2024). *Core Java, Volume I: Fundamentals* (13.ª ed.). Oracle Press.
- Oracle. (2023). *Java Platform, Standard Edition 21 documentation*. https://docs.oracle.com/en/java/javase/21/
- Chacon, S., & Straub, B. (2014). *Pro Git* (2.ª ed.). Apress. https://git-scm.com/book/es/v2
- JetBrains. (2025). *Debug code: IntelliJ IDEA documentation*. https://www.jetbrains.com/help/idea/debugging-code.html
