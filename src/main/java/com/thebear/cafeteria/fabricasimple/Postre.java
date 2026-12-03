package com.thebear.cafeteria.fabricasimple;

import java.math.BigDecimal;

/**
 * <b>Producto</b> de la fábrica simple: un postre de la vitrina.
 */
public interface Postre {

    /**
     * Nombre comercial del postre.
     *
     * @return nombre, por ejemplo "Brownie"
     */
    String obtenerNombre();

    /**
     * Precio por porción.
     *
     * @return precio en pesos
     */
    BigDecimal obtenerPrecio();

    /**
     * Cómo se presenta al servirlo.
     *
     * @return descripción del emplatado
     */
    String obtenerPresentacion();

    /**
     * Indica si el postre se calienta antes de servirlo.
     *
     * @return {@code true} si se sirve tibio
     */
    boolean seSirveTibio();
}
