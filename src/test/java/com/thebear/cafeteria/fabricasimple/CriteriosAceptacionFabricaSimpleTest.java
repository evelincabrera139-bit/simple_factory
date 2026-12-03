package com.thebear.cafeteria.fabricasimple;

import com.thebear.cafeteria.casosdeuso.CasoUsoServirPostres;
import com.thebear.cafeteria.util.Moneda;
import org.junit.Test;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de los <b>criterios de aceptación</b> del patrón Simple Factory (extendido).
 *
 * <ul>
 *   <li><b>CA1</b>: la fábrica central selecciona el producto según una entrada explícita; el
 *       cliente consume la interfaz y no instancia clases concretas.</li>
 *   <li><b>CA2</b>: cada tipo admitido y una entrada inválida, con error definido.</li>
 *   <li><b>CA3</b>: la limitación de modificar la fábrica al agregar tipos y la diferencia con
 *       Factory Method están explicadas (y la limitación se comprueba en el código).</li>
 * </ul>
 */
public class CriteriosAceptacionFabricaSimpleTest {

    /** Nombres binarios de las clases concretas de la familia de postres. */
    private static final List<String> CLASES_CONCRETAS = List.of(
            "com.thebear.cafeteria.fabricasimple.Postres$Brownie",
            "com.thebear.cafeteria.fabricasimple.Postres$Muffin",
            "com.thebear.cafeteria.fabricasimple.Postres$PanDePlatano");

    /**
     * Crea una instancia de la clase de pruebas.
     */
    public CriteriosAceptacionFabricaSimpleTest() {
        // Sin estado inicial que configurar.
    }

    // ---------------------------------------------------------------- CA1

    /** CA1: la fábrica elige la clase concreta según el tipo indicado. */
    @Test
    public void ca1_laFabricaSeleccionaElProductoSegunElTipo() {
        FabricaPostres fabrica = new FabricaPostres();
        assertEquals("Brownie", fabrica.crear(TipoPostre.BROWNIE).getClass().getSimpleName());
        assertEquals("Muffin", fabrica.crear(TipoPostre.MUFFIN).getClass().getSimpleName());
        assertEquals("PanDePlatano", fabrica.crear(TipoPostre.PAN_DE_PLATANO).getClass().getSimpleName());
    }

    /** CA1: la entrada explícita también puede ser el texto de la comanda. */
    @Test
    public void ca1_laEntradaPuedeSerElTextoDeLaComanda() {
        FabricaPostres fabrica = new FabricaPostres();
        assertEquals("PanDePlatano", fabrica.crear("pan de plátano").getClass().getSimpleName());
        assertEquals("Brownie", fabrica.crear("  BROWNIE ").getClass().getSimpleName());
        assertEquals("PanDePlatano", fabrica.crear("Pan   de platano").getClass().getSimpleName());
    }

    /**
     * CA1: los métodos de la fábrica devuelven la interfaz {@link Postre}, no una clase concreta.
     *
     * @throws NoSuchMethodException si cambia la firma de la fábrica
     */
    @Test
    public void ca1_laFabricaDevuelveLaInterfaz() throws NoSuchMethodException {
        assertTrue(Postre.class.isInterface());
        assertEquals(Postre.class, FabricaPostres.class.getMethod("crear", TipoPostre.class).getReturnType());
        assertEquals(Postre.class, FabricaPostres.class.getMethod("crear", String.class).getReturnType());
    }

    /**
     * CA1: las clases concretas no son públicas; fuera del paquete solo la fábrica puede crearlas.
     *
     * @throws ClassNotFoundException si se renombra una clase concreta
     */
    @Test
    public void ca1_lasClasesConcretasNoSonPublicas() throws ClassNotFoundException {
        for (String nombre : CLASES_CONCRETAS) {
            Class<?> clase = Class.forName(nombre);
            assertFalse(nombre + " no debe ser pública", Modifier.isPublic(clase.getModifiers()));
            assertTrue(nombre + " debe implementar Postre", Postre.class.isAssignableFrom(clase));
        }
        assertFalse(Modifier.isPublic(Class.forName("com.thebear.cafeteria.fabricasimple.Postres").getModifiers()));
    }

    /**
     * CA1: el código compilado del cliente usa la fábrica y la interfaz, y no menciona ninguna
     * clase concreta.
     *
     * @throws IOException si no se puede leer el archivo .class del cliente
     */
    @Test
    public void ca1_elClienteNoInstanciaClasesConcretas() throws IOException {
        String bytecode;
        try (InputStream entrada = CasoUsoServirPostres.class.getResourceAsStream("CasoUsoServirPostres.class")) {
            assertNotNull(entrada);
            bytecode = new String(entrada.readAllBytes(), StandardCharsets.ISO_8859_1);
        }
        assertTrue(bytecode.contains("com/thebear/cafeteria/fabricasimple/FabricaPostres"));
        assertTrue(bytecode.contains("com/thebear/cafeteria/fabricasimple/Postre"));
        for (String nombre : CLASES_CONCRETAS) {
            assertFalse("El cliente menciona " + nombre, bytecode.contains(nombre.replace('.', '/')));
        }
    }

    // ---------------------------------------------------------------- CA2

    /** CA2: tipo admitido BROWNIE. */
    @Test
    public void ca2_creaUnBrownie() {
        Postre postre = new FabricaPostres().crear(TipoPostre.BROWNIE);
        assertEquals("Brownie", postre.obtenerNombre());
        assertEquals(Moneda.de("45.00"), postre.obtenerPrecio());
        assertTrue(postre.seSirveTibio());
        assertTrue(postre.obtenerPresentacion().contains("cacao"));
    }

    /** CA2: tipo admitido MUFFIN. */
    @Test
    public void ca2_creaUnMuffin() {
        Postre postre = new FabricaPostres().crear(TipoPostre.MUFFIN);
        assertEquals("Muffin", postre.obtenerNombre());
        assertEquals(Moneda.de("38.00"), postre.obtenerPrecio());
        assertFalse(postre.seSirveTibio());
        assertTrue(postre.obtenerPresentacion().contains("capacillo"));
    }

    /** CA2: tipo admitido PAN_DE_PLATANO. */
    @Test
    public void ca2_creaUnPanDePlatano() {
        Postre postre = new FabricaPostres().crear(TipoPostre.PAN_DE_PLATANO);
        assertEquals("Pan de plátano", postre.obtenerNombre());
        assertEquals(Moneda.de("42.00"), postre.obtenerPrecio());
        assertTrue(postre.seSirveTibio());
        assertTrue(postre.obtenerPresentacion().contains("mantequilla"));
    }

    /** CA2: cada tipo admitido produce una clase distinta y cada pedido es un objeto nuevo. */
    @Test
    public void ca2_cadaTipoAdmitidoTieneSuProducto() {
        FabricaPostres fabrica = new FabricaPostres();
        Set<Class<?>> clases = new HashSet<>();
        for (TipoPostre tipo : TipoPostre.values()) {
            clases.add(fabrica.crear(tipo).getClass());
        }
        assertEquals(TipoPostre.values().length, clases.size());
        assertEquals(3, fabrica.obtenerPostresCreados());
        assertFalse(fabrica.crear(TipoPostre.MUFFIN) == fabrica.crear(TipoPostre.MUFFIN));
    }

    /** CA2: un postre fuera del menú produce un error definido con mensaje en español. */
    @Test
    public void ca2_entradaInvalidaLanzaErrorDefinido() {
        IllegalArgumentException error =
                assertThrows(IllegalArgumentException.class, () -> new FabricaPostres().crear("tiramisú"));
        assertEquals("Postre fuera del menú: tiramisú", error.getMessage());
    }

    /** CA2: las solicitudes vacías o nulas también tienen un error definido. */
    @Test
    public void ca2_solicitudVaciaONulaLanzaErrorDefinido() {
        FabricaPostres fabrica = new FabricaPostres();
        assertEquals("La comanda no indica postre",
                assertThrows(IllegalArgumentException.class, () -> fabrica.crear("   ")).getMessage());
        assertEquals("La comanda no indica postre",
                assertThrows(IllegalArgumentException.class, () -> fabrica.crear((String) null)).getMessage());
        assertEquals("Se debe indicar el tipo de postre",
                assertThrows(NullPointerException.class, () -> fabrica.crear((TipoPostre) null)).getMessage());
    }

    /** CA2: una solicitud rechazada no crea nada ni altera el conteo de la fábrica. */
    @Test
    public void ca2_laEntradaInvalidaNoCreaProductos() {
        FabricaPostres fabrica = new FabricaPostres();
        fabrica.crear("muffin");
        assertThrows(IllegalArgumentException.class, () -> fabrica.crear("flan"));
        assertEquals(1, fabrica.obtenerPostresCreados());
    }

    // ---------------------------------------------------------------- CA3

    /**
     * CA3 (limitación comprobada): cada tipo de la enumeración tiene su rama en el {@code switch}
     * de la fábrica; agregar un tipo obliga a modificar {@code FabricaPostres}.
     *
     * @throws IOException si no se puede leer el código fuente de la fábrica
     */
    @Test
    public void ca3_agregarUnTipoObligaAModificarLaFabrica() throws IOException {
        String fuente = Files.readString(
                Path.of("src/main/java/com/thebear/cafeteria/fabricasimple/FabricaPostres.java"),
                StandardCharsets.UTF_8);
        for (TipoPostre tipo : TipoPostre.values()) {
            assertTrue("Falta la rama de " + tipo, fuente.contains("case " + tipo + " ->"));
        }
        int ramas = fuente.split("case [A-Z_]+ ->", -1).length - 1;
        assertEquals("Una rama por tipo admitido", TipoPostre.values().length, ramas);
    }

    /**
     * CA3: el README explica la limitación de la fábrica y la diferencia con Factory Method.
     *
     * @throws IOException si no se puede leer el README
     */
    @Test
    public void ca3_elReadmeExplicaLaLimitacionYLaDiferencia() throws IOException {
        String readme = Files.readString(Path.of("README.md"), StandardCharsets.UTF_8);
        assertTrue(readme.contains("## 3. Limitación: agregar un tipo obliga a modificar la fábrica"));
        assertTrue(readme.contains("## 4. ¿En qué difiere de Factory Method?"));
        assertTrue(readme.contains("abierto/cerrado"));
        assertTrue(readme.contains("FabricaPostresDeTemporada"));
    }
}
