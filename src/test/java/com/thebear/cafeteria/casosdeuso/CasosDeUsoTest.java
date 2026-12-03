package com.thebear.cafeteria.casosdeuso;

import com.thebear.cafeteria.AplicacionCafeteria;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de integración del caso de uso CU-11 (Lazy Initialization): se ejecuta de principio a fin.
 */
public class CasosDeUsoTest {

    /**
     * Crea una instancia de {@code CasosDeUsoTest}.
     */
    public CasosDeUsoTest() {
        // Sin estado inicial que configurar.
    }

    /** El catálogo contiene el caso de uso del patrón y produce bitácora. */
    @Test
    public void elCasoDeUsoSeEjecuta() {
        List<CasoDeUso> casos = AplicacionCafeteria.catalogoCasosDeUso();
        assertEquals(1, casos.size());
        assertEquals("Lazy Initialization", casos.get(0).obtenerPatron());
        assertFalse(casos.get(0).ejecutar().isEmpty());
    }

    /** El recetario no se carga al encender, se carga una vez y resiste el acceso concurrente. */
    @Test
    public void cargaUnaSolaVezYSoloAlConsultar() {
        String bitacora = String.join("\n", new CasoUsoConsultarRecetario().ejecutar());
        assertTrue(bitacora.contains("¿Recetario cargado al encender? No"));
        assertTrue(bitacora.contains("¿Recetario cargado ahora? Sí"));
        assertTrue(bitacora.contains("Veces que se cargó el recetario: 1 (para 4 recetas y 3 consultas)"));
        assertTrue(bitacora.contains("No hay receta para \"Sifón\""));
        assertTrue(bitacora.contains("3 tabletas consultan a la vez → veces cargado: 1"));
    }
}
