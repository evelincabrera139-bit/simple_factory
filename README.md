# ☕ Cafetería The Bear — Patrón Simple Factory (extendido)

Caso de uso del proyecto personal **Cafetería The Bear** que aplica **Simple Factory** (fábrica simple) en Java:
la vitrina crea el postre que pide la comanda (brownie, muffin o pan de plátano) en **una sola clase**,
`FabricaPostres`, y el resto del sistema solo conoce la interfaz `Postre`.

![Infografía del patrón](docs/infografia_patron.png)

## Contenido

1. [Problema y caso de uso](#1-problema-y-caso-de-uso)
2. [Patrón aplicado](#2-patrón-aplicado)
3. [Limitación: agregar un tipo obliga a modificar la fábrica](#3-limitación-agregar-un-tipo-obliga-a-modificar-la-fábrica)
4. [¿En qué difiere de Factory Method?](#4-en-qué-difiere-de-factory-method)
5. [¿Cuándo conviene Simple Factory?](#5-cuándo-conviene-simple-factory)
6. [Estructura de carpetas](#6-estructura-de-carpetas)
7. [Requisitos](#7-requisitos)
8. [Instrucciones para ejecutar](#8-instrucciones-para-ejecutar)
9. [Pruebas: comando y resultado](#9-pruebas-comando-y-resultado)
10. [UML, infografía y flujo agéntico](#10-uml-infografía-y-flujo-agéntico)

## 1. Problema y caso de uso

**Problema.** La vitrina de The Bear tiene una **familia acotada** de postres: brownie, muffin y pan de
plátano. Cada uno tiene su precio, su presentación y se sirve tibio o no. Si cada mesero (o cada parte del
sistema) decidiera qué clase crear con `new Brownie()` o `new Muffin()`:

- la decisión "¿qué postre es este renglón de la comanda?" se repetiría en todos lados;
- todos los clientes dependerían de las clases concretas;
- no habría un lugar único para rechazar lo que no está en el menú.

**Caso de uso CU-09 · Servir postres de la vitrina según la comanda.**

| | |
|---|---|
| **Actor** | Mesero |
| **Precondición** | La mesa 7 entregó su comanda: `Brownie`, `muffin`, `Pan de plátano`, `tiramisú` |
| **Flujo principal** | 1. Por cada renglón, el caso de uso pide `fabrica.crear(texto)`. 2. La fábrica traduce la solicitud a `TipoPostre` y elige la clase concreta. 3. El caso de uso recibe un `Postre`, suma su precio y anota su presentación. |
| **Flujo alterno** | Postre fuera del menú, comanda vacía o nula → `IllegalArgumentException` con mensaje en español; el renglón se rechaza y la comanda continúa |
| **Postcondición** | 3 postres creados, total $125.00 MXN; el tiramisú queda rechazado |

## 2. Patrón aplicado

**Simple Factory**: una **clase central** recibe una **solicitud explícita** y decide qué implementación
concreta de una familia crear; el cliente recibe el producto a través de una **interfaz**.

| Rol | Elemento | Responsabilidad |
|-----|----------|-----------------|
| Fábrica simple | [`FabricaPostres`](src/main/java/com/thebear/cafeteria/fabricasimple/FabricaPostres.java) | Única clase que decide y hace `new` de los postres |
| Entrada explícita | [`TipoPostre`](src/main/java/com/thebear/cafeteria/fabricasimple/TipoPostre.java) o el texto de la comanda | Solicitud que guía la decisión (`desdeTexto` ignora mayúsculas, acentos y espacios) |
| Producto (interfaz) | [`Postre`](src/main/java/com/thebear/cafeteria/fabricasimple/Postre.java) | Lo único que conoce el cliente |
| Productos concretos | [`Postres.Brownie`, `Postres.Muffin`, `Postres.PanDePlatano`](src/main/java/com/thebear/cafeteria/fabricasimple/Postres.java) | Familia acotada con **visibilidad de paquete**: fuera de `fabricasimple` no se pueden instanciar |
| Cliente | [`CasoUsoServirPostres`](src/main/java/com/thebear/cafeteria/casosdeuso/CasoUsoServirPostres.java) | Pide postres a la fábrica y los usa como `Postre` |

```java
// FabricaPostres: la decisión de qué clase crear vive en un solo lugar
public Postre crear(TipoPostre tipo) {
    Objects.requireNonNull(tipo, "Se debe indicar el tipo de postre");
    Postre postre = switch (tipo) {
        case BROWNIE -> new Postres.Brownie();
        case MUFFIN -> new Postres.Muffin();
        case PAN_DE_PLATANO -> new Postres.PanDePlatano();
    };
    postresCreados++;
    return postre;
}

public Postre crear(String textoComanda) {
    return crear(TipoPostre.desdeTexto(textoComanda));   // "pan de plátano" → PAN_DE_PLATANO
}

// Cliente (CasoUsoServirPostres): solo conoce la fábrica y la interfaz
Postre postre = fabrica.crear(renglon);
total = total.add(postre.obtenerPrecio());
```

| Solicitud | Resultado | Producto |
|-----------|-----------|----------|
| `BROWNIE` / `"Brownie"` | Crea | Brownie · $45.00 · tibio |
| `MUFFIN` / `"muffin"` | Crea | Muffin · $38.00 |
| `PAN_DE_PLATANO` / `"pan de plátano"` | Crea | Pan de plátano · $42.00 · tibio |
| `"tiramisú"` | Error definido | `IllegalArgumentException: Postre fuera del menú: tiramisú` |
| `""` o `null` (texto) | Error definido | `IllegalArgumentException: La comanda no indica postre` |
| `null` (tipo) | Error definido | `NullPointerException: Se debe indicar el tipo de postre` |

## 3. Limitación: agregar un tipo obliga a modificar la fábrica

Simple Factory **no cumple el principio abierto/cerrado** (abierto a extensión, cerrado a modificación).
Para agregar, por ejemplo, un **flan** a la vitrina hay que:

1. crear la clase `Postres.Flan` (esto sí es extensión);
2. **modificar** `TipoPostre` para agregar `FLAN`;
3. **modificar** `FabricaPostres` para agregar la rama `case FLAN -> new Postres.Flan();`.

Es decir, cada tipo nuevo obliga a abrir y volver a probar la misma clase central. Con pocos tipos estables
es un precio bajo; con muchos tipos o con tipos que cambian seguido, el `switch` crece, concentra
dependencias y se vuelve un punto de conflicto entre quienes agregan productos.

En este proyecto la limitación incluso **se comprueba**: como el `switch` es una expresión exhaustiva sobre
el `enum`, si se agrega `FLAN` a `TipoPostre` y no a la fábrica, el código **no compila**; y la prueba
`ca3_agregarUnTipoObligaAModificarLaFabrica` verifica que exista una rama por cada tipo admitido.

## 4. ¿En qué difiere de Factory Method?

| | **Simple Factory** (este proyecto) | **Factory Method** (GoF) |
|---|---|---|
| ¿Quién decide qué crear? | **Una clase concreta** con un `switch` sobre la entrada | **Las subclases** del creador, al sobrescribir el método fábrica |
| Estructura | Una fábrica + un método `crear(tipo)` | Un creador abstracto con `crearPostre()` y un creador concreto por producto |
| Agregar un producto | **Se modifica** la fábrica existente | **Se agrega** una subclase nueva; el creador no cambia (abierto/cerrado) |
| Entrada | Parámetro explícito (`TipoPostre`, texto) | No hay parámetro: el tipo lo fija la subclase elegida |
| Uso del producto | El cliente solo recibe el objeto | El creador suele **usar** el producto en un algoritmo común (por ejemplo, `servir()`) |
| ¿Es patrón GoF? | No: es un modismo de programación | Sí: uno de los 5 creacionales GoF |

```java
// Simple Factory: una clase decide según la entrada
Postre postre = new FabricaPostres().crear(TipoPostre.BROWNIE);

// Factory Method: cada subclase decide; agregar un postre = agregar una subclase
abstract class EstacionPostres {
    protected abstract Postre crearPostre();          // el método fábrica
    public Postre servir() { Postre p = crearPostre(); /* emplatar, etiquetar… */ return p; }
}
class EstacionBrownies extends EstacionPostres {
    @Override protected Postre crearPostre() { return new Brownie(); }
}
// Postres de temporada sin tocar el código existente:
class FabricaPostresDeTemporada extends EstacionPostres {
    @Override protected Postre crearPostre() { return new RoscaDeReyes(); }
}
```

En resumen: **Simple Factory** centraliza la decisión en un solo lugar (simple, pero hay que modificarlo al
crecer); **Factory Method** delega la decisión en subclases (más clases, pero se extiende sin modificar).

## 5. ¿Cuándo conviene Simple Factory?

**Conviene cuando:**

- hay una familia **pequeña y estable** de productos con una interfaz común;
- la clase a crear depende de una entrada (tipo, texto de la comanda, configuración);
- se quiere que los clientes no conozcan las clases concretas;
- se busca un primer paso sencillo antes de necesitar Factory Method.

**No conviene cuando:** los tipos cambian seguido o son muchos (el `switch` crece y hay que modificarlo cada
vez), o cuando distintos módulos deben poder agregar productos sin tocar una clase central; ahí encaja mejor
Factory Method o un registro de creadores.

**Ventajas:** creación en un solo lugar, clientes desacoplados de las clases concretas, validación
centralizada de lo que se puede pedir y diseño muy fácil de entender.

## 6. Estructura de carpetas

```text
sf-the-bear/
├── README.md                          ← este documento
├── pom.xml                            ← compilación opcional con Maven
├── lib/                               ← JUnit 4.13.2 y Hamcrest 1.3 (sin internet)
├── scripts/
│   ├── compilar.sh                    ← compila código y pruebas
│   ├── probar.sh                      ← ejecuta las pruebas JUnit
│   ├── ejecutar.sh                    ← ejecuta la demostración
│   ├── generar-diagramas.sh           ← exporta los UML a PNG/SVG
│   └── comun.sh                       ← rutas compartidas por los scripts
├── src/
│   ├── main/java/com/thebear/cafeteria/
│   │   ├── AplicacionCafeteria.java   ← punto de entrada de la demostración
│   │   ├── casosdeuso/
│   │   │   ├── CasoDeUso.java
│   │   │   └── CasoUsoServirPostres.java       ← CU-09 (cliente)
│   │   ├── fabricasimple/
│   │   │   ├── FabricaPostres.java             ← fábrica simple
│   │   │   ├── Postre.java                     ← interfaz del producto
│   │   │   ├── Postres.java                    ← productos concretos (visibilidad de paquete)
│   │   │   └── TipoPostre.java                 ← entrada explícita
│   │   └── util/Moneda.java                    ← dinero con BigDecimal
│   └── test/java/com/thebear/cafeteria/
│       ├── casosdeuso/CasosDeUsoTest.java
│       └── fabricasimple/CriteriosAceptacionFabricaSimpleTest.java  ← criterios CA1 a CA3
├── docs/
│   ├── flujo_agentico.md              ← flujo de trabajo asistido y validación humana
│   ├── infografia_patron.png          ← infografía del patrón
│   ├── infografia/                    ← fotos, créditos y generador de la infografía
│   ├── patrones/03-fabrica-simple.md  ← guía del patrón
│   └── uml/                           ← fuentes .puml y exportaciones PNG/SVG
└── flujo-agentico/
    ├── agentes/                       ← los 6 agentes del flujo
    ├── especificacion-casos-de-uso.md
    ├── orquestador.sh                 ← ejecuta las 7 compuertas de calidad
    └── reportes/reporte-ejecucion.md
```

## 7. Requisitos

- **JDK 17 o superior** (probado con OpenJDK 21). Comprobar con `java -version`.
- **Visual Studio Code** con la extensión *Extension Pack for Java* (Microsoft), o cualquier IDE Java.
- Opcional: **Maven 3.8+**. JUnit y Hamcrest ya vienen en `lib/`, así que los scripts no necesitan internet.
- Opcional, para regenerar diagramas: **PlantUML**, o Graphviz + Python 3.
- Opcional, para regenerar la infografía: Python 3 con Pillow y Google Chrome o Chromium.

## 8. Instrucciones para ejecutar

### En Visual Studio Code

1. **File → Open Folder…** y elegir esta carpeta (la que contiene `pom.xml`). Esperar a que abajo diga *Java: Ready*.
2. Abrir `src/main/java/com/thebear/cafeteria/AplicacionCafeteria.java` y presionar **Run** (o **F5**).

### Con los scripts (Linux, macOS o Git Bash en Windows)

```bash
./scripts/compilar.sh
./scripts/ejecutar.sh
```

### En Windows con PowerShell

```powershell
mkdir build\clases
javac -encoding UTF-8 -d build\clases (Get-ChildItem -Recurse src\main\java\*.java).FullName
java -cp build\clases com.thebear.cafeteria.AplicacionCafeteria
```

### Con Maven

```bash
mvn -q compile exec:java
```

### Resultado esperado

```text
==============================================
   CAFETERÍA THE BEAR · Patrón Simple Factory
==============================================

▶ CU-09 Servir postres de la vitrina según la comanda  [Simple Factory]
----------------------------------------------
  Comanda mesa 7: [Brownie, muffin, Pan de plátano, tiramisú]
  Brownie → Brownie (Cuadro de 6 cm con cacao espolvoreado y naranja), tibio - $45.00 MXN
  muffin → Muffin (En capacillo, sobre plato pequeño) - $38.00 MXN
  Pan de plátano → Pan de plátano (Rebanada gruesa con mantequilla batida), tibio - $42.00 MXN
  tiramisú → rechazado: Postre fuera del menú: tiramisú
  Postres creados: 3 · Total: $125.00 MXN
```

## 9. Pruebas: comando y resultado

```bash
./scripts/compilar.sh && ./scripts/probar.sh     # o: mvn test   ·   en VS Code: 🧪 Testing → ▶ Run Tests
```

Resultado:

```text
=== Ejecutando pruebas JUnit ===
JUnit version 4.13.2
................
Time: 0.05

OK (16 tests)
```

**Trazabilidad de los criterios de aceptación** (todas en
[`CriteriosAceptacionFabricaSimpleTest`](src/test/java/com/thebear/cafeteria/fabricasimple/CriteriosAceptacionFabricaSimpleTest.java), 14 pruebas):

| Criterio | Pruebas |
|----------|---------|
| **CA1** · La fábrica selecciona el producto según una entrada explícita; el cliente consume la interfaz y no instancia clases concretas | `ca1_laFabricaSeleccionaElProductoSegunElTipo`, `ca1_laEntradaPuedeSerElTextoDeLaComanda`, `ca1_laFabricaDevuelveLaInterfaz`, `ca1_lasClasesConcretasNoSonPublicas`, `ca1_elClienteNoInstanciaClasesConcretas` (revisa el `.class` del cliente) |
| **CA2** · Cada tipo admitido y una entrada inválida con error definido | `ca2_creaUnBrownie`, `ca2_creaUnMuffin`, `ca2_creaUnPanDePlatano`, `ca2_cadaTipoAdmitidoTieneSuProducto`, `ca2_entradaInvalidaLanzaErrorDefinido`, `ca2_solicitudVaciaONulaLanzaErrorDefinido`, `ca2_laEntradaInvalidaNoCreaProductos` |
| **CA3** · Limitación al agregar tipos y diferencia con Factory Method | `ca3_agregarUnTipoObligaAModificarLaFabrica`, `ca3_elReadmeExplicaLaLimitacionYLaDiferencia` (comprueba las secciones 3 y 4 de este documento) |

Además: [`CasosDeUsoTest`](src/test/java/com/thebear/cafeteria/casosdeuso/CasosDeUsoTest.java) (2 pruebas del caso de uso completo).

El flujo completo (compilación, pruebas, Javadoc sin avisos, diagramas, documentación y demostración) se
comprueba con `./flujo-agentico/orquestador.sh`; su último resultado está en
[`flujo-agentico/reportes/reporte-ejecucion.md`](flujo-agentico/reportes/reporte-ejecucion.md).

## 10. UML, infografía y flujo agéntico

- **UML** ([`docs/uml/`](docs/uml/)): fuentes PlantUML (`.puml`) y exportaciones PNG/SVG.

  | Diagrama de clases (roles del patrón) | Diagrama de secuencia (CU-09) |
  |---|---|
  | ![Clases](docs/uml/diagrama-clases.png) | ![Secuencia](docs/uml/diagrama-secuencia.png) |

- **Infografía** ([`docs/infografia_patron.png`](docs/infografia_patron.png)): definición, funcionamiento,
  solicitud y producto creado, cuándo usarlo, ventajas y limitaciones, con fotografías reales.
- **Flujo agéntico** ([`docs/flujo_agentico.md`](docs/flujo_agentico.md)): objetivo, entradas, pasos, agentes y
  herramientas, archivos generados y validación humana.
- **Guía del patrón**: [`docs/patrones/03-fabrica-simple.md`](docs/patrones/03-fabrica-simple.md).

---

<sub>Proyecto académico. "The Bear" es el nombre de la cafetería del proyecto personal; las fotografías
son reales, de licencia libre y se acreditan en `docs/infografia/fotos/CREDITOS.md`.</sub>
