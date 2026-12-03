package com.thebear.cafeteria.casosdeuso;

import com.thebear.cafeteria.fabricasimple.FabricaPostres;
import com.thebear.cafeteria.fabricasimple.Postre;
import com.thebear.cafeteria.util.Moneda;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * <b>CU-09 · Servir postres de la vitrina según la comanda</b> (Simple Factory).
 *
 * <p>El mesero lee la comanda y pide cada postre a la fábrica por su nombre.
 * Un postre fuera del menú se rechaza en un solo lugar: la fábrica.</p>
 */
public class CasoUsoServirPostres implements CasoDeUso {

    /** Comanda de ejemplo de la mesa 7, tal como la escribe el mesero. */
    public static final List<String> COMANDA_MESA_7 = List.of("Brownie", "muffin", "Pan de plátano", "tiramisú");

    /** Total de la última comanda servida. */
    private BigDecimal ultimoTotal = BigDecimal.ZERO;

    /**
     * Crea el caso de uso.
     */
    public CasoUsoServirPostres() {
        // Sin estado inicial.
    }

    /** {@inheritDoc} */
    @Override
    public String obtenerNombre() {
        return "CU-09 Servir postres de la vitrina según la comanda";
    }

    /** {@inheritDoc} */
    @Override
    public String obtenerPatron() {
        return "Simple Factory";
    }

    /** {@inheritDoc} */
    @Override
    public List<String> ejecutar() {
        List<String> bitacora = new ArrayList<>();
        FabricaPostres fabrica = new FabricaPostres();
        BigDecimal total = BigDecimal.ZERO;
        bitacora.add("Comanda mesa 7: " + COMANDA_MESA_7);
        for (String renglon : COMANDA_MESA_7) {
            try {
                Postre postre = fabrica.crear(renglon);       // <- la fábrica decide la clase concreta
                total = total.add(postre.obtenerPrecio());
                bitacora.add(String.format("%s → %s (%s)%s - %s", renglon, postre.obtenerNombre(),
                        postre.obtenerPresentacion(), postre.seSirveTibio() ? ", tibio" : "",
                        Moneda.formatear(postre.obtenerPrecio())));
            } catch (IllegalArgumentException error) {
                bitacora.add(renglon + " → rechazado: " + error.getMessage());
            }
        }
        ultimoTotal = Moneda.redondear(total);
        bitacora.add("Postres creados: " + fabrica.obtenerPostresCreados() + " · Total: " + Moneda.formatear(ultimoTotal));
        return bitacora;
    }

    /**
     * Total de la última comanda ejecutada.
     *
     * @return total en pesos
     */
    public BigDecimal obtenerUltimoTotal() {
        return ultimoTotal;
    }
}
