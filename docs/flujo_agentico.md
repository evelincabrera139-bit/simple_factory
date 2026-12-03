# Flujo de trabajo asistido (flujo agéntico) · Patrón Simple Factory

Este documento describe **cómo se construyó** el caso de uso CU-09 con ayuda de un asistente de IA que
trabajó en varios roles (agentes), qué herramientas usó, qué archivos generó y **qué validó el equipo humano**.
La implementación del flujo (definición de agentes, orquestador y reportes) está en
[`flujo-agentico/`](../flujo-agentico/).

## 1. Objetivo

Construir, probar y documentar un caso de uso del proyecto personal **Cafetería The Bear** que aplique
**Simple Factory (fábrica simple)**: crear una familia acotada de postres a partir de la solicitud de la
comanda, centralizando en una sola clase la decisión de qué implementación instanciar, y cumplir los
criterios de aceptación:

| Criterio | Cómo se cumple |
|----------|----------------|
| La fábrica central selecciona el producto según una entrada explícita; el cliente consume la interfaz y no instancia clases concretas | `FabricaPostres.crear(TipoPostre)` y `crear(String)` devuelven `Postre`; las clases concretas tienen visibilidad de paquete; el `.class` del cliente no las menciona |
| Prueba de cada tipo admitido y de una entrada inválida con error definido | `CriteriosAceptacionFabricaSimpleTest` (pruebas `ca2_*`) |
| Limitación de modificar la fábrica y diferencia con Factory Method | Secciones 3 y 4 del [README](../README.md); la prueba `ca3_*` comprueba que cada tipo tenga su rama en la fábrica y que el README lo explique |

## 2. Entradas

| Entrada | Origen |
|---------|--------|
| Temática del proyecto personal: **cafetería "The Bear"** | Decisión del equipo (humano) |
| Enunciado de la actividad y criterios de aceptación de Simple Factory | Docente |
| Requisitos de forma: código en español, comentado, carpetas organizadas, UML con `.puml`, infografía en imagen con fotografías reales | Equipo (humano) |
| Proyecto base: carpeta `03-fabrica-simple` de los patrones extendidos | Iteración anterior del mismo flujo |
| Estructura de entrega validada en las actividades anteriores (Prototype, Dependency Injection y Static Factory Method) | Equipo (humano) |
| Fotografías de licencia libre (StockSnap, Wikimedia Commons, rawpixel) | Las mismas de la infografía original del patrón |

## 3. Pasos del flujo

| # | Paso | Agente / rol | Salida | Compuerta de calidad |
|---|------|--------------|--------|----------------------|
| 1 | Precisar el caso de uso CU-09, la familia de postres y los errores definidos | Analista de dominio | [`especificacion-casos-de-uso.md`](../flujo-agentico/especificacion-casos-de-uso.md) | Menciona el patrón y el caso de uso |
| 2 | Diseñar las clases con los roles del patrón y la secuencia de la comanda | Arquitecto UML | `docs/uml/*.puml` + PNG/SVG | Existen los `.puml` de clases y secuencia y sus exportaciones |
| 3 | Ajustar la fábrica: documentar la entrada explícita, la familia acotada y los errores | Desarrollador Java | `src/main/java/…` | Compila con `-Xlint:all -Werror` |
| 4 | Escribir pruebas por criterio | Tester QA | `src/test/java/…` | 16/16 pruebas JUnit en verde |
| 5 | Revisar comentarios, idioma y estructura | Revisor de calidad | Observaciones | 0 avisos de `javadoc -Xdoclint:all`; 0 identificadores en inglés |
| 6 | Redactar README, guía, flujo e infografía | Documentador | `README.md`, `docs/` | Documentos e infografía presentes |
| 7 | Ejecutar todo de principio a fin | Integrador (orquestador) | [`reporte-ejecucion.md`](../flujo-agentico/reportes/reporte-ejecucion.md) | La demostración crea 3 postres y calcula el total |
| 8 | **Revisión humana** de lo generado (sección 6) | Equipo | Lista de verificación firmada | Aprobación del equipo |

## 4. Agentes y herramientas utilizadas

| Agente o herramienta | Para qué se usó |
|----------------------|-----------------|
| Asistente de IA (Claude) en los roles de [`flujo-agentico/agentes/`](../flujo-agentico/agentes/) | Especificación, diseño, código, pruebas y documentación |
| `javac` (OpenJDK 21, destino Java 17) | Compilación con todas las advertencias como errores |
| JUnit 4.13.2 + Hamcrest 1.3 (en `lib/`) | Pruebas automatizadas |
| Reflexión de Java y lectura del `.class` | Comprobar que la fábrica devuelve `Postre`, que las clases concretas no son públicas y que el cliente no las menciona |
| `javadoc -Xdoclint:all` | Verificar que todo el código esté comentado |
| PlantUML (fuentes `.puml`) | Descripción oficial de los diagramas UML |
| Graphviz + Python | Exportación PNG/SVG de los diagramas (equivalente a los `.puml`, ver [`uml/README.md`](uml/README.md)) |
| Chrome sin interfaz + Python/Pillow | Generar la infografía PNG |
| `flujo-agentico/orquestador.sh` | Ejecutar las 7 compuertas de calidad y escribir el reporte |
| Git | Control de versiones del repositorio |

## 5. Archivos generados

| Archivo o carpeta | Contenido |
|-------------------|-----------|
| `src/main/java/com/thebear/cafeteria/fabricasimple/FabricaPostres.java` | Fábrica simple: decide qué postre crear |
| `src/main/java/com/thebear/cafeteria/fabricasimple/Postre.java` | Interfaz del producto |
| `src/main/java/com/thebear/cafeteria/fabricasimple/Postres.java` | Productos concretos con visibilidad de paquete |
| `src/main/java/com/thebear/cafeteria/fabricasimple/TipoPostre.java` | Entrada explícita y traducción del texto de la comanda |
| `src/main/java/com/thebear/cafeteria/casosdeuso/CasoUsoServirPostres.java` | CU-09: cliente de la fábrica |
| `src/test/java/…/fabricasimple/CriteriosAceptacionFabricaSimpleTest.java` | Pruebas de los criterios CA1 a CA3 |
| `src/test/java/…/casosdeuso/CasosDeUsoTest.java` | Prueba de integración del caso de uso |
| `docs/uml/diagrama-clases.puml` / `.png` / `.svg` | Diagrama de clases con los roles del patrón |
| `docs/uml/diagrama-secuencia.puml` / `.png` / `.svg` | Diagrama de secuencia de CU-09 |
| `docs/infografia_patron.png` | Infografía: definición, funcionamiento, cuándo usarlo, ventajas y limitaciones |
| `docs/patrones/03-fabrica-simple.md` | Guía del patrón |
| `docs/flujo_agentico.md` | Este documento |
| `flujo-agentico/reportes/reporte-ejecucion.md` | Evidencia de la última ejecución del orquestador |
| `README.md` | Documentación principal |

## 6. Validación humana

La IA propone; **el equipo decide y valida**. Durante el trabajo, el equipo tomó estas decisiones, que
cambiaron el resultado:

- Eligió la temática **cafetería "The Bear"** y pidió los patrones extendidos, cada uno en su carpeta.
- Pidió infografías con **fotografías reales**, en **formato imagen**, conservando el diseño original del
  proyecto y agregando la información de la infografía de referencia.
- Indicó que el código se ejecutará en **Visual Studio Code**, por lo que el README incluye esos pasos.
- Pidió aplicar a esta carpeta la misma estructura de entrega que a las actividades anteriores.
- Entregó los criterios de aceptación de esta actividad, que dieron origen a `CriteriosAceptacionFabricaSimpleTest`.

Antes de entregar, un integrante del equipo debe completar esta lista **ejecutando y leyendo** el proyecto:

| # | Verificación | Cómo comprobarla | ✔ |
|---|--------------|------------------|---|
| 1 | El proyecto compila y las 16 pruebas pasan en su computadora | `./scripts/compilar.sh && ./scripts/probar.sh` o ▶ *Run Tests* en VS Code | ☐ |
| 2 | La demostración sirve 3 postres, rechaza el tiramisú y suma $125.00 | `./scripts/ejecutar.sh` | ☐ |
| 3 | Puede explicar por qué `CasoUsoServirPostres` no puede hacer `new Brownie()` | `Postres.java` y README, sección 2 | ☐ |
| 4 | Puede explicar la limitación de la fábrica y la diferencia con Factory Method | README, secciones 3 y 4 | ☐ |
| 5 | El diagrama de clases muestra los roles del patrón y coincide con el código | `docs/uml/diagrama-clases.png` vs. `src/` | ☐ |
| 6 | El diagrama de secuencia corresponde al flujo de `CasoUsoServirPostres` | `docs/uml/diagrama-secuencia.png` | ☐ |
| 7 | La infografía es correcta, legible y sus fotos tienen crédito | `docs/infografia_patron.png`, `docs/infografia/fotos/CREDITOS.md` | ☐ |
| 8 | El equipo revisó y ajustó los textos generados por la IA | Lectura completa del README y de `docs/` | ☐ |

**Revisó:** ______________________ **Fecha:** ____________ **Observaciones:** ______________________________
