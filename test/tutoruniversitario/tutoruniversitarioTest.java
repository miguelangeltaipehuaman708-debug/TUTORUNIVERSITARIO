package tutoruniversitario;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.io.TempDir;

import org.neodatis.odb.ODB;
import org.neodatis.odb.Objects;

import java.time.LocalDate;
import java.time.LocalTime;
import java.nio.file.Path;
import java.io.*;

/**
 * Pruebas unitarias y de integración del
 * Sistema de Tutorías Universitarias.
 *
 * @author Miguel
 * @version 2.0
 */
public class tutoruniversitarioTest {

    @TempDir
    Path carpetaTemporal;

    private String rutaOriginal;

    /**
     * Configura una base de datos temporal.
     */
    @BeforeEach
    public void preparar() {

        rutaOriginal = System.getProperty("tutorias.bd");

        System.setProperty(
            "tutorias.bd",
            carpetaTemporal.resolve("pruebas.neodatis").toString()
        );
    }

    /**
     * Restaura la configuración original.
     */
    @AfterEach
    public void finalizar() {

        if (rutaOriginal == null) {
            System.clearProperty("tutorias.bd");
        } else {
            System.setProperty("tutorias.bd", rutaOriginal);
        }
    }

    /**
     * Crea un estudiante para las pruebas.
     */
    private Estudiante crearEstudiante() {

        return new Estudiante(
            "TEST001",
            "Estudiante de prueba",
            "Problemas familiares",
            LocalDate.now().minusDays(1),
            LocalDate.now(),
            LocalTime.of(10, 0)
        );
    }

    /**
     * Verifica los datos del estudiante.
     */
    @Test
    public void testEstudiante() {

        Estudiante e = crearEstudiante();

        assertEquals("TEST001", e.getCodigo());

        assertEquals("Estudiante de prueba", e.getNombre());

        assertEquals("Problemas familiares", e.getMotivoFalta());

        assertNull(e.getHoraLlegada());
    }

    /**
     * Verifica el registro, búsqueda y llegada.
     */
    @Test
    public void testGestionTutorias() {

        GestionTutorias gestion = new GestionTutorias();

        gestion.registrar(crearEstudiante());

        assertNotNull(gestion.buscar("TEST001"));

        gestion.registrarLlegada("TEST001");

        assertNotNull(
            gestion.buscar("TEST001").getHoraLlegada()
        );

        GestionTutorias nuevaGestion = new GestionTutorias();

        assertEquals(
            gestion.buscar("TEST001").getHoraLlegada(),
            nuevaGestion.buscar("TEST001").getHoraLlegada()
        );
    }

    /**
     * Verifica la ejecución del menú principal.
     */
    @Test
    public void testPrincipal() {

        InputStream entradaOriginal = System.in;
        PrintStream salidaOriginal = System.out;

        ByteArrayInputStream entrada =
                new ByteArrayInputStream("0\n".getBytes());

        ByteArrayOutputStream salida =
                new ByteArrayOutputStream();

        try {

            System.setIn(entrada);
            System.setOut(new PrintStream(salida));

            Principal.main(new String[]{});

            assertTrue(salida.toString().contains("Salir"));

        } finally {

            System.setIn(entradaOriginal);
            System.setOut(salidaOriginal);
        }
    }

    /**
     * Verifica el almacenamiento permanente en NeoDatis.
     */
    @Test
    public void testNeoDatis() {

        ODB odb = ConexionNeoDatis.conectar();

        try {

            odb.store(crearEstudiante());
            odb.commit();

        } finally {
            odb.close();
        }

        ODB nuevaConexion = ConexionNeoDatis.conectar();

        try {

            Objects<Estudiante> registros =
                    nuevaConexion.getObjects(Estudiante.class);

            assertEquals(1, registros.size());

            Estudiante recuperado = registros.next();

            assertEquals("TEST001", recuperado.getCodigo());

        } finally {
            nuevaConexion.close();
        }
    }
}