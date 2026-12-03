# ☕ Cafetería The Bear — Patrón Lazy Initialization (extendido)

Caso de uso del proyecto personal **Cafetería The Bear** que aplica **Lazy Initialization** (inicialización
perezosa) en Java: el recetario de métodos de la barra **no se carga al encender la pantalla**, sino en la
**primera consulta**, y las consultas siguientes **reutilizan la misma instancia**, aunque varias tabletas
consulten al mismo tiempo.

![Infografía del patrón](docs/infografia_patron.png)

## Contenido

1. [Problema y caso de uso](#1-problema-y-caso-de-uso)
2. [Patrón aplicado](#2-patrón-aplicado)
3. [Costo evitado](#3-costo-evitado)
4. [Momento de inicialización](#4-momento-de-inicialización)
5. [Acceso concurrente: inicialización segura](#5-acceso-concurrente-inicialización-segura)
6. [Limitaciones](#6-limitaciones)
7. [Estructura de carpetas](#7-estructura-de-carpetas)
8. [Requisitos](#8-requisitos)
9. [Instrucciones para ejecutar](#9-instrucciones-para-ejecutar)
10. [Pruebas: comando y resultado](#10-pruebas-comando-y-resultado)
11. [UML, infografía y flujo agéntico](#11-uml-infografía-y-flujo-agéntico)

## 1. Problema y caso de uso

**Problema.** La barra de The Bear tiene tabletas con un **recetario de métodos** (V60, Chemex, prensa
francesa y cold brew). En un sistema real el recetario incluye fotos y videos y se lee de disco o de un
servidor: **cargarlo es costoso** (aquí se simulan 150 ms). Si se cargara al encender la pantalla, se pagaría
ese costo en cada arranque, aunque en muchos turnos nadie lo consulte. Además, la barra tiene **varias
tabletas**: si consultan a la vez, no debe cargarse dos veces.

**Caso de uso CU-11 · Consultar el recetario de métodos solo cuando se necesita.**

| | |
|---|---|
| **Actor** | Barista |
| **Precondición** | La pantalla de la barra está encendida; el recetario aún no se carga |
| **Flujo principal** | 1. Se enciende la pantalla y se muestra la portada (sin cargar nada). 2. El barista consulta la receta de **V60**: esa primera consulta carga el recetario. 3. Consulta **Chemex** y **Sifón**: se reutiliza el mismo recetario. |
| **Flujo concurrente** | En el turno de la tarde, **tres tabletas** consultan a la vez un recetario recién creado: se carga **una sola vez** |
| **Flujos alternos** | Método sin receta (Sifón) → "No hay receta para…"; si la carga falla, no se guarda nada y la siguiente consulta reintenta |
| **Postcondición** | 1 carga para 3 consultas; 1 carga para 3 tabletas simultáneas |

## 2. Patrón aplicado

**Lazy Initialization**: se guarda **cómo** crear un recurso costoso y se crea **solo cuando alguien lo pide
por primera vez**; después se reutiliza la misma instancia.

| Rol | Elemento | Responsabilidad |
|-----|----------|-----------------|
| Contenedor perezoso | [`Perezoso<T>`](src/main/java/com/thebear/cafeteria/inicializacionperezosa/Perezoso.java) | Guarda el inicializador (`Supplier`) y crea el valor en el primer `obtener()`, de forma segura entre hilos |
| Propietario del recurso | [`RecetarioBarra`](src/main/java/com/thebear/cafeteria/inicializacionperezosa/RecetarioBarra.java) | Define la carga costosa `cargarRecetas()` y cuenta cuántas veces ocurre |
| Recurso costoso | `Map<String, Receta>` de [`Receta`](src/main/java/com/thebear/cafeteria/inicializacionperezosa/Receta.java) | Se crea una vez y se reutiliza |
| Consumidor | [`PantallaBarra`](src/main/java/com/thebear/cafeteria/inicializacionperezosa/PantallaBarra.java) | Consulta recetas sin saber si el recetario ya se cargó |
| Cliente | [`CasoUsoConsultarRecetario`](src/main/java/com/thebear/cafeteria/casosdeuso/CasoUsoConsultarRecetario.java) | Enciende la pantalla, consulta y comprueba las cargas |

```java
public final class RecetarioBarra {
    // Solo se guarda CÓMO cargar; el constructor no carga nada.
    private final Perezoso<Map<String, Receta>> recetas = new Perezoso<>(this::cargarRecetas);

    public Optional<Receta> buscar(String nombre) {
        …
        return Optional.ofNullable(recetas.obtener().get(clave));   // la 1.ª llamada dispara la carga
    }

    public boolean estaCargado() {
        return recetas.estaInicializado();                          // consulta el estado sin cargar
    }
}
```

## 3. Costo evitado

| Sin Lazy Initialization | Con Lazy Initialization |
|-------------------------|-------------------------|
| Cada arranque de la pantalla paga ~150 ms de carga (en un sistema real: leer fotos, videos y pasos de disco o de un servidor) | Encender la pantalla cuesta **0 ms** de carga |
| La memoria del recetario se ocupa aunque nadie lo consulte | La memoria solo se ocupa si alguien consulta |
| Varias tabletas podrían cargar el recetario por separado | Una sola carga, compartida por todas las consultas |

En un turno en que **nadie** consulta el recetario, el costo evitado es **total**. En un turno en que sí se
consulta, se paga **una vez** (en la primera consulta) y no en cada consulta: la demostración hace 3 consultas
con 1 sola carga. El costo simulado está en `RecetarioBarra.COSTO_CARGA_MS`.

## 4. Momento de inicialización

| Acción | ¿Carga el recetario? | Por qué |
|--------|----------------------|---------|
| `new RecetarioBarra()` | **No** | El constructor solo crea el `Perezoso` con la referencia a `cargarRecetas` |
| `new PantallaBarra(recetario)` / `mostrarPortada()` | **No** | La portada no necesita recetas |
| `estaCargado()` | **No** | Solo pregunta si ya existe el valor |
| **Primera** `buscar(…)`, `contarRecetas()` o `consultar(…)` | **Sí, una vez** | `Perezoso.obtener()` encuentra `valor == null` y ejecuta el inicializador |
| Solicitudes siguientes | **No** | `obtener()` devuelve el mismo mapa guardado |
| Varias tabletas en la primera solicitud | **Sí, una sola vez** | Una tableta carga; las demás esperan el candado y reciben el mismo mapa |

Es decir, la inicialización ocurre **justo antes del primer uso real** del recurso, en el hilo de quien lo
pide primero. Después de inicializar, `Perezoso` libera el inicializador (`inicializador = null`).

## 5. Acceso concurrente: inicialización segura

El caso **sí admite acceso concurrente**: la barra tiene varias tabletas que pueden consultar al mismo tiempo.
Por eso `Perezoso<T>` usa ***double-checked locking*** con un campo `volatile`:

```java
private volatile T valor;

public T obtener() {
    T resultado = valor;
    if (resultado == null) {                    // 1.ª comprobación, sin candado (camino rápido)
        synchronized (this) {
            resultado = valor;
            if (resultado == null) {            // 2.ª comprobación, con candado
                resultado = inicializador.get();
                if (resultado == null) {
                    throw new IllegalStateException("El inicializador devolvió null");
                }
                valor = resultado;              // publicación segura gracias a volatile
                inicializador = null;
            }
        }
    }
    return resultado;
}
```

- **Una sola inicialización:** solo un hilo a la vez entra al bloque `synchronized`; el segundo que entra ya
  encuentra el valor y no lo vuelve a crear.
- **Publicación segura:** `volatile` garantiza que los demás hilos vean el mapa **completamente construido**,
  nunca a medias.
- **Sin costo después:** una vez creado, `obtener()` ya no toma el candado.

**Cómo se prueba:** `ca3_inicializacionSeguraConHilosSimultaneos` y
`ca3_elRecetarioSeCargaUnaVezConTabletasSimultaneas` lanzan **32 hilos** que esperan una misma señal
(`CountDownLatch`) y piden el recurso al mismo tiempo; el inicializador tarda 50–150 ms para que la carrera sea
real. Se comprueba que hubo **una sola inicialización** y que los 32 hilos recibieron **la misma instancia**.
Como contraprueba, al quitar el bloque `synchronized` de `Perezoso` estas dos pruebas (y la del caso de uso)
**fallan**: la carga ocurre varias veces, así que las pruebas sí detectan una inicialización insegura.

## 6. Limitaciones

- **La primera solicitud es más lenta:** quien consulta primero paga los 150 ms; si ese momento es crítico
  (por ejemplo, en plena hora pico), conviene precargar al abrir.
- **Los errores aparecen tarde:** si el recetario está dañado, se descubre en la primera consulta, no al
  arrancar. Si la carga falla, no se guarda nada y la siguiente consulta **reintenta** (prueba
  `ca2_unaFallaNoQuedaGuardada`), lo que puede repetir un costo alto si el error persiste.
- **Complejidad con hilos:** una versión ingenua (`if (valor == null) valor = cargar();`) puede cargar dos
  veces o publicar un objeto a medias; por eso se usa *double-checked locking* con `volatile`.
- **No hay invalidación:** una vez cargado, el recetario no se recarga; si las recetas cambian durante el
  turno, habría que crear un recetario nuevo.
- **Comportamiento menos predecible:** el momento exacto del costo depende de quién consulta primero, lo que
  complica medir tiempos y depurar.
- **No vale la pena para objetos baratos:** si crear el recurso cuesta poco, la indirección solo añade código.

## 7. Estructura de carpetas

```text
li-the-bear/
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
│   │   │   └── CasoUsoConsultarRecetario.java     ← CU-11 (cliente)
│   │   └── inicializacionperezosa/
│   │       ├── Perezoso.java                      ← contenedor perezoso, seguro entre hilos
│   │       ├── RecetarioBarra.java                ← propietario del recurso costoso
│   │       ├── Receta.java                        ← contenido del recurso
│   │       └── PantallaBarra.java                 ← consumidor
│   └── test/java/com/thebear/cafeteria/
│       ├── casosdeuso/CasosDeUsoTest.java
│       └── inicializacionperezosa/CriteriosAceptacionInicializacionPerezosaTest.java  ← CA1 a CA4
├── docs/
│   ├── flujo_agentico.md              ← flujo de trabajo asistido y validación humana
│   ├── infografia_patron.png          ← infografía del patrón
│   ├── infografia/                    ← fotos, créditos y generador de la infografía
│   ├── patrones/05-inicializacion-perezosa.md  ← guía del patrón
│   └── uml/                           ← fuentes .puml y exportaciones PNG/SVG
└── flujo-agentico/
    ├── agentes/                       ← los 6 agentes del flujo
    ├── especificacion-casos-de-uso.md
    ├── orquestador.sh                 ← ejecuta las 7 compuertas de calidad
    └── reportes/reporte-ejecucion.md
```

## 8. Requisitos

- **JDK 17 o superior** (probado con OpenJDK 21). Comprobar con `java -version`.
- **Visual Studio Code** con la extensión *Extension Pack for Java* (Microsoft), o cualquier IDE Java.
- Opcional: **Maven 3.8+**. JUnit y Hamcrest ya vienen en `lib/`, así que los scripts no necesitan internet.
- Opcional, para regenerar diagramas: **PlantUML**, o Graphviz + Python 3.
- Opcional, para regenerar la infografía: Python 3 con Pillow y Google Chrome o Chromium.

## 9. Instrucciones para ejecutar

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
   CAFETERÍA THE BEAR · Patrón Lazy Initialization
==============================================

▶ CU-11 Consultar el recetario de métodos solo cuando se necesita  [Lazy Initialization]
----------------------------------------------
  Pantalla encendida: The Bear · Barra de métodos · Toca un método para ver su receta
  ¿Recetario cargado al encender? No (se evitan 150 ms de carga si nadie consulta)
  Consulta 1 → V60: 15 g / 250 ml (1:17) → Enjuagar filtro | Bloom 30 s con 45 ml | Verter en espiral hasta 250 ml
  ¿Recetario cargado ahora? Sí
  Consulta 2 → Chemex: 30 g / 500 ml (1:17) → Filtro doble capa | Bloom 45 s | Tres vertidos lentos
  Consulta 3 → No hay receta para "Sifón"
  Veces que se cargó el recetario: 1 (para 4 recetas y 3 consultas)
  Turno de la tarde: 3 tabletas consultan a la vez → veces cargado: 1
```

## 10. Pruebas: comando y resultado

```bash
./scripts/compilar.sh && ./scripts/probar.sh     # o: mvn test   ·   en VS Code: 🧪 Testing → ▶ Run Tests
```

Resultado:

```text
=== Ejecutando pruebas JUnit ===
JUnit version 4.13.2
..............
Time: 1.5

OK (14 tests)
```

(El tiempo incluye las cargas simuladas de 150 ms y las pruebas concurrentes.)

**Trazabilidad de los criterios de aceptación** (todas en
[`CriteriosAceptacionInicializacionPerezosaTest`](src/test/java/com/thebear/cafeteria/inicializacionperezosa/CriteriosAceptacionInicializacionPerezosaTest.java), 12 pruebas):

| Criterio | Pruebas |
|----------|---------|
| **CA1** · No se crea mientras no se use; la primera solicitud inicializa y las siguientes reutilizan la misma instancia | `ca1_noSeCreaMientrasNoSeUse`, `ca1_laPrimeraSolicitudInicializa`, `ca1_lasSiguientesReutilizanLaMismaInstancia` |
| **CA2** · Sin creación anticipada, una sola inicialización y comportamiento conservado | `ca2_noHayCreacionAnticipada`, `ca2_ocurreUnaSolaInicializacion` (100 solicitudes), `ca2_seConservaElComportamientoDelRecurso`, `ca2_elRecursoCargadoEsInmutable`, `ca2_unaFallaNoQuedaGuardada`, `ca2_inicializadorNuloOQueDevuelveNullEsError` |
| **CA3** · Inicialización segura con acceso concurrente | `ca3_inicializacionSeguraConHilosSimultaneos` (32 hilos), `ca3_elRecetarioSeCargaUnaVezConTabletasSimultaneas` (32 hilos) |
| **CA4** · README: costo evitado, momento de inicialización y limitaciones | `ca4_elReadmeDescribeCostoMomentoYLimitaciones` (comprueba las secciones 3 a 6 de este documento) |

Además: [`CasosDeUsoTest`](src/test/java/com/thebear/cafeteria/casosdeuso/CasosDeUsoTest.java) (2 pruebas del caso de uso completo).

El flujo completo (compilación, pruebas, Javadoc sin avisos, diagramas, documentación y demostración) se
comprueba con `./flujo-agentico/orquestador.sh`; su último resultado está en
[`flujo-agentico/reportes/reporte-ejecucion.md`](flujo-agentico/reportes/reporte-ejecucion.md).

## 11. UML, infografía y flujo agéntico

- **UML** ([`docs/uml/`](docs/uml/)): fuentes PlantUML (`.puml`) y exportaciones PNG/SVG.

  | Diagrama de clases (roles del patrón) | Diagrama de secuencia (CU-11) |
  |---|---|
  | ![Clases](docs/uml/diagrama-clases.png) | ![Secuencia](docs/uml/diagrama-secuencia.png) |

- **Infografía** ([`docs/infografia_patron.png`](docs/infografia_patron.png)): definición, funcionamiento,
  momento de inicialización, cuándo usarlo, ventajas y limitaciones, con fotografías reales.
- **Flujo agéntico** ([`docs/flujo_agentico.md`](docs/flujo_agentico.md)): objetivo, entradas, pasos, agentes y
  herramientas, archivos generados y validación humana.
- **Guía del patrón**: [`docs/patrones/05-inicializacion-perezosa.md`](docs/patrones/05-inicializacion-perezosa.md).

---

<sub>Proyecto académico. "The Bear" es el nombre de la cafetería del proyecto personal; las fotografías
son reales, de licencia libre y se acreditan en `docs/infografia/fotos/CREDITOS.md`.</sub>
