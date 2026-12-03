package com.thebear.cafeteria.fabricasimple;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Postres que la fábrica sabe producir.
 */
public enum TipoPostre {

    /** Brownie de chocolate. */
    BROWNIE,

    /** Muffin de vainilla. */
    MUFFIN,

    /** Pan de plátano con nuez. */
    PAN_DE_PLATANO;

    /**
     * Convierte lo que escribe el mesero en la comanda al tipo de postre.
     * Ignora mayúsculas, acentos y espacios ("Pan de plátano" → {@code PAN_DE_PLATANO}).
     *
     * @param texto nombre escrito en la comanda
     * @return tipo de postre
     * @throws IllegalArgumentException si el postre no está en el menú
     */
    public static TipoPostre desdeTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("La comanda no indica postre");
        }
        String sinAcentos = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        String clave = sinAcentos.toUpperCase(Locale.ROOT).replaceAll("\\s+", "_");
        try {
            return valueOf(clave);
        } catch (IllegalArgumentException error) {
            throw new IllegalArgumentException("Postre fuera del menú: " + texto, error);
        }
    }
}
