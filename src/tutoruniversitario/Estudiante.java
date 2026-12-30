package tutoruniversitario;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Representa a un estudiante del Sistema de Tutorías
 * Universitarias.
 *
 * @author Miguel
 * @version 2.0
 */
public class Estudiante {

    private String codigo;
    private String nombre;
    private String motivoFalta;
    private String fechaFalta;
    private String fechaCita;
    private String horaCita;
    private String horaLlegada;

    /**
     * Constructor vacío para NeoDatis.
     */
    public Estudiante() {
    }

    /**
     * Inicializa los datos del estudiante.
     *
     * @param codigo código del estudiante
     * @param nombre nombre completo
     * @param motivoFalta motivo de inasistencia
     * @param fechaFalta fecha de inasistencia
     * @param fechaCita fecha de la cita
     * @param horaCita hora de la cita
     */
    public Estudiante(String codigo, String nombre,
            String motivoFalta, LocalDate fechaFalta,
            LocalDate fechaCita, LocalTime horaCita) {

        this.codigo = codigo;
        this.nombre = nombre;
        this.motivoFalta = motivoFalta;
        this.fechaFalta = fechaFalta.toString();
        this.fechaCita = fechaCita.toString();
        this.horaCita = horaCita.toString();
        this.horaLlegada = null;
    }

    /** @return código del estudiante */
    public String getCodigo() {
        return codigo;
    }

    /** @return nombre del estudiante */
    public String getNombre() {
        return nombre;
    }

    /** @return motivo de inasistencia */
    public String getMotivoFalta() {
        return motivoFalta;
    }

    /** @return fecha de inasistencia */
    public LocalDate getFechaFalta() {
        return LocalDate.parse(fechaFalta);
    }

    /** @return fecha de la cita */
    public LocalDate getFechaCita() {
        return LocalDate.parse(fechaCita);
    }

    /** @return hora de la cita */
    public LocalTime getHoraCita() {
        return LocalTime.parse(horaCita);
    }

    /** @return hora real de llegada */
    public LocalTime getHoraLlegada() {
        return horaLlegada == null
                ? null : LocalTime.parse(horaLlegada);
    }

    /**
     * Registra automáticamente la hora de llegada.
     */
    public void registrarLlegada() {
        horaLlegada = LocalTime.now()
                .withSecond(0)
                .withNano(0)
                .toString();
    }

    /**
     * Recupera una hora de llegada almacenada.
     *
     * @param hora hora previamente registrada
     */
    public void registrarLlegadaGuardada(LocalTime hora) {
        horaLlegada = hora == null ? null : hora.toString();
    }

    /** @return estado de puntualidad */
    public String getEstadoLlegada() {

        if (horaLlegada == null) {
            return "Pendiente";
        }

        if (getHoraLlegada().isBefore(getHoraCita())) {
            return "Llego temprano";
        }

        if (getHoraLlegada().isAfter(getHoraCita())) {
            return "Llego tarde";
        }

        return "Llego puntual";
    }

    @Override
    public String toString() {

        return "Codigo: " + codigo
                + "\nNombre: " + nombre
                + "\nMotivo de falta: " + motivoFalta
                + "\nFecha de falta: " + fechaFalta
                + "\nFecha de cita: " + fechaCita
                + "\nHora de cita: " + horaCita
                + "\nHora de llegada: "
                + (horaLlegada == null
                        ? "Pendiente" : horaLlegada)
                + "\nEstado: " + getEstadoLlegada();
    }
}