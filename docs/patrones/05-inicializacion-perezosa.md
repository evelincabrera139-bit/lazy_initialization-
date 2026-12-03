# Lazy Initialization (Inicialización perezosa)

> Patrón creacional (extendido) · Caso de uso: **CU-11 Consultar el recetario de métodos solo cuando se necesita** · Paquete: `com.thebear.cafeteria.inicializacionperezosa`

![Café junto a un libro abierto](../infografia/fotos/ip-recetario.jpg)
*Café junto a un libro abierto. Foto: Yulia Ilina (Pexels License), ver [créditos](../infografia/fotos/CREDITOS.md).*

📊 **Infografía (imagen):** [`../infografia_patron.png`](../infografia_patron.png)

## 1. Definición conceptual

Retrasa la **creación de un objeto costoso** (o el cálculo de un valor) **hasta el momento en que se necesita por primera vez**. Después se reutiliza el mismo valor. Ahorra tiempo de arranque y memoria cuando el recurso podría no usarse nunca.

## 2. Problema en la Cafetería The Bear

El recetario de métodos (V60, Chemex, prensa, cold brew) es pesado de cargar. Si se carga al encender la pantalla de la barra, el arranque es lento aunque en muchos turnos nadie lo consulte; y si se cargara en cada consulta, se desperdiciaría tiempo.

## 3. Solución aplicada

`Perezoso<T>` guarda la receta para crear el valor (`Supplier`) y la ejecuta **solo en el primer `obtener()`**, con *double-checked locking* para ser seguro entre hilos. `RecetarioBarra` envuelve sus recetas en un `Perezoso`; `PantallaBarra` muestra la portada sin tocarlo.

## 4. Participantes

| Rol en el patrón | Clase(s) | Responsabilidad |
|---|---|---|
| Contenedor perezoso | `Perezoso<T>` | Crea el valor en el primer uso y lo reutiliza. |
| Recurso costoso | `RecetarioBarra` | Su carga se pospone hasta la primera consulta. |
| Valor | `Receta` | Datos que se cargan. |
| Cliente | `PantallaBarra` | Usa el recetario solo cuando hace falta. |

## 5. Diagrama de clases UML

![Diagrama UML de Lazy Initialization](../uml/diagrama-clases.svg)

Fuente PlantUML: [`docs/uml/diagrama-clases.puml`](../uml/diagrama-clases.puml)

## 6. Fragmento clave del código

```java
public T obtener() {
    T resultado = valor;
    if (resultado == null) {                    // 1.ª comprobación, sin candado
        synchronized (this) {
            resultado = valor;
            if (resultado == null) {            // 2.ª comprobación, con candado
                resultado = inicializador.get(); // <- la carga costosa ocurre AQUÍ, una vez
                valor = resultado;
                inicializador = null;
            }
        }
    }
    return resultado;
}

// En RecetarioBarra:
private final Perezoso<Map<String, Receta>> recetas = new Perezoso<>(this::cargarRecetas);
```

## 7. Ventajas

- Arranque más rápido: solo se paga lo que se usa.
- Ahorra memoria si el recurso nunca se pide.
- `Perezoso<T>` es reutilizable para cualquier valor costoso.

## 8. Desventajas

- La primera consulta es más lenta que las demás.
- Requiere cuidado con la concurrencia (aquí se resuelve con double-checked locking).
- Los errores de carga aparecen tarde, en el primer uso, no al arrancar.

## 9. ¿Cuándo usarlo?

Con recursos costosos que quizá no se usen: catálogos grandes, conexiones, configuraciones, imágenes, cálculos pesados. Java lo aplica en el *holder idiom* y en `Map.computeIfAbsent`.

## 10. Cómo comprobarlo

```bash
./scripts/compilar.sh && ./scripts/ejecutar.sh
```

Pruebas: [`src/test/java/com/thebear/cafeteria/inicializacionperezosa/CriteriosAceptacionInicializacionPerezosaTest.java`](../../src/test/java/com/thebear/cafeteria/inicializacionperezosa/CriteriosAceptacionInicializacionPerezosaTest.java)

## 11. Infografía

![Infografía de Lazy Initialization](../infografia_patron.png)

---
[← Volver al README](../../README.md)
