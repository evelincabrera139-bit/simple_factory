package com.thebear.cafeteria.fabricasimple;

import com.thebear.cafeteria.util.Moneda;

import java.math.BigDecimal;

/**
 * <b>Productos concretos</b> de la fábrica simple: los postres de la vitrina.
 *
 * <p>Se agrupan como clases anidadas con visibilidad de paquete: <b>solo</b>
 * {@link FabricaPostres} puede crearlas. El resto del sistema conoce únicamente
 * la interfaz {@link Postre}.</p>
 */
final class Postres {

    /** Constructor privado: solo es un contenedor de clases. */
    private Postres() {
    }

    /** Brownie de chocolate amargo, se sirve tibio. */
    static final class Brownie implements Postre {

        /** Crea un brownie. */
        Brownie() {
        }

        /** {@inheritDoc} */
        @Override
        public String obtenerNombre() {
            return "Brownie";
        }

        /** {@inheritDoc} */
        @Override
        public BigDecimal obtenerPrecio() {
            return Moneda.de("45.00");
        }

        /** {@inheritDoc} */
        @Override
        public String obtenerPresentacion() {
            return "Cuadro de 6 cm con cacao espolvoreado y naranja";
        }

        /** {@inheritDoc} */
        @Override
        public boolean seSirveTibio() {
            return true;
        }
    }

    /** Muffin de vainilla con chispas. */
    static final class Muffin implements Postre {

        /** Crea un muffin. */
        Muffin() {
        }

        /** {@inheritDoc} */
        @Override
        public String obtenerNombre() {
            return "Muffin";
        }

        /** {@inheritDoc} */
        @Override
        public BigDecimal obtenerPrecio() {
            return Moneda.de("38.00");
        }

        /** {@inheritDoc} */
        @Override
        public String obtenerPresentacion() {
            return "En capacillo, sobre plato pequeño";
        }

        /** {@inheritDoc} */
        @Override
        public boolean seSirveTibio() {
            return false;
        }
    }

    /** Rebanada de pan de plátano con nuez. */
    static final class PanDePlatano implements Postre {

        /** Crea una rebanada de pan de plátano. */
        PanDePlatano() {
        }

        /** {@inheritDoc} */
        @Override
        public String obtenerNombre() {
            return "Pan de plátano";
        }

        /** {@inheritDoc} */
        @Override
        public BigDecimal obtenerPrecio() {
            return Moneda.de("42.00");
        }

        /** {@inheritDoc} */
        @Override
        public String obtenerPresentacion() {
            return "Rebanada gruesa con mantequilla batida";
        }

        /** {@inheritDoc} */
        @Override
        public boolean seSirveTibio() {
            return true;
        }
    }
}
