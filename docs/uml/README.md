# Diagramas UML · Patrón Simple Factory

Las **fuentes oficiales** son los archivos PlantUML (`.puml`) de esta carpeta. Junto a cada uno está su
exportación en **PNG** y **SVG**.

| Diagrama | Tipo UML | Fuente PlantUML | Exportación |
|----------|----------|-----------------|-------------|
| Roles del patrón Simple Factory | **Clases** | [`diagrama-clases.puml`](diagrama-clases.puml) | [PNG](diagrama-clases.png) · [SVG](diagrama-clases.svg) |
| CU-09 Servir postres de la vitrina según la comanda | **Secuencia** | [`diagrama-secuencia.puml`](diagrama-secuencia.puml) | [PNG](diagrama-secuencia.png) · [SVG](diagrama-secuencia.svg) |
| Actor y caso de uso | Casos de uso | [`diagrama-casos-de-uso.puml`](diagrama-casos-de-uso.puml) | [PNG](diagrama-casos-de-uso.png) · [SVG](diagrama-casos-de-uso.svg) |
| Paquetes del proyecto | Paquetes | [`diagrama-paquetes.puml`](diagrama-paquetes.puml) | [PNG](diagrama-paquetes.png) · [SVG](diagrama-paquetes.svg) |

## Cómo regenerar las exportaciones

```bash
./scripts/generar-diagramas.sh
```

- **Con PlantUML instalado** (comando `plantuml`, o `PLANTUML_JAR=/ruta/plantuml.jar`), el script exporta
  directamente desde los `.puml`.
- **Sin PlantUML**, usa las fuentes equivalentes de [`exportacion/`](exportacion/): Graphviz (`.dot`) para
  clases, paquetes y casos de uso, y un script de Python para la secuencia. Así se generaron las imágenes
  incluidas, porque en el entorno donde se construyó el proyecto no se pudo ejecutar PlantUML. El contenido
  (clases, roles, relaciones y mensajes) es el mismo que el de los `.puml`.
- En **VS Code** también se pueden ver y exportar con la extensión *PlantUML* (jebbs.plantuml):
  abrir el `.puml` → `Alt+D` para la vista previa → *Export Current Diagram*.

## Roles del patrón en el diagrama de clases

| Estereotipo | Elemento | Rol |
|-------------|----------|-----|
| `«Fábrica simple»` | `FabricaPostres` | Centraliza la decisión de qué clase concreta crear (un solo `switch`) |
| `«entrada explícita»` | `TipoPostre` (o el texto de la comanda) | Solicitud que guía la decisión |
| `«interface · producto»` | `Postre` | Lo único que conoce el cliente |
| `«Producto concreto · paquete»` | `Postres.Brownie`, `Postres.Muffin`, `Postres.PanDePlatano` | Familia acotada; visibilidad de paquete |
| `«Cliente»` | `CasoUsoServirPostres` | Pide postres a la fábrica y los usa como `Postre` |
| `«Raíz de la aplicación»` | `AplicacionCafeteria` | Crea el caso de uso y lo ejecuta |

Las notas del diagrama señalan la **limitación** del patrón (agregar un postre obliga a modificar
`TipoPostre` y `FabricaPostres`) y por qué el cliente no puede hacer `new Brownie()`.

## Diagrama de clases

![Diagrama de clases](diagrama-clases.png)

## Diagrama de secuencia

Muestra la comanda de la mesa 7: la fábrica traduce cada solicitud a `TipoPostre`, crea la clase concreta
en la rama que corresponde y la devuelve como `Postre`; el `tiramisú` termina en un error definido.

![Diagrama de secuencia](diagrama-secuencia.png)

## Casos de uso y paquetes

| | |
|---|---|
| ![Casos de uso](diagrama-casos-de-uso.png) | ![Paquetes](diagrama-paquetes.png) |
