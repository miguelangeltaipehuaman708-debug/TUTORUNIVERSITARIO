package tutoruniversitario;

import java.util.ArrayList;
import java.util.Queue;
import java.util.LinkedList;
import java.util.HashMap;
import java.time.LocalDate;
import java.time.LocalTime;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.io.IOException;

import org.neodatis.odb.ODB;
import org.neodatis.odb.Objects;

/**
 * Gestiona los estudiantes y citas mediante NeoDatis.
 *
 * @author Miguel
 * @version 2.0
 */
public class GestionTutorias {

    private ArrayList<Estudiante> estudiantes;
    private Queue<Estudiante> colaCitas;
    private HashMap<String, Estudiante> tablaEstudiantes;

    /**
     * Inicializa las estructuras y recupera los registros.
     */
    public GestionTutorias() {

        estudiantes = new ArrayList<>();
        colaCitas = new LinkedList<>();
        tablaEstudiantes = new HashMap<>();

        cargarBaseDatos();

        if (estudiantes.isEmpty()
                && System.getProperty("tutorias.bd") == null) {
            importarFichero();
        }

        if (estudiantes.isEmpty()) {
            registrarEjemplos();
        }
    }

    /**
     * Agrega un estudiante a las estructuras de datos.
     *
     * @param e estudiante
     */
    private void agregar(Estudiante e) {

        estudiantes.add(e);
        tablaEstudiantes.put(e.getCodigo(), e);

        if (e.getHoraLlegada() == null) {
            colaCitas.offer(e);
        }
    }

    /**
     * Registra estudiantes de ejemplo.
     */
    private void registrarEjemplos() {

        LocalDate cita = LocalDate.now().plusDays(1);

        while (cita.getDayOfWeek().getValue() > 5) {
            cita = cita.plusDays(1);
        }

        LocalDate falta = LocalDate.now().minusDays(1);

        registrar(new Estudiante(
                "2026001", "Juan Perez",
                "Problemas familiares",
                falta, cita, LocalTime.of(9, 0)));

        registrar(new Estudiante(
                "2026002", "Maria Lopez",
                "Problemas economicos",
                falta, cita, LocalTime.of(10, 0)));

        registrar(new Estudiante(
                "2026003", "Carlos Ruiz",
                "Dificultades academicas",
                falta, cita, LocalTime.of(11, 0)));
    }

    /**
     * Registra y almacena un estudiante.
     *
     * @param estudiante estudiante por registrar
     */
    public void registrar(Estudiante estudiante) {

        if (tablaEstudiantes.containsKey(
                estudiante.getCodigo())) {

            System.out.println("El codigo ya existe.");
            return;
        }

        guardarBaseDatos(estudiante);
        agregar(estudiante);

        System.out.println(
                "Estudiante registrado correctamente.");
    }

    /**
     * Busca un estudiante por código.
     *
     * @param codigo código del estudiante
     * @return estudiante encontrado
     */
    public Estudiante buscar(String codigo) {
        return tablaEstudiantes.get(codigo);
    }

    /**
     * Muestra los estudiantes registrados.
     */
    public void listarEstudiantes() {

        if (estudiantes.isEmpty()) {
            System.out.println(
                    "No hay estudiantes registrados.");
            return;
        }

        System.out.println("\n===== ESTUDIANTES =====");

        for (Estudiante e : estudiantes) {
            System.out.println("----------------------");
            System.out.println(e);
        }
    }

    /**
     * Muestra las citas pendientes.
     */
    public void mostrarCola() {

        if (colaCitas.isEmpty()) {
            System.out.println("No hay citas pendientes.");
            return;
        }

        System.out.println("\n===== CITAS PENDIENTES =====");

        for (Estudiante e : colaCitas) {
            System.out.println("----------------------");
            System.out.println(e);
        }
    }

    /**
     * Registra la llegada del estudiante.
     *
     * @param codigo código del estudiante
     */
    public void registrarLlegada(String codigo) {

        Estudiante estudiante = buscar(codigo);

        if (estudiante == null) {
            System.out.println("Estudiante no encontrado.");
            return;
        }

        if (estudiante.getHoraLlegada() != null) {
            System.out.println("La llegada ya fue registrada.");
            return;
        }

        estudiante.registrarLlegada();

        try {
            guardarBaseDatos(estudiante);
        } catch (RuntimeException ex) {
            estudiante.registrarLlegadaGuardada(null);
            throw ex;
        }

        colaCitas.remove(estudiante);

        System.out.println("Llegada registrada correctamente.");
        System.out.println(estudiante);
    }

    /**
     * Inserta o actualiza un estudiante en NeoDatis.
     *
     * @param estudiante estudiante por guardar
     */
    private void guardarBaseDatos(Estudiante estudiante) {

        ODB odb = ConexionNeoDatis.conectar();

        try {
            Objects<Estudiante> registros =
                    odb.getObjects(Estudiante.class);

            Estudiante existente = null;

            while (registros.hasNext()) {

                Estudiante e = registros.next();

                if (e.getCodigo().equals(
                        estudiante.getCodigo())) {

                    existente = e;
                    break;
                }
            }

            if (existente == null) {
                odb.store(estudiante);
            } else {
                existente.registrarLlegadaGuardada(
                        estudiante.getHoraLlegada());

                odb.store(existente);
            }

            odb.commit();

        } catch (RuntimeException ex) {
            odb.rollback();
            throw ex;

        } finally {
            odb.close();
        }
    }

    /**
     * Recupera los estudiantes almacenados en NeoDatis.
     */
    private void cargarBaseDatos() {

        ODB odb = ConexionNeoDatis.conectar();

        try {

            Objects<Estudiante> registros =
                    odb.getObjects(Estudiante.class);

            while (registros.hasNext()) {
                agregar(registros.next());
            }

        } finally {
            odb.close();
        }
    }

    /**
     * Importa los registros del archivo TXT anterior.
     * Conserva el archivo como respaldo.
     */
    private void importarFichero() {

        Path ruta = Path.of("tutorias.txt");

        if (!Files.exists(ruta)) {
            return;
        }

        ArrayList<Estudiante> importados = new ArrayList<>();

        try {

            for (String linea : Files.readAllLines(
                    ruta, StandardCharsets.UTF_8)) {

                String[] datos = linea.split("\\|", -1);

                if (datos.length != 7) {
                    throw new IllegalStateException(
                            "Registro TXT incorrecto.");
                }

                Estudiante e = new Estudiante(
                        datos[0],
                        datos[1],
                        datos[2],
                        LocalDate.parse(datos[3]),
                        LocalDate.parse(datos[4]),
                        LocalTime.parse(datos[5]));

                if (!datos[6].isEmpty()) {
                    e.registrarLlegadaGuardada(
                            LocalTime.parse(datos[6]));
                }

                importados.add(e);
            }

        } catch (IOException ex) {
            throw new IllegalStateException(
                    "Error al importar el fichero.", ex);
        }

        ODB odb = ConexionNeoDatis.conectar();

        try {
            HashMap<String, Estudiante> unicos = new HashMap<>();

            for (Estudiante e : importados) {
                if (unicos.putIfAbsent(e.getCodigo(), e) != null) {
                    throw new IllegalStateException(
                            "Codigo duplicado en el TXT.");
                }

                odb.store(e);
            }

            odb.commit();

        } catch (RuntimeException ex) {
            odb.rollback();
            throw ex;

        } finally {
            odb.close();
        }

        for (Estudiante e : importados) {
            agregar(e);
        }

        System.out.println("Registros importados a NeoDatis.");
    }
}