package tutoruniversitario;
import java.util.Scanner;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.DayOfWeek;

/**
 * Clase principal del Sistema de Control
 * de Tutorías Universitarias.
 *
 * Permite registrar estudiantes, programar citas,
 * buscar registros y controlar las llegadas.
 *
 * @author Miguel
 * @version 1.0
 */
public class Principal {

    /**
     * Método principal que inicia la ejecución del sistema.
     *
     * @param args argumentos de la línea de comandos
     */
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        GestionTutorias gestion = new GestionTutorias();

        int opcion = 0;

        do {
            System.out.println("\n================================");
            System.out.println(" SISTEMA DE CONTROL DE TUTORIAS");
            System.out.println("================================");
            System.out.println("1. Registrar estudiante y cita");
            System.out.println("2. Mostrar estudiantes");
            System.out.println("3. Buscar estudiante");
            System.out.println("4. Mostrar citas pendientes");
            System.out.println("5. Registrar llegada del estudiante");
            System.out.println("0. Salir");
            System.out.print("Seleccione una opcion: ");

            try {
                opcion = Integer.parseInt(sc.nextLine());

                switch (opcion) {

                    case 1:

                        System.out.println("\nREGISTRO DE ESTUDIANTE");

                        System.out.print("Codigo: ");
                        String codigo = sc.nextLine();

                        System.out.print("Nombre: ");
                        String nombre = sc.nextLine();

                        System.out.println("Motivo de inasistencia:");
                        System.out.println("1. Problemas familiares");
                        System.out.println("2. Problemas economicos");
                        System.out.println("3. Problemas de salud");
                        System.out.println("4. Dificultades academicas");
                        System.out.println("5. Otros motivos");

                        System.out.print("Seleccione motivo: ");
                        int motivo = Integer.parseInt(sc.nextLine());

                        String descripcion = "";

                        switch (motivo) {
                            case 1:
                                descripcion = "Problemas familiares";
                                break;

                            case 2:
                                descripcion = "Problemas economicos";
                                break;

                            case 3:
                                descripcion = "Problemas de salud";
                                break;

                            case 4:
                                descripcion = "Dificultades academicas";
                                break;

                            case 5:
                                System.out.print("Describa el motivo: ");
                                descripcion = sc.nextLine();
                                break;

                            default:
                                System.out.println("Motivo no valido.");
                                break;
                        }

                        if (motivo < 1 || motivo > 5) {
                            break;
                        }

                        System.out.print("Fecha de falta (AAAA-MM-DD): ");
                        LocalDate fechaFalta =
                                LocalDate.parse(sc.nextLine());

                        System.out.print("Fecha de cita (AAAA-MM-DD): ");
                        LocalDate fechaCita =
                                LocalDate.parse(sc.nextLine());

                        System.out.print("Hora de cita (HH:MM): ");
                        LocalTime horaCita =
                                LocalTime.parse(sc.nextLine());

                        if (fechaCita.isBefore(LocalDate.now())
                                || fechaCita.getDayOfWeek() == DayOfWeek.SATURDAY
                                || fechaCita.getDayOfWeek() == DayOfWeek.SUNDAY) {

                            System.out.println("Fecha de cita no valida.");
                            break;
                        }

                        if (horaCita.isBefore(LocalTime.of(8, 0))
                                || horaCita.isAfter(LocalTime.of(15, 30))
                                || (horaCita.getMinute() != 0
                                && horaCita.getMinute() != 30)) {

                            System.out.println("Horario no disponible.");
                            System.out.println("Use horarios de 08:00 a 15:30, cada 30 minutos.");
                            break;
                        }

                        Estudiante estudiante = new Estudiante(
                                codigo,
                                nombre,
                                descripcion,
                                fechaFalta,
                                fechaCita,
                                horaCita
                        );

                        gestion.registrar(estudiante);
                        break;

                    case 2:
                        gestion.listarEstudiantes();
                        break;

                    case 3:

                        System.out.print("Ingrese codigo del estudiante: ");
                        String buscarCodigo = sc.nextLine();

                        Estudiante encontrado =
                                gestion.buscar(buscarCodigo);

                        if (encontrado != null) {
                            System.out.println(encontrado);
                        } else {
                            System.out.println("Estudiante no encontrado.");
                        }
                        break;

                    case 4:
                        gestion.mostrarCola();
                        break;

                    case 5:

                        System.out.print("Codigo del estudiante: ");
                        String codigoLlegada = sc.nextLine();

                        gestion.registrarLlegada(codigoLlegada);
                        break;

                    case 0:
                        System.out.println("Gracias por utilizar el sistema.");
                        break;

                    default:
                        System.out.println("Opcion incorrecta.");
                }

            } catch (Exception e) {
                System.out.println("Dato incorrecto. Verifique la informacion.");
            }

        } while (opcion != 0);

        sc.close();
    }
}