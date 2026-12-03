# Especificación del caso de uso — Cafetería The Bear · Simple Factory

> **Entregable del agente:** Analista de dominio · **Entrada del flujo agéntico**
> Este documento es lo primero que se escribe; todos los demás agentes trabajan a partir de él.

## 1. Contexto del negocio

**Cafetería The Bear** es una cafetería de especialidad con barra de café, cocina de sándwiches
y panadería propia. Atiende clientes que comen **en mesa** o piden **para llevar**.
El sistema modela la operación diaria para poner en práctica el patrón de creación **Simple Factory** (patrón extendido).

### Actores

| Actor | Descripción |
|-------|-------------|
| Mesero | Toma la comanda de la mesa y pide los postres a la vitrina. |

## 2. Caso de uso

### CU-09 · Servir postres de la vitrina según la comanda — **Simple Factory**
- **Problema:** La vitrina tiene una familia acotada de postres (brownie, muffin y pan de plátano), cada uno con su precio y presentación. Si cada mesero decidiera qué clase crear con `new`, la decisión se repetiría y todos dependerían de las clases concretas.
- **Flujo principal:** 1) El mesero entrega la comanda de la mesa 7 (`Brownie`, `muffin`, `Pan de plátano`, `tiramisú`). 2) Por cada renglón, `FabricaPostres.crear(texto)` traduce la solicitud a `TipoPostre` y elige la clase concreta en un solo `switch`. 3) El caso de uso recibe cada producto como `Postre`, suma el precio y anota la presentación.
- **Reglas de negocio:** solo se admiten los tres tipos de `TipoPostre`; la solicitud no distingue mayúsculas, acentos ni espacios extra; las clases concretas tienen visibilidad de paquete.
- **Flujos alternos:** postre fuera del menú → `IllegalArgumentException("Postre fuera del menú: …")`; comanda vacía o nula → `IllegalArgumentException("La comanda no indica postre")`; tipo nulo → `NullPointerException`. El renglón se rechaza y la comanda continúa.
- **Resultado esperado:** 3 postres creados, total $125.00 MXN, tiramisú rechazado.
- **Criterios de aceptación:** (CA1) la fábrica central selecciona el producto según una entrada explícita y el cliente consume la interfaz sin instanciar clases concretas; (CA2) se prueba cada tipo admitido y una entrada inválida con error definido; (CA3) se explica la limitación de modificar la fábrica al agregar tipos y la diferencia con Factory Method.

## 3. Requisitos no funcionales

1. Java 17 o superior, sin dependencias de producción (solo JUnit 4 para pruebas).
2. Todos los identificadores, textos y comentarios **en español**.
3. Cada clase, método y atributo con comentario Javadoc (verificado con `-Xdoclint:all`).
4. Compilación sin advertencias (`-Xlint:all -Werror`).
5. Montos con `BigDecimal` (nunca `double`).
