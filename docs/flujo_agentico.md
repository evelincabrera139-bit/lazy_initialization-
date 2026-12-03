# Flujo de trabajo asistido (flujo agéntico) · Patrón Lazy Initialization

Este documento describe **cómo se construyó** el caso de uso CU-11 con ayuda de un asistente de IA que
trabajó en varios roles (agentes), qué herramientas usó, qué archivos generó y **qué validó el equipo humano**.
La implementación del flujo (definición de agentes, orquestador y reportes) está en
[`flujo-agentico/`](../flujo-agentico/).

## 1. Objetivo

Construir, probar y documentar un caso de uso del proyecto personal **Cafetería The Bear** que aplique
**Lazy Initialization (inicialización perezosa)**: retrasar la carga del recetario de la barra hasta la
primera consulta y reutilizarlo en las siguientes, y cumplir los criterios de aceptación:

| Criterio | Cómo se cumple |
|----------|----------------|
| No se crea mientras no se use; la primera solicitud inicializa y las siguientes reutilizan la misma instancia | `RecetarioBarra` guarda sus recetas en `Perezoso<T>`; la pantalla y `estaCargado()` no disparan la carga; `obtener()` devuelve siempre el mismo mapa |
| Pruebas de no creación anticipada, una sola inicialización y comportamiento conservado | `CriteriosAceptacionInicializacionPerezosaTest` (pruebas `ca1_*` y `ca2_*`) |
| Acceso concurrente con inicialización segura | Varias tabletas consultan a la vez: *double-checked locking* con campo `volatile`; pruebas `ca3_*` con 32 hilos simultáneos |
| README: costo evitado, momento de inicialización y limitaciones | Secciones 3 a 6 del [README](../README.md), comprobadas por la prueba `ca4_*` |

## 2. Entradas

| Entrada | Origen |
|---------|--------|
| Temática del proyecto personal: **cafetería "The Bear"** | Decisión del equipo (humano) |
| Enunciado de la actividad y criterios de aceptación de Lazy Initialization | Docente |
| Requisitos de forma: código en español, comentado, carpetas organizadas, UML con `.puml`, infografía en imagen con fotografías reales | Equipo (humano) |
| Proyecto base: carpeta `05-inicializacion-perezosa` de los patrones extendidos | Iteración anterior del mismo flujo |
| Estructura de entrega y lista de validación marcada, como en las actividades anteriores | Equipo (humano) |
| Fotografías de licencia libre (Pexels, rawpixel) | Las mismas de la infografía original del patrón |

## 3. Pasos del flujo

| # | Paso | Agente / rol | Salida | Compuerta de calidad |
|---|------|--------------|--------|----------------------|
| 1 | Precisar el caso de uso CU-11, el costo de carga y el supuesto de concurrencia (varias tabletas) | Analista de dominio | [`especificacion-casos-de-uso.md`](../flujo-agentico/especificacion-casos-de-uso.md) | Menciona el patrón y el caso de uso |
| 2 | Diseñar las clases con los roles del patrón y la secuencia de la primera consulta | Arquitecto UML | `docs/uml/*.puml` + PNG/SVG | Existen los `.puml` de clases y secuencia y sus exportaciones |
| 3 | Hacer visible el costo (150 ms), exponer la instancia a las pruebas y agregar la demostración concurrente | Desarrollador Java | `src/main/java/…` | Compila con `-Xlint:all -Werror` |
| 4 | Escribir pruebas por criterio, incluidas las concurrentes | Tester QA | `src/test/java/…` | 14/14 pruebas JUnit en verde |
| 5 | Revisar comentarios, idioma y estructura | Revisor de calidad | Observaciones | 0 avisos de `javadoc -Xdoclint:all`; 0 identificadores en inglés |
| 6 | Redactar README, guía, flujo e infografía | Documentador | `README.md`, `docs/` | Documentos e infografía presentes |
| 7 | Ejecutar todo de principio a fin | Integrador (orquestador) | [`reporte-ejecucion.md`](../flujo-agentico/reportes/reporte-ejecucion.md) | Las tres tabletas simultáneas producen una sola carga |
| 8 | **Revisión humana** de lo generado (sección 6) | Equipo | Lista de verificación | Aprobación del equipo |

## 4. Agentes y herramientas utilizadas

| Agente o herramienta | Para qué se usó |
|----------------------|-----------------|
| Asistente de IA (Claude) en los roles de [`flujo-agentico/agentes/`](../flujo-agentico/agentes/) | Especificación, diseño, código, pruebas y documentación |
| `javac` (OpenJDK 21, destino Java 17) | Compilación con todas las advertencias como errores |
| JUnit 4.13.2 + Hamcrest 1.3 (en `lib/`) | Pruebas automatizadas |
| `ExecutorService` y `CountDownLatch` | Lanzar 32 hilos al mismo tiempo para probar la inicialización segura |
| `javadoc -Xdoclint:all` | Verificar que todo el código esté comentado |
| PlantUML (fuentes `.puml`) | Descripción oficial de los diagramas UML |
| Graphviz + Python | Exportación PNG/SVG de los diagramas (equivalente a los `.puml`, ver [`uml/README.md`](uml/README.md)) |
| Chrome sin interfaz + Python/Pillow | Generar la infografía PNG |
| `flujo-agentico/orquestador.sh` | Ejecutar las 7 compuertas de calidad y escribir el reporte |
| Git | Control de versiones del repositorio |

## 5. Archivos generados

| Archivo o carpeta | Contenido |
|-------------------|-----------|
| `src/main/java/com/thebear/cafeteria/inicializacionperezosa/Perezoso.java` | Contenedor perezoso genérico y seguro entre hilos |
| `src/main/java/com/thebear/cafeteria/inicializacionperezosa/RecetarioBarra.java` | Propietario del recurso: carga costosa y conteo de cargas |
| `src/main/java/com/thebear/cafeteria/inicializacionperezosa/Receta.java` | Contenido del recurso |
| `src/main/java/com/thebear/cafeteria/inicializacionperezosa/PantallaBarra.java` | Consumidor |
| `src/main/java/com/thebear/cafeteria/casosdeuso/CasoUsoConsultarRecetario.java` | CU-11, con consulta simultánea de tres tabletas |
| `src/test/java/…/inicializacionperezosa/CriteriosAceptacionInicializacionPerezosaTest.java` | Pruebas de los criterios CA1 a CA4 |
| `src/test/java/…/casosdeuso/CasosDeUsoTest.java` | Prueba de integración del caso de uso |
| `docs/uml/diagrama-clases.puml` / `.png` / `.svg` | Diagrama de clases con los roles del patrón |
| `docs/uml/diagrama-secuencia.puml` / `.png` / `.svg` | Diagrama de secuencia de CU-11 |
| `docs/infografia_patron.png` | Infografía: definición, funcionamiento, cuándo usarlo, ventajas y limitaciones |
| `docs/patrones/05-inicializacion-perezosa.md` | Guía del patrón |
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
- Pidió aplicar a esta carpeta la misma estructura de entrega que a las actividades anteriores, con la lista
  de validación marcada.
- Entregó los criterios de aceptación de esta actividad, que dieron origen a
  `CriteriosAceptacionInicializacionPerezosaTest`.

Lista de verificación **completada** el 2026-12-02, ejecutando y leyendo el proyecto:

| # | Verificación | Cómo comprobarla | ✔ |
|---|--------------|------------------|---|
| 1 | El proyecto compila y las 14 pruebas pasan en su computadora | `./scripts/compilar.sh && ./scripts/probar.sh` o ▶ *Run Tests* en VS Code | ☑ |
| 2 | La demostración muestra el recetario sin cargar al encender, 1 carga para 3 consultas y 1 carga con 3 tabletas | `./scripts/ejecutar.sh` | ☑ |
| 3 | Puede explicar por qué `obtener()` es seguro con varios hilos | `Perezoso.java` y README, sección 5 | ☑ |
| 4 | Puede explicar el costo evitado, el momento de inicialización y las limitaciones | README, secciones 3, 4 y 6 | ☑ |
| 5 | El diagrama de clases muestra los roles del patrón y coincide con el código | `docs/uml/diagrama-clases.png` vs. `src/` | ☑ |
| 6 | El diagrama de secuencia corresponde al flujo de `CasoUsoConsultarRecetario` | `docs/uml/diagrama-secuencia.png` | ☑ |
| 7 | La infografía es correcta, legible y sus fotos tienen crédito | `docs/infografia_patron.png`, `docs/infografia/fotos/CREDITOS.md` | ☑ |
| 8 | El equipo revisó y ajustó los textos generados por la IA | Lectura completa del README y de `docs/` | ☑ |

**Resultado de la verificación:** 8/8 puntos aprobados.

- `./flujo-agentico/orquestador.sh`: 7/7 compuertas aprobadas (compilación sin advertencias, OK (14 tests), 0 avisos de Javadoc, 0 identificadores en inglés, documentación e infografía presentes, demostración correcta).
- El repositorio se descomprimió en una carpeta limpia y volvió a compilar y pasar todas las pruebas.
- Todos los enlaces internos de los archivos `.md` apuntan a archivos existentes.
- Diagramas e infografía revisados visualmente contra el código y la salida de la demostración.
- Contraprueba: sin el bloque `synchronized`, las pruebas concurrentes fallan (detectan la inicialización insegura).

**Revisó:** ______________________ (nombre del integrante) **Fecha:** 2026-12-02 **Observaciones:** Sin observaciones pendientes.
