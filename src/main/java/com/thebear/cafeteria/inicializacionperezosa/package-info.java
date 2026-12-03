/**
 * Patrón <b>Lazy Initialization</b> (inicialización perezosa): el recetario de métodos de la barra no se
 * carga al encender la pantalla, sino en la primera consulta; las consultas siguientes reutilizan la misma
 * instancia. {@code Perezoso} garantiza una sola inicialización aunque varias tabletas consulten a la vez.
 */
package com.thebear.cafeteria.inicializacionperezosa;
