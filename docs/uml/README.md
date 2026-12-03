# Diagramas UML · Patrón Lazy Initialization

Las **fuentes oficiales** son los archivos PlantUML (`.puml`) de esta carpeta. Junto a cada uno está su
exportación en **PNG** y **SVG**.

| Diagrama | Tipo UML | Fuente PlantUML | Exportación |
|----------|----------|-----------------|-------------|
| Roles del patrón Lazy Initialization | **Clases** | [`diagrama-clases.puml`](diagrama-clases.puml) | [PNG](diagrama-clases.png) · [SVG](diagrama-clases.svg) |
| CU-11 Consultar el recetario de métodos solo cuando se necesita | **Secuencia** | [`diagrama-secuencia.puml`](diagrama-secuencia.puml) | [PNG](diagrama-secuencia.png) · [SVG](diagrama-secuencia.svg) |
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
| `«Contenedor perezoso»` | `Perezoso<T>` | Guarda el inicializador; crea el valor en el primer `obtener()` con *double-checked locking* |
| `«Propietario del recurso»` | `RecetarioBarra` | Define la carga costosa `cargarRecetas()` y cuenta cuántas veces ocurre |
| `«Recurso costoso (contenido)»` | `Receta` (dentro de `Map<String, Receta>`) | Lo que se carga una vez y se reutiliza |
| `«Consumidor»` | `PantallaBarra` | Consulta recetas sin saber si el recetario ya se cargó |
| `«Cliente»` | `CasoUsoConsultarRecetario` | Enciende la pantalla, consulta y comprueba las cargas |

La nota del diagrama resume el momento de inicialización y por qué es seguro con varios hilos.

## Diagrama de clases

![Diagrama de clases](diagrama-clases.png)

## Diagrama de secuencia

Muestra que crear el recetario **no** carga nada, que la primera consulta (`V60`) dispara `cargarRecetas()`
una sola vez y que la segunda consulta (`chemex`) recibe el **mismo** mapa sin volver a cargarlo.

![Diagrama de secuencia](diagrama-secuencia.png)

## Casos de uso y paquetes

| | |
|---|---|
| ![Casos de uso](diagrama-casos-de-uso.png) | ![Paquetes](diagrama-paquetes.png) |
