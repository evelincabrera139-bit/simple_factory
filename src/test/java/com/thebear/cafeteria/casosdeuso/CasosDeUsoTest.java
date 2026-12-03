package com.thebear.cafeteria.casosdeuso;

import com.thebear.cafeteria.AplicacionCafeteria;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de integración del caso de uso CU-09 (Simple Factory): se ejecuta de principio a fin.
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
        assertEquals("Simple Factory", casos.get(0).obtenerPatron());
        assertFalse(casos.get(0).ejecutar().isEmpty());
    }

    /** La comanda de la mesa 7 suma $125.00 y rechaza el tiramisú. */
    @Test
    public void sirveLaComandaYRechazaLoQueNoHay() {
        CasoUsoServirPostres caso = new CasoUsoServirPostres();
        List<String> bitacora = caso.ejecutar();
        assertEquals(new java.math.BigDecimal("125.00"), caso.obtenerUltimoTotal());
        assertTrue(String.join("\n", bitacora).contains("tiramisú → rechazado"));
    }
}
