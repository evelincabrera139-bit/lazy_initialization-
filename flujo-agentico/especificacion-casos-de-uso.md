# Especificación del caso de uso — Cafetería The Bear · Lazy Initialization

> **Entregable del agente:** Analista de dominio · **Entrada del flujo agéntico**
> Este documento es lo primero que se escribe; todos los demás agentes trabajan a partir de él.

## 1. Contexto del negocio

**Cafetería The Bear** es una cafetería de especialidad con barra de café, cocina de sándwiches
y panadería propia. Atiende clientes que comen **en mesa** o piden **para llevar**.
El sistema modela la operación diaria para poner en práctica el patrón de creación **Lazy Initialization** (patrón extendido).

### Actores

| Actor | Descripción |
|-------|-------------|
| Barista | Consulta en las tabletas de la barra la receta de cada método de preparación. |

## 2. Caso de uso

### CU-11 · Consultar el recetario de métodos solo cuando se necesita — **Lazy Initialization**
- **Problema:** Cargar el recetario de métodos (V60, Chemex, prensa francesa, cold brew, con fotos y videos en un sistema real) cuesta ~150 ms. Muchos turnos nunca lo consultan, pero cargarlo al encender la pantalla obligaría a pagar ese costo en cada arranque.
- **Flujo principal:** 1) Se enciende la pantalla de la barra: el recetario **no** se carga. 2) El barista consulta la receta de V60: esa primera consulta carga el recetario. 3) Las consultas siguientes (Chemex, sifón) reutilizan el mismo recetario, sin volver a cargarlo.
- **Acceso concurrente:** la barra tiene **varias tabletas** que pueden consultar al mismo tiempo; aun así, el recetario se carga una sola vez y todas reciben la misma instancia.
- **Flujos alternos:** método sin receta (sifón) → "No hay receta para…"; la carga falla → no se guarda nada y la siguiente consulta reintenta; el inicializador devuelve `null` → `IllegalStateException`.
- **Resultado esperado:** recetario sin cargar al encender, 1 carga para 3 consultas y 1 carga con 3 tabletas simultáneas.
- **Criterios de aceptación:** (CA1) el recurso no se crea mientras no se use; la primera solicitud lo inicializa y las siguientes reutilizan la misma instancia; (CA2) pruebas de no creación anticipada, una sola inicialización y comportamiento conservado; (CA3) inicialización segura con acceso concurrente, probada; (CA4) el README describe el costo evitado, el momento de inicialización y las limitaciones.

## 3. Requisitos no funcionales

1. Java 17 o superior, sin dependencias de producción (solo JUnit 4 para pruebas).
2. Todos los identificadores, textos y comentarios **en español**.
3. Cada clase, método y atributo con comentario Javadoc (verificado con `-Xdoclint:all`).
4. Compilación sin advertencias (`-Xlint:all -Werror`).
5. La inicialización debe ser segura entre hilos.
