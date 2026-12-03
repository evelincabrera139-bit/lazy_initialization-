package com.thebear.cafeteria.inicializacionperezosa;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * <h2>Patrón Lazy Initialization — Contenedor perezoso reutilizable</h2>
 *
 * <p>Guarda la <i>receta</i> para crear un valor costoso ({@link Supplier}) y
 * solo la ejecuta <b>la primera vez</b> que alguien llama a {@link #obtener()}.
 * Las llamadas siguientes devuelven el mismo valor ya creado.</p>
 *
 * <p>Es seguro con varios hilos (<i>double-checked locking</i> con un campo
 * {@code volatile}): aunque 30 meseros consulten a la vez, el valor se crea
 * una sola vez.</p>
 *
 * <p><b>Si el inicializador falla</b> (lanza una excepción), no se guarda nada: el
 * valor sigue sin crear y la siguiente llamada vuelve a intentarlo.</p>
 *
 * @param <T> tipo del valor que se inicializa de forma perezosa
 */
public final class Perezoso<T> {

    /** Cómo se crea el valor. Se libera (null) después de usarse. */
    private Supplier<? extends T> inicializador;

    /** Valor ya creado; {@code null} mientras no se haya pedido. */
    private volatile T valor;

    /**
     * Crea el contenedor sin ejecutar todavía el inicializador.
     *
     * @param inicializador cómo crear el valor cuando se necesite
     */
    public Perezoso(Supplier<? extends T> inicializador) {
        this.inicializador = Objects.requireNonNull(inicializador, "Falta el inicializador");
    }

    /**
     * Devuelve el valor, creándolo en la primera llamada.
     *
     * @return el valor (siempre el mismo)
     * @throws IllegalStateException si el inicializador devuelve {@code null}
     */
    public T obtener() {
        T resultado = valor;
        if (resultado == null) {                    // 1.ª comprobación, sin candado
            synchronized (this) {
                resultado = valor;
                if (resultado == null) {            // 2.ª comprobación, con candado
                    resultado = inicializador.get();
                    if (resultado == null) {
                        throw new IllegalStateException("El inicializador devolvió null");
                    }
                    valor = resultado;
                    inicializador = null;           // ya no se necesita: se libera la memoria
                }
            }
        }
        return resultado;
    }

    /**
     * Indica si el valor ya fue creado.
     *
     * @return {@code true} si ya se inicializó
     */
    public boolean estaInicializado() {
        return valor != null;
    }
}
