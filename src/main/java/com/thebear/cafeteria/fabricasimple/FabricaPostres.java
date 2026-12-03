package com.thebear.cafeteria.fabricasimple;

import java.util.Objects;

/**
 * <h2>Patrón Simple Factory — La vitrina de postres</h2>
 *
 * <p><b>Fábrica simple.</b> Una sola clase concentra la decisión de
 * <i>qué postre concreto crear</i> según el tipo pedido. Los meseros
 * (clientes) solo piden "un brownie" y reciben un {@link Postre}; nunca
 * hacen {@code new Brownie()} ni conocen las clases concretas.</p>
 *
 * <p><b>Diferencia con Factory Method:</b> aquí no hay jerarquía de
 * creadores ni subclases que decidan; hay <i>un</i> método con un
 * {@code switch}. Es más sencillo, pero agregar un postre nuevo obliga a
 * modificar esta clase (no cumple del todo el principio abierto/cerrado).</p>
 *
 * <p><b>Familia acotada:</b> solo se admiten los tipos de {@link TipoPostre}
 * (brownie, muffin y pan de plátano). Cualquier otra solicitud termina en un
 * error definido: {@link IllegalArgumentException} con un mensaje en español.</p>
 */
public class FabricaPostres {

    /** Total de postres creados por la fábrica en el turno. */
    private int postresCreados;

    /**
     * Crea la fábrica de postres.
     */
    public FabricaPostres() {
        // Sin estado inicial.
    }

    /**
     * Crea el postre del tipo indicado. <b>Es el corazón de la fábrica simple.</b>
     *
     * <p>La entrada explícita es el {@link TipoPostre}; el resultado siempre se
     * devuelve como la interfaz {@link Postre}, nunca como la clase concreta.</p>
     *
     * @param tipo tipo de postre
     * @return un postre nuevo
     * @throws NullPointerException si no se indica el tipo
     */
    public Postre crear(TipoPostre tipo) {
        Objects.requireNonNull(tipo, "Se debe indicar el tipo de postre");
        Postre postre = switch (tipo) {
            case BROWNIE -> new Postres.Brownie();
            case MUFFIN -> new Postres.Muffin();
            case PAN_DE_PLATANO -> new Postres.PanDePlatano();
        };
        postresCreados++;
        return postre;
    }

    /**
     * Crea un postre a partir del texto de la comanda.
     *
     * @param textoComanda nombre del postre, por ejemplo "pan de plátano"
     * @return un postre nuevo
     * @throws IllegalArgumentException si el postre no está en el menú
     */
    public Postre crear(String textoComanda) {
        return crear(TipoPostre.desdeTexto(textoComanda));
    }

    /**
     * Postres creados en el turno.
     *
     * @return cantidad de postres creados
     */
    public int obtenerPostresCreados() {
        return postresCreados;
    }
}
