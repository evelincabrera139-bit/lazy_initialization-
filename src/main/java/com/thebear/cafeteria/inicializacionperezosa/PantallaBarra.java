package com.thebear.cafeteria.inicializacionperezosa;

import java.util.Objects;

/**
 * Pantalla táctil de la barra. Es el <b>cliente</b> del recetario.
 *
 * <p>Al encender la pantalla se muestra la portada sin tocar el recetario:
 * el arranque es rápido. Solo cuando un barista consulta una receta se
 * paga el costo de cargarlo.</p>
 */
public class PantallaBarra {

    /** Recetario (todavía sin cargar al crear la pantalla). */
    private final RecetarioBarra recetario;

    /**
     * Crea la pantalla con su recetario.
     *
     * @param recetario recetario de la barra
     */
    public PantallaBarra(RecetarioBarra recetario) {
        this.recetario = Objects.requireNonNull(recetario, "Falta el recetario");
    }

    /**
     * Muestra la portada de la pantalla. No necesita el recetario.
     *
     * @return texto de la portada
     */
    public String mostrarPortada() {
        return "The Bear · Barra de métodos · Toca un método para ver su receta";
    }

    /**
     * Consulta la receta de un método.
     *
     * @param metodo nombre del método
     * @return descripción de la receta o aviso si no existe
     */
    public String consultar(String metodo) {
        return recetario.buscar(metodo)
                .map(r -> String.format("%s: %d g / %d ml (%s) → %s", r.nombre(), r.gramosCafe(), r.mililitros(),
                        r.proporcion(), String.join(" | ", r.pasos())))
                .orElse("No hay receta para \"" + metodo + "\"");
    }
}
