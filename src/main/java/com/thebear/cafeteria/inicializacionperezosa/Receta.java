package com.thebear.cafeteria.inicializacionperezosa;

import java.util.List;

/**
 * Receta de un método de preparación del recetario de la barra.
 *
 * @param nombre      nombre del método, por ejemplo "V60"
 * @param gramosCafe  gramos de café por taza
 * @param mililitros  mililitros de agua
 * @param pasos       pasos de preparación en orden
 */
public record Receta(String nombre, int gramosCafe, int mililitros, List<String> pasos) {

    /**
     * Constructor compacto: copia la lista para que la receta sea inmutable.
     *
     * @param nombre     nombre del método
     * @param gramosCafe gramos de café
     * @param mililitros mililitros de agua
     * @param pasos      pasos de preparación
     */
    public Receta {
        pasos = List.copyOf(pasos);
    }

    /**
     * Proporción café:agua, como se escribe en la barra.
     *
     * @return por ejemplo "1:16"
     */
    public String proporcion() {
        return "1:" + Math.round((double) mililitros / gramosCafe);
    }
}
