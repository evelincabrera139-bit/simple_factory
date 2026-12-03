# Simple Factory (Fábrica simple)

> Patrón creacional (extendido) · Caso de uso: **CU-09 Servir postres de la vitrina según la comanda** · Paquete: `com.thebear.cafeteria.fabricasimple`

![Vitrina de postres](../infografia/fotos/fs-vitrina.jpg)
*Vitrina de postres. Foto: Lisa Fotios (StockSnap) (CC0), ver [créditos](../infografia/fotos/CREDITOS.md).*

📊 **Infografía (imagen):** [`../infografia_patron.png`](../infografia_patron.png)

## 1. Definición conceptual

Una clase dedicada cuyo método recibe un **parámetro** (tipo, nombre, código) y decide **qué clase concreta instanciar**, devolviéndola como su interfaz común. Centraliza la creación en un solo lugar. No es uno de los 23 patrones GoF, sino un *idioma* muy usado que precede a Factory Method.

## 2. Problema en la Cafetería The Bear

Los meseros escriben en la comanda "brownie", "Muffin" o "pan de plátano". Si cada parte del sistema hiciera su propio `if` y `new Brownie()`, la lógica de creación estaría duplicada, las clases concretas quedarían expuestas y un postre fuera del menú se validaría en muchos lugares.

## 3. Solución aplicada

`FabricaPostres.crear(TipoPostre)` contiene **un solo `switch`** que decide la clase concreta; `crear(String)` interpreta el texto de la comanda. Las clases concretas (`Brownie`, `Muffin`, `PanDePlatano`) son de paquete: fuera de él solo se conoce la interfaz `Postre`.

## 4. Participantes

| Rol en el patrón | Clase(s) | Responsabilidad |
|---|---|---|
| Fábrica simple | `FabricaPostres` | Decide qué clase concreta crear. |
| Producto | `Postre` | Interfaz común que recibe el cliente. |
| Productos concretos | `Brownie`, `Muffin`, `PanDePlatano` | Ocultos al resto del sistema. |
| Cliente | `CasoUsoServirPostres` | Pide postres por nombre. |

## 5. Diagrama de clases UML

![Diagrama UML de Simple Factory](../uml/diagrama-clases.svg)

Fuente PlantUML: [`docs/uml/diagrama-clases.puml`](../uml/diagrama-clases.puml)

## 6. Fragmento clave del código

```java
public Postre crear(TipoPostre tipo) {
    Objects.requireNonNull(tipo, "Se debe indicar el tipo de postre");
    Postre postre = switch (tipo) {           // una sola decisión, en un solo lugar
        case BROWNIE -> new Postres.Brownie();
        case MUFFIN -> new Postres.Muffin();
        case PAN_DE_PLATANO -> new Postres.PanDePlatano();
    };
    postresCreados++;
    return postre;
}
```

## 7. Ventajas

- Toda la lógica de creación está en un solo lugar.
- El cliente no conoce las clases concretas (bajo acoplamiento).
- Validación centralizada de lo que se puede pedir.
- Muy simple de entender: ideal como primer paso antes de Factory Method.

## 8. Desventajas

- Agregar un postre obliga a **modificar** la fábrica (no cumple del todo abierto/cerrado).
- Con muchos tipos, el `switch` crece; ahí conviene Factory Method o un registro.

## 9. ¿Cuándo usarlo?

Cuando hay pocos tipos de producto relativamente estables y se quiere ocultar su creación detrás de una sola clase (parsers, conversores, catálogos pequeños).

## 10. Cómo comprobarlo

```bash
./scripts/compilar.sh && ./scripts/ejecutar.sh
```

Pruebas: [`src/test/java/com/thebear/cafeteria/fabricasimple/CriteriosAceptacionFabricaSimpleTest.java`](../../src/test/java/com/thebear/cafeteria/fabricasimple/CriteriosAceptacionFabricaSimpleTest.java)

## 11. Infografía

![Infografía de Simple Factory](../infografia_patron.png)

---
[← Volver al README](../../README.md)
