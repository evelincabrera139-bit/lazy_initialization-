package com.thebear.cafeteria.casosdeuso;

import com.thebear.cafeteria.inicializacionperezosa.PantallaBarra;
import com.thebear.cafeteria.inicializacionperezosa.RecetarioBarra;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

/**
 * <b>CU-11 · Consultar el recetario de métodos solo cuando se necesita</b>
 * (Lazy Initialization).
 *
 * <p>Se enciende la pantalla de la barra sin cargar el recetario. La primera
 * consulta lo carga; las siguientes lo reutilizan. Al final, tres tabletas
 * consultan a la vez un recetario nuevo y la carga ocurre una sola vez.</p>
 */
public class CasoUsoConsultarRecetario implements CasoDeUso {

    /**
     * Crea el caso de uso.
     */
    public CasoUsoConsultarRecetario() {
        // Sin estado inicial.
    }

    /** {@inheritDoc} */
    @Override
    public String obtenerNombre() {
        return "CU-11 Consultar el recetario de métodos solo cuando se necesita";
    }

    /** {@inheritDoc} */
    @Override
    public String obtenerPatron() {
        return "Lazy Initialization";
    }

    /** {@inheritDoc} */
    @Override
    public List<String> ejecutar() {
        List<String> bitacora = new ArrayList<>();

        // 1. Encender la pantalla NO carga el recetario (costo evitado).
        RecetarioBarra recetario = new RecetarioBarra();
        PantallaBarra pantalla = new PantallaBarra(recetario);
        bitacora.add("Pantalla encendida: " + pantalla.mostrarPortada());
        bitacora.add("¿Recetario cargado al encender? " + (recetario.estaCargado() ? "Sí" : "No")
                + " (se evitan " + RecetarioBarra.COSTO_CARGA_MS + " ms de carga si nadie consulta)");

        // 2. La primera consulta inicializa; las siguientes reutilizan la misma instancia.
        bitacora.add("Consulta 1 → " + pantalla.consultar("V60"));
        bitacora.add("¿Recetario cargado ahora? " + (recetario.estaCargado() ? "Sí" : "No"));
        bitacora.add("Consulta 2 → " + pantalla.consultar("chemex"));
        bitacora.add("Consulta 3 → " + pantalla.consultar("Sifón"));
        bitacora.add("Veces que se cargó el recetario: " + recetario.obtenerVecesCargado()
                + " (para " + recetario.contarRecetas() + " recetas y 3 consultas)");

        // 3. Acceso concurrente: tres tabletas consultan a la vez un recetario recién creado.
        RecetarioBarra recetarioTarde = new RecetarioBarra();
        List<String> metodos = List.of("V60", "Prensa francesa", "Cold brew");
        CountDownLatch salida = new CountDownLatch(1);
        List<Thread> tabletas = new ArrayList<>();
        for (String metodo : metodos) {
            Thread tableta = new Thread(() -> {
                esperar(salida);
                new PantallaBarra(recetarioTarde).consultar(metodo);
            }, "tableta-" + metodo);
            tabletas.add(tableta);
            tableta.start();
        }
        salida.countDown();                       // las tres consultan al mismo tiempo
        tabletas.forEach(CasoUsoConsultarRecetario::esperarFin);
        bitacora.add("Turno de la tarde: " + metodos.size() + " tabletas consultan a la vez → veces cargado: "
                + recetarioTarde.obtenerVecesCargado());
        return bitacora;
    }

    /**
     * Espera la señal de salida sin propagar la interrupción como excepción.
     *
     * @param salida señal compartida por las tabletas
     */
    private static void esperar(CountDownLatch salida) {
        try {
            salida.await();
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Espera a que termine un hilo.
     *
     * @param hilo hilo de una tableta
     */
    private static void esperarFin(Thread hilo) {
        try {
            hilo.join();
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
        }
    }
}
