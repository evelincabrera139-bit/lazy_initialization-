package com.thebear.cafeteria.inicializacionperezosa;

import org.junit.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de los <b>criterios de aceptación</b> del patrón Lazy Initialization (extendido).
 *
 * <ul>
 *   <li><b>CA1</b>: el recurso no se crea mientras no se use; la primera solicitud lo inicializa y las
 *       siguientes reutilizan la misma instancia.</li>
 *   <li><b>CA2</b>: no hay creación anticipada, ocurre una sola inicialización y se conserva el
 *       comportamiento del recurso.</li>
 *   <li><b>CA3</b>: el caso admite acceso concurrente (varias tabletas): la inicialización es segura.</li>
 *   <li><b>CA4</b>: el README describe el costo evitado, el momento de inicialización y las limitaciones.</li>
 * </ul>
 */
public class CriteriosAceptacionInicializacionPerezosaTest {

    /** Hilos que compiten en las pruebas concurrentes. */
    private static final int HILOS = 32;

    /**
     * Crea una instancia de la clase de pruebas.
     */
    public CriteriosAceptacionInicializacionPerezosaTest() {
        // Sin estado inicial que configurar.
    }

    // ---------------------------------------------------------------- CA1

    /** CA1: crear el recetario y la pantalla, y mostrar la portada, no carga nada. */
    @Test
    public void ca1_noSeCreaMientrasNoSeUse() {
        RecetarioBarra recetario = new RecetarioBarra();
        PantallaBarra pantalla = new PantallaBarra(recetario);
        pantalla.mostrarPortada();
        assertFalse(recetario.estaCargado());
        assertEquals(0, recetario.obtenerVecesCargado());
    }

    /** CA1: la primera solicitud inicializa el recurso. */
    @Test
    public void ca1_laPrimeraSolicitudInicializa() {
        RecetarioBarra recetario = new RecetarioBarra();
        assertTrue(recetario.buscar("V60").isPresent());
        assertTrue(recetario.estaCargado());
        assertEquals(1, recetario.obtenerVecesCargado());
    }

    /** CA1: las solicitudes siguientes reutilizan la misma instancia del recurso. */
    @Test
    public void ca1_lasSiguientesReutilizanLaMismaInstancia() {
        RecetarioBarra recetario = new RecetarioBarra();
        Map<String, Receta> primera = recetario.obtenerCatalogo();
        recetario.buscar("chemex");
        recetario.contarRecetas();
        assertSame(primera, recetario.obtenerCatalogo());
        assertEquals(1, recetario.obtenerVecesCargado());
    }

    // ---------------------------------------------------------------- CA2

    /** CA2: el contenedor genérico no ejecuta el inicializador al crearse ni al preguntar su estado. */
    @Test
    public void ca2_noHayCreacionAnticipada() {
        AtomicInteger llamadas = new AtomicInteger();
        Perezoso<String> perezoso = new Perezoso<>(() -> "recurso-" + llamadas.incrementAndGet());
        assertFalse(perezoso.estaInicializado());
        assertFalse(perezoso.estaInicializado());
        assertEquals(0, llamadas.get());
    }

    /** CA2: muchas solicitudes producen una sola inicialización. */
    @Test
    public void ca2_ocurreUnaSolaInicializacion() {
        AtomicInteger llamadas = new AtomicInteger();
        Perezoso<String> perezoso = new Perezoso<>(() -> "recurso-" + llamadas.incrementAndGet());
        for (int i = 0; i < 100; i++) {
            assertEquals("recurso-1", perezoso.obtener());
        }
        assertEquals(1, llamadas.get());
        assertTrue(perezoso.estaInicializado());
    }

    /** CA2: el recurso perezoso se comporta igual que uno cargado de inmediato. */
    @Test
    public void ca2_seConservaElComportamientoDelRecurso() {
        RecetarioBarra recetario = new RecetarioBarra();
        Receta v60 = recetario.buscar("  v60 ").orElseThrow();
        assertEquals("V60", v60.nombre());
        assertEquals(15, v60.gramosCafe());
        assertEquals(250, v60.mililitros());
        assertEquals("1:17", v60.proporcion());
        assertEquals(4, recetario.contarRecetas());
        assertEquals(Optional.empty(), recetario.buscar("Sifón"));
        assertEquals(Optional.empty(), recetario.buscar(null));
        PantallaBarra pantalla = new PantallaBarra(recetario);
        assertEquals("No hay receta para \"Sifón\"", pantalla.consultar("Sifón"));
        assertTrue(pantalla.consultar("Prensa francesa").startsWith("Prensa francesa: 30 g / 480 ml"));
    }

    /** CA2: el recurso cargado es inmutable, igual que antes de aplicar el patrón. */
    @Test
    public void ca2_elRecursoCargadoEsInmutable() {
        Map<String, Receta> catalogo = new RecetarioBarra().obtenerCatalogo();
        assertThrows(UnsupportedOperationException.class, () -> catalogo.remove("v60"));
    }

    /** CA2: si la inicialización falla, no se guarda nada y la siguiente solicitud reintenta. */
    @Test
    public void ca2_unaFallaNoQuedaGuardada() {
        AtomicInteger intentos = new AtomicInteger();
        Perezoso<String> perezoso = new Perezoso<>(() -> {
            if (intentos.incrementAndGet() == 1) {
                throw new IllegalStateException("El servidor de recetas no respondió");
            }
            return "recetario";
        });
        assertThrows(IllegalStateException.class, perezoso::obtener);
        assertFalse(perezoso.estaInicializado());
        assertEquals("recetario", perezoso.obtener());
        assertEquals(2, intentos.get());
    }

    /** CA2: un inicializador nulo o que devuelve null es un error definido. */
    @Test
    public void ca2_inicializadorNuloOQueDevuelveNullEsError() {
        assertThrows(NullPointerException.class, () -> new Perezoso<String>(null));
        Perezoso<String> perezoso = new Perezoso<>(() -> null);
        assertEquals("El inicializador devolvió null",
                assertThrows(IllegalStateException.class, perezoso::obtener).getMessage());
        assertFalse(perezoso.estaInicializado());
    }

    // ---------------------------------------------------------------- CA3

    /**
     * CA3: 32 hilos piden a la vez un valor lento; se inicializa una sola vez y todos reciben la
     * misma instancia.
     *
     * @throws Exception si falla la espera de los hilos
     */
    @Test
    public void ca3_inicializacionSeguraConHilosSimultaneos() throws Exception {
        AtomicInteger llamadas = new AtomicInteger();
        Perezoso<List<String>> perezoso = new Perezoso<>(() -> {
            llamadas.incrementAndGet();
            dormir(50);                                   // ventana amplia para provocar la carrera
            return List.of("V60", "Chemex");
        });
        Set<Object> instancias = recolectarEnParalelo(perezoso::obtener);
        assertEquals(1, llamadas.get());
        assertEquals(1, instancias.size());
    }

    /**
     * CA3: varias tabletas consultan a la vez el recetario real; se carga una sola vez.
     *
     * @throws Exception si falla la espera de los hilos
     */
    @Test
    public void ca3_elRecetarioSeCargaUnaVezConTabletasSimultaneas() throws Exception {
        RecetarioBarra recetario = new RecetarioBarra();
        Set<Object> catalogos = recolectarEnParalelo(recetario::obtenerCatalogo);
        assertEquals(1, recetario.obtenerVecesCargado());
        assertEquals(1, catalogos.size());
        assertSame(catalogos.iterator().next(), recetario.obtenerCatalogo());
    }

    /**
     * Ejecuta la solicitud en {@link #HILOS} hilos que arrancan al mismo tiempo y devuelve las
     * instancias distintas (por identidad) que obtuvieron.
     *
     * @param solicitud lo que pide cada hilo
     * @return conjunto de instancias distintas recibidas
     * @throws Exception si un hilo falla o no termina a tiempo
     */
    private static Set<Object> recolectarEnParalelo(Supplier<?> solicitud) throws Exception {
        ExecutorService hilos = Executors.newFixedThreadPool(HILOS);
        CountDownLatch salida = new CountDownLatch(1);
        List<Future<Object>> resultados = new ArrayList<>();
        for (int i = 0; i < HILOS; i++) {
            resultados.add(hilos.submit(() -> {
                salida.await();
                return (Object) solicitud.get();
            }));
        }
        salida.countDown();
        Set<Object> instancias = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Future<Object> resultado : resultados) {
            instancias.add(resultado.get(10, TimeUnit.SECONDS));
        }
        hilos.shutdown();
        assertTrue(hilos.awaitTermination(10, TimeUnit.SECONDS));
        return instancias;
    }

    /**
     * Pausa el hilo actual.
     *
     * @param milisegundos duración de la pausa
     */
    private static void dormir(long milisegundos) {
        try {
            Thread.sleep(milisegundos);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
        }
    }

    // ---------------------------------------------------------------- CA4

    /**
     * CA4: el README describe el costo evitado, el momento de inicialización y las limitaciones.
     *
     * @throws IOException si no se puede leer el README
     */
    @Test
    public void ca4_elReadmeDescribeCostoMomentoYLimitaciones() throws IOException {
        String readme = Files.readString(Path.of("README.md"), StandardCharsets.UTF_8);
        assertTrue(readme.contains("## 3. Costo evitado"));
        assertTrue(readme.contains("## 4. Momento de inicialización"));
        assertTrue(readme.contains("## 5. Acceso concurrente: inicialización segura"));
        assertTrue(readme.contains("## 6. Limitaciones"));
    }
}
