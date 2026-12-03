package com.thebear.cafeteria.inicializacionperezosa;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Recetario de métodos de preparación de la barra.
 *
 * <p>Cargar el recetario es <b>costoso</b> (en un sistema real se leería de
 * disco o de un servidor, con fotos y videos). Como muchos turnos nunca lo
 * consultan, no se carga al abrir la cafetería: se usa un
 * {@link Perezoso} para cargarlo <b>la primera vez que se necesita</b>.</p>
 */
public final class RecetarioBarra {

    /**
     * Costo simulado de la carga, en milisegundos (en un sistema real: leer de disco o de un
     * servidor un recetario con fotos y videos).
     */
    public static final long COSTO_CARGA_MS = 150;

    /** Recetas indexadas por nombre en minúsculas; se cargan de forma perezosa. */
    private final Perezoso<Map<String, Receta>> recetas = new Perezoso<>(this::cargarRecetas);

    /** Veces que se ejecutó la carga costosa (para comprobar que es solo una). */
    private final AtomicInteger vecesCargado = new AtomicInteger();

    /**
     * Crea el recetario <b>sin</b> cargar ninguna receta todavía.
     */
    public RecetarioBarra() {
        // Intencionalmente vacío: la carga ocurre en el primer uso.
    }

    /**
     * Carga costosa del recetario. Solo la invoca {@link Perezoso#obtener()}.
     *
     * @return recetas indexadas por nombre
     */
    private Map<String, Receta> cargarRecetas() {
        vecesCargado.incrementAndGet();
        simularLecturaLenta();
        Map<String, Receta> mapa = new LinkedHashMap<>();
        for (Receta receta : List.of(
                new Receta("V60", 15, 250, List.of("Enjuagar filtro", "Bloom 30 s con 45 ml", "Verter en espiral hasta 250 ml")),
                new Receta("Chemex", 30, 500, List.of("Filtro doble capa", "Bloom 45 s", "Tres vertidos lentos")),
                new Receta("Prensa francesa", 30, 480, List.of("Molienda gruesa", "Infusión 4 min", "Presionar despacio")),
                new Receta("Cold brew", 100, 1000, List.of("Molienda gruesa", "Reposo 18 h en frío", "Filtrar dos veces")))) {
            mapa.put(receta.nombre().toLowerCase(Locale.ROOT), receta);
        }
        return Map.copyOf(mapa);
    }

    /**
     * Simula el tiempo que tarda una lectura lenta (20 ms).
     */
    private static void simularLecturaLenta() {
        try {
            Thread.sleep(COSTO_CARGA_MS);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Busca una receta por nombre. <b>La primera búsqueda dispara la carga.</b>
     *
     * @param nombre nombre del método (no distingue mayúsculas)
     * @return la receta, o vacío si no existe
     */
    public Optional<Receta> buscar(String nombre) {
        if (nombre == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(recetas.obtener().get(nombre.trim().toLowerCase(Locale.ROOT)));
    }

    /**
     * Número de recetas. También dispara la carga si no se ha hecho.
     *
     * @return cantidad de recetas
     */
    public int contarRecetas() {
        return recetas.obtener().size();
    }

    /**
     * Indica si el recetario ya se cargó (no dispara la carga).
     *
     * @return {@code true} si ya está en memoria
     */
    public boolean estaCargado() {
        return recetas.estaInicializado();
    }

    /**
     * Acceso al catálogo cargado, para comprobar en las pruebas que todas las solicitudes
     * reciben la <b>misma instancia</b>. Dispara la carga si no se ha hecho.
     *
     * @return el mapa de recetas (siempre el mismo objeto)
     */
    Map<String, Receta> obtenerCatalogo() {
        return recetas.obtener();
    }

    /**
     * Veces que se ejecutó la carga costosa.
     *
     * @return debe ser 0 (aún sin usar) o 1
     */
    public int obtenerVecesCargado() {
        return vecesCargado.get();
    }
}
